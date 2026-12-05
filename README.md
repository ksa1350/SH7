<p align="center"><img src="docs/screens/home.png" alt="تلفزيونك · UrTV7" width="100%"></p>

<h1 align="center">تلفزيونك · UrTV7</h1>

<p align="center" dir="rtl">واجهة رئيسية عربية فخمة، 10 ألعاب عائلية جماعية بالذكاء الاصطناعي، تلاوة وأذان وإقامة، مواعيد ونتائج ناديك، وتحكم كامل من الجوال لتلفزيونات <b>Android TV 7+ و Google TV</b>.<br>تتعرّف على تلفزيونك تلقائياً وتضبط كل الإعدادات بأمر واحد فقط!</p>

<p align="center">A sleek Arabic launcher, 10 multiplayer party games with Groq AI judging, live Quran &amp; Adhan/Iqama, club match schedule &amp; live stream button, and full mobile control center for <b>Android TV 7+ &amp; Google TV</b>.</p>

<p align="center">
  <a href="https://ksa1350.github.io/UrTV7/"><img src="https://img.shields.io/badge/🌐_الموقع_الرسمي-UrTV7_Pages-0ea5e9?style=for-the-badge" alt="Official Website" height="38"></a>
  &nbsp;
  <a href="https://github.com/ksa1350/UrTV7/releases/latest"><img src="https://img.shields.io/badge/تحميل_مباشر-UrTV7.apk-2ea043?style=for-the-badge&logo=android&logoColor=white" alt="Download APK" height="38"></a>
</p>

<p align="center">
  <a href="https://github.com/ksa1350/UrTV7/releases/latest"><img src="https://img.shields.io/github/v/release/ksa1350/UrTV7?display_name=release&label=release" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/ksa1350/UrTV7" alt="MIT license"></a>
  <img src="https://img.shields.io/badge/Android_TV-7.0%2B_(API_24)-3ddc84?logo=android&logoColor=white" alt="Android TV 7.0+">
</p>

---

<div dir="rtl">

## 🚀 التثبيت التلقائي (يتعرّف على التلفزيون ويضبط كل شيء!)

### ① أمر واحد مباشر من الكمبيوتر (الأسرع — دقيقتان)
فعّل **تصحيح USB** في التلفزيون (الإعدادات ← حول ← اضغط OK على رقم الإصدار 7 مرات ← خيارات المطوّر ← تصحيح USB)، ثم شغّل الأمر التالي على جهاز متصل بنفس الشبكة:

**ويندوز (PowerShell):**
```powershell
irm https://ksa1350.github.io/UrTV7/install.ps1 | iex
```

**لينكس / ماك / أندرويد Termux:**
```bash
curl -fsSL https://ksa1350.github.io/UrTV7/install.sh | bash
```

> **وش يسوي المثبّت تلقائياً؟**
> 1. يحمّل `ADB` تلقائياً لو مو موجود عندك.
> 2. يمسح الشبكة (و USB) تلقائياً ويكتشف التلفزيون ويتصل به.
> 3. يحمّل أحدث نسخة `UrTV7.apk` ويكتشف إن كان التلفزيون بروت أو بدون روت ويثبّته بالطريقة الأمثل.
> 4. يفعّل خدمة **زر الهوم** ويضبط `UrTV7` كواجهة رئيسية ويعطيك روابط التحكم من الجوال فوراً!

---

### ② التثبيت عبر المساعد الذكي (Antigravity / Claude Code / Codex / Gemini CLI)
انسخ النص التالي والصقه في أي مساعد ذكي على كمبيوترك المتصل بنفس شبكة التلفزيون:

> ركّب تلفزيوني من https://github.com/ksa1350/UrTV7: انسخ المستودع واتبع `docs/SETUP-PROMPT.md` خطوة بخطوة. أنت على كمبيوتر متصل بنفس شبكة الواي فاي حقت التلفزيون.

---

### ③ التراجع واستعادة واجهة المصنع في أي وقت
```powershell
irm https://ksa1350.github.io/UrTV7/reset.ps1 | iex
```

---

## ✨ أبرز المزايا

| الشاشة الرئيسية | صالة الـ 10 ألعاب | التلاوة والأذان والإقامة |
|---|---|---|
| <img src="docs/screens/home.png" width="300"> | <img src="docs/screens/games.png" width="300"> | <img src="docs/screens/tilawah.png" width="300"> |

| مسابقة تفاعلية مع الجوالات | غرفة الباركود | إعدادات وثيمات متكاملة |
|---|---|---|
| <img src="docs/screens/quiz.png" width="300"> | <img src="docs/screens/qr.png" width="300"> | <img src="docs/screens/settings.png" width="300"> |

- **واجهة رئيسية سريعة جداً (تعمل حتى على 1GB RAM / Android 7.0+):** 11 ثيم (هادئة ونيون وأسود OLED)، 4 أشكال للبطاقات، ساعة عربية/إنجليزية، الطقس والعملات، وخلفيات تراثية سعودية أو صورك الخاصة من الجوال.
- **10 ألعاب عائلية جماعية (`/play` + بالريموت):**
  1. **الأسرع** (مسابقة ثقافية بـ 6 تصنيفات)
  2. **أعلام وعواصم** (أعلام مرسومة بدقة عالية)
  3. **الكلمة المفقودة** (أمثال عربية أصيلة)
  4. **صح أم خطأ**
  5. **تحدي الرياضيات** (مسائل لا نهائية)
  6. **واحد مو معنا** (نظام أدوار «فلان يسأل علان» + كشف سري للبطاقة + تصويت)
  7. **خمس خانات** (تحكيم فوري بالذكاء الاصطناعي `Groq AI` + كشف الغش والتكرار)
  8. **أسرع زر** (طابور ضغطات + تحكيم فوري واستبعاد)
  9. **بدون كلام** (تمثيل وتخمين من الجوال أو الغرفة)
  10. **خمّن الكلمة** (3 تلميحات متدرجة ذكية)
  - تدعم من **3 إلى 30 جولة**، إيقاف مؤقت، ومؤثرات صوتية.
- **التلاوة والأذان والإقامة:** أذان 3 مؤذنين + إقامة كاملة بصوت بشري (تعمل بدون إنترنت)، إذاعات القرآن الكريم المباشرة مع استمرار الصوت في الخلفية عند العودة للرئيسية.
- **فريقك الرياضي:** يجلب تلقائياً آخر نتيجة وموعد المباراة القادمة بتوقيت السعودية، ويُظهر زر **«📺 البث المباشر»** تلقائياً وقت المباراة فقط!
- **أدعية ذكية متغيرة مع الوقت:** تتجدد تلقائياً حسب وقت اليوم (صباح، ظهر، عصر، مساء، جمعة) عبر Groq AI.
- **لوحة تحكم شاملة من الجوال (`http://<TV_IP>:8765`):** ريموت، تغيير الثيم والألوان، تجربة الأذان والإقامة، رفع صورك للخلفية، وإضافة مفتاح `Groq API` ورابط البث المباشر.

</div>

---

## Install (English)

Run on Windows PowerShell (PC on the same Wi-Fi as your Android TV with USB Debugging enabled):

```powershell
irm https://ksa1350.github.io/UrTV7/install.ps1 | iex
```

Or paste this into any AI coding agent:

> Set up my TV with https://github.com/ksa1350/UrTV7: clone it and follow `docs/SETUP-PROMPT.md` step by step. You are on a computer on the same Wi-Fi as the TV.
