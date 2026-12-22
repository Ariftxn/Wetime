package com.ariftxn.wetime.service

import com.ariftxn.wetime.data.ActiveRunPlanItem
import com.ariftxn.wetime.data.RunMode
import com.ariftxn.wetime.data.SkdSessionRecord
import com.ariftxn.wetime.data.TimerPhase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ActiveTimerState(
    val phase: TimerPhase = TimerPhase.IDLE,
    val runMode: RunMode = RunMode.SINGLE,
    val sessionTitle: String = "TWK",
    val activeIconId: String = "twk_pillar",
    val currentBlockIndex: Int = 0,
    val totalBlocks: Int = 1,
    val currentBlockLabel: String = "TWK",
    val currentQuestionIndex: Int = 1,
    val currentBlockTotalQuestions: Int = 30,
    val globalCompletedQuestions: Int = 0,
    val globalTotalQuestions: Int = 30,
    val countdownNumber: Int = 3,
    val phaseRemainingMs: Long = 30_000L,
    val phaseTotalMs: Long = 30_000L,
    val elapsedWorkMs: Long = 0L,
    val totalSessionTargetMs: Long = 930_000L,
    val planItems: List<ActiveRunPlanItem> = emptyList(),
    val pendingEvaluation: SkdSessionRecord? = null
) {
    val isActive: Boolean
        get() = phase == TimerPhase.COUNTDOWN ||
            phase == TimerPhase.RUNNING_QUESTION ||
            phase == TimerPhase.ALARM_RINGING

    val progressFraction: Float
        get() = if (phaseTotalMs <= 0L) 0f
        else (phaseRemainingMs.toFloat() / phaseTotalMs.toFloat()).coerceIn(0f, 1f)

    val remainingSessionMs: Long
        get() = (totalSessionTargetMs - elapsedWorkMs).coerceAtLeast(0L)
}

object TimerRuntime {
    private val _state = MutableStateFlow(ActiveTimerState())
    val state: StateFlow<ActiveTimerState> = _state.asStateFlow()

    @Volatile
    var queuedPlan: List<ActiveRunPlanItem> = emptyList()

    @Volatile
    var queuedMode: RunMode = RunMode.SINGLE

    @Volatile
    var queuedTitle: String = "TWK"

    @Volatile
    var queuedIconId: String = "twk_pillar"

    @Volatile
    var queuedTargetDurationMs: Long = 0L

    fun updateState(transform: (ActiveTimerState) -> ActiveTimerState) {
        _state.update(transform)
    }

    fun clearPendingEvaluation() {
        _state.update { it.copy(pendingEvaluation = null) }
    }

    fun resetToIdle() {
        _state.update {
            ActiveTimerState(
                phase = TimerPhase.IDLE,
                pendingEvaluation = it.pendingEvaluation
            )
        }
    }
}
