package com.guxffz.estica

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val purple = Color.rgb(170, 104, 255)
    private val pageBackgroundColor = Color.rgb(12, 9, 22)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = pageBackgroundColor
        window.navigationBarColor = pageBackgroundColor

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(36), dp(24), dp(24))
            setBackgroundColor(pageBackgroundColor)
        }

        val title = TextView(this).apply {
            text = "ESTICA TELA"
            textSize = 28f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        root.addView(title, matchWrap())

        val subtitle = TextView(this).apply {
            text = "Atalho para as configurações de tela do Android"
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(28))
        }
        root.addView(subtitle, matchWrap())

        val open = Button(this).apply {
            text = "ABRIR CONFIGURAÇÕES DE TELA"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(purple)
            setOnClickListener { openDisplaySettings() }
        }
        root.addView(open, LinearLayout.LayoutParams(-1, dp(54)))

        val restore = Button(this).apply {
            text = "RESTAURAR PADRÃO"
            isAllCaps = false
            setOnClickListener {
                Toast.makeText(
                    this@MainActivity,
                    "Nas configurações, escolha o tamanho ou zoom padrão do sistema.",
                    Toast.LENGTH_LONG
                ).show()
                openDisplaySettings()
            }
        }
        val restoreParams = LinearLayout.LayoutParams(-1, dp(54))
        restoreParams.topMargin = dp(12)
        root.addView(restore, restoreParams)

        val note = TextView(this).apply {
            text = "IMPORTANTE\nEste app não altera a tela sozinho. O Android controla essas opções e pode não oferecer esticamento real. As mudanças feitas nas configurações podem afetar todos os aplicativos, inclusive jogos. Não há garantia de que o Free Fire fique esticado."
            textSize = 14f
            setTextColor(Color.rgb(205, 195, 220))
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(28), dp(8), 0)
        }
        root.addView(note, matchWrap())

        setContentView(root)
    }

    private fun openDisplaySettings() {
        try {
            startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
        } catch (_: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            } catch (_: Exception) {
                Toast.makeText(this, "Não foi possível abrir as configurações.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
}
