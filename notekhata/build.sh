#!/bin/bash
set -euo pipefail
export JAVA_HOME=/home/hatch/jdk17; export PATH=$JAVA_HOME/bin:$PATH
ROOT=$HOME/workspace/study-notes; APP=$ROOT/apk
BT=/home/hatch/Android/build-tools/34.0.0; AJ=/home/hatch/Android/platforms/android-34/android.jar
B=$APP/build; rm -rf "$B"; mkdir -p "$B/dex" "$B/classes" "$B/gen"
if [ ! -f "$APP/debug.keystore" ]; then
 keytool -genkeypair -keystore "$APP/debug.keystore" -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -storepass android -keypass android -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
fi
$BT/aapt2 compile --dir "$APP/res" -o "$B/compiled.zip"
$BT/aapt2 link -o "$B/unsigned.apk" -I "$AJ" --java "$B/gen" --manifest "$APP/AndroidManifest.xml" --version-code 333 --version-name 11.47.0 "$B/compiled.zip"
javac -encoding UTF-8 -source 17 -target 17 -cp "$AJ" -d "$B/classes" $(find "$APP/src" "$B/gen" -name "*.java")
cd "$B/classes" && jar cf "$B/app.jar" . && cd "$ROOT"
$BT/d8 --lib "$AJ" --output "$B/dex" "$B/app.jar"
python3 - "$B" <<'PY'
import zipfile,shutil,sys,os
b=sys.argv[1]; shutil.copy(b+"/unsigned.apk",b+"/with-dex.apk")
with zipfile.ZipFile(b+"/with-dex.apk","a",zipfile.ZIP_DEFLATED) as z: z.write(b+"/dex/classes.dex","classes.dex")
print("dex",os.path.getsize(b+"/dex/classes.dex"))
PY
$BT/zipalign -f 4 "$B/with-dex.apk" "$B/aligned.apk"
$BT/apksigner sign --ks "$APP/debug.keystore" --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --out "$ROOT/notekhata-11.47.0.apk" "$B/aligned.apk"
echo BUILD_OK
$BT/aapt2 dump badging "$ROOT/notekhata-11.47.0.apk" | sed -n '1,8p'
$BT/apksigner verify "$ROOT/notekhata-11.47.0.apk" && echo SIGN_OK
sha256sum "$ROOT/notekhata-11.47.0.apk"; ls -l "$ROOT/notekhata-11.47.0.apk"
