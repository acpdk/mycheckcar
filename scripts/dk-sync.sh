#!/bin/sh
set -eu

src="${1:?usage: scripts/dk-sync.sh <path to diseno-base checkout>}"
root="$(cd "$(dirname "$0")/.." && pwd)"
from="$src/compose/shared/src"
to="$root/dk/src"

rm -rf "$to"
for pair in commonMain:commonMain androidMain:androidMain iosMain:iosMain desktopMain:jvmMain; do
  source="$from/${pair%%:*}/kotlin/dev/acpdk/kit"
  target="$to/${pair##*:}/kotlin/dev/acpdk/kit"
  if [ -d "$source" ]; then
    mkdir -p "$target"
    cp "$source"/*.kt "$target/"
  fi
done
mkdir -p "$to/commonMain/composeResources/font"
cp "$from"/commonMain/composeResources/font/*.ttf "$to/commonMain/composeResources/font/"
cp "$src/web/fonts/LICENSE.txt" "$root/dk/FONTS-LICENSE.txt"

commit="$(git -C "$src" rev-parse HEAD)"
cd "$root/dk"
{
  echo "# diseno-base $commit"
  find src FONTS-LICENSE.txt -type f | LC_ALL=C sort | xargs sha256sum
} > dk.lock
echo "dk synced with diseno-base $commit"
