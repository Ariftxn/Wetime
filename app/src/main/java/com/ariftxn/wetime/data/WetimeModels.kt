package com.ariftxn.wetime.data

import java.util.UUID

enum class RunMode(val label: String) {
    SINGLE("Single"),
    DOUBLE("Double"),
    COMPLETE("Complete"),
    CUSTOM("Custom")
}

enum class TimerPhase {
    IDLE,
    COUNTDOWN,
    RUNNING_QUESTION,
    ALARM_RINGING,
    COMPLETED
}

enum class BottomTab(val label: String) {
    HOME("Home"),
    STATS("Statistik"),
    HISTORY("Riwayat")
}

data class TimeBlock(
    val id: String = UUID.randomUUID().toString(),
    val label: String = "Sesi",
    val questionDurationSec: Int = 30,
    val alarmDurationSecOverride: Int? = null,
    val repeatCount: Int = 30
) {
    fun effectiveAlarmSec(globalDefaultSec: Int): Int {
        return (alarmDurationSecOverride ?: globalDefaultSec).coerceIn(1, 30)
    }

    fun totalDurationSec(globalDefaultSec: Int): Int {
        val alarmSec = effectiveAlarmSec(globalDefaultSec)
        return repeatCount.coerceAtLeast(1) * (questionDurationSec.coerceAtLeast(1) + alarmSec)
    }
}

data class AlarmSoundItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Default Chime",
    val filePath: String = "",
    val sourceFilePath: String = "",
    val durationMs: Long = 1000L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 1000L,
    val isBuiltIn: Boolean = false
)

data class WorkPreset(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "TWK",
    val iconId: String = "twk_pillar",
    val accentStartHex: Long = 0xFFFF56A8,
    val accentEndHex: Long = 0xFF9333EA,
    val categoryTag: String = "CUSTOM",
    val alarmSoundId: String = "default_chime",
    val blocks: List<TimeBlock> = listOf(TimeBlock(label = "TWK", questionDurationSec = 30, repeatCount = 30)),
    val description: String = ""
) {
    val totalQuestions: Int
        get() = blocks.sumOf { it.repeatCount.coerceAtLeast(1) }

    fun totalDurationSec(globalDefaultAlarmSec: Int): Int {
        return blocks.sumOf { it.totalDurationSec(globalDefaultAlarmSec) }
    }

    val primaryQuestionSec: Int
        get() = blocks.firstOrNull()?.questionDurationSec ?: 30
}

data class SubtestBreakdown(
    val name: String,
    val completedQuestions: Int,
    val targetQuestions: Int,
    val elapsedMs: Long,
    val avgSecPerQuestion: Double
)

data class SkdSessionRecord(
    val id: String = UUID.randomUUID().toString(),
    val timestampMs: Long = System.currentTimeMillis(),
    val title: String = "Latihan SKD",
    val runMode: RunMode = RunMode.SINGLE,
    val iconId: String = "timer",
    val presetNames: List<String> = emptyList(),
    val completedQuestions: Int = 0,
    val totalTargetQuestions: Int = 30,
    val elapsedMs: Long = 0L,
    val targetDurationMs: Long = 0L,
    val remainingMs: Long = 0L,
    val avgSecPerQuestion: Double = 0.0,
    val benchmarkAvgSec: Int = 54,
    val alarmDurationSecUsed: Int = 1,
    val wasCompletedAll: Boolean = false,
    val subtestBreakdowns: List<SubtestBreakdown> = emptyList(),
    val note: String = ""
)

data class AppSettings(
    val defaultAlarmDurationSec: Int = 1,
    val useAlarmAudioStream: Boolean = true,
    val vibrateOnAlarm: Boolean = true,
    val countdownBeepEnabled: Boolean = true,
    val finishChimeEnabled: Boolean = true,
    val keepScreenOn: Boolean = true,
    val defaultAlarmSoundId: String = "default_chime",
    val skdCompleteTargetMinutes: Int = 100,
    val skdTotalQuestionsRef: Int = 110,
    val skdAvgTargetSec: Int = 54
)

data class ActiveRunPlanItem(
    val presetId: String,
    val presetName: String,
    val iconId: String,
    val label: String,
    val questionDurationSec: Int,
    val alarmDurationSec: Int,
    val repeatCount: Int,
    val alarmSoundId: String
) {
    val blockTotalSec: Int
        get() = repeatCount * (questionDurationSec + alarmDurationSec)
}

data class WetimeStoreData(
    val presets: List<WorkPreset> = emptyList(),
    val sounds: List<AlarmSoundItem> = emptyList(),
    val history: List<SkdSessionRecord> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val lastRunMode: RunMode = RunMode.SINGLE,
    val selectedSinglePresetId: String = "preset_twk",
    val selectedDoublePresetIds: List<String> = listOf("preset_twk", "preset_tiu"),
    val selectedCustomPresetIds: List<String> = listOf("preset_twk", "preset_tiu", "preset_tkp")
)

fun formatClock(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val h = safe / 3600L
    val m = (safe % 3600L) / 60L
    val s = safe % 60L
    return if (h > 0) {
        String.format("%d:%02d:%02d", h, m, s)
    } else {
        String.format("%02d:%02d", m, s)
    }
}

fun formatDurationHuman(totalSeconds: Long): String {
    val absSec = kotlin.math.abs(totalSeconds)
    val h = absSec / 3600L
    val m = (absSec % 3600L) / 60L
    val s = absSec % 60L
    return when {
        h > 0 -> "${h}j ${m}m ${s}d"
        m > 0 && s > 0 -> "${m}m ${s}d"
        m > 0 -> "${m} mnt"
        else -> "${s} dtk"
    }
}

fun formatAvgSec(avg: Double): String {
    return if (avg <= 0.0) "0.0 dtk" else String.format("%.1f dtk", avg)
}
