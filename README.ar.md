<p align="center">
  <img src="docs/assets/banner.png" width="100%" alt="أوديكس — مشغّل موسيقى لأندرويد" />
</p>

<h1 align="center">أوديكس</h1>

<p align="center">
  <strong>مشغّل موسيقى محلي وأنيق لأندرويد: مكتبتك على جهازك، ذكاء متكامل لأجهزة البلوتوث، حماية التلاوات القرآنية، وأربعة أنماط تصميم متكاملة.</strong>
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="https://abdullah4xx.github.io/Audix/">الموقع</a> ·
  <a href="https://github.com/abdullah4xx/Audix/releases/latest">التحميل</a>
</p>

<p align="center">
  <a href="https://github.com/abdullah4xx/Audix/releases/latest"><img src="https://img.shields.io/github/v/release/abdullah4xx/Audix?label=release&color=EDEDED&labelColor=0A0A0B" alt="أحدث إصدار" /></a>
  <a href="https://github.com/abdullah4xx/Audix/actions/workflows/build.yml"><img src="https://github.com/abdullah4xx/Audix/actions/workflows/build.yml/badge.svg" alt="البناء" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-EDEDED?labelColor=0A0A0B" alt="GPL-3.0" /></a>
</p>

<p align="center">
  <img src="docs/img/shot-1.png" width="23%" alt="المكتبة" />
  <img src="docs/img/shot-2.png" width="23%" alt="قيد التشغيل" />
  <img src="docs/img/shot-3.png" width="23%" alt="قائمة الانتظار" />
  <img src="docs/img/shot-4.png" width="23%" alt="الإعدادات" />
</p>

**مشغّل موسيقى محلي وأنيق لأندرويد: مكتبتك على جهازك، ذكاء متكامل لأجهزة البلوتوث، حماية التلاوات القرآنية، وأربعة أنماط تصميم متكاملة.**

- 🌐 **الموقع الرسمي:** [https://abdullah4xx.github.io/Audix/](https://abdullah4xx.github.io/Audix/)
- ⬇️ **التحميل:** [أحدث إصدار على GitHub Releases](https://github.com/abdullah4xx/Audix/releases/latest)

أوديكس (Audix) يشغّل الصوتيات الموجودة على الهاتف مباشرةً، دون رفع أو حساب أو إعلانات أو تتبّع، ومكتوب بـ **Kotlin** و**Jetpack Compose** فوق محرّك **AndroidX Media3**، بدعم كامل للعربية واتجاه اليمين إلى اليسار (RTL).

### أبرز المزايا

- **المكتبة والتشغيل:** أغانٍ وألبومات وفنانون وأنواع وقوائم تشغيل مع بحث وترتيب وتصفية، انتقال تدريجي، مؤقت نوم، سرعة تشغيل، معادل صوت، وويدجت للشاشة الرئيسية.
- **مضاعفة الصوت الذكية:** رفع الصوت بعد 100% يرفعه إلى 150% ثم 200% ثم 300% ثم 400%.
- **ذكاء أجهزة البلوتوث:** اكتشاف الأجهزة المتصلة والمقترنة، قراءات بطارية حقيقية من عدة مصادر (`HFP` / `GATT BAS` / بث `BLE`) مع توضيح وقت القراءة أو عدم الدعم، و**مكتبة من 14 مجسّمًا أصليًا** لأشكال السماعات مع تعرّف تلقائي وإمكانية التحديد اليدوي، إضافةً إلى إيقاف/استئناف تلقائي ومستشعر الأذن وتنبيهات البطارية المنخفضة.
- **حماية التلاوات القرآنية:** أي تلاوة أو أذان أو رقية أو دعاء أو أذكار لا يُدمج مع غيره ولا يُخفَّض صوته قبل نهايته، والضبط داخل محرّك التشغيل نفسه.
- **المظهر واللغة:** أربعة أنماط بصرية (**حبر وورق**، **ماتيريال 3**، **زجاج سائل**، **ضبابي**) بالوضعين الفاتح والداكن مع أيقونات مطابقة، وتبديل يدوي بين العربية والإنجليزية.
- **التحديث الذاتي الآمن:** يتحقق من إصدارات GitHub ويتأكد من بصمة **SHA-256** وشهادة التوقيع قبل تثبيت التحديث، والإشعار يفتح شاشة التحديثات مباشرة.

### الموقع والنشر التلقائي (GitHub Pages)

يوجد موقع تعريفي ثنائي اللغة (عربي / إنجليزي) داخل مجلد [`docs/`](docs/)، ويُنشر تلقائيًا على **GitHub Pages** بمجرد رفع تعديلات على المجلد إلى فرع `main`.

الرابط: **[https://abdullah4xx.github.io/Audix/](https://abdullah4xx.github.io/Audix/)**

### الإصدارات والتوقيع

كل تعديل على كود التطبيق في فرع `main` يُنتج إصدارًا موقّعًا تلقائيًا في GitHub Releases: يُرفع رقم الإصدار من آخر وسم، ويُبنى ملفّا APK، ويُقارن مفتاح التوقيع بالإصدار السابق قبل النشر. مفتاح التوقيع ثابت وخاص بهذا التطبيق وحده.

### الحقوق والترخيص

- مبني على مشروع [Auxio](https://github.com/OxygenCobalt/Auxio) لصاحبه OxygenCobalt.
- مكوّنات الحبر مأخوذة من [Inklet](https://github.com/ggoggam/inklet) لصاحبه Daniel Belyi (رخصة MIT).
- مرخّص تحت **GNU GPL v3.0** — النص الكامل في [LICENSE](LICENSE).
