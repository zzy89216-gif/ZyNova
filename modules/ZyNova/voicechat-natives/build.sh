#!/bin/sh
# Rebuild the ZyNova Android (arm64) Simple Voice Chat native libraries
# from upstream open-source code. Requires Android NDK r25 (ANDROID_NDK_HOME)
# and network access for the pinned upstream tarballs (SHA-256 checked).
set -eu
cd "$(dirname "$0")"
NDK="${ANDROID_NDK_HOME:?set ANDROID_NDK_HOME to an Android NDK r25 install}"
TC="$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin"
CC="$TC/aarch64-linux-android21-clang"
JNI="$NDK/toolchains/llvm/prebuilt/linux-x86_64/sysroot/usr/include"
OUT="../../../ZalithLauncher/src/main/jniLibs/arm64-v8a"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
cd "$WORK"
curl -fsSLO https://downloads.xiph.org/releases/opus/opus-1.5.2.tar.gz
echo "65c1d2f78b9f2fb20082c38cbe47c951ad5839345876e46941612ee87f9a7ce1  opus-1.5.2.tar.gz" | sha256sum -c -
curl -fsSL -o rnnoise.tar.gz https://github.com/xiph/rnnoise/archive/refs/tags/v0.2.tar.gz
echo "e4a17eb1493b7551f9f7781d2acc67b8847d6ed7c4b64db0fd62c017021ae1ec  rnnoise.tar.gz" | sha256sum -c -
curl -fsSLO https://downloads.xiph.org/releases/speex/speexdsp-1.2.1.tar.gz
echo "8c777343e4a6399569c72abc38a95b24db56882c83dbdb6c6424a5f4aeb54d3d  speexdsp-1.2.1.tar.gz" | sha256sum -c -
tar xzf opus-1.5.2.tar.gz; tar xzf rnnoise.tar.gz; tar xzf speexdsp-1.2.1.tar.gz
cd rnnoise-0.2
curl -fsSLO https://media.xiph.org/rnnoise/models/rnnoise_data-0b50c45.tar.gz
echo "4ac81c5c0884ec4bd5907026aaae16209b7b76cd9d7f71af582094a2f98f4b43  rnnoise_data-0b50c45.tar.gz" | sha256sum -c -
tar xzf rnnoise_data-0b50c45.tar.gz
cd "$WORK"
cmake -S opus-1.5.2 -B opus-build \
  -DCMAKE_TOOLCHAIN_FILE="$NDK/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-21 \
  -DOPUS_BUILD_SHARED_LIBRARY=OFF -DOPUS_BUILD_TESTING=OFF \
  -DOPUS_BUILD_PROGRAMS=OFF -DCMAKE_BUILD_TYPE=Release >/dev/null
cmake --build opus-build -j4 >/dev/null
SRC="$OLDPWD/jni"
mkdir -p "$OLDPWD/$OUT"
$CC -O2 -fPIC -shared -I"$JNI" -Iopus-1.5.2/include "$SRC/opus4j_jni.c" \
  opus-build/libopus.a -lm -Wl,-soname,libopus4j.so -o "$OLDPWD/$OUT/libopus4j.so"
$CC -O2 -fPIC -shared -I"$JNI" -Irnnoise-0.2/include -Irnnoise-0.2/src \
  -Iopus-1.5.2/celt -Iopus-1.5.2/include "$SRC/rnnoise4j_jni.c" \
  rnnoise-0.2/src/denoise.c rnnoise-0.2/src/rnn.c rnnoise-0.2/src/pitch.c \
  rnnoise-0.2/src/kiss_fft.c rnnoise-0.2/src/celt_lpc.c rnnoise-0.2/src/nnet.c \
  rnnoise-0.2/src/nnet_default.c rnnoise-0.2/src/parse_lpcnet_weights.c \
  rnnoise-0.2/src/rnnoise_data.c rnnoise-0.2/src/rnnoise_tables.c \
  -lm -Wl,-soname,librnnoise4j.so -o "$OLDPWD/$OUT/librnnoise4j.so"
mkdir -p speex-gen
printf '#define FLOATING_POINT 1\n#define USE_KISS_FFT 1\n#define EXPORT\n#define HAVE_STDINT_H 1\n' > speex-gen/config.h
printf '#ifndef SPEEXDSP_CONFIG_TYPES_H\n#define SPEEXDSP_CONFIG_TYPES_H\n#include <stdint.h>\ntypedef int16_t spx_int16_t;\ntypedef uint16_t spx_uint16_t;\ntypedef int32_t spx_int32_t;\ntypedef uint32_t spx_uint32_t;\n#endif\n' > speex-gen/speexdsp_config_types.h
$CC -O2 -fPIC -shared -DHAVE_CONFIG_H -I"$JNI" -Ispeex-gen \
  -Ispeexdsp-1.2.1/include -Ispeexdsp-1.2.1/libspeexdsp "$SRC/speex4j_jni.c" \
  speexdsp-1.2.1/libspeexdsp/preprocess.c speexdsp-1.2.1/libspeexdsp/filterbank.c \
  speexdsp-1.2.1/libspeexdsp/mdf.c speexdsp-1.2.1/libspeexdsp/fftwrap.c \
  speexdsp-1.2.1/libspeexdsp/kiss_fft.c speexdsp-1.2.1/libspeexdsp/kiss_fftr.c \
  speexdsp-1.2.1/libspeexdsp/smallft.c \
  -lm -Wl,-soname,libspeex4j.so -o "$OLDPWD/$OUT/libspeex4j.so"
$CC -O2 -fPIC -shared -I"$JNI" "$SRC/lame4j_jni.c" \
  -Wl,-soname,liblame4j.so -o "$OLDPWD/$OUT/liblame4j.so"
for f in "$OLDPWD/$OUT"/libopus4j.so "$OLDPWD/$OUT"/librnnoise4j.so \
         "$OLDPWD/$OUT"/libspeex4j.so "$OLDPWD/$OUT"/liblame4j.so; do
  "$TC/llvm-strip" "$f"
done
echo "Built arm64 voice chat natives into $OUT"
