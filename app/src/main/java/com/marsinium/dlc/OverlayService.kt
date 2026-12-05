package com.marsinium.dlc

import android.annotation.SuppressLint
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewOutlineProvider
import android.view.WindowManager
import android.webkit.WebView
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs

class OverlayService : Service() {

    private var wm: WindowManager? = null
    private var host: FrameLayout? = null
    private lateinit var params: WindowManager.LayoutParams

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (host == null) createOverlay()
        return START_NOT_STICKY
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun makeDraggable(v: View, onTap: (() -> Unit)?) {
        var sx = 0
        var sy = 0
        var tx = 0f
        var ty = 0f
        var moved = false
        v.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    sx = params.x; sy = params.y
                    tx = e.rawX; ty = e.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = e.rawX - tx
                    val dy = e.rawY - ty
                    if (abs(dx) > dp(6) || abs(dy) > dp(6)) moved = true
                    if (moved) {
                        params.x = sx + dx.toInt()
                        params.y = sy + dy.toInt()
                        wm?.updateViewLayout(host, params)
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) onTap?.invoke()
                    true
                }
                else -> false
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createOverlay() {
        val manager = getSystemService(WINDOW_SERVICE) as WindowManager
        wm = manager

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.argb(200, 44, 46, 66), Color.argb(180, 18, 18, 28))
            ).apply {
                cornerRadius = dp(26).toFloat()
                setStroke(dp(1), Color.argb(130, 255, 255, 255))
            }
            clipToOutline = true
            outlineProvider = ViewOutlineProvider.BACKGROUND
        }

        val bubble = TextView(this).apply {
            text = "A"
            setTextColor(Color.WHITE)
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            visibility = View.GONE
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(106, 123, 240), Color.rgb(162, 101, 216))
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(1), Color.argb(160, 255, 255, 255))
            }
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), 0, dp(8), 0)
        }
        val title = TextView(this).apply {
            text = "Arrow DLC"
            setTextColor(Color.WHITE)
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
        }
        header.addView(title, LinearLayout.LayoutParams(0, -1, 1f))

        fun headBtn(label: String, onClick: () -> Unit) = TextView(this).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 16f
            gravity = Gravity.CENTER
            setOnClickListener { onClick() }
        }

        header.addView(headBtn("—") {
            panel.visibility = View.GONE
            bubble.visibility = View.VISIBLE
            wm?.updateViewLayout(host, params)
        }, LinearLayout.LayoutParams(dp(34), -1))
        header.addView(headBtn("✕") { stopSelf() }, LinearLayout.LayoutParams(dp(34), -1))
        panel.addView(header, LinearLayout.LayoutParams(dp(300), dp(38)))

        val web = WebView(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
            settings.javaScriptEnabled = true
            loadUrl("file:///android_asset/menu.html")
        }
        panel.addView(web, LinearLayout.LayoutParams(dp(300), dp(262)))

        val h = FrameLayout(this)
        h.addView(panel, FrameLayout.LayoutParams(-2, -2))
        h.addView(bubble, FrameLayout.LayoutParams(dp(54), dp(54)))
        host = h

        val type = if (Build.VERSION.SDK_INT >= 26)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                    or WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(20)
            y = dp(120)
        }

        makeDraggable(header, null)
        makeDraggable(bubble) {
            bubble.visibility = View.GONE
            panel.visibility = View.VISIBLE
            wm?.updateViewLayout(host, params)
        }

        manager.addView(h, params)
    }

    override fun onDestroy() {
        host?.let { wm?.removeView(it) }
        host = null
        super.onDestroy()
    }
}
