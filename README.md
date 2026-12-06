# CANON PRINTER DOCTOR PRO

A Canon-only printer problem solver. Android is the first priority, with a Windows desktop companion.

## Initial Canon PIXMA model targets
- Canon PIXMA G1010
- Canon PIXMA G2000
- Canon PIXMA G2010
- Canon PIXMA G2012
- Canon PIXMA G3000
- Canon PIXMA G3010
- Canon PIXMA G3012

Model-specific features must be verified against the exact regional model. Wi-Fi troubleshooting must not assume wireless support unless Canon specifications confirm it.

## Current Android problem-solving features
- Select the exact Canon PIXMA model
- Guided first checks for printing, paper feed, print quality, scanner, USB/Wi-Fi connection, and error warnings
- Read-only Android USB-host and attached-device visibility check
- Official Canon support/manual links where model-specific links have been verified

## Current Windows problem-solving features
- Guided first checks for common Canon printer problems
- Canon printer discovery from the Windows printer list
- Read-only configured driver, port, and print-queue information
- Initial Canon model profiles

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
The app does not yet prove physical printer health, perform a print test, communicate with Canon printer firmware, read printer error codes directly, or diagnose internal hardware faults. Android USB visibility and Windows printer-list entries are not proof of live printer communication. Troubleshooting advice is a set of safe first checks, not a confirmed diagnosis.

Do not use undocumented service commands, unofficial reset tools, firmware flashing, or instructions that require unsafe disassembly. Use official Canon documentation for the exact model and region. A feature is not complete until its relevant build and practical device testing have passed.
