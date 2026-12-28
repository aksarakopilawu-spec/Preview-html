# NitiKopi Android APK — active project

This is the active Android project used to build the NitiKopi APK.

- Dashboard asset: `app/src/main/assets/dashboard.html`
- Android WebView and PDF bridge: `app/src/main/java/id/co/nitikopi/croaster/MainActivity.kt`
- App configuration and version: `app/build.gradle.kts`
- Build workflow: `../../.github/workflows/build-baseline-apk.yml`

Read the full developer guide before making changes:

`../DEVELOPMENT-GUIDE.md`

The folder name `baseline-apk-v1.0` is retained for repository history. The Android project in this folder is the active V1.1 development source; it is not a frozen V1.0 copy.

Do not create another Android project or build workflow for the same APK. Keep generated APK files in GitHub Actions artifacts rather than committing binaries into this source folder.
