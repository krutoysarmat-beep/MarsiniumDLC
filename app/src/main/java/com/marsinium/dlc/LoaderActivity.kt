package com.marsinium.dlc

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
    private var authed = false

    inner class Bridge {
        @JavascriptInterface
        fun hasKey(): Boolean {
            val p = getSharedPreferences("arrow", MODE_PRIVATE)
            if (p.getBoolean("auth", false)) authed = true
            return authed
        }

        @JavascriptInterface
        fun checkKey(k: String): Boolean {
            val v = k.trim()
            val ok = v.equals("admin", true) || v.equals("админ", true)
            if (ok) {
                authed = true
                getSharedPreferences("arrow", MODE_PRIVATE).edit().putBoolean("auth", true).apply()
            }
            return ok
        }

        @JavascriptInterface
        fun ready() {
            runOnUiThread { openMenu() }
        }

        @JavascriptInterface
        fun settings() {
            runOnUiThrea
