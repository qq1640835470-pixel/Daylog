#!/bin/bash
set -eu
sdk=${SDK:-/tmp/sdk}
bt=$sdk/android-15
lib=$sdk/android-35/android.jar
out=$(mktemp -d)
mkdir -p "$out/res/drawable" "$out/assets"
cp icon.xml "$out/res/drawable/"
cp index.html "$out/assets/"
java -jar "$sdk/ecj.jar" -1.8 -proc:none -bootclasspath "$lib:$bt/core-lambda-stubs.jar" -d "$out" Main.java Sync.java
"$bt/d8" --min-api 26 --lib "$lib" --output "$out" "$out"/life/xyy/daylog/*.class
"$bt/aapt" package -f -M AndroidManifest.xml -S "$out/res" -A "$out/assets" -I "$lib" -F "$out/app.apk"
zip -jq "$out/app.apk" "$out/classes.dex"
"$bt/zipalign" -f 4 "$out/app.apk" "$out/aligned.apk"
key=${KEYSTORE:-$HOME/daylog.jks}
if [ ! -f "$key" ]; then keytool -genkeypair -keystore "$key" -alias daylog -keyalg RSA -keysize 3072 -validity 10000 -dname CN=Daylog -storepass:env STOREPASS; fi
"$bt/apksigner" sign --ks "$key" --ks-pass env:STOREPASS --out Daylog.apk "$out/aligned.apk"
"$bt/apksigner" verify --verbose Daylog.apk
