package com.ariftxn.wetime.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ariftxn.wetime.data.AlarmSoundItem
import com.ariftxn.wetime.data.IconCatalog
import com.ariftxn.wetime.data.TimeBlock
import com.ariftxn.wetime.data.WorkPreset
import com.ariftxn.wetime.ui.theme.LiquidGlassCard
import com.ariftxn.wetime.ui.theme.WetimeColors
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetWorkDialog(
    initialPreset: WorkPreset?,
    sounds: List<AlarmSoundItem>,
    globalAlarmSec: Int,
    onDismiss: () -> Unit,
    onPickUploadAudio: () -> Unit,
    onSave: (WorkPreset) -> Unit
) {
    var name by remember(initialPreset) { mutableStateOf(initialPreset?.name ?: "") }
    var description by remember(initialPreset) { mutableStateOf(initialPreset?.description ?: "") }
    var selectedIconId by remember(initialPreset) { mutableStateOf(initialPreset?.iconId ?: "timer") }
    var selectedPaletteIdx by remember(initialPreset) {
        val idx = IconCatalog.palettes.indexOfFirst { it.startHex == initialPreset?.accentStartHex }
        mutableIntStateOf(if (idx >= 0) idx else 0)
    }
    var selectedSoundId by remember(initialPreset) {
        mutableStateOf(initialPreset?.alarmSoundId ?: sounds.firstOrNull()?.id ?: "default_chime")
    }
    val blocks = remember(initialPreset) {
        mutableStateListOf<TimeBlock>().apply {
            if (initialPreset != null && initialPreset.blocks.isNotEmpty()) {
                addAll(initialPreset.blocks)
            } else {
                add(TimeBlock(label = "Sesi 1", questionDurationSec = 30, repeatCount = 30))
            }
        }
    }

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
                .heightIn(max = 680.dp)
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialPreset == null) "Set Work Baru" else "Edit Set Work",
                        color = WetimeColors.TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = WetimeColors.TextSecondary)
                    }
                }

                Spacer(Modifier.height(6.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Set Work / Alarm") },
                    placeholder = { Text("mis. Latihan TWK Kilat") },
                    singleLine = true,
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Catatan singkat (opsional)") },
                    singleLine = true,
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(14.dp))
                Text("Pilih Ikon (Bawaan App)", color = WetimeColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconCatalog.icons.forEach { opt ->
                        val isSel = opt.id == selectedIconId
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSel) WetimeColors.PinkGlow.copy(alpha = 0.30f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .border(
                                    width = if (isSel) 1.5.dp else 0.8.dp,
                                    color = if (isSel) WetimeColors.PinkBright else Color.White.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedIconId = opt.id },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(opt.emoji, fontSize = 20.sp)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text("Warna Aura Liquid Glass", color = WetimeColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconCatalog.palettes.forEachIndexed { idx, pal ->
                        val isSel = idx == selectedPaletteIdx
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(listOf(Color(pal.startHex), Color(pal.endHex)))
                                )
                                .border(
                                    width = if (isSel) 2.5.dp else 0.dp,
                                    color = if (isSel) Color.White else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedPaletteIdx = idx }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(pal.label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Suara Alarm", color = WetimeColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    TextButton(onClick = onPickUploadAudio) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = WetimeColors.PinkBright, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Upload Audio", color = WetimeColors.PinkBright, fontSize = 12.sp)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sounds.forEach { snd ->
                        val isSel = snd.id == selectedSoundId
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (isSel) WetimeColors.PurpleAura.copy(alpha = 0.40f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .border(
                                    1.dp,
                                    if (isSel) WetimeColors.PinkBright else Color.White.copy(alpha = 0.14f),
                                    CircleShape
                                )
                                .clickable { selectedSoundId = snd.id }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(snd.name, color = Color.White, fontSize = 11.5.sp)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Blok Waktu Berulang", color = WetimeColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    TextButton(onClick = {
                        blocks.add(
                            TimeBlock(
                                label = "Sesi ${blocks.size + 1}",
                                questionDurationSec = 30,
                                repeatCount = 10
                            )
                        )
                    }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = WetimeColors.CyanAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Tambah Blok", color = WetimeColors.CyanAccent, fontSize = 12.sp)
                    }
                }

                blocks.forEachIndexed { idx, blk ->
                    BlockEditorRow(
                        block = blk,
                        globalAlarmSec = globalAlarmSec,
                        canDelete = blocks.size > 1,
                        onUpdate = { updated -> blocks[idx] = updated },
                        onDelete = { blocks.removeAt(idx) }
                    )
                    Spacer(Modifier.height(8.dp))
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        val pal = IconCatalog.palettes.getOrElse(selectedPaletteIdx) { IconCatalog.palettes.first() }
                        val finalName = name.trim().ifBlank { "Set Work Baru" }
                        val saved = WorkPreset(
                            id = initialPreset?.id ?: UUID.randomUUID().toString(),
                            name = finalName,
                            iconId = selectedIconId,
                            accentStartHex = pal.startHex,
                            accentEndHex = pal.endHex,
                            categoryTag = initialPreset?.categoryTag ?: "CUSTOM",
                            alarmSoundId = selectedSoundId,
                            blocks = blocks.map {
                                it.copy(
                                    label = it.label.ifBlank { finalName },
                                    questionDurationSec = it.questionDurationSec.coerceAtLeast(1),
                                    repeatCount = it.repeatCount.coerceAtLeast(1)
                                )
                            },
                            description = description.trim()
                        )
                        onSave(saved)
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
                    Icon(Icons.Rounded.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Simpan Set Work", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun BlockEditorRow(
    block: TimeBlock,
    globalAlarmSec: Int,
    canDelete: Boolean,
    onUpdate: (TimeBlock) -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(0.8.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = block.label,
                onValueChange = { onUpdate(block.copy(label = it)) },
                label = { Text("Label", fontSize = 11.sp) },
                singleLine = true,
                colors = glassTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
            if (canDelete) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Hapus", tint = WetimeColors.RoseAlert, modifier = Modifier.size(18.dp))
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = block.questionDurationSec.toString(),
                onValueChange = { v ->
                    val n = v.filter { it.isDigit() }.toIntOrNull() ?: 0
                    onUpdate(block.copy(questionDurationSec = n.coerceAtMost(3600)))
                },
                label = { Text("Detik", fontSize = 11.sp) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = glassTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = block.alarmDurationSecOverride?.toString() ?: "",
                onValueChange = { v ->
                    val digits = v.filter { it.isDigit() }
                    val n = if (digits.isBlank()) null else digits.toIntOrNull()?.coerceIn(1, 30)
                    onUpdate(block.copy(alarmDurationSecOverride = n))
                },
                label = { Text("Alarm (${globalAlarmSec}s)", fontSize = 11.sp) },
                placeholder = { Text("$globalAlarmSec") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = glassTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = block.repeatCount.toString(),
                onValueChange = { v ->
                    val n = v.filter { it.isDigit() }.toIntOrNull() ?: 0
                    onUpdate(block.copy(repeatCount = n.coerceAtMost(300)))
                },
                label = { Text("Ulang (×)", fontSize = 11.sp) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = glassTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun glassTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = WetimeColors.PinkBright,
    unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
    focusedTextColor = WetimeColors.TextPrimary,
    unfocusedTextColor = WetimeColors.TextPrimary,
    focusedLabelColor = WetimeColors.PinkBright,
    unfocusedLabelColor = WetimeColors.TextSecondary,
    cursorColor = WetimeColors.PinkGlow,
    focusedPlaceholderColor = WetimeColors.TextMuted,
    unfocusedPlaceholderColor = WetimeColors.TextMuted
)
