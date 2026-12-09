package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray

@Entity(tableName = "custom_questions")
data class CustomQuestion(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val questionText: String,
    val questionType: String, // MCQ, SATA, FILL_BLANK
    val category: String,
    val optionsDelimited: String, // JSON Array encoded to prevent delimiter corruption
    val correctAnswersDelimited: String, // JSON Array encoded
    val explanation: String,
    val articleRef: String,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getOptionsList(): List<String> {
        if (optionsDelimited.isBlank()) return emptyList()
        return if (optionsDelimited.startsWith("[")) {
            try {
                val array = JSONArray(optionsDelimited)
                List(array.length()) { array.getString(it) }
            } catch (e: Exception) {
                optionsDelimited.split("|").map { it.trim() }
            }
        } else {
            optionsDelimited.split("|").map { it.trim() }
        }
    }

    fun getCorrectAnswersList(): List<String> {
        if (correctAnswersDelimited.isBlank()) return emptyList()
        return if (correctAnswersDelimited.startsWith("[")) {
            try {
                val array = JSONArray(correctAnswersDelimited)
                List(array.length()) { array.getString(it) }
            } catch (e: Exception) {
                correctAnswersDelimited.split(",").map { it.trim() }
            }
        } else {
            correctAnswersDelimited.split(",").map { it.trim() }
        }
    }

    companion object {
        fun encodeList(items: List<String>): String {
            val array = JSONArray()
            items.forEach { array.put(it) }
            return array.toString()
        }
    }
}

@Entity(tableName = "article_bookmarks")
data class ArticleBookmark(
    @PrimaryKey
    val articleNumber: String,
    val title: String,
    val partNumber: String,
    val savedAt: Long = System.currentTimeMillis()
)
