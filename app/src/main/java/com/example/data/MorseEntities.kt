package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "translation_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val textInput: String,
    val morseOutput: String,
    val type: String, // "TEXT_TO_MORSE", "MORSE_TO_TEXT", "AUDIO_DECODER", "FLASHLIGHT"
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String, // e.g. "CHAR_A", "NUM_1", "SYM_PERIOD"
    val category: String,
    val isCompleted: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_progress")
data class QuizProgressEntity(
    @PrimaryKey val id: Int = 1,
    val highScore: Int = 0,
    val totalQuizzes: Int = 0,
    val totalCorrect: Int = 0,
    val totalQuestions: Int = 0
)
