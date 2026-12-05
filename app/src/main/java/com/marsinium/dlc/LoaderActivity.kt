package com.marsinium.dlc

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast

class LoaderActivity : Activity() {

    private lateinit var web: WebView

    inner class Bridge {
        @JavascriptInterface
        fun ready() {
            runOnUiThread { openMenu() }
        }

        @JavascriptInterface
        fun settings() {
            runOnUiThread {
                Toast.makeText(this@LoaderActivity, "Settings", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openMenu() {
        if (Settings.canDrawOverlays(this)) {
            startService(Intent(this, OverlayService::class.java))
            finish()
        } else {
            Toast.makeText(
                this,
                "Разрешите «Поверх других приложений» и нажмите СТАРТ снова",
                Toast.LENGTH_LONG
            ).show()
            startActivity(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            )
            web.evaluateJavascript("resetStart()", null)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)

        web = WebView(this)
        web.setBackgroundColor(Color.parseColor("#101014"))
        web.settings.javaScriptEnabled = true
        web.addJavascriptInterface(Bridge(), "Android")
        web.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val img = try {
                    assets.list("")?.firstOrNull {
                        it.endsWith(".jpg", true) || it.endsWith(".jpeg", true) || it.endsWith(".png", true)
                    }
                } catch (e: Exception) {
                    null
                }
                if (img != null) view?.evaluateJavascript("setBg('$img')", null)
            }
        }
        web.loadUrl("file:///android_asset/loader.html")
        setContentView(web)
    }
}
