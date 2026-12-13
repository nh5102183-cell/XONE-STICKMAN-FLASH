#!/data/data/com.termux/files/usr/bin/bash
set -e
cd "$HOME/XONE-STICKMAN-FLASH"

ANDROID_JAR="$PWD/android.jar"

echo "[1/6] Bersihkan hasil build lama..."
rm -rf build/classes build/dex
mkdir -p build/classes build/dex

echo "[2/6] Compile Java..."
javac -source 8 -target 8 -bootclasspath "$ANDROID_JAR" \
  -d build/classes \
  app/src/main/java/com/xone/stickman/MainActivity.java

echo "[3/6] Convert DEX..."
d8 --lib "$ANDROID_JAR" --output build/dex \
  build/classes/com/xone/stickman/MainActivity.class \
  'build/classes/com/xone/stickman/MainActivity$GameView.class'

echo "[4/6] Package dengan AAPT2..."
aapt2 link \
  -o build/base.apk \
  --manifest app/src/main/AndroidManifest.xml \
  -I "$ANDROID_JAR" \
  --min-sdk-version 23 \
  --target-sdk-version 28

echo "[5/6] Masukkan DEX dan align..."
cd build
zip -q -u base.apk dex/classes.dex
zipalign -f 4 base.apk aligned.apk

echo "[6/6] Sign dan verifikasi..."
if [ ! -f debug.keystore ]; then
  keytool -genkeypair -keystore debug.keystore \
    -alias xonekey -keyalg RSA -keysize 2048 \
    -validity 10000 -storepass android -keypass android \
    -dname "CN=XONE,O=XONE,C=ID"
fi

apksigner sign --ks debug.keystore \
  --ks-key-alias xonekey \
  --ks-pass pass:android \
  --key-pass pass:android \
  --out XONE-STICKMAN-FLASH.apk aligned.apk

apksigner verify XONE-STICKMAN-FLASH.apk
echo "BUILD BERHASIL: $PWD/XONE-STICKMAN-FLASH.apk"
