package com.ryzex.mousepro

import android.app.Activity
import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.Gravity
import android.graphics.Color
import android.graphics.Typeface
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {
    private lateinit var deviceInfo: TextView
    private lateinit var eventInfo: TextView
    private lateinit var profileList: LinearLayout
    private lateinit var profileInput: EditText
    private val prefs by lazy { getSharedPreferences("ryzex", MODE_PRIVATE) }
    private val profiles = mutableSetOf<String>()

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        profiles.addAll(prefs.getStringSet("profiles", emptySet()) ?: emptySet())

        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(28))
            setBackgroundColor(Color.rgb(10, 15, 28))
        }
        scroll.addView(page)
        setContentView(scroll)

        page.addView(label("RYZEX", 30, Color.WHITE, true))
        page.addView(label("MOUSE PRO  •  INPUT LAB  •  v0.1.0", 12, Color.rgb(92, 195, 255), true))
        page.addView(space(18))
        page.addView(section("USB DEVICE DIAGNOSTICS"))
        deviceInfo = label("", 14, Color.LTGRAY, false)
        page.addView(deviceInfo)
        page.addView(actionButton("Refresh connected devices") { refreshDevices() })
        page.addView(space(18))

        page.addView(section("LIVE INPUT TEST"))
        page.addView(label("Move the mouse or press a keyboard key while this app is open. This tests Android input received by RYZEX only.", 13, Color.LTGRAY, false))
        eventInfo = label("Waiting for mouse / keyboard input…", 14, Color.WHITE, false)
        eventInfo.setPadding(dp(12), dp(14), dp(12), dp(14))
        eventInfo.setBackgroundColor(Color.rgb(25, 36, 56))
        page.addView(eventInfo)
        page.addView(space(18))

        page.addView(section("GAME PROFILES"))
        page.addView(label("Save package names for organizing profiles. This starter does not inject controls into other games.", 13, Color.LTGRAY, false))
        profileInput = EditText(this).apply {
            hint = "Game package name (e.g. com.example.game)"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 14f
            inputType = InputType.TYPE_CLASS_TEXT
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(Color.rgb(25, 36, 56))
        }
        page.addView(profileInput)
        page.addView(actionButton("Add game profile") { addProfile() })
        profileList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(profileList)
        renderProfiles()
        page.addView(space(18))

        page.addView(section("CALIBRATION NOTES"))
        page.addView(label("• Keep mouse DPI fixed while testing.\n• Compare slow and fast movement over the same physical distance.\n• Polling-rate changes are hardware/firmware dependent; this app can detect input devices but cannot force every mouse to change Hz.\n• X/Y tuning and cross-game mapping are not implemented in this starter.", 13, Color.LTGRAY, false))
        page.addView(space(18))
        page.addView(label("SAFE PROTOTYPE — no root commands, no game-memory access, no anti-cheat bypass.", 12, Color.rgb(255, 190, 90), true))

        refreshDevices()
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(4), 0, dp(4))
        }

    private fun section(text: String) = label(text, 14, Color.rgb(92, 195, 255), true)
    private fun space(h: Int) = Space(this).apply { minimumHeight = dp(h) }

    private fun actionButton(text: String, action: () -> Unit) =
        Button(this).apply {
            this.text = text
            isAllCaps = false
            setOnClickListener { action() }
        }

    private fun refreshDevices() {
        val ids = InputDevice.getDeviceIds()
        val details = ids.mapNotNull { InputDevice.getDevice(it) }.joinToString("\n\n") { d ->
            val types = buildList {
                if (d.sources and InputDevice.SOURCE_MOUSE == InputDevice.SOURCE_MOUSE) add("Mouse")
                if (d.sources and InputDevice.SOURCE_KEYBOARD == InputDevice.SOURCE_KEYBOARD) add("Keyboard")
                if (d.sources and InputDevice.SOURCE_TOUCHSCREEN == InputDevice.SOURCE_TOUCHSCREEN) add("Touchscreen")
                if (isEmpty()) add("Other input")
            }.joinToString(", ")
            "• ${d.name}\n  Type: $types  |  ID: ${d.id}"
        }
        deviceInfo.text = if (details.isBlank()) "No input devices reported." else details
    }

    private fun addProfile() {
        val name = profileInput.text.toString().trim()
        if (name.isBlank()) {
            Toast.makeText(this, "Enter a game package name", Toast.LENGTH_SHORT).show()
            return
        }
        profiles.add(name)
        prefs.edit().putStringSet("profiles", profiles.toSet()).apply()
        profileInput.text.clear()
        renderProfiles()
    }

    private fun renderProfiles() {
        profileList.removeAllViews()
        if (profiles.isEmpty()) {
            profileList.addView(label("No game profiles added yet.", 13, Color.LTGRAY, false))
        } else {
            profiles.sorted().forEach { p ->
                profileList.addView(label("• $p", 14, Color.WHITE, false))
            }
        }
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.source and InputDevice.SOURCE_MOUSE == InputDevice.SOURCE_MOUSE) {
            eventInfo.text = "Mouse input received\nX: ${"%.2f".format(event.x)}  Y: ${"%.2f".format(event.y)}\nDevice: ${event.device?.name ?: "Unknown"}"
        }
        return super.dispatchGenericMotionEvent(event)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            eventInfo.text = "Keyboard input received\nKey: ${KeyEvent.keyCodeToString(event.keyCode)}\nDevice: ${event.device?.name ?: "Unknown"}"
        }
        return super.dispatchKeyEvent(event)
    }
}
