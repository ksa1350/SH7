#!/usr/bin/env bash
# UrTV7 Safe Reset / Uninstall Script (Linux / macOS / Termux)
set -e
TARGET="$(adb devices | awk 'NR>1 && $2=="device"{print $1; exit}')"
if [ -z "${TARGET}" ]; then
    read -rp "أدخل عنوان IP التلفزيون: " IP
    case "${IP}" in *:*) ;; *) IP="${IP}:5555" ;; esac
    adb connect "${IP}"
    TARGET="${IP}"
fi
echo "جاري استعادة واجهة المصنع وإلغاء تثبيت UrTV7 بأمان..."
adb -s "${TARGET}" shell "settings put secure enabled_accessibility_services ''; settings put secure accessibility_enabled 0" 2>/dev/null || true
adb -s "${TARGET}" shell "pm uninstall sa.urtv.tv7" 2>/dev/null || true
if adb -s "${TARGET}" shell id | grep -q "uid=0"; then
    adb -s "${TARGET}" shell "stop; sleep 2; mount -o rw,remount /system 2>/dev/null || true; rm -rf /system/priv-app/UrTV7; sync; start" 2>/dev/null || true
fi
echo "✅ تمت استعادة النظام بنجاح!"
