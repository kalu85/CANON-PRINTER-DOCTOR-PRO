using Microsoft.Win32;

namespace CanonPrinterDoctorPro;

public sealed record PrinterConfigurationDetails(
    string DriverName,
    string ConfiguredPort,
    string ReadStatus);

public static class PrinterConfiguration
{
    // Reads configuration values only. It does not contact the printer or
    // prove that the cable, network, ink system, or hardware is working.
    public static PrinterConfigurationDetails Read(string printerName)
    {
        try
        {
            using var printersKey = Registry.LocalMachine.OpenSubKey(
                @"SYSTEM\CurrentControlSet\Control\Print\Printers");
            using var printerKey = printersKey?.OpenSubKey(printerName);

            if (printerKey is null)
                return new("Not available", "Not available",
                    "Windows configuration entry was not found.");

            var driver = Convert.ToString(printerKey.GetValue("Driver"));
            var port = Convert.ToString(printerKey.GetValue("Port"));

            return new(
                string.IsNullOrWhiteSpace(driver) ? "Not listed" : driver,
                string.IsNullOrWhiteSpace(port) ? "Not listed" : port,
                "Read from Windows configuration");
        }
        catch (UnauthorizedAccessException)
        {
            return new("Access denied", "Access denied",
                "Windows did not allow the configuration to be read.");
        }
        catch (System.Security.SecurityException)
        {
            return new("Access denied", "Access denied",
                "Windows security permissions blocked this read.");
        }
        catch (Exception)
        {
            return new("Could not read", "Could not read",
                "Windows did not provide these configuration details.");
        }
    }
}
