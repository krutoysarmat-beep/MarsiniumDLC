package com.marsinium.dlc

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private var bubble: View? = null
    private var panel: View? = null

    private fun params(): WindowManager.LayoutParams {
        return WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 30
            y = 180
        }
    }

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        createBubble()
    }

    private fun createBubble() {
        val button = Button(this).apply {
            text = "M"
            textSize = 20f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(110, 50, 190))
            setOnClickListener { togglePanel() }
        }

        bubble = button
        wm.addView(button, params())
    }

    private fun togglePanel() {
        if (panel != null) {
            wm.removeView(panel)
            panel = null
            return
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            setBackgroundColor(Color.rgb(20, 20, 32))
        }

        val title = TextView(this).apply {
            text = "MARSINIUM DLC"
            textSize = 22f
            setTextColor(Color.WHITE)
        }

        root.addView(title)

        val tabs = listOf("AIM", "WALLHACK", "VISUALS", "MORE")

        tabs.forEach { tab ->
            val button = Button(this).apply {
                text = tab
                setOnClickListener {
                    content.text = "$tab\n\nНастройки интерфейса"
                }
            }
            root.addView(button)
        }

        val content = TextView(this).apply {
            text = "Выбери вкладку"
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(8, 20, 8, 20)
        }

        root.addView(content)

        val close = Button(this).apply {
            text = "CLOSE"
            setOnClickListener {
                wm.removeView(panel)
                panel = null
            }
        }

        root.addView(close)

        panel = root
        wm.addView(root, params())
    }

    override fun onDestroy() {
        panel?.let { wm.removeView(it) }
        bubble?.let { wm.removeView(it) }
        panel = null
        bubble = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
