package com.marsinium.dlc

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File

class LoaderActivity : Activity() {

    private fun showError(text: String) {
        val tv = TextView(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            textSize = 11f
            setTextIsSelectable(true)
            setPadding(24, 24, 24, 24)
        }
        val sv = ScrollView(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(tv)
        }
        setContentView(sv)
    }

    private fun loadBg(): Bitmap? {
        return try {
            val name = assets.list("")?.firstOrNull {
                it.endsWith(".jpg", true) || it.endsWith(".jpeg", true) || it.endsWith(".png", true)
            } ?: return null
            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
            assets.open(name).use { BitmapFactory.decodeStream(it, null, opts) }
        } catch (e: Throwable) {
            null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val crashFile = File(filesDir, "crash.txt")
        Thread.setDefaultUncaughtExceptionHandler { _, e ->
            try { crashFile.writeText(Log.getStackTraceString(e)) } catch (_: Throwable) {}
            android.os.Process.killProcess(android.os.Process.myPid())
        }

        if (crashFile.exists()) {
            val text = crashFile.readText()
            crashFile.delete()
            showError("ПРОШЛЫЙ КРАШ:\n\n$text")
            return
        }

        try {
            val root = FrameLayout(this)
            root.setBackgroundColor(Color.parseColor("#DDDDDD"))
            val bmp = loadBg()

            val bg = ImageView(this).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
            if (bmp != null) bg.setImageBitmap(bmp)
            root.addView(bg, FrameLayout.LayoutParams(-1, -1))
            setContentView(root)

            if (bmp == null) {
                Toast.makeText(this, "Картинка не найдена в assets", Toast.LENGTH_LONG).show()
            }

            root.post {
                val vw = root.width.toFloat()
                val vh = root.height.toFloat()
                val iw = (bmp?.width ?: 640).toFloat()
                val ih = (bmp?.height ?: 357).toFloat()
                val k = maxOf(vw / iw, vh / ih)
                val dx = (vw - iw * k) / 2f
                val dy = (vh - ih * k) / 2f
                val sx = iw / 1280f
                val sy = ih / 714f

                fun zone(l: Float, t: Float, r: Float, b: Float, onClick: () -> Unit) {
                    val v = View(this)
                    v.setOnClickListener { onClick() }
                    val lp = FrameLayout.LayoutParams(
                        ((r - l) * sx * k).toInt(),
                        ((b - t) * sy * k).toInt()
                    )
                    lp.leftMargin = (l * sx * k + dx).toInt()
                    lp.topMargin = (t * sy * k + dy).toInt()
                    root.addView(v, lp)
                }

                zone(25f, 5f, 130f, 105f) {
                    Toast.makeText(this, "Settings", Toast.LENGTH_SHORT).show()
                }
                zone(440f, 550f, 890f, 705f) {
                    startActivity(Intent(this, MenuActivity::class.java))
                }
            }
        } catch (e: Throwable) {
            showError("ОШИБКА:\n\n" + Log.getStackTraceString(e))
        }
    }
}
