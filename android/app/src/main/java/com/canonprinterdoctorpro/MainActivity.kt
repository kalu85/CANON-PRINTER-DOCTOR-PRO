package com.canonprinterdoctorpro

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.os.Bundle
import android.graphics.Typeface
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.FileOutputStream

class MainActivity : Activity() {
    private val models = listOf(
        "Canon PIXMA G1010", "Canon PIXMA G2000", "Canon PIXMA G2010",
        "Canon PIXMA G2012", "Canon PIXMA G3000", "Canon PIXMA G3010",
        "Canon PIXMA G3012"
    )
    private var selectedModel: String? = null
    private var pendingPdfReport: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 7101 && resultCode == RESULT_OK) {
            val uri = data?.data
            val report = pendingPdfReport
            if (uri != null && report != null) {
                try {
                    writeReportPdf(uri, report)
                    android.widget.Toast.makeText(this, "PDF report saved", android.widget.Toast.LENGTH_LONG).show()
                } catch (error: Exception) {
                    android.widget.Toast.makeText(this, "Could not save PDF: ${error.message}", android.widget.Toast.LENGTH_LONG).show()
                }
            }
            pendingPdfReport = null
        }
    }

    private fun writeReportPdf(uri: Uri, report: String) {
        val document = PdfDocument()
        try {
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.BLACK
                textSize = 10f
            }
            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(23, 43, 77)
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.DKGRAY
                textSize = 9f
            }
            val maxTextWidth = 523f
            val wrappedLines = mutableListOf<String>()
            report.lines().forEach { sourceLine ->
                if (sourceLine.isBlank()) {
                    wrappedLines.add("")
                } else {
                    var currentLine = ""
                    sourceLine.split(Regex("\\s+")).forEach { word ->
                        val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
                        if (bodyPaint.measureText(candidate) <= maxTextWidth) {
                            currentLine = candidate
                        } else {
                            if (currentLine.isNotEmpty()) wrappedLines.add(currentLine)
                            currentLine = word
                        }
                    }
                    if (currentLine.isNotEmpty()) wrappedLines.add(currentLine)
                }
            }

            val linesPerPage = 58
            val pages = wrappedLines.chunked(linesPerPage).ifEmpty { listOf(emptyList()) }
            pages.forEachIndexed { index, pageLines ->
                val pageNumber = index + 1
                val page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNumber).create())
                page.canvas.drawText("CANON PRINTER DOCTOR PRO", 36f, 30f, headerPaint)
                page.canvas.drawLine(36f, 40f, 559f, 40f, footerPaint)
                var y = 60f
                pageLines.forEach { line ->
                    page.canvas.drawText(line, 36f, y, bodyPaint)
                    y += 12f
                }
                page.canvas.drawLine(36f, 810f, 559f, 810f, footerPaint)
                page.canvas.drawText("Technician report · Page $pageNumber of ${pages.size}", 36f, 826f, footerPaint)
                document.finishPage(page)
            }

            val output = contentResolver.openOutputStream(uri)
                ?: throw IllegalStateException("Unable to open the selected file")
            output.use { document.writeTo(it) }
        } finally {
            document.close()
        }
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
        addText(content, "Android edition · Simple printer help", 15f)
        addText(content, "Selected model: ${selectedModel ?: "Not selected"}", 16f, true)
        addButton(content, "Choose my Canon model") { chooseModel() }
        addButton(content, "Guided troubleshooting") { showProblemChoices() }
        addButton(content, "Supported Canon models") { showModels() }
        addButton(content, "Check USB connection") { showUsbInfo() }
        addButton(content, "Technician diagnosis report") { showTechnicianReport() }
        addButton(content, "Official Canon support and manuals") { showOfficialSupport() }
        addText(content, "Offline help is available. This starter does not yet detect printer hardware or run repairs.", 13f)
        showPage(content)
    }

    private fun chooseModel() {
        val currentIndex = models.indexOf(selectedModel).takeIf { it >= 0 } ?: 0
        AlertDialog.Builder(this)
            .setTitle("Select your exact Canon model")
            .setSingleChoiceItems(models.toTypedArray(), currentIndex) { dialog, which ->
                selectedModel = models[which]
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
        val content = baseLayout()
        addText(content, "What problem are you having?", 22f, true)
        addText(content, "Model: ${selectedModel ?: "Not selected — choose the exact model first"}", 14f)
        addButton(content, "Printer will not print") { showAdvice("Printer will not print", "1. Confirm the printer is powered on and ready.\n\n2. Check the printer display or warning lights and write down any message.\n\n3. Check that paper is loaded correctly.\n\n4. On the phone or computer, confirm you selected the correct printer and that the print job was not paused.\n\n5. If the problem remains, consult the manual for your exact model.") }
        addButton(content, "Paper will not feed") { showAdvice("Paper feed problem", "1. Use paper of the size and type recommended in your model's manual.\n\n2. Check that the paper is not curled, damp or damaged.\n\n3. Do not overfill the paper support and adjust the paper guides gently.\n\n4. If paper is stuck, follow the exact model's manual. Do not pull hard or force internal parts.") }
        addButton(content, "Print quality is poor") { showAdvice("Print quality", "1. Check that the correct paper type and print settings are selected.\n\n2. Check the ink levels using the normal instructions for your printer.\n\n3. If your model supports it, use the standard nozzle-check procedure in its official manual.\n\n4. Follow the manual before running any cleaning procedure; repeated cleaning can use ink.") }
        addButton(content, "Scanner problem") { showAdvice("Scanner problem", "1. First confirm that your exact printer model includes a scanner.\n\n2. Check that the scanner lid is closed and the original is positioned as shown in the manual.\n\n3. Check that the correct Canon scanning software or Android-compatible scanning method is installed.\n\n4. This app does not yet communicate with the scanner.") }
        addButton(content, "USB or Wi-Fi connection") { showAdvice("Connection problem", "1. Confirm which connection type your exact printer model supports.\n\n2. For USB, check the cable and adapter are suitable and firmly connected. Android USB-host support depends on the phone.\n\n3. For Wi-Fi, use the printer's official setup instructions and make sure the phone and printer are on the required network.\n\n4. This app does not yet scan for printers or verify a live connection.") }
        addButton(content, "An error code or warning appears") { showAdvice("Error code or warning", "Write down the complete code or message and confirm the exact model name. Error meanings can differ between models. This starter does not contain a verified code database yet, so it will not guess what a code means. Check the official Canon manual for your exact model or contact Canon support. Avoid unofficial reset tools and hidden service procedures.") }
        addButton(content, "Back") { showHome() }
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

    private fun showTechnicianReport() {
        val content = baseLayout()
        addText(content, "Technician diagnosis report", 22f, true)
        addText(content, "Fill in what you observed. The report separates confirmed findings from suspected causes.", 14f)

        fun field(hint: String, multiline: Boolean = false): EditText {
            return EditText(this).apply {
                this.hint = hint
                textSize = 15f
                if (multiline) {
                    minLines = 3
                    gravity = android.view.Gravity.TOP
                    inputType = android.text.InputType.TYPE_CLASS_TEXT or
                        android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                        android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                } else {
                    inputType = android.text.InputType.TYPE_CLASS_TEXT or
                        android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                }
                content.addView(this, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 12 })
            }
        }

        val technician = field("Technician name (optional)")
        val symptom = field("Customer complaint / symptom")
        val customerSummary = field("Simple explanation for customer (use clear words; do not state an unconfirmed fault)", true)
        val code = field("Exact error code or warning (if any)")
        val observations = field("Observed facts (lights, sounds, display, paper, ink, etc.)", true)
        val tests = field("Tests actually performed and their results", true)
        val nextSteps = field("Recommended next checks for technician", true)
        val parts = field("Parts suspected / parts confirmed faulty (write 'none' if unknown)", true)

        addText(content, "Overall diagnosis status", 18f, true)
        val diagnosisStatus = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
            listOf("Not tested", "Suspected — evidence is incomplete", "Confirmed — documented test supports the fault").forEachIndexed { index, label ->
                addView(RadioButton(this@MainActivity).apply {
                    id = index + 1
                    text = label
                    textSize = 14f
                    setTextColor(0xFF172B4D.toInt())
                })
            }
            check(1)
        }
        content.addView(diagnosisStatus)

        addText(content, "Technician checklist — tick only completed checks", 18f, true)
        val checklistItems = listOf(
            "Confirmed exact model and regional variant",
            "Recorded complete error code / light pattern",
            "Checked power and external cable condition",
            "Checked paper path using official model instructions",
            "Reviewed ink / print quality using official procedure",
            "Recorded each test and its result",
            "Confirmed fault before recommending a part"
        )
        val checklistBoxes = checklistItems.map { label ->
            CheckBox(this).apply {
                text = label
                textSize = 14f
                setTextColor(0xFF172B4D.toInt())
                content.addView(this)
            }
        }
        addText(content, "Safety: Do not open the printer, touch internal electrical parts, or use undocumented service/reset procedures based on this report. Follow Canon service documentation and appropriate technician training.", 13f, true)

        addButton(content, "Create and save technician report as PDF") {
            val usbManager = getSystemService(Context.USB_SERVICE) as UsbManager
            val usbDevices = usbManager.deviceList.values
            val usbSummary = if (usbDevices.isEmpty()) {
                "No USB device visible to Android at report time"
            } else {
                usbDevices.joinToString("\n") {
                    "USB device: ${it.deviceName}, VID=${it.vendorId}, PID=${it.productId}"
                }
            }
            val completedChecks = checklistBoxes.filter { it.isChecked }.map { "✓ ${it.text}" }
            val pendingChecks = checklistBoxes.filterNot { it.isChecked }.map { "— ${it.text}" }
            val timestamp = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
            val report = """
CANON PRINTER DOCTOR PRO — TECHNICIAN REPORT

Report date/time: $timestamp
Technician: ${technician.text.toString().ifBlank { "Not entered" }}
Overall diagnosis status: ${(0 until diagnosisStatus.childCount).map { diagnosisStatus.getChildAt(it) as RadioButton }.firstOrNull { it.id == diagnosisStatus.checkedRadioButtonId }?.text ?: "Not selected"}
Selected model: ${selectedModel ?: "Not selected"}
Phone USB host support: ${if (packageManager.hasSystemFeature(PackageManager.FEATURE_USB_HOST)) "Reported available" else "Not reported"}
USB observation:
$usbSummary

Customer complaint:
${symptom.text.toString().ifBlank { "Not entered" }}

Customer-friendly explanation:
${customerSummary.text.toString().ifBlank { "Not entered — technician should explain only verified findings." }}

Exact error code / warning:
${code.text.toString().ifBlank { "Not entered" }}

Observed facts:
${observations.text.toString().ifBlank { "Not entered" }}

Tests performed and results:
${tests.text.toString().ifBlank { "Not entered" }}

Recommended next checks:
${nextSteps.text.toString().ifBlank { "Not entered" }}

Parts suspected / confirmed:
${parts.text.toString().ifBlank { "Not entered" }}

DIAGNOSIS STATUS:
This report records technician-entered observations. Suspected causes are not confirmed faults unless a documented test result confirms them. USB visibility does not prove printer identity, communication, print capability, or printer health.

Use official Canon documentation for the exact model and region. Record the test method, result, and date before replacing parts.
""".trimIndent()

            pendingPdfReport = report
            val createPdf = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/pdf"
                putExtra(Intent.EXTRA_TITLE, "Canon_Technician_Report.pdf")
            }
            startActivityForResult(createPdf, 7101)
        }
        addButton(content, "Back") { showHome() }
        showPage(content)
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

        if (supportUrl != null) {
            addButton(content, "Open official Canon support page") {
                startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(supportUrl)))
            }
            addText(content, "This link is verified for the selected model on Canon India. It opens Canon's website; this app does not download or install drivers.", 13f)
        } else {
            addText(content, "A model-specific Canon India support link has not yet been verified for this model in the app. Do not use another model's manual. Visit Canon India support and search for the exact model name.", 14f, true)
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
