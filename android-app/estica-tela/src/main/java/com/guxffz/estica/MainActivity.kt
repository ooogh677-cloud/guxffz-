package com.guxffz.estica

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("precision_ghz", MODE_PRIVATE) }
    private lateinit var preview: TextView
    private lateinit var sizeValue: TextView
    private lateinit var gapValue: TextView
    private var crossSize = 24
    private var crossGap = 8

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        crossSize = prefs.getInt("cross_size", 24)
        crossGap = prefs.getInt("cross_gap", 8)
        window.statusBarColor = Color.rgb(10, 9, 20)
        window.navigationBarColor = Color.rgb(10, 9, 20)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(22))
            setBackgroundColor(Color.rgb(10, 9, 20))
        }
        val title = TextView(this).apply {
            text = "PRECISION GHZ"; textSize = 27f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(title, matchWrap())
        val sub = TextView(this).apply {
            text = "Ajuste sua mira visual e salve sua configuração"
            textSize = 14f; gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY); setPadding(0, dp(8), 0, dp(18))
        }
        root.addView(sub, matchWrap())
        preview = TextView(this).apply {
            text = "＋"; gravity = Gravity.CENTER; textSize = crossSize.toFloat()
            setTextColor(Color.rgb(90, 255, 160))
            setBackgroundColor(Color.rgb(24, 22, 36))
        }
        root.addView(preview, LinearLayout.LayoutParams(-1, dp(150)).apply { bottomMargin = dp(18) })
        sizeValue = TextView(this).apply { setTextColor(Color.WHITE); textSize = 15f }
        root.addView(sizeValue, matchWrap())
        root.addView(SeekBar(this).apply {
            max = 48; progress = crossSize - 8
            setOnSeekBarChangeListener(listener { crossSize = it + 8; updatePreview() })
        }, matchWrap())
        gapValue = TextView(this).apply { setTextColor(Color.WHITE); textSize = 15f }
        root.addView(gapValue, matchWrap())
        root.addView(SeekBar(this).apply {
            max = 24; progress = crossGap
            setOnSeekBarChangeListener(listener { crossGap = it; updatePreview() })
        }, matchWrap())
        val save = Button(this).apply {
            text = "SALVAR CONFIGURAÇÃO"; isAllCaps = false
            setOnClickListener {
                prefs.edit().putInt("cross_size", crossSize).putInt("cross_gap", crossGap).apply()
                Toast.makeText(this@MainActivity, "Configuração salva neste aparelho.", Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(save, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(16) })
        val reset = Button(this).apply {
            text = "RESTAURAR AJUSTES"; isAllCaps = false
            setOnClickListener {
                crossSize = 24; crossGap = 8
                prefs.edit().putInt("cross_size", crossSize).putInt("cross_gap", crossGap).apply()
                recreate()
            }
        }
        root.addView(reset, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(8) })
        val note = TextView(this).apply {
            text = "A mira exibida é uma prévia visual. O app não altera o Free Fire, não gruda a mira na cabeça e não controla tiros automaticamente."
            textSize = 12f; gravity = Gravity.CENTER; setTextColor(Color.rgb(190, 184, 205))
            setPadding(dp(4), dp(18), dp(4), 0)
        }
        root.addView(note, matchWrap())
        setContentView(root)
        updatePreview()
    }

    private fun updatePreview() {
        preview.textSize = crossSize.toFloat()
        preview.text = if (crossGap < 8) "✛" else "＋"
        sizeValue.text = "Tamanho da mira: $crossSize"
        gapValue.text = "Abertura visual: $crossGap"
    }
    private fun listener(change: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(bar: SeekBar?, value: Int, fromUser: Boolean) { change(value) }
        override fun onStartTrackingTouch(bar: SeekBar?) {}
        override fun onStopTrackingTouch(bar: SeekBar?) {}
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
}
