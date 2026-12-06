namespace CanonPrinterDoctorPro;

public sealed record CanonModelProfile(
    string ModelName,
    string UsbSupportNote,
    string WifiSupportNote);

public static class CanonModelProfiles
{
    // These are recognition profiles for the first release, not proof that a
    // printer is connected or that every regional hardware variant is identical.
    public static IReadOnlyList<CanonModelProfile> All { get; } =
    [
        Create("Canon PIXMA G1010", "USB model profile", "Wi-Fi not verified; not enabled"),
        Create("Canon PIXMA G2000", "USB model profile", "Wi-Fi not verified; not enabled"),
        Create("Canon PIXMA G2010", "USB model profile", "Wi-Fi not verified; not enabled"),
        Create("Canon PIXMA G2012", "USB model profile", "Wi-Fi not verified; not enabled"),
        Create("Canon PIXMA G3000", "USB model profile", "Wi-Fi not verified; not enabled"),
        Create("Canon PIXMA G3010", "USB model profile", "Wi-Fi not verified; not enabled"),
        Create("Canon PIXMA G3012", "USB model profile", "Wi-Fi not verified; not enabled")
    ];

    public static CanonModelProfile? FindByPrinterName(string printerName) =>
        All.FirstOrDefault(profile =>
            printerName.Contains(profile.ModelName.Replace("Canon PIXMA ", ""),
                StringComparison.OrdinalIgnoreCase));

    private static CanonModelProfile Create(string modelName, string usbNote, string wifiNote) =>
        new(modelName, usbNote, wifiNote);
}
