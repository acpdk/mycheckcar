#!/bin/sh
# Instala en el VPS un runner efímero y sin privilegios de GitHub Actions
# para acpdk/mycheckcar. Ejecútalo como root desde esta carpeta:
#   sudo sh install.sh
# Es idempotente: volver a lanzarlo actualiza ficheros y reconstruye la imagen.
set -eu

REPO="${REPO:-acpdk/mycheckcar}"
LABELS="${LABELS:-self-hosted,linux,x64,mycheckcar}"
here="$(cd "$(dirname "$0")" && pwd)"

[ "$(id -u)" = 0 ] || { echo "ejecútalo con sudo" >&2; exit 1; }
[ "$(uname -m)" = x86_64 ] || { echo "hace falta un VPS x86_64: aapt2 y Kotlin/Native no tienen build para $(uname -m)" >&2; exit 1; }
. /etc/os-release
case "$VERSION_ID" in 24.04|24.10|25.04|25.10|26.04) ;; *) echo "probado en Ubuntu 24.04 o posterior; sigo bajo tu responsabilidad ($PRETTY_NAME)" >&2 ;; esac

mem_mb="$(awk '/MemTotal/ {print int($2/1024)}' /proc/meminfo)"
cpus="$(nproc)"
[ "$mem_mb" -ge 3500 ] || { echo "${mem_mb} MB de RAM no bastan ni en modo pequeño (mínimo 4 GB)" >&2; exit 1; }
small=0
[ "$mem_mb" -ge 7000 ] || small=1
if [ "$small" = 1 ]; then
  echo "modo pequeño (${mem_mb} MB, ${cpus} CPU): 1 núcleo, Gradle con 1 worker y 1,5 GB de heap, swap de apoyo"
fi
free_gb="$(df -BG --output=avail /home | tail -1 | tr -dc 0-9)"
[ "$free_gb" -ge 20 ] || echo "aviso: ${free_gb} GB libres en /home; las cachés ocupan 10-15 GB" >&2

echo "== paquetes"
apt-get update -qq
apt-get install -y -qq podman slirp4netns uidmap fuse-overlayfs jq curl nftables >/dev/null

echo "== usuario ghrunner (sin sudo, sin contraseña, sin shell)"
if ! id ghrunner >/dev/null 2>&1; then
  useradd --create-home --shell /usr/sbin/nologin ghrunner
fi
passwd -l ghrunner >/dev/null
gpasswd -d ghrunner sudo >/dev/null 2>&1 || true
gpasswd -d ghrunner docker >/dev/null 2>&1 || true
grep -q '^ghrunner:' /etc/subuid || usermod --add-subuids 300000-365535 ghrunner
grep -q '^ghrunner:' /etc/subgid || usermod --add-subgids 300000-365535 ghrunner
chmod 700 /home/ghrunner
loginctl enable-linger ghrunner
uid="$(id -u ghrunner)"
i=0; while [ ! -d "/run/user/${uid}" ] && [ "$i" -lt 20 ]; do sleep 1; i=$((i + 1)); done
[ -d "/run/user/${uid}" ] || { echo "no apareció /run/user/${uid} (loginctl enable-linger)" >&2; exit 1; }

for d in gradle konan android-sdk toolcache; do
  install -d -o ghrunner -g ghrunner -m 700 "/home/ghrunner/cache/$d"
done

if [ "$small" = 1 ]; then
  echo "== swap y Gradle para poca memoria"
  swap_mb="$(awk '/SwapTotal/ {print int($2/1024)}' /proc/meminfo)"
  if [ "$swap_mb" -lt 3000 ] && [ ! -e /swapfile-ci ]; then
    fallocate -l 4G /swapfile-ci && chmod 600 /swapfile-ci && mkswap -q /swapfile-ci
    grep -q '^/swapfile-ci ' /etc/fstab || echo '/swapfile-ci none swap sw 0 0' >> /etc/fstab
  fi
  swapon /swapfile-ci 2>/dev/null || true
  echo 'vm.swappiness=10' > /etc/sysctl.d/90-ci-runner.conf && sysctl -q -p /etc/sysctl.d/90-ci-runner.conf
  # Gana a gradle.properties del proyecto porque vive en GRADLE_USER_HOME.
  cat > /home/ghrunner/cache/gradle/gradle.properties <<PROPS
org.gradle.jvmargs=-Xmx1536m -XX:MaxMetaspaceSize=512m -XX:+UseSerialGC -Dfile.encoding=UTF-8
org.gradle.workers.max=1
org.gradle.parallel=false
org.gradle.daemon=false
kotlin.compiler.execution.strategy=in-process
kotlin.native.disableCompilerDaemon=true
PROPS
  chown ghrunner:ghrunner /home/ghrunner/cache/gradle/gradle.properties
  mem_max=$((mem_mb - 1200))
  mem_high=$((mem_max - 200))
  cpu_quota=100
  swap_max=4G
else
  rm -f /home/ghrunner/cache/gradle/gradle.properties
  mem_max=$((mem_mb * 70 / 100))
  mem_high=$mem_max
  cpu_quota=$((cpus * 80))
  swap_max=0
fi

echo "== configuración en /etc/ci-runner"
install -d -m 755 /etc/ci-runner /etc/ci-runner/image
install -m 644 "$here/Containerfile" /etc/ci-runner/image/Containerfile
install -m 644 "$here/egress.nft" /etc/ci-runner/egress.nft
cat > /etc/ci-runner/env <<ENV
REPO=${REPO}
LABELS=${LABELS}
ENV
chmod 644 /etc/ci-runner/env

if [ ! -s /etc/ci-runner/token ]; then
  echo "Pega el token fine-grained (solo ${REPO}, permiso Administration: Read and write). No se mostrará:"
  stty -echo; read -r token; stty echo; echo
  [ -n "$token" ] || { echo "token vacío" >&2; exit 1; }
  umask 077; printf '%s' "$token" > /etc/ci-runner/token; umask 022
  unset token
fi
chown root:root /etc/ci-runner/token; chmod 600 /etc/ci-runner/token
code="$(curl -s -o /dev/null -w '%{http_code}' -H "Authorization: Bearer $(cat /etc/ci-runner/token)" \
  "https://api.github.com/repos/${REPO}/actions/runners")"
[ "$code" = 200 ] || { echo "el token no puede gestionar runners de ${REPO} (HTTP ${code}); bórralo con: sudo rm /etc/ci-runner/token" >&2; exit 1; }

echo "== servicios"
install -m 755 "$here/ci-runner-loop.sh" /usr/local/sbin/ci-runner-loop
install -m 755 "$here/ci-runner-build.sh" /usr/local/sbin/ci-runner-build
for u in ci-runner.service ci-runner-egress.service ci-runner-rebuild.service ci-runner-rebuild.timer; do
  install -m 644 "$here/$u" "/etc/systemd/system/$u"
done
install -d /etc/systemd/system/ci-runner.service.d
cat > /etc/systemd/system/ci-runner.service.d/limits.conf <<UNIT
[Unit]
After=user@${uid}.service
Wants=user@${uid}.service

[Service]
MemoryHigh=${mem_high}M
MemoryMax=${mem_max}M
MemorySwapMax=${swap_max}
CPUQuota=${cpu_quota}%
CPUWeight=20
UNIT
systemctl daemon-reload
systemctl enable --now ci-runner-egress.service

echo "== imagen (tarda unos minutos la primera vez)"
/usr/local/sbin/ci-runner-build

echo "== licencias y platform-tools del Android SDK en la caché"
runuser -u ghrunner -- env HOME=/home/ghrunner XDG_RUNTIME_DIR="/run/user/${uid}" \
  podman --cgroup-manager=cgroupfs --events-backend=file run --rm \
    --userns=keep-id:uid=1001,gid=1001 --network=slirp4netns:allow_host_loopback=false \
    --dns=1.1.1.1 --dns=9.9.9.9 --cap-drop=all --security-opt=no-new-privileges \
    -v /home/ghrunner/cache/android-sdk:/opt/android-sdk \
    --entrypoint /bin/sh localhost/ci-runner:latest \
    -c 'yes | sdkmanager --sdk_root=/opt/android-sdk --licenses >/dev/null; sdkmanager --sdk_root=/opt/android-sdk platform-tools'

systemctl enable --now ci-runner.service ci-runner-rebuild.timer
sleep 15
systemctl --no-pager --lines=5 status ci-runner.service || true
echo
echo "Listo. Comprueba en https://github.com/${REPO}/settings/actions/runners que hay un runner 'vps-…' en Idle."
