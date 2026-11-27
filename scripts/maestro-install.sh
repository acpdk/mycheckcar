#!/bin/sh
set -eu

version="2.12.1"
checksum="54dbb0716425626604973cbb374c585ca30272375d9ce15177a1152765ddd9d7"
archive="$(mktemp -d)/maestro.zip"
curl -fsSL -o "$archive" "https://github.com/mobile-dev-inc/maestro/releases/download/cli-$version/maestro.zip"
echo "$checksum  $archive" | shasum -a 256 -c -
mkdir -p "$HOME/.maestro"
unzip -q -o "$archive" -d "$HOME/.maestro"
mv "$HOME/.maestro/maestro/"* "$HOME/.maestro/"
rmdir "$HOME/.maestro/maestro"
"$HOME/.maestro/bin/maestro" --version
