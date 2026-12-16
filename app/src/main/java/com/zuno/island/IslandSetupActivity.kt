package com.zuno.island

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SetupBg = Color(0xFF080E10)
private val SetupPanel = Color(0xFF111D20)
private val SetupAqua = Color(0xFF8DE7E2)
private val SetupMuted = Color(0xFF91A7A8)

class IslandSetupActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val maker = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }
        val model = Build.MODEL.orEmpty()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = SetupBg, surface = SetupPanel, primary = SetupAqua,
                onBackground = Color(0xFFE8F4F3), onSurface = Color(0xFFE8F4F3)
            )) {
                Surface(Modifier.fillMaxSize(), color = SetupBg) {
                    Column(
                        Modifier.fillMaxSize().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("ZUNO ISLAND", color = SetupAqua, style = MaterialTheme.typography.labelLarge)
                        Text("Sistem adasını devral", style = MaterialTheme.typography.headlineSmall)
                        Text("Cihaz: $maker $model · Android ${Build.VERSION.RELEASE}", color = SetupMuted)
                        SetupCard("1 · Android'in kendi ada özelliğini kontrol et",
                            "Ayarlar uygulamasında arama bölümünü aç. “Dynamic Island”, “Dinamik bildirim”, “Bildirim efektleri” veya “Durum çubuğu” ifadelerini ara. Cihazında bu özelliği kapatma seçeneği varsa kapat. Menü isimleri HyperOS sürümüne göre değişebilir.") {
                            startActivity(Intent(Settings.ACTION_SETTINGS))
                        }
                        SetupCard("2 · Zuno'nun üst katman iznini aç",
                            "Diğer uygulamaların üzerinde göster izni açık olmalı. Bu izin Zuno'nun kamera deliği çevresinde görünmesini sağlar.") {
                            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).setData(android.net.Uri.parse("package:$packageName")))
                        }
                        SetupCard("3 · Bildirim erişimini aç",
                            "Bildirim başlıkları ve önizlemeleri yalnızca bu özel erişimi sen açarsan Zuno'ya aktarılır. İstediğin zaman Android ayarlarından kapatabilirsin.") {
                            startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
                        }
                        Text("Bilmen gereken sınır", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Normal Android uygulamaları üreticinin sistem arayüzünü zorla kapatamaz, gizleyemez veya onun yerine sistem bileşeni olarak geçemez. Zuno, cihazın sunduğu kapatma seçeneğini bulmana yardımcı olur ve kendi canlı ada katmanını onun yerine kullanman için hazırlar. Sistem güvenlik göstergeleri ve kritik uyarılar Android'de kalır.",
                            color = SetupMuted, style = MaterialTheme.typography.bodySmall
                        )
                        Text("İpucu: Ayarlarda kapatma seçeneği yoksa Zuno yine çalışabilir; iki arayüzün çakışmaması için ada konumunu ayarlamamız gerekir.", color = SetupAqua, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupCard(title: String, body: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SetupPanel),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(body, color = SetupMuted, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onClick) { Text("Ayarları aç", color = SetupAqua) }
        }
    }
}
