val content = TextView(this).apply {
    text = "Выбери вкладку"
    textSize = 16f
    setTextColor(Color.WHITE)
    setPadding(8, 20, 8, 20)
}

val tabs = listOf("AIM", "WALLHACK", "VISUALS", "MORE")

tabs.forEach { tab ->

    val button = Button(this).apply {

        text = tab

        setOnClickListener {
            content.text = "$tab\n\nНастройки интерфейса"
        }

    }

    root.addView(button)
}

root.addView(content)
