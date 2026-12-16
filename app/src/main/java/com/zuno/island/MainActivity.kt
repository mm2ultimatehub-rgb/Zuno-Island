package com.zuno.island

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Ink = Color(0xFF080E10)
private val Panel = Color(0xFF111D20)
private val Aqua = Color(0xFF8DE7E2)
private val Muted = Color(0xFF91A7A8)

class MainActivity : ComponentActivity() {
    private var overlayGranted by mutableStateOf(false)
    private var listenerEnabled by mutableStateOf(false)
    private var islandRunning by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshPermissions()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Ink, surface = Panel, primary = Aqua,
                onBackground = Color(0xFFE8F4F3), onSurface = Color(0xFFE8F4F3)
            )) {
                Surface(Modifier.fillMaxSize(), color = Ink) {
                    Column(
                        Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("ZUNO", color = Aqua, style = MaterialTheme.typography.labelLarge)
                        Text("Island", style = MaterialTheme.typography.headlineLarge)
                        Text("Telefonunun üst bölümünde sana ait canlı ada deneyimi.", color = Muted)
                        IslandPreview()
                        SettingCard(
                            "Ekran üzerinde göster",
                            if (overlayGranted) "İzin hazır · Zuno diğer uygulamaların üzerinde görünebilir" else "Ada katmanını göstermek için özel erişim gerekli",
                            { Icon(Icons.Rounded.PowerSettingsNew, null, tint = Aqua) },
                            if (overlayGranted) "Başlat" else "İzin ver"
                        ) {
                            if (!Settings.canDrawOverlays(this@MainActivity)) {
                                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                            } else {
                                val intent = Intent(this@MainActivity, IslandOverlayService::class.java)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
                                islandRunning = true
                            }
                        }
                        SettingCard(
                            "Bildirim erişimi",
                            if (listenerEnabled) "Bağlı · Bildirimler Zuno'ya aktarılabilir" else "Bildirim kartlarını adada göstermek için gerekli",
                            { Icon(Icons.Rounded.Notifications, null, tint = Aqua) },
                            if (listenerEnabled) "Ayarlar" else "Etkinleştir"
                        ) {
                            startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
                        }
                        SettingCard(
                            "Ada konumu ve cihaz uyumu",
                            "Kamera deliği, ekran kesiti ve HyperOS ayarları için kurulum rehberi",
                            { Icon(Icons.Rounded.Tune, null, tint = Aqua) },
                            "Kurulumu gör"
                        ) {
                            startActivity(Intent(this@MainActivity, IslandSetupActivity::class.java))
                        }
                        Text("Sistem adasını değiştirme hakkında", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Android, üçüncü taraf uygulamaların üreticinin kendi ada arayüzünü zorla kapatmasına izin vermez. Zuno, sistemde kapatma seçeneği varsa onu senin açmanı sağlar; ardından kendi adasını üst katmanda çalıştırır. Güvenlik ve sistem bildirimleri Android'de kalır.",
                            color = Muted, style = MaterialTheme.typography.bodySmall
                        )
                        if (islandRunning) Text("Zuno Island çalıştırma isteği gönderildi.", color = Aqua, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissions()
    }

    private fun refreshPermissions() {
        overlayGranted = Settings.canDrawOverlays(this)
        val enabled = Settings.Secure.getString(contentResolver, "enabled_notification_listeners").orEmpty()
        listenerEnabled = enabled.split(':').any { it.contains(packageName, ignoreCase = true) }
    }
}

@Composable
private fun IslandPreview() {
    Box(Modifier.fillMaxWidth().height(118.dp), contentAlignment = Alignment.TopCenter) {
        Row(
            Modifier.padding(top = 16.dp).background(Color.Black, RoundedCornerShape(40.dp))
                .padding(horizontal = 22.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(8.dp).background(Aqua, RoundedCornerShape(50)))
            Spacer(Modifier.width(10.dp))
            Text("Zuno Island", color = Color.White, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.width(18.dp))
            Text("•••", color = Muted)
        }
    }
}

@Composable
private fun SettingCard(title: String, description: String, icon: @Composable () -> Unit, action: String, onClick: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            icon()
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(description, color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onClick) { Text(action, color = Aqua) }
        }
    }
}
