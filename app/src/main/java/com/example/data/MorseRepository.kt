package com.example.data

import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class MorseRepository(
    private val dao: MorseDao,
    val preferencesManager: PreferencesManager
) {
    val allHistory: Flow<List<HistoryEntity>> = dao.getAllHistory()
    val favoriteHistory: Flow<List<HistoryEntity>> = dao.getFavorites()
    val completedLessons: Flow<List<LessonProgressEntity>> = dao.getCompletedLessons()
    val quizProgress: Flow<QuizProgressEntity?> = dao.getQuizProgress()

    fun searchHistory(query: String): Flow<List<HistoryEntity>> = dao.searchHistory(query)

    suspend fun saveTranslation(
        input: String,
        output: String,
        type: String,
        isFavorite: Boolean = false
    ): Long {
        if (input.isBlank()) return -1L
        val entity = HistoryEntity(
            textInput = input,
            morseOutput = output,
            type = type,
            isFavorite = isFavorite
        )
        return dao.insertHistory(entity)
    }

    suspend fun toggleFavorite(id: Long, currentFavState: Boolean) {
        dao.updateFavorite(id, !currentFavState)
    }

    suspend fun deleteHistoryItem(id: Long) {
        dao.deleteHistoryById(id)
    }

    suspend fun clearHistory() {
        dao.clearAllHistory()
    }

    suspend fun markLessonCompleted(lessonId: String, category: String) {
        dao.setLessonProgress(LessonProgressEntity(lessonId = lessonId, category = category))
    }

    suspend fun updateQuizProgress(newScore: Int, correct: Int, total: Int, currentProgress: QuizProgressEntity?) {
        val oldHigh = currentProgress?.highScore ?: 0
        val updatedHigh = maxOf(oldHigh, newScore)
        val updatedQuizzes = (currentProgress?.totalQuizzes ?: 0) + 1
        val updatedCorrect = (currentProgress?.totalCorrect ?: 0) + correct
        val updatedTotal = (currentProgress?.totalQuestions ?: 0) + total

        val entity = QuizProgressEntity(
            id = 1,
            highScore = updatedHigh,
            totalQuizzes = updatedQuizzes,
            totalCorrect = updatedCorrect,
            totalQuestions = updatedTotal
        )
        dao.saveQuizProgress(entity)
    }

    fun exportHistoryToJson(items: List<HistoryEntity>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("textInput", item.textInput)
            obj.put("morseOutput", item.morseOutput)
            obj.put("type", item.type)
            obj.put("timestamp", item.timestamp)
            obj.put("isFavorite", item.isFavorite)
            array.put(obj)
        }
        return array.toString(2)
    }

    suspend fun importHistoryFromJson(jsonString: String): Int {
        var importedCount = 0
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val textInput = obj.optString("textInput", "")
                val morseOutput = obj.optString("morseOutput", "")
                val type = obj.optString("type", "TEXT_TO_MORSE")
                val timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                val isFavorite = obj.optBoolean("isFavorite", false)

                if (textInput.isNotBlank() && morseOutput.isNotBlank()) {
                    val entity = HistoryEntity(
                        textInput = textInput,
                        morseOutput = morseOutput,
                        type = type,
                        timestamp = timestamp,
                        isFavorite = isFavorite
                    )
                    dao.insertHistory(entity)
                    importedCount++
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return importedCount
    }
}
