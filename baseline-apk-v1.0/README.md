# NitiKopi Android APK — active source

This directory contains the **single active Android APK source** on branch `fix/apk-v1-auto-connect`.

## Source of truth

- Android project: `android-app/`
- Embedded dashboard: `android-app/app/src/main/assets/dashboard.html`
- Android bridge: `android-app/app/src/main/java/id/co/nitikopi/croaster/MainActivity.kt`
- Version: **1.1**
- Build workflow: `.github/workflows/build-baseline-apk.yml`

The embedded `dashboard.html` is the authoritative dashboard used by the APK. Edit this file for APK changes; do not edit a similarly named HTML file elsewhere unless the task explicitly targets that separate project.

## Build

GitHub Actions runs `Build NitiKopi APK V1.1 Demo` when files under this Android project or its workflow change. The resulting APK is uploaded as a workflow artifact with a versioned filename.

## Included functionality

- Local WebView dashboard and ESP32 WebSocket connection
- Demo Roast simulation
- PDF export through Android's document save dialog
- Saved GAS and AIRFLOW values displayed below AROMA

## Rules

- Do not maintain a second Android project or duplicate build workflow.
- Do not commit generated APKs or ZIP build artifacts here; download build artifacts from GitHub Actions.
- Keep ESP32 firmware and standalone dashboard files outside this APK source unless explicitly requested.
