package com.example.data.model

data class ConstitutionPart(
    val id: String,
    val partNumber: String, // e.g. "Part III"
    val title: String,      // e.g. "Fundamental Rights"
    val articleRange: String, // e.g. "Articles 12 to 35"
    val summary: String,
    val keyHighlight: String
)

data class ConstitutionArticle(
    val articleNumber: String, // e.g. "Article 21"
    val title: String,         // e.g. "Protection of life and personal liberty"
    val partNumber: String,    // e.g. "Part III"
    val summary: String,
    val fullText: String,
    val keyClauses: List<String> = emptyList(),
    val landmarkJudgments: List<String> = emptyList(),
    val importance: String = "Foundational", // Foundational, Landmark, Essential, Procedural
    val legalSource: String = "Constitution of India, Ministry of Law and Justice (Legislative Dept), Govt of India"
)

data class ConstitutionSchedule(
    val id: String = "",
    val scheduleNumber: String, // e.g. "First Schedule"
    val title: String,
    val description: String,
    val keyArticlesCovered: String
)

data class ConstitutionAmendment(
    val id: String = "",
    val amendmentNumber: String, // e.g. "42nd Amendment Act, 1976"
    val year: String,
    val popularName: String,     // e.g. "Mini Constitution"
    val keyChanges: String,
    val impact: String
)
