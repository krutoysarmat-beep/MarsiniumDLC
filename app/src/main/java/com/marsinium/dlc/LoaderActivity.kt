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

    companion object {
        // Нужный ключ. Чтобы сменить, поменяйте слово в кавычках.
        private const val KEY = "admin"
        private const val KEY_RU = "админ"
        // true: после первого входа ключ запоминается. false: просить при каждом запуске.
        private const val REMEMBER = true
    }

    private lateinit var web: WebView

    @Volatile
    private var authed = false

    private fun prefs() = getSharedPreferences("arrow", MODE_PRIVATE)

    inner class Bridge {
        @JavascriptInterface
        fun hasKey(): Boolean {
            if (REMEMBER && prefs().getBoolean("auth", false)) authed = true
            return authed
        }

        @JavascriptInterface
        fun checkKey(k: String): Boolean {
            val v = k.trim()
            val ok = v.equals(KEY, ignoreCase = true) || v.equals(KEY_RU, ignoreCase = true)
            if (ok) {
                authed = true
                if (REMEMBER) prefs().edit().putBoolean("auth", true).apply()
            }
            return ok
        }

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
        if (!authed) {
            web.evaluateJavascript("resetStart()", null)
            return
        }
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
