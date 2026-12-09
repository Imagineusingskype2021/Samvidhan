package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizAttemptDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: QuizAttempt): Long

    @Query("SELECT * FROM quiz_attempts ORDER BY timestamp DESC")
    fun getAllAttempts(): Flow<List<QuizAttempt>>

    // Only returns unique questions that are currently unresolved (never answered correctly since)
    @Query("""
        SELECT * FROM quiz_attempts 
        WHERE isCorrect = 0 
          AND questionId NOT IN (SELECT questionId FROM quiz_attempts WHERE isCorrect = 1)
        GROUP BY questionId 
        ORDER BY timestamp DESC
    """)
    fun getWrongAttempts(): Flow<List<QuizAttempt>>

    // Cumulative points: counts UNIQUE questions mastered correctly to prevent repeat score farming
    @Query("SELECT COUNT(DISTINCT questionId) FROM quiz_attempts WHERE isCorrect = 1")
    fun getTotalScore(): Flow<Int>

    @Query("SELECT COUNT(*) FROM quiz_attempts")
    fun getTotalAttemptsCount(): Flow<Int>

    @Query("SELECT COUNT(DISTINCT questionId) FROM quiz_attempts WHERE isCorrect = 1")
    fun getCorrectAttemptsCount(): Flow<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM quiz_attempts WHERE questionId = :questionId AND isCorrect = 1)")
    suspend fun isQuestionAlreadySolved(questionId: String): Boolean

    @Query("DELETE FROM quiz_attempts WHERE questionId = :questionId AND isCorrect = 0")
    suspend fun deleteWrongAttemptsForQuestion(questionId: String)

    @Query("DELETE FROM quiz_attempts")
    suspend fun clearAllAttempts()
}

@Dao
interface CustomQuestionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomQuestion(question: CustomQuestion): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomQuestions(questions: List<CustomQuestion>): List<Long>

    @Query("SELECT * FROM custom_questions ORDER BY createdAt DESC")
    fun getAllCustomQuestions(): Flow<List<CustomQuestion>>

    @Query("DELETE FROM custom_questions WHERE id = :id")
    suspend fun deleteCustomQuestion(id: Long)

    @Query("DELETE FROM custom_questions")
    suspend fun clearAllCustomQuestions()
}

@Dao
interface ArticleBookmarkDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: ArticleBookmark)

    @Query("SELECT * FROM article_bookmarks ORDER BY savedAt DESC")
    fun getAllBookmarks(): Flow<List<ArticleBookmark>>

    @Query("SELECT EXISTS(SELECT 1 FROM article_bookmarks WHERE articleNumber = :articleNumber)")
    fun isBookmarked(articleNumber: String): Flow<Boolean>

    @Query("DELETE FROM article_bookmarks WHERE articleNumber = :articleNumber")
    suspend fun deleteBookmark(articleNumber: String)
}
