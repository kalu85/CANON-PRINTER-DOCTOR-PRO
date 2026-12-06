using System.Drawing.Printing;

namespace CanonPrinterDoctorPro;

public static class PrinterDiscovery
{
    // Reads the Windows printer list. This is not a direct hardware health test
    // and does not prove that a printer is physically connected.
    public static IReadOnlyList<string> GetInstalledPrinters()
    {
        var names = new List<string>();
        foreach (string printerName in PrinterSettings.InstalledPrinters)
        {
            if (!string.IsNullOrWhiteSpace(printerName))
                names.Add(printerName);
        }

        return names.OrderBy(name => name, StringComparer.OrdinalIgnoreCase).ToArray();
    }
}
