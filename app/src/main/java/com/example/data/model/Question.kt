package com.example.data.model

import kotlin.math.min

enum class QuestionType(val displayName: String, val code: String) {
    MCQ("Multiple Choice", "MCQ"),
    SATA("Select All That Apply", "SATA"),
    FILL_BLANK("Fill in the Blank", "FILL_BLANK")
}

data class QuestionOption(
    val id: String,
    val text: String
)

data class Question(
    val id: String,
    val text: String,
    val type: QuestionType,
    val options: List<QuestionOption> = emptyList(),
    val correctAnswers: List<String>, // Option IDs for MCQ/SATA, acceptable strings/aliases for FILL_BLANK
    val explanation: String,
    val articleRef: String,
    val category: String,
    val hint: String? = null,
    val difficulty: String = "Medium", // Basic, Medium, Advanced
    val examTag: String? = "UPSC / Law Entrance", // e.g. "UPSC CSE", "CLAT", "Judiciary"
    val aliases: List<String> = emptyList() // Additional acceptable answer variations
) {
    /**
     * Evaluates user response:
     * - MCQ: single selected id matches.
     * - SATA: selected set must strictly match correct answers set.
     * - FILL_BLANK: smart fuzzy matching with prefix stripping ("Article 21" -> "21"),
     *   synonym lookup, and Levenshtein edit distance typo tolerance.
     */
    fun evaluate(userSelection: List<String>): Boolean {
        return when (type) {
            QuestionType.MCQ -> {
                userSelection.size == 1 && correctAnswers.any { it.equals(userSelection.first(), ignoreCase = true) }
            }
            QuestionType.SATA -> {
                val userSet = userSelection.map { it.lowercase().trim() }.toSet()
                val correctSet = correctAnswers.map { it.lowercase().trim() }.toSet()
                userSet.isNotEmpty() && userSet == correctSet
            }
            QuestionType.FILL_BLANK -> {
                val input = userSelection.firstOrNull()?.trim() ?: ""
                if (input.isBlank()) return false
                val allAcceptable = (correctAnswers + aliases)
                allAcceptable.any { isAnswerFuzzyMatch(input, it) }
            }
        }
    }

    companion object {
        fun normalizeText(text: String): String {
            return text.trim()
                .lowercase()
                .replace(".", "")
                .replace(",", "")
                .replace(";", "")
                .replace("-", "")
                .replace("'", "")
                .replace("\"", "")
                .replace("^the\\s+".toRegex(), "")
                .replace("^article\\s+".toRegex(), "")
                .replace("^art\\s+".toRegex(), "")
                .replace("^section\\s+".toRegex(), "")
                .replace("^sec\\s+".toRegex(), "")
                .replace("^part\\s+".toRegex(), "")
                .replace("^schedule\\s+".toRegex(), "")
                .replace("^amendment\\s+".toRegex(), "")
                .replace("\\s+".toRegex(), " ")
                .trim()
        }

        fun isAnswerFuzzyMatch(userInput: String, expected: String): Boolean {
            val normInput = normalizeText(userInput)
            val normExpected = normalizeText(expected)

            // Direct match after normalization (handles "Article 21" vs "21" vs "art. 21")
            if (normInput == normExpected) return true

            // Number only extraction (e.g., if expected is "21A" and user typed "21 a" or "21-a")
            val cleanInput = normInput.replace(" ", "")
            val cleanExpected = normExpected.replace(" ", "")
            if (cleanInput == cleanExpected) return true

            // For words longer than 4 characters, allow 1 character typo
            if (cleanExpected.length >= 5 && levenshteinDistance(cleanInput, cleanExpected) <= 1) {
                return true
            }

            // Word containment for names (e.g., "Ambedkar" vs "Dr. B.R. Ambedkar")
            if (normExpected.split(" ").any { it.length >= 4 && normInput.contains(it) } &&
                normInput.length >= 4) {
                return true
            }

            return false
        }

        private fun levenshteinDistance(s1: String, s2: String): Int {
            val dp = Array(s1.length + 1) { IntArray(s2.length + 1) }
            for (i in 0..s1.length) dp[i][0] = i
            for (j in 0..s2.length) dp[0][j] = j
            for (i in 1..s1.length) {
                for (j in 1..s2.length) {
                    val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                    dp[i][j] = min(
                        dp[i - 1][j] + 1,
                        min(dp[i][j - 1] + 1, dp[i - 1][j - 1] + cost)
                    )
                }
            }
            return dp[s1.length][s2.length]
        }
    }
}
