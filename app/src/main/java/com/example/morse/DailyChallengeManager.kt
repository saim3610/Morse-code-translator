package com.example.morse

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DailyWord(
    val word: String,
    val hint: String,
    val difficulty: String
)

data class DailyChallenge(
    val dateFormatted: String,
    val word: String,
    val morseCode: String,
    val hint: String,
    val difficulty: String,
    val dayNumber: Int
)

object DailyChallengeManager {

    private val WORD_POOL = listOf(
        DailyWord("BEACON", "A location signal or guiding light", "Easy"),
        DailyWord("SIGNAL", "A transmitted message wave", "Easy"),
        DailyWord("TELEGRAPH", "An early long-distance communications system", "Medium"),
        DailyWord("SOS", "Universal international distress signal", "Easy"),
        DailyWord("FREQUENCY", "The rate per second of a radio wave", "Hard"),
        DailyWord("AMPLITUDE", "The peak signal strength of a wave", "Hard"),
        DailyWord("SATELLITE", "An orbiting radio relay station", "Medium"),
        DailyWord("NAVIGATOR", "One who charts a course across sea or sky", "Medium"),
        DailyWord("TRANSMITTER", "Equipment that sends out radio signals", "Medium"),
        DailyWord("RECEIVER", "Equipment that captures incoming signals", "Medium"),
        DailyWord("RESONANCE", "Vibrational response at a natural frequency", "Hard"),
        DailyWord("SPECTRUM", "The range of electromagnetic frequencies", "Medium"),
        DailyWord("PULSE", "A short burst of electrical or audio signal", "Easy"),
        DailyWord("HARMONIC", "A wave frequency that is an integer multiple", "Hard"),
        DailyWord("HERTZ", "The unit of signal frequency in cycles per second", "Easy"),
        DailyWord("DISCOVERY", "The act or process of finding something new", "Medium"),
        DailyWord("EXPLORER", "A person who searches unfamiliar territory", "Medium"),
        DailyWord("WAVELENGTH", "The distance between wave crests", "Hard")
    )

    /**
     * Gets today's deterministic daily challenge based on system date.
     */
    fun getTodayChallenge(): DailyChallenge {
        val calendar = Calendar.getInstance()
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val year = calendar.get(Calendar.YEAR)
        
        // Deterministic seed formula based on date
        val seed = dayOfYear + (year * 365)
        val wordIndex = Math.abs(seed) % WORD_POOL.size
        val selectedWord = WORD_POOL[wordIndex]

        val dateFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
        val dateString = dateFormat.format(Date())
        val morse = MorseEngine.textToMorse(selectedWord.word)

        return DailyChallenge(
            dateFormatted = dateString,
            word = selectedWord.word,
            morseCode = morse,
            hint = selectedWord.hint,
            difficulty = selectedWord.difficulty,
            dayNumber = dayOfYear
        )
    }

    /**
     * Validates user answer ignoring case and surrounding whitespace.
     */
    fun validateAnswer(userInput: String, challenge: DailyChallenge): Boolean {
        return userInput.trim().equals(challenge.word, ignoreCase = true)
    }
}
