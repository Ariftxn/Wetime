package com.ariftxn.wetime.ui.dialogs

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ariftxn.wetime.data.IconCatalog
import com.ariftxn.wetime.data.SkdSessionRecord
import com.ariftxn.wetime.data.formatAvgSec
import com.ariftxn.wetime.data.formatDurationHuman
import com.ariftxn.wetime.ui.theme.LiquidGlassCard
import com.ariftxn.wetime.ui.theme.WetimeColors

@Composable
fun EvaluationDialog(
    record: SkdSessionRecord,
    onSaveNote: (sessionId: String, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var note by remember(record.id) { mutableStateOf(record.note) }
    val remSec = record.remainingMs / 1000L
    val isUnderTime = remSec >= 0L
    val paceGood = record.avgSecPerQuestion <= record.benchmarkAvgSec
    val icon = IconCatalog.find(record.iconId)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassCard(
            cornerRadius = 28.dp,
            tintColor = if (record.wasCompletedAll) WetimeColors.PinkGlow else WetimeColors.PurpleAura,
            padding = PaddingValues(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 680.dp)
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (record.wasCompletedAll) Icons.Rounded.EmojiEvents else Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (record.wasCompletedAll) WetimeColors.AmberWarn else WetimeColors.PinkBright,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Evaluasi Sesi SKD",
                            color = WetimeColors.TextPrimary,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = WetimeColors.TextSecondary)
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Title badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(icon.emoji, fontSize = 30.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(record.title, color = WetimeColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "Mode ${record.runMode.label} • ${if (record.wasCompletedAll) "Selesai penuh" else "Dihentikan (Stop)"}",
                            color = WetimeColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // 2x2 KPI metrics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EvalKpiBox(
                        label = "Soal Selesai",
                        value = "${record.completedQuestions} / ${record.totalTargetQuestions}",
                        accent = WetimeColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    EvalKpiBox(
                        label = "Waktu Terpakai",
                        value = formatDurationHuman(record.elapsedMs / 1000L),
                        accent = WetimeColors.CyanAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EvalKpiBox(
                        label = if (isUnderTime) "Sisa Waktu" else "Lewat Waktu",
                        value = formatDurationHuman(remSec),
                        accent = if (isUnderTime) WetimeColors.MintGood else WetimeColors.RoseAlert,
                        modifier = Modifier.weight(1f)
                    )
                    EvalKpiBox(
                        label = "Rata-rata / Soal",
                        value = formatAvgSec(record.avgSecPerQuestion),
                        accent = if (paceGood) WetimeColors.MintGood else WetimeColors.AmberWarn,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Feedback banner vs SKD 54s/soal
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (paceGood) WetimeColors.MintGood.copy(alpha = 0.14f)
                            else WetimeColors.AmberWarn.copy(alpha = 0.15f)
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (paceGood) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = if (paceGood) WetimeColors.MintGood else WetimeColors.AmberWarn,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (paceGood) {
                            "Tempo sangat ideal! Rata-rata ${formatAvgSec(record.avgSecPerQuestion)} berada di bawah benchmark SKD (${record.benchmarkAvgSec} dtk/soal)."
                        } else {
                            "Perlu sedikit dipercepat: rata-rata ${formatAvgSec(record.avgSecPerQuestion)} melebihi benchmark SKD (${record.benchmarkAvgSec} dtk/soal)."
                        },
                        color = WetimeColors.TextPrimary,
                        fontSize = 12.sp
                    )
                }

                if (record.subtestBreakdowns.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "Rincian per Subtes",
                        color = WetimeColors.TextPrimary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    record.subtestBreakdowns.forEach { sb ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(sb.name, color = WetimeColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(
                                    "${sb.completedQuestions}/${sb.targetQuestions} soal • ${formatDurationHuman(sb.elapsedMs / 1000L)}",
                                    color = WetimeColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                text = formatAvgSec(sb.avgSecPerQuestion),
                                color = WetimeColors.PinkBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Catatan evaluasi / skor tryout (opsional)") },
                    placeholder = { Text("mis. TWK 95, TIU 120, TKP 185") },
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                Spacer(Modifier.height(6.dp))
                Text(
                    "✓ Otomatis tersimpan ke tab Statistik & Riwayat",
                    color = WetimeColors.MintGood,
                    fontSize = 11.5.sp
                )

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (note.trim() != record.note) {
                            onSaveNote(record.id, note.trim())
                        }
                        onDismiss()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(WetimeColors.PinkGlow, WetimeColors.PurpleAura)))
                ) {
                    Text("Simpan & Tutup", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun EvalKpiBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(12.dp)
    ) {
        Text(label, color = WetimeColors.TextSecondary, fontSize = 11.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = accent, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}
