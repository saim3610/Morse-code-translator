package com.example.morse

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.CombinedVibration
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlin.math.sin

class MorsePlayer(private val context: Context) {

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isScreenFlashActive = MutableStateFlow(false)
    val isScreenFlashActive: StateFlow<Boolean> = _isScreenFlashActive.asStateFlow()

    private var cameraManager: CameraManager? = null
    private var cameraId: String? = null
    private var vibrator: Vibrator? = null

    init {
        try {
            cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            cameraId = cameraManager?.cameraIdList?.firstOrNull { id ->
                val chars = cameraManager?.getCameraCharacteristics(id)
                chars?.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (e: Exception) {
            cameraId = null
        }

        try {
            vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (e: Exception) {
            vibrator = null
        }
    }

    fun hasFlashlight(): Boolean = cameraId != null

    fun stop() {
        _isPlaying.value = false
        _isScreenFlashActive.value = false
        turnOffTorch()
    }

    private fun turnOnTorch() {
        try {
            val id = cameraId
            if (id != null) {
                cameraManager?.setTorchMode(id, true)
            } else {
                _isScreenFlashActive.value = true
            }
        } catch (e: Exception) {
            _isScreenFlashActive.value = true
        }
    }

    private fun turnOffTorch() {
        try {
            val id = cameraId
            if (id != null) {
                cameraManager?.setTorchMode(id, false)
            }
        } catch (e: Exception) {
            // ignore
        } finally {
            _isScreenFlashActive.value = false
        }
    }

    private fun vibrate(durationMs: Long, enableVibration: Boolean, isDash: Boolean = false) {
        if (!enableVibration || vibrator == null || vibrator?.hasVibrator() != true) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amplitude = if (isDash) 255 else 160
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (e: Exception) {
            // ignore
        }
    }

    /**
     * Triggers a quick tactile vibration pulse for dot or dash entry feedback.
     */
    fun vibrateSingleSymbol(isDash: Boolean, enableVibration: Boolean = true, durationScale: Float = 1.0f) {
        if (!enableVibration || vibrator == null || vibrator?.hasVibrator() != true) return
        try {
            val duration = ((if (isDash) 250L else 80L) * durationScale).toLong()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amplitude = if (isDash) 255 else 180
                vibrator?.vibrate(VibrationEffect.createOneShot(duration, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(duration)
            }
        } catch (e: Exception) {
            // ignore
        }
    }

    suspend fun playMorseSequence(
        morseCode: String,
        dotDurationMs: Long = 100L,
        frequencyHz: Int = 800,
        enableAudio: Boolean = true,
        enableFlash: Boolean = true,
        enableVibration: Boolean = true,
        onProgress: (Int) -> Unit = {}
    ) = withContext(Dispatchers.Default) {
        if (_isPlaying.value) stop()
        _isPlaying.value = true

        val dashDurationMs = dotDurationMs * 3
        val symbolSpaceMs = dotDurationMs
        val letterSpaceMs = dotDurationMs * 3
        val wordSpaceMs = dotDurationMs * 7

        var audioTrack: AudioTrack? = null
        val sampleRate = 22050

        if (enableAudio) {
            try {
                val bufferSize = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize.coerceAtLeast(1024))
                    .build()
                audioTrack.play()
            } catch (e: Exception) {
                audioTrack = null
            }
        }

        try {
            val totalChars = morseCode.length
            var idx = 0

            while (idx < totalChars && _isPlaying.value) {
                val char = morseCode[idx]
                onProgress(idx)

                when (char) {
                    '.' -> {
                        if (enableFlash) turnOnTorch()
                        vibrate(dotDurationMs, enableVibration, isDash = false)
                        if (enableAudio && audioTrack != null) playTone(audioTrack, frequencyHz, dotDurationMs.toInt(), sampleRate)
                        else delay(dotDurationMs)
                        turnOffTorch()
                        delay(symbolSpaceMs)
                    }
                    '-' -> {
                        if (enableFlash) turnOnTorch()
                        vibrate(dashDurationMs, enableVibration, isDash = true)
                        if (enableAudio && audioTrack != null) playTone(audioTrack, frequencyHz, dashDurationMs.toInt(), sampleRate)
                        else delay(dashDurationMs)
                        turnOffTorch()
                        delay(symbolSpaceMs)
                    }
                    ' ' -> {
                        delay(letterSpaceMs - symbolSpaceMs)
                    }
                    '/' -> {
                        delay(wordSpaceMs - symbolSpaceMs)
                    }
                    else -> {
                        delay(symbolSpaceMs)
                    }
                }
                idx++
            }
        } catch (e: CancellationException) {
            // stopped
        } finally {
            try {
                audioTrack?.stop()
                audioTrack?.release()
            } catch (e: Exception) {
                // ignore
            }
            turnOffTorch()
            _isPlaying.value = false
        }
    }

    private fun playTone(track: AudioTrack, freqHz: Int, durationMs: Int, sampleRate: Int) {
        val numSamples = (durationMs * sampleRate) / 1000
        val buffer = ShortArray(numSamples)
        val angleStep = 2.0 * Math.PI * freqHz / sampleRate
        var angle = 0.0

        for (i in 0 until numSamples) {
            // Apply quick fade envelope to avoid clicks
            val envelope = when {
                i < 100 -> i / 100.0
                i > numSamples - 100 -> (numSamples - i) / 100.0
                else -> 1.0
            }
            buffer[i] = (sin(angle) * Short.MAX_VALUE * 0.7 * envelope).toInt().toShort()
            angle += angleStep
        }

        track.write(buffer, 0, numSamples)
    }
}
