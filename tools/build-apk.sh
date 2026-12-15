#!/usr/bin/env bash
# Build APK tanpa Gradle/Android Studio (dipakai di server kerja). Untuk build biasa pakai Gradle: ./gradlew assembleRelease
# Butuh: aapt2, javac (JDK 17+), dalvik-exchange (dx) atau d8, zipalign, apksigner,
# FRAMEWORK=android.jar/framework-res (API 34), CP=jar kelas Android untuk javac.
# Pemakaian: FRAMEWORK=... CP=... KS=kunci.jks KS_PASS=... KS_ALIAS=... tools/build-apk.sh out.apk
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="${1:-$ROOT/build/app.apk}"
APP="$ROOT/app/src/main"
EXPECT_SHA=c0e19dcbfa8b5f5c87aa0c32f3c732454d6ff7362d8a475c4b475ee6d662dc9a
GOT_SHA=$(sha256sum "$APP/res/raw/quotes.txt" | cut -d' ' -f1)
if [ "$GOT_SHA" != "$EXPECT_SHA" ]; then
  echo "BERHENTI: quotes.txt berubah ($GOT_SHA). Data ayat/hadis tidak boleh diubah tanpa verifikasi ulang." >&2
  exit 1
fi
VC=$(grep -oP "versionCode \K[0-9]+" "$ROOT/app/build.gradle")
VN=$(grep -oP "versionName '\K[^']+" "$ROOT/app/build.gradle")
mkdir -p "$(dirname "$OUT")"
W="$ROOT/build/manual"; rm -rf -- "$W"; mkdir -p "$W/gen" "$W/obj" "$W/dex"
sed "s#<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\">#<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\" package=\"id.faracreative.widgetayat\">#" "$APP/AndroidManifest.xml" > "$W/AndroidManifest.xml"
aapt2 compile --dir "$APP/res" -o "$W/res.zip"
aapt2 link -I "$FRAMEWORK" --manifest "$W/AndroidManifest.xml" -A "$APP/assets" \
  --rename-manifest-package id.faracreative.widgetayat --version-code "$VC" --version-name "$VN" \
  --min-sdk-version 26 --target-sdk-version 34 --java "$W/gen" -o "$W/base.apk" "$W/res.zip"
find "$APP/java" "$W/gen" -name '*.java' > "$W/srcs.txt"
javac -nowarn --release 8 -encoding UTF-8 -cp "$CP" -d "$W/obj" @"$W/srcs.txt"
dalvik-exchange --dex --min-sdk-version=26 --output="$W/dex/classes.dex" "$W/obj"
cp "$W/base.apk" "$W/unsigned.apk"
(cd "$W/dex" && zip -q -j "$W/unsigned.apk" classes.dex)
zipalign -f -p 4 "$W/unsigned.apk" "$W/aligned.apk"
apksigner sign --ks "$KS" --ks-pass "pass:$KS_PASS" --ks-key-alias "$KS_ALIAS" --out "$OUT" "$W/aligned.apk"
apksigner verify "$OUT" && echo "OK: $OUT (v$VN, kode $VC)"
