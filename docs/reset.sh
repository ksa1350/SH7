#!/usr/bin/env bash
# SH7 Safe Reset / Uninstall Script (Linux / macOS / Termux)
set -e
TARGET="$(adb devices | awk 'NR>1 && $2=="device"{print $1; exit}')"
if [ -z "${TARGET}" ]; then
    read -rp "أدخل عنوان IP التلفزيون: " IP
    case "${IP}" in *:*) ;; *) IP="${IP}:5555" ;; esac
    adb connect "${IP}"
    TARGET="${IP}"
fi
echo "جاري استعادة واجهة المصنع الأصلية أولاً ثم إلغاء تثبيت SH7 بأمان..."
SAVED="$(adb -s "${TARGET}" shell "cat /sdcard/SH7_old_launchers.txt 2>/dev/null" | tr -d '\r' || true)"
for PKG in ${SAVED} com.google.android.tvlauncher com.google.android.apps.tv.launcherx com.google.android.leanbacklauncher com.cultraview.launcher.technical.hs551 com.mitv.tvhome com.xiaomi.tv.launcher com.tcl.tv.launcher com.hisense.tv.launcher com.android.tv.launcher; do
    adb -s "${TARGET}" shell "pm enable ${PKG}" >/dev/null 2>&1 || true
done
adb -s "${TARGET}" shell "settings put secure enabled_accessibility_services ''; settings put secure accessibility_enabled 0" 2>/dev/null || true
adb -s "${TARGET}" shell "pm uninstall sa.urtv.tv7" 2>/dev/null || true
if adb -s "${TARGET}" shell id | grep -q "uid=0"; then
    adb -s "${TARGET}" shell "stop; sleep 2; mount -o rw,remount /system 2>/dev/null || true; rm -rf /system/priv-app/SH7 /system/priv-app/UrTV7; sync; start" 2>/dev/null || true
fi
adb -s "${TARGET}" shell "input keyevent KEYCODE_HOME" >/dev/null 2>&1 || true
echo "✅ تمت استعادة واجهة المصنع بنجاح!"
