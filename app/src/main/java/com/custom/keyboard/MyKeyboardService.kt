package com.custom.keyboard

import android.content.*
import android.graphics.*
import android.graphics.drawable.*
import android.inputmethodservice.InputMethodService
import android.view.*
import android.widget.*
import java.io.File

class MyKeyboardService : InputMethodService() {
    private var isCaps = true
    private var showSettings = false
    private var isSymbols = false
    private var lang = 0
    private lateinit var root: LinearLayout

    private val letters = listOf(
        listOf(listOf("q","w","e","r","t","y","u","i","o","p"), listOf("a","s","d","f","g","h","j","k","l"), listOf("⇧","z","x","c","v","b","n","m","⌫"), listOf("123","🌐","Space",".","↵")),
        listOf(listOf("й","ц","у","к","е","н","г","ш","щ","з","х"), listOf("ф","ы","в","а","п","р","о","л","д","ж","э"), listOf("⇧","я","ч","с","м","и","т","ь","б","ю","⌫"), listOf("123","🌐","Пробел",".","↵")),
        listOf(listOf("й","ц","у","к","е","н","г","ш","щ","з","х","ї"), listOf("ф","і","в","а","п","р","о","л","д","ж","є"), listOf("⇧","я","ч","с","м","и","т","ь","б","ю","⌫"), listOf("123","🌐","Пробел",".","↵"))
    )
    private val symbols = listOf(
        listOf("1","2","3","4","5","6","7","8","9","0"),
        listOf("@","#","$","_","&","-","+","(",")","/"),
        listOf("*","\"","'",":",";","!","?",",","⌫"),
        listOf("ABC","🌐","Space",".","↵")
    )

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(10, 8, 10, 18) }
        updateBgAndRender()
        return root
    }

    override fun onStartInputView(info: android.view.inputmethod.EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (::root.isInitialized) updateBgAndRender()
    }

    private fun updateBgAndRender() {
        val f = File(filesDir, "bg.jpg")
        val bmp = if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
        if (bmp != null) root.background = BitmapDrawable(resources, bmp) else root.setBackgroundColor(Color.parseColor("#0A0A0C"))
        render()
    }

    private fun keyBg(a: Int): Drawable {
        val base = GradientDrawable().apply {
            cornerRadius = 34f
            setColor(Color.argb(a, 32, 32, 36))
            setStroke(2, Color.argb((a * 0.85).toInt().coerceIn(40, 255), 110, 110, 118))
        }
        val ha = (a * 0.38).toInt().coerceIn(15, 110)
        val gloss = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(Color.argb(ha, 255, 255, 255), 0, Color.argb(ha / 2, 200, 200, 210))).apply { cornerRadius = 31f }
        return LayerDrawable(arrayOf(base, gloss)).apply { setLayerInset(1, 4, 3, 4, 4) }
    }

    private fun render() {
        root.removeAllViews()
        val prefs = getSharedPreferences("MoonPrefs", Context.MODE_PRIVATE)
        val alpha = prefs.getInt("btn_alpha", 210)

        val topBar = LinearLayout(this).apply { layoutParams = LinearLayout.LayoutParams(-1, 105).apply { setMargins(0, 0, 0, 8) } }
        for (ic in listOf("📋", "⚙️", "☺", "文A", "🎤")) {
            topBar.addView(Button(this).apply {
                text = ic; setTextColor(Color.parseColor("#E0E0E5")); textSize = 18f; isAllCaps = false; setBackgroundColor(0)
                layoutParams = LinearLayout.LayoutParams(0, -1, 1f)
                setOnClickListener {
                    when (ic) {
                        "⚙️" -> { showSettings = !showSettings; render() }
                        "📋" -> (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).primaryClip?.getItemAt(0)?.text?.let { currentInputConnection?.commitText(it, 1) }
                        "☺" -> currentInputConnection?.commitText("😊", 1)
                        "文A" -> { isSymbols = false; lang = (lang + 1) % letters.size; render() }
                    }
                }
            })
        }
        root.addView(topBar)

        if (showSettings) {
            val panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.parseColor("#E6141418")); setPadding(24, 16, 24, 16) }
            val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
            val lbl = TextView(this).apply { text = "  Видимость: ${alpha * 100 / 255}%"; setTextColor(Color.WHITE); textSize = 13f }
            row.addView(Button(this).apply {
                text = "🖼 Фон"; setTextColor(Color.WHITE); textSize = 13f; isAllCaps = false; background = keyBg(240)
                setOnClickListener { startActivity(Intent(this@MyKeyboardService, ImagePickerActivity::class.java).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); putExtra("pick_bg", true) }) }
            })
            row.addView(Button(this).apply {
                text = "Сброс"; setTextColor(Color.parseColor("#FF6B6B")); textSize = 13f; isAllCaps = false; background = keyBg(240)
                setOnClickListener { File(filesDir, "bg.jpg").delete(); updateBgAndRender() }
            })
            row.addView(lbl)
            panel.addView(row)
            panel.addView(SeekBar(this).apply {
                max = 255; progress = alpha
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, v: Int, u: Boolean) { lbl.text = "  Видимость: ${v * 100 / 255}%"; prefs.edit().putInt("btn_alpha", v).apply() }
                    override fun onStartTrackingTouch(s: SeekBar?) {}
                    override fun onStopTrackingTouch(s: SeekBar?) { render() }
                })
            })
            root.addView(panel)
        }

        val rows = if (isSymbols) symbols else letters[lang]
        rows.forEachIndexed { i, r ->
            val rLayout = LinearLayout(this).apply {
                gravity = Gravity.CENTER
                val pad = if (!isSymbols && i == 1 && lang == 0) 36 else 0
                setPadding(pad, 0, pad, 0)
                layoutParams = LinearLayout.LayoutParams(-1, 142).apply { setMargins(0, 7, 0, 7) }
            }
            for (k in r) {
                val w = when (k) { "Space", "Пробел" -> 4.2f; "⇧", "⌫", "123", "ABC", "↵" -> 1.45f; "🌐", "." -> 1.15f; else -> 1f }
                rLayout.addView(Button(this).apply {
                    text = if (k == "Space" || k == "Пробел") "" else if (isCaps && k.length == 1 && !isSymbols) k.uppercase() else k
                    setTextColor(Color.WHITE); textSize = if (k == "123" || k == "ABC") 15f else 20f; isAllCaps = false; background = keyBg(alpha); setPadding(0, 0, 0, 0)
                    layoutParams = LinearLayout.LayoutParams(0, -1, w).apply { setMargins(5, 0, 5, 0) }
                    setOnClickListener { onKey(k) }
                })
            }
            root.addView(rLayout)
        }
    }

    private fun onKey(k: String) {
        val ic = currentInputConnection ?: return
        when (k) {
            "⌫" -> ic.deleteSurroundingText(1, 0)
            "⇧" -> { isCaps = !isCaps; render() }
            "123", "ABC" -> { isSymbols = !isSymbols; render() }
            "🌐" -> { isSymbols = false; lang = (lang + 1) % letters.size; render() }
            "Space", "Пробел" -> ic.commitText(" ", 1)
            "↵" -> ic.commitText("\n", 1)
            else -> {
                ic.commitText(if (isCaps && !isSymbols) k.uppercase() else k, 1)
                if (isCaps && !isSymbols) { isCaps = false; render() }
            }
        }
    }
}
