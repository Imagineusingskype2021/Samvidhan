package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_attempts")
data class QuizAttempt(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val questionId: String,
    val questionText: String,
    val questionType: String,
    val category: String,
    val userAnswer: String,
    val correctAnswer: String,
    val isCorrect: Boolean,
    val pointsEarned: Int, // 1 point for correct, 0 for wrong
    val explanation: String,
    val articleRef: String,
    val timestamp: Long = System.currentTimeMillis()
)
