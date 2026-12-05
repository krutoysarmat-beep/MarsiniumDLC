package com.marsinium.dlc

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.net.Uri
import android.graphics.Color
import android.widget.*

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
            setBackgroundColor(Color.rgb(17, 19, 30))
        }

        val title = TextView(this).apply {
            text = "MARSINIUM DLC"
            textSize = 28f
            setTextColor(Color.WHITE)
        }

        val inject = Button(this).apply {
            text = "INJECT"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                } else {
                    startService(
                        Intent(this@MainActivity, OverlayService::class.java)
                    )

                    val game = packageManager.getLaunchIntentForPackage(
                        "com.axlebolt.standoff2"
                    )

                    if (game != null) startActivity(game)
                }
            }
        }

        layout.addView(title)
        layout.addView(inject)
        setContentView(layout)
    }
}
