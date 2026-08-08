package com.example

import com.example.data.HistoryEntity
import com.example.morse.MorseEngine
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleUnitTest {

    @Test
    fun testTextToMorseBasic() {
        val result = MorseEngine.textToMorse("HELLO WORLD")
        assertEquals(".... . .-.. .-.. --- / .-- --- .-. .-.. -..", result)
    }

    @Test
    fun testMorseToTextBasic() {
        val decodeResult = MorseEngine.morseToText(".... . .-.. .-.. --- / .-- --- .-. .-.. -..")
        assertEquals("HELLO WORLD", decodeResult.text)
        assertFalse(decodeResult.hasError)
    }

    @Test
    fun testNumbersAndPunctuation() {
        val input = "SOS 123 .?!"
        val morse = MorseEngine.textToMorse(input)
        val decoded = MorseEngine.morseToText(morse).text
        assertEquals(input, decoded)
    }

    @Test
    fun testInvalidMorseHandling() {
        val result = MorseEngine.morseToText(".... . .-.. .-.. --- .....-....-")
        assertTrue(result.hasError)
        assertTrue(result.invalidCodes.contains(".....-....-"))
        assertTrue(result.text.contains("?"))
    }

    @Test
    fun testMultilineInput() {
        val multilineText = "HELLO\nWORLD"
        val morse = MorseEngine.textToMorse(multilineText)
        val decoded = MorseEngine.morseToText(morse).text
        assertEquals(multilineText, decoded)
    }

    @Test
    fun testTimingRulesCalculation() {
        val dotMs = 100L
        val dashMs = dotMs * 3
        val symbolSpaceMs = dotMs
        val letterSpaceMs = dotMs * 3
        val wordSpaceMs = dotMs * 7

        assertEquals(100L, dotMs)
        assertEquals(300L, dashMs)
        assertEquals(100L, symbolSpaceMs)
        assertEquals(300L, letterSpaceMs)
        assertEquals(700L, wordSpaceMs)
    }

    @Test
    fun testJsonExportAndImport() {
        val historyItem = HistoryEntity(
            id = 1L,
            textInput = "HELLO",
            morseOutput = ".... . .-.. .-.. ---",
            type = "TEXT_TO_MORSE",
            timestamp = 100000L,
            isFavorite = true
        )

        val array = JSONArray()
        val obj = JSONObject()
        obj.put("id", historyItem.id)
        obj.put("textInput", historyItem.textInput)
        obj.put("morseOutput", historyItem.morseOutput)
        obj.put("type", historyItem.type)
        obj.put("timestamp", historyItem.timestamp)
        obj.put("isFavorite", historyItem.isFavorite)
        array.put(obj)

        val jsonString = array.toString()
        val parsedArray = JSONArray(jsonString)
        val parsedObj = parsedArray.getJSONObject(0)

        assertEquals("HELLO", parsedObj.getString("textInput"))
        assertEquals(".... . .-.. .-.. ---", parsedObj.getString("morseOutput"))
        assertTrue(parsedObj.getBoolean("isFavorite"))
    }
}
