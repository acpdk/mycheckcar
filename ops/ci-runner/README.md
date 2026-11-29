# Runner de CI en el VPS

Runner autoalojado de GitHub Actions para los jobs Linux de `acpdk/mycheckcar` (`android`, `supply-chain` y el workflow `screenshots`). Esos jobs van al VPS cuando la variable de repositorio `LINUX_RUNNER` vale `vps` (Settings → Secrets and variables → Actions → Variables); sin ella usan `ubuntu-24.04` de GitHub. iOS sigue necesitando macOS, y `e2e-android` necesita KVM: esos jobs solo corren cuando la variable de repositorio `HOSTED_RUNNERS` vale `true`.

## Cómo protege el VPS

| Riesgo | Medida |
|---|---|
| Un job que se escapa del contenedor | Podman **rootless**: el contenedor corre como `ghrunner`, un usuario sin sudo, sin contraseña, sin shell y fuera del grupo `docker`; además `--cap-drop=all` y `no-new-privileges` |
| Restos de un job en el siguiente | Runner **efímero**: cada job arranca un contenedor nuevo con una configuración JIT de un solo uso y se borra al terminar (`--rm`) |
| Robo del token de GitHub | El token solo lo lee root (`/etc/ci-runner/token`, 0600) en el proceso que pide la configuración JIT; nunca entra en el contenedor ni lo puede leer `ghrunner` |
| Llegar a ObdNex, a cloudflared o a la red interna | Filtro nftables por usuario: lo que sale de `ghrunner` no puede ir a 127.0.0.0/8, redes privadas, 169.254.169.254 (metadatos del proveedor) ni a SSH/SMTP. El contenedor tampoco ve el loopback del host |
| Código de terceros en el runner | Solo `acpdk/mycheckcar`; el bucle se niega a arrancar si el repo deja de ser privado y los jobs no corren en PRs que vengan de forks |
| Puertos abiertos | Ninguno: el runner solo hace conexiones salientes a GitHub (HTTPS) |
| Comerse la RAM o la CPU de ObdNex | systemd limita la RAM y la CPU del runner (ver Requisitos) y le da prioridad baja de CPU y disco; si se pasa, el OOM mata el job, no ObdNex |
| Software desactualizado | Un timer reconstruye la imagen cada domingo con la última versión del runner (SHA-256 verificado) y los parches de Ubuntu |

## Qué lo hace rápido

Las cachés viven fuera del contenedor en `/home/ghrunner/cache` y sobreviven entre jobs: Gradle (`~/.gradle`), Kotlin/Native (`~/.konan`), el Android SDK y el tool cache de `setup-java`. La primera compilación descarga unos 3-4 GB; las siguientes reutilizan casi todo. Por eso el workflow desactiva la caché remota de `setup-gradle`.

## Requisitos

- Ubuntu 24.04 o posterior, **x86_64** (aapt2 y Kotlin/Native no tienen build para ARM Linux).
- Unos 20 GB libres en `/home`.
- Con 8 GB de RAM o más usa el modo normal. Con 4-7 GB entra en **modo pequeño**: crea 4 GB de swap (`/swapfile-ci`, swappiness 10), deja ~1,2 GB de RAM libres para ObdNex y el sistema, limita el runner a 1 núcleo con peso de CPU bajo, y fuerza Gradle a 1 worker, sin daemon, compilador de Kotlin en proceso y 1,5 GB de heap (`/home/ghrunner/cache/gradle/gradle.properties`, que gana al del proyecto). Compila, pero lento: cuenta con 40-90 minutos la primera vez y 15-30 después, y un pico de uso de swap mientras R8 genera el release. Con menos de 4 GB no se instala.

## Instalación

1. Crea un token fine-grained en <https://github.com/settings/personal-access-tokens/new>:
   - Resource owner: `acpdk`. Expiración: 90 días o lo que prefieras.
   - Repository access: **Only select repositories** → `acpdk/mycheckcar`.
   - Repository permissions: **Administration: Read and write** (nada más; Metadata: Read se añade solo).
2. Copia esta carpeta al VPS (el repo es privado, así que es más fácil desde tu ordenador que clonarlo allí) y ejecuta el instalador:
   ```sh
   scp -r ops/ci-runner usuario@tu-vps:/tmp/ci-runner
   ssh usuario@tu-vps 'cd /tmp/ci-runner && sudo sh install.sh'
   ```
   Te pide el token (no se muestra al pegarlo), construye la imagen (5-10 minutos la primera vez) y arranca el servicio.
3. Comprueba en <https://github.com/acpdk/mycheckcar/settings/actions/runners> que aparece un runner `vps-…` en **Idle** con las labels `self-hosted, linux, x64, mycheckcar`.
4. Crea la variable de repositorio `LINUX_RUNNER` = `vps` y lanza **Actions → ci → Run workflow** sobre `main`.

## Operación

```sh
journalctl -u ci-runner -f                          # lo que hace el runner
sudo systemctl restart ci-runner                    # reiniciar
sudo systemctl stop ci-runner                       # pausar la CI
sudo systemctl start ci-runner-rebuild              # reconstruir la imagen ya
sudo nft list table inet ci_runner                  # contadores del filtro de salida
sudo du -sh /home/ghrunner/cache/*                  # tamaño de las cachés
```

Renovar el token: `sudo rm /etc/ci-runner/token && sudo sh install.sh`.

Vaciar las cachés (si algo se corrompe): `sudo systemctl stop ci-runner && sudo rm -rf /home/ghrunner/cache/* && sudo sh install.sh`.

## Desinstalar

```sh
sudo systemctl disable --now ci-runner ci-runner-rebuild.timer ci-runner-egress
sudo rm -f /etc/systemd/system/ci-runner* /usr/local/sbin/ci-runner-*
sudo rm -rf /etc/systemd/system/ci-runner.service.d /etc/ci-runner
sudo systemctl daemon-reload
sudo loginctl disable-linger ghrunner && sudo userdel -r ghrunner
```

Después revoca el token en GitHub y borra el runner offline en la página de runners del repo si queda alguno.
