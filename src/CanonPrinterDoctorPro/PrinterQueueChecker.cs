using System.Diagnostics;
using System.Text.Json;

namespace CanonPrinterDoctorPro;

public sealed record PrinterQueueDetails(
    string PrinterStatus,
    string OfflineState,
    string PendingJobs,
    string CheckResult);

public static class PrinterQueueChecker
{
    // Queries Windows print configuration only. It does not send a print job
    // or change queue/printer settings.
    public static PrinterQueueDetails Read(string printerName)
    {
        try
        {
            var safeName = printerName.Replace("'", "''");
            var script =
                "$p = Get-Printer -Name '" + safeName + "' -ErrorAction Stop; " +
                "$p | Select-Object Name, PrinterStatus, WorkOffline, JobCount | " +
                "ConvertTo-Json -Compress";

            using var process = new Process
            {
                StartInfo = new ProcessStartInfo
                {
                    FileName = "powershell.exe",
                    UseShellExecute = false,
                    RedirectStandardOutput = true,
                    RedirectStandardError = true,
                    CreateNoWindow = true
                }
            };
            process.StartInfo.ArgumentList.Add("-NoProfile");
            process.StartInfo.ArgumentList.Add("-NonInteractive");
            process.StartInfo.ArgumentList.Add("-ExecutionPolicy");
            process.StartInfo.ArgumentList.Add("Bypass");
            process.StartInfo.ArgumentList.Add("-Command");
            process.StartInfo.ArgumentList.Add(script);

            process.Start();
            var outputTask = process.StandardOutput.ReadToEndAsync();
            var errorTask = process.StandardError.ReadToEndAsync();

            if (!process.WaitForExit(8000))
            {
                process.Kill(entireProcessTree: true);
                return Unavailable("Windows print check timed out.");
            }

            var output = outputTask.GetAwaiter().GetResult();
            if (process.ExitCode != 0 || string.IsNullOrWhiteSpace(output))
                return Unavailable("Windows could not read this printer's queue.");

            using var document = JsonDocument.Parse(output);
            var root = document.RootElement;

            var status = ReadValue(root, "PrinterStatus");
            var offline = ReadValue(root, "WorkOffline");
            var jobs = ReadValue(root, "JobCount");

            return new(
                string.IsNullOrWhiteSpace(status) ? "Not reported" : status,
                offline.Equals("True", StringComparison.OrdinalIgnoreCase) ? "Marked offline" :
                    offline.Equals("False", StringComparison.OrdinalIgnoreCase) ? "Not marked offline" : "Not reported",
                string.IsNullOrWhiteSpace(jobs) ? "Not reported" : jobs,
                "Read from Windows print queue");
        }
        catch (Exception)
        {
            return Unavailable("This Windows print queue check is not available on this computer.");
        }
    }

    private static string ReadValue(JsonElement root, string propertyName)
    {
        if (!root.TryGetProperty(propertyName, out var value))
            return string.Empty;

        return value.ValueKind == JsonValueKind.Null
            ? string.Empty
            : value.ToString();
    }

    private static PrinterQueueDetails Unavailable(string reason) =>
        new("Not checked", "Not checked", "Not checked", reason);
}
