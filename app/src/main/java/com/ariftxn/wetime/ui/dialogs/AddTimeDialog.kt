package com.ariftxn.wetime.ui.dialogs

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAlarm
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.input.KeyboardType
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
fun AddTimeDialog(
    presets: List<WorkPreset>,
    initialTargetPresetId: String,
    globalAlarmSec: Int,
    onDismiss: () -> Unit,
    onApply: (
        targetPresetId: String,
        label: String,
        questionSec: Int,
        alarmOverrideSec: Int?,
        repeatCount: Int,
        replacePrimaryBlock: Boolean
    ) -> Unit
) {
    var selectedPresetId by remember {
        mutableStateOf(
            presets.find { it.id == initialTargetPresetId }?.id ?: presets.firstOrNull()?.id ?: ""
        )
    }
    val selectedPreset = presets.find { it.id == selectedPresetId } ?: presets.firstOrNull()
    var blockLabel by remember(selectedPresetId) { mutableStateOf(selectedPreset?.name ?: "TWK") }
    var questionSecText by remember { mutableStateOf("30") }
    var alarmSecText by remember { mutableStateOf("") }
    var repeatText by remember { mutableStateOf("30") }
    var replacePrimary by remember { mutableStateOf(false) }

    val qSec = questionSecText.toIntOrNull()?.coerceIn(1, 3600) ?: 30
    val aOverride = alarmSecText.toIntOrNull()?.coerceIn(1, 30)
    val effectiveAlarm = aOverride ?: globalAlarmSec
    val rep = repeatText.toIntOrNull()?.coerceIn(1, 300) ?: 30
    val totalSec = (qSec + effectiveAlarm).toLong() * rep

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
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tambah / Atur Waktu",
                        color = WetimeColors.TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = WetimeColors.TextSecondary)
                    }
                }

                Text(
                    text = "Setel pola berulang seperti 30+1 sebanyak 30 kali ke Set Work pilihan.",
                    color = WetimeColors.TextSecondary,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(12.dp))
                Text("Pilih Set Work Tujuan", color = WetimeColors.TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { preset ->
                        val isSel = preset.id == selectedPresetId
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (isSel) WetimeColors.PinkGlow.copy(alpha = 0.35f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .border(
                                    1.dp,
                                    if (isSel) WetimeColors.PinkBright else Color.White.copy(alpha = 0.14f),
                                    CircleShape
                                )
                                .clickable { selectedPresetId = preset.id }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "${IconCatalog.find(preset.iconId).emoji} ${preset.name}",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("Pola Cepat SKD", color = WetimeColors.TextSecondary, fontSize = 11.5.sp)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        Triple("TWK", "30", "30"),
                        Triple("TIU", "45", "35"),
                        Triple("TKP", "35", "45"),
                        Triple("TIU 80s", "80", "35")
                    ).forEach { (lbl, sec, r) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.09f))
                                .clickable {
                                    questionSecText = sec
                                    repeatText = r
                                    blockLabel = lbl.substringBefore(" ")
                                }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${sec}×$r", color = WetimeColors.PinkBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = blockLabel,
                    onValueChange = { blockLabel = it },
                    label = { Text("Label Blok (mis. TWK / TIU / TKP)") },
                    singleLine = true,
                    colors = glassTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = questionSecText,
                        onValueChange = { questionSecText = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("Detik") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = glassTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = alarmSecText,
                        onValueChange = { alarmSecText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Alarm (${globalAlarmSec}s)") },
                        placeholder = { Text("$globalAlarmSec") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = glassTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = repeatText,
                        onValueChange = { repeatText = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Ulang (×)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = glassTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Timpa blok utama", color = WetimeColors.TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (replacePrimary) "Mengganti blok pertama preset ini" else "Menambahkan blok baru ke urutan",
                            color = WetimeColors.TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = replacePrimary,
                        onCheckedChange = { replacePrimary = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = WetimeColors.PinkGlow
                        )
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Ringkasan: ${qSec}s + alarm ${effectiveAlarm}s × $rep soal = ${formatDurationHuman(totalSec)}",
                    color = WetimeColors.CyanAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (selectedPresetId.isNotBlank()) {
                            onApply(selectedPresetId, blockLabel.trim(), qSec, aOverride, rep, replacePrimary)
                        }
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
                    Icon(Icons.Rounded.AddAlarm, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (replacePrimary) "Terapkan ke Preset" else "Tambahkan Blok Waktu",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    )
                }
            }
        }
    }
}
