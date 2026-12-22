package com.ariftxn.wetime.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

class AlarmAudioPlayer(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var mediaPlayer: MediaPlayer? = null
    private var stopJob: Job? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    @Synchronized
    fun playClip(
        filePath: String,
        playDurationMs: Long,
        useAlarmStream: Boolean,
        seekStartMs: Long = 0L,
        loop: Boolean = true,
        vibrate: Boolean = false
    ) {
        stop()

        if (vibrate) {
            triggerVibration(playDurationMs.coerceIn(120L, 1200L))
        }

        val targetFile = File(filePath)
        if (!targetFile.exists() || targetFile.length() == 0L) return

        val attrs = AudioAttributes.Builder()
            .setUsage(if (useAlarmStream) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        requestFocus(attrs)

        try {
            val mp = MediaPlayer()
            mp.setAudioAttributes(attrs)
            mp.setDataSource(targetFile.absolutePath)
            mp.isLooping = loop
            mp.prepare()
            if (seekStartMs > 0L && seekStartMs < mp.duration - 100L) {
                mp.seekTo(seekStartMs.toInt())
            }
            mp.setVolume(1.0f, 1.0f)
            mp.start()
            mediaPlayer = mp

            val safeDuration = playDurationMs.coerceAtLeast(150L)
            stopJob = scope.launch {
                val fadeMs = minOf(80L, safeDuration / 3L)
                val mainWait = (safeDuration - fadeMs).coerceAtLeast(0L)
                if (mainWait > 0L) delay(mainWait)

                if (fadeMs > 0L) {
                    val steps = 4
                    val stepDelay = (fadeMs / steps).coerceAtLeast(10L)
                    for (i in steps - 1 downTo 0) {
                        val vol = i.toFloat() / steps.toFloat()
                        try {
                            mediaPlayer?.setVolume(vol, vol)
                        } catch (_: Exception) {
                        }
                        delay(stepDelay)
                    }
                }
                stop()
            }
        } catch (_: Exception) {
            stop()
        }
    }

    @Synchronized
    fun stop() {
        stopJob?.cancel()
        stopJob = null
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.reset()
                it.release()
            }
        } catch (_: Exception) {
        }
        mediaPlayer = null
        abandonFocus()
    }

    private fun requestFocus(attrs: AudioAttributes) {
        try {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attrs)
                .setAcceptsDelayedFocusGain(false)
                .build()
            audioFocusRequest = req
            audioManager.requestAudioFocus(req)
        } catch (_: Exception) {
        }
    }

    private fun abandonFocus() {
        try {
            audioFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        } catch (_: Exception) {
        }
        audioFocusRequest = null
    }

    private fun triggerVibration(durationMs: Long) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                v.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            }
        } catch (_: Exception) {
        }
    }
}
