package com.marsinium.dlc

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.widget.Toast

class LoaderBridge(private val act: LoaderActivity) {

    private var authed = false

    private fun prefs() = act.getSharedPreferences("arrow", 0)

    @JavascriptInterface
    fun hasKey(): Boolean {
        if (prefs().getBoolean("remember", false)) authed = true
        return authed
    }

    @JavascriptInterface
    fun checkKey(k: String, remember: Boolean): Boolean {
        val v = k.trim()
        val ok = v.equals("admin", true) || v.equals("админ", true)
        if (ok) {
            authed = true
            prefs().edit().putBoolean("remember", remember).apply()
        }
        return ok
    }

    @JavascriptInterface
    fun settings() {
        act.runOnUiThread {
            Toast.makeText(act, "Settings", Toast.LENGTH_SHORT).show()
        }
    }

    @JavascriptInterface
    fun ready() {
        act.runOnUiThread { openMenu() }
    }

    private fun openMenu() {
        if (authed && Settings.canDrawOverlays(act)) {
            act.startService(Intent(act, OverlayService::class.java))
            act.finish()
            return
        }
        if (authed) {
            val u = Uri.parse("package:" + act.packageName)
            act.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, u))
        }
        act.web.evaluateJavascript("resetStart()", null)
    }
}
