package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.morse.DailyChallengeManager
import com.example.morse.MorsePlayer
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.BentoAmberContainer
import com.example.ui.theme.BentoAmberPrimary
import com.example.ui.theme.BentoBlueContainer
import com.example.ui.theme.BentoBluePrimary
import com.example.ui.theme.BentoBorderOutline
import com.example.ui.theme.BentoGreenContainer
import com.example.ui.theme.BentoGreenPrimary
import com.example.ui.theme.BentoOrangeContainer
import com.example.ui.theme.BentoOrangePrimary
import com.example.ui.theme.BentoPurpleAccent
import com.example.ui.theme.BentoPurpleContainer
import com.example.ui.theme.BentoRoseContainer
import com.example.ui.theme.BentoRoseDark
import com.example.ui.theme.BentoSlateContainer
import com.example.ui.theme.BentoSlateDark
import com.example.ui.theme.BentoTealContainer
import com.example.ui.theme.BentoTealPrimary
import com.example.ui.theme.appColors
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.SignalRed
import com.example.ui.viewmodels.ScreenRoute
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    onNavigate: (ScreenRoute) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val morsePlayer = remember { MorsePlayer(context) }
    
    val todayChallenge = remember { DailyChallengeManager.getTodayChallenge() }
    
    var userGuess by remember { mutableStateOf("") }
    var isSubmitted by remember { mutableStateOf(false) }
    var isCorrect by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    var showAnswer by remember { mutableStateOf(false) }
    var isPlayingSignal by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 0. Daily Morse Challenge Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_daily_challenge"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.4f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(BentoAmberContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Lightbulb,
                                contentDescription = "Daily Challenge",
                                tint = BentoAmberPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Daily Morse Challenge",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = todayChallenge.dateFormatted,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.appColors.primaryAccentContainer)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = todayChallenge.difficulty.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.appColors.onPrimaryAccentContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Morse Code Prompt Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = todayChallenge.morseCode,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                fontSize = 18.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = {
                                if (isPlayingSignal) {
                                    morsePlayer.stop()
                                    isPlayingSignal = false
                                } else {
                                    isPlayingSignal = true
                                    coroutineScope.launch {
                                        morsePlayer.playMorseSequence(
                                            morseCode = todayChallenge.morseCode,
                                            enableAudio = true,
                                            enableFlash = false,
                                            enableVibration = true
                                        )
                                        isPlayingSignal = false
                                    }
                                }
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.appColors.primaryAccentContainer)
                        ) {
                            Icon(
                                imageVector = if (isPlayingSignal) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = "Play Daily Signal",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Interactive Answer Box
                if (!isCorrect) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = userGuess,
                            onValueChange = {
                                userGuess = it
                                isSubmitted = false
                            },
                            placeholder = { Text("Type decoded word...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (userGuess.isNotBlank()) {
                                        isSubmitted = true
                                        isCorrect = DailyChallengeManager.validateAnswer(userGuess, todayChallenge)
                                    }
                                }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.appColors.border
                            )
                        )

                        Button(
                            onClick = {
                                if (userGuess.isNotBlank()) {
                                    isSubmitted = true
                                    isCorrect = DailyChallengeManager.validateAnswer(userGuess, todayChallenge)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(54.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Check")
                        }
                    }
                }

                // Feedback Banner
                if (isSubmitted) {
                    Spacer(modifier = Modifier.height(8.dp))
                    if (isCorrect) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoGreenContainer)
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = "Success", tint = SignalGreen)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "🎉 Correct! You decoded today's word: '${todayChallenge.word}'",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SignalGreen
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoRoseContainer)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "❌ Not quite! Check hint or try again.",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = BentoRoseDark
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Actions (Hint & Reveal)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showHint = !showHint },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Default.HelpOutline, contentDescription = "Hint", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (showHint) "Hide Hint" else "Hint",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }

                        OutlinedButton(
                            onClick = { showAnswer = !showAnswer },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(
                                text = if (showAnswer) "Hide Answer" else "Reveal Answer",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showHint) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            text = "💡 Clue: ${todayChallenge.hint}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                AnimatedVisibility(visible = showAnswer) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            text = "Answer: \"${todayChallenge.word}\"",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // 1. Featured Hero Card: Text to Morse
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_text_to_morse")
                .clickable { onNavigate(ScreenRoute.TextToMorse) },
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(brush = MaterialTheme.appColors.translatorGradient)
                    .padding(22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "REAL-TIME TRANSLATOR",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    fontSize = 10.sp
                                ),
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Text → Morse",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            ),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Instant audio playback & light flash",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = "Text to Morse",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }

        // 2. Bento Grid Row 1: Morse to Text & Audio Decoder
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BentoSquareCard(
                title = "Morse → Text",
                subtitle = "Manual decoder",
                icon = Icons.Default.SwapHoriz,
                containerColor = BentoBlueContainer,
                iconTint = BentoBluePrimary,
                testTag = "card_morse_to_text",
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoute.MorseToText) }
            )

            BentoSquareCard(
                title = "Audio Decoder",
                subtitle = "Mic analyzer",
                icon = Icons.Default.Mic,
                containerColor = BentoOrangeContainer,
                iconTint = BentoOrangePrimary,
                testTag = "card_audio_decoder",
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoute.AudioDecoder) }
            )
        }

        // 3. Bento Grid Row 2: Flashlight & Practice Quiz
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BentoSquareCard(
                title = "Flashlight",
                subtitle = "Optical signal",
                icon = Icons.Default.FlashlightOn,
                containerColor = BentoAmberContainer,
                iconTint = BentoAmberPrimary,
                testTag = "card_flashlight",
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoute.Flashlight) }
            )

            BentoSquareCard(
                title = "Practice Quiz",
                subtitle = "Test skill",
                icon = Icons.Default.Quiz,
                containerColor = BentoGreenContainer,
                iconTint = BentoGreenPrimary,
                testTag = "card_practice_quiz",
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoute.PracticeQuiz) }
            )
        }

        // 4. Wide Feature Banner: Learn Morse Code
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_learn_morse")
                .clickable { onNavigate(ScreenRoute.LearnMorse) },
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, BentoBorderOutline),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(BentoGreenContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "Learn Morse",
                        tint = BentoGreenPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Learn Morse Code",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "65%",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = BentoGreenPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Master letters, digits & mnemonics",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { 0.65f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = BentoGreenPrimary,
                        trackColor = BentoGreenContainer
                    )
                }
            }
        }

        // 5. Bento Grid Row 3: History & Favorites
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BentoSquareCard(
                title = "History",
                subtitle = "Past logs",
                icon = Icons.Default.History,
                containerColor = BentoPurpleContainer,
                iconTint = BentoPurpleAccent,
                badgeText = "LOGS",
                testTag = "card_history",
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoute.History) }
            )

            BentoSquareCard(
                title = "Favorites",
                subtitle = "Saved codes",
                icon = Icons.Default.Star,
                containerColor = BentoRoseContainer,
                iconTint = BentoRoseDark,
                badgeText = "SAVED",
                testTag = "card_favorites",
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoute.Favorites) }
            )
        }

        // 6. Bento Grid Row 4: Settings & About App
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BentoSquareCard(
                title = "Settings",
                subtitle = "Audio & pitch",
                icon = Icons.Default.Settings,
                containerColor = BentoTealContainer,
                iconTint = BentoTealPrimary,
                testTag = "card_settings",
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoute.Settings) }
            )

            BentoSquareCard(
                title = "About App",
                subtitle = "Info & Privacy",
                icon = Icons.Default.Info,
                containerColor = BentoSlateContainer,
                iconTint = BentoSlateDark,
                testTag = "card_about_app",
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoute.About) }
            )
        }
    }
}

@Composable
private fun BentoSquareCard(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    badgeText: String? = null,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val elevation by animateDpAsState(targetValue = if (isPressed) 4.dp else 1.dp, label = "elevation")

    val bg = if (MaterialTheme.appColors.isDark) MaterialTheme.appColors.elevatedCard else containerColor
    val tint = if (MaterialTheme.appColors.isDark) MaterialTheme.appColors.secondaryAccent else iconTint

    Card(
        modifier = modifier
            .height(124.dp)
            .testTag(testTag)
            .clickable(interactionSource = interactionSource, indication = null) { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.appColors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = tint,
                        modifier = Modifier.size(24.dp)
                    )
                }

                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(bg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            ),
                            color = tint
                        )
                    }
                }
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
