#!/usr/bin/env bash
# Run a real download through the app on a connected emulator and check the
# track lands in the library.
#
# The source is a plain mp3 served from the runner, so the app's own path is
# exercised end to end: share sheet, yt-dlp, the bundled ffmpeg, and the save
# into the Music folder. Nothing here is mocked.
set -uo pipefail

WORK="${1:-$PWD}"
PORT=8123
SOURCE_URL="${SOURCE_URL:-https://github.com/anars/blank-audio/raw/master/1-second-of-silence.mp3}"
SRC="$WORK/serve/sample.mp3"
PKG=com.abdullah4xx.audix
OUTDIR=/sdcard/Music/Audix
fail=0

mkdir -p "$WORK/serve"
if [ ! -f "$SRC" ]; then
  echo "no sample.mp3 to serve"; exit 1
fi
( cd "$WORK/serve" && exec python3 -m http.server "$PORT" >"$WORK/http.log" 2>&1 ) &
SERVER_PID=$!
trap 'kill "$SERVER_PID" 2>/dev/null' EXIT
sleep 3
echo "== serving $(stat -c %s "$SRC") bytes on :$PORT"
curl -sI "http://127.0.0.1:$PORT/sample.mp3" | head -1

dump() {
  # uiautomator can hang on a screen that never settles, so every call is bounded
  timeout 45 adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  timeout 20 adb pull /sdcard/ui.xml "$WORK/$1" >/dev/null 2>&1
  touch "$WORK/$1"
  grep -o 'text="[^"]*"' "$WORK/$1" | sed 's/text="//;s/"$//' | grep -v '^$' | head -20
}

tap_text() { # file word
  python3 - "$WORK/$1" "$2" <<'PY'
import re, sys
xml = open(sys.argv[1], encoding='utf-8', errors='replace').read()
want = sys.argv[2].lower()
for m in re.finditer(r'text="([^"]*)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', xml):
    if want in m.group(1).lower():
        print((int(m.group(2)) + int(m.group(4))) // 2, (int(m.group(3)) + int(m.group(5))) // 2)
        break
PY
}

timeout 20 adb shell am force-stop "$PKG"
timeout 30 adb shell am start -a android.intent.action.SEND -t text/plain \
  --es android.intent.extra.TEXT "$SOURCE_URL" \
  -n "$PKG/.MainActivity" >/dev/null
sleep 8
echo "== share sheet"
dump ui-share.xml

read -r x y < <(tap_text ui-share.xml "download")
if [ -z "${x:-}" ]; then
  echo "FAIL could not find the download button in the share sheet"
  timeout 30 adb exec-out screencap -p > "$WORK/download-fail.png"
  exit 1
fi
echo "== tapping download at $x,$y"
timeout 20 adb shell input tap "$x" "$y"

# the app runs under ARM translation on this emulator, so yt-dlp and the
# bundled ffmpeg are slow here: give a download room to finish
found=""
for i in $(seq 1 30); do
  timeout 8 adb shell ls "$OUTDIR" >/dev/null 2>&1 && { found=$(timeout 8 adb shell ls "$OUTDIR" 2>/dev/null | tr -d '\r' | head -3); }
  [ -n "$found" ] && break
  if [ $((i % 6)) -eq 0 ]; then
    echo "   still waiting (${i}0s)"
    timeout 15 adb shell ls -R "/sdcard/Android/data/$PKG/files" 2>/dev/null | tr -d '\r' | head -8
  fi
  sleep 10
done
adb exec-out screencap -p > "$WORK/download-done.png"

if [ -n "$found" ]; then
  echo "== saved to $OUTDIR"
  timeout 20 adb shell ls -l "$OUTDIR" | tr -d '\r'
  name=$(echo "$found" | head -1)
  adb shell run-as "$PKG" ls 2>/dev/null | head -1 >/dev/null
  timeout 30 adb pull "$OUTDIR/$name" "$WORK/downloaded.bin" >/dev/null 2>&1 && echo "pulled $(stat -c %s "$WORK/downloaded.bin") bytes"
  ffprobe -hide_banner -loglevel error -show_entries format=format_name,duration -show_entries stream=codec_name -of default=nw=1 "$WORK/downloaded.bin" 2>&1 | head -6
else
  echo "FAIL nothing landed in $OUTDIR"
  echo "== screen when it gave up"
  dump ui-fail.xml
  fail=1
fi

echo "== what the downloader left on disk"
timeout 20 adb shell ls -R "/sdcard/Android/data/$PKG/files" 2>/dev/null | tr -d '\r' | head -30
echo "== notifications"
timeout 20 adb shell dumpsys notification --noredact 2>/dev/null | grep -i -B2 -A6 'abdullah4xx' | head -40
echo "== does the shell still see the device"
timeout 15 adb devices | tr -d '\r'
timeout 15 adb shell dumpsys package "$PKG" 2>/dev/null | head -3 | tr -d '\r'
echo "== app log (last lines, unfiltered)"
timeout 25 adb logcat -d -t 60 -v brief 2>/dev/null | tail -30
exit "$fail"
