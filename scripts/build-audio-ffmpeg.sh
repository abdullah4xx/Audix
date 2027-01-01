#!/usr/bin/env bash
# Build an audio-only ffmpeg for one Android ABI.
#
# The bundled one carries every video encoder (AV1, HEVC, VP9, H.264) plus the
# whole filter stack, which is most of the 35 MB. An audio downloader needs to
# demux what yt-dlp downloaded, decode it, re-encode to m4a/mp3/opus, and convert
# a thumbnail to jpg. That is the set enabled below.
#
# usage: build-audio-ffmpeg.sh <abi> <outdir>
#   <abi>     arm64-v8a | armeabi-v7a
#   <outdir>  receives bin/ffmpeg, bin/ffprobe and lib/*.so
set -euo pipefail

ABI="${1:?abi}"
OUT="${2:?outdir}"
FFMPEG_VERSION="${FFMPEG_VERSION:-7.1.1}"
API="${ANDROID_API:-24}"

case "$ABI" in
  arm64-v8a)   ARCH=aarch64; CPU=armv8-a; TRIPLE=aarch64-linux-android ;;
  armeabi-v7a) ARCH=arm;     CPU=armv7-a; TRIPLE=armv7a-linux-androideabi ;;
  # host is for the CI check that runs the same build natively: same codecs,
  # same flags, so a conversion that works here works on the device build.
  host)        ARCH=x86_64;  CPU=x86-64;  TRIPLE= ;;
  *) echo "unsupported abi $ABI"; exit 1 ;;
esac

WORK="$(mktemp -d)"; trap 'rm -rf "$WORK"' EXIT
DEPS="$WORK/deps"; mkdir -p "$DEPS" "$OUT/bin" "$OUT/lib"
CFLAGS_COMMON="-O2 -fPIC"

if [ "$ABI" = host ]; then
  CC="${CC:-cc}"
  CROSS_FLAGS=()
else
  SDK="${ANDROID_HOME:-/usr/local/lib/android/sdk}"
  NDK="${ANDROID_NDK_HOME:-$(ls -d "$SDK"/ndk/* 2>/dev/null | sort -V | tail -1)}"
  [ -d "$NDK" ] || { echo "no NDK found under $SDK"; exit 1; }
  TOOLCHAIN="$NDK/toolchains/llvm/prebuilt/linux-x86_64"
  CC="$TOOLCHAIN/bin/${TRIPLE}${API}-clang"
  [ -x "$CC" ] || { echo "no compiler at $CC"; exit 1; }
  CFLAGS_COMMON="$CFLAGS_COMMON -DANDROID"
  CROSS_FLAGS=(
    --target-os=android --arch="$ARCH" --cpu="$CPU" --enable-cross-compile
    --sysroot="$TOOLCHAIN/sysroot"
    --cc="$CC" --cxx="$CC"++ --ar="$TOOLCHAIN/bin/llvm-ar"
    --ranlib="$TOOLCHAIN/bin/llvm-ranlib" --strip="$TOOLCHAIN/bin/llvm-strip" --nm="$TOOLCHAIN/bin/llvm-nm"
  )
fi

export CC
export PKG_CONFIG_PATH="$DEPS/lib/pkgconfig" PKG_CONFIG_LIBDIR="$DEPS/lib/pkgconfig"

# ---- lame (mp3 encoder) ----
if [ ! -f "$DEPS/lib/libmp3lame.a" ]; then
  curl -sSL --retry 5 --retry-all-errors --retry-delay 3 -o "$WORK/lame.tar.gz" https://downloads.sourceforge.net/project/lame/lame/3.100/lame-3.100.tar.gz
  tar -xzf "$WORK/lame.tar.gz" -C "$WORK"
  host_arg=(); [ -n "$TRIPLE" ] && host_arg=(--host="$TRIPLE")
  ( cd "$WORK/lame-3.100" && ./configure "${host_arg[@]}" --prefix="$DEPS" \
      --disable-shared --enable-static --disable-frontend \
      CFLAGS="$CFLAGS_COMMON" >/dev/null && make -j"$(nproc)" >/dev/null && make install >/dev/null )
  echo "lame built"
fi

# ---- opus (opus encoder) ----
if [ ! -f "$DEPS/lib/libopus.a" ]; then
  curl -sSL --retry 5 --retry-all-errors --retry-delay 3 -o "$WORK/opus.tar.gz" https://downloads.xiph.org/releases/opus/opus-1.4.tar.gz
  tar -xzf "$WORK/opus.tar.gz" -C "$WORK"
  ( cd "$WORK/opus-1.4" && ./configure "${host_arg[@]}" --prefix="$DEPS" \
      --disable-shared --enable-static --disable-doc --disable-extra-programs \
      CFLAGS="$CFLAGS_COMMON" >/dev/null && make -j"$(nproc)" >/dev/null && make install >/dev/null )
  echo "opus built"
fi

# ---- ffmpeg ----
# ffmpeg.org resets the connection from GitHub runners often enough to matter;
# the release tarball on GitHub is the same source.
curl -sSL --retry 5 --retry-all-errors --retry-delay 3 -o "$WORK/ffmpeg.tar.gz" \
  "https://github.com/FFmpeg/FFmpeg/archive/refs/tags/n$FFMPEG_VERSION.tar.gz"
tar -xzf "$WORK/ffmpeg.tar.gz" -C "$WORK"
cd "$WORK/FFmpeg-n$FFMPEG_VERSION"

./configure \
  --prefix="$OUT" \
  "${CROSS_FLAGS[@]}" \
  --enable-shared --disable-static --disable-doc --disable-debug --disable-autodetect \
  --enable-ffmpeg --enable-ffprobe --disable-ffplay \
  --disable-everything \
  --enable-avcodec --enable-avformat --enable-avutil --enable-swresample \
  --enable-avfilter --enable-swscale \
  --enable-protocol=file,pipe,data,crypto \
  --enable-demuxer=mov,matroska,mp3,ogg,wav,aac,flac,image2,image2pipe,png_pipe,mjpeg,webp_pipe,concat \
  --enable-muxer=mp4,ipod,mp3,ogg,opus,adts,wav,flac,image2 \
  --enable-decoder=aac,aac_latm,mp3,mp3float,opus,vorbis,flac,alac,pcm_s16le,pcm_s24le,pcm_s32le,pcm_f32le,mjpeg,png,webp \
  --enable-encoder=aac,libmp3lame,libopus,mjpeg \
  --enable-parser=aac,mpegaudio,opus,vorbis,flac,png \
  --enable-filter=aresample,anull,aformat,format,scale,null,copy \
  --enable-libmp3lame --enable-libopus \
  --enable-zlib \
  --extra-cflags="$CFLAGS_COMMON -I$DEPS/include" \
  --extra-ldflags="-L$DEPS/lib" --pkg-config-flags="--static" \
  --extra-libs="-lmp3lame -lopus -lm" \
  > "$WORK/configure.log" 2>&1 || { echo "configure failed"; tail -30 "$WORK/configure.log"; exit 1; }

make -j"$(nproc)" > "$WORK/make.log" 2>&1 || { echo "make failed"; tail -40 "$WORK/make.log"; exit 1; }
make install > /dev/null 2>&1

cp "$OUT/bin/ffmpeg" "$OUT/bin/ffprobe" "$OUT/bin/" 2>/dev/null || true
echo "built $ABI: $(du -sh "$OUT" | cut -f1)"
ls -l "$OUT/bin" "$OUT/lib" | head -20
