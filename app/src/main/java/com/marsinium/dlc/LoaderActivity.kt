package com.marsinium.dlc

import android.app.Activity
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast

class LoaderActivity : Activity() {

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun loadBg(): Bitmap? = try {
        val name = assets.list("")?.firstOrNull {
            it.endsWith(".jpg", true) || it.endsWith(".jpeg", true) || it.endsWith(".png", true)
        }
        if (name == null) null else assets.open(name).use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = 2 })
        }
    } catch (e: Throwable) {
        null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)

        val root = FrameLayout(this)

        val bg = ImageView(this).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
        val bmp = loadBg()
        if (bmp != null) {
            bg.setImageBitmap(bmp)
        } else {
            bg.setImageDrawable(
                GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(Color.parseColor("#F0F0F0"), Color.parseColor("#7A7A7A"))
                )
            )
        }
        root.addView(bg, FrameLayout.LayoutParams(-1, -1))

        // Надпись по центру
        val title = TextView(this).apply {
            text = "marsiniumDLC"
            setTextColor(Color.WHITE)
            typeface = Typeface.SERIF
            textSize = 34f
            gravity = Gravity.CENTER
            setShadowLayer(14f, 0f, 0f, Color.argb(200, 0, 0, 0))
        }
        root.addView(title, FrameLayout.LayoutParams(-1, -2, Gravity.CENTER))

        // Шестерёнка
        val gear = TextView(this).apply {
            text = "\u2699\uFE0E"
            setTextColor(Color.WHITE)
            textSize = 26f
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                cornerRadius = dp(18).toFloat()
                setColor(Color.argb(110, 215, 205, 245))
                setStroke(dp(1), Color.argb(130, 255, 255, 255))
            }
            setOnClickListener {
                Toast.makeText(this@LoaderActivity, "Settings", Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(gear, FrameLayout.LayoutParams(dp(56), dp(56), Gravity.TOP or Gravity.START).apply {
            leftMargin = dp(18)
            topMargin = dp(40)
        })

        // Кнопка Start
        val start = TextView(this).apply {
            text = "Start"
            setTextColor(Color.WHITE)
            typeface = Typeface.SERIF
            textSize = 26f
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                cornerRadius = dp(28).toFloat()
                setColor(Color.argb(90, 255, 255, 255))
                setStroke(dp(2), Color.argb(160, 255, 255, 255))
            }
            setOnClickListener {
                startActivity(Intent(this@LoaderActivity, MenuActivity::class.java))
            }
        }
        root.addView(start, FrameLayout.LayoutParams(dp(240), dp(70), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply {
            bottomMargin = dp(70)
        })

        setContentView(root)
    }
}
