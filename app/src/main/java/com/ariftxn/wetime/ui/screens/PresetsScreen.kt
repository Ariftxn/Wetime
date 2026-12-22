package com.ariftxn.wetime.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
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
import com.ariftxn.wetime.data.WetimeStoreData
import com.ariftxn.wetime.data.WorkPreset
import com.ariftxn.wetime.data.formatDurationHuman
import com.ariftxn.wetime.ui.theme.LiquidGlassCard
import com.ariftxn.wetime.ui.theme.LiquidGlassIconButton
import com.ariftxn.wetime.ui.theme.WetimeColors

@Composable
fun PresetsScreen(
    store: WetimeStoreData,
    onBack: () -> Unit,
    onCreateNew: () -> Unit,
    onEdit: (WorkPreset) -> Unit,
    onDuplicate: (WorkPreset) -> Unit,
    onDelete: (String) -> Unit,
    onRunPreset: (WorkPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDelete by remember { mutableStateOf<WorkPreset?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kembali",
                onClick = onBack
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Semua Set Work",
                    color = WetimeColors.TextPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${store.presets.size} preset tersimpan • Kelola ikon & alarm",
                    color = WetimeColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
            LiquidGlassIconButton(
                icon = Icons.Rounded.Add,
                contentDescription = "Tambah Set Work",
                tint = WetimeColors.PinkBright,
                onClick = onCreateNew
            )
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 110.dp)
        ) {
            items(store.presets, key = { it.id }) { preset ->
                val soundName = store.sounds.find { it.id == preset.alarmSoundId }?.name ?: "Default Chime"
                val totalSec = preset.totalDurationSec(store.settings.defaultAlarmDurationSec).toLong()
                val icon = IconCatalog.find(preset.iconId)

                LiquidGlassCard(
                    cornerRadius = 22.dp,
                    tintColor = Color(preset.accentStartHex),
                    padding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(preset.accentStartHex).copy(alpha = 0.45f),
                                                Color(preset.accentEndHex).copy(alpha = 0.45f)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(icon.emoji, fontSize = 26.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.name,
                                    color = WetimeColors.TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${preset.totalQuestions} soal • Est. ${formatDurationHuman(totalSec)}",
                                    color = WetimeColors.TextSecondary,
                                    fontSize = 12.sp
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = WetimeColors.PinkBright,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = soundName,
                                        color = WetimeColors.TextMuted,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            LiquidGlassIconButton(
                                icon = Icons.Rounded.PlayArrow,
                                contentDescription = "Jalankan",
                                size = 40.dp,
                                tint = WetimeColors.PinkBright,
                                onClick = { onRunPreset(preset) }
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        // Block badges
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            preset.blocks.forEach { blk ->
                                val alarmSec = blk.effectiveAlarmSec(store.settings.defaultAlarmDurationSec)
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${blk.label}: ${blk.questionDurationSec} dtk + alarm ${alarmSec} dtk × ${blk.repeatCount} soal",
                                        color = WetimeColors.TextPrimary,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }

                        if (preset.description.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = preset.description,
                                color = WetimeColors.TextMuted,
                                fontSize = 11.5.sp
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { onEdit(preset) }) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = WetimeColors.CyanAccent)
                                Spacer(Modifier.width(4.dp))
                                Text("Edit", color = WetimeColors.CyanAccent, fontSize = 12.sp)
                            }
                            TextButton(onClick = { onDuplicate(preset) }) {
                                Icon(Icons.Rounded.FileCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = WetimeColors.TextSecondary)
                                Spacer(Modifier.width(4.dp))
                                Text("Duplikat", color = WetimeColors.TextSecondary, fontSize = 12.sp)
                            }
                            TextButton(onClick = { pendingDelete = preset }) {
                                Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = WetimeColors.RoseAlert)
                                Spacer(Modifier.width(4.dp))
                                Text("Hapus", color = WetimeColors.RoseAlert, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = Color(0xFF1A1230),
            title = { Text("Hapus Preset?", color = WetimeColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Preset \"${target.name}\" akan dihapus dari daftar Set Work.", color = WetimeColors.TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(target.id)
                    pendingDelete = null
                }) {
                    Text("Hapus", color = WetimeColors.RoseAlert, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Batal", color = WetimeColors.TextSecondary)
                }
            }
        )
    }
}
