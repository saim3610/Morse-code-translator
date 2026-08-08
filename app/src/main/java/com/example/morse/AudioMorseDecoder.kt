package com.example.morse

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlin.math.sqrt

class AudioMorseDecoder(private val context: Context) {

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _audioEnergy = MutableStateFlow(0f)
    val audioEnergy: StateFlow<Float> = _audioEnergy.asStateFlow()

    private val _detectedMorse = MutableStateFlow("")
    val detectedMorse: StateFlow<String> = _detectedMorse.asStateFlow()

    private val _decodedText = MutableStateFlow("")
    val decodedText: StateFlow<String> = _decodedText.asStateFlow()

    private var audioRecord: AudioRecord? = null

    fun clear() {
        _detectedMorse.value = ""
        _decodedText.value = ""
        _audioEnergy.value = 0f
    }

    fun stop() {
        _isRecording.value = false
        try {
            audioRecord?.stop()
            audioRecord?.release()
        } catch (e: Exception) {
            // ignore
        } finally {
            audioRecord = null
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun startListening(
        sensitivityThreshold: Float = 0.08f,
        dotMaxMs: Long = 200L
    ) = withContext(Dispatchers.IO) {
        if (_isRecording.value) stop()

        val sampleRate = 16000
        val bufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        if (bufferSize <= 0) return@withContext

        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize * 2
            )

            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                _isRecording.value = false
                return@withContext
            }

            audioRecord?.startRecording()
            _isRecording.value = true

            val buffer = ShortArray(bufferSize / 2)
            var inSignal = false
            var signalStartTime = 0L
            var silenceStartTime = System.currentTimeMillis()
            val currentMorseBuilder = StringBuilder(_detectedMorse.value)

            while (_isRecording.value) {
                val readCount = audioRecord?.read(buffer, 0, buffer.size) ?: -1
                if (readCount > 0) {
                    var sumSquare = 0.0
                    for (i in 0 until readCount) {
                        val sample = buffer[i] / 32768.0
                        sumSquare += sample * sample
                    }
                    val rms = sqrt(sumSquare / readCount).toFloat()
                    _audioEnergy.value = (rms * 5f).coerceIn(0f, 1f)

                    val now = System.currentTimeMillis()
                    val isTone = rms > sensitivityThreshold

                    if (isTone) {
                        if (!inSignal) {
                            // Signal started
                            inSignal = true
                            val silenceDuration = now - silenceStartTime
                            if (silenceDuration > dotMaxMs * 6) {
                                if (currentMorseBuilder.isNotEmpty() && !currentMorseBuilder.endsWith(" / ")) {
                                    currentMorseBuilder.append(" / ")
                                }
                            } else if (silenceDuration > dotMaxMs * 2) {
                                if (currentMorseBuilder.isNotEmpty() && !currentMorseBuilder.endsWith(" ") && !currentMorseBuilder.endsWith(" / ")) {
                                    currentMorseBuilder.append(" ")
                                }
                            }
                            signalStartTime = now
                        }
                    } else {
                        if (inSignal) {
                            // Signal ended
                            inSignal = false
                            val signalDuration = now - signalStartTime
                            silenceStartTime = now

                            if (signalDuration >= 35) {
                                if (signalDuration < dotMaxMs) {
                                    currentMorseBuilder.append(".")
                                } else {
                                    currentMorseBuilder.append("-")
                                }

                                val updatedMorse = currentMorseBuilder.toString()
                                _detectedMorse.value = updatedMorse
                                val decodeResult = MorseEngine.morseToText(updatedMorse)
                                _decodedText.value = decodeResult.text
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            _isRecording.value = false
        } finally {
            stop()
        }
    }
}
