package com.ariftxn.wetime.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.ariftxn.wetime.MainActivity
import com.ariftxn.wetime.R
import com.ariftxn.wetime.WetimeApp
import com.ariftxn.wetime.audio.AlarmAudioPlayer
import com.ariftxn.wetime.data.ActiveRunPlanItem
import com.ariftxn.wetime.data.RunMode
import com.ariftxn.wetime.data.SkdSessionRecord
import com.ariftxn.wetime.data.SubtestBreakdown
import com.ariftxn.wetime.data.TimerPhase
import com.ariftxn.wetime.data.formatClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.ceil

class TimerForegroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var timerJob: Job? = null
    private lateinit var audioPlayer: AlarmAudioPlayer
    private var wakeLock: PowerManager.WakeLock? = null

    private var runPlan: List<ActiveRunPlanItem> = emptyList()
    private var runMode: RunMode = RunMode.SINGLE
    private var runTitle: String = "TWK"
    private var runIconId: String = "twk_pillar"
    private var targetDurationMs: Long = 0L

    private var workStartedRealtimeMs: Long = 0L
    private var completedQuestionsTotal: Int = 0
    private val subtestCompletedMap = LinkedHashMap<String, Int>()
    private val subtestTargetMap = LinkedHashMap<String, Int>()
    private val subtestElapsedMap = LinkedHashMap<String, Long>()
    private var activeBlockStartedAtMs: Long = 0L
    private var activeBlockLabel: String = ""
    private var isFinishing = false

    override fun onCreate() {
        super.onCreate()
        audioPlayer = AlarmAudioPlayer(this)
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                startTimerSession()
            }

            ACTION_STOP -> {
                stopAndEvaluate(completedAll = false)
            }

            else -> {
                if (!TimerRuntime.state.value.isActive) {
                    stopSelf()
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        timerJob?.cancel()
        audioPlayer.stop()
        releaseWakeLock()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startTimerSession() {
        val plan = TimerRuntime.queuedPlan
        if (plan.isEmpty()) {
            stopSelf()
            return
        }

        timerJob?.cancel()
        audioPlayer.stop()
        isFinishing = false

        runPlan = plan
        runMode = TimerRuntime.queuedMode
        runTitle = TimerRuntime.queuedTitle
        runIconId = TimerRuntime.queuedIconId
        targetDurationMs = TimerRuntime.queuedTargetDurationMs.coerceAtLeast(1000L)
        completedQuestionsTotal = 0
        workStartedRealtimeMs = 0L
        activeBlockStartedAtMs = 0L
        activeBlockLabel = ""
        subtestCompletedMap.clear()
        subtestTargetMap.clear()
        subtestElapsedMap.clear()

        for (item in plan) {
            val key = item.label.ifBlank { item.presetName }
            subtestTargetMap[key] = (subtestTargetMap[key] ?: 0) + item.repeatCount
            subtestCompletedMap.putIfAbsent(key, 0)
            subtestElapsedMap.putIfAbsent(key, 0L)
        }

        val totalQuestions = plan.sumOf { it.repeatCount }
        acquireWakeLock()

        val initialNotif = buildNotification(
            title = "Wetime • $runTitle",
            text = "Bersiap mulai dalam 3 detik..."
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIF_ID,
                initialNotif,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIF_ID, initialNotif)
        }

        timerJob = serviceScope.launch {
            val repo = WetimeApp.repository
            val settings = repo.store.value.settings

            // Phase 1: Aba-aba 3 - 2 - 1
            for (count in 3 downTo 1) {
                if (!isActive) return@launch
                if (settings.countdownBeepEnabled) {
                    audioPlayer.playClip(
                        filePath = repo.countdownPipPath,
                        playDurationMs = 180L,
                        useAlarmStream = settings.useAlarmAudioStream,
                        loop = false,
                        vibrate = settings.vibrateOnAlarm
                    )
                }
                val startTick = SystemClock.elapsedRealtime()
                val endTick = startTick + 1000L
                updateNotification("Bersiap • $runTitle", "Mulai dalam $count...")
                while (isActive) {
                    val rem = endTick - SystemClock.elapsedRealtime()
                    if (rem <= 0L) break
                    TimerRuntime.updateState {
                        it.copy(
                            phase = TimerPhase.COUNTDOWN,
                            runMode = runMode,
                            sessionTitle = runTitle,
                            activeIconId = runIconId,
                            currentBlockIndex = 0,
                            totalBlocks = plan.size,
                            currentBlockLabel = plan.first().label,
                            currentQuestionIndex = 1,
                            currentBlockTotalQuestions = plan.first().repeatCount,
                            globalCompletedQuestions = 0,
                            globalTotalQuestions = totalQuestions,
                            countdownNumber = count,
                            phaseRemainingMs = rem,
                            phaseTotalMs = 1000L,
                            elapsedWorkMs = 0L,
                            totalSessionTargetMs = targetDurationMs,
                            planItems = plan,
                            pendingEvaluation = null
                        )
                    }
                    delay(50L)
                }
            }

            // Phase 2: Sequential Question + Alarm repeating loop
            workStartedRealtimeMs = SystemClock.elapsedRealtime()
            for ((blockIdx, item) in plan.withIndex()) {
                val subKey = item.label.ifBlank { item.presetName }
                activeBlockLabel = subKey
                activeBlockStartedAtMs = SystemClock.elapsedRealtime()

                val qDurationMs = item.questionDurationSec.coerceAtLeast(1) * 1000L
                val aDurationMs = item.alarmDurationSec.coerceAtLeast(1) * 1000L
                val soundItem = repo.findSound(item.alarmSoundId)
                val playPath = if (File(soundItem.filePath).exists()) soundItem.filePath else repo.findSound("default_chime").filePath
                val isTrimmedWav = playPath.contains("trim_") || soundItem.isBuiltIn

                for (qNum in 1..item.repeatCount) {
                    if (!isActive) return@launch

                    // Running Question timer
                    val qEnd = SystemClock.elapsedRealtime() + qDurationMs
                    var lastSecShown = -1L
                    while (isActive) {
                        val now = SystemClock.elapsedRealtime()
                        val rem = qEnd - now
                        if (rem <= 0L) break
                        val elapsed = now - workStartedRealtimeMs
                        val secDisp = ceil(rem / 1000.0).toLong()
                        TimerRuntime.updateState {
                            it.copy(
                                phase = TimerPhase.RUNNING_QUESTION,
                                runMode = runMode,
                                sessionTitle = runTitle,
                                activeIconId = item.iconId,
                                currentBlockIndex = blockIdx,
                                totalBlocks = plan.size,
                                currentBlockLabel = subKey,
                                currentQuestionIndex = qNum,
                                currentBlockTotalQuestions = item.repeatCount,
                                globalCompletedQuestions = completedQuestionsTotal,
                                globalTotalQuestions = totalQuestions,
                                phaseRemainingMs = rem,
                                phaseTotalMs = qDurationMs,
                                elapsedWorkMs = elapsed,
                                totalSessionTargetMs = targetDurationMs,
                                planItems = plan
                            )
                        }
                        if (secDisp != lastSecShown) {
                            lastSecShown = secDisp
                            updateNotification(
                                "$subKey • Soal $qNum/${item.repeatCount}",
                                "Sisa soal: ${formatClock(secDisp)}  |  Total: ${formatClock(elapsed / 1000L)}"
                            )
                        }
                        delay(50L)
                    }

                    if (!isActive) return@launch

                    // Question finished -> increment completed counter
                    completedQuestionsTotal += 1
                    subtestCompletedMap[subKey] = (subtestCompletedMap[subKey] ?: 0) + 1

                    // Alarm phase (e.g. 1s, 2s, etc. adjustable) -> then reset to next question
                    val liveSettings = repo.store.value.settings
                    audioPlayer.playClip(
                        filePath = playPath,
                        playDurationMs = aDurationMs,
                        useAlarmStream = liveSettings.useAlarmAudioStream,
                        seekStartMs = if (isTrimmedWav) 0L else soundItem.trimStartMs,
                        loop = true,
                        vibrate = liveSettings.vibrateOnAlarm
                    )

                    val aEnd = SystemClock.elapsedRealtime() + aDurationMs
                    updateNotification(
                        "ALARM! • $subKey",
                        "Lanjut ke soal berikutnya (${completedQuestionsTotal}/$totalQuestions)..."
                    )
                    while (isActive) {
                        val now = SystemClock.elapsedRealtime()
                        val rem = aEnd - now
                        if (rem <= 0L) break
                        val elapsed = now - workStartedRealtimeMs
                        TimerRuntime.updateState {
                            it.copy(
                                phase = TimerPhase.ALARM_RINGING,
                                activeIconId = item.iconId,
                                currentBlockIndex = blockIdx,
                                currentBlockLabel = subKey,
                                currentQuestionIndex = qNum,
                                currentBlockTotalQuestions = item.repeatCount,
                                globalCompletedQuestions = completedQuestionsTotal,
                                globalTotalQuestions = totalQuestions,
                                phaseRemainingMs = rem,
                                phaseTotalMs = aDurationMs,
                                elapsedWorkMs = elapsed,
                                totalSessionTargetMs = targetDurationMs
                            )
                        }
                        delay(50L)
                    }
                    audioPlayer.stop()
                }

                val blockElapsed = (SystemClock.elapsedRealtime() - activeBlockStartedAtMs).coerceAtLeast(0L)
                subtestElapsedMap[subKey] = (subtestElapsedMap[subKey] ?: 0L) + blockElapsed
                activeBlockStartedAtMs = 0L
            }

            // All done! Play celebratory finish chime if enabled
            val finishSettings = repo.store.value.settings
            if (finishSettings.finishChimeEnabled) {
                audioPlayer.playClip(
                    filePath = repo.finishChimePath,
                    playDurationMs = 1900L,
                    useAlarmStream = finishSettings.useAlarmAudioStream,
                    loop = false,
                    vibrate = finishSettings.vibrateOnAlarm
                )
            }
            stopAndEvaluate(completedAll = true)
        }
    }

    private fun stopAndEvaluate(completedAll: Boolean) {
        if (isFinishing) return
        isFinishing = true

        val wasCountingDownOnly = workStartedRealtimeMs == 0L
        timerJob?.cancel()
        if (!completedAll) {
            audioPlayer.stop()
        }

        val now = SystemClock.elapsedRealtime()
        if (!wasCountingDownOnly && activeBlockStartedAtMs > 0L && activeBlockLabel.isNotBlank()) {
            val partial = (now - activeBlockStartedAtMs).coerceAtLeast(0L)
            subtestElapsedMap[activeBlockLabel] = (subtestElapsedMap[activeBlockLabel] ?: 0L) + partial
            activeBlockStartedAtMs = 0L
        }

        val totalElapsedMs = if (wasCountingDownOnly) 0L else (now - workStartedRealtimeMs).coerceAtLeast(0L)
        val totalTargetQuestions = runPlan.sumOf { it.repeatCount }.coerceAtLeast(1)

        if (!wasCountingDownOnly && (totalElapsedMs >= 1000L || completedQuestionsTotal > 0)) {
            val settings = WetimeApp.repository.store.value.settings
            val denomQuestions = completedQuestionsTotal.coerceAtLeast(1)
            val avgSec = (totalElapsedMs / 1000.0) / denomQuestions
            val remainingMs = targetDurationMs - totalElapsedMs

            val breakdowns = subtestTargetMap.keys.map { key ->
                val done = subtestCompletedMap[key] ?: 0
                val target = subtestTargetMap[key] ?: 0
                val elap = subtestElapsedMap[key] ?: 0L
                val subAvg = if (done > 0) (elap / 1000.0) / done else 0.0
                SubtestBreakdown(
                    name = key,
                    completedQuestions = done,
                    targetQuestions = target,
                    elapsedMs = elap,
                    avgSecPerQuestion = subAvg
                )
            }

            val record = SkdSessionRecord(
                timestampMs = System.currentTimeMillis(),
                title = runTitle,
                runMode = runMode,
                iconId = runIconId,
                presetNames = runPlan.map { it.presetName }.distinct(),
                completedQuestions = completedQuestionsTotal,
                totalTargetQuestions = totalTargetQuestions,
                elapsedMs = totalElapsedMs,
                targetDurationMs = targetDurationMs,
                remainingMs = remainingMs,
                avgSecPerQuestion = avgSec,
                benchmarkAvgSec = settings.skdAvgTargetSec,
                alarmDurationSecUsed = settings.defaultAlarmDurationSec,
                wasCompletedAll = completedAll,
                subtestBreakdowns = breakdowns
            )

            WetimeApp.repository.addSessionRecord(record)
            TimerRuntime.updateState {
                ActiveTimerState(
                    phase = if (completedAll) TimerPhase.COMPLETED else TimerPhase.IDLE,
                    runMode = runMode,
                    sessionTitle = runTitle,
                    activeIconId = runIconId,
                    globalCompletedQuestions = completedQuestionsTotal,
                    globalTotalQuestions = totalTargetQuestions,
                    elapsedWorkMs = totalElapsedMs,
                    totalSessionTargetMs = targetDurationMs,
                    pendingEvaluation = record
                )
            }
        } else {
            TimerRuntime.resetToIdle()
        }

        releaseWakeLock()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        if (completedAll) {
            serviceScope.launch {
                delay(2000L)
                stopSelf()
            }
        } else {
            stopSelf()
        }
    }

    private fun acquireWakeLock() {
        try {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Wetime::TimerWakeLock").apply {
                setReferenceCounted(false)
                acquire(4 * 60 * 60 * 1000L) // up to 4 hours safety ceiling
            }
        } catch (_: Exception) {
        }
    }

    private fun releaseWakeLock() {
        try {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        } catch (_: Exception) {
        }
        wakeLock = null
    }

    private fun ensureNotificationChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notif_channel_desc)
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun updateNotification(title: String, text: String) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildNotification(title, text))
    }

    private fun buildNotification(title: String, text: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            this, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, TimerForegroundService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPi = PendingIntent.getService(
            this, 1, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_timer)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setContentIntent(contentPi)
            .addAction(android.R.drawable.ic_media_pause, "Stop & Evaluasi", stopPi)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "wetime_timer_channel"
        const val NOTIF_ID = 1001
        const val ACTION_START = "com.ariftxn.wetime.action.START"
        const val ACTION_STOP = "com.ariftxn.wetime.action.STOP"

        fun start(context: Context) {
            val intent = Intent(context, TimerForegroundService::class.java).apply {
                action = ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, TimerForegroundService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
