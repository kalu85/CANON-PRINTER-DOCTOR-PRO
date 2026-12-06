using System.Drawing;
using System.Windows.Forms;

namespace CanonPrinterDoctorPro;

public sealed class MainForm : Form
{
    private readonly Label _status = new()
    {
        AutoSize = true,
        Font = new Font("Segoe UI", 11),
        Text = "Ready. Connect your Canon printer with a USB cable."
    };

    public MainForm()
    {
        Text = "CANON PRINTER DOCTOR PRO";
        StartPosition = FormStartPosition.CenterScreen;
        MinimumSize = new Size(760, 520);
        Size = new Size(900, 620);
        BackColor = Color.FromArgb(245, 248, 252);
        Font = new Font("Segoe UI", 10);

        var header = new Panel
        {
            Dock = DockStyle.Top,
            Height = 104,
            BackColor = Color.FromArgb(18, 39, 72),
            Padding = new Padding(24)
        };
        header.Controls.Add(new Label
        {
            Dock = DockStyle.Top,
            Height = 38,
            Text = "CANON PRINTER DOCTOR PRO",
            ForeColor = Color.White,
            Font = new Font("Segoe UI", 18, FontStyle.Bold)
        });
        header.Controls.Add(new Label
        {
            Dock = DockStyle.Top,
            Height = 28,
            Text = "Simple printer checks. Clear explanations.",
            ForeColor = Color.FromArgb(205, 222, 245)
        });

        var content = new FlowLayoutPanel
        {
            Dock = DockStyle.Fill,
            Padding = new Padding(28),
            FlowDirection = FlowDirection.TopDown,
            WrapContents = false,
            AutoScroll = true
        };
        content.Controls.Add(new Label
        {
            AutoSize = true,
            MaximumSize = new Size(790, 0),
            Text = "Let's check your Canon printer step by step. Connect it and turn it on before starting.",
            Font = new Font("Segoe UI", 12),
            Margin = new Padding(0, 4, 0, 18)
        });

        var detect = MakeButton("Find my Canon printer");
        detect.Click += (_, _) => DetectPrinters();
        var troubleshoot = MakeButton("Help me solve a problem");
        troubleshoot.Click += (_, _) => MessageBox.Show(
            "Guided troubleshooting is planned for the next development stage.",
            "Troubleshooting", MessageBoxButtons.OK, MessageBoxIcon.Information);
        var report = MakeButton("View diagnostic report");
        report.Click += (_, _) => MessageBox.Show(
            "A report can be created after a diagnostic check is completed.",
            "Diagnostic report", MessageBoxButtons.OK, MessageBoxIcon.Information);
        var models = MakeButton("See supported Canon models");
        models.Click += (_, _) => ShowModelProfiles();
        var queue = MakeButton("Check print queue and Windows status");
        queue.Click += (_, _) => CheckPrintQueues();

        content.Controls.Add(detect);
        content.Controls.Add(troubleshoot);
        content.Controls.Add(report);
        content.Controls.Add(models);
        content.Controls.Add(queue);
        _status.Margin = new Padding(0, 18, 0, 0);
        content.Controls.Add(_status);

        Controls.Add(content);
        Controls.Add(header);
    }

    private static Button MakeButton(string text) => new()
    {
        Text = text,
        Width = 280,
        Height = 54,
        BackColor = Color.FromArgb(30, 111, 210),
        ForeColor = Color.White,
        FlatStyle = FlatStyle.Flat,
        Font = new Font("Segoe UI", 11, FontStyle.Bold),
        Margin = new Padding(0, 7, 0, 7),
        Cursor = Cursors.Hand
    };

    private void DetectPrinters()
    {
        _status.Text = "Checking printers registered with Windows...";
        var canonPrinters = PrinterDiscovery.GetInstalledPrinters()
            .Where(name => name.Contains("Canon", StringComparison.OrdinalIgnoreCase))
            .ToList();

        if (canonPrinters.Count == 0)
        {
            _status.Text = "No Canon printer is listed in Windows. Check its power, USB cable, and driver.";
            MessageBox.Show(
                "Windows did not report an installed Canon printer. This does not prove the printer is faulty. Check the cable and driver, then try again.",
                "No Canon printer found", MessageBoxButtons.OK, MessageBoxIcon.Warning);
            return;
        }

        _status.Text = $"Found {canonPrinters.Count} Canon printer(s) in the Windows printer list. Live hardware health is not yet verified.";
        var details = canonPrinters.Select(name =>
        {
            var profile = CanonModelProfiles.FindByPrinterName(name);
            var configuration = PrinterConfiguration.Read(name);
            var modelLine = profile is null
                ? "Model profile: not added yet"
                : $"Model profile: {profile.ModelName}";
            return $"{name}\n{modelLine}\nConfigured driver: {configuration.DriverName}\nConfigured port: {configuration.ConfiguredPort}\nRead result: {configuration.ReadStatus}";
        });
        MessageBox.Show(
            string.Join(Environment.NewLine + Environment.NewLine, details) +
            Environment.NewLine + Environment.NewLine +
            "Important: these are saved Windows settings. They do not confirm that the printer is online or that its hardware is healthy.",
            "Canon printer details", MessageBoxButtons.OK, MessageBoxIcon.Information);
    }

    private void CheckPrintQueues()
    {
        var canonPrinters = PrinterDiscovery.GetInstalledPrinters()
            .Where(name => name.Contains("Canon", StringComparison.OrdinalIgnoreCase))
            .ToList();

        if (canonPrinters.Count == 0)
        {
            MessageBox.Show(
                "No Canon printer is listed in Windows. Find your printer first and check its driver and connection.",
                "No Canon printer found", MessageBoxButtons.OK, MessageBoxIcon.Information);
            return;
        }

        _status.Text = "Reading Windows print queue information...";
        var results = canonPrinters.Select(name =>
        {
            var queue = PrinterQueueChecker.Read(name);
            return $"{name}\\nWindows printer status: {queue.PrinterStatus}\\nOffline setting: {queue.OfflineState}\\nPending jobs: {queue.PendingJobs}\\nCheck result: {queue.CheckResult}";
        });

        MessageBox.Show(
            string.Join(Environment.NewLine + Environment.NewLine, results) +
            Environment.NewLine + Environment.NewLine +
            "This reads Windows queue information only. It does not prove the printer is physically connected or that its hardware is healthy.",
            "Windows print queue check", MessageBoxButtons.OK, MessageBoxIcon.Information);
        _status.Text = "Windows print queue check finished. Review the result and its limitations.";
    }

    private static void ShowModelProfiles()
    {
        var details = CanonModelProfiles.All.Select(profile =>
            $"{profile.ModelName}\n{profile.UsbSupportNote}\n{profile.WifiSupportNote}");
        MessageBox.Show(
            string.Join(Environment.NewLine + Environment.NewLine, details) +
            Environment.NewLine + Environment.NewLine +
            "These are the first planned model profiles. Detection in Windows does not confirm every printer function.",
            "Initial supported Canon models", MessageBoxButtons.OK, MessageBoxIcon.Information);
    }
}
