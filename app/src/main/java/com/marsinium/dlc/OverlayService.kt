package com.marsinium.dlc

import android.annotation.SuppressLint
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewOutlineProvider
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs

class OverlayService : Service() {

    private var wm: WindowManager? = null
    private var host: FrameLayout? = null
    private var panel: LinearLayout? = null
    private var bubble: TextView? = null
    private var webView: WebView? = null
    private lateinit var params: WindowManager.LayoutParams
    private val ui = Handler(Looper.getMainLooper())

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (host == null) createOverlay()
        return START_NOT_STICKY
    }

    inner class Bridge {
        @JavascriptInterface
        fun close() {
            ui.post { stopSelf() }
        }

        @JavascriptInterface
        fun minimize() {
            ui.post {
                panel?.visibility = View.GONE
                bubble?.visibility = View.VISIBLE
                wm?.updateViewLayout(host, params)
            }
        }

        @JavascriptInterface
        fun tap() {
            ui.post { webView?.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY) }
        }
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
                    sx = params.x
                    sy = params.y
                    tx = e.rawX
                    ty = e.rawY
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

    @SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
    private fun createOverlay() {
        val manager = getSystemService(WINDOW_SERVICE) as WindowManager
        wm = manager

        val p = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = dp(26).toFloat()
                setColor(Color.TRANSPARENT)
            }
            clipToOutline = true
            outlineProvider = ViewOutlineProvider.BACKGROUND
        }
        panel = p

        val b = TextView(this).apply {
            text = "A"
            setTextColor(Color.WHITE)
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            visibility = View.GONE
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.BLACK)
                setStroke(dp(1), Color.argb(160, 255, 255, 255))
            }
        }
        bubble = b

        val web = WebView(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            addJavascriptInterface(Bridge(), "Android")
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    val g = try {
                        assets.list("")?.firstOrNull { it.endsWith(".gif", true) }
                    } catch (e: Exception) {
                        null
                    }
                    if (g != null) view?.evaluateJavascript("setGif('$g')", null)
                }
            }
            loadUrl("file:///android_asset/menu.html")
        }
        webView = web

        var dsx = 0
        var dsy = 0
        var dtx = 0f
        var dty = 0f
        var dragging = false
        web.setOnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    dragging = e.y < dp(56) && e.x < v.width - dp(100) && (e.x < dp(134) || e.x > dp(220))
                    if (dragging) {
                        dsx = params.x
                        dsy = params.y
                        dtx = e.rawX
                        dty = e.rawY
                    }
                    dragging
                }
                MotionEvent.ACTION_MOVE -> {
                    if (dragging) {
                        params.x = dsx + (e.rawX - dtx).toInt()
                        params.y = dsy + (e.rawY - dty).toInt()
                        wm?.updateViewLayout(host, params)
                    }
                    dragging
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    val was = dragging
                    dragging = false
                    was
                }
                else -> dragging
            }
        }
        val menuW = minOf(dp(560), resources.displayMetrics.widthPixels - dp(16))
val menuH = minOf(dp(300), resources.displayMetrics.heightPixels - dp(16))
p.addView(web, LinearLayout.LayoutParams(menuW, menuH))

        val h = FrameLayout(this)
        h.addView(p, FrameLayout.LayoutParams(-2, -2))
        h.addView(b, FrameLayout.LayoutParams(dp(54), dp(54)))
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

        makeDraggable(b) {
            b.visibility = View.GONE
            p.visibility = View.VISIBLE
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
