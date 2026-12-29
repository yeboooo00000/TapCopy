package com.tapcopy.app

import android.accessibilityservice.AccessibilityService
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.view.Gravity
import android.view.KeyEvent
import android.view.WindowManager
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class TapCopyAccessibilityService : AccessibilityService() {
    private var lastDownAt = 0L
    private var panel: android.view.View? = null
    private var windowManager: WindowManager? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN && event.action == KeyEvent.ACTION_DOWN && !event.isLongPress) {
            val now = System.currentTimeMillis()
            if (now - lastDownAt in 1..500) {
                lastDownAt = 0L
                showTextPanel(collectVisibleText())
            } else lastDownAt = now
        }
        return false
    }

    private fun collectVisibleText(): String {
        val root = rootInActiveWindow ?: return "TapCopy could not access text in this screen."
        val out = LinkedHashSet<String>()
        walk(root, out)
        root.recycle()
        return out.joinToString("\n").ifBlank {
            "No accessible text found. This screen may require OCR, which is not included in this starter build."
        }
    }

    private fun walk(node: AccessibilityNodeInfo, out: MutableSet<String>) {
        val text = node.text?.toString()?.trim().orEmpty()
        val desc = node.contentDescription?.toString()?.trim().orEmpty()
        if (text.isNotBlank()) out.add(text)
        if (desc.isNotBlank() && desc != text) out.add(desc)
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            walk(child, out)
            child.recycle()
        }
    }

    private fun showTextPanel(text: String) {
        removePanel()
        val density = resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            setBackgroundColor(Color.rgb(250, 250, 252))
        }
        val heading = TextView(this).apply {
            this.text = "TapCopy · Select text"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(25, 30, 40))
        }
        val editor = EditText(this).apply {
            setText(text); textSize = 15f; minLines = 4; maxLines = 9
            setTextColor(Color.rgb(25, 30, 40)); setBackgroundColor(Color.WHITE)
        }
        val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END }
        val copy = Button(this).apply {
            this.text = "Copy all"
            setOnClickListener {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("TapCopy", editor.text.toString()))
                removePanel()
            }
        }
        val close = Button(this).apply { this.text = "Close"; setOnClickListener { removePanel() } }
        buttons.addView(close); buttons.addView(copy)
        container.addView(heading)
        container.addView(editor, LinearLayout.LayoutParams(-1, dp(190)))
        container.addView(buttons)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.BOTTOM }
        panel = container
        windowManager?.addView(container, params)
    }

    private fun removePanel() {
        panel?.let { try { windowManager?.removeView(it) } catch (_: Exception) { } }
        panel = null
    }

    override fun onAccessibilityEvent(event: android.view.accessibility.AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit
    override fun onDestroy() { removePanel(); super.onDestroy() }
}
