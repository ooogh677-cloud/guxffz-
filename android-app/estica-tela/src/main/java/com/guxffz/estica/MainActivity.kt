package com.guxffz.estica

import android.app.Activity
import android.content.Intent
import android.net.Uri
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
    private val pageBackgroundColor = Color.rgb(12, 9, 22)
    private val prefs by lazy { getSharedPreferences("estica", MODE_PRIVATE) }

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
            text = "ESTICA TELA"; textSize = 28f; setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER
        }
        root.addView(title, matchWrap())
        val subtitle = TextView(this).apply {
            text = "Ative o menu flutuante para acessá-lo por cima dos aplicativos."
            textSize = 15f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(24))
        }
        root.addView(subtitle, matchWrap())
        val overlay = Button(this).apply {
            text = "ATIVAR MENU FLUTUANTE"; isAllCaps = false
            setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(170, 104, 255))
            setOnClickListener { enableFloatingMenu() }
        }
        root.addView(overlay, LinearLayout.LayoutParams(-1, dp(54)))
        val open = Button(this).apply {
            text = "ABRIR CONFIGURAÇÕES DE TELA"; isAllCaps = false
            setOnClickListener { openDisplaySettings() }
        }
        root.addView(open, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(10) })
        val note = TextView(this).apply {
            text = "IMPORTANTE\nO menu flutuante é apenas um atalho. O Android controla as opções de tela; este app não força a proporção do Free Fire nem altera a mira ou o jogo."
            textSize = 14f; setTextColor(Color.rgb(205, 195, 220)); gravity = Gravity.CENTER
            setPadding(dp(8), dp(24), dp(8), 0)
        }
        root.addView(note, matchWrap())
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        if (prefs.getBoolean("pending_overlay", false) && Settings.canDrawOverlays(this)) {
            prefs.edit().putBoolean("pending_overlay", false).apply()
            startFloatingService()
        }
    }

    private fun enableFloatingMenu() {
        if (Settings.canDrawOverlays(this)) startFloatingService()
        else {
            prefs.edit().putBoolean("pending_overlay", true).apply()
            Toast.makeText(this, "Ative Permitir sobre outros apps e volte para cá.", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
    }

    private fun startFloatingService() {
        try {
            startService(Intent(this, FloatingMenuService::class.java))
            Toast.makeText(this, "Menu flutuante ativado.", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(this, "Não foi possível iniciar o menu.", Toast.LENGTH_LONG).show()
        }
    }

    private fun openDisplaySettings() {
        try { startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) }
        catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
    }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
}
