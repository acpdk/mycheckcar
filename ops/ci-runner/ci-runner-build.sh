#!/bin/sh
# Construye localhost/ci-runner:latest con la última versión del runner,
# verificando el SHA-256 que GitHub publica en las notas de la release.
set -eu
uid="$(id -u ghrunner)"
rel="$(curl -fsS https://api.github.com/repos/actions/runner/releases/latest)"
version="$(printf '%s' "$rel" | jq -r .tag_name | sed 's/^v//')"
sha="$(printf '%s' "$rel" | jq -r .body | sed -n 's/.*<!-- BEGIN SHA linux-x64 -->\([0-9a-f]\{64\}\)<!-- END SHA linux-x64 -->.*/\1/p' | head -1)"
[ -n "$version" ] && [ -n "$sha" ] || { echo "no pude leer la versión o el SHA del runner" >&2; exit 1; }
echo "runner ${version} (${sha})"
runuser -u ghrunner -- env HOME=/home/ghrunner XDG_RUNTIME_DIR="/run/user/${uid}" \
  podman --cgroup-manager=cgroupfs --events-backend=file build --pull=newer \
    --build-arg RUNNER_VERSION="$version" --build-arg RUNNER_SHA256="$sha" \
    -t localhost/ci-runner:latest /etc/ci-runner/image
runuser -u ghrunner -- env HOME=/home/ghrunner XDG_RUNTIME_DIR="/run/user/${uid}" \
  podman --cgroup-manager=cgroupfs --events-backend=file image prune -f >/dev/null
