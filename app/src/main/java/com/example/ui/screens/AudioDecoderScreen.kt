package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.SignalRed
import com.example.ui.viewmodels.AudioDecoderViewModel

@Composable
fun AudioDecoderScreen(
    viewModel: AudioDecoderViewModel
) {
    val context = LocalContext.current
    val isRecording by viewModel.isRecording.collectAsState()
    val audioEnergy by viewModel.audioEnergy.collectAsState()
    val detectedMorse by viewModel.detectedMorse.collectAsState()
    val decodedText by viewModel.decodedText.collectAsState()
    val sensitivity by viewModel.sensitivity.collectAsState()

    DisposableEffect(Unit) {
        onDispose {
            viewModel.audioDecoder.stop()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.startRecording()
        } else {
            Toast.makeText(context, "Microphone permission required for audio decoding", Toast.LENGTH_SHORT).show()
        }
    }

    val animatedEnergy by animateFloatAsState(targetValue = audioEnergy, label = "energy")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Waveform & Listening State Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isRecording) "Listening for Morse Beeps..." else "Offline Audio Decoder",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isRecording) SignalGreen else MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Real-time Canvas Waveform Component
                AudioWaveformCanvas(
                    isRecording = isRecording,
                    audioEnergy = animatedEnergy,
                    sensitivityThreshold = sensitivity,
                    modifier = Modifier.testTag("waveform_canvas")
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Pulse Wave Meter Circle
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(
                            if (isRecording) SignalGreen.copy(alpha = 0.2f + (animatedEnergy * 0.8f))
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size((52 + (animatedEnergy * 24)).dp)
                            .clip(CircleShape)
                            .background(if (isRecording) SignalGreen else MaterialTheme.colorScheme.outline),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Mic State",
                            tint = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (isRecording) {
                            viewModel.stopRecording()
                        } else {
                            val hasPermission = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED

                            if (hasPermission) {
                                viewModel.startRecording()
                            } else {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("button_record_toggle"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRecording) SignalRed else SignalGreen
                    )
                ) {
                    Icon(
                        imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = "Record Action"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isRecording) "Stop Listening" else "Start Microphone Listener",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Sensitivity Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sensitivity",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Slider(
                        value = sensitivity,
                        onValueChange = { viewModel.sensitivity.value = it },
                        valueRange = 0.02f..0.25f,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("slider_sensitivity"),
                        colors = SliderDefaults.colors(thumbColor = SignalGreen, activeTrackColor = SignalGreen)
                    )
                }
            }
        }

        // Live Detected Morse Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Detected Morse Stream",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = AmberAccent
                    )
                    IconButton(
                        onClick = { viewModel.clear() },
                        modifier = Modifier.testTag("button_clear_audio_decoder")
                    ) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                        .background(
                            MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        text = if (detectedMorse.isBlank()) "Detected beeps will form Morse dots & dashes here..." else detectedMorse,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (detectedMorse.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else AmberAccent
                    )
                }
            }
        }

        // Decoded Text Output Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Decoded English Text",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = IndigoPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(
                            MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        text = if (decodedText.isBlank()) "Decoded words will appear here..." else decodedText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (decodedText.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun AudioWaveformCanvas(
    isRecording: Boolean,
    audioEnergy: Float,
    sensitivityThreshold: Float,
    modifier: Modifier = Modifier
) {
    val barCount = 36
    val amplitudes = remember { mutableStateListOf<Float>().apply { repeat(barCount) { add(0.05f) } } }

    LaunchedEffect(audioEnergy, isRecording) {
        if (isRecording) {
            if (amplitudes.size >= barCount) {
                amplitudes.removeAt(0)
            }
            amplitudes.add(audioEnergy.coerceIn(0.05f, 1.0f))
        } else {
            repeat(barCount) { i ->
                if (i < amplitudes.size) amplitudes[i] = 0.05f
            }
        }
    }

    val primaryColor = if (isRecording) SignalGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    val thresholdColor = AmberAccent.copy(alpha = 0.7f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(95.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .padding(vertical = 8.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerY = height / 2f
            val spacing = width / barCount.toFloat()
            val barWidth = (spacing * 0.55f).coerceAtLeast(3f)

            // Sensitivity Threshold Lines
            val thresholdOffset = (centerY * (sensitivityThreshold * 3.5f).coerceIn(0.12f, 0.88f))
            val thresholdYTop = centerY - thresholdOffset
            val thresholdYBottom = centerY + thresholdOffset

            drawLine(
                color = thresholdColor,
                start = Offset(0f, thresholdYTop),
                end = Offset(width, thresholdYTop),
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )

            drawLine(
                color = thresholdColor,
                start = Offset(0f, thresholdYBottom),
                end = Offset(width, thresholdYBottom),
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )

            // Amplitude Waveform Bars
            amplitudes.forEachIndexed { index, energy ->
                val x = index * spacing + spacing / 2f
                val maxBarHeight = centerY * 0.88f
                val barHeight = (maxBarHeight * energy).coerceAtLeast(3f)

                val barColor = if (isRecording && energy > sensitivityThreshold) {
                    AmberAccent
                } else {
                    primaryColor
                }

                drawLine(
                    color = barColor,
                    start = Offset(x, centerY - barHeight),
                    end = Offset(x, centerY + barHeight),
                    strokeWidth = barWidth,
                    cap = StrokeCap.Round
                )
            }
        }

        if (!isRecording) {
            Text(
                text = "REAL-TIME WAVEFORM VISUALIZER",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}
