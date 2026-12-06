# CANON PRINTER DOCTOR PRO

A Canon-only printer help and technician-assistance project with Android-first development and a Windows desktop companion.

## Initial Canon PIXMA model targets
- Canon PIXMA G1010
- Canon PIXMA G2000
- Canon PIXMA G2010
- Canon PIXMA G2012
- Canon PIXMA G3000
- Canon PIXMA G3010
- Canon PIXMA G3012

Model-specific features must be verified against the exact regional model. Wi-Fi features will only be enabled where Canon specifications confirm support.

## Current Android features
- Exact model selection and supported-model list
- Guided first checks for common customer complaints
- Read-only Android USB-host/device visibility information
- Technician report with observations, test results, diagnosis status and checklist
- Customer-friendly explanation field
- Multi-page PDF report export using Android's document save picker
- Official Canon support links where model-specific links have been verified

## Current Windows features
- Canon printer discovery from the Windows printer list
- Read-only configured driver and port information
- Read-only Windows print-queue status
- Initial model profiles

## Build
Windows requires the .NET 8 SDK:
```powershell
dotnet build src/CanonPrinterDoctorPro/CanonPrinterDoctorPro.csproj --configuration Release
dotnet run --project src/CanonPrinterDoctorPro/CanonPrinterDoctorPro.csproj
```

Android requires JDK 17 and a compatible Gradle 8.x installation:
```sh
cd android
gradle :app:assembleDebug
```

## Important limitations and safety
The current app does not yet prove physical printer health, perform a print test, communicate with Canon printer firmware, or diagnose internal hardware faults. Android USB visibility is not proof of Canon identity or printing capability. Findings must remain clearly labelled as observed, suspected, confirmed by a documented test, or not checked.

Do not use undocumented service commands, unofficial reset tools, firmware flashing, or instructions that require unsafe disassembly. Use official Canon documentation for the exact model and region. A feature is not complete until its relevant build and practical device testing have passed.
