package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.ArticleBookmark
import com.example.data.local.CustomQuestion
import com.example.data.local.QuizAttempt
import com.example.data.model.ConstitutionArticle
import com.example.data.model.Question
import com.example.data.model.QuestionType
import com.example.data.remote.GeminiTutorService
import com.example.data.repository.ConstitutionContentProvider
import com.example.data.repository.ConstitutionRepository
import com.example.ui.navigation.NavigationTab
import com.example.ui.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActiveQuestionState(
    val question: Question,
    val userSelection: List<String> = emptyList(), // Option IDs or typed answer
    val isSubmitted: Boolean = false,
    val isCorrect: Boolean = false,
    val pointsAwarded: Int = 0
)

data class QuizSessionResult(
    val totalQuestions: Int,
    val correctCount: Int,
    val totalPointsEarned: Int,
    val accuracyPercentage: Int,
    val questionHistory: List<ActiveQuestionState>
)

class ConstitutionViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    val repository = ConstitutionRepository(database)

    // Navigation state
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Home)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _currentTab = MutableStateFlow(NavigationTab.HOME)
    val currentTab: StateFlow<NavigationTab> = _currentTab.asStateFlow()

    private val backStack = mutableListOf<Screen>()

    fun navigateTo(screen: Screen) {
        if (_currentScreen.value != screen) {
            backStack.add(_currentScreen.value)
            _currentScreen.value = screen
        }
    }

    fun navigateBack(): Boolean {
        if (backStack.isNotEmpty()) {
            val previous = backStack.removeAt(backStack.size - 1)
            _currentScreen.value = previous
            return true
        }
        if (_currentScreen.value != Screen.Home) {
            _currentScreen.value = Screen.Home
            _currentTab.value = NavigationTab.HOME
            return true
        }
        return false
    }

    // Fix Bug #8: Clear tab runaway backstack; tabs do not infinitely pile onto history
    fun selectTab(tab: NavigationTab) {
        _currentTab.value = tab
        backStack.clear()
        when (tab) {
            NavigationTab.HOME -> _currentScreen.value = Screen.Home
            NavigationTab.CONSTITUTION -> _currentScreen.value = Screen.ConstitutionBrowser
            NavigationTab.QUIZ -> _currentScreen.value = Screen.QuizPrep
            NavigationTab.DASHBOARD -> _currentScreen.value = Screen.Dashboard
        }
    }

    // Constitution Browser State (Fix Bug #5: Search state reset between sections)
    private val _constitutionSection = MutableStateFlow("Preamble")
    val constitutionSection: StateFlow<String> = _constitutionSection.asStateFlow()

    fun setConstitutionSection(section: String) {
        _constitutionSection.value = section
        _articleSearchQuery.value = "" // Clean search between sections
        if (section != "Articles") {
            _selectedPartFilter.value = null
        }
    }

    private val _articleSearchQuery = MutableStateFlow("")
    val articleSearchQuery: StateFlow<String> = _articleSearchQuery.asStateFlow()

    fun setArticleSearchQuery(query: String) {
        _articleSearchQuery.value = query
    }

    // Fix Bug #4: Dedicated exact part filter so Part I doesn't match Part II, III, IV
    private val _selectedPartFilter = MutableStateFlow<String?>(null)
    val selectedPartFilter: StateFlow<String?> = _selectedPartFilter.asStateFlow()

    fun setPartFilter(partNumber: String?) {
        _selectedPartFilter.value = partNumber
        _articleSearchQuery.value = ""
    }

    private val _selectedArticle = MutableStateFlow<ConstitutionArticle?>(null)
    val selectedArticle: StateFlow<ConstitutionArticle?> = _selectedArticle.asStateFlow()

    fun openArticleDetail(articleNumber: String) {
        val article = repository.getArticleByNumber(articleNumber)
        _selectedArticle.value = article
        navigateTo(Screen.ArticleDetail(articleNumber))
    }

    // Bookmarks Flow
    val bookmarks: StateFlow<List<ArticleBookmark>> = repository.bookmarkedArticlesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleBookmark(article: ConstitutionArticle) {
        viewModelScope.launch {
            val isCurrent = bookmarks.value.any { it.articleNumber == article.articleNumber }
            repository.toggleBookmark(article, isCurrent)
        }
    }

    // Persistent Scores and Attempts Flow from Room (Anti-farming protected)
    val totalScore: StateFlow<Int> = repository.totalScoreFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalAttempts: StateFlow<Int> = repository.totalAttemptsCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val correctAttempts: StateFlow<Int> = repository.correctAttemptsCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val wrongAttempts: StateFlow<List<QuizAttempt>> = repository.wrongAttemptsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAttempts: StateFlow<List<QuizAttempt>> = repository.allAttemptsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customQuestions: StateFlow<List<CustomQuestion>> = repository.customQuestionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allQuestions: StateFlow<List<Question>> = repository.allQuestionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Quiz Session Setup State
    val selectedQuizCategory = MutableStateFlow("All Categories")
    val selectedQuestionType = MutableStateFlow<QuestionType?>(null) // null = all types
    val selectedQuestionCount = MutableStateFlow(5)

    // Active Quiz Session State
    private val _activeQuestions = MutableStateFlow<List<Question>>(emptyList())
    val activeQuestions: StateFlow<List<Question>> = _activeQuestions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _currentQuestionState = MutableStateFlow<ActiveQuestionState?>(null)
    val currentQuestionState: StateFlow<ActiveQuestionState?> = _currentQuestionState.asStateFlow()

    private val _quizHistory = MutableStateFlow<List<ActiveQuestionState>>(emptyList())
    val quizHistory: StateFlow<List<ActiveQuestionState>> = _quizHistory.asStateFlow()

    private val _sessionResult = MutableStateFlow<QuizSessionResult?>(null)
    val sessionResult: StateFlow<QuizSessionResult?> = _sessionResult.asStateFlow()

    // Fix Bug #1: Topic-targeted quiz from Article Detail with proper part-to-category mapping
    fun startQuizForTopic(partNumber: String) {
        val category = ConstitutionContentProvider.mapPartToCategory(partNumber)
        selectedQuizCategory.value = category
        startQuiz(category = category, type = null, count = 5)
    }

    // Fix Bug #1: Graceful fallback so quiz NEVER silently exits on zero/few question matches
    fun startQuiz(
        category: String = selectedQuizCategory.value,
        type: QuestionType? = selectedQuestionType.value,
        count: Int = selectedQuestionCount.value
    ) {
        viewModelScope.launch {
            val allQ = repository.allQuestionsFlow.first()
            var filtered = allQ

            if (category != "All Categories") {
                val byCategory = filtered.filter {
                    it.category.equals(category, ignoreCase = true) ||
                            ConstitutionContentProvider.mapPartToCategory(it.articleRef).equals(category, ignoreCase = true)
                }
                if (byCategory.isNotEmpty()) {
                    filtered = byCategory
                }
            }

            if (type != null) {
                val byType = filtered.filter { it.type == type }
                if (byType.isNotEmpty()) {
                    filtered = byType
                }
            }

            val pool = if (filtered.isEmpty()) allQ else filtered
            val randomized = pool.shuffled().take(count)
            if (randomized.isNotEmpty()) {
                _activeQuestions.value = randomized
                _currentQuestionIndex.value = 0
                _quizHistory.value = emptyList()
                _sessionResult.value = null
                _currentQuestionState.value = ActiveQuestionState(question = randomized[0])
                navigateTo(Screen.ActiveQuiz)
            }
        }
    }

    fun startSingleQuestionQuiz(question: Question) {
        _activeQuestions.value = listOf(question)
        _currentQuestionIndex.value = 0
        _quizHistory.value = emptyList()
        _sessionResult.value = null
        _currentQuestionState.value = ActiveQuestionState(question = question)
        navigateTo(Screen.ActiveQuiz)
    }

    fun selectOption(optionId: String, isSata: Boolean) {
        val current = _currentQuestionState.value ?: return
        if (current.isSubmitted) return

        val updatedSelection = if (isSata) {
            val currentList = current.userSelection.toMutableList()
            if (currentList.contains(optionId)) {
                currentList.remove(optionId)
            } else {
                currentList.add(optionId)
            }
            currentList
        } else {
            listOf(optionId)
        }
        _currentQuestionState.value = current.copy(userSelection = updatedSelection)
    }

    fun updateFillBlankAnswer(text: String) {
        val current = _currentQuestionState.value ?: return
        if (current.isSubmitted) return
        _currentQuestionState.value = current.copy(userSelection = listOf(text))
    }

    // Fix Bug #9: Explicit submission with verification and smart fuzzy matching
    fun submitCurrentAnswer() {
        val current = _currentQuestionState.value ?: return
        if (current.isSubmitted) return
        if (current.userSelection.isEmpty() || current.userSelection.first().isBlank()) return

        val isCorrect = current.question.evaluate(current.userSelection)
        val points = if (isCorrect) 1 else 0

        val submittedState = current.copy(
            isSubmitted = true,
            isCorrect = isCorrect,
            pointsAwarded = points
        )
        _currentQuestionState.value = submittedState

        // Persist attempt immediately to Room database (self-cleaning wrong list)
        viewModelScope.launch {
            repository.saveQuizAttempt(
                question = current.question,
                userSelection = current.userSelection,
                isCorrect = isCorrect
            )
        }
    }

    fun proceedToNextQuestion() {
        val current = _currentQuestionState.value ?: return
        val currentHistory = _quizHistory.value.toMutableList()
        currentHistory.add(current)
        _quizHistory.value = currentHistory

        val nextIndex = _currentQuestionIndex.value + 1
        if (nextIndex < _activeQuestions.value.size) {
            _currentQuestionIndex.value = nextIndex
            _currentQuestionState.value = ActiveQuestionState(question = _activeQuestions.value[nextIndex])
        } else {
            // Finish session and compute results
            val total = currentHistory.size
            val correct = currentHistory.count { it.isCorrect }
            val points = currentHistory.sumOf { it.pointsAwarded }
            val acc = if (total > 0) (correct * 100) / total else 0

            val result = QuizSessionResult(
                totalQuestions = total,
                correctCount = correct,
                totalPointsEarned = points,
                accuracyPercentage = acc,
                questionHistory = currentHistory
            )
            _sessionResult.value = result
            navigateTo(Screen.QuizResult)
        }
    }

    fun addCustomQuestion(
        text: String,
        type: QuestionType,
        category: String,
        options: List<String>,
        correctAnswers: List<String>,
        explanation: String,
        articleRef: String
    ) {
        viewModelScope.launch {
            repository.addCustomQuestion(
                text = text,
                type = type,
                category = category,
                options = options,
                correctAnswers = correctAnswers,
                explanation = explanation,
                articleRef = articleRef
            )
            navigateBack()
        }
    }

    fun deleteCustomQuestion(id: Long) {
        viewModelScope.launch {
            repository.deleteCustomQuestion(id)
        }
    }

    fun clearAllCustomQuestions() {
        viewModelScope.launch {
            repository.clearAllCustomQuestions()
        }
    }

    // Personal Question Bank & PDF AI Generation State
    private val _isGeneratingQuestions = MutableStateFlow(false)
    val isGeneratingQuestions: StateFlow<Boolean> = _isGeneratingQuestions.asStateFlow()

    private val _generatedQuestions = MutableStateFlow<List<com.example.data.remote.GeneratedQuestionItem>>(emptyList())
    val generatedQuestions: StateFlow<List<com.example.data.remote.GeneratedQuestionItem>> = _generatedQuestions.asStateFlow()

    private val _pdfGenerationError = MutableStateFlow<String?>(null)
    val pdfGenerationError: StateFlow<String?> = _pdfGenerationError.asStateFlow()

    private val _selectedPdfName = MutableStateFlow<String?>(null)
    val selectedPdfName: StateFlow<String?> = _selectedPdfName.asStateFlow()

    fun setSelectedPdfName(name: String?) {
        _selectedPdfName.value = name
    }

    fun clearGeneratedQuestions() {
        _generatedQuestions.value = emptyList()
        _pdfGenerationError.value = null
        _selectedPdfName.value = null
    }

    fun toggleGeneratedQuestionSelected(id: String) {
        val current = _generatedQuestions.value
        _generatedQuestions.value = current.map {
            if (it.id == id) it.copy(isSelectedForImport = !it.isSelectedForImport) else it
        }
    }

    fun updateGeneratedQuestion(updated: com.example.data.remote.GeneratedQuestionItem) {
        val current = _generatedQuestions.value
        _generatedQuestions.value = current.map {
            if (it.id == updated.id) updated else it
        }
    }

    fun generateQuestionsFromPdf(
        pdfBytes: ByteArray?,
        rawText: String?,
        fileName: String?,
        count: Int = 5,
        preferredType: QuestionType? = null,
        category: String? = null
    ) {
        _isGeneratingQuestions.value = true
        _pdfGenerationError.value = null
        _selectedPdfName.value = fileName

        viewModelScope.launch {
            val result = GeminiTutorService.generateQuestionsFromDocument(
                pdfBytes = pdfBytes,
                rawText = rawText,
                documentTitle = fileName ?: "Constitution Study Material",
                questionCount = count,
                preferredType = preferredType,
                categoryHint = category
            )
            _isGeneratingQuestions.value = false
            result.onSuccess { list ->
                if (list.isEmpty()) {
                    _pdfGenerationError.value = "No questions could be extracted from this document."
                } else {
                    _generatedQuestions.value = list
                }
            }.onFailure { err ->
                _pdfGenerationError.value = err.message ?: "Failed to generate questions from document."
            }
        }
    }

    fun importSelectedGeneratedQuestions(onSuccess: (Int) -> Unit) {
        val selected = _generatedQuestions.value.filter { it.isSelectedForImport }
        if (selected.isEmpty()) return
        viewModelScope.launch {
            repository.addCustomQuestionsBatch(selected)
            val importedCount = selected.size
            _generatedQuestions.value = emptyList()
            _selectedPdfName.value = null
            onSuccess(importedCount)
        }
    }

    fun startCustomBankQuiz(count: Int = 5) {
        viewModelScope.launch {
            val allQ = repository.allQuestionsFlow.first()
            val customOnly = allQ.filter { it.id.startsWith("custom_") }
            val pool = if (customOnly.isNotEmpty()) customOnly else allQ
            val randomized = pool.shuffled().take(count)
            if (randomized.isNotEmpty()) {
                _activeQuestions.value = randomized
                _currentQuestionIndex.value = 0
                _quizHistory.value = emptyList()
                _sessionResult.value = null
                _currentQuestionState.value = ActiveQuestionState(question = randomized[0])
                navigateTo(Screen.ActiveQuiz)
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun clearAllHistory() {
        clearHistory()
    }

    // Gemini AI Constitutional Tutor
    private val _aiTutorResponse = MutableStateFlow<String?>(null)
    val aiTutorResponse: StateFlow<String?> = _aiTutorResponse.asStateFlow()

    private val _isAiTutorLoading = MutableStateFlow(false)
    val isAiTutorLoading: StateFlow<Boolean> = _isAiTutorLoading.asStateFlow()

    fun explainArticleWithGemini(article: ConstitutionArticle) {
        _isAiTutorLoading.value = true
        _aiTutorResponse.value = null
        viewModelScope.launch {
            val result = GeminiTutorService.explainArticleSimply(
                articleNumber = article.articleNumber,
                articleTitle = article.title,
                articleText = article.fullText
            )
            _isAiTutorLoading.value = false
            _aiTutorResponse.value = result.getOrElse { "Could not connect to Gemini AI: ${it.message}" }
        }
    }

    fun explainMistakeWithGemini(question: Question, userAnswer: String) {
        _isAiTutorLoading.value = true
        _aiTutorResponse.value = null
        viewModelScope.launch {
            val result = GeminiTutorService.explainQuizMistake(
                questionText = question.text,
                userAnswer = userAnswer,
                correctAnswer = question.correctAnswers.joinToString(", "),
                articleRef = question.articleRef,
                officialExplanation = question.explanation
            )
            _isAiTutorLoading.value = false
            _aiTutorResponse.value = result.getOrElse { "Could not connect to Gemini AI: ${it.message}" }
        }
    }

    fun askGeminiTutor(query: String, contextTopic: String? = null) {
        if (query.isBlank()) return
        _isAiTutorLoading.value = true
        _aiTutorResponse.value = null
        viewModelScope.launch {
            val result = GeminiTutorService.askConstitutionalQuestion(query, contextTopic)
            _isAiTutorLoading.value = false
            _aiTutorResponse.value = result.getOrElse { "Could not connect to Gemini AI: ${it.message}" }
        }
    }

    fun clearAiTutorResponse() {
        _aiTutorResponse.value = null
    }
}
