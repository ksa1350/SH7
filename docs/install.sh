#!/usr/bin/env bash
# ==============================================================================
# UrTV7 Auto-Installer for Linux / macOS / Android Termux
# One-liner: curl -fsSL https://ksa1350.github.io/UrTV7/install.sh | bash
# Repo:      https://github.com/ksa1350/UrTV7
# ==============================================================================
set -e

REPO="ksa1350/UrTV7"
APK_URL="https://github.com/${REPO}/releases/latest/download/UrTV7.apk"
WORK_DIR="${HOME}/.urtv7"
APK_FILE="${WORK_DIR}/UrTV7.apk"
mkdir -p "${WORK_DIR}"

echo ""
echo "=========================================================="
echo "   UrTV7 v7.0 — المثبّت الذكي التلقائي لتلفزيون Android TV"
echo "   https://ksa1350.github.io/UrTV7/"
echo "=========================================================="
echo ""

# 1. Ensure ADB is installed
if ! command -v adb >/dev/null 2>&1; then
    echo "[1/6] جاري تثبيت ADB..."
    if command -v pkg >/dev/null 2>&1; then
        pkg install -y android-tools curl
    elif command -v apt-get >/dev/null 2>&1; then
        sudo apt-get update && sudo apt-get install -y android-tools-adb curl
    elif command -v brew >/dev/null 2>&1; then
        brew install android-platform-tools
    else
        echo "الرجاء تثبيت android-tools (adb) ثم إعادة المحاولة."
        exit 1
    fi
else
    echo "[1/6] ADB موجود: $(command -v adb)"
fi

# 2. Auto-discover TV on USB or LAN port 5555
echo "[2/6] جاري البحث التلقائي عن التلفزيون..."
TARGET="$(adb devices | awk 'NR>1 && $2=="device"{print $1; exit}')"

if [ -z "${TARGET}" ]; then
    LOCAL_IP="$(ip -4 route get 1.1.1.1 2>/dev/null | awk '{for(i=1;i<=NF;i++) if($i=="src") print $(i+1)}' | head -n1)"
    if [ -z "${LOCAL_IP}" ]; then
        LOCAL_IP="$(ifconfig 2>/dev/null | awk '/inet / && $2!="127.0.0.1"{print $2; exit}')"
    fi
    if [ -n "${LOCAL_IP}" ]; then
        PREFIX="$(echo "${LOCAL_IP}" | cut -d. -f1-3)"
        echo "      فحص الشبكة ${PREFIX}.0/24 على المنفذ 5555..."
        FOUND_FILE="${WORK_DIR}/found_ips.txt"
        : > "${FOUND_FILE}"
        for i in $(seq 1 254); do
            IP="${PREFIX}.${i}"
            [ "${IP}" = "${LOCAL_IP}" ] && continue
            ( (echo >/dev/tcp/${IP}/5555) >/dev/null 2>&1 && echo "${IP}" >> "${FOUND_FILE}" ) &
        done
        sleep 1.2
        wait 2>/dev/null || true
        while read -r CAND; do
            [ -z "${CAND}" ] && continue
            if adb connect "${CAND}:5555" | grep -qi "connected"; then
                TARGET="${CAND}:5555"
                echo "      تم اكتشاف التلفزيون: ${TARGET}"
                break
            fi
        done < "${FOUND_FILE}"
    fi
fi

if [ -z "${TARGET}" ]; then
    read -rp "أدخل عنوان IP الخاص بالتلفزيون (مثال 192.168.1.50): " MANUAL_IP
    [ -z "${MANUAL_IP}" ] && { echo "تم الإلغاء."; exit 1; }
    case "${MANUAL_IP}" in *:*) ;; *) MANUAL_IP="${MANUAL_IP}:5555" ;; esac
    adb connect "${MANUAL_IP}"
    TARGET="${MANUAL_IP}"
fi

for _ in $(seq 1 20); do
    if adb -s "${TARGET}" get-state 2>/dev/null | grep -q "device"; then
        break
    fi
    echo "      وافق على رسالة السماح بتصحيح USB على شاشة التلفزيون..."
    sleep 2
done

MODEL="$(adb -s "${TARGET}" shell getprop ro.product.model | tr -d '\r')"
SDK="$(adb -s "${TARGET}" shell getprop ro.build.version.sdk | tr -d '\r')"
UID_STR="$(adb -s "${TARGET}" shell id | tr -d '\r')"
echo "      التلفزيون: ${MODEL} (SDK ${SDK})"

# 3. Download APK
echo "[3/6] جاري تحميل أحدث نسخة UrTV7.apk..."
curl -fsSL "${APK_URL}" -o "${APK_FILE}"

# 4. Install (Root priv-app or standard)
echo "[4/6] جاري تثبيت UrTV7..."
INSTALLED_PRIV=0
if echo "${UID_STR}" | grep -q "uid=0"; then
    FREE_KB="$(adb -s "${TARGET}" shell "df /system | tail -n 1 | awk '{print \$4}'" | tr -d '\r')"
    if [ -n "${FREE_KB}" ] && [ "${FREE_KB}" -gt 22000 ] 2>/dev/null; then
        adb -s "${TARGET}" push "${APK_FILE}" /data/local/tmp/UrTV7.apk >/dev/null
        adb -s "${TARGET}" shell "stop; sleep 2; mount -o rw,remount /system 2>/dev/null || mount -o rw,remount / /system 2>/dev/null || true; rm -rf /system/priv-app/UrTV7; mkdir -p /system/priv-app/UrTV7; chmod 0755 /system/priv-app/UrTV7; cp /data/local/tmp/UrTV7.apk /system/priv-app/UrTV7/UrTV7.apk && sync && rm -f /data/local/tmp/UrTV7.apk && chmod 0644 /system/priv-app/UrTV7/UrTV7.apk; start"
        sleep 14
        for _ in $(seq 1 30); do
            adb -s "${TARGET}" shell "pm path sa.urtv.tv7" 2>/dev/null | grep -q "UrTV7" && break
            sleep 2
        done
        INSTALLED_PRIV=1
    fi
fi

if [ "${INSTALLED_PRIV}" -eq 0 ]; then
    adb -s "${TARGET}" install -r -g "${APK_FILE}"
fi

# 5. Auto-configure settings
echo "[5/6] جاري ضبط الإعدادات والواجهة الرئيسية وخدمة زر الهوم..."
adb -s "${TARGET}" shell "settings put secure enabled_accessibility_services sa.urtv.tv7/sa.urtv.tv7.HomeKeyAccessibilityService; settings put secure accessibility_enabled 1" 2>/dev/null || true
adb -s "${TARGET}" shell "cmd package set-home-activity sa.urtv.tv7/.HomeActivity" 2>/dev/null || true
adb -s "${TARGET}" shell "appops set sa.urtv.tv7 SYSTEM_ALERT_WINDOW allow" 2>/dev/null || true
adb -s "${TARGET}" shell "am start -n sa.urtv.tv7/.HomeActivity" >/dev/null

TV_IP="$(adb -s "${TARGET}" shell "ip -4 addr show | grep 'inet ' | grep -v '127.0.0.1' | head -n 1 | awk '{print \$2}' | cut -d/ -f1" | tr -d '\r')"
echo ""
echo "=========================================================="
echo "   🎉 تم تثبيت وضبط UrTV7 بنجاح!"
[ -n "${TV_IP}" ] && echo "   📱 لوحة التحكم من الجوال: http://${TV_IP}:8765"
[ -n "${TV_IP}" ] && echo "   🎮 صالة الألعاب الجماعية: http://${TV_IP}:8765/play"
echo "=========================================================="
