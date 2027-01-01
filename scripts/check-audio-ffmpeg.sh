#!/usr/bin/env bash
# Prove the audio-only ffmpeg can still do what the downloader asks of it.
#
# The device build cannot run on a CI runner, so this builds the same source with
# the same feature set for the host and runs the conversions there: mp3, m4a and
# opus out of an mp3, an m4a and a webm, plus the thumbnail to jpg. Same
# configure, so a codec missing here is missing on the device too.
set -euo pipefail

OUT="${1:-$PWD/ff-host}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SYS_FFMPEG="${SYS_FFMPEG:-ffmpeg}"

bash "$ROOT/scripts/build-audio-ffmpeg.sh" host "$OUT"

FF="$OUT/bin/ffmpeg"
FP="$OUT/bin/ffprobe"
export LD_LIBRARY_PATH="$OUT/lib${LD_LIBRARY_PATH:+:$LD_LIBRARY_PATH}"
WORK="$(mktemp -d)"; trap 'rm -rf "$WORK"' EXIT
cd "$WORK"

echo "== what the build says it has"
"$FF" -hide_banner -encoders 2>/dev/null | grep -E ' (aac|libmp3lame|libopus|mjpeg) ' || true
"$FF" -hide_banner -decoders 2>/dev/null | grep -E ' (aac|mp3|opus|vorbis|flac|webp|png|mjpeg) ' || true

# sources, made with the runner's own ffmpeg so the build under test only converts
"$SYS_FFMPEG" -loglevel error -y -f lavfi -i "sine=frequency=440:duration=6" -c:a libmp3lame -b:a 192k src.mp3
"$SYS_FFMPEG" -loglevel error -y -f lavfi -i "sine=frequency=440:duration=6" -c:a aac -b:a 128k src.m4a
"$SYS_FFMPEG" -loglevel error -y -f lavfi -i "sine=frequency=440:duration=6" -c:a libopus src.webm
"$SYS_FFMPEG" -loglevel error -y -f lavfi -i "color=c=0x1b2a4a:s=600x600" -frames:v 1 cover.png
"$SYS_FFMPEG" -loglevel error -y -i cover.png -c:v libwebp cover.webp

fail=0
check() { # name input output args...
  local name="$1" in="$2" out="$3"; shift 3
  if "$FF" -hide_banner -loglevel error -y -i "$in" "$@" "$out" && [ -s "$out" ]; then
    echo "ok   $name -> $(stat -c %s "$out") bytes, $("$FP" -hide_banner -loglevel error -show_entries stream=codec_name -of csv=p=0 "$out" 2>/dev/null | head -1)"
  else
    echo "FAIL $name"; fail=1
  fi
}

check "mp3 to m4a (aac)"      src.mp3  out.m4a  -vn -c:a aac -b:a 320k -movflags +faststart
check "mp3 to mp3 (lame)"     src.mp3  out.mp3  -vn -c:a libmp3lame -q:a 0
check "mp3 to opus"           src.mp3  out.opus -vn -c:a libopus -b:a 128k
check "webm opus to m4a"      src.webm out2.m4a -vn -c:a aac -b:a 128k
check "m4a to mp3"            src.m4a  out2.mp3 -vn -c:a libmp3lame -q:a 2
check "thumbnail png to jpg"  cover.png out.jpg -c:v mjpeg -frames:v 1
check "thumbnail webp to jpg" cover.webp out2.jpg -c:v mjpeg -frames:v 1

[ "$fail" = 0 ] || { echo "some conversions failed"; exit 1; }
echo "all conversions ok"
