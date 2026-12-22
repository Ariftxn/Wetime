package com.ariftxn.wetime.audio

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

data class ImportedAudioInfo(
    val id: String,
    val displayName: String,
    val copiedFilePath: String,
    val durationMs: Long,
    val waveform: List<Float>
)

data class TrimResult(
    val outputPath: String,
    val trimmedDurationMs: Long,
    val usedDirectWavCut: Boolean
)

object AudioTrimmer {

    fun importAudioToInternal(context: Context, uri: Uri, alarmsDir: File): ImportedAudioInfo? {
        return try {
            if (!alarmsDir.exists()) alarmsDir.mkdirs()
            val id = UUID.randomUUID().toString()
            val rawName = resolveDisplayName(context, uri) ?: "Audio_${id.take(5)}"
            val cleanName = rawName.substringBeforeLast('.').ifBlank { "Alarm Kustom" }.take(32)
            val ext = rawName.substringAfterLast('.', "mp3").lowercase()
                .takeIf { it in listOf("mp3", "wav", "ogg", "m4a", "aac", "flac") } ?: "mp3"

            val destFile = File(alarmsDir, "src_${id}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            val durationMs = extractDurationMs(destFile.absolutePath).coerceAtLeast(500L)
            val waveform = extractWaveformPeaks(destFile.absolutePath, barCount = 56)

            ImportedAudioInfo(
                id = id,
                displayName = cleanName,
                copiedFilePath = destFile.absolutePath,
                durationMs = durationMs,
                waveform = waveform
            )
        } catch (_: Exception) {
            null
        }
    }

    fun extractDurationMs(filePath: String): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(filePath)
            val raw = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            raw?.toLongOrNull() ?: 1000L
        } catch (_: Exception) {
            1000L
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    fun extractWaveformPeaks(filePath: String, barCount: Int = 56): List<Float> {
        val fallback = List(barCount) { idx ->
            val phase = idx.toDouble() / barCount * Math.PI * 6.0
            (0.28 + 0.55 * abs(sin(phase))).toFloat().coerceIn(0.15f, 0.95f)
        }
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        return try {
            extractor.setDataSource(filePath)
            val audioTrackIndex = findAudioTrack(extractor)
            if (audioTrackIndex < 0) return fallback
            extractor.selectTrack(audioTrackIndex)
            val format = extractor.getTrackFormat(audioTrackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return fallback
            val channels = if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
            } else 1
            val sampleRate = if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                format.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
            } else 44100
            val durationUs = if (format.containsKey(MediaFormat.KEY_DURATION)) {
                format.getLong(MediaFormat.KEY_DURATION).coerceAtLeast(100_000L)
            } else {
                extractDurationMs(filePath) * 1000L
            }

            // Cap scanning window to keep UI responsive on huge songs
            val maxScanDurationUs = min(durationUs, 90_000_000L)
            val bins = FloatArray(barCount)
            val binStepSamples = ((maxScanDurationUs / 1_000_000.0) * sampleRate / barCount).toLong().coerceAtLeast(1L)

            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val info = MediaCodec.BufferInfo()
            var isInputDone = false
            var isOutputDone = false
            var totalFrameIdx = 0L
            var iterGuard = 0

            while (!isOutputDone && iterGuard < 5000) {
                iterGuard++
                if (!isInputDone) {
                    val inIdx = codec.dequeueInputBuffer(5000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            val size = extractor.readSampleData(inBuf, 0)
                            val sampleTime = extractor.sampleTime
                            if (size < 0 || sampleTime > maxScanDurationUs) {
                                codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                isInputDone = true
                            } else {
                                codec.queueInputBuffer(inIdx, 0, size, sampleTime, 0)
                                extractor.advance()
                            }
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, 5000L)
                if (outIdx >= 0) {
                    val outBuf = codec.getOutputBuffer(outIdx)
                    if (outBuf != null && info.size > 0) {
                        outBuf.position(info.offset)
                        outBuf.limit(info.offset + info.size)
                        val shortBuf = outBuf.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                        val remaining = shortBuf.remaining()
                        var i = 0
                        while (i + channels <= remaining) {
                            val sampleVal = abs(shortBuf.get(i).toInt()) / 32768f
                            val binIdx = (totalFrameIdx / binStepSamples).toInt().coerceIn(0, barCount - 1)
                            if (sampleVal > bins[binIdx]) bins[binIdx] = sampleVal
                            totalFrameIdx += 8
                            i += channels * 8
                        }
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        isOutputDone = true
                    }
                }
            }

            val peak = bins.maxOrNull() ?: 0f
            if (peak <= 0.02f) fallback
            else bins.map { (it / peak).coerceIn(0.12f, 1.0f) }
        } catch (_: Exception) {
            fallback
        } finally {
            try {
                codec?.stop()
                codec?.release()
            } catch (_: Exception) {
            }
            try {
                extractor.release()
            } catch (_: Exception) {
            }
        }
    }

    fun trimToWav(
        sourceFilePath: String,
        alarmsDir: File,
        soundId: String,
        startMs: Long,
        endMs: Long
    ): TrimResult {
        val safeStartMs = startMs.coerceAtLeast(0L)
        val safeEndMs = endMs.coerceAtLeast(safeStartMs + 250L)
        val clipDurationMs = (safeEndMs - safeStartMs).coerceAtMost(30_000L)
        val finalEndMs = safeStartMs + clipDurationMs

        val outWavFile = File(alarmsDir, "trim_${soundId}_${System.currentTimeMillis() % 100000}.wav")
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null

        return try {
            extractor.setDataSource(sourceFilePath)
            val audioTrackIndex = findAudioTrack(extractor)
            if (audioTrackIndex < 0) {
                return TrimResult(sourceFilePath, clipDurationMs, false)
            }
            extractor.selectTrack(audioTrackIndex)
            val format = extractor.getTrackFormat(audioTrackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME)
                ?: return TrimResult(sourceFilePath, clipDurationMs, false)

            var channels = if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
            } else 1
            var sampleRate = if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                format.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
            } else 44100

            val startUs = safeStartMs * 1000L
            val endUs = finalEndMs * 1000L
            extractor.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)

            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val pcmOut = ByteArrayOutputStream()
            val info = MediaCodec.BufferInfo()
            var isInputDone = false
            var isOutputDone = false
            var iterGuard = 0
            val maxBytes = sampleRate * 2 * 30 // 30s mono 16-bit safety cap

            while (!isOutputDone && iterGuard < 12000 && pcmOut.size() < maxBytes) {
                iterGuard++
                if (!isInputDone) {
                    val inIdx = codec.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            val size = extractor.readSampleData(inBuf, 0)
                            val pts = extractor.sampleTime
                            if (size < 0 || pts > endUs + 250_000L) {
                                codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                isInputDone = true
                            } else {
                                codec.queueInputBuffer(inIdx, 0, size, pts, 0)
                                extractor.advance()
                            }
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, 10_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outFormat = codec.outputFormat
                        if (outFormat.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                            channels = outFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
                        }
                        if (outFormat.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            sampleRate = outFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
                        }
                    }

                    outIdx >= 0 -> {
                        val outBuf = codec.getOutputBuffer(outIdx)
                        val ptsUs = info.presentationTimeUs
                        if (outBuf != null && info.size > 0) {
                            outBuf.position(info.offset)
                            outBuf.limit(info.offset + info.size)
                            val shortBuf = outBuf.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                            val totalShorts = shortBuf.remaining()
                            val frames = totalShorts / channels
                            val frameDurationUs = 1_000_000.0 / sampleRate
                            for (f in 0 until frames) {
                                val frameTimeUs = ptsUs + (f * frameDurationUs).toLong()
                                if (frameTimeUs in startUs..endUs) {
                                    var sum = 0
                                    for (c in 0 until channels) {
                                        sum += shortBuf.get(f * channels + c).toInt()
                                    }
                                    val mono = (sum / channels).coerceIn(-32767, 32767).toShort()
                                    pcmOut.write(mono.toInt() and 0xFF)
                                    pcmOut.write((mono.toInt() shr 8) and 0xFF)
                                }
                            }
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0 || ptsUs > endUs + 50_000L) {
                            isOutputDone = true
                        }
                    }
                }
            }

            val bytes = pcmOut.toByteArray()
            if (bytes.size < 800) {
                return TrimResult(sourceFilePath, clipDurationMs, false)
            }

            val sampleCount = bytes.size / 2
            val pcmShorts = ShortArray(sampleCount)
            val bb = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            for (i in 0 until sampleCount) {
                pcmShorts[i] = bb.short
            }

            // Apply smooth 20ms fade-in & 35ms fade-out to avoid click/pop
            val fadeInSamples = min(sampleCount / 4, (sampleRate * 0.02).toInt())
            val fadeOutSamples = min(sampleCount / 3, (sampleRate * 0.035).toInt())
            for (i in 0 until fadeInSamples) {
                val factor = i.toFloat() / fadeInSamples.coerceAtLeast(1)
                pcmShorts[i] = (pcmShorts[i] * factor).toInt().toShort()
            }
            for (i in 0 until fadeOutSamples) {
                val idx = sampleCount - 1 - i
                val factor = i.toFloat() / fadeOutSamples.coerceAtLeast(1)
                pcmShorts[idx] = (pcmShorts[idx] * factor).toInt().toShort()
            }

            DefaultToneGenerator.writeWavMono16(outWavFile, pcmShorts, sampleRate)
            val actualMs = ((sampleCount.toDouble() / sampleRate) * 1000.0).toLong().coerceAtLeast(250L)
            TrimResult(outWavFile.absolutePath, actualMs, true)
        } catch (_: Exception) {
            TrimResult(sourceFilePath, clipDurationMs, false)
        } finally {
            try {
                codec?.stop()
                codec?.release()
            } catch (_: Exception) {
            }
            try {
                extractor.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun findAudioTrack(extractor: MediaExtractor): Int {
        for (i in 0 until extractor.trackCount) {
            val fmt = extractor.getTrackFormat(i)
            val mime = fmt.getString(MediaFormat.KEY_MIME) ?: continue
            if (mime.startsWith("audio/")) return i
        }
        return -1
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        } catch (_: Exception) {
            null
        }
    }
}
