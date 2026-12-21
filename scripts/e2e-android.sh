#!/bin/sh
# Runs each standalone Maestro flow on the booted emulator. When one fails, keeps
# the screen's view tree and the app's crash log next to Maestro's own output.
set -u

out="$PWD/e2e-debug"
mkdir -p "$out"
adb install androidApp/build/outputs/apk/debug/androidApp-debug.apk || exit 1
# On a cold CI emulator the launcher often stops responding and its dialog covers
# the app. Maestro opens the app directly, so the launcher is switched off.
adb shell pm disable-user --user 0 com.google.android.apps.nexuslauncher || true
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
