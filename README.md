<p align="center"><img src="docs/screens/home.png" alt="SH7 · تلفزيونك (الثيم الأسود OLED)" width="100%"></p>

<h1 align="center">SH7 · تلفزيونك</h1>

<p align="center" dir="rtl">واجهة رئيسية عربية فخمة، <b>شاشة أذكار مع صور استرخاء طبيعية</b>، 10 ألعاب عائلية جماعية بالذكاء الاصطناعي، تلاوة وأذان وإقامة، مواعيد ونتائج ناديك، تحديث تلقائي OTA ونسخ احتياطي، وتحكم كامل من الجوال لتلفزيونات <b>Android TV 7+ و Google TV</b>.<br><b>يدعم التثبيت المباشر بدون كمبيوتر عبر تطبيق Downloader!</b></p>

<p align="center">A sleek Arabic launcher, ambient Adhkar &amp; relaxation screen, 10 multiplayer party games with Groq AI judging, live Quran &amp; Adhan/Iqama, club match schedule, OTA updates (Android 7–14), backup/restore, and direct TV Downloader install for <b>Android TV 7+ &amp; Google TV</b>.</p>

<p align="center">
  <a href="https://ksa1350.github.io/SH7/"><img src="https://img.shields.io/badge/🌐_الموقع_الرسمي-SH7_Pages-111827?style=for-the-badge&logoColor=white" alt="Official Website" height="38"></a>
  &nbsp;
  <a href="https://github.com/ksa1350/SH7/releases/latest/download/SH7.apk"><img src="https://img.shields.io/badge/تحميل_مباشر-SH7.apk-2ea043?style=for-the-badge&logo=android&logoColor=white" alt="Download APK" height="38"></a>
</p>

<p align="center">
  <a href="https://github.com/ksa1350/SH7/releases/latest"><img src="https://img.shields.io/github/v/release/ksa1350/SH7?display_name=release&label=release" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/ksa1350/SH7" alt="MIT license"></a>
  <img src="https://img.shields.io/badge/Android_TV-7.0%2B_(API_24)-3ddc84?logo=android&logoColor=white" alt="Android TV 7.0+">
</p>

---

<div dir="rtl">

## 📺 ① التثبيت المباشر من التلفزيون بدون كمبيوتر (عبر Downloader — الأسهل!)

لا تحتاج كمبيوتر ولا روت! ثبّته مباشرة مثل أي تطبيق في 30 ثانية:
1. افتح تطبيق **Downloader** على التلفزيون (مجاني في متجر Google Play).
2. اكتب **كود Downloader الرقمي** التالي واضغط **Go**:
   ```
   3722043
   ```
   *(أو اكتب الرابط المباشر: `sh7.sh7tv.workers.dev`)*
3. سيبدأ تحميل **`SH7.apk`** تلقائياً ← اضغط **تثبيت (Install)** ثم **فتح (Open)**!
4. مستقبلاً التحديثات تصلك بضغطة زر من داخل التطبيق (**الإعدادات ← النظام والأداء ← 🔄 تحديث SH7**).

---

## 💻 ② التثبيت التلقائي من الكمبيوتر (اختياري — لضبط زر الهوم تلقائياً)

فعّل **تصحيح USB** في التلفزيون، ثم شغّل الأمر التالي على جهاز متصل بنفس الشبكة:

**ويندوز (PowerShell):**
```powershell
irm https://ksa1350.github.io/SH7/install.ps1 | iex
```

**لينكس / ماك / أندرويد Termux:**
```bash
curl -fsSL https://ksa1350.github.io/SH7/install.sh | bash
```

**التراجع واستعادة واجهة المصنع في أي وقت:**
```powershell
irm https://ksa1350.github.io/SH7/reset.ps1 | iex
```

---

## 📸 لقطات حقيقية من النظام (الثيم الأسود السينمائي OLED)

| الشاشة الرئيسية | 🌿 شاشة الأذكار والاسترخاء | صالة الـ 10 ألعاب |
|---|---|---|
| <img src="docs/screens/home.png" width="300"> | <img src="docs/screens/adhkar.png" width="300"> | <img src="docs/screens/games.png" width="300"> |

| مسابقة تفاعلية مع الجوالات | التلاوة والأذان والإقامة | مركز الإعدادات والمعاينة الحية |
|---|---|---|
| <img src="docs/screens/quiz.png" width="300"> | <img src="docs/screens/tilawah.png" width="300"> | <img src="docs/screens/settings.png" width="300"> |

---

## 📖 شرح نظام SH7 بالتفصيل

### 1️⃣ 🌿 شاشة الأذكار والاسترخاء (`AdhkarRelaxActivity` + شاشة التوقف)
- وضع سكون واسترخاء فاخر يعرض صوراً طبيعية وتراثية هادئة بحركة سينمائية ناعمة (أو صورك المرفوعة من الجوال).
- يعرض **أذكار الصباح، أذكار المساء، والتسبيح والاستغفار** تتبدل تلقائياً كل 15 ثانية مع الساعة والعد التنازلي للصلاة القادمة.
- تحكم كامل بالريموت: `◀ ▶` تبديل الذكر، `▲ ▼` تغيير القسم (الكل / الصباح / المساء / تسبيح)، `OK` تشغيل/إيقاف إذاعة القرآن الكريم الهادئة بالخلفية!
- تعمل الأذكار أيضاً تلقائياً على **شاشة التوقف (Screensaver)** عند سكون التلفزيون.

### 2️⃣ الشاشة الرئيسية (`HomeActivity`)
- **تعمل حتى على رام 1GB / Android 7.0+:** استهلاك ذاكرة منخفض (~35 MB) مع إدارة ذكية تمنع تعليق YouTube/SmartTube.
- **معلومات لحظية:** الساعة والتاريخ العربي، الطقس، الدولار، الذهب عيار 24، والبيتكوين، مع أدعية ذكية تتغير حسب الوقت.
- **الصلوات وناديك الرياضي:** مواقيت الصلوات الخمس + آخر نتيجة وموعد المباراة القادمة وزر **«📺 البث المباشر»** التلقائي وقت المباراة.

### 3️⃣ صالة الـ 10 ألعاب العائلية الجماعية (`GamesActivity` + `/play`)
تدعم اللعب **بالجوال عبر مسح الباركود** (بدون تطبيق) أو **بالريموت** من **3 إلى 30 جولة**:
1. **الأسرع** • 2. **أعلام وعواصم** • 3. **الكلمة المفقودة** • 4. **صح أم خطأ** • 5. **تحدي الرياضيات** • 6. **واحد مو معنا** • 7. **خمس خانات (بتحكيم Groq AI)** • 8. **أسرع زر** • 9. **بدون كلام** • 10. **خمّن الكلمة**.

### 4️⃣ التلاوة والأذان والإقامة (`TilawahActivity` + `AdhanScheduler`)
- 3 مؤذنين + إقامة كاملة بصوت بشري تعمل **بدون إنترنت**، مع إذاعات القرآن الكريم المباشرة التي تستمر بالخلفية عند العودة للرئيسية.

### 5️⃣ التحديث التلقائي OTA + النسخ الاحتياطي (`AppUpdater` + `BackupHelper`)
- من **الإعدادات ← النظام والأداء ← 🔄 تحديث SH7** (أو من لوحة التحكم بالجوال): يفحص آخر إصدار على GitHub، يحفظ نسخة احتياطية تلقائية (`SH7_backup.json`)، ويثبّت التحديث مباشرة عبر `FileProvider` (يدعم Android 7 إلى 14 بدون روت، وتثبيت صامت على أجهزة الروت) بدون حذف أي إعدادات!

---

## ❓ الأسئلة الشائعة

- **هل يدعم شاشات سامسونج (Samsung) أو LG؟**
  شاشات سامسونج تعمل بنظام **Tizen** (و LG بنظام **WebOS**) ولا تدعم ملفات APK مباشرة؛ لكن يمكنك تشغيل **SH7** عليها بكل سهولة عبر تركيب أي جهاز **Android TV / Google TV** مثل **Xiaomi TV Stick / Mi Box / Chromecast with Google TV / Onn Box**.
- **هل أحتاج كمبيوتر للتثبيت؟**
  لا! ثبّته مباشرة من تطبيق **Downloader** على التلفزيون عبر الكود الرقمي **`3722043`** (أو `sh7.sh7tv.workers.dev`).
- **هل السيرفر خارجي أم محلي؟**
  محلي 100% على تلفزيونك وشبكة بيتك فقط (`http://<TV_IP>:8765`)، والنسخة العامة على GitHub خالية تماماً من أي مفاتيح أو روابط شخصية.

</div>
