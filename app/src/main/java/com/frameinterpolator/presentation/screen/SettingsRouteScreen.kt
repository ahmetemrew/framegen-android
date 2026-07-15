package com.frameinterpolator.presentation.screen

import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.frameinterpolator.data.model.AppPreferences
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.data.model.ThemeMode
import com.frameinterpolator.presentation.theme.AppColorScheme

@Composable
fun SettingsRouteScreen(
    preferences: AppPreferences,
    selectedQuality: ProcessingConfig.QualityPreset,
    onQualityChanged: (ProcessingConfig.QualityPreset) -> Unit,
    onNotifyChanged: (Boolean) -> Unit,
    onRememberSelectionsChanged: (Boolean) -> Unit,
    onDiagnosticsChanged: (Boolean) -> Unit,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onColorSchemeChanged: (AppColorScheme) -> Unit,
    onDynamicColorsChanged: (Boolean) -> Unit,
    onKeepScreenOnChanged: (Boolean) -> Unit,
    onStripMetadataChanged: (Boolean) -> Unit,
    onAutoShareChanged: (Boolean) -> Unit,
    onVibrateChanged: (Boolean) -> Unit,
    onResetSettings: () -> Unit,
    onClearCache: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Ayarlar",
            body = "Varsayılan davranışları buradan yönet."
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Varsayılan kalite", style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProcessingConfig.QualityPreset.entries.forEach { quality ->
                        FilterChip(
                            selected = selectedQuality == quality,
                            onClick = { onQualityChanged(quality) },
                            label = { Text(quality.label) }
                        )
                    }
                }
            }
        }

        SettingToggleCard(
            title = "Tamamlandığında bildirim göster",
            body = "Arka planda biten işler için kısa sonuç bildirimi gönderir.",
            checked = preferences.notifyOnCompletion,
            onCheckedChange = onNotifyChanged
        )
        SettingToggleCard(
            title = "Son seçimleri hatırla",
            body = "Yeni videoda son FPS, kalite ve boyut ayarlarını korur.",
            checked = preferences.rememberLastSelections,
            onCheckedChange = onRememberSelectionsChanged
        )
        SettingToggleCard(
            title = "Detaylı tanılama açık olsun",
            body = "Hata durumunda aşama ve FFmpeg kodunu görünür tutar.",
            checked = preferences.enableDetailedDiagnostics,
            onCheckedChange = onDiagnosticsChanged
        )

        SettingToggleCard(
            title = "Tamamlandığında paylaş",
            body = "Export bittiğinde otomatik olarak paylaşım menüsünü aç.",
            checked = preferences.autoShareOnComplete,
            onCheckedChange = onAutoShareChanged
        )

        SettingToggleCard(
            title = "Tamamlandığında titreşim",
            body = "Export bittiğinde kısa bir titreşimle haber ver.",
            checked = preferences.vibrateOnCompletion,
            onCheckedChange = onVibrateChanged
        )

        SettingToggleCard(
            title = "Ekranı açık tut",
            body = "Export sırasında ekran kapanmasın.",
            checked = preferences.keepScreenOn,
            onCheckedChange = onKeepScreenOnChanged
        )

        SettingToggleCard(
            title = "Meta verileri temizle",
            body = "Çıktıdan konum, tarih, cihaz bilgisi gibi metadata'yı kaldır.",
            checked = preferences.stripMetadata,
            onCheckedChange = onStripMetadataChanged
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Tema", style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = preferences.themeMode == mode,
                            onClick = { onThemeModeChanged(mode) },
                            label = {
                                Text(
                                    when (mode) {
                                        ThemeMode.SYSTEM -> "Sistem"
                                        ThemeMode.LIGHT -> "Açık"
                                        ThemeMode.DARK -> "Koyu"
                                        ThemeMode.OLED -> "OLED"
                                    }
                                )
                            }
                        )
                    }
                }

                Text("Renk paleti", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppColorScheme.entries.forEach { scheme ->
                        FilterChip(
                            selected = preferences.colorScheme == scheme,
                            onClick = { onColorSchemeChanged(scheme) },
                            label = { Text(scheme.displayName) },
                            enabled = !preferences.dynamicColors
                        )
                    }
                }

                val supportsDynamic = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Material You renkleri", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = if (supportsDynamic) {
                                "Sistem duvar kağıdı renklerine göre tema oluştur."
                            } else {
                                "Android 12+ gerektirir."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.dynamicColors,
                        onCheckedChange = onDynamicColorsChanged,
                        enabled = supportsDynamic
                    )
                }
            }
        }

        SettingsActionsCard(
            onResetSettings = onResetSettings,
            onClearCache = onClearCache
        )

        AboutCard()

        PrivacyPolicyCard()

        Spacer(modifier = Modifier.height(90.dp))
    }
}

@Composable
private fun SettingsActionsCard(
    onResetSettings: () -> Unit,
    onClearCache: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Diğer", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onResetSettings,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ayarları sıfırla")
                }
                OutlinedButton(
                    onClick = onClearCache,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Önbelleği temizle")
                }
            }
        }
    }
}

@Composable
private fun AboutCard() {
    val context = LocalContext.current
    val versionName = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.1.0"
    } catch (_: Exception) {
        "1.1.0"
    }

    fun openPlayStore() {
        val intent = try {
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("market://details?id=${context.packageName}")
            )
        } catch (_: Exception) {
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")
            )
        }
        context.startActivity(intent)
    }

    fun shareApp() {
        val text = "frameGEN ile videolarını daha akıcı ve yüksek çözünürlüklü hale getir! https://play.google.com/store/apps/details?id=${context.packageName}"
        context.startActivity(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                },
                "frameGEN'i paylaş"
            )
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "frameGEN",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Sürüm $versionName",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "AI destekli video akıcılık ve çözünürlük artırma stüdyosu.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = ::openPlayStore,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Puan ver")
                }
                OutlinedButton(
                    onClick = ::shareApp,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Paylaş")
                }
            }
        }
    }
}

@Composable
private fun PrivacyPolicyCard() {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        val html = remember(context) {
            try {
                context.assets.open("privacy_policy.html").bufferedReader().use { it.readText() }
            } catch (_: Exception) {
                "<p>Gizlilik politikası yüklenemedi.</p>"
            }
        }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Gizlilik Politikası") },
            text = {
                AndroidView(
                    factory = { WebView(it).apply { settings.textZoom = 90 } },
                    update = { it.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Kapat")
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Gizlilik",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Verileriniz cihazınızda işlenir, hiçbir içerik sunuculara gönderilmez.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            OutlinedButton(
                onClick = { showDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Gizlilik Politikasını Oku")
            }
        }
    }
}

@Composable
private fun SettingToggleCard(
    title: String,
    body: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
internal fun SectionHeader(
    title: String,
    body: String? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f)
                        )
                    )
                )
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    modifier = Modifier.padding(10.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                body?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
