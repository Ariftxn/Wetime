package com.ariftxn.wetime.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ariftxn.wetime.WetimeApp
import com.ariftxn.wetime.audio.AudioTrimmer
import com.ariftxn.wetime.audio.ImportedAudioInfo
import com.ariftxn.wetime.data.ActiveRunPlanItem
import com.ariftxn.wetime.data.AlarmSoundItem
import com.ariftxn.wetime.data.AppSettings
import com.ariftxn.wetime.data.BottomTab
import com.ariftxn.wetime.data.RunMode
import com.ariftxn.wetime.data.SkdSessionRecord
import com.ariftxn.wetime.data.TimeBlock
import com.ariftxn.wetime.data.WorkPreset
import com.ariftxn.wetime.data.WetimeStoreData
import com.ariftxn.wetime.service.ActiveTimerState
import com.ariftxn.wetime.service.TimerForegroundService
import com.ariftxn.wetime.service.TimerRuntime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel : ViewModel() {
    private val repo = WetimeApp.repository

    val store: StateFlow<WetimeStoreData> = repo.store
    val timerState: StateFlow<ActiveTimerState> = TimerRuntime.state

    private val _activeTab = MutableStateFlow(BottomTab.HOME)
    val activeTab: StateFlow<BottomTab> = _activeTab.asStateFlow()

    private val _showPresetsScreen = MutableStateFlow(false)
    val showPresetsScreen: StateFlow<Boolean> = _showPresetsScreen.asStateFlow()

    private val _showSettingsDialog = MutableStateFlow(false)
    val showSettingsDialog: StateFlow<Boolean> = _showSettingsDialog.asStateFlow()

    private val _showInfoDialog = MutableStateFlow(false)
    val showInfoDialog: StateFlow<Boolean> = _showInfoDialog.asStateFlow()

    private val _showSetWorkDialog = MutableStateFlow(false)
    val showSetWorkDialog: StateFlow<Boolean> = _showSetWorkDialog.asStateFlow()

    private val _editingPreset = MutableStateFlow<WorkPreset?>(null)
    val editingPreset: StateFlow<WorkPreset?> = _editingPreset.asStateFlow()

    private val _showAddTimeDialog = MutableStateFlow(false)
    val showAddTimeDialog: StateFlow<Boolean> = _showAddTimeDialog.asStateFlow()

    private val _showCustomChainDialog = MutableStateFlow(false)
    val showCustomChainDialog: StateFlow<Boolean> = _showCustomChainDialog.asStateFlow()

    private val _selectedHistoryDetail = MutableStateFlow<SkdSessionRecord?>(null)
    val selectedHistoryDetail: StateFlow<SkdSessionRecord?> = _selectedHistoryDetail.asStateFlow()

    private val _audioTrimState = MutableStateFlow<ImportedAudioInfo?>(null)
    val audioTrimState: StateFlow<ImportedAudioInfo?> = _audioTrimState.asStateFlow()

    private val _isBusyAudio = MutableStateFlow(false)
    val isBusyAudio: StateFlow<Boolean> = _isBusyAudio.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun selectTab(tab: BottomTab) {
        _showPresetsScreen.value = false
        _activeTab.value = tab
    }

    fun openPresetsScreen() { _showPresetsScreen.value = true }
    fun closePresetsScreen() { _showPresetsScreen.value = false }
    fun openSettings() { _showSettingsDialog.value = true }
    fun closeSettings() { _showSettingsDialog.value = false }
    fun openInfo() { _showInfoDialog.value = true }
    fun closeInfo() { _showInfoDialog.value = false }
    fun openAddTime() { _showAddTimeDialog.value = true }
    fun closeAddTime() { _showAddTimeDialog.value = false }
    fun openCustomChain() { _showCustomChainDialog.value = true }
    fun closeCustomChain() { _showCustomChainDialog.value = false }
    fun openHistoryDetail(rec: SkdSessionRecord) { _selectedHistoryDetail.value = rec }
    fun closeHistoryDetail() { _selectedHistoryDetail.value = null }
    fun dismissToast() { _toastMessage.value = null }

    fun openCreateWork() {
        _editingPreset.value = null
        _showSetWorkDialog.value = true
    }

    fun openEditWork(preset: WorkPreset) {
        _editingPreset.value = preset
        _showSetWorkDialog.value = true
    }

    fun closeSetWork() {
        _showSetWorkDialog.value = false
        _editingPreset.value = null
    }

    fun setRunMode(mode: RunMode) {
        repo.setRunMode(mode)
    }

    fun selectQuickPreset(presetId: String) {
        repo.selectSinglePreset(presetId)
    }

    fun activateCompleteMode() {
        repo.setRunMode(RunMode.COMPLETE)
    }

    fun selectDoubleCombination(firstId: String, secondId: String) {
        repo.setDoublePresets(listOf(firstId, secondId))
    }

    fun saveCustomChain(ids: List<String>) {
        if (ids.isEmpty()) {
            _toastMessage.value = "Pilih minimal 1 Set Work"
            return
        }
        repo.setCustomPresets(ids)
        _showCustomChainDialog.value = false
    }

    fun getSelectedPresetsForCurrentMode(data: WetimeStoreData = store.value): List<WorkPreset> {
        val byId = data.presets.associateBy { it.id }
        return when (data.lastRunMode) {
            RunMode.SINGLE -> {
                val p = byId[data.selectedSinglePresetId] ?: data.presets.firstOrNull()
                if (p != null) listOf(p) else emptyList()
            }

            RunMode.DOUBLE -> {
                val resolved = data.selectedDoublePresetIds.mapNotNull { byId[it] }
                if (resolved.size >= 2) resolved.take(2)
                else data.presets.take(2)
            }

            RunMode.COMPLETE -> {
                val twk = data.presets.find { it.categoryTag == "TWK" } ?: byId["preset_twk"]
                val tiu = data.presets.find { it.categoryTag == "TIU" } ?: byId["preset_tiu"]
                val tkp = data.presets.find { it.categoryTag == "TKP" } ?: byId["preset_tkp"]
                listOfNotNull(twk, tiu, tkp).ifEmpty { data.presets.take(3) }
            }

            RunMode.CUSTOM -> {
                data.selectedCustomPresetIds.mapNotNull { byId[it] }.ifEmpty { data.presets.take(1) }
            }
        }
    }

    fun getPlanSummary(data: WetimeStoreData = store.value): Triple<String, Int, Long> {
        val presets = getSelectedPresetsForCurrentMode(data)
        val alarmDef = data.settings.defaultAlarmDurationSec
        val totalQuestions = presets.sumOf { it.totalQuestions }
        val configuredDurationSec = presets.sumOf { it.totalDurationSec(alarmDef) }.toLong()
        val title = when (data.lastRunMode) {
            RunMode.SINGLE -> presets.firstOrNull()?.name ?: "SKD"
            RunMode.DOUBLE -> presets.joinToString(" + ") { it.name }
            RunMode.COMPLETE -> "SKD Complete"
            RunMode.CUSTOM -> if (presets.size <= 2) presets.joinToString(" + ") { it.name }
                else "Custom (${presets.size} Set)"
        }
        val targetMs = if (data.lastRunMode == RunMode.COMPLETE) {
            data.settings.skdCompleteTargetMinutes.coerceAtLeast(1) * 60_000L
        } else {
            configuredDurationSec.coerceAtLeast(1L) * 1000L
        }
        return Triple(title, totalQuestions, targetMs)
    }

    fun startOrStopTimer(context: Context) {
        val active = timerState.value.isActive
        if (active) {
            TimerForegroundService.stop(context)
        } else {
            startTimer(context)
        }
    }

    fun startSpecificPreset(context: Context, preset: WorkPreset) {
        repo.selectSinglePreset(preset.id)
        _showPresetsScreen.value = false
        _activeTab.value = BottomTab.HOME
        startTimer(context)
    }

    private fun startTimer(context: Context) {
        val data = store.value
        val presets = getSelectedPresetsForCurrentMode(data)
        if (presets.isEmpty()) {
            _toastMessage.value = "Belum ada preset Set Work"
            return
        }
        val globalAlarmSec = data.settings.defaultAlarmDurationSec
        val planItems = presets.flatMap { preset ->
            preset.blocks.map { block ->
                ActiveRunPlanItem(
                    presetId = preset.id,
                    presetName = preset.name,
                    iconId = preset.iconId,
                    label = block.label.ifBlank { preset.name },
                    questionDurationSec = block.questionDurationSec.coerceAtLeast(1),
                    alarmDurationSec = block.effectiveAlarmSec(globalAlarmSec),
                    repeatCount = block.repeatCount.coerceAtLeast(1),
                    alarmSoundId = preset.alarmSoundId
                )
            }
        }
        val (title, _, targetMs) = getPlanSummary(data)
        TimerRuntime.queuedPlan = planItems
        TimerRuntime.queuedMode = data.lastRunMode
        TimerRuntime.queuedTitle = title
        TimerRuntime.queuedIconId = if (data.lastRunMode == RunMode.COMPLETE) "skd_trophy"
            else presets.firstOrNull()?.iconId ?: "timer"
        TimerRuntime.queuedTargetDurationMs = targetMs

        TimerForegroundService.start(context)
    }

    fun resetIdlePreview() {
        if (!timerState.value.isActive) {
            TimerRuntime.resetToIdle()
        }
    }

    fun dismissEvaluation() {
        TimerRuntime.clearPendingEvaluation()
    }

    fun updateEvaluationNote(sessionId: String, note: String) {
        repo.updateSessionNote(sessionId, note)
        _selectedHistoryDetail.value?.let {
            if (it.id == sessionId) _selectedHistoryDetail.value = it.copy(note = note)
        }
        TimerRuntime.state.value.pendingEvaluation?.let {
            if (it.id == sessionId) {
                TimerRuntime.updateState { st -> st.copy(pendingEvaluation = it.copy(note = note)) }
            }
        }
        _toastMessage.value = "Catatan sesi disimpan"
    }

    fun saveWorkPreset(preset: WorkPreset) {
        repo.upsertPreset(preset)
        if (store.value.lastRunMode == RunMode.SINGLE) {
            repo.selectSinglePreset(preset.id)
        }
        closeSetWork()
        _toastMessage.value = "Set Work \"${preset.name}\" disimpan"
    }

    fun deleteWorkPreset(presetId: String) {
        if (store.value.presets.size <= 1) {
            _toastMessage.value = "Minimal sisakan 1 preset"
            return
        }
        repo.deletePreset(presetId)
        _toastMessage.value = "Preset dihapus"
    }

    fun duplicateWorkPreset(preset: WorkPreset) {
        val copy = repo.duplicatePreset(preset)
        _toastMessage.value = "Duplikat \"${copy.name}\" dibuat"
    }

    fun applyQuickAddTime(
        targetPresetId: String,
        label: String,
        questionSec: Int,
        alarmOverrideSec: Int?,
        repeatCount: Int,
        replacePrimaryBlock: Boolean
    ) {
        val blk = TimeBlock(
            label = label.ifBlank { "Sesi" },
            questionDurationSec = questionSec.coerceAtLeast(1),
            alarmDurationSecOverride = alarmOverrideSec,
            repeatCount = repeatCount.coerceAtLeast(1)
        )
        if (replacePrimaryBlock) {
            repo.updateSingleBlockOfPreset(targetPresetId, blk)
            _toastMessage.value = "Waktu diubah: ${questionSec}s + ${alarmOverrideSec ?: store.value.settings.defaultAlarmDurationSec}s × $repeatCount"
        } else {
            repo.addBlockToPreset(targetPresetId, blk)
            _toastMessage.value = "Blok waktu ditambahkan: ${questionSec}s × $repeatCount"
        }
        _showAddTimeDialog.value = false
    }

    fun updateSettings(settings: AppSettings) {
        repo.updateSettings(settings)
    }

    fun deleteSession(sessionId: String) {
        repo.deleteSession(sessionId)
        if (_selectedHistoryDetail.value?.id == sessionId) {
            _selectedHistoryDetail.value = null
        }
        _toastMessage.value = "Riwayat dihapus"
    }

    fun clearAllHistory() {
        repo.clearHistory()
        _toastMessage.value = "Semua riwayat dibersihkan"
    }

    fun deleteCustomSound(soundId: String) {
        repo.deleteSound(soundId)
        _toastMessage.value = "Audio dihapus"
    }

    fun importAudioForTrim(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isBusyAudio.value = true
            val info = withContext(Dispatchers.IO) {
                AudioTrimmer.importAudioToInternal(context, uri, repo.alarmsDir)
            }
            _isBusyAudio.value = false
            if (info != null) {
                _audioTrimState.value = info
            } else {
                _toastMessage.value = "Gagal membaca file audio"
            }
        }
    }

    fun cancelAudioTrim() {
        _audioTrimState.value = null
    }

    fun commitTrimmedAudio(
        info: ImportedAudioInfo,
        displayName: String,
        startMs: Long,
        endMs: Long,
        setAsDefault: Boolean = false
    ) {
        viewModelScope.launch {
            _isBusyAudio.value = true
            val result = withContext(Dispatchers.IO) {
                AudioTrimmer.trimToWav(
                    sourceFilePath = info.copiedFilePath,
                    alarmsDir = repo.alarmsDir,
                    soundId = info.id,
                    startMs = startMs,
                    endMs = endMs
                )
            }
            val saved = AlarmSoundItem(
                id = info.id,
                name = displayName.ifBlank { info.displayName }.take(32),
                filePath = result.outputPath,
                sourceFilePath = info.copiedFilePath,
                durationMs = result.trimmedDurationMs,
                trimStartMs = if (result.usedDirectWavCut) 0L else startMs,
                trimEndMs = if (result.usedDirectWavCut) result.trimmedDurationMs else endMs,
                isBuiltIn = false
            )
            repo.saveSound(saved)
            if (setAsDefault) {
                repo.updateSettings(store.value.settings.copy(defaultAlarmSoundId = saved.id))
            }
            _isBusyAudio.value = false
            _audioTrimState.value = null
            _toastMessage.value = if (result.usedDirectWavCut) {
                "Audio dipotong & disimpan (${String.format("%.1f", result.trimmedDurationMs / 1000.0)} dtk)"
            } else {
                "Audio disimpan ke internal app (trim aktif saat diputar)"
            }
        }
    }
}
