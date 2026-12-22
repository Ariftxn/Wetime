package com.ariftxn.wetime.ui.dialogs

import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ariftxn.wetime.audio.AlarmAudioPlayer
import com.ariftxn.wetime.data.AlarmSoundItem
import com.ariftxn.wetime.data.AppSettings
import com.ariftxn.wetime.ui.theme.LiquidGlassCard
import com.ariftxn.wetime.ui.theme.WetimeColors

@Composable
fun SettingsDialog(
    settings: AppSettings,
    sounds: List<AlarmSoundItem>,
    onUpdateSettings: (AppSettings) -> Unit,
    onUploadAudio: () -> Unit,
    onDeleteSound: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val previewPlayer = remember { AlarmAudioPlayer(context) }
    DisposableEffect(Unit) {
        onDispose { previewPlayer.stop() }
    }

    val pm = remember { context.getSystemService(PowerManager::class.java) }
    val isBatteryExempt = try {
        pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
    } catch (_: Exception) {
        false
    }

    Dialog(
        onDismissRequest = {
            previewPlayer.stop()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassCard(
            cornerRadius = 26.dp,
            padding = PaddingValues(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 690.dp)
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pengaturan", color = WetimeColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = {
                        previewPlayer.stop()
                        onDismiss()
                    }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = WetimeColors.TextSecondary)
                    }
                }

                // Alarm duration adjustable slider
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Durasi Alarm Global", color = WetimeColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text("${settings.defaultAlarmDurationSec} detik", color = WetimeColors.PinkBright, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Slider(
                    value = settings.defaultAlarmDurationSec.toFloat(),
                    onValueChange = { onUpdateSettings(settings.copy(defaultAlarmDurationSec = it.toInt().coerceIn(1, 15))) },
                    valueRange = 1f..15f,
                    steps = 13,
                    colors = SliderDefaults.colors(
                        thumbColor = WetimeColors.PinkBright,
                        activeTrackColor = WetimeColors.PinkGlow,
                        inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                    )
                )
                Text(
                    "Contoh: 30 detik soal → alarm bunyi ${settings.defaultAlarmDurationSec} detik → reset otomatis ke 30 detik.",
                    color = WetimeColors.TextMuted,
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                Spacer(Modifier.height(10.dp))

                // Audio toggles
                SettingToggleRow(
                    title = "Jalur Audio Alarm",
                    desc = "Tetap berbunyi walau HP mode silent / volume media nol",
                    checked = settings.useAlarmAudioStream,
                    onCheckedChange = { onUpdateSettings(settings.copy(useAlarmAudioStream = it)) }
                )
                SettingToggleRow(
                    title = "Getar saat Alarm",
                    desc = "Bergetar singkat saat alarm berganti soal",
                    checked = settings.vibrateOnAlarm,
                    onCheckedChange = { onUpdateSettings(settings.copy(vibrateOnAlarm = it)) }
                )
                SettingToggleRow(
                    title = "Bunyi Aba-aba 3-2-1",
                    desc = "Pip ringan saat hitung mundur persiapan",
                    checked = settings.countdownBeepEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(countdownBeepEnabled = it)) }
                )
                SettingToggleRow(
                    title = "Chime Penutup Selesai",
                    desc = "Nada berbeda saat seluruh soal selesai tuntas",
                    checked = settings.finishChimeEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(finishChimeEnabled = it)) }
                )
                SettingToggleRow(
                    title = "Layar Tetap Menyala",
                    desc = "Mencegah layar mati selama timer berjalan",
                    checked = settings.keepScreenOn,
                    onCheckedChange = { onUpdateSettings(settings.copy(keepScreenOn = it)) }
                )

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                Spacer(Modifier.height(12.dp))

                // Target SKD Reference
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Target Complete SKD", color = WetimeColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                    Text("${settings.skdCompleteTargetMinutes} menit", color = WetimeColors.CyanAccent, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = settings.skdCompleteTargetMinutes.toFloat(),
                    onValueChange = { onUpdateSettings(settings.copy(skdCompleteTargetMinutes = it.toInt().coerceIn(30, 150))) },
                    valueRange = 30f..150f,
                    colors = SliderDefaults.colors(
                        thumbColor = WetimeColors.CyanAccent,
                        activeTrackColor = WetimeColors.CyanAccent,
                        inactiveTrackColor = Color.White.copy(alpha = 0.18f)
                    )
                )

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                Spacer(Modifier.height(12.dp))

                // Alarm Sound Library & Self Upload
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Koleksi Audio Alarm", color = WetimeColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    OutlinedButton(onClick = onUploadAudio, shape = CircleShape) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = WetimeColors.PinkBright, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Upload + Trim", color = WetimeColors.PinkBright, fontSize = 11.5.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))

                sounds.forEach { snd ->
                    val isDefault = snd.id == settings.defaultAlarmSoundId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isDefault) WetimeColors.PinkGlow.copy(alpha = 0.16f)
                                else Color.White.copy(alpha = 0.06f)
                            )
                            .border(
                                1.dp,
                                if (isDefault) WetimeColors.PinkBright.copy(alpha = 0.6f)
                                else Color.White.copy(alpha = 0.10f),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onUpdateSettings(settings.copy(defaultAlarmSoundId = snd.id)) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = if (isDefault) WetimeColors.PinkBright else WetimeColors.TextSecondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                snd.name,
                                color = WetimeColors.TextPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = if (isDefault) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${String.format("%.1f", snd.durationMs / 1000.0)} dtk" + if (isDefault) " • Default" else "",
                                color = WetimeColors.TextMuted,
                                fontSize = 10.5.sp
                            )
                        }
                        IconButton(onClick = {
                            previewPlayer.playClip(
                                filePath = snd.filePath,
                                playDurationMs = settings.defaultAlarmDurationSec * 1000L,
                                useAlarmStream = settings.useAlarmAudioStream,
                                seekStartMs = if (snd.isBuiltIn || snd.filePath.contains("trim_")) 0L else snd.trimStartMs,
                                loop = true,
                                vibrate = false
                            )
                        }) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Tes", tint = WetimeColors.CyanAccent)
                        }
                        if (!snd.isBuiltIn) {
                            IconButton(onClick = { onDeleteSound(snd.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Hapus", tint = WetimeColors.RoseAlert, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                // Battery Optimization Exemption
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .clickable {
                            try {
                                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                try {
                                    context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                                } catch (_: Exception) {
                                }
                            }
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = if (isBatteryExempt) WetimeColors.MintGood else WetimeColors.AmberWarn)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Izin Background / Baterai", color = WetimeColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (isBatteryExempt) "Aktif — timer aman saat layar terkunci"
                            else "Ketuk agar HP tidak menghentikan timer di background",
                            color = WetimeColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        previewPlayer.stop()
                        onDismiss()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(WetimeColors.PinkGlow, WetimeColors.PurpleAura)))
                ) {
                    Text("Selesai", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    desc: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = WetimeColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            Text(desc, color = WetimeColors.TextMuted, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = WetimeColors.PinkGlow
            )
        )
    }
}
