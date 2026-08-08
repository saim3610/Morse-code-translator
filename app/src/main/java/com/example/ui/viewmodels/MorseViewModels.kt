package com.example.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppThemeMode
import com.example.data.HistoryEntity
import com.example.data.MorseDatabase
import com.example.data.MorseRepository
import com.example.data.PreferencesManager
import com.example.data.QuizProgressEntity
import com.example.data.UserPreferences
import com.example.morse.AudioMorseDecoder
import com.example.morse.MorseDecodeResult
import com.example.morse.MorseEngine
import com.example.morse.MorsePlayer
import com.example.morse.QuizChallenge
import com.example.morse.QuizDifficulty
import com.example.morse.QuizEngine
import com.example.morse.QuizMode
import com.example.morse.QuizState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class ScreenRoute(val route: String) {
    object Splash : ScreenRoute("splash")
    object Onboarding : ScreenRoute("onboarding")
    object Dashboard : ScreenRoute("dashboard")
    object TextToMorse : ScreenRoute("text_to_morse")
    object MorseToText : ScreenRoute("morse_to_text")
    object AudioDecoder : ScreenRoute("audio_decoder")
    object Flashlight : ScreenRoute("flashlight")
    object LearnMorse : ScreenRoute("learn_morse")
    object PracticeQuiz : ScreenRoute("practice_quiz")
    object History : ScreenRoute("history")
    object Favorites : ScreenRoute("favorites")
    object Settings : ScreenRoute("settings")
    object About : ScreenRoute("about")
    object PrivacyPolicy : ScreenRoute("privacy_policy")

    companion object {
        fun fromRoute(route: String?): ScreenRoute {
            return when (route) {
                Splash.route -> Splash
                Onboarding.route -> Onboarding
                TextToMorse.route -> TextToMorse
                MorseToText.route -> MorseToText
                AudioDecoder.route -> AudioDecoder
                Flashlight.route -> Flashlight
                LearnMorse.route -> LearnMorse
                PracticeQuiz.route -> PracticeQuiz
                History.route -> History
                Favorites.route -> Favorites
                Settings.route -> Settings
                About.route -> About
                PrivacyPolicy.route -> PrivacyPolicy
                else -> Dashboard
            }
        }
    }
}

class MorseMainViewModel(application: Application) : AndroidViewModel(application) {

    val repository: MorseRepository
    val player: MorsePlayer

    init {
        val db = MorseDatabase.getDatabase(application)
        val prefsManager = PreferencesManager(application)
        repository = MorseRepository(db.morseDao(), prefsManager)
        player = MorsePlayer(application)
    }

    val userPreferences: StateFlow<UserPreferences> = repository.preferencesManager.userPreferences

    // Current Screen / Tab
    private val _currentRoute = MutableStateFlow<ScreenRoute>(ScreenRoute.Dashboard)
    val currentRoute: StateFlow<ScreenRoute> = _currentRoute.asStateFlow()

    fun navigateTo(route: ScreenRoute) {
        _currentRoute.value = route
    }

    // Text to Morse State
    val textToMorseInput = MutableStateFlow("")
    val textToMorseOutput = MutableStateFlow("")

    fun onTextInputChanged(text: String) {
        textToMorseInput.value = text
        textToMorseOutput.value = MorseEngine.textToMorse(text)
    }

    fun playTextToMorse(onProgress: (Int) -> Unit = {}) {
        val code = textToMorseOutput.value
        val prefs = userPreferences.value
        if (code.isBlank()) return
        
        viewModelScope.launch {
            player.playMorseSequence(
                morseCode = code,
                dotDurationMs = prefs.dotSpeedMs,
                frequencyHz = prefs.toneFrequencyHz,
                enableAudio = prefs.soundEnabled,
                enableFlash = true,
                enableVibration = prefs.vibrationEnabled,
                onProgress = onProgress
            )
            // Auto save to history
            if (textToMorseInput.value.isNotBlank()) {
                repository.saveTranslation(
                    input = textToMorseInput.value,
                    output = code,
                    type = "TEXT_TO_MORSE"
                )
            }
        }
    }

    fun playVibrationOnly(onProgress: (Int) -> Unit = {}) {
        val code = textToMorseOutput.value
        val prefs = userPreferences.value
        if (code.isBlank()) return

        viewModelScope.launch {
            player.playMorseSequence(
                morseCode = code,
                dotDurationMs = prefs.dotSpeedMs,
                frequencyHz = prefs.toneFrequencyHz,
                enableAudio = false,
                enableFlash = false,
                enableVibration = true,
                onProgress = onProgress
            )
        }
    }

    fun vibrateSymbol(isDash: Boolean) {
        val prefs = userPreferences.value
        player.vibrateSingleSymbol(isDash = isDash, enableVibration = prefs.vibrationEnabled)
    }

    // Morse to Text State
    val morseToTextInput = MutableStateFlow("")
    val morseToTextResult = MutableStateFlow(MorseDecodeResult(""))

    fun onMorseInputChanged(morse: String) {
        morseToTextInput.value = morse
        val result = MorseEngine.morseToText(morse)
        morseToTextResult.value = result
    }

    fun appendMorseSymbol(symbol: String) {
        val current = morseToTextInput.value
        val updated = current + symbol
        onMorseInputChanged(updated)
    }

    fun backspaceMorse() {
        val current = morseToTextInput.value
        if (current.isNotEmpty()) {
            onMorseInputChanged(current.dropLast(1))
        }
    }

    fun saveMorseToTextTranslation() {
        val input = morseToTextInput.value
        val output = morseToTextResult.value.text
        if (input.isNotBlank() && output.isNotBlank()) {
            viewModelScope.launch {
                repository.saveTranslation(
                    input = input,
                    output = output,
                    type = "MORSE_TO_TEXT"
                )
            }
        }
    }

    // History and Favorites
    val historyList: StateFlow<List<HistoryEntity>> = repository.allHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoritesList: StateFlow<List<HistoryEntity>> = repository.favoriteHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun toggleFavorite(item: HistoryEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(item.id, item.isFavorite)
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteHistoryItem(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun exportHistoryToJson(): String {
        return repository.exportHistoryToJson(historyList.value)
    }

    suspend fun importHistoryFromJson(jsonString: String): Int {
        return repository.importHistoryFromJson(jsonString)
    }

    fun stopPlayback() {
        player.stop()
    }
}

class AudioDecoderViewModel(application: Application) : AndroidViewModel(application) {
    val audioDecoder = AudioMorseDecoder(application)

    val isRecording = audioDecoder.isRecording
    val audioEnergy = audioDecoder.audioEnergy
    val detectedMorse = audioDecoder.detectedMorse
    val decodedText = audioDecoder.decodedText

    val sensitivity = MutableStateFlow(0.08f)

    private var recordJob: Job? = null

    fun toggleRecording() {
        if (isRecording.value) {
            stopRecording()
        } else {
            startRecording()
        }
    }

    fun startRecording() {
        recordJob?.cancel()
        recordJob = viewModelScope.launch {
            audioDecoder.startListening(sensitivityThreshold = sensitivity.value)
        }
    }

    fun stopRecording() {
        recordJob?.cancel()
        audioDecoder.stop()
    }

    fun clear() {
        audioDecoder.clear()
    }

    override fun onCleared() {
        super.onCleared()
        audioDecoder.stop()
    }
}

data class QuizQuestion(
    val prompt: String,
    val correctAnswer: String,
    val options: List<String>,
    val mode: String // "LETTER_TO_MORSE", "MORSE_TO_LETTER"
)

class LearnQuizViewModel(application: Application) : AndroidViewModel(application) {
    private val db = MorseDatabase.getDatabase(application)
    private val repo = MorseRepository(db.morseDao(), PreferencesManager(application))
    val player = MorsePlayer(application)
    val quizEngine = QuizEngine()

    val completedLessons: StateFlow<List<String>> = repo.completedLessons
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        ).let { flow ->
            MutableStateFlow<List<String>>(emptyList())
        }

    val quizProgress: StateFlow<QuizProgressEntity?> = repo.quizProgress.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Quiz State powered by QuizEngine
    val quizState = MutableStateFlow(QuizState())
    val quizActive = MutableStateFlow(false)
    val currentQuestionIndex = MutableStateFlow(0)
    val totalQuestionsCount = 10
    val challenges = MutableStateFlow<List<QuizChallenge>>(emptyList())
    val selectedOption = MutableStateFlow<String?>(null)
    val isAnswerChecked = MutableStateFlow(false)
    val reviewAnswers = MutableStateFlow<List<Pair<QuizChallenge, String>>>(emptyList())
    val timeLeftSeconds = MutableStateFlow(30)
    private var timerJob: Job? = null

    // Backward compatibility for existing UI
    val score = MutableStateFlow(0)
    val questions = MutableStateFlow<List<QuizQuestion>>(emptyList())

    fun markLessonCompleted(lessonId: String, category: String) {
        viewModelScope.launch {
            repo.markLessonCompleted(lessonId, category)
        }
    }

    fun startNewQuiz(modeString: String = "MIXED", isTimed: Boolean = false, difficulty: QuizDifficulty = QuizDifficulty.EASY) {
        val mode = when (modeString) {
            "LETTER_TO_MORSE" -> QuizMode.LETTER_TO_MORSE
            "MORSE_TO_LETTER" -> QuizMode.MORSE_TO_LETTER
            "WORD_TO_MORSE" -> QuizMode.WORD_TO_MORSE
            "MORSE_TO_WORD" -> QuizMode.MORSE_TO_WORD
            "AUDIO_MORSE" -> QuizMode.AUDIO_MORSE
            else -> QuizMode.MIXED
        }

        val generatedChallenges = quizEngine.generateQuizSet(
            count = totalQuestionsCount,
            mode = mode,
            difficulty = difficulty
        )

        challenges.value = generatedChallenges
        questions.value = generatedChallenges.map { challenge ->
            QuizQuestion(
                prompt = challenge.prompt,
                correctAnswer = challenge.correctAnswer,
                options = challenge.options,
                mode = challenge.mode.name
            )
        }

        quizState.value = quizEngine.resetState().copy(
            currentChallenge = generatedChallenges.firstOrNull()
        )
        currentQuestionIndex.value = 0
        score.value = 0
        selectedOption.value = null
        isAnswerChecked.value = false
        reviewAnswers.value = emptyList()
        quizActive.value = true

        if (isTimed) {
            startTimer()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timeLeftSeconds.value = 30
        timerJob = viewModelScope.launch {
            while (timeLeftSeconds.value > 0 && quizActive.value) {
                delay(1000)
                timeLeftSeconds.value -= 1
            }
            if (timeLeftSeconds.value == 0) {
                finishQuiz()
            }
        }
    }

    fun selectAnswer(option: String) {
        if (isAnswerChecked.value) return
        selectedOption.value = option
        isAnswerChecked.value = true

        val currentChallenge = challenges.value.getOrNull(currentQuestionIndex.value) ?: return
        val updatedState = quizEngine.processAnswer(
            userAnswer = option,
            challenge = currentChallenge,
            currentState = quizState.value
        )

        quizState.value = updatedState
        score.value = updatedState.score

        reviewAnswers.value = reviewAnswers.value + Pair(currentChallenge, option)
    }

    fun nextQuestion() {
        if (currentQuestionIndex.value + 1 < challenges.value.size) {
            currentQuestionIndex.value += 1
            val nextChallenge = challenges.value[currentQuestionIndex.value]
            quizState.value = quizState.value.copy(
                currentChallenge = nextChallenge,
                isAnswerChecked = false
            )
            selectedOption.value = null
            isAnswerChecked.value = false
        } else {
            finishQuiz()
        }
    }

    fun finishQuiz() {
        timerJob?.cancel()
        quizActive.value = false
        val currentState = quizState.value
        val finalScore = currentState.score
        val correctCount = currentState.correctCount
        
        viewModelScope.launch {
            repo.updateQuizProgress(
                newScore = finalScore,
                correct = correctCount,
                total = challenges.value.size,
                currentProgress = quizProgress.value
            )
        }
    }

    fun playAudio(morseOrText: String) {
        val morse = if (morseOrText.contains(".") || morseOrText.contains("-")) morseOrText else MorseEngine.textToMorse(morseOrText)
        viewModelScope.launch {
            player.playMorseSequence(morseCode = morse, enableFlash = false, enableVibration = false)
        }
    }
}
