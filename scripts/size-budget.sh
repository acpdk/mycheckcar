#!/bin/sh
set -eu

root="$(cd "$(dirname "$0")/.." && pwd)"
apk="$(ls "$root"/androidApp/build/outputs/apk/release/androidApp-release*.apk | head -1)"
sdk="${ANDROID_HOME:?set ANDROID_HOME}"
aapt="$(find "$sdk/build-tools" -name aapt2 | sort | tail -1)"
[ -x "$aapt" ] || { echo "aapt2 not found in $sdk/build-tools" >&2; exit 1; }
if "$aapt" dump permissions "$apk" | grep -q "android.permission.INTERNET"; then
  mode=connected
  budget=5200000
else
  mode=standalone
  budget=3200000
fi
size="$(wc -c < "$apk")"
echo "release APK ($mode): $size bytes (budget $budget)"
if [ "$size" -gt "$budget" ]; then
  echo "release APK is over budget" >&2
  exit 1
fi
