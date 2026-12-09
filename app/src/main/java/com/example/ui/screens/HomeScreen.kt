package com.example.ui.screens

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AshokaChakra
import com.example.ui.components.OrnamentalDivider
import com.example.ui.components.TricolorStrip
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.HighlightAntiqueGold
import com.example.ui.theme.PrimaryDeepInk
import com.example.ui.theme.SansFontFamily
import com.example.ui.theme.SerifFontFamily
import com.example.ui.theme.SuccessGreen

@Composable
fun HomeScreen(
    cumulativeScore: Int,
    totalAttempts: Int,
    correctAttempts: Int,
    wrongAttemptsCount: Int,
    onStartQuiz: () -> Unit,
    onOpenReadSection: (String) -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenReviewMistakes: () -> Unit,
    onOpenCreateQuestion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accuracy = if (totalAttempts > 0) (correctAttempts * 100) / totalAttempts else 0

    // Animated score count-up
    val animatedScore by animateIntAsState(
        targetValue = cumulativeScore,
        animationSpec = tween(durationMillis = 1000),
        label = "score_anim"
    )
    val animatedAttempts by animateIntAsState(
        targetValue = totalAttempts,
        animationSpec = tween(durationMillis = 800),
        label = "attempts_anim"
    )
    val animatedAccuracy by animateIntAsState(
        targetValue = accuracy,
        animationSpec = tween(durationMillis = 800),
        label = "acc_anim"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            // Elegant Hero Banner
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, HighlightAntiqueGold.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_hero_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(PrimaryDeepInk, Color(0xFF1B335C), Color(0xFF162544))
                            )
                        )
                ) {
                    // Ashoka Chakra Watermark in background
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 12.dp)
                            .size(210.dp)
                    ) {
                        AshokaChakra(
                            modifier = Modifier.fillMaxSize(),
                            color = Color.White,
                            alpha = 0.07f,
                            strokeWidth = 1.6.dp
                        )
                    }

                    Column {
                        // Tricolor Accent Line at top
                        TricolorStrip(height = 3.dp)

                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(HighlightAntiqueGold.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AccountBalance,
                                        contentDescription = null,
                                        tint = HighlightAntiqueGold,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "CONSTITUTION OF INDIA",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = SansFontFamily,
                                            letterSpacing = 2.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        ),
                                        color = HighlightAntiqueGold
                                    )
                                    Text(
                                        text = "Samvidhan & Study Bank",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = SerifFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp
                                        ),
                                        color = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Article of the Day Teaser in Serif
                            Surface(
                                color = Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.8.dp, HighlightAntiqueGold.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "ARTICLE OF THE DAY • ARTICLE 21",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = SansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp,
                                            fontSize = 9.sp
                                        ),
                                        color = HighlightAntiqueGold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "“No person shall be deprived of his life or personal liberty except according to procedure established by law.”",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = SerifFontFamily,
                                            fontStyle = FontStyle.Italic,
                                            fontSize = 13.5.sp,
                                            lineHeight = 19.sp
                                        ),
                                        color = Color(0xFFF1F5F9)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Single saffron primary button + secondary text link
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Button(
                                    onClick = onStartQuiz,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AccentSaffron,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("home_start_quiz_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Start Practice Quiz",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenReadSection("Preamble") }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                        .testTag("home_read_constitution_btn"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Read Constitutional Law",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = SansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFE2E8F0)
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Outlined.ChevronRight,
                                        contentDescription = null,
                                        tint = HighlightAntiqueGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Persistent Score Snapshot Card (Hairline border, calm flat surface)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_persistent_score_card")
                    .clickable { onOpenDashboard() }
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(HighlightAntiqueGold.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.TrendingUp,
                                    contentDescription = null,
                                    tint = HighlightAntiqueGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Persistent Knowledge Tracker",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = SerifFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp
                                )
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "View Stats",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Stat 1: Total Points in Antique Gold Serif
                        ScoreMetricItem(
                            value = "$animatedScore",
                            label = "Cumulative Points",
                            valueColor = HighlightAntiqueGold
                        )
                        // Stat 2: Answered
                        ScoreMetricItem(
                            value = "$animatedAttempts",
                            label = "Questions Attempted",
                            valueColor = MaterialTheme.colorScheme.primary
                        )
                        // Stat 3: Accuracy
                        ScoreMetricItem(
                            value = "$animatedAccuracy%",
                            label = "Accuracy Rate",
                            valueColor = if (accuracy >= 60) SuccessGreen else MaterialTheme.colorScheme.primary
                        )
                    }

                    if (wrongAttemptsCount > 0) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenReviewMistakes() }
                                .testTag("home_review_mistakes_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ErrorOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "$wrongAttemptsCount questions to review with legal notes",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                                Text(
                                    text = "Review",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            OrnamentalDivider()
        }

        // Constitution Sections Grid (Clean Vector Line Icons, No Emojis)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sections of the Constitution",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SerifFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp
                    )
                )
                Text(
                    text = "Browse All",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = SansFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = HighlightAntiqueGold
                    ),
                    modifier = Modifier.clickable { onOpenReadSection("Parts") }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CleanSectionCard(
                    title = "Preamble",
                    subtitle = "Philosophy & Core Pillars",
                    icon = Icons.Outlined.AccountBalance,
                    onClick = { onOpenReadSection("Preamble") },
                    modifier = Modifier.weight(1f)
                )
                CleanSectionCard(
                    title = "Parts & Articles",
                    subtitle = "Parts I to XXII (1–395)",
                    icon = Icons.Outlined.Gavel,
                    onClick = { onOpenReadSection("Parts") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CleanSectionCard(
                    title = "Schedules",
                    subtitle = "1st to 12th Schedule",
                    icon = Icons.Outlined.FormatListNumbered,
                    onClick = { onOpenReadSection("Schedules") },
                    modifier = Modifier.weight(1f)
                )
                CleanSectionCard(
                    title = "Amendments",
                    subtitle = "Landmark Revisions (1–106)",
                    icon = Icons.Outlined.EditCalendar,
                    onClick = { onOpenReadSection("Amendments") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Custom Questionnaire Preparation Action Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, HighlightAntiqueGold.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenCreateQuestion() }
                    .testTag("home_custom_question_prep_card")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .border(1.dp, HighlightAntiqueGold.copy(alpha = 0.5f), CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Quiz,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Questionnaire Preparation",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = SerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Add custom questions with citations to your test bank.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = HighlightAntiqueGold
                    )
                }
            }
        }

        // Dr. B.R. Ambedkar Quote — Editorial Band with Large Decorative Quotation Mark
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Large decorative quotation mark in antique gold serif
                    Text(
                        text = "“",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = SerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = HighlightAntiqueGold,
                            fontSize = 44.sp,
                            lineHeight = 36.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Constitution is not a mere lawyer's document, it is a vehicle of Life, and its spirit is always the spirit of Age.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = SerifFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 14.5.sp,
                                lineHeight = 21.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "— DR. B.R. AMBEDKAR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                fontSize = 10.sp
                            ),
                            color = HighlightAntiqueGold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun ScoreMetricItem(
    value: String,
    label: String,
    valueColor: Color
) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = SerifFontFamily,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                fontSize = 22.sp
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CleanSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(HighlightAntiqueGold.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = HighlightAntiqueGold,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = SerifFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
