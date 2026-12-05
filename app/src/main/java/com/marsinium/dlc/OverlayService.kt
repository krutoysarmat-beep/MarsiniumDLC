package com.marsinium.dlc

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var root: LinearLayout? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        windowManager = wm

        val label = TextView(this).apply {
            text = "AIM"
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(24, 16, 24, 16)
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.argb(200, 20, 20, 20))
            addView(label)
        }
        for (tab in listOf("AIM", "WALLHACK", "VISUALS", "MORE")) {
            val b = Button(this).apply {
                text = tab
                setOnClickListener { label.text = tab }
            }
            container.addView(b)
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 20
            y = 100
        }
        wm.addView(container, params)
        root = container
    }

    override fun onDestroy() {
        root?.let { windowManager?.removeView(it) }
        super.onDestroy()
    }
}
