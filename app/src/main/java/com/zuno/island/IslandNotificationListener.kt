package com.zuno.island

import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class IslandNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        val item = sbn ?: return
        if (item.packageName == packageName) return
        val notification = item.notification ?: return
        if ((notification.flags and android.app.Notification.FLAG_ONGOING_EVENT) != 0) return
        val extras = notification.extras
        val title = extras.getCharSequence(android.app.Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = (
            extras.getCharSequence(android.app.Notification.EXTRA_BIG_TEXT)
                ?: extras.getCharSequence(android.app.Notification.EXTRA_TEXT)
                ?: extras.getCharSequence(android.app.Notification.EXTRA_SUB_TEXT)
            )?.toString().orEmpty()
        if (title.isBlank() && text.isBlank()) return

        sendBroadcast(Intent(IslandOverlayService.ACTION_ISLAND_NOTIFICATION).apply {
            setPackage(packageName)
            putExtra(IslandOverlayService.EXTRA_TITLE, title)
            putExtra(IslandOverlayService.EXTRA_TEXT, text)
        })
    }
}
