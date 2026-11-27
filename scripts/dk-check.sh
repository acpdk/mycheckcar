#!/bin/sh
set -eu

cd "$(dirname "$0")/../dk"
expected="$(tail -n +2 dk.lock)"
actual="$(find src FONTS-LICENSE.txt -type f | LC_ALL=C sort | xargs sha256sum)"
if [ "$expected" != "$actual" ]; then
  echo "dk/ differs from dk.lock: run scripts/dk-sync.sh <diseno-base> instead of editing it" >&2
  exit 1
fi
