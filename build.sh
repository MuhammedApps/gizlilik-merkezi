#!/usr/bin/env bash
# Gizlilik Merkezi — Gradle'sız, bağımsız derleme betiği.
# Gereksinimler (Debian/Ubuntu): openjdk-21-jdk aapt apksigner zipalign dalvik-exchange android-sdk-platform-23
#   sudo apt install openjdk-21-jdk aapt apksigner zipalign dalvik-exchange libandroid-23-java android-sdk-platform-23
# Kullanım: ./build.sh            -> build/GizlilikMerkezi.apk (imzalı)
# İmza anahtarı: $KEYSTORE (varsayılan: ./release.keystore; yoksa otomatik üretilir). Kendi anahtarını kullanmak için
#   KEYSTORE=/yol/anahtar.jks KS_PASS=... KEY_ALIAS=... ./build.sh
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"
ANDROID_JAR="${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}"
KEYSTORE="${KEYSTORE:-$ROOT/release.keystore}"
KS_PASS="${KS_PASS:-gizlilik-merkezi}"
KEY_ALIAS="${KEY_ALIAS:-gizlilik}"
VERSION_NAME="$(sed -n 's/.*android:versionName="\([^"]*\)".*/\1/p' app/src/main/AndroidManifest.xml | head -1)"
VERSION_CODE="$(sed -n 's/.*android:versionCode="\([^"]*\)".*/\1/p' app/src/main/AndroidManifest.xml | head -1)"
B="$ROOT/build"
rm -rf "$B"
mkdir -p "$B/gen" "$B/classes"

echo "==> Kaynaklar paketleniyor (aapt)"
aapt package -f -m -J "$B/gen" -M app/src/main/AndroidManifest.xml -S app/src/main/res -I "$ANDROID_JAR" \
  --min-sdk-version 24 --target-sdk-version 35 --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" \
  -F "$B/resources.ap_"

echo "==> Java derleniyor (javac, Java 8 bayt kodu)"
find app/src/main/java "$B/gen" -name '*.java' > "$B/sources.txt"
javac -encoding UTF-8 -source 8 -target 8 -Xlint:-options -Xlint:unchecked -bootclasspath "$ANDROID_JAR" \
  -d "$B/classes" @"$B/sources.txt"

echo "==> DEX üretiliyor"
dalvik-exchange --dex --min-sdk-version=24 --output="$B/classes.dex" "$B/classes"

echo "==> APK birleştiriliyor"
cp "$B/resources.ap_" "$B/unsigned.apk"
( cd "$B" && aapt add unsigned.apk classes.dex >/dev/null )
zipalign -f 4 "$B/unsigned.apk" "$B/aligned.apk"

if [ ! -f "$KEYSTORE" ]; then
  echo "==> Anahtar yok; yeni bir imza anahtarı üretiliyor: $KEYSTORE"
  keytool -genkeypair -keystore "$KEYSTORE" -storepass "$KS_PASS" -keypass "$KS_PASS" -alias "$KEY_ALIAS" \
    -keyalg RSA -keysize 4096 -validity 36500 -dname "CN=Gizlilik Merkezi, O=Gizlilik Merkezi, C=TR" 2>/dev/null
fi
echo "==> İmzalanıyor (APK Signature Scheme v2/v3)"
apksigner sign --ks "$KEYSTORE" --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" --ks-key-alias "$KEY_ALIAS" \
  --out "$B/GizlilikMerkezi.apk" "$B/aligned.apk"
apksigner verify --verbose "$B/GizlilikMerkezi.apk" | head -5
echo "==> Hazır: $B/GizlilikMerkezi.apk ($(du -h "$B/GizlilikMerkezi.apk" | cut -f1))"
