package com.ariftxn.wetime

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ariftxn.wetime.data.BottomTab
import com.ariftxn.wetime.data.TimerPhase
import com.ariftxn.wetime.ui.MainViewModel
import com.ariftxn.wetime.ui.dialogs.AddTimeDialog
import com.ariftxn.wetime.ui.dialogs.AudioTrimmerDialog
import com.ariftxn.wetime.ui.dialogs.CustomChainDialog
import com.ariftxn.wetime.ui.dialogs.EvaluationDialog
import com.ariftxn.wetime.ui.dialogs.InfoDialog
import com.ariftxn.wetime.ui.dialogs.SetWorkDialog
import com.ariftxn.wetime.ui.dialogs.SettingsDialog
import com.ariftxn.wetime.ui.screens.HistoryScreen
import com.ariftxn.wetime.ui.screens.HomeScreen
import com.ariftxn.wetime.ui.screens.PresetsScreen
import com.ariftxn.wetime.ui.screens.StatsScreen
import com.ariftxn.wetime.ui.theme.LiquidAuraBackground
import com.ariftxn.wetime.ui.theme.LiquidGlassBottomNav
import com.ariftxn.wetime.ui.theme.WetimeColors
import com.ariftxn.wetime.ui.theme.WetimeTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Graceful fallback: timer works regardless */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        requestNotificationPermissionIfNeeded()

        setContent {
            WetimeTheme {
                val vm: MainViewModel = viewModel()
                val timerState by vm.timerState.collectAsStateWithLifecycle()
                val store by vm.store.collectAsStateWithLifecycle()

                // Keep screen on dynamically while timer is running
                LaunchedEffect(timerState.isActive, store.settings.keepScreenOn) {
                    if (timerState.isActive && store.settings.keepScreenOn) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                }

                WetimeRoot(vm = vm)
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@Composable
private fun WetimeRoot(vm: MainViewModel) {
    val context = LocalContext.current
    val store by vm.store.collectAsStateWithLifecycle()
    val timerState by vm.timerState.collectAsStateWithLifecycle()
    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val showPresetsScreen by vm.showPresetsScreen.collectAsStateWithLifecycle()
    val showSettings by vm.showSettingsDialog.collectAsStateWithLifecycle()
    val showInfo by vm.showInfoDialog.collectAsStateWithLifecycle()
    val showSetWork by vm.showSetWorkDialog.collectAsStateWithLifecycle()
    val editingPreset by vm.editingPreset.collectAsStateWithLifecycle()
    val showAddTime by vm.showAddTimeDialog.collectAsStateWithLifecycle()
    val showCustomChain by vm.showCustomChainDialog.collectAsStateWithLifecycle()
    val historyDetail by vm.selectedHistoryDetail.collectAsStateWithLifecycle()
    val audioTrimInfo by vm.audioTrimState.collectAsStateWithLifecycle()
    val isBusyAudio by vm.isBusyAudio.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            vm.importAudioForTrim(context, uri)
        }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2600L)
            vm.dismissToast()
        }
    }

    val auraIntensity = when (timerState.phase) {
        TimerPhase.ALARM_RINGING -> 1.5f
        TimerPhase.COUNTDOWN -> 1.25f
        TimerPhase.RUNNING_QUESTION -> 1.15f
        else -> 1.0f
    }

    val selectedPresets = vm.getSelectedPresetsForCurrentMode(store)
    val (planTitle, planTotalQuestions, planTargetMs) = vm.getPlanSummary(store)

    LiquidAuraBackground(intensity = auraIntensity) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            when {
                showPresetsScreen -> {
                    PresetsScreen(
                        store = store,
                        onBack = vm::closePresetsScreen,
                        onCreateNew = vm::openCreateWork,
                        onEdit = vm::openEditWork,
                        onDuplicate = vm::duplicateWorkPreset,
                        onDelete = vm::deleteWorkPreset,
                        onRunPreset = { preset -> vm.startSpecificPreset(context, preset) }
                    )
                }

                activeTab == BottomTab.HOME -> {
                    HomeScreen(
                        store = store,
                        timerState = timerState,
                        selectedPresets = selectedPresets,
                        planTitle = planTitle,
                        planTotalQuestions = planTotalQuestions,
                        planTargetDurationMs = planTargetMs,
                        onStartOrStop = { vm.startOrStopTimer(context) },
                        onReset = vm::resetIdlePreview,
                        onOpenSetWork = vm::openCreateWork,
                        onOpenAddTime = vm::openAddTime,
                        onOpenPresets = vm::openPresetsScreen,
                        onOpenSettings = vm::openSettings,
                        onOpenInfo = vm::openInfo,
                        onSelectRunMode = vm::setRunMode,
                        onSelectDoubleCombo = vm::selectDoubleCombination,
                        onOpenCustomChain = vm::openCustomChain,
                        onSelectQuickPreset = vm::selectQuickPreset,
                        onSelectCompleteQuick = vm::activateCompleteMode
                    )
                }

                activeTab == BottomTab.STATS -> {
                    StatsScreen(store = store)
                }

                activeTab == BottomTab.HISTORY -> {
                    HistoryScreen(
                        store = store,
                        onOpenDetail = vm::openHistoryDetail,
                        onDeleteSession = vm::deleteSession,
                        onClearAll = vm::clearAllHistory
                    )
                }
            }

            // Floating Liquid Glass Bottom Navigation
            LiquidGlassBottomNav(
                activeTab = activeTab,
                onSelect = vm::selectTab,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            )

            // Glass Toast notification banner
            AnimatedVisibility(
                visible = toastMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 14.dp, start = 20.dp, end = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xE025143B))
                        .border(1.dp, WetimeColors.PinkBright.copy(alpha = 0.65f), CircleShape)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = toastMessage ?: "",
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    // Dialogs
    if (showSetWork) {
        SetWorkDialog(
            initialPreset = editingPreset,
            sounds = store.sounds,
            globalAlarmSec = store.settings.defaultAlarmDurationSec,
            onDismiss = vm::closeSetWork,
            onPickUploadAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) },
            onSave = vm::saveWorkPreset
        )
    }

    if (showAddTime) {
        AddTimeDialog(
            presets = store.presets,
            initialTargetPresetId = store.selectedSinglePresetId,
            globalAlarmSec = store.settings.defaultAlarmDurationSec,
            onDismiss = vm::closeAddTime,
            onApply = vm::applyQuickAddTime
        )
    }

    if (showSettings) {
        SettingsDialog(
            settings = store.settings,
            sounds = store.sounds,
            onUpdateSettings = vm::updateSettings,
            onUploadAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) },
            onDeleteSound = vm::deleteCustomSound,
            onDismiss = vm::closeSettings
        )
    }

    if (showInfo) {
        InfoDialog(onDismiss = vm::closeInfo)
    }

    if (showCustomChain) {
        CustomChainDialog(
            presets = store.presets,
            initialSelectedIds = if (store.lastRunMode == com.ariftxn.wetime.data.RunMode.DOUBLE) {
                store.selectedDoublePresetIds
            } else {
                store.selectedCustomPresetIds
            },
            globalAlarmSec = store.settings.defaultAlarmDurationSec,
            onDismiss = vm::closeCustomChain,
            onSave = { ids ->
                if (store.lastRunMode == com.ariftxn.wetime.data.RunMode.DOUBLE && ids.size == 2) {
                    vm.selectDoubleCombination(ids[0], ids[1])
                    vm.closeCustomChain()
                } else {
                    vm.saveCustomChain(ids)
                }
            }
        )
    }

    audioTrimInfo?.let { info ->
        AudioTrimmerDialog(
            info = info,
            targetAlarmSec = store.settings.defaultAlarmDurationSec,
            useAlarmStream = store.settings.useAlarmAudioStream,
            isBusy = isBusyAudio,
            onDismiss = vm::cancelAudioTrim,
            onCommit = { name, startMs, endMs, setDefault ->
                vm.commitTrimmedAudio(info, name, startMs, endMs, setDefault)
            }
        )
    }

    timerState.pendingEvaluation?.let { evalRecord ->
        EvaluationDialog(
            record = evalRecord,
            onSaveNote = vm::updateEvaluationNote,
            onDismiss = vm::dismissEvaluation
        )
    }

    historyDetail?.let { detailRecord ->
        EvaluationDialog(
            record = detailRecord,
            onSaveNote = vm::updateEvaluationNote,
            onDismiss = vm::closeHistoryDetail
        )
    }
}
