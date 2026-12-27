#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
b=${BUILD_TOOLS:-${ANDROID_HOME:-}/build-tools/35.0.0}
sdk=${ANDROID_JAR:-${ANDROID_HOME:-}/platforms/android-35/android.jar}
[[ -f $sdk && -x $b/aapt2 ]] || { echo "Check Android SDK paths"; exit 1; }
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
libs=()
cp="$sdk"
for m in api provider shared aidl; do
    curl -fsSL "https://repo.maven.apache.org/maven2/dev/rikka/shizuku/$m/13.1.5/$m-13.1.5.aar" -o "$out/$m.aar"
done
for f in com/android/tools/r8/8.7.18/r8-8.7.18.jar androidx/annotation/annotation/1.3.0/annotation-1.3.0.jar; do
    curl -fsSL "https://dl.google.com/dl/android/maven2/$f" -o "$out/${f##*/}"
done
cp="$cp:$out/annotation-1.3.0.jar"
(cd "$out" && shasum -a 256 -c -) < deps.sha256
for m in api provider shared aidl; do
    unzip -p "$out/$m.aar" classes.jar > "$out/$m.jar"
    libs+=("$out/$m.jar")
    cp="$cp:$out/$m.jar"
done
javac --release 11 -encoding UTF-8 -cp "$cp" -d "$out/classes" Main.java Worker.java Switch.java
jar cf "$out/app.jar" -C "$out/classes" .
java -cp "$out/r8-8.7.18.jar" com.android.tools.r8.D8 --min-api 35 --lib "$sdk" --output "$out" "$out/app.jar" "${libs[@]}"
"$b/aapt2" compile --dir res -o "$out/res.zip"
"$b/aapt2" link -I "$sdk" --manifest AndroidManifest.xml -o "$out/app.apk" "$out/res.zip"
mkdir "$out/assets"
cp THIRD_PARTY_LICENSES "$out/assets/"
(cd "$out" && zip -q app.apk classes.dex assets/THIRD_PARTY_LICENSES)
"$b/zipalign" -f 4 "$out/app.apk" "$out/aligned.apk"
mv "$out/aligned.apk" Android-Assistant-Switcher-unsigned.apk
