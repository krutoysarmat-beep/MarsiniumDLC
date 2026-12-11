package com.marsinium.dlc

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient

class LoaderActivity : Activity() {

    lateinit var web: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.setBackgroundColor(Color.parseColor("#101014"))
        web.settings.javaScriptEnabled = true
        web.addJavascriptInterface(LoaderBridge(this), "Android")
        web.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val img = assets.list("")?.firstOrNull {
                    it.endsWith(".jpg", true) || it.endsWith(".png", true) || it.endsWith(".jpeg", true)
                }
                if (img != null) view?.evaluateJavascript("setBg('$img')", null)
            }
        }
        web.loadUrl("file:///android_asset/loader.html")
        setContentView(web)
    }
}
