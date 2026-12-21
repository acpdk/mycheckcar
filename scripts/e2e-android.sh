#!/bin/sh
# Runs each standalone Maestro flow on the booted emulator. When one fails, keeps
# the screen's view tree and the app's crash log next to Maestro's own output.
set -u

out="$PWD/e2e-debug"
mkdir -p "$out"
adb install androidApp/build/outputs/apk/debug/androidApp-debug.apk || exit 1
# A slow emulator's launcher can raise "isn't responding" over the app; the crash
# logs below still record any crash or ANR of MyCheckCar itself.
adb shell settings put global hide_error_dialogs 1
adb logcat -c -b crash -b events
status=0
for flow in e2e/standalone/*.yaml; do
  name="$(basename "$flow" .yaml)"
  if ! "$HOME/.maestro/bin/maestro" test --test-output-dir "$out/run-$name" --debug-output "$out/debug-$name" "$flow"; then
    status=1
    "$HOME/.maestro/bin/maestro" hierarchy --compact > "$out/screen-$name.csv" 2>&1 || true
    adb logcat -d -b crash > "$out/crash-$name.txt" 2>&1 || true
    adb logcat -d -b events -s am_anr >> "$out/crash-$name.txt" 2>&1 || true
  fi
done
exit "$status"
