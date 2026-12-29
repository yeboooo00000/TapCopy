package com.tapcopy.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (20 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply { text = "TapCopy"; textSize = 30f }
        val intro = TextView(this).apply {
            text = "Copy text from supported apps. Enable the accessibility service to start."
            textSize = 16f
            setPadding(0, pad / 2, 0, pad)
        }
        val setup = Button(this).apply {
            text = "Enable TapCopy accessibility"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val note = TextView(this).apply {
            text = "\nPrototype activation: quickly press Volume Down twice. TapCopy shows text exposed by the current app. Image-only text still needs OCR."
            textSize = 14f
        }
        layout.addView(title); layout.addView(intro); layout.addView(setup); layout.addView(note)
        setContentView(layout)
    }
}
