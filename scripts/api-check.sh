#!/bin/sh
set -eu

cd "$(dirname "$0")/.."
expected="$(sed -n 2p openapi.lock | cut -d' ' -f1)"
actual="$(sha256sum openapi.json | cut -d' ' -f1)"
if [ "$expected" != "$actual" ]; then
  echo "openapi.json differs from openapi.lock: copy it from the backend tag and update the lock" >&2
  exit 1
fi
