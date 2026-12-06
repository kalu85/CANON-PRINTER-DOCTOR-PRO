# CANON PRINTER DOCTOR PRO

A Windows-first diagnostic assistant for Canon printers. It explains printer problems in simple language and separates confirmed observations from possible causes.

## Initial model targets
- Canon PIXMA G1010
- Canon PIXMA G2000
- Canon PIXMA G2010
- Canon PIXMA G2012
- Canon PIXMA G3000
- Canon PIXMA G3010
- Canon PIXMA G3012

Connection features must be verified against each model and regional specification. Wi-Fi diagnostics will only be enabled for models that actually support Wi-Fi.

## First release plan
- Simple Windows interface
- Windows printer discovery
- Model and driver information
- Basic communication and print-queue checks
- Safe, guided troubleshooting
- Diagnostic report export
- Expandable Canon model profiles

## Important limitations
A computer connection cannot reveal every internal hardware fault. Findings will be labelled **Detected**, **Possible cause**, or **Not checked**. The app will not claim to repair hardware, run undocumented service commands, or flash firmware.

## Build
Requires the .NET 8 SDK on Windows.

```powershell
dotnet build src/CanonPrinterDoctorPro/CanonPrinterDoctorPro.csproj --configuration Release
dotnet run --project src/CanonPrinterDoctorPro/CanonPrinterDoctorPro.csproj
```

Project status: initial application scaffold.
