package com.guxffz.estica

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class FloatingMenuService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null
    private var panelVisible = false
    private val purple = Color.rgb(170, 104, 255)
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val b = TextView(this).apply {
            text = "ET"; textSize = 16f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD
            background = shape(purple, 100); setPadding(18, 14, 18, 14)
            setOnClickListener { togglePanel() }
        }
        bubble = b
        wm.addView(b, layoutParams())
    }

    private fun layoutParams() = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL }

    private fun togglePanel() {
        if (panelVisible) {
            panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
            panel = null; panelVisible = false
        } else showPanel()
    }

    private fun showPanel() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(16, 14, 16, 14)
            background = shape(Color.rgb(20, 15, 34), 18)
        }
        val heading = TextView(this).apply {
            text = "ESTICA TELA"; textSize = 17f; gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE); setPadding(4, 4, 4, 12)
        }
        box.addView(heading)
        addAction(box, "ABRIR CONFIGURAÇÕES DE TELA") {
            startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        addAction(box, "RESTAURAR PADRÃO") {
            Toast.makeText(this, "Nas configurações, selecione o tamanho padrão da tela.", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        addAction(box, "ESCONDER MENU") { togglePanel() }
        addAction(box, "FECHAR MENU FLUTUANTE") { stopSelf() }
        panel = box
        wm.addView(box, layoutParams().apply { x = 72 })
        panelVisible = true
    }

    private fun addAction(parent: LinearLayout, label: String, action: () -> Unit) {
        val item = TextView(this).apply {
            text = label; textSize = 13f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); background = shape(purple, 12)
            setPadding(12, 12, 12, 12); setOnClickListener { action() }
        }
        parent.addView(item, LinearLayout.LayoutParams(230, -2).apply { topMargin = 7 })
    }

    private fun shape(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = radius.toFloat()
    }

    override fun onDestroy() {
        try { panel?.let { wm.removeView(it) } } catch (_: Exception) {}
        try { bubble?.let { wm.removeView(it) } } catch (_: Exception) {}
        super.onDestroy()
    }
}
