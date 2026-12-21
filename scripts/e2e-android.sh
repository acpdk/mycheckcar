#!/bin/sh
# Runs each standalone Maestro flow on the booted emulator. When one fails, keeps
# the screen's view tree and the app's crash log next to Maestro's own output.
set -u

out="$PWD/e2e-debug"
mkdir -p "$out"
adb install androidApp/build/outputs/apk/debug/androidApp-debug.apk || exit 1
# A slow emulator's launcher can raise "isn't responding" over the app; the crash
# logs below still record MyCheckCar's own crashes, and its ANRs fail the run.
adb shell settings put global hide_error_dialogs 1
status=0
for flow in e2e/standalone/*.yaml; do
  name="$(basename "$flow" .yaml)"
  adb logcat -c -b crash -b events
  if ! "$HOME/.maestro/bin/maestro" test --test-output-dir "$out/run-$name" --debug-output "$out/debug-$name" "$flow"; then
    status=1
    "$HOME/.maestro/bin/maestro" hierarchy --compact > "$out/screen-$name.csv" 2>&1 || true
    adb logcat -d -b crash > "$out/crash-$name.txt" 2>&1 || true
    adb logcat -d -b events -s am_anr >> "$out/crash-$name.txt" 2>&1 || true
  fi
  if adb logcat -d -b events -s am_anr | grep -q com.acpdk.mycheckcar; then
    echo "MyCheckCar stopped responding during $name" >&2
    adb logcat -d -b events -s am_anr > "$out/anr-$name.txt" 2>&1 || true
    status=1
  fi
done
exit "$status"
