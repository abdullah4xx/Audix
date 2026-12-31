# Contributing to Audix

Audix is a local music player for Android, built on the [Auxio](https://github.com/OxygenCobalt/Auxio) codebase. Bug reports and pull requests are welcome.

## Before you start

- **Bugs and small fixes** are fine as a pull request straight away.
- **Large changes** (a new screen, a new visual style, a new dependency) are worth an issue first. Audix has four interface styles over one shared component layer, so a change to a shared component lands in all four.

## Build

Requirements: JDK 21 and the Android SDK (`android-37.0`, `build-tools;37.0.0`).

```bash
git clone https://github.com/abdullah4xx/Audix.git
cd Audix

keytool -genkeypair -keystore release.jks -storetype PKCS12 \
  -alias upload -keyalg RSA -keysize 2048 -validity 10950 \
  -dname "CN=Audix" -storepass yourpassword -keypass yourpassword

KEYSTORE_PATH=$PWD/release.jks STORE_PASSWORD=yourpassword KEY_PASSWORD=yourpassword \
  ./gradlew :app:assembleRelease
```

`./gradlew :app:assembleDebug` builds a debug APK signed with the standard debug key. Its application id is `com.abdullah4xx.audix.debug`, so it installs beside the release build.

## Code layout

- `app/src/main/java/com/abdullah4xx/audix/` — the app: `data/` (repositories and settings), `playback/` (Media3 service and controllers), `ui/` (screens, components, themes), `audio/bluetooth/` (device intelligence), `update/` (in-app updater).
- `app/src/main/java/dev/ggoggam/inklet/` — the third-party ink-style components, kept as they are.
- `docs/` — the GitHub Pages landing page.
- `scripts/` — the screenshot and updater-proof helpers used by the workflows.

## Style

- Kotlin, Jetpack Compose, Media3. Keep new code in the package that owns the behaviour.
- Anything visual has to work in both directions: Audix ships English and Arabic with full RTL, so use `start`/`end` padding rather than `left`/`right`.
- Strings belong in `app/src/main/res/values/strings.xml` and `values-ar/strings.xml`; no user-facing text hardcoded in Kotlin.
- Run `./gradlew :app:lintDebug` before opening a pull request. The lint report is published without failing the build while the inherited warnings are worked down, so read the report rather than assuming a green run means clean.

## Releases

Releases are automatic. Any push to `main` that touches app code bumps the version from the newest tag, builds the signed APKs, checks the signing certificate against the previous release and publishes the GitHub Release. Do not edit the version in `app/build.gradle.kts` by hand and do not tag by hand; the workflow owns both.

## Licence

Audix is licensed under the **GNU General Public License v3.0 or later**. By contributing you agree that your work is published under the same licence. A distributed build has to publish its source, so keep the Auxio and Inklet notices intact (`LICENSE`, `app/src/main/java/dev/ggoggam/inklet/LICENSE_INKLET.txt`).
