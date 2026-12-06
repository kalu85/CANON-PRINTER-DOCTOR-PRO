package com.canonprinterdoctorpro

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.os.Bundle
import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val models = listOf(
        "Canon PIXMA G1010", "Canon PIXMA G2000", "Canon PIXMA G2010",
        "Canon PIXMA G2012", "Canon PIXMA G3000", "Canon PIXMA G3010",
        "Canon PIXMA G3012"
    )
    private var selectedModel: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        migrateCheckHistory()
        selectedModel = getSharedPreferences("canon_problem_solver", Context.MODE_PRIVATE)
            .getString("selected_model", null)
            ?.takeIf { it in models }
        showHome()
    }

    // Move existing history out of the settings file before Android can back it up again.
    private fun migrateCheckHistory() {
        val settings = getSharedPreferences("canon_problem_solver", Context.MODE_PRIVATE)
        val historyPrefs = getSharedPreferences("canon_check_history", Context.MODE_PRIVATE)
        if (!historyPrefs.contains("check_history")) {
            val legacyHistory = settings.getString("check_history", null)
            if (legacyHistory != null) {
                historyPrefs.edit().putString("check_history", legacyHistory).commit()
            }
        }
        settings.edit().remove("check_history").commit()
    }

    private fun baseLayout() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(24, 28, 24, 28)
        setBackgroundColor(0xFFF4F7FB.toInt())
    }

    private fun addText(parent: LinearLayout, value: String, size: Float, bold: Boolean = false) {
        parent.addView(TextView(this).apply {
            text = value
            textSize = size
            setTextColor(0xFF172B4D.toInt())
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(0, 8, 0, 12)
        })
    }

    private fun addButton(parent: LinearLayout, label: String, action: () -> Unit) {
        parent.addView(Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { action() }
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = 10
        })
    }

    private fun showPage(content: LinearLayout) {
        setContentView(ScrollView(this).apply { addView(content) })
    }

    private fun showHome() {
        val content = baseLayout()
        addText(content, "CANON PRINTER DOCTOR PRO", 23f, true)
        addText(content, "Android edition · Canon printer problem solver", 15f)
        addText(content, "Selected model: ${selectedModel ?: "Not selected"}", 16f, true)
        addButton(content, "Choose my Canon model") { chooseModel() }
        addButton(content, "Solve a printer problem") { showProblemChoices() }
        addButton(content, "Canon verified problem library") { showCanonReferenceLibrary() }
        addButton(content, "My saved check history") { showCheckHistory() }
        addButton(content, "Supported Canon models") { showModels() }
        addButton(content, "Check USB connection") { showUsbInfo() }
        addButton(content, "Official Canon support and manuals") { showOfficialSupport() }
        addText(content, "Choose your Canon model, select the problem, and follow the safe checks. Live printer diagnosis is not available yet.", 13f)
        showPage(content)
    }

    private fun chooseModel() {
        val currentIndex = models.indexOf(selectedModel).takeIf { it >= 0 } ?: 0
        AlertDialog.Builder(this)
            .setTitle("Select your exact Canon model")
            .setSingleChoiceItems(models.toTypedArray(), currentIndex) { dialog, which ->
                selectedModel = models[which]
                getSharedPreferences("canon_problem_solver", Context.MODE_PRIVATE)
                    .edit().putString("selected_model", selectedModel).apply()
                dialog.dismiss()
                showHome()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showModels() {
        val content = baseLayout()
        addText(content, "Supported Canon models", 22f, true)
        models.forEach { model -> addText(content, "• $model", 16f) }
        addText(content, "This is the initial supported-model list. A listed model does not mean every Android connection or diagnostic feature is supported.", 13f)
        addButton(content, "Back") { showHome() }
        showPage(content)
    }

    private fun showProblemChoices() {
        if (selectedModel == null) {
            val content = baseLayout()
            addText(content, "Choose your Canon model first", 22f, true)
            addText(content, "Select the exact model printed on the front or label of your printer. This helps avoid following instructions for a different model.", 16f)
            addButton(content, "Choose Canon model") { chooseModel() }
            addButton(content, "Back") { showHome() }
            showPage(content)
            return
        }

        val content = baseLayout()
        addText(content, "Canon printer problem solver", 22f, true)
        addText(content, "Selected model: $selectedModel", 14f)
        addButton(content, "Printer will not print") { showPrintStartAdvice() }
        addButton(content, "Paper will not feed / paper jam") { showPaperFeedAdvice() }
        addButton(content, "Print quality is poor") { showPrintQualityAdvice() }
        addButton(content, "Scanner problem") { showAdvice("Scanner problem", "1. First confirm that your exact printer model includes a scanner.\n\n2. Check that the scanner lid is closed and the original is positioned as shown in the manual.\n\n3. Check that the correct Canon scanning software or Android-compatible scanning method is installed.\n\n4. This app does not yet communicate with the scanner.") }
        addButton(content, "USB or Wi-Fi connection") { showConnectionAdvice() }
        addButton(content, "USB communication / writing error") {
            showAdvice("USB communication error", usbCommunicationGuidance(selectedModel))
        }
        addButton(content, "An error code or warning appears") { askForErrorCode() }
        addButton(content, "Guided step-by-step checks") { chooseGuidedProblem() }
        addButton(content, "Back") { showHome() }
        showPage(content)
    }



    private fun paperFeedSteps(model: String?): List<String> = listOf(
        "Check that paper is loaded in the rear tray and that the printer is not showing an out-of-paper warning.",
        "Fan and align the paper edges. Use flat, dry paper; do not use curled, damaged or unsupported paper.",
        "Load paper in portrait orientation with the print side facing up. Do not exceed the paper-load mark.",
        "Move the paper guides gently until they touch the stack. Do not press them tightly against the paper.",
        "Check that the paper size and media type selected on the computer match the paper actually loaded.",
        "If paper is jammed or torn, stop. Do not pull hard, reach into moving parts, tilt the printer, or dismantle it. Follow the exact model's official Canon jam instructions.",
        "If paper still will not feed, record the exact LCD code or message and use Canon support. This app cannot inspect the feed rollers or confirm a hardware fault."
    )

    private fun showPaperFeedAdvice() {
        val content = baseLayout()
        addText(content, "Paper feed and paper jam solver", 22f, true)
        addText(content, "Selected model: ${selectedModel ?: "Not selected"}", 14f)
        addText(content, "Safe first checks", 17f, true)
        addText(content, paperFeedSteps(selectedModel).mapIndexed { i, step -> "${i + 1}. $step" }.joinToString("\n\n"), 15f)
        addText(content, "Canon-specific reference", 17f, true)
        when (selectedModel) {
            "Canon PIXMA G2010", "Canon PIXMA G2012" -> {
                addButton(content, "Canon G2010 series paper-feed guide") { openCanonPage(CanonReference.G2010_PAPER_FEED_URL) }
                addButton(content, "Canon G2010 series paper-jam/error guide") { openCanonPage(CanonReference.G2010_ERRORS_URL) }
            }
            "Canon PIXMA G3010", "Canon PIXMA G3012" -> {
                addButton(content, "Canon G3010 series paper-feed guide") { openCanonPage(CanonReference.G3010_PAPER_FEED_URL) }
                addButton(content, "Canon G3010 series paper-jam/error guide") { openCanonPage(CanonReference.G3010_ERRORS_URL) }
            }
            else -> {
                addText(content, "A series-specific paper-feed guide has not yet been verified in this app for this model. Open Canon support and select the exact model.", 14f)
                addButton(content, "Open Canon support") { openCanonPage(CanonReference.CANON_INDIA_SUPPORT_URL) }
            }
        }
        addText(content, "This is guidance, not a live diagnosis. The app cannot see inside the printer or test its paper-feed mechanism.", 13f, true)
        addButton(content, "Start guided paper-feed checks") { startGuidedChecks("Paper feed problem", paperFeedSteps(selectedModel)) }
        addButton(content, "Back to problems") { showProblemChoices() }
        addButton(content, "Home") { showHome() }
        showPage(content)
    }

    private fun printQualitySteps(model: String?): List<String> = listOf(
        "Describe the result: faded print, missing lines, white streaks, incorrect colours, smudges, or misaligned lines. Keep one sample page for comparison.",
        "Check that the paper size and media type selected in the computer or printer match the paper actually loaded.",
        "Check the ink tank levels using the normal method in the exact model's official manual. Do not open or dismantle the ink system.",
        "For supported models, use the official Canon manual to print and examine a nozzle-check pattern. This app cannot print or inspect that pattern.",
        "If the nozzle-check pattern shows missing lines or white streaks, follow Canon's exact model-specific maintenance instructions. Print-head cleaning consumes ink; do not repeat it unnecessarily.",
        "Do not rinse or wipe the print head. Do not start deep cleaning or ink flush unless the official Canon manual specifically directs you; ink flush uses a large amount of ink.",
        "If the pattern is normal but lines are misaligned, consult the official manual's print-head alignment instructions.",
        "If the issue remains, save the sample print and exact error message, then contact Canon support. This app cannot inspect print heads or confirm a hardware fault."
    )

    private fun showPrintQualityAdvice() {
        val content = baseLayout()
        addText(content, "Print quality solver", 22f, true)
        addText(content, "Selected model: ${selectedModel ?: "Not selected"}", 14f)
        addText(content, "Safe checks", 17f, true)
        addText(content, printQualitySteps(selectedModel).mapIndexed { i, step -> "${i + 1}. $step" }.joinToString("\\n\\n"), 15f)
        addText(content, "Official Canon references", 17f, true)
        when (selectedModel) {
            "Canon PIXMA G2010", "Canon PIXMA G2012" -> {
                addButton(content, "Canon G2010 series print-quality guide") { openCanonPage(CanonReference.G2010_QUALITY_URL) }
                addButton(content, "Canon G2010 series maintenance guide") { openCanonPage(CanonReference.G2010_MAINTENANCE_URL) }
            }
            "Canon PIXMA G3010", "Canon PIXMA G3012" -> {
                addButton(content, "Canon G3010 series print-quality guide") { openCanonPage(CanonReference.G3010_QUALITY_URL) }
                addButton(content, "Canon G3010 series maintenance guide") { openCanonPage(CanonReference.G3010_MAINTENANCE_URL) }
            }
            else -> {
                addText(content, "A series-specific print-quality guide has not yet been verified in this app for this model. Select the exact model on Canon support.", 14f)
                addButton(content, "Open Canon support") { openCanonPage(CanonReference.CANON_INDIA_SUPPORT_URL) }
            }
        }
        addText(content, "Important: this app does not run cleaning, deep cleaning, ink flush, alignment, or any printer command. It only provides guidance and official links.", 13f, true)
        addButton(content, "Start guided print-quality checks") { startGuidedChecks("Poor print quality", printQualitySteps(selectedModel)) }
        addButton(content, "Back to problems") { showProblemChoices() }
        addButton(content, "Home") { showHome() }
        showPage(content)
    }

    private fun showConnectionAdvice() {
        val content = baseLayout()
        addText(content, "USB or Wi-Fi connection", 22f, true)
        addText(content, "Selected model: ${selectedModel ?: "Not selected"}", 14f)
        addText(content, connectionCapabilities(selectedModel), 15f, true)
        addText(content, "USB checks", 17f, true)
        addText(content, "1. Make sure the printer is powered on and ready.\n\n2. Check that the cable and phone adapter are suitable and firmly connected. Never force a connector.\n\n3. Android USB-host support depends on the phone. Seeing a USB device here does not prove that the printer is communicating or working.\n\n4. If printing or scanning is slow on a computer, check the USB port, cable and any hub against Canon's official guide.", 15f)
        addText(content, "Wi-Fi checks", 17f, true)
        addText(content, connectionWifiGuidance(selectedModel), 15f)
        addText(content, "This app does not communicate with the printer or verify a live connection.", 13f, true)
        if (selectedModel == "Canon PIXMA G2010" || selectedModel == "Canon PIXMA G2012") {
            addButton(content, "Canon official USB connection guide") { openCanonPage(CanonReference.G2010_USB_URL) }
            addButton(content, "Canon official USB speed and cable guide") { openCanonPage(CanonReference.G2010_USB_SPEED_URL) }
            addButton(content, "Canon communication-error guide") { openCanonPage(CanonReference.G2010_COMMUNICATION_URL) }
        } else if (selectedModel == "Canon PIXMA G3010" || selectedModel == "Canon PIXMA G3012") {
            addButton(content, "Canon official USB connection guide") { openCanonPage(CanonReference.G3010_USB_URL) }
            addButton(content, "Canon official USB speed and cable guide") { openCanonPage(CanonReference.G3010_USB_SPEED_URL) }
            addButton(content, "Canon communication-error guide") { openCanonPage(CanonReference.G3010_COMMUNICATION_URL) }
        } else {
            addButton(content, "Open Canon support for exact model") { openCanonPage(CanonReference.CANON_INDIA_SUPPORT_URL) }
        }
        addButton(content, "Back to problems") { showProblemChoices() }
        addButton(content, "Home") { showHome() }
        showPage(content)
    }

    private fun usbCommunicationGuidance(model: String?): String {
        return when (model) {
            "Canon PIXMA G2010", "Canon PIXMA G2012" ->
                "For the PIXMA G2010 series, Canon's manual recommends checking that the printer is on and ready, the USB cable is securely connected at both ends, and the printer is connected directly to the computer rather than through a USB hub. If available, compare with a known-good compatible cable. On Windows, check that the correct Canon MP Driver is installed and inspect the printer entry in Device Manager.\n\nThese are official-manual first checks, not a live diagnosis. Stop if the cable or printer appears damaged."
            "Canon PIXMA G3010", "Canon PIXMA G3012" ->
                "For the PIXMA G3010 series, Canon's manual recommends checking that the printer is on, the USB cable is firmly connected at both ends, and the computer's Canon printer driver is configured correctly. Canon also advises checking the USB cable, avoiding a USB hub when troubleshooting communication errors, and checking the Windows USB Printing Support device status. These are computer-side checks; this Android app cannot perform them.\n\nThese are official-manual first checks, not a live diagnosis. Stop if the cable or printer appears damaged."
            else ->
                "The app does not yet have verified USB communication instructions for $model. Check that the printer is powered on and ready, and that the USB cable is securely connected without forcing the connector. Then open Canon India support, select this exact model and region, and follow its USB communication instructions. Do not apply another model family's error explanations to this model.\n\nThis app has not tested the cable, computer, driver or printer communication."
        }
    }

    private fun connectionCapabilities(model: String?): String = when (model) {
        "Canon PIXMA G1010" -> "Canon India lists a USB 2.0 Hi-Speed interface for the PIXMA G1010. Wi-Fi is not listed in its published specifications; use USB."
        "Canon PIXMA G2000" -> "Canon's official G2000 series specifications list a Hi-Speed USB port. Wi-Fi is not listed; use USB for this model."
        "Canon PIXMA G2010" -> "Canon India lists a USB 2.0 Hi-Speed interface for the PIXMA G2010. Wi-Fi is not listed in its published specifications; use USB."
        "Canon PIXMA G2012" -> "Canon India lists USB connectivity for the PIXMA G2012. Wi-Fi is not listed in its published specifications; use USB."
        "Canon PIXMA G3000" -> "Canon India lists USB and wireless LAN for the PIXMA G3000. Wi-Fi is supported by this model."
        "Canon PIXMA G3010" -> "Canon India lists USB and wireless LAN for the PIXMA G3010. Wi-Fi is supported by this model."
        "Canon PIXMA G3012" -> "Canon India lists both USB and Wi-Fi connectivity for the PIXMA G3012."
        else -> "The app has not yet added a verified connection profile for the selected model. Check the exact model's Canon India specifications before choosing USB or Wi-Fi; do not assume wireless support."
    }

    private fun connectionWifiGuidance(model: String?): String = when (model) {
        "Canon PIXMA G1010", "Canon PIXMA G2000", "Canon PIXMA G2010", "Canon PIXMA G2012" ->
            "Wi-Fi is not listed in the verified specifications for this model. Use USB and do not follow wireless setup steps."
        "Canon PIXMA G3000" ->
            "Canon confirms wireless LAN for the G3000. Follow its official wireless setup guide for your region. This app cannot confirm that the printer joined the network."
        "Canon PIXMA G3010" ->
            "Canon confirms wireless LAN for the G3010. Follow its official wireless setup guide for your region. This app cannot confirm that the printer joined the network."
        "Canon PIXMA G3012" ->
            "Canon confirms wireless LAN for the G3012. Follow its official wireless setup guide for your region. This app cannot confirm that the printer joined the network."
        else -> "Do not attempt Wi-Fi setup unless Canon's official specifications for this exact model confirm wireless support."
    }

    private fun chooseGuidedProblem() {
        val choices = arrayOf("Printer will not print", "Paper feed problem", "Poor print quality", "Scanner problem", "USB or Wi-Fi connection", "Error code or warning")
        AlertDialog.Builder(this).setTitle("What do you want to check?")
            .setItems(choices) { _, which ->
                when (which) {
                    0 -> startGuidedChecks("Printer will not print", listOf(
                        "Check that the printer is switched on and its power indicator is normal. Stop if there is unusual heat, a burning smell or visible damage.",
                        "Read the display or observe the warning lights. Record the complete message or light pattern; do not guess its meaning.",
                        "Check that paper is loaded correctly and the guides are gently positioned. Do not force paper or internal parts.",
                        "On the phone or computer, confirm the correct printer is selected and the print job is not paused.",
                        "If the problem remains, use the official manual for $selectedModel. This app has not confirmed a live printer fault."
                    ))
                    1 -> startGuidedChecks("Paper feed problem", paperFeedSteps(selectedModel))
                    2 -> startGuidedChecks("Poor print quality", printQualitySteps(selectedModel))
                    3 -> startGuidedChecks("Scanner problem", listOf(
                        "Confirm that $selectedModel includes a scanner. Some Canon printer models are print-only.",
                        "If it has a scanner, check that the document is placed as shown in the official manual and the lid is closed.",
                        "Check that you are using scanning software or an Android scanning method officially supported for your device and model.",
                        "This app does not communicate with or test the scanner yet. If scanning still fails, note the exact app message and consult Canon support."
                    ))
                    4 -> startGuidedChecks("USB or Wi-Fi connection", listOf(
                        connectionCapabilities(selectedModel),
                        "For USB, check that the printer is powered on and the cable and phone adapter are suitable and firmly connected. Android USB-host support varies by phone.",
                        connectionWifiGuidance(selectedModel),
                        "Use the app's USB check to see whether Android lists a connected device. This does not prove it is the printer or that printing works.",
                        "This app does not yet communicate with the printer or verify a live connection. Record any error shown by Android or the printer."
                    ))
                    else -> askForErrorCode()
                }
            }.setNegativeButton("Cancel", null).show()
    }

    private fun startGuidedChecks(title: String, steps: List<String>, index: Int = 0) {
        val content = baseLayout()
        addText(content, "Guided checks", 22f, true)
        addText(content, "$title · $selectedModel", 15f, true)
        addText(content, "Step ${index + 1} of ${steps.size}", 14f)
        addText(content, steps[index], 18f)
        addText(content, "If a step is unclear, unsafe, or requires force or opening the printer, skip it and use the official Canon manual or qualified help.", 13f, true)
        if (index > 0) addButton(content, "Previous step") { startGuidedChecks(title, steps, index - 1) }
        if (index < steps.lastIndex) {
            addButton(content, "Next step") { startGuidedChecks(title, steps, index + 1) }
        } else {
            addText(content, "You have reached the end of these first checks. They do not confirm a diagnosis.", 15f, true)
            addButton(content, "Save this check on my phone") { saveCheckHistory(title) }
        }
        addButton(content, "Finish") { showProblemChoices() }
        showPage(content)
    }


    private fun askForErrorCode() {
        val input = EditText(this).apply {
            hint = "Example: enter the complete code or describe the light pattern"
            setSingleLine(false)
            minLines = 2
        }
        AlertDialog.Builder(this)
            .setTitle("Enter the exact warning")
            .setMessage("Copy the complete message or code exactly as shown. If there is no code, describe which lights are flashing.")
            .setView(input)
            .setPositiveButton("Check safely") { _, _ ->
                val entered = input.text.toString().trim().ifBlank { "No code entered; warning details still need to be checked." }
                showCanonReferenceLookup(entered)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }


    private fun showCanonReferenceLibrary() {
        val content = baseLayout()
        addText(content, "Canon verified problem library", 22f, true)
        addText(content, "Offline entries are separated by the exact Canon manual family checked: G2010 series (G2010/G2012) and G3010 series reference (G3010/G3012, based on Canon's combined G3010/G3012 technical documentation). Other models are not matched unless their own official documentation has been checked.", 15f)
        addText(content, "A code match is a reference, not a live diagnosis. Always compare the complete message.", 14f, true)
        if (selectedModel == "Canon PIXMA G2010" || selectedModel == "Canon PIXMA G2012") {
            addText(content, "The following reference links apply to the G2010 series manual used by this app.", 13f)
            addButton(content, "Open Canon G2010 series error guide") { openCanonPage(CanonReference.G2010_ERRORS_URL) }
            addButton(content, "Open Canon G2010 series printing guide") { openCanonPage(CanonReference.G2010_PRINT_URL) }
            addButton(content, "Open Canon USB connection guide") { openCanonPage(CanonReference.G2010_USB_URL) }
            addButton(content, "Open Canon communication-error guide") { openCanonPage(CanonReference.G2010_COMMUNICATION_URL) }
        } else if (selectedModel == "Canon PIXMA G3010" || selectedModel == "Canon PIXMA G3012") {
            addText(content, "These offline error references are transcribed from Canon's official G3010 series error table.", 13f)
            addButton(content, "Open Canon G3010 series error guide") { openCanonPage(CanonReference.G3010_ERRORS_URL) }
        } else {
            addText(content, "No offline error-code table is applied to this model. Use Canon's support page and select the exact model and region.", 14f, true)
        }
        addButton(content, "Open Canon India support for model selection") { openCanonPage(CanonReference.CANON_INDIA_SUPPORT_URL) }
        addButton(content, "Back") { showHome() }
        showPage(content)
    }

    private fun showCanonReferenceLookup(raw: String) {
        val content = baseLayout()
        addText(content, "Canon reference check", 22f, true)
        addText(content, "Model: ${selectedModel ?: "Not selected"}", 14f)
        addText(content, "Entered warning: $raw", 16f, true)
        val g2010Family = selectedModel == "Canon PIXMA G2010" || selectedModel == "Canon PIXMA G2012"
        val g3010Family = selectedModel == "Canon PIXMA G3010" || selectedModel == "Canon PIXMA G3012"
        val supportedFamily = g2010Family || g3010Family
        val modelEntries = when {
            g2010Family -> CanonReference.entries
            g3010Family -> CanonReference.g3010Entries
            else -> emptyList()
        }
        val enteredCodes = extractCanonCodes(raw, modelEntries)
        val matches = modelEntries.filter { entry -> entry.codes.any { it in enteredCodes } }

        if (matches.size == 1) {
            val match = matches.single()
            addText(content, "Canon manual match: ${match.title}", 18f, true)
            addText(content, "What Canon documents: ${match.cause}", 15f)
            addText(content, "Canon's stated action: ${match.action}", 15f)
            val sourceFamily = if (g3010Family) "G3010 series (G3010/G3012)" else "G2010 series"
            addText(content, "Source: Canon PIXMA $sourceFamily online manual. Confirm the exact regional model and full message before acting.", 13f)
        } else if (matches.size > 1) {
            addText(content, "More than one Canon code was found", 17f, true)
            addText(content, "The entered text contains codes that point to different manual entries. No single cause has been selected. Enter only the exact LCD error code or the clearly labelled support code from Canon's message.", 15f)
        } else {
            addText(content, "No verified match found in this app's current offline reference.", 17f, true)
            addText(content, "A match is made only from a complete code entered by itself, an E/P error code, or a number clearly labelled as a support/error code. Ordinary numbers in a sentence are ignored. Do not assume the meaning; compare the complete message in the official Canon manual.", 15f)
        }
        if (g3010Family) {
            addButton(content, "Open official Canon G3010 series error guide") { openCanonPage(CanonReference.G3010_ERRORS_URL) }
        } else if (g2010Family) {
            addButton(content, "Open official Canon G2010 series error guide") { openCanonPage(CanonReference.G2010_ERRORS_URL) }
            addButton(content, "Open Canon G2010 series printing guide") { openCanonPage(CanonReference.G2010_PRINT_URL) }
            addButton(content, "Open Canon G2010 series USB guide") { openCanonPage(CanonReference.G2010_USB_URL) }
            addButton(content, "Open Canon G2010 series communication guide") { openCanonPage(CanonReference.G2010_COMMUNICATION_URL) }
        }
        addButton(content, "Open Canon India support for exact model") { openCanonPage(CanonReference.CANON_INDIA_SUPPORT_URL) }
        addButton(content, "Back to problems") { showProblemChoices() }
        addButton(content, "Home") { showHome() }
        showPage(content)
    }

    /**
     * Extract only explicit Canon-style codes. Do not treat arbitrary numbers in
     * a user's description (dates, model numbers, page counts, etc.) as support codes.
     */
    private fun extractCanonCodes(raw: String, modelEntries: List<CanonReference.Entry>): Set<String> {
        val text = raw.uppercase(Locale.ROOT)
        val codes = linkedSetOf<String>()

        // LCD error codes may be written as E03, P07, or with a space (E 03).
        Regex("\\b[EP]\\s*\\d{2}\\b").findAll(text).forEach { match ->
            codes.add(match.value.replace(Regex("\\s+"), ""))
        }

        // Only accept four-character letter/number codes actually listed in this
        // selected model family's Canon reference (for example 5B00, 495A, B202).
        val knownAlphaNumericCodes = modelEntries.flatMap { it.codes }
            .filter { code -> code.length == 4 && code.any { it.isLetter() } && code.any { it.isDigit() } }
            .toSet()
        Regex("\\b[A-Z0-9]{4}\\b").findAll(text).forEach { match ->
            if (match.value in knownAlphaNumericCodes) codes.add(match.value)
        }

        // Numeric support codes are accepted only when labelled, e.g. "Support code: 1300".
        val labelled = Regex(
            "\\b(?:SUPPORT\\s*CODE|ERROR\\s*CODE|ERROR\\s*NO\\.?|CODE)\\s*[:#-]?\\s*(\\d{4})\\b"
        )
        labelled.findAll(text).forEach { codes.add(it.groupValues[1]) }

        // A single code entered by itself is also unambiguous.
        val standalone = text.trim().replace(Regex("[\\s:：#-]+"), "")
        if (standalone.matches(Regex("(?:[EP]\\d{2}|\\d{4}|[A-Z0-9]{4})")) &&
            (standalone.length != 4 || standalone in knownAlphaNumericCodes || standalone.all { it.isDigit() })
        ) {
            codes.add(standalone)
        }
        return codes
    }

    private fun openCanonPage(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)))
    }

    private fun showPrintStartAdvice() {
        val content = baseLayout()
        addText(content, "Printer will not print", 22f, true)
        addText(content, "Selected model: ${selectedModel ?: "Not selected"}", 14f)
        val model = selectedModel
        val isG2010 = model == "Canon PIXMA G2010" || model == "Canon PIXMA G2012"
        val isG3010 = model == "Canon PIXMA G3010" || model == "Canon PIXMA G3012"
        val guidance = when {
            isG2010 ->
                "Canon's G2010-series manual recommends these first checks:\n\n1. Make sure the printer is on. If the ON lamp is flashing, wait until it stays lit.\n\n2. Check that the USB cable is firmly connected at both ends. If you use a USB hub, connect directly to the computer for a test.\n\n3. If needed, test with a compatible known-good USB cable.\n\n4. On a computer, confirm the Canon printer driver for this model is selected and check for paused or stuck print jobs.\n\nThese checks do not prove the printer is faulty or working."
            isG3010 ->
                "Canon's G3010-series manual recommends these first checks:\n\n1. Make sure the printer is on. If the ON lamp is flashing, wait until it stays lit.\n\n2. Check the USB cable at both ends. For a test, connect directly to the computer instead of through a USB hub.\n\n3. If using Wi-Fi, confirm the printer is correctly set up on the network; this app cannot verify that connection.\n\n4. On a computer, check for stuck print jobs and confirm the correct Canon printer driver is selected.\n\n5. If the issue remains, use Canon's exact-model manual before changing settings or reinstalling software.\n\nThese checks do not prove the printer is faulty or working."
            else ->
                "1. Make sure the printer is powered on and ready. If its power lamp is flashing during startup, wait until it becomes steady.\n\n2. Check the display or warning lights and note the complete message.\n\n3. Check that paper is loaded correctly.\n\n4. Check the cable or network connection that your exact model supports.\n\n5. If printing from a computer, check for paused or stuck jobs and confirm the exact Canon model's driver is selected.\n\n6. Open Canon support for your exact model if the problem remains. Do not install another model's driver."
        }
        addText(content, guidance, 16f)
        addText(content, "This app cannot send a print job, inspect the computer's print queue, or confirm live printer communication. Do not open the printer or force any parts.", 13f, true)
        when {
            isG2010 -> addButton(content, "Open Canon G2010-series printing guide") { openCanonPage(CanonReference.G2010_PRINT_URL) }
            isG3010 -> addButton(content, "Open Canon G3010-series printing guide") { openCanonPage(CanonReference.G3010_PRINT_URL) }
            else -> addButton(content, "Open Canon support for exact model") { openCanonPage(CanonReference.CANON_INDIA_SUPPORT_URL) }
        }
        addButton(content, "Back to problems") { showProblemChoices() }
        addButton(content, "Home") { showHome() }
        showPage(content)
    }

    private fun showAdvice(title: String, advice: String) {
        val content = baseLayout()
        addText(content, title, 22f, true)
        addText(content, "Selected model: ${selectedModel ?: "Not selected"}", 14f)
        addText(content, advice, 16f)
        addText(content, "These are general first checks, not a confirmed diagnosis. Stop if a step requires force or opening the printer.", 13f, true)
        addButton(content, "Back to problems") { showProblemChoices() }
        addButton(content, "Home") { showHome() }
        showPage(content)
    }


    private fun saveCheckHistory(problem: String) {
        val prefs = getSharedPreferences("canon_check_history", Context.MODE_PRIVATE)
        val history = try {
            JSONArray(prefs.getString("check_history", "[]") ?: "[]")
        } catch (_: Exception) {
            JSONArray()
        }
        val entry = JSONObject().apply {
            put("model", selectedModel ?: "Unknown model")
            put("problem", problem)
            put("date", SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date()))
        }
        val updated = JSONArray().apply {
            put(entry)
            for (i in 0 until minOf(history.length(), 29)) {
                history.optJSONObject(i)?.let { put(it) }
            }
        }
        prefs.edit().putString("check_history", updated.toString()).apply()
        AlertDialog.Builder(this)
            .setTitle("Check saved")
            .setMessage("This check was saved on this phone only. It has not been sent to Canon or anyone else.")
            .setPositiveButton("View history") { _, _ -> showCheckHistory() }
            .setNegativeButton("Done") { _, _ -> showProblemChoices() }
            .show()
    }

    private fun showCheckHistory() {
        val content = baseLayout()
        addText(content, "My saved check history", 22f, true)
        val raw = getSharedPreferences("canon_check_history", Context.MODE_PRIVATE)
            .getString("check_history", "[]")
        val history = try { JSONArray(raw ?: "[]") } catch (_: Exception) { JSONArray() }
        if (history.length() == 0) {
            addText(content, "No saved checks yet. Finish a guided check and tap Save this check on my phone.", 16f)
        } else {
            for (i in 0 until history.length()) {
                val item = history.optJSONObject(i) ?: continue
                addText(
                    content,
                    "${i + 1}. ${item.optString("problem")}\nModel: ${item.optString("model")}\nSaved: ${item.optString("date")}",
                    15f,
                    true
                )
            }
            addText(content, "History is stored locally on this phone and excluded from Android backups and device transfers. It is not a live diagnosis.", 13f)
            addButton(content, "Clear all saved history") { confirmClearCheckHistory() }
        }
        addButton(content, "Back to home") { showHome() }
        showPage(content)
    }


    private fun confirmClearCheckHistory() {
        AlertDialog.Builder(this)
            .setTitle("Clear saved history?")
            .setMessage("This permanently clears the troubleshooting history stored by this app on this phone. It does not affect printer settings.")
            .setPositiveButton("Clear history") { _, _ ->
                getSharedPreferences("canon_check_history", Context.MODE_PRIVATE)
                    .edit().remove("check_history").apply()
                showCheckHistory()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showOfficialSupport() {
        val content = baseLayout()
        addText(content, "Official Canon support", 22f, true)
        addText(content, "Selected model: ${selectedModel ?: "Not selected"}", 15f)
        addText(content, "Use Canon's own support page for manuals, software and model-specific help. Always confirm the exact model and regional version before following instructions.", 14f)

        val supportUrl = when (selectedModel) {
            "Canon PIXMA G1010" -> "https://in.canon/en/support/PIXMA%20G1010/model"
            "Canon PIXMA G2000" -> "https://in.canon/en/support/PIXMA%20G2000/model"
            "Canon PIXMA G2010" -> "https://in.canon/en/support/PIXMA%20G2010/model"
            "Canon PIXMA G3000" -> "https://in.canon/en/support/PIXMA%20G3000/model"
            "Canon PIXMA G3010" -> "https://in.canon/en/support/PIXMA%20G3010/model"
            else -> null
        }
        val productInfoUrl = when (selectedModel) {
            "Canon PIXMA G2012" -> CanonReference.G2012_PRODUCT_URL
            "Canon PIXMA G3012" -> CanonReference.G3012_PRODUCT_URL
            else -> null
        }

        if (supportUrl != null) {
            addButton(content, "Open official Canon support page") {
                startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(supportUrl)))
            }
            addText(content, "This link is verified for the selected model on Canon India. It opens Canon's website; this app does not download or install drivers.", 13f)
        } else {
            addText(content, "A dedicated model-specific support page is not linked here. Do not use another model's driver or manual.", 14f, true)
        }

        if (productInfoUrl != null) {
            addButton(content, "Open official Canon model specifications") {
                startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(productInfoUrl)))
            }
            addText(content, "This is Canon India's product-information page for the exact selected model. It provides specifications, not a driver download page.", 13f)
        }

        addButton(content, "Back") { showHome() }
        showPage(content)
    }

    private fun showUsbInfo() {
        val content = baseLayout()
        addText(content, "USB connection check", 22f, true)

        val supportsHost = packageManager.hasSystemFeature(PackageManager.FEATURE_USB_HOST)
        addText(
            content,
            if (supportsHost) "Phone USB host support: Available"
            else "Phone USB host support: Not reported by Android",
            16f,
            true
        )

        val usbManager = getSystemService(Context.USB_SERVICE) as UsbManager
        val devices = usbManager.deviceList.values.toList()

        if (devices.isEmpty()) {
            addText(content, "USB devices visible to Android: None", 16f, true)
            addText(content, "No USB device is currently visible. Check that the printer is powered on and that the OTG adapter and USB cable are suitable and connected. Then check again.", 15f)
        } else {
            addText(content, "USB devices visible to Android: ${devices.size}", 16f, true)
            devices.forEachIndexed { index, device ->
                addText(
                    content,
                    "Device ${index + 1}\nName: ${device.deviceName}\nVendor ID: ${device.vendorId}\nProduct ID: ${device.productId}",
                    14f
                )
            }
        }

        addText(content, "Important: Seeing a USB device does not yet confirm that it is a Canon printer, that printing works, or that the printer is healthy. This check only reads USB device information; it does not change settings or send commands.", 14f, true)
        addButton(content, "Check again") { showUsbInfo() }
        addButton(content, "Back") { showHome() }
        showPage(content)
    }
}
