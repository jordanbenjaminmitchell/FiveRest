#!/bin/bash
set -euo pipefail
sdk="${ANDROID_HOME:?Set ANDROID_HOME}"
jar="$sdk/platforms/android-35/android.jar"
export PATH="$sdk/build-tools/35.0.0:$PATH"
mkdir -p build
cd build
mkdir -p classes dex test
javac -d test ../Session.java ../Test.java
java -ea -cp test work.fiverest.timer.Test
aapt2 compile --dir ../res -o resources.zip
aapt2 link -I "$jar" --manifest ../AndroidManifest.xml -o base.apk resources.zip
javac --release 8 -encoding UTF-8 -cp "$jar" -d classes ../Main.java ../Session.java
d8 --lib "$jar" --min-api 26 --output dex classes/work/fiverest/timer/*.class
zip -j base.apk dex/classes.dex
zipalign -f 4 base.apk aligned.apk
if [ ! -f local.jks ]; then
  keytool -genkeypair -keystore local.jks -storepass android -keypass android -alias timer -keyalg RSA -keysize 2048 -validity 10000 -dname CN=FiveRest
fi
apksigner sign --ks local.jks --ks-pass pass:android --out FiveRest.apk aligned.apk
apksigner verify --verbose FiveRest.apk
aapt dump badging FiveRest.apk | grep -E 'package:|launchable-activity:'
sha256sum FiveRest.apk > FiveRest.apk.sha256
