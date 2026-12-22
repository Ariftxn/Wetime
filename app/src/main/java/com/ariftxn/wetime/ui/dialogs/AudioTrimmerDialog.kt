package com.ariftxn.wetime.ui.dialogs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ariftxn.wetime.audio.AlarmAudioPlayer
import com.ariftxn.wetime.audio.ImportedAudioInfo
import com.ariftxn.wetime.ui.theme.LiquidGlassCard
import com.ariftxn.wetime.ui.theme.WetimeColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioTrimmerDialog(
    info: ImportedAudioInfo,
    targetAlarmSec: Int,
    useAlarmStream: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onCommit: (displayName: String, startMs: Long, endMs: Long, setAsDefault: Boolean) -> Unit
) {
    val context = LocalContext.current
    val previewPlayer = remember { AlarmAudioPlayer(context) }
    DisposableEffect(Unit) {
        onDispose { previewPlayer.stop() }
    }

    val totalSec = (info.durationMs / 1000f).coerceAtLeast(1.0f)
    val initialEnd = minOf(totalSec, targetAlarmSec.toFloat().coerceAtLeast(0.5f))

    var displayName by remember { mutableStateOf(info.displayName) }
    var range by remember { mutableStateOf(0f..initialEnd) }
    var isPreviewPlaying by remember { mutableStateOf(false) }
    var setAsDefault by remember { mutableStateOf(true) }

    val startMs = (range.start * 1000f).toLong().coerceAtLeast(0L)
    val endMs = (range.endInclusive * 1000f).toLong().coerceAtLeast(startMs + 250L)
    val cutLenSec = (endMs - startMs) / 1000.0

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
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ContentCut, contentDescription = null, tint = WetimeColors.PinkBright)
                        Spacer(Modifier.width(8.dp))
                        Text("Potong Audio Alarm", color = WetimeColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = {
                        previewPlayer.stop()
                        onDismiss()
                    }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = WetimeColors.TextSecondary)
                    }
                }

                Text(
                    text = "File disalin aman ke internal Wetime. Geser range untuk memilih potongan terbaik.",
                    color = WetimeColors.TextSecondary,
                    fontSize = 11.5.sp
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Nama Alarm") },
                    singleLine = true,
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(14.dp))

                // Waveform visualizer with highlighted selection window
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0E081D))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    val startFrac = (range.start / totalSec).coerceIn(0f, 1f)
                    val endFrac = (range.endInclusive / totalSec).coerceIn(0f, 1f)
                    Canvas(modifier = Modifier.fillMaxWidth().height(62.dp)) {
                        val w = size.width
                        val h = size.height
                        val peaks = info.waveform
                        val step = w / peaks.size.coerceAtLeast(1)
                        val barW = (step * 0.62f).coerceAtLeast(2f)

                        // Selection glow box
                        drawRoundRect(
                            color = WetimeColors.PinkGlow.copy(alpha = 0.16f),
                            topLeft = Offset(startFrac * w, 0f),
                            size = Size(((endFrac - startFrac) * w).coerceAtLeast(4f), h),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )

                        peaks.forEachIndexed { idx, amp ->
                            val frac = idx.toFloat() / peaks.size.coerceAtLeast(1).toFloat()
                            val inSelection = frac in startFrac..endFrac
                            val barH = (amp * h).coerceAtLeast(5f)
                            drawRoundRect(
                                brush = if (inSelection) {
                                    Brush.verticalGradient(listOf(WetimeColors.PinkBright, WetimeColors.PurpleAura))
                                } else {
                                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.10f)))
                                },
                                topLeft = Offset(idx * step + (step - barW) / 2f, (h - barH) / 2f),
                                size = Size(barW, barH),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                RangeSlider(
                    value = range,
                    onValueChange = { next ->
                        val minSpan = 0.25f
                        val clampedStart = next.start.coerceIn(0f, (totalSec - minSpan).coerceAtLeast(0f))
                        val clampedEnd = next.endInclusive.coerceIn(clampedStart + minSpan, totalSec)
                        range = clampedStart..clampedEnd
                    },
                    valueRange = 0f..totalSec,
                    colors = SliderDefaults.colors(
                        thumbColor = WetimeColors.PinkBright,
                        activeTrackColor = WetimeColors.PinkGlow,
                        inactiveTrackColor = Color.White.copy(alpha = 0.18f)
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Mulai: ${String.format("%.2f", startMs / 1000.0)}s",
                        color = WetimeColors.TextSecondary,
                        fontSize = 11.5.sp
                    )
                    Text(
                        "Durasi: ${String.format("%.2f", cutLenSec)}s",
                        color = WetimeColors.PinkBright,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Akhir: ${String.format("%.2f", endMs / 1000.0)}s",
                        color = WetimeColors.TextSecondary,
                        fontSize = 11.5.sp
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val newEnd = minOf(totalSec, range.start + targetAlarmSec.toFloat())
                            val adjustedStart = if (newEnd - range.start < 0.3f) {
                                (totalSec - targetAlarmSec.toFloat()).coerceAtLeast(0f)
                            } else range.start
                            range = adjustedStart..minOf(totalSec, adjustedStart + targetAlarmSec.toFloat())
                        },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Pas-kan ${targetAlarmSec}s", color = WetimeColors.CyanAccent, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            if (isPreviewPlaying) {
                                previewPlayer.stop()
                                isPreviewPlaying = false
                            } else {
                                isPreviewPlaying = true
                                previewPlayer.playClip(
                                    filePath = info.copiedFilePath,
                                    playDurationMs = (endMs - startMs).coerceIn(250L, 15_000L),
                                    useAlarmStream = useAlarmStream,
                                    seekStartMs = startMs,
                                    loop = false,
                                    vibrate = false
                                )
                            }
                        },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            if (isPreviewPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = WetimeColors.PinkBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (isPreviewPlaying) "Stop" else "Preview", color = Color.White, fontSize = 12.sp)
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = setAsDefault,
                        onCheckedChange = { setAsDefault = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = WetimeColors.PinkGlow,
                            uncheckedColor = WetimeColors.TextSecondary
                        )
                    )
                    Text("Jadikan suara alarm default", color = WetimeColors.TextSecondary, fontSize = 12.sp)
                }

                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        previewPlayer.stop()
                        onCommit(displayName.trim(), startMs, endMs, setAsDefault)
                    },
                    enabled = !isBusy,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(WetimeColors.PinkGlow, WetimeColors.PurpleAura)))
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Memotong...", color = Color.White, fontWeight = FontWeight.Bold)
                    } else {
                        Text("Potong & Simpan ke Internal", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                    }
                }
            }
        }
    }
}
