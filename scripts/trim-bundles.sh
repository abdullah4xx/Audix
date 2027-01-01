#!/usr/bin/env bash
# Rebuild the two youtubedl-android AARs without the parts an audio downloader
# never loads, and leave them in libs/ for the build to pick up.
#
# Everything is done with `zip -d`, in place: an entry is removed and every other
# entry keeps the compression it shipped with. Re-zipping the runtime zips instead
# would recompress their payload and make the APK bigger, not smaller.
#
# What goes:
#   usr/lib/quickjs/libquickjs.a   a static archive inside the python bundle. Nothing
#                                  links it at runtime; it is only useful to whoever
#                                  rebuilds the bundle.
#   the whole ffmpeg payload       replaced by an audio-only build (see
#                                  scripts/build-audio-ffmpeg.sh): the shipped one
#                                  carries every video encoder and the full filter
#                                  stack, and an audio downloader needs none of it.
#
# app/build.gradle.kts uses libs/ when it is there and falls back to the Maven
# artifacts when it is not, so a plain checkout still builds.
set -euo pipefail

VER="${YOUTUBEDL_VERSION:-0.18.1}"
BASE="${YOUTUBEDL_BASE:-https://repo1.maven.org/maven2/io/github/junkfood02/youtubedl-android}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

mkdir -p "$ROOT/libs"

for artifact in library ffmpeg; do
  echo "== $artifact"
  curl -sSL --retry 3 -o "$WORK/$artifact.aar" "$BASE/$artifact/$VER/$artifact-$VER.aar"
  rm -rf "$WORK/$artifact" && mkdir -p "$WORK/$artifact"
  (cd "$WORK/$artifact" && unzip -q "$WORK/$artifact.aar")

  if [ "$artifact" = ffmpeg ]; then
    for abi in arm64-v8a armeabi-v7a; do
      echo "   $abi: building audio-only ffmpeg"
      bash "$ROOT/scripts/build-audio-ffmpeg.sh" "$abi" "$WORK/ff-$abi"
      stage="$WORK/stage-$abi"; mkdir -p "$stage/usr/lib"
      cp "$WORK/ff-$abi"/lib/*.so.* "$stage/usr/lib/"
      # the loader asks for the soname; give it the versioned file under both names
      for f in "$stage"/usr/lib/*.so.*; do
        case "$f" in *.so.*.*) base="${f%.so.*}" ;; *) continue ;; esac
        soname="$(basename "$base").so.$(basename "$f" | sed -E 's/.*\.so\.([0-9]+)\..*/\1/')"
        ln -sf "$(basename "$f")" "$stage/usr/lib/$(basename "$soname")"
        ln -sf "$(basename "$f")" "$stage/usr/lib/$(basename "$base").so"
      done
      rm -f "$WORK/ffzip-$abi.zip"
      ( cd "$stage" && zip -q -y -r "$WORK/ffzip-$abi.zip" usr )
      cp "$WORK/ff-$abi/bin/ffmpeg"  "$WORK/$artifact/jni/$abi/libffmpeg.so"
      cp "$WORK/ff-$abi/bin/ffprobe" "$WORK/$artifact/jni/$abi/libffprobe.so"
      chmod +x "$WORK/$artifact/jni/$abi/libffmpeg.so" "$WORK/$artifact/jni/$abi/libffprobe.so"
      cp "$WORK/ffzip-$abi.zip" "$WORK/$artifact/jni/$abi/libffmpeg.zip.so"
      echo "   $abi: ffmpeg payload $(stat -c %s "$WORK/ffzip-$abi.zip") bytes"
    done
  fi

  while IFS= read -r so; do
    abi="$(basename "$(dirname "$so")")"
    before="$(stat -c %s "$so")"
    zip -q -d "$so" 'usr/lib/quickjs/libquickjs.a' 2>/dev/null || true
    after="$(stat -c %s "$so")"
    echo "   $abi: $((before/1024)) KB -> $((after/1024)) KB"
  done < <(find "$WORK/$artifact/jni" -name '*.zip.so' -type f)

  # -0 keeps the already-compressed payloads alone while repacking the AAR itself
  (cd "$WORK/$artifact" && zip -q -r -0 "$ROOT/libs/$artifact-$VER-trimmed.aar" .)
  ls -l "$ROOT/libs/$artifact-$VER-trimmed.aar"
done
