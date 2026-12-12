#!/bin/sh
# Fails if the release APK asks for network access or is over its size budget.
set -eu

root="$(cd "$(dirname "$0")/.." && pwd)"
apk="$(ls "$root"/androidApp/build/outputs/apk/release/androidApp-release*.apk | head -1)"
sdk="${ANDROID_HOME:?set ANDROID_HOME}"
aapt="$(find "$sdk/build-tools" -name aapt2 | sort | tail -1)"
[ -x "$aapt" ] || { echo "aapt2 not found in $sdk/build-tools" >&2; exit 1; }
if "$aapt" dump permissions "$apk" | grep -q "android.permission.INTERNET"; then
  echo "the release APK asks for INTERNET: MyCheckCar keeps every record on the phone and has no network code" >&2
  exit 1
fi
budget=3500000
size="$(wc -c < "$apk")"
echo "release APK: $size bytes (budget $budget)"
if [ "$size" -gt "$budget" ]; then
  echo "release APK is over budget" >&2
  exit 1
fi
