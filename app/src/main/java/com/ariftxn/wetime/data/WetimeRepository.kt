package com.ariftxn.wetime.data

import android.content.Context
import com.ariftxn.wetime.audio.DefaultToneGenerator
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File
import java.util.UUID

class WetimeRepository(private val context: Context) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val dataFile = File(context.filesDir, "wetime_store.json")
    val alarmsDir: File = File(context.filesDir, "alarms")

    private val defaultTones = DefaultToneGenerator.ensureDefaultTones(alarmsDir)
    val countdownPipPath: String get() = defaultTones.countdownPip.absolutePath
    val finishChimePath: String get() = defaultTones.finishChime.absolutePath

    private val _store = MutableStateFlow(loadInitialStore())
    val store: StateFlow<WetimeStoreData> = _store.asStateFlow()

    private fun loadInitialStore(): WetimeStoreData {
        val loaded = try {
            if (dataFile.exists() && dataFile.length() > 0L) {
                gson.fromJson(dataFile.readText(Charsets.UTF_8), WetimeStoreData::class.java)
            } else null
        } catch (_: Exception) {
            null
        }

        val defaultSounds = listOf(
            AlarmSoundItem(
                id = "default_chime",
                name = "Chime Fokus (Bawaan)",
                filePath = defaultTones.chime.absolutePath,
                sourceFilePath = defaultTones.chime.absolutePath,
                durationMs = 1000L,
                trimStartMs = 0L,
                trimEndMs = 1000L,
                isBuiltIn = true
            ),
            AlarmSoundItem(
                id = "default_bell",
                name = "Double Beep (Bawaan)",
                filePath = defaultTones.doubleBeep.absolutePath,
                sourceFilePath = defaultTones.doubleBeep.absolutePath,
                durationMs = 1000L,
                trimStartMs = 0L,
                trimEndMs = 1000L,
                isBuiltIn = true
            )
        )

        if (loaded == null || loaded.presets.isEmpty()) {
            val seed = WetimeStoreData(
                presets = createDefaultPresets(),
                sounds = defaultSounds,
                history = emptyList(),
                settings = AppSettings(),
                lastRunMode = RunMode.SINGLE,
                selectedSinglePresetId = "preset_twk",
                selectedDoublePresetIds = listOf("preset_twk", "preset_tiu"),
                selectedCustomPresetIds = listOf("preset_twk", "preset_tiu", "preset_tkp")
            )
            persist(seed)
            return seed
        }

        // Ensure built-in sounds always exist with current file paths
        val customSounds = loaded.sounds.filterNot { it.isBuiltIn }
        val sanitizedSounds = defaultSounds + customSounds.filter { File(it.filePath).exists() }
        val sanitized = loaded.copy(
            sounds = sanitizedSounds,
            presets = loaded.presets.ifEmpty { createDefaultPresets() },
            settings = loaded.settings
        )
        persist(sanitized)
        return sanitized
    }

    private fun createDefaultPresets(): List<WorkPreset> {
        return listOf(
            WorkPreset(
                id = "preset_twk",
                name = "TWK",
                iconId = "twk_pillar",
                accentStartHex = 0xFF60A5FA,
                accentEndHex = 0xFF7C3AED,
                categoryTag = "TWK",
                alarmSoundId = "default_chime",
                blocks = listOf(
                    TimeBlock(
                        id = "blk_twk_1",
                        label = "TWK",
                        questionDurationSec = 30,
                        alarmDurationSecOverride = null,
                        repeatCount = 30
                    )
                ),
                description = "Tes Wawasan Kebangsaan • 30 soal (contoh alokasi ±15–20 mnt)"
            ),
            WorkPreset(
                id = "preset_tiu",
                name = "TIU",
                iconId = "tiu_brain",
                accentStartHex = 0xFFFF56A8,
                accentEndHex = 0xFFA855F7,
                categoryTag = "TIU",
                alarmSoundId = "default_chime",
                blocks = listOf(
                    TimeBlock(
                        id = "blk_tiu_1",
                        label = "TIU",
                        questionDurationSec = 45,
                        alarmDurationSecOverride = null,
                        repeatCount = 35
                    )
                ),
                description = "Tes Intelegensia Umum • 35 soal (contoh alokasi ±45–50 mnt)"
            ),
            WorkPreset(
                id = "preset_tkp",
                name = "TKP",
                iconId = "tkp_hands",
                accentStartHex = 0xFF34D399,
                accentEndHex = 0xFF06B6D4,
                categoryTag = "TKP",
                alarmSoundId = "default_bell",
                blocks = listOf(
                    TimeBlock(
                        id = "blk_tkp_1",
                        label = "TKP",
                        questionDurationSec = 35,
                        alarmDurationSecOverride = null,
                        repeatCount = 45
                    )
                ),
                description = "Tes Karakteristik Pribadi • 45 soal (contoh alokasi ±30–35 mnt)"
            ),
            WorkPreset(
                id = "preset_sim_100m",
                name = "Simulasi 100m",
                iconId = "skd_trophy",
                accentStartHex = 0xFFFBBF24,
                accentEndHex = 0xFFFF56A8,
                categoryTag = "CUSTOM",
                alarmSoundId = "default_chime",
                blocks = listOf(
                    TimeBlock(id = "blk_s1", label = "TWK", questionDurationSec = 35, repeatCount = 30),
                    TimeBlock(id = "blk_s2", label = "TIU", questionDurationSec = 80, repeatCount = 35),
                    TimeBlock(id = "blk_s3", label = "TKP", questionDurationSec = 44, repeatCount = 45)
                ),
                description = "Paket 110 soal mendekati alokasi riil SKD 100 menit (±54 dtk/soal)"
            )
        )
    }

    @Synchronized
    private fun persist(data: WetimeStoreData) {
        try {
            val tmp = File(context.filesDir, "wetime_store.tmp")
            tmp.writeText(gson.toJson(data), Charsets.UTF_8)
            tmp.renameTo(dataFile)
        } catch (_: Exception) {
        }
    }

    private fun commit(transform: (WetimeStoreData) -> WetimeStoreData) {
        _store.update { current ->
            val updated = transform(current)
            persist(updated)
            updated
        }
    }

    fun upsertPreset(preset: WorkPreset) {
        commit { s ->
            val exists = s.presets.any { it.id == preset.id }
            val nextPresets = if (exists) {
                s.presets.map { if (it.id == preset.id) preset else it }
            } else {
                s.presets + preset
            }
            s.copy(presets = nextPresets)
        }
    }

    fun deletePreset(presetId: String) {
        commit { s ->
            val next = s.presets.filterNot { it.id == presetId }
            val fallbackId = next.firstOrNull()?.id ?: ""
            s.copy(
                presets = next,
                selectedSinglePresetId = if (s.selectedSinglePresetId == presetId) fallbackId else s.selectedSinglePresetId,
                selectedDoublePresetIds = s.selectedDoublePresetIds.filterNot { it == presetId },
                selectedCustomPresetIds = s.selectedCustomPresetIds.filterNot { it == presetId }
            )
        }
    }

    fun duplicatePreset(preset: WorkPreset): WorkPreset {
        val copy = preset.copy(
            id = UUID.randomUUID().toString(),
            name = "${preset.name} Copy",
            categoryTag = "CUSTOM",
            blocks = preset.blocks.map { it.copy(id = UUID.randomUUID().toString()) }
        )
        upsertPreset(copy)
        return copy
    }

    fun addBlockToPreset(presetId: String, block: TimeBlock) {
        commit { s ->
            val nextPresets = s.presets.map { preset ->
                if (preset.id == presetId) {
                    preset.copy(blocks = preset.blocks + block)
                } else preset
            }
            s.copy(presets = nextPresets)
        }
    }

    fun updateSingleBlockOfPreset(presetId: String, block: TimeBlock) {
        commit { s ->
            val nextPresets = s.presets.map { preset ->
                if (preset.id == presetId) {
                    val updatedBlocks = if (preset.blocks.isEmpty()) listOf(block)
                    else listOf(block) + preset.blocks.drop(1)
                    preset.copy(blocks = updatedBlocks)
                } else preset
            }
            s.copy(presets = nextPresets)
        }
    }

    fun saveSound(sound: AlarmSoundItem) {
        commit { s ->
            val exists = s.sounds.any { it.id == sound.id }
            val nextSounds = if (exists) {
                s.sounds.map { if (it.id == sound.id) sound else it }
            } else {
                s.sounds + sound
            }
            s.copy(sounds = nextSounds)
        }
    }

    fun deleteSound(soundId: String) {
        commit { s ->
            val target = s.sounds.find { it.id == soundId }
            if (target == null || target.isBuiltIn) return@commit s
            try {
                if (target.filePath.isNotBlank()) File(target.filePath).delete()
                if (target.sourceFilePath.isNotBlank() && target.sourceFilePath != target.filePath) {
                    File(target.sourceFilePath).delete()
                }
            } catch (_: Exception) {
            }
            val nextSounds = s.sounds.filterNot { it.id == soundId }
            val nextDefault = if (s.settings.defaultAlarmSoundId == soundId) "default_chime" else s.settings.defaultAlarmSoundId
            val nextPresets = s.presets.map {
                if (it.alarmSoundId == soundId) it.copy(alarmSoundId = "default_chime") else it
            }
            s.copy(
                sounds = nextSounds,
                presets = nextPresets,
                settings = s.settings.copy(defaultAlarmSoundId = nextDefault)
            )
        }
    }

    fun updateSettings(settings: AppSettings) {
        commit { it.copy(settings = settings) }
    }

    fun setRunMode(mode: RunMode) {
        commit { it.copy(lastRunMode = mode) }
    }

    fun selectSinglePreset(presetId: String) {
        commit { it.copy(selectedSinglePresetId = presetId, lastRunMode = RunMode.SINGLE) }
    }

    fun setDoublePresets(ids: List<String>) {
        commit { it.copy(selectedDoublePresetIds = ids.take(2), lastRunMode = RunMode.DOUBLE) }
    }

    fun setCustomPresets(ids: List<String>) {
        commit { it.copy(selectedCustomPresetIds = ids, lastRunMode = RunMode.CUSTOM) }
    }

    fun addSessionRecord(record: SkdSessionRecord) {
        commit { s ->
            s.copy(history = listOf(record) + s.history)
        }
    }

    fun updateSessionNote(sessionId: String, note: String) {
        commit { s ->
            s.copy(history = s.history.map { if (it.id == sessionId) it.copy(note = note) else it })
        }
    }

    fun deleteSession(sessionId: String) {
        commit { s ->
            s.copy(history = s.history.filterNot { it.id == sessionId })
        }
    }

    fun clearHistory() {
        commit { it.copy(history = emptyList()) }
    }

    fun findSound(soundId: String): AlarmSoundItem {
        val current = _store.value
        return current.sounds.find { it.id == soundId }
            ?: current.sounds.find { it.id == current.settings.defaultAlarmSoundId }
            ?: current.sounds.first()
    }
}
