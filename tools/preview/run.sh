#!/bin/sh
# Draws the app's screens, after a build: sh tools/preview/run.sh /private/tmp/soovee-tv
set -e
cd "$(dirname "$0")/../.."
JDK="/Applications/Android Studio.app/Contents/jbr/Contents/Home/bin"
BUILT="app/build/intermediates/javac/debug/compileDebugJavaWithJavac/classes:$HOME/Library/Android/sdk/platforms/android-34/android.jar"
OUT="$1"; mkdir -p "$OUT/classes"
"$JDK/javac" -nowarn -d "$OUT/classes" -cp "$BUILT" tools/preview/TvPreview.java
"$JDK/java" -Djava.awt.headless=true -cp "$OUT/classes:$BUILT" online.soovee.tv.TvPreview "$OUT"
