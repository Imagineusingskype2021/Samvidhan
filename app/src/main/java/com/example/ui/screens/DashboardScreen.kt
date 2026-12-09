package com.example.ui.screens

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.QuizAttempt
import com.example.ui.components.OrnamentalDivider
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.HighlightAntiqueGold
import com.example.ui.theme.SansFontFamily
import com.example.ui.theme.SerifFontFamily
import com.example.ui.theme.SuccessGreen

@Composable
fun DashboardScreen(
    totalScore: Int,
    totalAttempts: Int,
    correctAttempts: Int,
    wrongAttemptsCount: Int,
    allAttempts: List<QuizAttempt>,
    onReviewMistakes: () -> Unit,
    onStartNewQuiz: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    val accuracy = if (totalAttempts > 0) (correctAttempts * 100) / totalAttempts else 0

    // Animated count-up for numbers
    val animatedScore by animateIntAsState(
        targetValue = totalScore,
        animationSpec = tween(durationMillis = 1000),
        label = "dash_score"
    )
    val animatedAttempts by animateIntAsState(
        targetValue = totalAttempts,
        animationSpec = tween(durationMillis = 800),
        label = "dash_attempts"
    )
    val animatedAccuracy by animateIntAsState(
        targetValue = accuracy,
        animationSpec = tween(durationMillis = 800),
        label = "dash_accuracy"
    )

    // Category breakdown
    val categoryAttempts = allAttempts.groupBy { it.category }

    // Question Type breakdown
    val mcqAttempts = allAttempts.filter { it.questionType == "MCQ" }
    val sataAttempts = allAttempts.filter { it.questionType == "SATA" }
    val fillAttempts = allAttempts.filter { it.questionType == "FILL_BLANK" }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }

        // Persistent Score Hero Card (Calm surface, hairline gold border)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, HighlightAntiqueGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().testTag("dashboard_score_card")
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Seal / Medal styled gold ring
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, HighlightAntiqueGold, CircleShape)
                            .padding(3.dp)
                            .border(1.dp, HighlightAntiqueGold.copy(alpha = 0.4f), CircleShape)
                            .background(HighlightAntiqueGold.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MilitaryTech,
                            contentDescription = null,
                            tint = HighlightAntiqueGold,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "$animatedScore",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = SerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 42.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = "Persistent Cumulative Points",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = SerifFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "1 point per correct answer saved to database",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    OrnamentalDivider()
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MetricColumn(
                            value = "$animatedAttempts",
                            label = "Attempted",
                            valueColor = MaterialTheme.colorScheme.primary
                        )
                        MetricColumn(
                            value = "$correctAttempts",
                            label = "Correct",
                            valueColor = SuccessGreen
                        )
                        MetricColumn(
                            value = "$animatedAccuracy%",
                            label = "Accuracy",
                            valueColor = AccentSaffron
                        )
                    }
                }
            }
        }

        // Review Mistakes Banner
        if (wrongAttemptsCount > 0) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onReviewMistakes() }
                        .testTag("dashboard_review_mistakes_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Review Wrong Answers ($wrongAttemptsCount)",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = SerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                            )
                            Text(
                                text = "Study legal annotations & retake questions",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Badges Designed as Seals / Medals with Gold Rings
        item {
            Text(
                text = "Constitutional Seals & Honors",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SealMedalCard(
                    icon = Icons.Outlined.AutoStories,
                    title = "Preamble Scholar",
                    isUnlocked = totalAttempts >= 5,
                    requirement = "5 questions",
                    modifier = Modifier.weight(1f)
                )
                SealMedalCard(
                    icon = Icons.Outlined.Gavel,
                    title = "Rights Defender",
                    isUnlocked = correctAttempts >= 10,
                    requirement = "10 correct",
                    modifier = Modifier.weight(1f)
                )
                SealMedalCard(
                    icon = Icons.Outlined.WorkspacePremium,
                    title = "Samvidhan Ace",
                    isUnlocked = totalScore >= 25,
                    requirement = "25 points",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Question Format Breakdown
        item {
            Text(
                text = "Performance by Question Format",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FormatStatCard(
                    title = "MCQ",
                    attempts = mcqAttempts,
                    tagColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                FormatStatCard(
                    title = "SATA",
                    attempts = sataAttempts,
                    tagColor = AccentSaffron,
                    modifier = Modifier.weight(1f)
                )
                FormatStatCard(
                    title = "Fill Blanks",
                    attempts = fillAttempts,
                    tagColor = HighlightAntiqueGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Topic Mastery Breakdown
        item {
            Text(
                text = "Constitutional Topic Mastery",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            )
        }

        if (categoryAttempts.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Take your first quiz to see your constitutional topic mastery breakdown here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(categoryAttempts.keys.toList().take(5)) { cat ->
                val attempts = categoryAttempts[cat] ?: emptyList()
                val catTotal = attempts.size
                val catCorrect = attempts.count { it.isCorrect }
                val catAccuracy = if (catTotal > 0) (catCorrect * 100) / catTotal else 0

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = SerifFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.5.sp
                                )
                            )
                            Text(
                                text = "$catCorrect/$catTotal ($catAccuracy%)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (catAccuracy >= 60) SuccessGreen else MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { catAccuracy / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (catAccuracy >= 60) SuccessGreen else HighlightAntiqueGold,
                            trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }

        // Action Buttons
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onStartNewQuiz,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("dashboard_start_quiz_btn")
            ) {
                Icon(imageVector = Icons.Outlined.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Launch New Practice Quiz", fontWeight = FontWeight.Bold)
            }

            if (totalAttempts > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showClearConfirmDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_clear_stats_btn")
                ) {
                    Icon(imageVector = Icons.Outlined.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset Score & History")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = {
                Text(
                    text = "Reset Cumulative Score?",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = SerifFontFamily, fontWeight = FontWeight.Bold)
                )
            },
            text = { Text("This will clear all recorded quiz attempts, cumulative points, and wrong answer review logs from your device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearConfirmDialog = false
                    }
                ) {
                    Text("Clear All", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun MetricColumn(
    value: String,
    label: String,
    valueColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = SerifFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = valueColor
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Seals or medals with gold rings, not plain icons.
 */
@Composable
private fun SealMedalCard(
    icon: ImageVector,
    title: String,
    isUnlocked: Boolean,
    requirement: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (isUnlocked) HighlightAntiqueGold else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Concentric Gold Ring Seal
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(
                        1.5.dp,
                        if (isUnlocked) HighlightAntiqueGold else MaterialTheme.colorScheme.outlineVariant,
                        CircleShape
                    )
                    .padding(3.dp)
                    .border(
                        0.8.dp,
                        if (isUnlocked) HighlightAntiqueGold.copy(alpha = 0.5f) else Color.Transparent,
                        CircleShape
                    )
                    .background(
                        if (isUnlocked) HighlightAntiqueGold.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isUnlocked) icon else Icons.Outlined.Verified,
                    contentDescription = null,
                    tint = if (isUnlocked) HighlightAntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = SerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp
                ),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isUnlocked) "Honored" else requirement,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = SansFontFamily,
                    fontSize = 10.sp,
                    fontWeight = if (isUnlocked) FontWeight.Bold else FontWeight.Normal,
                    color = if (isUnlocked) HighlightAntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun FormatStatCard(
    title: String,
    attempts: List<QuizAttempt>,
    tagColor: Color,
    modifier: Modifier = Modifier
) {
    val total = attempts.size
    val correct = attempts.count { it.isCorrect }
    val acc = if (total > 0) (correct * 100) / total else 0

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = SansFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = tagColor
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = if (total > 0) "$acc%" else "--",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            )
            Text(
                text = "$correct/$total correct",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
