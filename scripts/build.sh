#!/usr/bin/env bash
# Build the patched Twist Cubee APK from an original 1.6.7 base APK.
# usage: ./scripts/build.sh base.apk
set -euo pipefail
BASE="${1:-base.apk}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
TOOLS="${TOOLS:-tools}"
APKTOOL_JAR="${APKTOOL_JAR:-$TOOLS/apktool.jar}"
ANDROID_JAR="${ANDROID_JAR:-$TOOLS/android.jar}"
R8_JAR="${R8_JAR:-$TOOLS/r8.jar}"

rm -rf work build
mkdir -p build/classes build/dex build/dexout build/tools

java -jar "$APKTOOL_JAR" d -f "$BASE" -o work
python3 scripts/patch_smali.py
python3 scripts/patch_smali_v2.py

javac -nowarn -source 8 -target 8 -encoding UTF-8 -cp "$ANDROID_JAR" -d build/classes $(find src -name '*.java')
(cd build/classes && rm -rf META-INF && jar cf ../stubs.jar app/twistcubee/MainActivity.class b c e h)
java -cp "$R8_JAR" com.android.tools.r8.D8 --min-api 24 --lib "$ANDROID_JAR" --lib build/stubs.jar \
  --output build/dex build/classes/app/twistcubee/tree/*.class
javac -cp "$APKTOOL_JAR" -d build/tools scripts/SmaliAssemble.java
java -cp "build/tools:$APKTOOL_JAR" SmaliAssemble work/smali build/dexout/classes.dex 24
python3 scripts/patch_arsc.py "$BASE"
python3 scripts/build_apk.py "$BASE" build/TwistCubee-1.6.7-tree-unsigned.apk
echo "OK -> build/TwistCubee-1.6.7-tree-unsigned.apk"
