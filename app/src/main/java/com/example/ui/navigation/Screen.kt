package com.example.ui.navigation

sealed class Screen {
    data object Home : Screen()
    data object ConstitutionBrowser : Screen()
    data class ArticleDetail(val articleNumber: String) : Screen()
    data object QuizPrep : Screen()
    data object ActiveQuiz : Screen()
    data object QuizResult : Screen()
    data object ReviewMistakes : Screen()
    data object Dashboard : Screen()
    data object CreateQuestion : Screen()
}

enum class NavigationTab(val title: String) {
    HOME("Home"),
    CONSTITUTION("Read"),
    QUIZ("Quiz"),
    DASHBOARD("Stats")
}
