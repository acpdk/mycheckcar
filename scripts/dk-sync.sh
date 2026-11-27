#!/bin/sh
set -eu

src="${1:?usage: scripts/dk-sync.sh <path to diseno-base checkout>}"
root="$(cd "$(dirname "$0")/.." && pwd)"
kit="$root/dk/src/commonMain/kotlin/dev/acpdk/kit"
fonts="$root/dk/src/commonMain/composeResources/font"

rm -rf "$kit" "$fonts"
mkdir -p "$kit" "$fonts"
cp "$src"/compose/shared/src/commonMain/kotlin/dev/acpdk/kit/*.kt "$kit/"
cp "$src"/compose/shared/src/commonMain/composeResources/font/*.ttf "$fonts/"
cp "$src/web/fonts/LICENSE.txt" "$root/dk/FONTS-LICENSE.txt"

commit="$(git -C "$src" rev-parse HEAD)"
cd "$root/dk"
{
  echo "# diseno-base $commit"
  find src FONTS-LICENSE.txt -type f | LC_ALL=C sort | xargs sha256sum
} > dk.lock
echo "dk synced with diseno-base $commit"
