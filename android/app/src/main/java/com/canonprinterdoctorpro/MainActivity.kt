package com.canonprinterdoctorpro

import android.app.Activity
import android.os.Bundle
import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val models = listOf(
        "Canon PIXMA G1010", "Canon PIXMA G2000", "Canon PIXMA G2010",
        "Canon PIXMA G2012", "Canon PIXMA G3000", "Canon PIXMA G3010",
        "Canon PIXMA G3012"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
        addText(content, "Android edition · Simple printer help", 15f)
        addText(content, "Choose what you need help with.", 16f)
        addButton(content, "Supported Canon models") { showModels() }
        addButton(content, "Printer problem guide") { showHelp() }
        addButton(content, "USB connection information") { showUsbInfo() }
        addText(content, "This first release is an information and troubleshooting starter. It does not yet detect printer hardware or run repairs.", 13f)
        showPage(content)
    }

    private fun showModels() {
        val content = baseLayout()
        addText(content, "Supported Canon models", 22f, true)
        addText(content, "Initial model list", 15f)
        models.forEach { addText(content, "• $it", 16f) }
        addText(content, "Model support does not guarantee that every connection or diagnostic feature is available on Android.", 13f)
        addButton(content, "Back") { showHome() }
        showPage(content)
    }

    private fun showHelp() {
        val content = baseLayout()
        addText(content, "Basic printer checks", 22f, true)
        addText(content, "1. Check that the printer is powered on and shows no warning light.\n\n2. Check that paper is loaded correctly.\n\n3. Check ink levels using the printer's normal instructions.\n\n4. If connected by USB, check that the cable is firmly connected at both ends.\n\n5. If a warning or error code appears, note the exact code and your printer model before looking it up in the correct Canon manual.", 16f)
        addText(content, "Do not try hidden service-mode button combinations or unofficial reset tools.", 14f, true)
        addButton(content, "Back") { showHome() }
        showPage(content)
    }

    private fun showUsbInfo() {
        val content = baseLayout()
        addText(content, "USB connection information", 22f, true)
        addText(content, "Some Android phones support USB host (OTG), but phone support, cable type, printer model and Android printing support all matter. A USB cable connection alone does not mean this app can read printer status.", 16f)
        addText(content, "USB detection is not enabled in this starter version. We will add it only after testing compatible phones and Canon models.", 14f, true)
        addButton(content, "Back") { showHome() }
        showPage(content)
    }
}
