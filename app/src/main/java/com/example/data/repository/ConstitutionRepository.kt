package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.ArticleBookmark
import com.example.data.local.CustomQuestion
import com.example.data.local.QuizAttempt
import com.example.data.model.ConstitutionAmendment
import com.example.data.model.ConstitutionArticle
import com.example.data.model.ConstitutionPart
import com.example.data.model.ConstitutionSchedule
import com.example.data.model.Question
import com.example.data.model.QuestionOption
import com.example.data.model.QuestionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ConstitutionRepository(private val database: AppDatabase) {

    private val quizAttemptDao = database.quizAttemptDao()
    private val customQuestionDao = database.customQuestionDao()
    private val articleBookmarkDao = database.articleBookmarkDao()

    // Constitution Content
    val preambleText: String = ConstitutionContentProvider.PREAMBLE_TEXT
    val preambleKeywords = ConstitutionContentProvider.PREAMBLE_KEYWORDS
    val parts: List<ConstitutionPart> = ConstitutionContentProvider.PARTS
    val articles: List<ConstitutionArticle> = ConstitutionContentProvider.ARTICLES
    val schedules: List<ConstitutionSchedule> = ConstitutionContentProvider.SCHEDULES
    val amendments: List<ConstitutionAmendment> = ConstitutionContentProvider.AMENDMENTS
    val categories: List<String> = ConstitutionContentProvider.CATEGORIES

    fun getArticleByNumber(articleNumber: String): ConstitutionArticle? {
        return articles.find { it.articleNumber.equals(articleNumber.trim(), ignoreCase = true) }
    }

    /**
     * Smart article search: prioritizes exact article matches (e.g. "21" matching "Article 21")
     * over substring hits (e.g. Article 121 or 210), and supports exact part filtering.
     */
    fun searchArticles(query: String, partFilter: String? = null): List<ConstitutionArticle> {
        var baseList = articles
        if (!partFilter.isNullOrBlank()) {
            baseList = baseList.filter { it.partNumber.equals(partFilter.trim(), ignoreCase = true) }
        }
        val q = query.trim().lowercase()
        if (q.isBlank()) return baseList

        return baseList.filter { article ->
            val artNum = article.articleNumber.lowercase()
            val isExactNumberMatch = artNum == "article $q" || artNum == q
            val isWordMatch = "\\b${Regex.escape(q)}\\b".toRegex().containsMatchIn(artNum)
            isExactNumberMatch || isWordMatch ||
                    article.title.lowercase().contains(q) ||
                    article.summary.lowercase().contains(q) ||
                    article.fullText.lowercase().contains(q)
        }.sortedByDescending { article ->
            val artNum = article.articleNumber.lowercase()
            when {
                artNum == "article $q" || artNum == q -> 100
                "\\b${Regex.escape(q)}\\b".toRegex().containsMatchIn(artNum) -> 80
                article.title.lowercase().contains(q) -> 50
                else -> 10
            }
        }
    }

    // Quiz Questions & Preparation
    val customQuestionsFlow: Flow<List<CustomQuestion>> = customQuestionDao.getAllCustomQuestions()

    val allQuestionsFlow: Flow<List<Question>> = customQuestionsFlow.map { customList ->
        val customConverted = customList.map { cq ->
            val options = cq.getOptionsList().mapIndexed { idx, optText ->
                QuestionOption(('a'.code + idx).toChar().toString(), optText)
            }
            val type = when (cq.questionType) {
                "SATA" -> QuestionType.SATA
                "FILL_BLANK" -> QuestionType.FILL_BLANK
                else -> QuestionType.MCQ
            }
            val answers = cq.getCorrectAnswersList()
            Question(
                id = "custom_${cq.id}",
                text = cq.questionText,
                type = type,
                options = options,
                correctAnswers = answers,
                explanation = cq.explanation,
                articleRef = cq.articleRef,
                category = cq.category,
                examTag = "Custom Student Bank"
            )
        }
        ConstitutionContentProvider.INITIAL_QUESTIONS + customConverted
    }

    /**
     * Anti-cheat scoring:
     * - Only first-time correct answers for a question award cumulative points (prevents repeat farming).
     * - Resolving a missed question removes it from the wrong review list.
     */
    suspend fun saveQuizAttempt(
        question: Question,
        userSelection: List<String>,
        isCorrect: Boolean
    ): Long {
        val alreadySolved = quizAttemptDao.isQuestionAlreadySolved(question.id)
        val points = if (isCorrect && !alreadySolved) 1 else 0

        val userAnswerStr = when (question.type) {
            QuestionType.MCQ -> {
                val selectedId = userSelection.firstOrNull() ?: ""
                val optText = question.options.find { it.id == selectedId }?.text ?: selectedId
                optText
            }
            QuestionType.SATA -> {
                userSelection.mapNotNull { id ->
                    question.options.find { it.id == id }?.text ?: id
                }.joinToString(" | ")
            }
            QuestionType.FILL_BLANK -> userSelection.firstOrNull() ?: ""
        }

        val correctAnswerStr = when (question.type) {
            QuestionType.MCQ -> {
                val correctId = question.correctAnswers.firstOrNull() ?: ""
                question.options.find { it.id == correctId }?.text ?: correctId
            }
            QuestionType.SATA -> {
                question.correctAnswers.mapNotNull { id ->
                    question.options.find { it.id == id }?.text ?: id
                }.joinToString(" | ")
            }
            QuestionType.FILL_BLANK -> question.correctAnswers.firstOrNull() ?: ""
        }

        val attempt = QuizAttempt(
            questionId = question.id,
            questionText = question.text,
            questionType = question.type.name,
            category = question.category,
            userAnswer = userAnswerStr,
            correctAnswer = correctAnswerStr,
            isCorrect = isCorrect,
            pointsEarned = points,
            explanation = question.explanation,
            articleRef = question.articleRef,
            timestamp = System.currentTimeMillis()
        )
        val insertedId = quizAttemptDao.insertAttempt(attempt)

        // Automatically clean wrong attempts queue when user successfully resolves a question
        if (isCorrect) {
            quizAttemptDao.deleteWrongAttemptsForQuestion(question.id)
        }

        return insertedId
    }

    // Persistent Dashboard and Stats
    val totalScoreFlow: Flow<Int> = quizAttemptDao.getTotalScore()
    val totalAttemptsCountFlow: Flow<Int> = quizAttemptDao.getTotalAttemptsCount()
    val correctAttemptsCountFlow: Flow<Int> = quizAttemptDao.getCorrectAttemptsCount()
    val wrongAttemptsFlow: Flow<List<QuizAttempt>> = quizAttemptDao.getWrongAttempts()
    val allAttemptsFlow: Flow<List<QuizAttempt>> = quizAttemptDao.getAllAttempts()

    suspend fun clearHistory() {
        quizAttemptDao.clearAllAttempts()
    }

    // Custom Questionnaire Creation with JSON encoding to prevent delimiter corruption
    suspend fun addCustomQuestion(
        text: String,
        type: QuestionType,
        category: String,
        options: List<String>,
        correctAnswers: List<String>,
        explanation: String,
        articleRef: String
    ): Long {
        val entity = CustomQuestion(
            questionText = text,
            questionType = type.name,
            category = category,
            optionsDelimited = CustomQuestion.encodeList(options),
            correctAnswersDelimited = CustomQuestion.encodeList(correctAnswers),
            explanation = explanation,
            articleRef = articleRef,
            createdAt = System.currentTimeMillis()
        )
        return customQuestionDao.insertCustomQuestion(entity)
    }

    suspend fun addCustomQuestionsBatch(questions: List<com.example.data.remote.GeneratedQuestionItem>): List<Long> {
        val entities = questions.map { q ->
            CustomQuestion(
                questionText = q.text,
                questionType = q.type.name,
                category = q.category,
                optionsDelimited = CustomQuestion.encodeList(q.options),
                correctAnswersDelimited = CustomQuestion.encodeList(q.correctAnswers),
                explanation = q.explanation,
                articleRef = q.articleRef,
                createdAt = System.currentTimeMillis()
            )
        }
        return customQuestionDao.insertCustomQuestions(entities)
    }

    suspend fun deleteCustomQuestion(id: Long) {
        customQuestionDao.deleteCustomQuestion(id)
    }

    suspend fun clearAllCustomQuestions() {
        customQuestionDao.clearAllCustomQuestions()
    }

    // Bookmarks
    val bookmarkedArticlesFlow: Flow<List<ArticleBookmark>> = articleBookmarkDao.getAllBookmarks()

    fun isArticleBookmarked(articleNumber: String): Flow<Boolean> =
        articleBookmarkDao.isBookmarked(articleNumber)

    suspend fun toggleBookmark(article: ConstitutionArticle, isCurrentlyBookmarked: Boolean) {
        if (isCurrentlyBookmarked) {
            articleBookmarkDao.deleteBookmark(article.articleNumber)
        } else {
            articleBookmarkDao.insertBookmark(
                ArticleBookmark(
                    articleNumber = article.articleNumber,
                    title = article.title,
                    partNumber = article.partNumber
                )
            )
        }
    }
}
