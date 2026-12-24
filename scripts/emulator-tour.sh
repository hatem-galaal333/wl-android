#!/usr/bin/env bash
# Harsh customer test on an emulator. Opens every tab and the help sheet in Arabic/English and
# light/dark, checks the sample collector end to end (fake SMS while the app is closed, sensitive
# and personal messages, unpicked notifications, encrypted database file), then stresses the app: largest font, small screen, rotation, process death, back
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
# Wait until Android has fully started and the home screen is idle before the first UI dump.
until [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = "1" ]; do sleep 2; done
adb shell input keyevent KEYCODE_WAKEUP; adb shell wm dismiss-keyguard; sleep 5

# Centre of the first node whose text or content-desc equals $1 (from a UI dump).
find_label() {
  adb shell uiautomator dump /sdcard/ui.xml > "$OUT/.dump.log" 2>&1
  adb shell cat /sdcard/ui.xml | python3 -c '
import sys, re
label = sys.argv[1]
xml = sys.stdin.read()
for m in re.finditer(r"<node [^>]*>", xml):
    n = m.group(0)
    if f"text=\"{label}\"" in n or f"content-desc=\"{label}\"" in n:
        x1, y1, x2, y2 = map(int, re.search(r"bounds=\"\[(\d+),(\d+)\]\[(\d+),(\d+)\]\"", n).groups())
        print((x1 + x2) // 2, (y1 + y2) // 2); break
' "$1"
}

# Taps a label. Right after boot the UI dump can fail or catch the screen mid-draw, so it tries 3 times
# before reporting the label as missing (the first run on a fresh emulator once failed every lookup).
tap_label() {
  local xy="" try
  for try in 1 2 3; do
    xy=$(find_label "$1")
    [ -n "$xy" ] && break
    # A system dialog (e.g. "System UI isn't responding" on a fresh emulator) can cover the app.
    adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS > /dev/null 2>&1
    sleep 2
  done
  if [ -z "$xy" ]; then
    local seen
    seen=$(adb shell cat /sdcard/ui.xml | grep -o '\(text\|package\)="[^"]*"' | grep -v '=""' | sort -u | head -15 | tr '\n' ' ')
    bad "not found on screen: $1 ($CTX) [on screen: $seen]"; return 1
  fi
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

# ---- Sample collector (v0.1), end to end -------------------------------------------------
CTX=collector
dump() { adb shell uiautomator dump /sdcard/ui.xml > /dev/null; adb shell cat /sdcard/ui.xml; }
# Number shown just before a counter label on the collector screen.
counter() {
  dump | python3 -c '
import sys, re, html
texts = [html.unescape(t) for t in re.findall(r"text=\"([^\"]*)\"", sys.stdin.read()) if t]
i = texts.index(sys.argv[1]) if sys.argv[1] in texts else -1
print(texts[i - 1] if i > 0 else "?")' "$1"
}
open_collector() { launch; tap_label "الإعدادات" && tap_label "جامع العيّنات"; }

adb shell pm grant "$PKG" android.permission.RECEIVE_SMS
adb shell cmd notification allow_listener "$PKG/com.hatemgalaal.walletledger.core.capture.FinancialNotificationListener"
launch; tap_label "الإعدادات" && shot "collector-1-settings"
tap_label "الأذونات" && shot "collector-2-permissions"
tap_label "اختيار التطبيقات" && shot "collector-3-app-picker"
tap_label "رجوع"; tap_label "رجوع"

# The app is closed (process killed, not force-stopped) when the messages arrive.
adb shell input keyevent KEYCODE_HOME; adb shell am kill "$PKG"; sleep 2
adb emu sms send 19995 "Purchase of 250.00 EGP at ZEBRASHOP with card ending 1234. Balance 1,000.00 EGP" > /dev/null
adb emu sms send 19995 "Your OTP is 482913. Do not share it" > /dev/null
adb emu sms send 19995 "CVV 123 for card 4111 1111 1111 1111 exp 12/29" > /dev/null
adb emu sms send 01011112222 "PERSONALNOTE send me 50 EGP please" > /dev/null
adb emu sms send 19995 "تم تحويل 300 جنيه إلى رقم 01012345678 بنجاح" > /dev/null
adb shell cmd notification post -t "Bank" zebra_tag "Debited 99 EGP ZEBRANOTIF" > /dev/null  # shell app: not picked
sleep 3
if alive; then ok "SMS woke the closed app (receiver ran)"; else bad "SMS did not start the closed app"; fi

# Every receiver finishes or gives up within 8 s (CaptureScope timeout). Wait past that before opening the
# screen with a clean start, so the start can never kill a receiver that is still saving (run 4 lost one SMS).
adb shell cmd statusbar collapse > /dev/null 2>&1
sleep 15
open_collector
for _ in $(seq 5); do
  saved=$(counter "العيّنات المحفوظة"); blocked=$(counter "رسائل حساسة حُجبت")
  [ "$saved" = "2" ] && [ "$blocked" = "2" ] && break
  sleep 3
done
if [ "$saved" = "?" ]; then
  echo "screen texts: $(dump | grep -o 'text="[^"]*"' | grep -v 'text=""' | head -30 | tr '\n' ' ')" | tee -a "$REPORT"
  adb shell dumpsys activity activities | grep -m1 topResumedActivity | tee -a "$REPORT"
fi
shot "collector-4-after-sms-ar"
UI=$(dump)
# Only this app's own screen counts: the system SMS app may show its own notification with the full text.
APP_UI=$(grep -o "<node [^>]*package=\"$PKG\"[^>]*>" <<< "$UI")
echo "collector counters: saved=$saved blocked=$blocked" | tee -a "$REPORT"
if [ "$saved" = "2" ]; then ok "2 financial SMS saved"; else bad "expected 2 saved samples, got $saved"; fi
if [ "$blocked" = "2" ]; then ok "OTP and card SMS blocked and counted"; else bad "expected 2 blocked, got $blocked"; fi
if grep -q "ZEBRASHOP" <<< "$APP_UI"; then ok "financial SMS listed"; else bad "financial SMS not listed"; fi
if grep -qE "482913|4111|PERSONALNOTE|ZEBRANOTIF|01012345678" <<< "$APP_UI"; then
  bad "a secret, personal or unpicked text is visible"; else ok "no OTP, card, personal or unpicked text on screen"; fi
if grep -q "678" <<< "$APP_UI" && ! grep -q "01012345678" <<< "$APP_UI"; then ok "phone number masked"; else bad "phone number not masked"; fi

# The database file on disk must be encrypted: no SQLite header, no readable sample text.
if adb root > /dev/null 2>&1 && sleep 3 && adb shell ls "/data/data/$PKG/databases/ledger.db" > /dev/null 2>&1; then
  header=$(adb shell "head -c 15 /data/data/$PKG/databases/ledger.db")
  leaks=$(adb shell "cat /data/data/$PKG/databases/ledger.db* | grep -c -a -E 'ZEBRASHOP|SQLite format 3'")
  if [ "$header" != "SQLite format 3" ] && [ "${leaks//[$'\r ']/}" = "0" ]; then
    ok "database file is encrypted (no header, no clear text)"; else bad "database file readable (header=$header leaks=$leaks)"; fi
  adb unroot > /dev/null 2>&1; sleep 3
else
  bad "could not read the database file to check encryption"
fi

open_collector
adb shell cmd uimode night yes > /dev/null; sleep 2; shot "collector-5-dark-ar"
adb shell cmd uimode night no > /dev/null
adb shell cmd locale set-app-locales "$PKG" --locales en-US > /dev/null; sleep 1
launch; tap_label "Settings" && tap_label "Sample collector" && shot "collector-6-en"
adb shell cmd locale set-app-locales "$PKG" --locales ar-EG > /dev/null
open_collector; tap_label "تصدير العيّنات"; sleep 2; shot "collector-7-export-share-sheet"
if adb shell dumpsys activity activities | grep -q "topResumedActivity.*\(Chooser\|Resolver\|intentresolver\)"; then
  ok "export opened the share sheet"; else bad "export did not open the share sheet"; fi
adb shell input keyevent KEYCODE_BACK; sleep 1

# Collector screen under stress: largest font, rotation, process death.
adb shell settings put system font_scale 2.0; open_collector; shot "collector-8-font-2x"
adb shell settings put system font_scale 1.0
adb shell settings put system accelerometer_rotation 0
open_collector; adb shell settings put system user_rotation 1; sleep 3; shot "collector-9-landscape"
adb shell settings put system user_rotation 0; sleep 2
adb shell input keyevent KEYCODE_HOME; sleep 1; adb shell am kill "$PKG"; sleep 1
adb shell am start -n "$PKG/com.hatemgalaal.walletledger.MainActivity" > /dev/null; sleep 4
if [ "$(counter "العيّنات المحفوظة")" = "2" ]; then ok "collector screen restored after process death"; else bad "collector screen lost after process death"; fi

# Delete all, with confirmation.
open_collector; tap_label "حذف كل العيّنات" && shot "collector-10-delete-confirm" && tap_label "حذف"; sleep 2
if [ "$(counter "العيّنات المحفوظة")" = "0" ]; then ok "delete all emptied the collector"; else bad "delete all did not empty the collector"; fi
shot "collector-11-after-delete"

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
   && grep -q "Monkey finished" "$OUT/monkey.txt"; then ok "3000 random events survived"; else
  echo "::group::monkey tail"; grep -E -A30 "CRASH|ANR|Exception" "$OUT/monkey.txt" | head -80; echo "::endgroup::"
  bad "monkey found a crash/ANR (monkey.txt)"; fi
shot "stress-after-monkey"

# 7) Cold-start time (budget: median under 1500 ms on the emulator). Emulator timings are noisy, so each
# start gets 3 s to settle and the median of 7 is used. It is measured twice: without and with notification
# access, because with access Android also starts the app's notification listener at every launch.
LISTENER="$PKG/com.hatemgalaal.walletledger.core.capture.FinancialNotificationListener"
cold_median() {
  local times=() t
  for _ in 1 2 3 4 5 6 7; do
    adb shell am force-stop "$PKG"; sleep 3
    t=$(adb shell am start -W -n "$PKG/com.hatemgalaal.walletledger.MainActivity" | sed -n 's/TotalTime: *//p' | tr -d '\r')
    times+=("$t"); sleep 1
  done
  echo "cold start ms ($1): ${times[*]}" >> "$REPORT"
  printf "%s\n" "${times[@]}" | sort -n | sed -n 4p
}
CTX=startup
adb shell cmd notification disallow_listener "$LISTENER" > /dev/null
base=$(cold_median "no notification access")
adb shell cmd notification allow_listener "$LISTENER" > /dev/null
median=$(cold_median "with notification access")
echo "cold start median: ${base} ms without access, ${median} ms with access" | tee -a "$REPORT"
if [ "${median:-99999}" -lt 1500 ]; then ok "cold start median ${median} ms"; else bad "cold start too slow: ${median} ms"; fi

# 8) Any crash or freeze anywhere in the run.
if adb logcat -d | grep -E "FATAL EXCEPTION|ANR in $PKG" > /dev/null; then
  # Keep the whole stack trace, and print it in the job log so it can be read without the artifact.
  adb logcat -d -b crash > "$OUT/crashes.txt"
  adb logcat -d | grep -E -A40 "FATAL EXCEPTION|ANR in $PKG" >> "$OUT/crashes.txt"
  echo "::group::crash details"; head -120 "$OUT/crashes.txt"; echo "::endgroup::"
  bad "crash or freeze in log (crashes.txt)"; else ok "no crash or freeze in the whole run"; rm -f "$OUT/crashes.txt"; fi

rm -f "$OUT/.dump.log"
echo "----"; echo "Screenshots: $(ls "$OUT"/*.png | wc -l), failures: $FAILS" | tee -a "$REPORT"
exit "$FAILS"
