using System.Diagnostics;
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
            Text = "Canon printer problem solver",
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
            Text = "Choose the problem you see. Follow safe checks and understand what each result means.",
            Font = new Font("Segoe UI", 12),
            Margin = new Padding(0, 4, 0, 18)
        });

        var detect = MakeButton("Find my Canon printer");
        detect.Click += (_, _) => DetectPrinters();
        var troubleshoot = MakeButton("Solve a printer problem");
        troubleshoot.Click += (_, _) => SolvePrinterProblem();
        var models = MakeButton("See supported Canon models");
        models.Click += (_, _) => ShowModelProfiles();
        var queue = MakeButton("Check print queue and Windows status");
        queue.Click += (_, _) => CheckPrintQueues();
        var canonGuide = MakeButton("Open Canon G2010 communication guide");
        canonGuide.Click += (_, _) => OpenCanonCommunicationGuide();

        content.Controls.Add(detect);
        content.Controls.Add(troubleshoot);
        content.Controls.Add(models);
        content.Controls.Add(queue);
        content.Controls.Add(canonGuide);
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

    private void SolvePrinterProblem()
    {
        var problems = new[]
        {
            "Printer does not print",
            "Paper does not feed / paper jam warning",
            "Print is faded, streaky or has missing lines",
            "Scanner does not work",
            "USB connection problem",
            "Writing / output / communication error",
            "Wi-Fi connection problem",
            "Error code or warning light"
        };

        using var dialog = new Form
        {
            Text = "Choose your printer problem",
            StartPosition = FormStartPosition.CenterParent,
            FormBorderStyle = FormBorderStyle.FixedDialog,
            MinimizeBox = false,
            MaximizeBox = false,
            ClientSize = new Size(440, 190),
            BackColor = Color.FromArgb(245, 248, 252)
        };
        dialog.Controls.Add(new Label { Text = "Select the problem you are experiencing:", AutoSize = true, Location = new Point(18, 18) });
        var choice = new ComboBox { DropDownStyle = ComboBoxStyle.DropDownList, Location = new Point(18, 52), Width = 400 };
        choice.Items.AddRange(problems);
        choice.SelectedIndex = 0;
        var continueButton = MakeButton("Show safe checks");
        continueButton.Location = new Point(18, 105);
        continueButton.Click += (_, _) => dialog.DialogResult = DialogResult.OK;
        dialog.Controls.Add(choice);
        dialog.Controls.Add(continueButton);
        if (dialog.ShowDialog(this) != DialogResult.OK || choice.SelectedItem is not string problem) return;
        var advice = problem switch
        {
            "Printer does not print" => "1. Confirm power and ready status.\n\n2. Note any warning light or display message.\n\n3. Check paper is loaded correctly.\n\n4. Confirm the correct Canon printer is selected and the Windows queue is not paused.\n\n5. Check the exact model's official Canon manual.",
            "Paper does not feed / paper jam warning" => "1. Use paper size and type listed in the manual.\n\n2. Check paper is flat, dry and undamaged.\n\n3. Do not overfill the tray; adjust guides gently.\n\n4. Follow the exact model's official jam-removal instructions. Never force parts.",
            "Print is faded, streaky or has missing lines" => "1. Confirm paper type and print settings.\n\n2. Check ink levels using normal model instructions.\n\n3. If supported, print a nozzle check using the official manual.\n\n4. Follow Canon guidance before cleaning; repeated cleaning can consume ink.",
            "Scanner does not work" => "1. Confirm the exact model includes a scanner.\n\n2. Check the lid and original placement.\n\n3. Check the correct Canon scanning software is installed.\n\n4. This app does not yet communicate directly with the scanner.",
            "USB connection problem" => "1. Confirm the printer is powered on.\n\n2. Reseat the USB cable and inspect it for visible damage.\n\n3. Try a known-good compatible cable and USB port if available.\n\n4. Check whether Windows lists the exact Canon printer and driver.\n\n5. A Windows list entry does not prove live communication or printer health.",
            "Writing / output / communication error" => "For the PIXMA G2010 series, Canon recommends checking that the printer is powered on and ready, the USB cable is firmly connected at both ends, and the printer is connected directly to the computer rather than through a USB hub. If available, compare with a known-good compatible cable. Check that the correct Canon MP Drivers are installed and review the printer device status in Windows Device Manager.\n\nThis is a documented first-check path, not a live diagnosis. The linked Canon page is for the G2010 series; other models need their own official manual.",
            "Wi-Fi connection problem" => "1. Confirm your exact regional model supports Wi-Fi.\n\n2. Follow the Canon wireless setup guide for that model.\n\n3. Check the phone/computer and printer are on the required network.\n\n4. Do not assume similar model numbers have identical features.",
            _ => "Record the complete error code or light pattern and exact model/region. Error meanings can differ by model. This version has no verified error-code database yet, so it will not guess. Use the exact model's official Canon manual. Avoid unofficial resets and hidden service procedures."
        };
        _status.Text = "Problem selected: " + problem + ". Review the safe checks and their limitations.";
        MessageBox.Show(advice + "\n\nThese are first checks, not a confirmed diagnosis. Stop if a step requires force, opening the printer, or touching internal electrical parts.", problem, MessageBoxButtons.OK, MessageBoxIcon.Information);
    }
    private void OpenCanonCommunicationGuide()
    {
        const string url = "https://ij.manual.canon/ij/webmanual/Manual/All/G2010%20series/EN/NTR/ntr_t_07_02.html";
        try
        {
            Process.Start(new ProcessStartInfo(url) { UseShellExecute = true });
            _status.Text = "Opened Canon official G2010 series communication-error guidance.";
        }
        catch (Exception ex)
        {
            _status.Text = "Could not open the Canon guide. Open this URL in your browser: " + url;
            MessageBox.Show("Could not open the Canon page automatically.\n\n" + url + "\n\n" + ex.Message, "Canon guide", MessageBoxButtons.OK, MessageBoxIcon.Information);
        }
    }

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
            return $"{name}\nWindows printer status: {queue.PrinterStatus}\nOffline setting: {queue.OfflineState}\nPending jobs: {queue.PendingJobs}\nCheck result: {queue.CheckResult}";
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
