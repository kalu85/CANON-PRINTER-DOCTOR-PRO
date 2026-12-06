package com.canonprinterdoctorpro

/** Offline reference transcribed from Canon's official PIXMA G2010 series online manual. */
internal object CanonReference {
    const val G2010_ERRORS_URL = "https://ij.manual.canon/ij/webmanual/Manual/All/G2010%20series/EN/NTR/ntr_t_07_01_c.html"
    const val G2010_PRINT_URL = "https://ij.manual.canon/ij/webmanual/Manual/All/G2010%20series/EN/NTR/ntr_t_03_01_c.html"

    data class Entry(
        val codes: Set<String>,
        val title: String,
        val cause: String,
        val action: String
    )

    val entries = listOf(
        Entry(setOf("E02", "1000"), "E02 / support code 1000", "The printer is out of paper.", "Load paper as described in the Canon manual."),
        Entry(setOf("E03", "1300"), "E03 / support code 1300", "Paper is jammed.", "Follow Canon's model-specific paper-jam instructions. Do not force paper or internal parts."),
        Entry(setOf("E04", "1470"), "E04 / support code 1470", "The cartridge is not installed properly.", "Follow the official manual's cartridge installation check. Do not force or dismantle parts."),
        Entry(setOf("E05", "1403", "1430", "1471", "1476"), "E05 / cartridge recognition codes", "The cartridge cannot be recognized.", "Use Canon's official instructions for the exact support code. If it remains, contact Canon support."),
        Entry(setOf("E08", "1700", "1701"), "E08 / support codes 1700 or 1701", "Canon describes the ink absorber as almost full.", "Follow Canon's guidance and contact an authorized Canon service centre if required. This app does not provide reset procedures."),
        Entry(setOf("P02", "5100"), "P02 / support code 5100", "Canon lists this as a printer error.", "Use Canon's official troubleshooting guidance. If it remains, contact Canon support."),
        Entry(setOf("P07", "5B00", "5B01"), "P07 / support codes 5B00 or 5B01", "Canon lists this as a printer error.", "Contact an authorized Canon service centre. This app does not provide service-mode or reset instructions."),
        Entry(setOf("P10", "B202", "B203", "B204", "B205"), "P10 / support codes B202–B205", "Canon lists this as a printer error.", "Turn the printer off and unplug it as Canon instructs, then contact a Canon service centre. Do not attempt internal repair.")
    )
}
