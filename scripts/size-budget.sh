#!/bin/sh
set -eu

budget=3200000
apk="$(cd "$(dirname "$0")/.." && pwd)/androidApp/build/outputs/apk/release/androidApp-release-unsigned.apk"
size="$(wc -c < "$apk")"
echo "release APK: $size bytes (budget $budget)"
if [ "$size" -gt "$budget" ]; then
  echo "release APK is over budget" >&2
  exit 1
fi
