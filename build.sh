#!/usr/bin/env bash
# Build SlotMuse tanpa Gradle: aapt2 -> javac -> d8 -> zipalign -> apksigner.
# Butuh: JDK 17+, Android SDK dengan build-tools 35 dan platform android-35.
# Variabel: ANDROID_SDK (default ~/workspace/android-sdk)
set -euo pipefail
cd "$(dirname "$0")"

VERSION=$(sed -n 's/.*android:versionName="\([^"]*\)".*/\1/p' AndroidManifest.xml | head -n 1)
APK="SlotMuse-v${VERSION}.apk"

SDK="${ANDROID_SDK:-$HOME/workspace/android-sdk}"
BT="$SDK/build-tools/35.0.0"
ANDROID_JAR="$SDK/platforms/android-35/android.jar"
OUT="build"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"

echo "== aapt2 compile/link =="
"$BT/aapt2" compile --dir res -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/slotmuse-unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  --java "$OUT/gen" \
  "$OUT/res.zip"

echo "== javac =="
find src "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
javac --release 8 -encoding UTF-8 \
  -classpath "$ANDROID_JAR" \
  -d "$OUT/classes" @"$OUT/sources.txt"

echo "== d8 =="
"$BT/d8" --min-api 28 --lib "$ANDROID_JAR" \
  --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')

echo "== kemas + zipalign =="
cp "$OUT/slotmuse-unsigned.apk" "$OUT/slotmuse-unaligned.apk"
(cd "$OUT/dex" && zip -q ../slotmuse-unaligned.apk classes.dex)
"$BT/zipalign" -f -p 4 "$OUT/slotmuse-unaligned.apk" "$OUT/slotmuse-aligned.apk"

echo "== tanda tangan =="
if [ ! -f keystore/slotmuse.keystore ]; then
  mkdir -p keystore
  keytool -genkeypair -keystore keystore/slotmuse.keystore \
    -alias slotmuse -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "${KEYSTORE_PASS:-slotmuse-pakgun}" \
    -keypass "${KEYSTORE_PASS:-slotmuse-pakgun}" \
    -dname "CN=SlotMuse PakGun, O=PakGun, C=ID"
fi
"$BT/apksigner" sign --ks keystore/slotmuse.keystore \
  --ks-pass "pass:${KEYSTORE_PASS:-slotmuse-pakgun}" \
  --key-pass "pass:${KEYSTORE_PASS:-slotmuse-pakgun}" \
  --out "$APK" "$OUT/slotmuse-aligned.apk"
"$BT/apksigner" verify --verbose "$APK"
ls -lh "$APK"
