# Build and reference notes

This directory is a frozen source snapshot, not a new build target wired into the existing GitHub Actions workflow.

## Android wrapper

- Application ID: `id.co.nitikopi.croaster`
- Version name: `1.0`
- Version code: `1`
- Minimum SDK: `23`
- Target SDK: `28`
- Compile SDK: `35`
- Java/Kotlin target: `17`
- Android entry point loads the bundled local asset at `file:///android_asset/dashboard.html`.

## Bundled dashboard

The local asset is the exact 108,293-byte HTML extracted from the user-provided reference APK. Its SHA-256 is recorded in `APK-SHA256.txt`.

## Build caution

The reference APK is a debug APK. A newly built APK may differ at the binary level because of build timestamps, toolchain, packaging, or signing even when the source and embedded dashboard are unchanged. Compare the embedded asset and APK internals before describing two APK files as identical.

The original reference APK binary is not included in this repository commit; see the root `README.md` in this baseline directory.
