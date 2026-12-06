# CANON PRINTER DOCTOR PRO — Android

This is the native Android application, separate from the existing Windows .NET app.

## First starter release
- Simple Android home screen
- Initial Canon PIXMA model list: G1010, G2000, G2010, G2012, G3000, G3010 and G3012
- Basic safe troubleshooting checklist
- Honest USB/OTG compatibility notes

## Build
Requires JDK 17 and Gradle 8.9 or compatible Gradle 8.x for Android Gradle Plugin 8.7.3.

Run: gradle :app:assembleDebug

APK output: app/build/outputs/apk/debug/app-debug.apk.

## Current limitations
This is an early UI starter, not a finished diagnostic tool. It does not yet detect printers, read hardware errors, scan Wi-Fi devices, or perform repairs. Android USB host support varies by phone and printer; USB diagnostics will be implemented only after compatibility testing. Use the exact Canon model's official manual for model-specific error meanings.
