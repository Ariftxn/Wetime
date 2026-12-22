package com.ariftxn.wetime.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ariftxn.wetime.data.WetimeStoreData
import com.ariftxn.wetime.data.formatAvgSec
import com.ariftxn.wetime.data.formatDurationHuman
import com.ariftxn.wetime.ui.theme.LiquidGlassCard
import com.ariftxn.wetime.ui.theme.WetimeColors

@Composable
fun StatsScreen(
    store: WetimeStoreData,
    modifier: Modifier = Modifier
) {
    val sessions = store.history
    val totalSessions = sessions.size
    val totalQuestions = sessions.sumOf { it.completedQuestions }
    val totalElapsedSec = sessions.sumOf { it.elapsedMs } / 1000L
    val overallAvgSec = if (totalQuestions > 0) totalElapsedSec.toDouble() / totalQuestions else 0.0
    val refTarget = store.settings.skdAvgTargetSec

    // Subtest averages
    val subtestMap = LinkedHashMap<String, Pair<Int, Long>>() // questions, elapsedMs
    sessions.forEach { rec ->
        rec.subtestBreakdowns.forEach { sb ->
            val prev = subtestMap[sb.name] ?: (0 to 0L)
            subtestMap[sb.name] = (prev.first + sb.completedQuestions) to (prev.second + sb.elapsedMs)
        }
    }

    val displaySubtests = listOf("TWK", "TIU", "TKP").map { label ->
        val pair = subtestMap[label]
        val avg = if (pair != null && pair.first > 0) (pair.second / 1000.0) / pair.first else 0.0
        Triple(label, pair?.first ?: 0, avg)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 104.dp)
    ) {
        Text(
            text = "Statistik SKD",
            color = WetimeColors.TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Pantau rata-rata pengerjaan vs target $refTarget dtk/soal",
            color = WetimeColors.TextSecondary,
            fontSize = 12.5.sp
        )

        Spacer(Modifier.height(16.dp))

        // Summary 2x2 grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatMetricCard(
                icon = Icons.Rounded.Assessment,
                label = "Total Sesi",
                value = "$totalSessions",
                accent = WetimeColors.PinkGlow,
                modifier = Modifier.weight(1f)
            )
            StatMetricCard(
                icon = Icons.Rounded.TrendingUp,
                label = "Soal Selesai",
                value = "$totalQuestions",
                accent = WetimeColors.PurpleAura,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatMetricCard(
                icon = Icons.Rounded.Schedule,
                label = "Total Waktu",
                value = if (totalElapsedSec == 0L) "0 dtk" else formatDurationHuman(totalElapsedSec),
                accent = WetimeColors.CyanAccent,
                modifier = Modifier.weight(1f)
            )
            val paceGood = overallAvgSec > 0 && overallAvgSec <= refTarget
            StatMetricCard(
                icon = Icons.Rounded.Speed,
                label = "Rata-rata / Soal",
                value = formatAvgSec(overallAvgSec),
                accent = if (overallAvgSec == 0.0) WetimeColors.TextSecondary
                    else if (paceGood) WetimeColors.MintGood else WetimeColors.AmberWarn,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(16.dp))

        // Subtest average bar chart (Canvas liquid neon)
        LiquidGlassCard(
            cornerRadius = 22.dp,
            padding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rata-rata per Subtes",
                        color = WetimeColors.TextPrimary,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Garis target: ${refTarget}s",
                        color = WetimeColors.AmberWarn,
                        fontSize = 11.sp
                    )
                }
                Spacer(Modifier.height(14.dp))

                val maxScale = maxOf(
                    refTarget.toDouble() * 1.25,
                    displaySubtests.maxOfOrNull { it.third } ?: 0.0,
                    60.0
                ).toFloat()

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val targetY = h - (refTarget / maxScale) * h

                    // Dashed SKD target reference line
                    drawLine(
                        color = WetimeColors.AmberWarn.copy(alpha = 0.7f),
                        start = Offset(0f, targetY),
                        end = Offset(w, targetY),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )

                    val slotW = w / 3f
                    val barW = slotW * 0.44f
                    val colors = listOf(
                        listOf(Color(0xFF60A5FA), Color(0xFF7C3AED)),
                        listOf(Color(0xFFFF56A8), Color(0xFFA855F7)),
                        listOf(Color(0xFF34D399), Color(0xFF06B6D4))
                    )

                    displaySubtests.forEachIndexed { i, item ->
                        val ratio = (item.third.toFloat() / maxScale).coerceIn(0.03f, 1f)
                        val barH = if (item.third <= 0.0) 8.dp.toPx() else (ratio * h)
                        val left = i * slotW + (slotW - barW) / 2f
                        val top = h - barH

                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.07f),
                            topLeft = Offset(left, 0f),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                        )
                        drawRoundRect(
                            brush = Brush.verticalGradient(colors[i], startY = top, endY = h),
                            topLeft = Offset(left, top),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    displaySubtests.forEach { (label, count, avg) ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(label, color = WetimeColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(formatAvgSec(avg), color = WetimeColors.PinkBright, fontSize = 11.5.sp)
                            Text("$count soal", color = WetimeColors.TextMuted, fontSize = 10.5.sp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Recent 7 sessions trend
        LiquidGlassCard(
            cornerRadius = 22.dp,
            padding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "Tren 7 Sesi Terakhir (dtk/soal)",
                    color = WetimeColors.TextPrimary,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(12.dp))
                val recent = sessions.take(7).reversed()
                if (recent.isEmpty()) {
                    Text(
                        text = "Belum ada data sesi. Selesaikan atau tekan Stop pada timer untuk merekam statistik pertamamu.",
                        color = WetimeColors.TextSecondary,
                        fontSize = 12.5.sp
                    )
                } else {
                    val maxVal = maxOf(recent.maxOf { it.avgSecPerQuestion }, refTarget.toDouble(), 30.0).toFloat()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(128.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        recent.forEachIndexed { idx, rec ->
                            val frac = (rec.avgSecPerQuestion.toFloat() / maxVal).coerceIn(0.08f, 1f)
                            val good = rec.avgSecPerQuestion <= refTarget
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Text(
                                    text = "${rec.avgSecPerQuestion.toInt()}s",
                                    color = WetimeColors.TextSecondary,
                                    fontSize = 10.sp
                                )
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.75f)
                                        .height((frac * 72f).dp)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                if (good) listOf(WetimeColors.PinkGlow, WetimeColors.PurpleAura)
                                                else listOf(WetimeColors.AmberWarn, WetimeColors.RoseAlert)
                                            )
                                        )
                                )
                                Spacer(Modifier.height(4.dp))
                                Text("#${idx + 1}", color = WetimeColors.TextMuted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // SKD Reference Card
        LiquidGlassCard(
            cornerRadius = 22.dp,
            tintColor = WetimeColors.CyanAccent,
            padding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Panduan Durasi & Pembagian SKD",
                    color = WetimeColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Total ${store.settings.skdTotalQuestionsRef} soal • ${store.settings.skdCompleteTargetMinutes} menit • Rata-rata ±${store.settings.skdAvgTargetSec} dtk/soal",
                    color = WetimeColors.PinkBright,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                AllocationRow("TWK", "30 soal", "Contoh alokasi ±15–20 menit")
                AllocationRow("TIU", "35 soal", "Contoh alokasi ±45–50 menit")
                AllocationRow("TKP", "45 soal", "Contoh alokasi ±30–35 menit")
            }
        }
    }
}

@Composable
private fun StatMetricCard(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        tintColor = accent,
        padding = PaddingValues(14.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                color = WetimeColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = label,
                color = WetimeColors.TextSecondary,
                fontSize = 11.5.sp
            )
        }
    }
}

@Composable
private fun AllocationRow(name: String, count: String, alloc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(name, color = WetimeColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            Spacer(Modifier.width(8.dp))
            Text(count, color = WetimeColors.CyanAccent, fontSize = 11.5.sp)
        }
        Text(alloc, color = WetimeColors.TextSecondary, fontSize = 11.5.sp)
    }
}
