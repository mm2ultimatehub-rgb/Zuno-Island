package com.zuno.island

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat

class IslandOverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var islandView: LinearLayout? = null
    private var titleView: TextView? = null
    private var detailView: TextView? = null
    private var expanded = false
    private var receiverRegistered = false

    private val notificationReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val title = intent?.getStringExtra(EXTRA_TITLE).orEmpty()
            val detail = intent?.getStringExtra(EXTRA_TEXT).orEmpty()
            if (title.isBlank() && detail.isBlank()) {
                titleView?.text = "Zuno Island"
                detailView?.text = "Hazır"
            } else {
                titleView?.text = title.ifBlank { "Bildirim" }.take(48)
                detailView?.text = detail.take(100)
                expand(true)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(FOREGROUND_ID, buildForegroundNotification())
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        registerNotificationReceiver()
        showIsland()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (islandView == null) showIsland()
        return START_STICKY
    }

    private fun registerNotificationReceiver() {
        val filter = IntentFilter(ACTION_ISLAND_NOTIFICATION)
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(notificationReceiver, filter, RECEIVER_NOT_EXPORTED)
        else @Suppress("DEPRECATION") registerReceiver(notificationReceiver, filter)
        receiverRegistered = true
    }

    private fun showIsland() {
        if (islandView != null || !android.provider.Settings.canDrawOverlays(this)) return

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(11), dp(20), dp(11))
            background = GradientDrawable().apply {
                setColor(Color.rgb(3, 7, 8))
                cornerRadius = dp(40).toFloat()
                setStroke(dp(1), Color.rgb(45, 94, 96))
            }
            elevation = dp(8).toFloat()
        }
        val title = TextView(this).apply {
            text = "●   Zuno Island"
            setTextColor(Color.WHITE)
            textSize = 13f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER
        }
        val detail = TextView(this).apply {
            text = "Canlı bildirim alanı"
            setTextColor(Color.rgb(141, 231, 226))
            textSize = 11f
            gravity = Gravity.CENTER
            visibility = android.view.View.GONE
            setPadding(0, dp(5), 0, 0)
        }
        root.addView(title, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        root.addView(detail, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        root.setOnClickListener { expand(!expanded) }

        val windowType = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = statusBarSafeOffset()
        }
        islandView = root
        titleView = title
        detailView = detail
        runCatching { windowManager?.addView(root, params) }.onFailure {
            islandView = null
            titleView = null
            detailView = null
            stopSelf()
        }
    }

    private fun statusBarSafeOffset(): Int {
        val resourcesId = resources.getIdentifier("status_bar_height", "dimen", "android")
        val statusBar = if (resourcesId > 0) resources.getDimensionPixelSize(resourcesId) else dp(24)
        return (statusBar - dp(7)).coerceAtLeast(dp(4))
    }

    private fun expand(show: Boolean) {
        expanded = show
        val root = islandView ?: return
        val detail = detailView ?: return
        detail.visibility = if (show) android.view.View.VISIBLE else android.view.View.GONE
        root.animate().cancel()
        root.animate().scaleX(if (show) 1.08f else 1f).scaleY(if (show) 1.06f else 1f)
            .setDuration(190).setInterpolator(AccelerateDecelerateInterpolator()).start()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Zuno Island", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Zuno Island arka plan hizmeti"
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildForegroundNotification(): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Zuno Island aktif")
            .setContentText("Canlı ada katmanı çalışıyor")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        if (receiverRegistered) runCatching { unregisterReceiver(notificationReceiver) }
        islandView?.let { view -> runCatching { windowManager?.removeView(view) } }
        islandView = null
        titleView = null
        detailView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_ISLAND_NOTIFICATION = "com.zuno.island.NOTIFICATION"
        const val EXTRA_TITLE = "title"
        const val EXTRA_TEXT = "text"
        private const val CHANNEL_ID = "zuno_island_service"
        private const val FOREGROUND_ID = 4101
    }
}
