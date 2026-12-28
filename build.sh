#!/usr/bin/env bash
# Native build for the ARM64 Ubuntu environment. No Gradle or runtime libraries.
set -euo pipefail
cd "$(dirname "$0")"
SDK=${SDK:-"$PWD/../.movecheck-sdk"}
mkdir -p "$SDK"
SDK=$(realpath "$SDK")
if [ ! -x "$SDK/usr/bin/aapt2" ] || [ ! -f "$SDK/usr/share/android-framework-res/framework-res.apk" ]; then
    (cd "$SDK" && python3 "$OLDPWD/tools/deps.py" \
        openjdk-17-jre-headless libandroid-23-java libpng16-16t64 libprotobuf32t64 aapt \
        android-libaapt android-libandroidfw android-libbacktrace android-libbase android-libcutils \
        android-liblog android-libutils android-libziparchive apksigner libapksig-java zipalign \
        libzopfli1 dalvik-exchange android-framework-res)
fi
export JAVA_HOME=$SDK/usr/lib/jvm/java-17-openjdk-arm64
export PATH=$JAVA_HOME/bin:$SDK/usr/bin:$PATH
export LD_LIBRARY_PATH=$SDK/usr/lib:$SDK/usr/lib/aarch64-linux-gnu:$SDK/usr/lib/aarch64-linux-gnu/android
export LIB=$SDK/usr/share/java
OUT=build
mkdir -p "$OUT/classes"
aapt2 compile --dir res -o "$OUT/resources.zip"
aapt2 link -o "$OUT/base.apk" -I "$SDK/usr/share/android-framework-res/framework-res.apk" --java "$OUT/gen" --manifest AndroidManifest.xml "$OUT/resources.zip"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -Xlint:-options -source 8 -target 8 -g:none -cp "$LIB/com.android.android-23.jar" -d "$OUT/classes" src/local/movecheck/calendar/*.java "$OUT/gen/local/movecheck/calendar/R.java"
java -cp "$LIB/com.android.dx.jar" com.android.dx.command.Main --dex --min-sdk-version=26 --output="$OUT/classes.dex" "$OUT/classes"
mkdir -p "$OUT/test"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -cp "$OUT/classes:$LIB/com.android.android-23.jar" -d "$OUT/test" test/CalendarTest.java
java -ea -cp "$OUT/test:$OUT/classes:$LIB/com.android.android-23.jar" local.movecheck.calendar.CalendarTest
(cd "$OUT" && aapt add base.apk classes.dex)
zipalign -f 4 "$OUT/base.apk" "$OUT/aligned.apk"

SECRETS="${HOME}/.local/share/movecheck"
umask 077
mkdir -p "$SECRETS"
if [ ! -f "$SECRETS/release.p12" ]; then
    if [ ! -f "$SECRETS/pass" ]; then
        python3 -c 'import secrets; print(secrets.token_urlsafe(32))' > "$SECRETS/pass"
    fi
    keytool -genkeypair -alias movecheck -keystore "$SECRETS/release.p12" -storetype PKCS12 \
        -keyalg RSA -keysize 2048 -validity 14610 -dname "CN=MoveCheck Local" \
        -storepass:file "$SECRETS/pass" -noprompt
fi
java -cp "$LIB/*" com.android.apksigner.ApkSignerTool sign --ks "$SECRETS/release.p12" \
    --ks-pass "file:$SECRETS/pass" --ks-key-alias movecheck --v4-signing-enabled false \
    --out "$OUT/movecheck.apk" "$OUT/aligned.apk"
java -cp "$LIB/*" com.android.apksigner.ApkSignerTool verify --verbose "$OUT/movecheck.apk"
zipalign -c 4 "$OUT/movecheck.apk"
aapt dump permissions "$OUT/movecheck.apk"
wc -c "$OUT/movecheck.apk"
