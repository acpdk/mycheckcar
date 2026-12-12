#!/bin/sh
# Scans the whole git history for secrets with a pinned, checksum-verified gitleaks.
set -eu

version="8.30.1"
checksum="551f6fc83ea457d62a0d98237cbad105af8d557003051f41f3e7ca7b3f2470eb"
dir="$(mktemp -d)"
curl -fsSL -o "$dir/gitleaks.tar.gz" "https://github.com/gitleaks/gitleaks/releases/download/v$version/gitleaks_${version}_linux_x64.tar.gz"
echo "$checksum  $dir/gitleaks.tar.gz" | shasum -a 256 -c -
tar -xzf "$dir/gitleaks.tar.gz" -C "$dir" gitleaks
"$dir/gitleaks" git --redact --no-banner --log-opts="--all" .
