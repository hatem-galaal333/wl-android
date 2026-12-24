#!/usr/bin/env bash
# Harsh customer test on an emulator. Opens every tab and the help sheet in Arabic/English and
# light/dark, then stresses the app: largest font, small screen, rotation, process death, back
# button, thousands of random taps (monkey) and cold-start time. Screenshots + report.txt go to
# <out-dir>. Exits non-zero if any check fails or the app crashes/freezes.
# Usage: scripts/emulator-tour.sh <apk> <out-dir> [package]
set -uo pipefail
APK="$1"; OUT="$2"; PKG="${3:-com.hatemgalaal.walletledger}"
mkdir -p "$OUT"
REPORT="$OUT/report.txt"; : > "$REPORT"; FAILS=0
ok() { echo "PASS  $*" | tee -a "$REPORT"; }
bad() { echo "FAIL  $*" | tee -a "$REPORT"; echo "::error::$*"; FAILS=$((FAILS + 1)); }
adb install -r "$APK" > /dev/null
adb logcat -c

# Centre of the first node whose text or content-desc equals $1 (from a UI dump).
tap_label() {
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null
  local xy
  xy=$(adb shell cat /sdcard/ui.xml | python3 -c '
import sys, re
label = sys.argv[1]
xml = sys.stdin.read()
for m in re.finditer(r"<node [^>]*>", xml):
    n = m.group(0)
    if f"text=\"{label}\"" in n or f"content-desc=\"{label}\"" in n:
        x1, y1, x2, y2 = map(int, re.search(r"bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"", n).groups())
        print((x1 + x2) // 2, (y1 + y2) // 2); break
' "$1")
  if [ -z "$xy" ]; then bad "not found on screen: $1 ($CTX)"; return 1; fi
  adb shell input tap $xy
  sleep 2
}

shot() { adb exec-out screencap -p > "$OUT/$1.png"; }

tour() { # $1 prefix, $2 locale, $3 night(yes|no), tab labels..., last arg = help label
  local prefix=$1 locale=$2 night=$3; shift 3
  local help="${!#}"; local tabs=("${@:1:$#-1}"); CTX=$prefix
  adb shell cmd uimode night "$night" > /dev/null
  adb shell cmd locale set-app-locales "$PKG" --locales "$locale" > /dev/null
  adb shell am force-stop "$PKG"
  adb shell am start -W -n "$PKG/com.hatemgalaal.walletledger.MainActivity" > /dev/null
  sleep 4
  shot "$prefix-1-home"
  local i=2
  for t in "${tabs[@]}"; do tap_label "$t" && shot "$prefix-$i-tab"; i=$((i + 1)); done
  tap_label "$help" && shot "$prefix-$i-help"
  adb shell input keyevent KEYCODE_BACK; sleep 1
  ok "tour $prefix"
}

alive() { adb shell pidof "$PKG" > /dev/null; }
launch() { adb shell am force-stop "$PKG"; adb shell am start -W -n "$PKG/com.hatemgalaal.walletledger.MainActivity" > /dev/null; sleep 3; }

tour ar-light ar-EG no  "الحركات" "المحافظ" "التقارير" "الإعدادات" "شرح الصفحة"
tour ar-dark  ar-EG yes "الحركات" "المحافظ" "التقارير" "الإعدادات" "شرح الصفحة"
tour en-light en-US no  "Transactions" "Wallets" "Reports" "Settings" "Page help"
tour en-dark  en-US yes "Transactions" "Wallets" "Reports" "Settings" "Page help"
adb shell cmd uimode night no > /dev/null
adb shell cmd locale set-app-locales "$PKG" --locales ar-EG > /dev/null

# 1) Largest font (accessibility) — text must not be cut or overlap.
CTX=font
adb shell settings put system font_scale 2.0
launch; shot "stress-font-2x-home"; tap_label "شرح الصفحة" && shot "stress-font-2x-help"
adb shell input keyevent KEYCODE_BACK
adb shell settings put system font_scale 1.0
ok "largest font opened"

# 2) Small, low-density screen (cheap phones).
CTX=small
adb shell wm size 720x1280; adb shell wm density 280
launch; shot "stress-small-screen-home"; tap_label "التقارير" && shot "stress-small-screen-reports"
adb shell wm size reset; adb shell wm density reset
ok "small screen opened"

# 3) Rotation while the help sheet is open; state must survive.
CTX=rotate
launch; tap_label "المحافظ"; tap_label "شرح الصفحة"
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1; sleep 3; shot "stress-rotated-landscape"
adb shell settings put system user_rotation 0; sleep 3; shot "stress-rotated-back"
if alive; then ok "rotation survived"; else bad "app died on rotation"; fi
adb shell input keyevent KEYCODE_BACK

# 4) Process death in background, then return (Android kills apps when memory is low).
CTX=process-death
launch; tap_label "التقارير"
adb shell input keyevent KEYCODE_HOME; sleep 2
adb shell am kill "$PKG"; sleep 2
adb shell am start -n "$PKG/com.hatemgalaal.walletledger.MainActivity" > /dev/null; sleep 4
shot "stress-after-process-death"
if alive; then ok "restored after process death"; else bad "app did not come back after process death"; fi

# 5) Back button: from a tab goes home first, then leaves the app without crashing.
CTX=back
launch; tap_label "الإعدادات"
adb shell input keyevent KEYCODE_BACK; sleep 2; shot "stress-back-from-tab"
adb shell input keyevent KEYCODE_BACK; sleep 2
if adb shell dumpsys activity activities | grep -q "topResumedActivity.*$PKG"; then
  bad "second back did not leave the app"; else ok "back button behaves"; fi

# 6) Monkey: 3000 random taps/swipes/keys, fast, restricted to this app.
CTX=monkey
launch
if adb shell monkey -p "$PKG" -s 42 --throttle 40 --pct-syskeys 0 --pct-appswitch 0 -v 3000 > "$OUT/monkey.txt" 2>&1 \
   && grep -q "Monkey finished" "$OUT/monkey.txt"; then ok "3000 random events survived"; else bad "monkey found a crash/ANR (monkey.txt)"; fi
shot "stress-after-monkey"

# 7) Cold-start time, median of 5 (budget: under 1500 ms on the emulator).
CTX=startup
times=()
for _ in 1 2 3 4 5; do
  adb shell am force-stop "$PKG"
  t=$(adb shell am start -W -n "$PKG/com.hatemgalaal.walletledger.MainActivity" | sed -n 's/TotalTime: *//p' | tr -d '\r')
  times+=("$t"); sleep 1
done
median=$(printf "%s\n" "${times[@]}" | sort -n | sed -n 3p)
echo "cold start ms: ${times[*]} (median $median)" | tee -a "$REPORT"
if [ "${median:-99999}" -lt 1500 ]; then ok "cold start median ${median} ms"; else bad "cold start too slow: ${median} ms"; fi

# 8) Any crash or freeze anywhere in the run.
if adb logcat -d | grep -E "FATAL EXCEPTION|ANR in $PKG" > "$OUT/crashes.txt"; then
  bad "crash or freeze in log (crashes.txt)"; else ok "no crash or freeze in the whole run"; rm -f "$OUT/crashes.txt"; fi

echo "----"; echo "Screenshots: $(ls "$OUT"/*.png | wc -l), failures: $FAILS" | tee -a "$REPORT"
exit "$FAILS"
