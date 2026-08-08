package com.example.morse

import java.util.UUID

enum class QuizMode {
    LETTER_TO_MORSE,
    MORSE_TO_LETTER,
    WORD_TO_MORSE,
    MORSE_TO_WORD,
    AUDIO_MORSE,
    MIXED
}

enum class QuizDifficulty {
    EASY,
    MEDIUM,
    HARD
}

data class QuizChallenge(
    val id: String = UUID.randomUUID().toString(),
    val prompt: String,
    val correctAnswer: String,
    val options: List<String>,
    val mode: QuizMode,
    val difficulty: QuizDifficulty,
    val audioMorseSequence: String? = null,
    val explanation: String = ""
)

data class ValidationResult(
    val isCorrect: Boolean,
    val userAnswer: String,
    val expectedAnswer: String,
    val basePoints: Int,
    val streakBonus: Int,
    val totalPointsEarned: Int,
    val newStreak: Int,
    val explanation: String
)

data class QuizState(
    val score: Int = 0,
    val streak: Int = 0,
    val maxStreak: Int = 0,
    val correctCount: Int = 0,
    val totalAttempted: Int = 0,
    val accuracyPercentage: Float = 0f,
    val currentChallenge: QuizChallenge? = null,
    val isAnswerChecked: Boolean = false,
    val lastValidationResult: ValidationResult? = null
)

class QuizEngine {

    companion object {
        private val EASY_WORDS = listOf("CAT", "DOG", "KEY", "SOS", "DOT", "DASH", "RADIO", "CODE", "HELP", "HAM")
        private val MEDIUM_WORDS = listOf("MORSE", "SIGNAL", "BEACON", "PULSE", "TELECOM", "WAVE", "AUDIO", "SENDER")
        private val HARD_WORDS = listOf("TRANSMIT", "RECEIVER", "AMPLITUDE", "TELEGRAPH", "FREQUENCY", "SATELLITE")

        // Standard Morse normalize function (handles Unicode dots/dashes and whitespace)
        fun normalizeMorse(input: String): String {
            return input.trim()
                .replace('•', '.')
                .replace('·', '.')
                .replace('—', '-')
                .replace('–', '-')
                .replace('_', '-')
                .replace(Regex("\\s+"), " ")
        }

        // Standard Text normalize function
        fun normalizeText(input: String): String {
            return input.trim().uppercase()
        }
    }

    /**
     * Generates a single Morse challenge based on requested mode and difficulty.
     */
    fun generateChallenge(
        mode: QuizMode = QuizMode.MIXED,
        difficulty: QuizDifficulty = QuizDifficulty.EASY
    ): QuizChallenge {
        val selectedMode = if (mode == QuizMode.MIXED) {
            val availableModes = listOf(
                QuizMode.LETTER_TO_MORSE,
                QuizMode.MORSE_TO_LETTER,
                QuizMode.WORD_TO_MORSE,
                QuizMode.MORSE_TO_WORD,
                QuizMode.AUDIO_MORSE
            )
            availableModes.random()
        } else {
            mode
        }

        return when (selectedMode) {
            QuizMode.LETTER_TO_MORSE -> createCharacterChallenge(isLetterToMorse = true, difficulty = difficulty)
            QuizMode.MORSE_TO_LETTER -> createCharacterChallenge(isLetterToMorse = false, difficulty = difficulty)
            QuizMode.WORD_TO_MORSE -> createWordChallenge(isWordToMorse = true, difficulty = difficulty)
            QuizMode.MORSE_TO_WORD -> createWordChallenge(isWordToMorse = false, difficulty = difficulty)
            QuizMode.AUDIO_MORSE -> createAudioChallenge(difficulty = difficulty)
            QuizMode.MIXED -> createCharacterChallenge(isLetterToMorse = true, difficulty = difficulty)
        }
    }

    /**
     * Generates a list of [count] unique challenges.
     */
    fun generateQuizSet(
        count: Int = 10,
        mode: QuizMode = QuizMode.MIXED,
        difficulty: QuizDifficulty = QuizDifficulty.EASY
    ): List<QuizChallenge> {
        return List(count) { generateChallenge(mode, difficulty) }
    }

    /**
     * Validates user answer against the expected answer and calculates points with streak bonuses.
     */
    fun validateAnswer(
        userAnswer: String,
        challenge: QuizChallenge,
        currentStreak: Int
    ): ValidationResult {
        val normalizedUser = when (challenge.mode) {
            QuizMode.LETTER_TO_MORSE, QuizMode.WORD_TO_MORSE -> normalizeMorse(userAnswer)
            else -> normalizeText(userAnswer)
        }

        val normalizedExpected = when (challenge.mode) {
            QuizMode.LETTER_TO_MORSE, QuizMode.WORD_TO_MORSE -> normalizeMorse(challenge.correctAnswer)
            else -> normalizeText(challenge.correctAnswer)
        }

        val isCorrect = normalizedUser == normalizedExpected

        return if (isCorrect) {
            val newStreak = currentStreak + 1
            val basePoints = when (challenge.difficulty) {
                QuizDifficulty.EASY -> 10
                QuizDifficulty.MEDIUM -> 15
                QuizDifficulty.HARD -> 25
            }
            val streakBonus = (newStreak - 1) * 2 // +2 points per streak level
            val totalPoints = basePoints + streakBonus

            ValidationResult(
                isCorrect = true,
                userAnswer = userAnswer,
                expectedAnswer = challenge.correctAnswer,
                basePoints = basePoints,
                streakBonus = streakBonus,
                totalPointsEarned = totalPoints,
                newStreak = newStreak,
                explanation = "Correct! ${challenge.explanation}"
            )
        } else {
            ValidationResult(
                isCorrect = false,
                userAnswer = userAnswer,
                expectedAnswer = challenge.correctAnswer,
                basePoints = 0,
                streakBonus = 0,
                totalPointsEarned = 0,
                newStreak = 0,
                explanation = "Incorrect. Expected '${challenge.correctAnswer}'. ${challenge.explanation}"
            )
        }
    }

    /**
     * Helper to process an answer update and return the updated [QuizState].
     */
    fun processAnswer(
        userAnswer: String,
        challenge: QuizChallenge,
        currentState: QuizState
    ): QuizState {
        val result = validateAnswer(userAnswer, challenge, currentState.streak)
        val newCorrectCount = if (result.isCorrect) currentState.correctCount + 1 else currentState.correctCount
        val newTotal = currentState.totalAttempted + 1
        val newScore = currentState.score + result.totalPointsEarned
        val newStreak = result.newStreak
        val newMaxStreak = maxOf(currentState.maxStreak, newStreak)
        val accuracy = (newCorrectCount.toFloat() / newTotal.coerceAtLeast(1)) * 100f

        return currentState.copy(
            score = newScore,
            streak = newStreak,
            maxStreak = newMaxStreak,
            correctCount = newCorrectCount,
            totalAttempted = newTotal,
            accuracyPercentage = accuracy,
            isAnswerChecked = true,
            lastValidationResult = result
        )
    }

    /**
     * Resets quiz state back to initial values.
     */
    fun resetState(): QuizState = QuizState()

    // --- Private Helper Challenge Builders ---

    private fun getDictionaryForDifficulty(difficulty: QuizDifficulty): Map<Char, String> {
        val allDict = MorseEngine.getAllDictionary()
        return when (difficulty) {
            QuizDifficulty.EASY -> allDict.filter { it.key.isLetter() }
            QuizDifficulty.MEDIUM -> allDict.filter { it.key.isLetterOrDigit() }
            QuizDifficulty.HARD -> allDict
        }
    }

    private fun createCharacterChallenge(
        isLetterToMorse: Boolean,
        difficulty: QuizDifficulty
    ): QuizChallenge {
        val dict = getDictionaryForDifficulty(difficulty)
        val targetEntry = dict.entries.shuffled().first()
        val char = targetEntry.key
        val morse = targetEntry.value

        val prompt = if (isLetterToMorse) char.toString() else morse
        val correctAnswer = if (isLetterToMorse) morse else char.toString()

        // Distractor options
        val otherEntries = dict.entries.filter { it.key != char }.shuffled().take(3)
        val wrongAnswers = otherEntries.map { if (isLetterToMorse) it.value else it.key.toString() }
        val options = (wrongAnswers + correctAnswer).shuffled()

        val mode = if (isLetterToMorse) QuizMode.LETTER_TO_MORSE else QuizMode.MORSE_TO_LETTER
        val explanation = "'$char' in Morse code is '$morse'"

        return QuizChallenge(
            prompt = prompt,
            correctAnswer = correctAnswer,
            options = options,
            mode = mode,
            difficulty = difficulty,
            explanation = explanation
        )
    }

    private fun createWordChallenge(
        isWordToMorse: Boolean,
        difficulty: QuizDifficulty
    ): QuizChallenge {
        val wordList = when (difficulty) {
            QuizDifficulty.EASY -> EASY_WORDS
            QuizDifficulty.MEDIUM -> MEDIUM_WORDS
            QuizDifficulty.HARD -> HARD_WORDS
        }

        val targetWord = wordList.random()
        val morseWord = MorseEngine.textToMorse(targetWord)

        val prompt = if (isWordToMorse) targetWord else morseWord
        val correctAnswer = if (isWordToMorse) morseWord else targetWord

        // Distractor options
        val otherWords = wordList.filter { it != targetWord }.shuffled().take(3)
        val wrongAnswers = otherWords.map { if (isWordToMorse) MorseEngine.textToMorse(it) else it }
        val options = (wrongAnswers + correctAnswer).shuffled()

        val mode = if (isWordToMorse) QuizMode.WORD_TO_MORSE else QuizMode.MORSE_TO_WORD
        val explanation = "Word '$targetWord' encodes to '$morseWord'"

        return QuizChallenge(
            prompt = prompt,
            correctAnswer = correctAnswer,
            options = options,
            mode = mode,
            difficulty = difficulty,
            explanation = explanation
        )
    }

    private fun createAudioChallenge(difficulty: QuizDifficulty): QuizChallenge {
        val dict = getDictionaryForDifficulty(difficulty)
        val targetEntry = dict.entries.shuffled().first()
        val char = targetEntry.key
        val morse = targetEntry.value

        val options = (dict.keys.filter { it != char }.shuffled().take(3).map { it.toString() } + char.toString()).shuffled()

        return QuizChallenge(
            prompt = "Listen to audio & decode character:",
            correctAnswer = char.toString(),
            options = options,
            mode = QuizMode.AUDIO_MORSE,
            difficulty = difficulty,
            audioMorseSequence = morse,
            explanation = "The audio signal translates to '$char' ($morse)"
        )
    }
}
