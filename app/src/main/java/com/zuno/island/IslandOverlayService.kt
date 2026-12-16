package com.zuno.island

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

class IslandOverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var islandView: TextView? = null
    private var expanded = false

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showIsland()
    }

    private fun showIsland() {
        if (islandView != null) return
        val view = TextView(this).apply {
            text = "●   Zuno Island"
            setTextColor(Color.WHITE)
            textSize = 13f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER
            setPadding(34, 18, 34, 18)
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = 1000f
                setStroke(1, Color.rgb(38, 68, 70))
            }
            setOnClickListener {
                expanded = !expanded
                text = if (expanded) "Zuno Island  ·  Hazır" else "●   Zuno Island"
                setPadding(if (expanded) 48 else 34, 18, if (expanded) 48 else 34, 18)
            }
        }
        val windowType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 12
        }
        islandView = view
        windowManager?.addView(view, params)
    }

    override fun onDestroy() {
        islandView?.let { view -> runCatching { windowManager?.removeView(view) } }
        islandView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
