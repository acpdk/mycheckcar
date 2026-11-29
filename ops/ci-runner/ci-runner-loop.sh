#!/bin/sh
# Lo lanza systemd como root, una vez por trabajo. El token de GitHub solo
# lo lee este proceso; el contenedor recibe una configuración JIT de un solo
# uso y corre como ghrunner sin privilegios.
set -eu
. /etc/ci-runner/env

token="$(cat /etc/ci-runner/token)"
api="https://api.github.com/repos/${REPO}"
auth="Authorization: Bearer ${token}"
uid="$(id -u ghrunner)"
fail() { echo "$1" >&2; sleep 60; exit 1; }

private="$(curl -fsS -H "$auth" -H "Accept: application/vnd.github+json" "$api" | jq -r .private)" \
  || fail "no pude consultar ${REPO} en GitHub"
[ "$private" = "true" ] || fail "${REPO} no es privado: no arranco el runner"

name="vps-$(date +%Y%m%d-%H%M%S)"
body="$(jq -nc --arg n "$name" --arg l "$LABELS" \
  '{name: $n, runner_group_id: 1, labels: ($l | split(",")), work_folder: "_work"}')"
jit="$(curl -fsS -X POST -H "$auth" -H "Accept: application/vnd.github+json" \
  -H "X-GitHub-Api-Version: 2022-11-28" -d "$body" \
  "$api/actions/runners/generate-jitconfig" | jq -r .encoded_jit_config)" \
  || fail "GitHub no me dio configuración JIT"
[ -n "$jit" ] && [ "$jit" != null ] || fail "configuración JIT vacía"
unset token auth

cache=/home/ghrunner/cache
exec runuser -u ghrunner -- env HOME=/home/ghrunner XDG_RUNTIME_DIR="/run/user/${uid}" JIT_CONFIG="$jit" \
  podman --cgroup-manager=cgroupfs --events-backend=file run --rm --name ci-runner \
    --cgroups=disabled \
    --userns=keep-id:uid=1001,gid=1001 \
    --network=slirp4netns:allow_host_loopback=false \
    --dns=1.1.1.1 --dns=9.9.9.9 \
    --cap-drop=all --security-opt=no-new-privileges \
    --env JIT_CONFIG \
    -v "${cache}/gradle:/home/runner/.gradle" \
    -v "${cache}/konan:/home/runner/.konan" \
    -v "${cache}/android-sdk:/opt/android-sdk" \
    -v "${cache}/toolcache:/opt/hostedtoolcache" \
    localhost/ci-runner:latest
