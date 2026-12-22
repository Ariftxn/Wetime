package com.ariftxn.wetime.audio

import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object DefaultToneGenerator {
    private const val SAMPLE_RATE = 44100

    fun ensureDefaultTones(alarmsDir: File): DefaultToneFiles {
        if (!alarmsDir.exists()) alarmsDir.mkdirs()

        val chimeFile = File(alarmsDir, "default_chime.wav")
        if (!chimeFile.exists() || chimeFile.length() < 100L) {
            generateChimeWav(chimeFile, durationSec = 1.0)
        }

        val softBellFile = File(alarmsDir, "default_bell.wav")
        if (!softBellFile.exists() || softBellFile.length() < 100L) {
            generateDoubleBeepWav(softBellFile, durationSec = 1.0)
        }

        val pipFile = File(alarmsDir, "default_pip.wav")
        if (!pipFile.exists() || pipFile.length() < 100L) {
            generatePipWav(pipFile)
        }

        val finishFile = File(alarmsDir, "default_finish.wav")
        if (!finishFile.exists() || finishFile.length() < 100L) {
            generateFinishChordWav(finishFile)
        }

        return DefaultToneFiles(
            chime = chimeFile,
            doubleBeep = softBellFile,
            countdownPip = pipFile,
            finishChime = finishFile
        )
    }

    private fun generateChimeWav(outFile: File, durationSec: Double) {
        val totalSamples = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * 3.8) * (1.0 - exp(-t * 140.0))
            val tone =
                0.65 * sin(2.0 * PI * 880.0 * t) +
                    0.28 * sin(2.0 * PI * 1318.5 * t) +
                    0.12 * sin(2.0 * PI * 1760.0 * t)
            samples[i] = (tone * env * 28000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        writeWavMono16(outFile, samples, SAMPLE_RATE)
    }

    private fun generateDoubleBeepWav(outFile: File, durationSec: Double) {
        val totalSamples = (SAMPLE_RATE * durationSec).toInt()
        val samples = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val inFirst = t in 0.0..0.22
            val inSecond = t in 0.28..0.62
            val localT = when {
                inFirst -> t
                inSecond -> t - 0.28
                else -> -1.0
            }
            if (localT >= 0.0) {
                val freq = if (inFirst) 987.77 else 1318.51
                val env = (1.0 - exp(-localT * 180.0)) * exp(-localT * 6.5)
                val v = sin(2.0 * PI * freq * localT) + 0.25 * sin(2.0 * PI * freq * 2.0 * localT)
                samples[i] = (v * env * 22000.0).toInt().coerceIn(-32767, 32767).toShort()
            } else {
                samples[i] = 0
            }
        }
        writeWavMono16(outFile, samples, SAMPLE_RATE)
    }

    private fun generatePipWav(outFile: File) {
        val totalSamples = (SAMPLE_RATE * 0.16).toInt()
        val samples = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = (1.0 - exp(-t * 250.0)) * exp(-t * 24.0)
            val v = sin(2.0 * PI * 784.0 * t)
            samples[i] = (v * env * 19000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        writeWavMono16(outFile, samples, SAMPLE_RATE)
    }

    private fun generateFinishChordWav(outFile: File) {
        val totalSamples = (SAMPLE_RATE * 2.0).toInt()
        val samples = ShortArray(totalSamples)
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            var mix = 0.0
            for (nIdx in notes.indices) {
                val start = nIdx * 0.11
                if (t >= start) {
                    val lt = t - start
                    val env = (1.0 - exp(-lt * 100.0)) * exp(-lt * 2.4)
                    mix += sin(2.0 * PI * notes[nIdx] * lt) * env * 0.28
                }
            }
            samples[i] = (mix * 29000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        writeWavMono16(outFile, samples, SAMPLE_RATE)
    }

    fun writeWavMono16(outFile: File, pcm: ShortArray, sampleRate: Int) {
        val byteDataSize = pcm.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + byteDataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1.toShort()) // PCM
            putShort(1.toShort()) // Mono
            putInt(sampleRate)
            putInt(sampleRate * 2)
            putShort(2.toShort())
            putShort(16.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(byteDataSize)
        }
        FileOutputStream(outFile).use { fos ->
            fos.write(header.array())
            val dataBuf = ByteBuffer.allocate(byteDataSize).order(ByteOrder.LITTLE_ENDIAN)
            for (s in pcm) {
                dataBuf.putShort(s)
            }
            fos.write(dataBuf.array())
        }
    }
}

data class DefaultToneFiles(
    val chime: File,
    val doubleBeep: File,
    val countdownPip: File,
    val finishChime: File
)
