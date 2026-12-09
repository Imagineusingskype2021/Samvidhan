package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AppBottomNavigationBar
import com.example.ui.components.AppTopBar
import com.example.ui.navigation.NavigationTab
import com.example.ui.navigation.Screen
import com.example.ui.screens.ActiveQuizScreen
import com.example.ui.screens.ArticleDetailScreen
import com.example.ui.screens.ConstitutionBrowserScreen
import com.example.ui.screens.CreateQuestionScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuizPrepScreen
import com.example.ui.screens.QuizResultScreen
import com.example.ui.screens.ReviewMistakesScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ConstitutionViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: ConstitutionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                SamvidhanApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SamvidhanApp(viewModel: ConstitutionViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()

    // Persistent Scores and Data
    val totalScore by viewModel.totalScore.collectAsStateWithLifecycle()
    val totalAttempts by viewModel.totalAttempts.collectAsStateWithLifecycle()
    val correctAttempts by viewModel.correctAttempts.collectAsStateWithLifecycle()
    val wrongAttempts by viewModel.wrongAttempts.collectAsStateWithLifecycle()
    val allAttempts by viewModel.allAttempts.collectAsStateWithLifecycle()
    val customQuestions by viewModel.customQuestions.collectAsStateWithLifecycle()
    val allQuestions by viewModel.allQuestions.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()

    // AI PDF Question Generation State
    val isGeneratingQuestions by viewModel.isGeneratingQuestions.collectAsStateWithLifecycle()
    val generatedQuestions by viewModel.generatedQuestions.collectAsStateWithLifecycle()
    val pdfGenerationError by viewModel.pdfGenerationError.collectAsStateWithLifecycle()
    val selectedPdfName by viewModel.selectedPdfName.collectAsStateWithLifecycle()

    // Constitution Browser State
    val currentSection by viewModel.constitutionSection.collectAsStateWithLifecycle()
    val articleSearchQuery by viewModel.articleSearchQuery.collectAsStateWithLifecycle()
    val selectedArticle by viewModel.selectedArticle.collectAsStateWithLifecycle()

    // Active Quiz State
    val currentQuestionState by viewModel.currentQuestionState.collectAsStateWithLifecycle()
    val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsStateWithLifecycle()
    val activeQuestions by viewModel.activeQuestions.collectAsStateWithLifecycle()
    val sessionResult by viewModel.sessionResult.collectAsStateWithLifecycle()

    val isTopLevelScreen = currentScreen is Screen.Home ||
            (currentScreen is Screen.ConstitutionBrowser && currentTab == NavigationTab.CONSTITUTION) ||
            (currentScreen is Screen.QuizPrep && currentTab == NavigationTab.QUIZ) ||
            (currentScreen is Screen.Dashboard && currentTab == NavigationTab.DASHBOARD)

    BackHandler(enabled = !isTopLevelScreen || currentScreen != Screen.Home) {
        viewModel.navigateBack()
    }

    val topBarTitle = when (currentScreen) {
        Screen.Home -> "Samvidhan"
        Screen.ConstitutionBrowser -> "Read Constitution"
        is Screen.ArticleDetail -> (currentScreen as Screen.ArticleDetail).articleNumber
        Screen.QuizPrep -> "Quiz Questionnaire Prep"
        Screen.ActiveQuiz -> "Constitution Quiz"
        Screen.QuizResult -> "Quiz Results"
        Screen.ReviewMistakes -> "Review Wrong Answers"
        Screen.Dashboard -> "Persistent Dashboard"
        Screen.CreateQuestion -> if (selectedPdfName != null) "Import from PDF" else "Personal Question Bank"
    }

    val isSelectedArticleBookmarked = selectedArticle != null &&
            bookmarks.any { it.articleNumber == selectedArticle?.articleNumber }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            AppTopBar(
                title = topBarTitle,
                canNavigateBack = !isTopLevelScreen,
                onNavigateBack = { viewModel.navigateBack() },
                cumulativeScore = totalScore,
                showBookmarkAction = currentScreen is Screen.ArticleDetail,
                isBookmarked = isSelectedArticleBookmarked,
                onToggleBookmark = {
                    selectedArticle?.let { viewModel.toggleBookmark(it) }
                }
            )
        },
        bottomBar = {
            // Show bottom navigation bar on primary tabs, hide during active test
            if (currentScreen !is Screen.ActiveQuiz) {
                AppBottomNavigationBar(
                    currentTab = currentTab,
                    onTabSelected = { viewModel.selectTab(it) }
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = currentScreen,
                animationSpec = tween(durationMillis = 280),
                label = "screen_crossfade"
            ) { screen ->
                when (screen) {
                Screen.Home -> {
                    HomeScreen(
                        cumulativeScore = totalScore,
                        totalAttempts = totalAttempts,
                        correctAttempts = correctAttempts,
                        wrongAttemptsCount = wrongAttempts.size,
                        onStartQuiz = {
                            viewModel.selectTab(NavigationTab.QUIZ)
                        },
                        onOpenReadSection = { section ->
                            viewModel.setConstitutionSection(section)
                            viewModel.selectTab(NavigationTab.CONSTITUTION)
                        },
                        onOpenDashboard = {
                            viewModel.selectTab(NavigationTab.DASHBOARD)
                        },
                        onOpenReviewMistakes = {
                            viewModel.navigateTo(Screen.ReviewMistakes)
                        },
                        onOpenCreateQuestion = {
                            viewModel.navigateTo(Screen.CreateQuestion)
                        }
                    )
                }

                Screen.ConstitutionBrowser -> {
                    ConstitutionBrowserScreen(
                        currentSection = currentSection,
                        onSectionSelected = { viewModel.setConstitutionSection(it) },
                        searchQuery = articleSearchQuery,
                        onSearchQueryChange = { viewModel.setArticleSearchQuery(it) },
                        preambleText = viewModel.repository.preambleText,
                        preambleKeywords = viewModel.repository.preambleKeywords,
                        parts = viewModel.repository.parts,
                        articles = viewModel.repository.articles,
                        schedules = viewModel.repository.schedules,
                        amendments = viewModel.repository.amendments,
                        bookmarks = bookmarks,
                        onArticleClick = { articleNumber ->
                            viewModel.openArticleDetail(articleNumber)
                        },
                        onToggleBookmark = { article ->
                            viewModel.toggleBookmark(article)
                        }
                    )
                }

                is Screen.ArticleDetail -> {
                    ArticleDetailScreen(
                        article = selectedArticle,
                        onStartQuizForTopic = { topic ->
                            viewModel.startQuizForTopic(topic)
                        }
                    )
                }

                Screen.QuizPrep -> {
                    QuizPrepScreen(
                        categories = viewModel.repository.categories,
                        customQuestions = customQuestions,
                        onStartQuiz = { category, type, count ->
                            viewModel.startQuiz(category = category, type = type, count = count)
                        },
                        onOpenCreateQuestion = {
                            viewModel.navigateTo(Screen.CreateQuestion)
                        },
                        onDeleteCustomQuestion = { id ->
                            viewModel.deleteCustomQuestion(id)
                        },
                        onStartCustomBankQuiz = {
                            viewModel.startCustomBankQuiz()
                        },
                        onClearAllCustomQuestions = {
                            viewModel.clearAllCustomQuestions()
                        }
                    )
                }

                Screen.ActiveQuiz -> {
                    ActiveQuizScreen(
                        questionState = currentQuestionState,
                        currentIndex = currentQuestionIndex,
                        totalQuestions = activeQuestions.size,
                        onSelectOption = { optionId, isSata ->
                            viewModel.selectOption(optionId, isSata)
                        },
                        onUpdateFillBlank = { text ->
                            viewModel.updateFillBlankAnswer(text)
                        },
                        onSubmitAnswer = {
                            viewModel.submitCurrentAnswer()
                        },
                        onProceedNext = {
                            viewModel.proceedToNextQuestion()
                        },
                        onLeaveQuiz = {
                            viewModel.navigateBack()
                        }
                    )
                }

                Screen.QuizResult -> {
                    QuizResultScreen(
                        sessionResult = sessionResult,
                        onReviewMistakes = {
                            viewModel.navigateTo(Screen.ReviewMistakes)
                        },
                        onRetakeQuiz = {
                            viewModel.navigateTo(Screen.QuizPrep)
                        },
                        onGoToDashboard = {
                            viewModel.selectTab(NavigationTab.DASHBOARD)
                        }
                    )
                }

                Screen.ReviewMistakes -> {
                    ReviewMistakesScreen(
                        wrongAttempts = wrongAttempts,
                        allQuestions = allQuestions,
                        onRetryQuestion = { question ->
                            viewModel.startSingleQuestionQuiz(question)
                        }
                    )
                }

                Screen.Dashboard -> {
                    DashboardScreen(
                        totalScore = totalScore,
                        totalAttempts = totalAttempts,
                        correctAttempts = correctAttempts,
                        wrongAttemptsCount = wrongAttempts.size,
                        allAttempts = allAttempts,
                        onReviewMistakes = {
                            viewModel.navigateTo(Screen.ReviewMistakes)
                        },
                        onStartNewQuiz = {
                            viewModel.selectTab(NavigationTab.QUIZ)
                        },
                        onClearHistory = {
                            viewModel.clearAllHistory()
                        }
                    )
                }

                Screen.CreateQuestion -> {
                    CreateQuestionScreen(
                        categories = viewModel.repository.categories,
                        isGenerating = isGeneratingQuestions,
                        generatedQuestions = generatedQuestions,
                        generationError = pdfGenerationError,
                        selectedPdfName = selectedPdfName,
                        onGenerateFromPdf = { pdfBytes, rawText, fileName, count, preferredType, category ->
                            viewModel.generateQuestionsFromPdf(
                                pdfBytes = pdfBytes,
                                rawText = rawText,
                                fileName = fileName,
                                count = count,
                                preferredType = preferredType,
                                category = category
                            )
                        },
                        onToggleGeneratedQuestion = { id ->
                            viewModel.toggleGeneratedQuestionSelected(id)
                        },
                        onImportGeneratedQuestions = {
                            viewModel.importSelectedGeneratedQuestions {
                                viewModel.navigateBack()
                            }
                        },
                        onClearGeneratedQuestions = {
                            viewModel.clearGeneratedQuestions()
                        },
                        onSaveManualQuestion = { text, type, category, options, correctAnswers, explanation, articleRef ->
                            viewModel.addCustomQuestion(
                                text = text,
                                type = type,
                                category = category,
                                options = options,
                                correctAnswers = correctAnswers,
                                explanation = explanation,
                                articleRef = articleRef
                            )
                        }
                    )
                }
            }
            }
        }
    }
}
