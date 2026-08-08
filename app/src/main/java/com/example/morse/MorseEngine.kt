package com.example.morse

data class MorseDecodeResult(
    val text: String,
    val invalidCodes: List<String> = emptyList(),
    val hasError: Boolean = false
)

object MorseEngine {

    private val charToMorse = mapOf(
        'A' to ".-",    'B' to "-...",  'C' to "-.-.",  'D' to "-..",   'E' to ".",
        'F' to "..-.",  'G' to "--.",   'H' to "....",  'I' to "..",    'J' to ".---",
        'K' to "-.-",   'L' to ".-..",  'M' to "--",    'N' to "-.",    'O' to "---",
        'P' to ".--.",  'Q' to "--.-",  'R' to ".-.",   'S' to "...",   'T' to "-",
        'U' to "..-",   'V' to "...-",  'W' to ".--",   'X' to "-..-",  'Y' to "-.--",
        'Z' to "--..",

        '0' to "-----", '1' to ".----", '2' to "..---", '3' to "...--", '4' to "....-",
        '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..", '9' to "----.",

        '.' to ".-.-.-", ',' to "--..--", '?' to "..--..", '\'' to ".----.", '!' to "-.-.--",
        '/' to "-..-.",  '(' to "-.--.",  ')' to "-.--.-", '&' to ".-...",  ':' to "---...",
        ';' to "-.-.-.", '=' to "-...-",  '+' to ".-.-.",  '-' to "-....-", '_' to "..--.-",
        '"' to ".-..-.", '$' to "...-..-",'@' to ".--.-."
    )

    private val morseToChar: Map<String, Char> = charToMorse.entries.associate { (k, v) -> v to k }

    fun textToMorse(input: String): String {
        if (input.isBlank()) return ""
        val lines = input.trim().split("\n")
        return lines.joinToString("\n") { line ->
            val words = line.trim().uppercase().split(Regex("\\s+"))
            words.joinToString(" / ") { word ->
                word.mapNotNull { charToMorse[it] }.joinToString(" ")
            }
        }
    }

    fun morseToText(input: String): MorseDecodeResult {
        if (input.isBlank()) return MorseDecodeResult("")
        
        val lines = input.trim().split("\n")
        val invalidList = mutableListOf<String>()
        var errorFound = false

        val decodedLines = lines.map { line ->
            val wordTokens = line.trim().split(Regex("\\s*/\\s*|\\s{3,}"))
            val decodedWords = wordTokens.map { word ->
                val charTokens = word.trim().split(Regex("\\s+"))
                charTokens.map { token ->
                    val cleanedToken = token.trim()
                    if (cleanedToken.isEmpty()) ""
                    else {
                        val foundChar = morseToChar[cleanedToken]
                        if (foundChar != null) {
                            foundChar.toString()
                        } else {
                            invalidList.add(cleanedToken)
                            errorFound = true
                            "[$cleanedToken?]"
                        }
                    }
                }.joinToString("")
            }
            decodedWords.joinToString(" ")
        }

        return MorseDecodeResult(
            text = decodedLines.joinToString("\n"),
            invalidCodes = invalidList.distinct(),
            hasError = errorFound
        )
    }

    fun getMorseForChar(char: Char): String? = charToMorse[char.uppercaseChar()]

    fun getAllDictionary(): Map<Char, String> = charToMorse
}
