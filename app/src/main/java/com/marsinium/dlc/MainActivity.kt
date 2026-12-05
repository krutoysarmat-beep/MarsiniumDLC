package com.marsinium.dlc

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*

class GlassToggle(ctx: Context, on: Boolean, private val cb: (Boolean) -> Unit) : View(ctx) {
    private var checked = on
    private var p = if (on) 1f else 0f
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ev = ArgbEvaluator()
    private val offC = Color.argb(70, 255, 255, 255)
    private val onC = Color.argb(210, 110, 200, 255)

    init {
        setOnClickListener {
            checked = !checked
            cb(checked)
            ValueAnimator.ofFloat(p, if (checked) 1f else 0f).apply {
                duration = 180
                addUpdateListener { p = it.animatedValue as Float; invalidate() }
                start()
            }
        }
    }

    override fun onMeasure(w: Int, h: Int) {
        val d = resources.displayMetrics.density
        setMeasuredDimension((46 * d).toInt(), (26 * d).toInt())
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val d = resources.displayMetrics.density
        paint.style = Paint.Style.FILL
        paint.color = ev.evaluate(p, offC, onC) as Int
        c.drawRoundRect(0f, 0f, w, h, h / 2, h / 2, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f * d
        paint.color = Color.argb(150, 255, 255, 255)
        c.drawRoundRect(0f, 0f, w, h, h / 2, h / 2, paint)
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        val r = h / 2 - 3 * d
        c.drawCircle(h / 2 + p * (w - h), h / 2, r, paint)
    }
}

class MenuActivity : Activity() {

    private val state = mutableMapOf<String, Any>()
    private lateinit var content: LinearLayout
    private lateinit var tabViews: List<TextView>
    private val names = listOf("AIM", "WALLHACK", "MORE", "SETTINGS")

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun glass(radius: Float, a1: Int, a2: Int, strokeA: Int) =
        GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.argb(a1, 255, 255, 255), Color.argb(a2, 255, 255, 255))
        ).apply {
            cornerRadius = radius
            setStroke(dp(1), Color.argb(strokeA, 255, 255, 255))
        }

    private fun loadBg(): Bitmap? = try {
        val name = assets.list("")?.firstOrNull {
            it.endsWith(".jpg", true) || it.endsWith(".jpeg", true) || it.endsWith(".png", true)
        }
        if (name == null) null else assets.open(name).use { BitmapFactory.decodeStream(it) }
    } catch (e: Exception) {
        null
    }

    private fun toggleRow(label: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = glass(dp(16).toFloat(), 40, 15, 70)
        }
        val t = TextView(this).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 15f
        }
        row.addView(t, LinearLayout.LayoutParams(0, -2, 1f))
        val on = state[label] as? Boolean ?: false
        row.addView(GlassToggle(this, on) { state[label] = it })
        content.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
    }

    private fun sliderRow(label: String, max: Int) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = glass(dp(16).toFloat(), 40, 15, 70)
        }
        val value = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 15f
        }
        val cur = state[label] as? Int ?: 90
        value.text = "$label: $cur"
        val sb = SeekBar(this).apply {
            this.max = max
            progress = cur
            val c = ColorStateList.valueOf(Color.rgb(110, 200, 255))
            progressTintList = c
            thumbTintList = c
            progressBackgroundTintList = ColorStateList.valueOf(Color.argb(90, 255, 255, 255))
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) {
                    state[label] = p
                    value.text = "$label: $p"
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        box.addView(value)
        box.addView(sb, LinearLayout.LayoutParams(-1, -2))
        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
    }

    private fun select(name: String) {
        tabViews.forEachIndexed { i, tv ->
            val sel = names[i] == name
            tv.background = if (sel) glass(dp(20).toFloat(), 120, 60, 200)
            else glass(dp(20).toFloat(), 25, 10, 80)
        }
        content.removeAllViews()
        when (name) {
            "AIM" -> { sliderRow("Aim FOV", 300); toggleRow("Aim Silent") }
            "WALLHACK" -> { toggleRow("Box"); toggleRow("Name"); toggleRow("HP"); toggleRow("Gun") }
            "MORE" -> { toggleRow("Bhop"); toggleRow("Fly"); toggleRow("Eblan") }
            "SETTINGS" -> { toggleRow("Show FPS"); toggleRow("Vibration") }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)

        val dm = resources.displayMetrics
        val side = (minOf(dm.widthPixels, dm.heightPixels) * 0.94f).toInt()

        val root = FrameLayout(this)
        root.setBackgroundColor(Color.parseColor("#666666"))
        val bg = ImageView(this).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
        loadBg()?.let { bg.setImageBitmap(it) }
        root.addView(bg, FrameLayout.LayoutParams(-1, -1))
        val dim = View(this).apply { setBackgroundColor(Color.argb(90, 0, 0, 0)) }
        root.addView(dim, FrameLayout.LayoutParams(-1, -1))

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(14))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.argb(130, 255, 255, 255), Color.argb(45, 255, 255, 255))
            ).apply {
                cornerRadius = dp(28).toFloat()
                setStroke(dp(2), Color.argb(170, 255, 255, 255))
            }
        }

        // Заголовок и кнопка закрытия
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val title = TextView(this).apply {
            text = "marsiniumDLC"
            setTextColor(Color.WHITE)
            typeface = Typeface.SERIF
            textSize = 20f
        }
        top.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        val close = TextView(this).apply {
            text = "✕"
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = glass(dp(14).toFloat(), 70, 30, 120)
            setOnClickListener { finish() }
        }
        top.addView(close, LinearLayout.LayoutParams(dp(30), dp(30)))
        panel.addView(top, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })

        // Вкладки
        val tabRow = LinearLayout(this)
        tabViews = names.map { n ->
            TextView(this).apply {
                text = n
                gravity = Gravity.CENTER
                textSize = 11f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                setPadding(0, dp(9), 0, dp(9))
                setOnClickListener { select(n) }
            }
        }
        tabViews.forEach {
            tabRow.addView(it, LinearLayout.LayoutParams(0, -2, 1f).apply {
                leftMargin = dp(3); rightMargin = dp(3)
            })
        }
        panel.addView(tabRow, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })

        // Содержимое
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(this).apply { addView(content) }
        panel.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        root.addView(panel, FrameLayout.LayoutParams(side, side, Gravity.CENTER))
        setContentView(root)
        select("AIM")
    }
} package com.marsinium.dlc

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*

class GlassToggle(ctx: Context, on: Boolean, private val cb: (Boolean) -> Unit) : View(ctx) {
    private var checked = on
    private var p = if (on) 1f else 0f
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ev = ArgbEvaluator()
    private val offC = Color.argb(70, 255, 255, 255)
    private val onC = Color.argb(210, 110, 200, 255)

    init {
        setOnClickListener {
            checked = !checked
            cb(checked)
            ValueAnimator.ofFloat(p, if (checked) 1f else 0f).apply {
                duration = 180
                addUpdateListener { p = it.animatedValue as Float; invalidate() }
                start()
            }
        }
    }

    override fun onMeasure(w: Int, h: Int) {
        val d = resources.displayMetrics.density
        setMeasuredDimension((46 * d).toInt(), (26 * d).toInt())
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val d = resources.displayMetrics.density
        paint.style = Paint.Style.FILL
        paint.color = ev.evaluate(p, offC, onC) as Int
        c.drawRoundRect(0f, 0f, w, h, h / 2, h / 2, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f * d
        paint.color = Color.argb(150, 255, 255, 255)
        c.drawRoundRect(0f, 0f, w, h, h / 2, h / 2, paint)
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        val r = h / 2 - 3 * d
        c.drawCircle(h / 2 + p * (w - h), h / 2, r, paint)
    }
}

class MenuActivity : Activity() {

    private val state = mutableMapOf<String, Any>()
    private lateinit var content: LinearLayout
    private lateinit var tabViews: List<TextView>
    private val names = listOf("AIM", "WALLHACK", "MORE", "SETTINGS")

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun glass(radius: Float, a1: Int, a2: Int, strokeA: Int) =
        GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.argb(a1, 255, 255, 255), Color.argb(a2, 255, 255, 255))
        ).apply {
            cornerRadius = radius
            setStroke(dp(1), Color.argb(strokeA, 255, 255, 255))
        }

    private fun loadBg(): Bitmap? = try {
        val name = assets.list("")?.firstOrNull {
            it.endsWith(".jpg", true) || it.endsWith(".jpeg", true) || it.endsWith(".png", true)
        }
        if (name == null) null else assets.open(name).use { BitmapFactory.decodeStream(it) }
    } catch (e: Exception) {
        null
    }

    private fun toggleRow(label: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = glass(dp(16).toFloat(), 40, 15, 70)
        }
        val t = TextView(this).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 15f
        }
        row.addView(t, LinearLayout.LayoutParams(0, -2, 1f))
        val on = state[label] as? Boolean ?: false
        row.addView(GlassToggle(this, on) { state[label] = it })
        content.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
    }

    private fun sliderRow(label: String, max: Int) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = glass(dp(16).toFloat(), 40, 15, 70)
        }
        val value = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 15f
        }
        val cur = state[label] as? Int ?: 90
        value.text = "$label: $cur"
        val sb = SeekBar(this).apply {
            this.max = max
            progress = cur
            val c = ColorStateList.valueOf(Color.rgb(110, 200, 255))
            progressTintList = c
            thumbTintList = c
            progressBackgroundTintList = ColorStateList.valueOf(Color.argb(90, 255, 255, 255))
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) {
                    state[label] = p
                    value.text = "$label: $p"
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        box.addView(value)
        box.addView(sb, LinearLayout.LayoutParams(-1, -2))
        content.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
    }

    private fun select(name: String) {
        tabViews.forEachIndexed { i, tv ->
            val sel = names[i] == name
            tv.background = if (sel) glass(dp(20).toFloat(), 120, 60, 200)
            else glass(dp(20).toFloat(), 25, 10, 80)
        }
        content.removeAllViews()
        when (name) {
            "AIM" -> { sliderRow("Aim FOV", 300); toggleRow("Aim Silent") }
            "WALLHACK" -> { toggleRow("Box"); toggleRow("Name"); toggleRow("HP"); toggleRow("Gun") }
            "MORE" -> { toggleRow("Bhop"); toggleRow("Fly"); toggleRow("Eblan") }
            "SETTINGS" -> { toggleRow("Show FPS"); toggleRow("Vibration") }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)

        val dm = resources.displayMetrics
        val side = (minOf(dm.widthPixels, dm.heightPixels) * 0.94f).toInt()

        val root = FrameLayout(this)
        root.setBackgroundColor(Color.parseColor("#666666"))
        val bg = ImageView(this).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
        loadBg()?.let { bg.setImageBitmap(it) }
        root.addView(bg, FrameLayout.LayoutParams(-1, -1))
        val dim = View(this).apply { setBackgroundColor(Color.argb(90, 0, 0, 0)) }
        root.addView(dim, FrameLayout.LayoutParams(-1, -1))

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(14))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.argb(130, 255, 255, 255), Color.argb(45, 255, 255, 255))
            ).apply {
                cornerRadius = dp(28).toFloat()
                setStroke(dp(2), Color.argb(170, 255, 255, 255))
            }
        }

        // Заголовок и кнопка закрытия
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val title = TextView(this).apply {
            text = "marsiniumDLC"
            setTextColor(Color.WHITE)
            typeface = Typeface.SERIF
            textSize = 20f
        }
        top.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        val close = TextView(this).apply {
            text = "✕"
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = glass(dp(14).toFloat(), 70, 30, 120)
            setOnClickListener { finish() }
        }
        top.addView(close, LinearLayout.LayoutParams(dp(30), dp(30)))
        panel.addView(top, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })

        // Вкладки
        val tabRow = LinearLayout(this)
        tabViews = names.map { n ->
            TextView(this).apply {
                text = n
                gravity = Gravity.CENTER
                textSize = 11f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                setPadding(0, dp(9), 0, dp(9))
                setOnClickListener { select(n) }
            }
        }
        tabViews.forEach {
            tabRow.addView(it, LinearLayout.LayoutParams(0, -2, 1f).apply {
                leftMargin = dp(3); rightMargin = dp(3)
            })
        }
        panel.addView(tabRow, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })

        // Содержимое
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(this).apply { addView(content) }
        panel.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        root.addView(panel, FrameLayout.LayoutParams(side, side, Gravity.CENTER))
        setContentView(root)
        select("AIM")
    }
}
