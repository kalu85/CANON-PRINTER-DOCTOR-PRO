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

class MainActivity : Activity() {
    private val models = listOf(
        "Canon PIXMA G1010", "Canon PIXMA G2000", "Canon PIXMA G2010",
        "Canon PIXMA G2012", "Canon PIXMA G3000", "Canon PIXMA G3010",
        "Canon PIXMA G3012"
    )
    private var selectedModel: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selectedModel = getSharedPreferences("canon_problem_solver", Context.MODE_PRIVATE)
            .getString("selected_model", null)
            ?.takeIf { it in models }
        showHome()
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
        addButton(content, "Printer will not print") { showAdvice("Printer will not print", "1. Confirm the printer is powered on and ready.\n\n2. Check the printer display or warning lights and write down any message.\n\n3. Check that paper is loaded correctly.\n\n4. On the phone or computer, confirm you selected the correct printer and that the print job was not paused.\n\n5. If the problem remains, consult the manual for your exact model.") }
        addButton(content, "Paper will not feed") { showAdvice("Paper feed problem", "1. Use paper of the size and type recommended in your model's manual.\n\n2. Check that the paper is not curled, damp or damaged.\n\n3. Do not overfill the paper support and adjust the paper guides gently.\n\n4. If paper is stuck, follow the exact model's manual. Do not pull hard or force internal parts.") }
        addButton(content, "Print quality is poor") { showAdvice("Print quality", "1. Check that the correct paper type and print settings are selected.\n\n2. Check the ink levels using the normal instructions for your printer.\n\n3. If your model supports it, use the standard nozzle-check procedure in its official manual.\n\n4. Follow the manual before running any cleaning procedure; repeated cleaning can use ink.") }
        addButton(content, "Scanner problem") { showAdvice("Scanner problem", "1. First confirm that your exact printer model includes a scanner.\n\n2. Check that the scanner lid is closed and the original is positioned as shown in the manual.\n\n3. Check that the correct Canon scanning software or Android-compatible scanning method is installed.\n\n4. This app does not yet communicate with the scanner.") }
        addButton(content, "USB or Wi-Fi connection") { showAdvice("Connection problem", "1. Confirm which connection type your exact printer model supports.\n\n2. For USB, check the cable and adapter are suitable and firmly connected. Android USB-host support depends on the phone.\n\n3. For Wi-Fi, use the printer's official setup instructions and make sure the phone and printer are on the required network.\n\n4. This app does not yet scan for printers or verify a live connection.") }
        addButton(content, "An error code or warning appears") { askForErrorCode() }
        addButton(content, "Back") { showHome() }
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
                showAdvice(
                    "Error or warning recorded",
                    "You entered: $entered\\n\\nConfirm the exact printer model and regional version. Error meanings can differ between models. This app does not yet have a verified error-code reference for every supported model, so it will not guess what the warning means. Check the exact model's official Canon manual. Do not use unofficial reset tools or hidden service procedures."
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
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
