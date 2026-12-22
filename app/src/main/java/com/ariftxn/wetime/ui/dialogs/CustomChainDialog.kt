package com.ariftxn.wetime.ui.dialogs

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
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
import com.ariftxn.wetime.data.WorkPreset
import com.ariftxn.wetime.data.formatDurationHuman
import com.ariftxn.wetime.ui.theme.LiquidGlassCard
import com.ariftxn.wetime.ui.theme.WetimeColors

@Composable
fun CustomChainDialog(
    presets: List<WorkPreset>,
    initialSelectedIds: List<String>,
    globalAlarmSec: Int,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val selectedOrder = remember {
        mutableStateListOf<String>().apply {
            addAll(initialSelectedIds.filter { id -> presets.any { it.id == id } })
        }
    }
    val byId = presets.associateBy { it.id }
    val totalQuestions = selectedOrder.mapNotNull { byId[it] }.sumOf { it.totalQuestions }
    val totalDurationSec = selectedOrder.mapNotNull { byId[it] }.sumOf { it.totalDurationSec(globalAlarmSec) }.toLong()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassCard(
            cornerRadius = 26.dp,
            padding = PaddingValues(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 650.dp)
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Susun Urutan Custom", color = WetimeColors.TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = WetimeColors.TextSecondary)
                    }
                }

                Text(
                    "Pilih Set Work untuk mode Double / Custom Chain dan atur urutannya.",
                    color = WetimeColors.TextSecondary,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(12.dp))
                Text("Antrean Aktif (${selectedOrder.size})", color = WetimeColors.PinkBright, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))

                if (selectedOrder.isEmpty()) {
                    Text("Belum ada item dipilih. Ketuk tombol + di bawah.", color = WetimeColors.TextMuted, fontSize = 12.sp)
                } else {
                    selectedOrder.forEachIndexed { idx, id ->
                        val p = byId[id] ?: return@forEachIndexed
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(WetimeColors.PurpleAura.copy(alpha = 0.22f))
                                .border(1.dp, WetimeColors.PinkBright.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${idx + 1}.", color = WetimeColors.PinkBright, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(IconCatalog.find(p.iconId).emoji, fontSize = 18.sp)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.name, color = WetimeColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text("${p.totalQuestions} soal", color = WetimeColors.TextSecondary, fontSize = 10.5.sp)
                            }
                            if (idx > 0) {
                                IconButton(
                                    onClick = {
                                        val tmp = selectedOrder[idx - 1]
                                        selectedOrder[idx - 1] = selectedOrder[idx]
                                        selectedOrder[idx] = tmp
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Naik", tint = Color.White)
                                }
                            }
                            if (idx < selectedOrder.lastIndex) {
                                IconButton(
                                    onClick = {
                                        val tmp = selectedOrder[idx + 1]
                                        selectedOrder[idx + 1] = selectedOrder[idx]
                                        selectedOrder[idx] = tmp
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Turun", tint = Color.White)
                                }
                            }
                            IconButton(
                                onClick = { selectedOrder.removeAt(idx) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Hapus", tint = WetimeColors.RoseAlert, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text("Tambah dari Set Work Tersimpan", color = WetimeColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))

                presets.forEach { preset ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .clickable { selectedOrder.add(preset.id) }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(IconCatalog.find(preset.iconId).emoji, fontSize = 18.sp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(preset.name, color = WetimeColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${preset.totalQuestions} soal • ${formatDurationHuman(preset.totalDurationSec(globalAlarmSec).toLong())}",
                                color = WetimeColors.TextMuted,
                                fontSize = 11.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(WetimeColors.PinkGlow.copy(alpha = 0.28f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Tambah", tint = WetimeColors.PinkBright, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    "Total: $totalQuestions soal • Est. ${formatDurationHuman(totalDurationSec)}",
                    color = WetimeColors.CyanAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { onSave(selectedOrder.toList()) },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(WetimeColors.PinkGlow, WetimeColors.PurpleAura)))
                ) {
                    Text("Simpan Urutan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
