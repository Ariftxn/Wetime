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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAlarm
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.ariftxn.wetime.data.TimerPhase
import com.ariftxn.wetime.data.WetimeStoreData
import com.ariftxn.wetime.data.WorkPreset
import com.ariftxn.wetime.data.formatClock
import com.ariftxn.wetime.service.ActiveTimerState
import com.ariftxn.wetime.ui.theme.HeaderAppBadge
import com.ariftxn.wetime.ui.theme.LiquidGlassActionCircle
import com.ariftxn.wetime.ui.theme.LiquidGlassCard
import com.ariftxn.wetime.ui.theme.LiquidGlassIconButton
import com.ariftxn.wetime.ui.theme.LiquidGlassPrimaryPillButton
import com.ariftxn.wetime.ui.theme.LiquidGlassTimerRing
import com.ariftxn.wetime.ui.theme.WetimeColors
import kotlin.math.ceil

@Composable
fun HomeScreen(
    store: WetimeStoreData,
    timerState: ActiveTimerState,
    selectedPresets: List<WorkPreset>,
    planTitle: String,
    planTotalQuestions: Int,
    planTargetDurationMs: Long,
    onStartOrStop: () -> Unit,
    onReset: () -> Unit,
    onOpenSetWork: () -> Unit,
    onOpenAddTime: () -> Unit,
    onOpenPresets: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenInfo: () -> Unit,
    onSelectRunMode: (RunMode) -> Unit,
    onSelectDoubleCombo: (String, String) -> Unit,
    onOpenCustomChain: () -> Unit,
    onSelectQuickPreset: (String) -> Unit,
    onSelectCompleteQuick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val alarmDefault = store.settings.defaultAlarmDurationSec

    // Compute idle preview values
    val firstPreset = selectedPresets.firstOrNull()
    val firstBlock = firstPreset?.blocks?.firstOrNull()
    val idleSeconds = (firstBlock?.questionDurationSec ?: 30).toLong()
    val idleAlarmSec = firstBlock?.effectiveAlarmSec(alarmDefault) ?: alarmDefault

    val displayTime: String
    val statusBadge: String
    val subtitleInfo: String
    val displayEmoji: String
    val ringProgress: Float

    when (timerState.phase) {
        TimerPhase.COUNTDOWN -> {
            displayTime = "${timerState.countdownNumber}"
            statusBadge = "BERSIAP • ABA-ABA"
            subtitleInfo = "${timerState.sessionTitle} • Mulai segera"
            displayEmoji = IconCatalog.find(timerState.activeIconId).emoji
            ringProgress = timerState.progressFraction
        }

        TimerPhase.RUNNING_QUESTION -> {
            val sec = ceil(timerState.phaseRemainingMs / 1000.0).toLong()
            displayTime = formatClock(sec)
            statusBadge = "SOAL ${timerState.currentQuestionIndex} / ${timerState.currentBlockTotalQuestions}"
            val remTotalSec = timerState.remainingSessionMs / 1000L
            subtitleInfo = "${timerState.currentBlockLabel} • Sisa ${formatClock(remTotalSec)}"
            displayEmoji = IconCatalog.find(timerState.activeIconId).emoji
            ringProgress = timerState.progressFraction
        }

        TimerPhase.ALARM_RINGING -> {
            val sec = ceil(timerState.phaseRemainingMs / 1000.0).toLong()
            displayTime = formatClock(sec)
            statusBadge = "ALARM! • LANJUT"
            subtitleInfo = "${timerState.globalCompletedQuestions}/${timerState.globalTotalQuestions} selesai • Reset otomatis"
            displayEmoji = "🔔"
            ringProgress = timerState.progressFraction
        }

        else -> {
            displayTime = formatClock(idleSeconds)
            statusBadge = if (store.lastRunMode == RunMode.COMPLETE) {
                "SKD • $planTotalQuestions SOAL"
            } else {
                "${idleSeconds}s + ${idleAlarmSec}s × ${firstBlock?.repeatCount ?: 30}"
            }
            val estMin = planTargetDurationMs / 60_000L
            subtitleInfo = "$planTitle • Est. ${estMin} mnt"
            displayEmoji = if (store.lastRunMode == RunMode.COMPLETE) "🏆"
                else IconCatalog.find(firstPreset?.iconId ?: "timer").emoji
            ringProgress = 0.78f
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header (matching screenshot layout)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeaderAppBadge()
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Wetime",
                    color = WetimeColors.TextPrimary,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Atur waktu, lakukan lebih fokus",
                    color = WetimeColors.TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            LiquidGlassIconButton(
                icon = Icons.Rounded.Settings,
                contentDescription = "Settings",
                onClick = onOpenSettings
            )
            Spacer(Modifier.width(10.dp))
            LiquidGlassIconButton(
                icon = Icons.Rounded.Info,
                contentDescription = "Info SKD",
                onClick = onOpenInfo
            )
        }

        Spacer(Modifier.height(14.dp))

        // Flexible Mode Bar (Single / Double / Complete / Custom)
        LiquidGlassCard(
            cornerRadius = 18.dp,
            padding = PaddingValues(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                RunMode.entries.forEach { mode ->
                    val selected = mode == store.lastRunMode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) {
                                    Brush.horizontalGradient(
                                        listOf(WetimeColors.PinkGlow, WetimeColors.PurpleAura)
                                    )
                                } else {
                                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .clickable(enabled = !timerState.isActive) {
                                onSelectRunMode(mode)
                                if (mode == RunMode.CUSTOM) onOpenCustomChain()
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            color = if (selected) Color.White else WetimeColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Contextual combo strip when Double or Custom is active
        if (!timerState.isActive && store.lastRunMode == RunMode.DOUBLE) {
            Spacer(Modifier.height(8.dp))
            val twkId = store.presets.find { it.categoryTag == "TWK" }?.id ?: store.presets.firstOrNull()?.id ?: ""
            val tiuId = store.presets.find { it.categoryTag == "TIU" }?.id ?: store.presets.getOrNull(1)?.id ?: twkId
            val tkpId = store.presets.find { it.categoryTag == "TKP" }?.id ?: store.presets.getOrNull(2)?.id ?: tiuId
            val combos = listOf(
                Triple("TWK + TIU", twkId, tiuId),
                Triple("TWK + TKP", twkId, tkpId),
                Triple("TIU + TKP", tiuId, tkpId)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                combos.forEach { (label, a, b) ->
                    val isComboActive = store.selectedDoublePresetIds == listOf(a, b)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (isComboActive) WetimeColors.PinkGlow.copy(alpha = 0.28f)
                                else Color.White.copy(alpha = 0.08f)
                            )
                            .border(
                                1.dp,
                                if (isComboActive) WetimeColors.PinkBright.copy(alpha = 0.7f)
                                else Color.White.copy(alpha = 0.14f),
                                CircleShape
                            )
                            .clickable { onSelectDoubleCombo(a, b) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(label, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                        .clickable(onClick = onOpenCustomChain)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = WetimeColors.PinkBright, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pilih Bebas", color = WetimeColors.PinkBright, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else if (!timerState.isActive && store.lastRunMode == RunMode.CUSTOM) {
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(WetimeColors.PurpleAura.copy(alpha = 0.25f))
                    .border(1.dp, WetimeColors.PinkBright.copy(alpha = 0.55f), CircleShape)
                    .clickable(onClick = onOpenCustomChain)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Atur Urutan: ${selectedPresets.joinToString(" → ") { it.name }}",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else if (!timerState.isActive && store.lastRunMode == RunMode.COMPLETE) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "TWK (30) → TIU (35) → TKP (45) • Target SKD ${store.settings.skdCompleteTargetMinutes} mnt (~${store.settings.skdAvgTargetSec} dtk/soal)",
                color = WetimeColors.TextSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.height(8.dp))

        // Central Liquid Glass Aura Ring
        LiquidGlassTimerRing(
            progress = ringProgress,
            timeText = displayTime,
            statusLabel = statusBadge,
            subtitleText = subtitleInfo,
            phase = timerState.phase,
            iconEmoji = displayEmoji
        )

        Spacer(Modifier.height(10.dp))

        // Main Mulai / Stop Pill Button ONLY
        LiquidGlassPrimaryPillButton(
            isRunning = timerState.isActive,
            onClick = onStartOrStop
        )

        Spacer(Modifier.height(18.dp))

        // Clean circular glass actions matching user spec: Set Work, Tambah Waktu, Reset
        Row(
            modifier = Modifier.fillMaxWidth(0.92f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassActionCircle(
                icon = Icons.Rounded.BookmarkAdd,
                label = "Set Work",
                enabled = !timerState.isActive,
                accent = WetimeColors.PinkBright,
                onClick = onOpenSetWork
            )
            LiquidGlassActionCircle(
                icon = Icons.Rounded.AddAlarm,
                label = "Tambah Waktu",
                enabled = !timerState.isActive,
                accent = Color.White,
                onClick = onOpenAddTime
            )
            LiquidGlassActionCircle(
                icon = Icons.Rounded.Refresh,
                label = "Reset",
                enabled = !timerState.isActive,
                accent = WetimeColors.TextPrimary,
                onClick = onReset
            )
        }

        Spacer(Modifier.height(22.dp))

        // Preset Cepat Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = WetimeColors.PinkGlow,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "Preset Cepat",
                    color = WetimeColors.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenPresets)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Lihat Semua",
                    color = Color(0xFFD57BFF),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFFD57BFF),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // 4 Quick Preset Cards (TWK, TIU, TKP, SKD Full)
        val twk = store.presets.find { it.categoryTag == "TWK" } ?: store.presets.getOrNull(0)
        val tiu = store.presets.find { it.categoryTag == "TIU" } ?: store.presets.getOrNull(1)
        val tkp = store.presets.find { it.categoryTag == "TKP" } ?: store.presets.getOrNull(2)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            listOfNotNull(twk, tiu, tkp).forEach { preset ->
                val isSelected = store.lastRunMode == RunMode.SINGLE && store.selectedSinglePresetId == preset.id
                QuickPresetGlassCard(
                    emoji = IconCatalog.find(preset.iconId).emoji,
                    title = preset.name,
                    subText = "${preset.primaryQuestionSec}s×${preset.totalQuestions}",
                    tint = Color(preset.accentStartHex),
                    selected = isSelected,
                    modifier = Modifier.weight(1f),
                    onClick = { if (!timerState.isActive) onSelectQuickPreset(preset.id) }
                )
            }
            val completeSelected = store.lastRunMode == RunMode.COMPLETE
            QuickPresetGlassCard(
                emoji = "🏆",
                title = "SKD Full",
                subText = "110 Soal",
                tint = Color(0xFFFBBF24),
                selected = completeSelected,
                modifier = Modifier.weight(1f),
                onClick = { if (!timerState.isActive) onSelectCompleteQuick() }
            )
        }
    }
}

@Composable
private fun QuickPresetGlassCard(
    emoji: String,
    title: String,
    subText: String,
    tint: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LiquidGlassCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        tintColor = tint,
        highlightBorder = selected,
        padding = PaddingValues(vertical = 12.dp, horizontal = 6.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 27.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                color = WetimeColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subText,
                color = WetimeColors.TextSecondary,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
