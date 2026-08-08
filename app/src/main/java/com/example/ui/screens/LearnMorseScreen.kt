package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.morse.MorseEngine
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.SignalGreen
import com.example.ui.viewmodels.LearnQuizViewModel

data class LessonItem(
    val id: String,
    val title: String,
    val morse: String,
    val category: String,
    val mnemonicTip: String
)

@Composable
fun LearnMorseScreen(
    viewModel: LearnQuizViewModel
) {
    val completedLessons by viewModel.completedLessons.collectAsState()

    val categories = listOf("Alphabet", "Numbers", "Symbols", "Words", "Emergency")
    var selectedCategory by remember { mutableStateOf("Alphabet") }

    val allLessons = remember {
        val list = mutableListOf<LessonItem>()

        // Alphabet
        ('A'..'Z').forEach { c ->
            val morse = MorseEngine.getMorseForChar(c) ?: ""
            val tip = when (c) {
                'A' -> "A = Alpha (.-)"
                'B' -> "B = B-a-d-d-y (-...)"
                'E' -> "E = Single dot (.)"
                'S' -> "S = Three dots (...)"
                'O' -> "O = Three dashes (---)"
                'T' -> "T = Single dash (-)"
                else -> "Listen closely to the dot/dash cadence for $c"
            }
            list.add(LessonItem("CHAR_$c", c.toString(), morse, "Alphabet", tip))
        }

        // Numbers
        ('0'..'9').forEach { n ->
            val morse = MorseEngine.getMorseForChar(n) ?: ""
            list.add(LessonItem("NUM_$n", n.toString(), morse, "Numbers", "Numbers always have 5 symbols"))
        }

        // Symbols
        listOf('.', ',', '?', '!', '/', '@').forEach { s ->
            val morse = MorseEngine.getMorseForChar(s) ?: ""
            list.add(LessonItem("SYM_$s", s.toString(), morse, "Symbols", "Punctuation signal rhythm"))
        }

        // Words
        listOf("SOS", "OK", "YES", "NO", "HELP").forEach { w ->
            val morse = MorseEngine.textToMorse(w)
            list.add(LessonItem("WORD_$w", w, morse, "Words", "Common Morse shorthand"))
        }

        // Emergency
        listOf("CQD", "MAYDAY", "SOS", "DISTRESS").forEach { e ->
            val morse = MorseEngine.textToMorse(e)
            list.add(LessonItem("EMG_$e", e, morse, "Emergency", "Priority life-safety signal"))
        }

        list
    }

    val filteredLessons = allLessons.filter { it.category == selectedCategory }
    val completedCount = completedLessons.size
    val totalLessonsCount = allLessons.size
    val progressRatio = if (totalLessonsCount > 0) completedCount.toFloat() / totalLessonsCount else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Progress Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Overall Master Progress",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "$completedCount / $totalLessonsCount Completed",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = AmberAccent
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { progressRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = AmberAccent,
                    trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                )
            }
        }

        // Category Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("chip_$cat"),
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        // Lessons List
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredLessons) { lesson ->
                val isDone = completedLessons.contains(lesson.id)

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lesson.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {
                                Text(
                                    text = lesson.morse,
                                    fontFamily = FontFamily.Monospace,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Lightbulb,
                                        contentDescription = "Tip",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = lesson.mnemonicTip,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.playAudio(lesson.morse) },
                                modifier = Modifier.testTag("play_lesson_${lesson.id}")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Play Sound", tint = MaterialTheme.colorScheme.primary)
                            }

                            IconButton(
                                onClick = {
                                    viewModel.markLessonCompleted(lesson.id, lesson.category)
                                },
                                modifier = Modifier.testTag("check_lesson_${lesson.id}")
                            ) {
                                Icon(
                                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                                    contentDescription = "Mark Complete",
                                    tint = if (isDone) SignalGreen else MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
