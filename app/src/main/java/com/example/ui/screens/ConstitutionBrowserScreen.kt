package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ArticleBookmark
import com.example.data.model.ConstitutionAmendment
import com.example.data.model.ConstitutionArticle
import com.example.data.model.ConstitutionPart
import com.example.data.model.ConstitutionSchedule
import com.example.ui.components.AshokaChakra
import com.example.ui.components.OrnamentalDivider
import com.example.ui.components.TricolorStrip
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.HighlightAntiqueGold
import com.example.ui.theme.SansFontFamily
import com.example.ui.theme.SerifFontFamily
import com.example.ui.theme.SuccessGreen

@Composable
fun ConstitutionBrowserScreen(
    currentSection: String,
    onSectionSelected: (String) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    preambleText: String,
    preambleKeywords: List<Pair<String, String>>,
    parts: List<ConstitutionPart>,
    articles: List<ConstitutionArticle>,
    schedules: List<ConstitutionSchedule>,
    amendments: List<ConstitutionAmendment>,
    bookmarks: List<ArticleBookmark>,
    onArticleClick: (String) -> Unit,
    onToggleBookmark: (ConstitutionArticle) -> Unit,
    modifier: Modifier = Modifier
) {
    val sections = listOf("Preamble", "Parts", "Articles", "Schedules", "Amendments")
    val selectedTabIndex = sections.indexOf(currentSection).coerceAtLeast(0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Section Navigation Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 20.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                    color = HighlightAntiqueGold,
                    height = 2.5.dp
                )
            },
            divider = {},
            modifier = Modifier.fillMaxWidth().testTag("constitution_sections_tab_row")
        ) {
            sections.forEachIndexed { index, sectionName ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { onSectionSelected(sectionName) },
                    text = {
                        Text(
                            text = sectionName,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = if (selectedTabIndex == index) SerifFontFamily else SansFontFamily,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                                fontSize = if (selectedTabIndex == index) 15.sp else 13.5.sp
                            ),
                            color = if (selectedTabIndex == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier.testTag("tab_${sectionName.lowercase()}")
                )
            }
        }

        // Search Bar (Shown for searchable sections)
        if (currentSection != "Preamble") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "Search $currentSection (e.g. 21, Equality, Panchayats)...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search",
                        tint = HighlightAntiqueGold,
                        modifier = Modifier.size(19.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HighlightAntiqueGold,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .testTag("constitution_search_field")
            )
        }

        // Section Content
        Box(modifier = Modifier.fillMaxSize()) {
            when (currentSection) {
                "Preamble" -> PreambleView(
                    preambleText = preambleText,
                    keywords = preambleKeywords
                )
                "Parts" -> PartsListView(
                    parts = if (searchQuery.isBlank()) parts else parts.filter {
                        it.partNumber.contains(searchQuery, true) ||
                        it.title.contains(searchQuery, true) ||
                        it.summary.contains(searchQuery, true)
                    },
                    onPartClick = { part ->
                        onSearchQueryChange(part.partNumber)
                        onSectionSelected("Articles")
                    }
                )
                "Articles" -> {
                    val filteredArticles = if (searchQuery.isBlank()) {
                        articles
                    } else {
                        val q = searchQuery.trim()
                        val isPartQuery = q.startsWith("Part ", ignoreCase = true)
                        articles.filter { art ->
                            if (isPartQuery) {
                                art.partNumber.equals(q, ignoreCase = true)
                            } else {
                                val artNum = art.articleNumber.lowercase()
                                val qLower = q.lowercase()
                                val exactNumberMatch = artNum == "article $qLower" || artNum == qLower
                                val wordMatch = Regex("\\b${Regex.escape(qLower)}\\b").containsMatchIn(artNum)
                                exactNumberMatch || wordMatch ||
                                        art.title.contains(q, ignoreCase = true) ||
                                        art.summary.contains(q, ignoreCase = true) ||
                                        art.fullText.contains(q, ignoreCase = true)
                            }
                        }.sortedByDescending { art ->
                            val artNum = art.articleNumber.lowercase()
                            val qLower = searchQuery.trim().lowercase()
                            when {
                                art.partNumber.equals(searchQuery.trim(), ignoreCase = true) -> 100
                                artNum == "article $qLower" || artNum == qLower -> 100
                                Regex("\\b${Regex.escape(qLower)}\\b").containsMatchIn(artNum) -> 80
                                art.title.contains(qLower, ignoreCase = true) -> 50
                                else -> 10
                            }
                        }
                    }
                    ArticlesListView(
                        articles = filteredArticles,
                        bookmarks = bookmarks,
                        onArticleClick = onArticleClick,
                        onToggleBookmark = onToggleBookmark
                    )
                }
                "Schedules" -> SchedulesListView(
                    schedules = if (searchQuery.isBlank()) schedules else schedules.filter {
                        it.scheduleNumber.contains(searchQuery, true) ||
                        it.title.contains(searchQuery, true) ||
                        it.description.contains(searchQuery, true)
                    }
                )
                "Amendments" -> AmendmentsListView(
                    amendments = if (searchQuery.isBlank()) amendments else amendments.filter {
                        it.amendmentNumber.contains(searchQuery, true) ||
                        it.popularName.contains(searchQuery, true) ||
                        it.keyChanges.contains(searchQuery, true)
                    }
                )
            }
        }
    }
}

/**
 * Preamble Showpiece: Large serif, generous line height, drop cap, and subtle gold accents.
 */
@Composable
private fun PreambleView(
    preambleText: String,
    keywords: List<Pair<String, String>>
) {
    var expandedKeyword by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, HighlightAntiqueGold.copy(alpha = 0.45f)),
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("preamble_main_card")
            ) {
                Column {
                    TricolorStrip(height = 3.dp)

                    Box(modifier = Modifier.fillMaxWidth().padding(22.dp)) {
                        // Faint background chakra watermark
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(240.dp)
                        ) {
                            AshokaChakra(
                                modifier = Modifier.fillMaxSize(),
                                color = HighlightAntiqueGold,
                                alpha = 0.05f,
                                strokeWidth = 1.5.dp
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "THE CONSTITUTION OF INDIA",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = SansFontFamily,
                                    letterSpacing = 2.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = HighlightAntiqueGold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "PREAMBLE",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = SerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 4.sp,
                                    fontSize = 24.sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(18.dp))
                            OrnamentalDivider()
                            Spacer(modifier = Modifier.height(18.dp))

                            // Drop Cap Layout for "WE, THE PEOPLE OF INDIA"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "W",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontFamily = SerifFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = HighlightAntiqueGold,
                                        fontSize = 54.sp,
                                        lineHeight = 52.sp
                                    ),
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Column {
                                    Text(
                                        text = "E, THE PEOPLE OF INDIA,",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = SerifFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                            fontSize = 16.sp
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "having solemnly resolved to constitute India into a SOVEREIGN SOCIALIST SECULAR DEMOCRATIC REPUBLIC and to secure to all its citizens:",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = SerifFontFamily,
                                            lineHeight = 24.sp,
                                            fontSize = 14.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Pillars of Preamble in generous serif
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PreamblePillarBullet(
                                    pillar = "JUSTICE,",
                                    detail = "social, economic and political;"
                                )
                                PreamblePillarBullet(
                                    pillar = "LIBERTY",
                                    detail = "of thought, expression, belief, faith and worship;"
                                )
                                PreamblePillarBullet(
                                    pillar = "EQUALITY",
                                    detail = "of status and of opportunity; and to promote among them all"
                                )
                                PreamblePillarBullet(
                                    pillar = "FRATERNITY",
                                    detail = "assuring the dignity of the individual and the unity and integrity of the Nation;"
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "IN OUR CONSTITUENT ASSEMBLY this twenty-sixth day of November, 1949, do HEREBY ADOPT, ENACT AND GIVE TO OURSELVES THIS CONSTITUTION.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = SerifFontFamily,
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = 22.sp,
                                    fontSize = 13.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Key Constitutional Pillars & Meanings",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Tap any keyword to explore its constitutional significance and judicial meaning.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(keywords) { (term, explanation) ->
            val isExpanded = expandedKeyword == term
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (isExpanded) HighlightAntiqueGold else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedKeyword = if (isExpanded) null else term }
                    .testTag("preamble_keyword_$term")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(HighlightAntiqueGold)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = term,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = SerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    fontSize = 15.sp
                                ),
                                color = if (isExpanded) HighlightAntiqueGold else MaterialTheme.colorScheme.primary
                            )
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = HighlightAntiqueGold
                        )
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = explanation,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = SansFontFamily,
                                    lineHeight = 21.sp,
                                    fontSize = 13.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun PreamblePillarBullet(pillar: String, detail: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text(
            text = pillar,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = SerifFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = MaterialTheme.colorScheme.primary
            )
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = detail,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = SerifFontFamily,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
    }
}

@Composable
private fun PartsListView(
    parts: List<ConstitutionPart>,
    onPartClick: (ConstitutionPart) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(parts) { part ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPartClick(part) }
                    .testTag("part_card_${part.id}")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Big Roman numeral on the left
                    Box(
                        modifier = Modifier
                            .width(58.dp)
                            .padding(end = 12.dp),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Text(
                            text = part.partNumber.replace("Part ", ""),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = SerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = HighlightAntiqueGold
                            )
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = part.articleRange,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = SansFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = AccentSaffron
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = part.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = SerifFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = part.summary,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = part.keyHighlight,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.sp
                            ),
                            color = SuccessGreen
                        )
                    }

                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = "View Articles",
                        tint = HighlightAntiqueGold,
                        modifier = Modifier.size(18.dp).padding(top = 4.dp)
                    )
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

/**
 * Editorial Article Cards: Big Serif numeral on the left ("21", "32"), Part in Roman numeral, no pills.
 */
@Composable
private fun ArticlesListView(
    articles: List<ConstitutionArticle>,
    bookmarks: List<ArticleBookmark>,
    onArticleClick: (String) -> Unit,
    onToggleBookmark: (ConstitutionArticle) -> Unit
) {
    if (articles.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Line vector icon instead of emoji
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FindInPage,
                        contentDescription = null,
                        tint = HighlightAntiqueGold,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "No articles found matching query",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SerifFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Try searching by Article number (e.g. 21, 32, 14) or title.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(articles) { article ->
            val isBookmarked = bookmarks.any { it.articleNumber == article.articleNumber }
            val articleNumeral = article.articleNumber.replace("Article ", "").trim()

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onArticleClick(article.articleNumber) }
                    .testTag("article_card_${article.articleNumber.replace(" ", "_")}")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Big Serif Numeral ("21") in Gold/Saffron on left of card
                    Box(
                        modifier = Modifier
                            .width(52.dp)
                            .padding(end = 10.dp),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Text(
                            text = articleNumeral,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = SerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = HighlightAntiqueGold
                            )
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = article.partNumber.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = SansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    fontSize = 10.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            IconButton(
                                onClick = { onToggleBookmark(article) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = if (isBookmarked) HighlightAntiqueGold else MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = article.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = SerifFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                lineHeight = 20.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = article.summary,
                            style = MaterialTheme.typography.bodySmall.copy(
                                lineHeight = 16.sp,
                                fontSize = 12.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = article.landmarkJudgments.firstOrNull() ?: article.summary,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.sp
                            ),
                            color = AccentSaffron,
                            maxLines = 1
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun SchedulesListView(schedules: List<ConstitutionSchedule>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(schedules) { schedule ->
            val romanNumeral = schedule.scheduleNumber.replace("Schedule", "").trim()
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("schedule_card_${schedule.scheduleNumber.replace(" ", "_")}")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .width(52.dp)
                            .padding(end = 10.dp),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Text(
                            text = romanNumeral,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = SerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = HighlightAntiqueGold
                            )
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = schedule.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = SerifFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = schedule.description,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = schedule.keyArticlesCovered,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = AccentSaffron
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun AmendmentsListView(amendments: List<ConstitutionAmendment>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(amendments) { amendment ->
            val amendmentNumberOnly = amendment.amendmentNumber.replace("th Amendment", "").replace("st Amendment", "").replace("nd Amendment", "").replace("rd Amendment", "").trim()
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("amendment_card_${amendment.amendmentNumber.replace(" ", "_")}")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .width(52.dp)
                            .padding(end = 10.dp),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Text(
                            text = amendmentNumberOnly,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = SerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = HighlightAntiqueGold
                            )
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${amendment.amendmentNumber} (${amendment.year})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = SansFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = AccentSaffron
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = amendment.popularName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = SerifFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = amendment.keyChanges,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = amendment.impact,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.5.sp
                            ),
                            color = SuccessGreen
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
