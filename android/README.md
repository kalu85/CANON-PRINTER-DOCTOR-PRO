# CANON PRINTER DOCTOR PRO — Android

Native Android app for Canon printer customer assistance and technician reporting.

## Current features
- Home screen and exact Canon PIXMA model selection
- Initial model list: G1010, G2000, G2010, G2012, G3000, G3010 and G3012
- Guided general troubleshooting for common complaints
- Read-only USB host support and attached USB device visibility check
- Technician report with customer complaint, customer-friendly explanation, exact warning, observations, tests, next checks and parts status
- Diagnosis status: not tested, suspected, or confirmed by documented evidence
- Interactive technician checklist
- Multi-page PDF export through Android's document save picker
- Canon India support links for models where direct links have been verified

## Build
Requires JDK 17 and Gradle 8.x compatible with Android Gradle Plugin 8.7.3.

```sh
gradle :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Limitations
The app currently reads Android USB device metadata only. It does not yet identify a connected Canon printer with certainty, send print commands, test printing, read printer error codes directly, or verify hardware health. A USB device appearing in Android is not proof that printing works.

Troubleshooting guidance is general unless explicitly tied to a verified Canon manual for the exact model and region. Do not use undocumented reset/service procedures or unsafe disassembly. Keep suspected causes separate from confirmed faults.
