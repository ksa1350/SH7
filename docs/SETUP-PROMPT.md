# UrTV7 Autonomous Setup Prompt (للمساعد الذكي — AI Agent Setup Guide)

Follow these exact steps when the user asks you to set up their Android TV with **UrTV7** (`https://github.com/ksa1350/UrTV7`).

## Step 1 — Ask the User (Quick Preferences)
Before running commands, ask the user only what is needed (keep it brief, in Arabic if they wrote in Arabic):
1. **الفريق المفضّل** (افتراضي: `⚽ نادي الاتحاد • جدة`، أو الهلال / النصر / الأهلي / الشباب).
2. **مفتاح Groq AI** (اختياري — مجاني من `console.groq.com` لتفعيل التحكيم الذكي في لعبة «خمس خانات» والأدعية المتغيرة حسب الوقت).
3. تأكد أن **تصحيح USB / ADB** مفعّل في التلفزيون (الإعدادات ← حول ← اضغط OK على رقم الإصدار 7 مرات ← خيارات المطوّر ← تصحيح USB).

## Step 2 — Auto-Discover & Connect to the TV
- On Windows: run `docs/install.ps1` (or scan the local subnet for TCP port `5555` and check `adb devices`).
- On Linux / macOS / Termux: run `bash docs/install.sh`.
- If the TV shows **«السماح بتصحيح USB؟»**, tell the user to press **«السماح دائماً»** on the TV remote and wait until `adb get-state` returns `device`.

## Step 3 — Smart Install (Root vs Standard)
- Check `adb shell id`:
  - **Rooted Android TV (`uid=0`)**: Check free space on `/system` (`df /system`). Push `UrTV7.apk` to `/data/local/tmp/UrTV7.apk`, `stop`, remount `/system` read-write, replace `/system/priv-app/UrTV7/UrTV7.apk` (`chmod 0644`), `sync`, `start`, and wait until `pm path sa.urtv.tv7` succeeds.
  - **Standard Non-Root Android TV / Google TV**: Run `adb install -r -g UrTV7.apk`.

## Step 4 — Auto-Configure Optimal Settings
1. Enable the Home-key Accessibility service so pressing the Home button always opens UrTV7 cleanly without restarting:
   ```bash
   adb shell "settings put secure enabled_accessibility_services sa.urtv.tv7/sa.urtv.tv7.HomeKeyAccessibilityService; settings put secure accessibility_enabled 1"
   ```
2. Set UrTV7 as the default Home launcher:
   ```bash
   adb shell "cmd package set-home-activity sa.urtv.tv7/.HomeActivity"
   ```
3. Launch UrTV7:
   ```bash
   adb shell "am start -n sa.urtv.tv7/.HomeActivity"
   ```
4. Apply the user's club name and optional Groq API key via the built-in Phone Remote API on port `8765`:
   ```bash
   curl "http://<TV_IP>:8765/api/setpref?k=clubTitle&v=<URL_ENCODED_CLUB>"
   curl "http://<TV_IP>:8765/api/setpref?k=groqKey&v=<GROQ_KEY>"
   ```

## Step 5 — Verify & Report
1. Verify `http://<TV_IP>:8765/api/prefs` responds with HTTP 200 JSON.
2. Verify `adb shell logcat -d -s AndroidRuntime:E` has **zero** `FATAL EXCEPTION` entries.
3. Give the user their live links:
   - **لوحة التحكم الشاملة من الجوال**: `http://<TV_IP>:8765`
   - **صالة الألعاب الجماعية**: `http://<TV_IP>:8765/play`
   - **رفع صورك للخلفية**: `http://<TV_IP>:8765/photos`
