package com.ariftxn.wetime.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ariftxn.wetime.data.IconCatalog
import com.ariftxn.wetime.data.RunMode
import com.ariftxn.wetime.data.SkdSessionRecord
import com.ariftxn.wetime.data.WetimeStoreData
import com.ariftxn.wetime.data.formatAvgSec
import com.ariftxn.wetime.data.formatDurationHuman
import com.ariftxn.wetime.ui.theme.LiquidGlassCard
import com.ariftxn.wetime.ui.theme.WetimeColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    store: WetimeStoreData,
    onOpenDetail: (SkdSessionRecord) -> Unit,
    onDeleteSession: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var filterMode by remember { mutableStateOf<RunMode?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }

    val filtered = remember(store.history, filterMode) {
        if (filterMode == null) store.history
        else store.history.filter { it.runMode == filterMode }
    }
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Riwayat Sesi",
                    color = WetimeColors.TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${filtered.size} evaluasi tersimpan lokal",
                    color = WetimeColors.TextSecondary,
                    fontSize = 12.5.sp
                )
            }
            if (store.history.isNotEmpty()) {
                TextButton(onClick = { showClearDialog = true }) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = WetimeColors.RoseAlert, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Bersihkan", color = WetimeColors.RoseAlert, fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChipGlass("Semua", filterMode == null) { filterMode = null }
            RunMode.entries.forEach { mode ->
                FilterChipGlass(mode.label, filterMode == mode) { filterMode = mode }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Rounded.History,
                        contentDescription = null,
                        tint = WetimeColors.TextMuted,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Belum ada riwayat sesi", color = WetimeColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Setiap sesi yang selesai atau di-Stop akan otomatis dievaluasi dan dicatat di sini.",
                        color = WetimeColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 110.dp)
            ) {
                items(filtered, key = { it.id }) { rec ->
                    val icon = IconCatalog.find(rec.iconId)
                    val remSec = rec.remainingMs / 1000L
                    val isUnderTime = remSec >= 0L

                    LiquidGlassCard(
                        cornerRadius = 20.dp,
                        tintColor = if (isUnderTime) WetimeColors.PurpleAura else WetimeColors.RoseAlert,
                        padding = PaddingValues(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenDetail(rec) }
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    WetimeColors.PinkGlow.copy(alpha = 0.30f),
                                                    WetimeColors.PurpleAura.copy(alpha = 0.30f)
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(icon.emoji, fontSize = 22.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rec.title,
                                        color = WetimeColors.TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${rec.runMode.label} • ${dateFmt.format(Date(rec.timestampMs))}",
                                        color = WetimeColors.TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            if (rec.wasCompletedAll) WetimeColors.MintGood.copy(alpha = 0.2f)
                                            else WetimeColors.AmberWarn.copy(alpha = 0.2f)
                                        )
                                        .padding(horizontal = 9.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = if (rec.wasCompletedAll) "Tuntas" else "Stop",
                                        color = if (rec.wasCompletedAll) WetimeColors.MintGood else WetimeColors.AmberWarn,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                HistoryMiniStat("Soal", "${rec.completedQuestions}/${rec.totalTargetQuestions}", WetimeColors.TextPrimary)
                                HistoryMiniStat("Durasi", formatDurationHuman(rec.elapsedMs / 1000L), WetimeColors.CyanAccent)
                                HistoryMiniStat(
                                    if (isUnderTime) "Sisa" else "Lebih",
                                    formatDurationHuman(remSec),
                                    if (isUnderTime) WetimeColors.MintGood else WetimeColors.RoseAlert
                                )
                                HistoryMiniStat("Rata-rata", formatAvgSec(rec.avgSecPerQuestion), WetimeColors.PinkBright)
                            }

                            if (rec.note.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Catatan: ${rec.note}",
                                    color = WetimeColors.TextSecondary,
                                    fontSize = 11.5.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { onDeleteSession(rec.id) }) {
                                    Text("Hapus", color = WetimeColors.TextMuted, fontSize = 11.5.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = Color(0xFF1A1230),
            title = { Text("Hapus Semua Riwayat?", color = WetimeColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Tindakan ini akan menghapus seluruh data riwayat & statistik latihan.", color = WetimeColors.TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onClearAll()
                    showClearDialog = false
                }) {
                    Text("Hapus Semua", color = WetimeColors.RoseAlert, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Batal", color = WetimeColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun FilterChipGlass(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (selected) Brush.horizontalGradient(listOf(WetimeColors.PinkGlow, WetimeColors.PurpleAura))
                else Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.06f)))
            )
            .border(
                1.dp,
                if (selected) Color.White.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.12f),
                CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else WetimeColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun HistoryMiniStat(label: String, value: String, color: Color) {
    Column {
        Text(label, color = WetimeColors.TextMuted, fontSize = 10.sp)
        Text(value, color = color, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
    }
}
