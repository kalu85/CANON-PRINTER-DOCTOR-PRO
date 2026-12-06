package com.canonprinterdoctorpro

/** Offline reference transcribed from Canon's official PIXMA G2010 series online manual. */
internal object CanonReference {
    const val CANON_INDIA_SUPPORT_URL = "https://in.canon/en/support"
    const val G2010_ERRORS_URL = "https://ij.manual.canon/ij/webmanual/Manual/All/G2010%20series/EN/NTR/ntr_t_07_01_c.html"
    const val G2010_PRINT_URL = "https://ij.manual.canon/ij/webmanual/Manual/All/G2010%20series/EN/NTR/ntr_t_03_01_c.html"
    const val G2010_COMMUNICATION_URL = "https://ij.manual.canon/ij/webmanual/Manual/All/G2010%20series/EN/NTR/ntr_t_07_02.html"
    const val G2010_USB_URL = "https://ij.manual.canon/ij/webmanual/Manual/All/G2010%20series/EN/NTR/ntr_t_05_04.html"

    data class Entry(
        val codes: Set<String>,
        val title: String,
        val cause: String,
        val action: String
    )

    val entries = listOf(
        Entry(setOf("E02", "1000", "3442", "3443", "3444", "3445"), "E02 / support codes 1000, 3442–3445", "The printer is out of paper, or manual duplex printing needs the other side.", "Load paper or follow the computer's manual-duplex prompt, as described in the Canon manual."),
        Entry(setOf("E03", "1300"), "E03 / support code 1300", "Paper is jammed.", "Follow Canon's model-specific paper-jam instructions. Do not force paper or internal parts."),
        Entry(setOf("E04", "1470"), "E04 / support code 1470", "The cartridge is not installed properly.", "Follow the official manual's cartridge installation check. Do not force or dismantle parts."),
        Entry(setOf("E05", "1403", "1430", "1471", "1476"), "E05 / cartridge recognition codes", "The cartridge cannot be recognized.", "Use Canon's official instructions for the exact support code. If it remains, contact Canon support."),
        Entry(setOf("E07", "1474", "1475"), "E07 / support codes 1474 or 1475", "The appropriate print head (cartridge) is not installed.", "Check the exact model's official Canon instructions for the correct print head. Do not force or dismantle parts."),
        Entry(setOf("E08", "1700", "1701"), "E08 / support codes 1700 or 1701", "Canon describes the ink absorber as almost full.", "Follow Canon's guidance and contact an authorized Canon service centre if required. This app does not provide reset procedures."),
        Entry(setOf("E09", "1890"), "E09 / support code 1890", "Protective material or tape may still be attached to the FINE print head (cartridge) holder.", "If the printer was recently unpacked or set up, follow Canon's official setup instructions for this exact model. Do not force or dismantle parts."),
        Entry(setOf("E14", "1473"), "E14 / support code 1473", "The cartridge cannot be recognized.", "Use Canon's official instructions for support code 1473. If it remains, contact Canon support."),
        Entry(setOf("E15", "1472"), "E15 / support code 1472", "The cartridge cannot be recognized.", "Use Canon's official instructions for support code 1472. If it remains, contact Canon support."),
        Entry(setOf("E57", "2900"), "E57 / support code 2900", "Scanning the print head alignment sheet failed.", "Follow the Canon manual's print head alignment instructions and check the displayed message. Do not guess at alignment settings."),
        Entry(setOf("E60", "1640"), "E60 / support code 1640", "The remaining ink in one of the tanks may have reached the lower limit line.", "Check the ink tank level visually and follow Canon's official refill instructions for the exact model. Do not guess the ink type."),
        Entry(setOf("P02", "5100"), "P02 / support code 5100", "Canon lists this as a printer error.", "Use Canon's official troubleshooting guidance. If it remains, contact Canon support."),
        Entry(setOf("P03", "5011", "5012", "P05", "5050", "P06", "5400", "P09", "5700", "P22", "6000", "P27", "6800", "6801", "6930", "6931", "6932", "6933", "6936", "6937", "6938", "6940", "6941", "6942", "6943", "6944", "6945", "6946", "P28", "P29"), "Printer error / Canon service codes", "Canon groups these support codes under printer errors.", "Follow Canon's instruction to turn the printer off and unplug it, then reconnect and turn it on. If the error remains, contact a Canon service centre."),
        Entry(setOf("P07", "5B00", "5B01"), "P07 / support codes 5B00 or 5B01", "Canon lists this as a printer error.", "Contact an authorized Canon service centre. This app does not provide service-mode or reset instructions."),
        Entry(setOf("P08", "5200", "5205", "5206"), "P08 / support codes 5200, 5205 or 5206", "Canon lists this as a printer error.", "Follow the official Canon instructions for the exact support code. If it remains, contact Canon support."),
        Entry(setOf("P10", "B202", "B203", "B204", "B205"), "P10 / support codes B202–B205", "Canon lists this as a printer error.", "Turn the printer off and unplug it as Canon instructs, then contact a Canon service centre. Do not attempt internal repair.")
    )
}
