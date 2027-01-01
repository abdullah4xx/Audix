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
