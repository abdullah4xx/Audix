#!/usr/bin/env bash
# Rebuild the two youtubedl-android AARs with the parts an audio downloader never
# touches removed, and drop them in libs/ for the build to pick up.
#
# What goes:
#   libquickjs.a  - a static archive inside the python bundle. Nothing links it at
#                   runtime; it is only useful to whoever rebuilds the bundle.
#
# The AARs are the same version Gradle would fetch; only their inner zips differ.
# app/build.gradle.kts uses libs/ when it exists and falls back to Maven when it
# does not, so a plain `./gradlew` checkout still builds.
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
    rm -rf "$WORK/inner" && mkdir -p "$WORK/inner"
    (cd "$WORK/inner" && unzip -q "$so")
    before="$(du -sb "$WORK/inner" | cut -f1)"

    find "$WORK/inner" -name '*.a' -delete          # static archives: never loaded
    find "$WORK/inner" -name '__pycache__' -type d -prune -exec rm -rf {} + 2>/dev/null || true

    after="$(du -sb "$WORK/inner" | cut -f1)"
    echo "   $abi: $((before/1024)) KB -> $((after/1024)) KB"
    (cd "$WORK/inner" && zip -qr "$so" .)
  done < <(find "$WORK/$artifact/jni" -name '*.zip.so' -type f)

  (cd "$WORK/$artifact" && zip -qr "$ROOT/libs/$artifact-$VER-trimmed.aar" .)
  ls -l "$ROOT/libs/$artifact-$VER-trimmed.aar"
done
