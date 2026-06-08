package com.callmate.prototype.audio

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder

data class AudioChunk(
    val bytes: ByteArray,
    val sampleRateHz: Int,
    val channelCount: Int,
    val encoding: String,
    val startMs: Long,
    val endMs: Long
)

class AudioChunker(
    private val sampleRateHz: Int = 16_000,
    private val chunkDurationMs: Long = 1_000L,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private val bytesPerSample = 2

    fun minBufferSize(): Int = AudioRecord.getMinBufferSize(sampleRateHz, channelConfig, audioFormat)
        .coerceAtLeast((sampleRateHz * bytesPerSample * chunkDurationMs / 1_000L).toInt())

    fun createRecorder(): AudioRecord = AudioRecord(
        MediaRecorder.AudioSource.MIC,
        sampleRateHz,
        channelConfig,
        audioFormat,
        minBufferSize()
    )

    fun readChunk(recorder: AudioRecord): AudioChunk? {
        val start = clockMs()
        val targetBytes = (sampleRateHz * bytesPerSample * chunkDurationMs / 1_000L).toInt()
        val buffer = ByteArray(targetBytes)
        var offset = 0

        while (offset < targetBytes) {
            val read = recorder.read(buffer, offset, targetBytes - offset)
            if (read <= 0) return null
            offset += read
        }

        return AudioChunk(
            bytes = buffer,
            sampleRateHz = sampleRateHz,
            channelCount = 1,
            encoding = "pcm_s16le",
            startMs = start,
            endMs = clockMs()
        )
    }
}
