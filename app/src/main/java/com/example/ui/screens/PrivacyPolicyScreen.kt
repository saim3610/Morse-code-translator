package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.IndigoPrimary

@Composable
fun PrivacyPolicyScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Privacy Header Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Security,
                        contentDescription = "Privacy",
                        tint = IndigoPrimary,
                        modifier = Modifier.padding(end = 10.dp)
                    )
                    Text(
                        text = "Privacy & Security Guarantee",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Morse Studio is engineered as an offline-first application. We prioritize your privacy above all else and guarantee that your translation data never leaves your device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Section 1: Zero Data Collection
        PrivacySectionCard(
            title = "1. Zero Data Collection & Analytics",
            icon = Icons.Default.Lock,
            content = "Morse Studio does NOT collect, store, transmit, or share any personally identifiable information, translation query history, audio recordings, or usage telemetry. All processing takes place locally on your Android device CPU."
        )

        // Section 2: Microphone Permission
        PrivacySectionCard(
            title = "2. Microphone Access (Audio Decoder)",
            icon = Icons.Default.Mic,
            content = "Microphone access is requested exclusively for the Audio Decoder feature to analyze real-time sound frequency beeps. Audio samples are processed in real-time in RAM and immediately discarded. No audio recordings are saved to storage or uploaded anywhere."
        )

        // Section 3: Camera Flashlight Permission
        PrivacySectionCard(
            title = "3. Flashlight & LED Access",
            icon = Icons.Default.FlashlightOn,
            content = "Camera and flashlight permissions are used strictly to blink the physical rear LED light in optical Morse code sequences. No camera image frames or video streams are accessed or captured."
        )

        // Section 4: Local Storage & Preferences
        PrivacySectionCard(
            title = "4. Local Storage & Database",
            icon = Icons.Default.PrivacyTip,
            content = "Translation history, quiz progress, and user preferences (pitch, speed, theme) are stored inside an encrypted local SQLite Room database on your device. You can clear or export this data anytime via Settings."
        )
    }
}

@Composable
private fun PrivacySectionCard(
    title: String,
    icon: ImageVector,
    content: String
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = IndigoPrimary,
                    modifier = Modifier.padding(end = 10.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
