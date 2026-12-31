<p align="center">
  <img src="docs/assets/banner.png" width="100%" alt="Audix — a local music player for Android" />
</p>

<h1 align="center">Audix</h1>

<p align="center">
  <strong>A clean, privacy-first music player for Android: your own library, Bluetooth audio device intelligence, Quran recitation protection, and four handcrafted visual styles.</strong>
</p>

<p align="center">
  <a href="https://abdullah4xx.github.io/Audix/"><strong>Website</strong></a> ·
  <a href="#العربية">العربية</a> ·
  <a href="#features">Features</a> ·
  <a href="#website--github-pages">GitHub Pages</a> ·
  <a href="#install">Install</a> ·
  <a href="#updates">Updates</a> ·
  <a href="#build-from-source">Build</a> ·
  <a href="#credits-and-licence">Licence</a>
</p>

<p align="center">
  <a href="https://github.com/abdullah4xx/Audix/releases/latest"><img src="https://img.shields.io/github/v/release/abdullah4xx/Audix?label=release&color=EDEDED&labelColor=0A0A0B" alt="Latest release" /></a>
  <a href="https://github.com/abdullah4xx/Audix/actions/workflows/build.yml"><img src="https://github.com/abdullah4xx/Audix/actions/workflows/build.yml/badge.svg" alt="Build" /></a>
  <a href="https://github.com/abdullah4xx/Audix/actions/workflows/pages.yml"><img src="https://github.com/abdullah4xx/Audix/actions/workflows/pages.yml/badge.svg" alt="Pages" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-EDEDED?labelColor=0A0A0B" alt="GPL-3.0" /></a>
</p>

<p align="center">
  <img src="docs/img/shot-1.png" width="23%" alt="Library" />
  <img src="docs/img/shot-2.png" width="23%" alt="Now playing" />
  <img src="docs/img/shot-3.png" width="23%" alt="Queue" />
  <img src="docs/img/shot-4.png" width="23%" alt="Settings" />
</p>

## What it is

Audix plays the music already on your phone. It reads the local library through `MediaStore`: no uploads, no account, no ads, no tracking. Open it, grant audio permission, and your songs, albums, artists, genres and playlists are ready.

Built in **Kotlin** and **Jetpack Compose** on **AndroidX Media3**, with a foreground playback service and `MediaSession` for lock-screen, notification and background playback. English and full right-to-left **Arabic**, with manual language switching.

The app has no server of its own. Network access is used only to check GitHub Releases for a newer version.

## Features

**Library**
- Songs, albums, artists, genres and playlists with instant search, sorting, filtering and customizable tabs.
- Album and artist pages with direct queueing and quick library rescans.

**Playback**
- Queue management, shuffle, repeat, and a fluid now-playing screen with a real scrubber.
- Crossfade, sleep timer, playback speed, pre-amp gain and a system equalizer shortcut.
- Smart volume boost: pressing volume up past 100% steps through 150%, 200%, 300% and 400%.
- Home-screen widget with the current track and transport controls.

**Bluetooth audio device intelligence**
- Detects connected and paired Bluetooth audio devices and identifies the active output route.
- Honest multi-source battery telemetry (`OS/HFP`, `BLE GATT BAS`, pluggable `BLE` advertisement decoders gated by RSSI proximity). It never invents a percentage and shows the age of a reading.
- **Universal audio device visual library:** 14 original, brand-free hardware visuals (open-fit TWS, in-ear TWS, stemless, stem, open-ear clip, sport ear-hook, bone conduction, over-ear, on-ear, neckband, speaker, charging case, display case, specialty) with automatic matching and a manual override.
- Auto play/pause on connect and disconnect, wear-sensor response when the earbuds broadcast it, low-battery alerts, connection notifications, custom names and favourites.

**Quran recitation safeguard**
- Any track recognised as Quran recitation, adhan, ruqyah, dua or adhkar, or recited by a qari, is never crossfaded, overlapped or faded out early, whatever the crossfade setting says. It is enforced inside the playback engine.

**Look and language**
- Four cohesive visual styles, each with a matching launcher icon: **Ink & paper**, **Material 3**, **Liquid Glass** and **Blur**, in light and dark.
- Full **English** and **Arabic (RTL)** with manual switching.

## Website & GitHub Pages

A bilingual static landing page lives in [`docs/`](docs/) and deploys to GitHub Pages on every push to `main` that touches it, through [`.github/workflows/pages.yml`](.github/workflows/pages.yml).

Live URL: **[https://abdullah4xx.github.io/Audix/](https://abdullah4xx.github.io/Audix/)**

## Updates

Audix updates itself inside the app:
- It checks the GitHub Releases API at most every six hours on launch, or any time from **Settings → About → Check now**.
- It compares `versionCode` with the installed app and downloads the signed APK asset.
- It verifies **both** the SHA-256 digest GitHub reports and the APK's signing certificate before handing the file to Android's installer. A file that fails either check is rejected and deleted.
- A notification tells you when the update is ready; tapping it opens the updates screen. The downloaded APK is removed after the install.

Every release is built and signed by CI with the app's fixed release key, and refuses to publish if that key is not the one the previous release used:

| Asset | What it is for |
| --- | --- |
| `Audix-<version>.apk` | Universal build, the file the website hands out |
| `Audix-update.apk` | Smaller arm64 build the in-app updater downloads |

## Install

Requires **Android 7.0+ (API 24)**. Download the latest APK from [GitHub Releases](https://github.com/abdullah4xx/Audix/releases/latest) and open it.

## Build from source

Requirements: **JDK 21** and the Android SDK (`android-37.0`, `build-tools;37.0.0`).

```bash
git clone https://github.com/abdullah4xx/Audix.git
cd Audix

# a throwaway key is enough for a local build
keytool -genkeypair -keystore release.jks -storetype PKCS12 \
  -alias upload -keyalg RSA -keysize 2048 -validity 10950 \
  -dname "CN=Audix" -storepass yourpassword -keypass yourpassword

KEYSTORE_PATH=$PWD/release.jks \
STORE_PASSWORD=yourpassword \
KEY_PASSWORD=yourpassword \
./gradlew :app:assembleRelease
```

The APK lands in `app/build/outputs/apk/release/`. A debug build (`./gradlew :app:assembleDebug`) uses the standard debug key and the id `com.abdullah4xx.audix.debug`, so it installs beside the release build.

Releases are cut by [`.github/workflows/release.yml`](.github/workflows/release.yml): any push to `main` that touches app code bumps the version from the newest tag, builds both signed APKs, checks the signing certificate against the previous release and publishes the GitHub Release. Pushes that only touch markdown, `docs/` or the workflows do not cut a release.

## Credits and licence

- Built on the [Auxio](https://github.com/OxygenCobalt/Auxio) codebase by OxygenCobalt (GPL-3.0).
- Ink-style components from [Inklet](https://github.com/ggoggam/inklet) by Daniel Belyi (MIT); its licence is kept at `app/src/main/java/dev/ggoggam/inklet/LICENSE_INKLET.txt`.
- Playback by **AndroidX Media3**.

Audix is free software under the **GNU General Public License v3.0 or later**. See [LICENSE](LICENSE).

---

## العربية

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
