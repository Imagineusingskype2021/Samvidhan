package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.HighlightOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QuestionType
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedContainer
import com.example.ui.theme.HighlightAntiqueGold
import com.example.ui.theme.SansFontFamily
import com.example.ui.theme.SerifFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.viewmodel.ActiveQuestionState

@Composable
fun ActiveQuizScreen(
    questionState: ActiveQuestionState?,
    currentIndex: Int,
    totalQuestions: Int,
    onSelectOption: (optionId: String, isSata: Boolean) -> Unit,
    onUpdateFillBlank: (String) -> Unit,
    onSubmitAnswer: () -> Unit,
    onProceedNext: () -> Unit,
    onLeaveQuiz: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val hapticFeedback = LocalHapticFeedback.current
    var showExitConfirmDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        showExitConfirmDialog = true
    }

    if (showExitConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showExitConfirmDialog = false },
            title = {
                Text(
                    text = "Leave Quiz in Progress?",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = SerifFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            text = {
                Text(
                    text = "Your answers in this session will not be completed. Are you sure you want to exit?",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = SansFontFamily
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirmDialog = false
                        onLeaveQuiz()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Exit Quiz", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showExitConfirmDialog = false }
                ) {
                    Text("Keep Playing")
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (questionState == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "No active question",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = SerifFontFamily)
            )
        }
        return
    }

    val question = questionState.question
    val isSubmitted = questionState.isSubmitted
    val isCorrect = questionState.isCorrect
    var showHint by remember(question.id) { mutableStateOf(false) }

    // Haptics when answer is submitted
    LaunchedEffect(isSubmitted) {
        if (isSubmitted) {
            if (isCorrect) {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            } else {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item { Spacer(modifier = Modifier.height(6.dp)) }

        // Segmented Progress Bar (one segment per question)
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "QUESTION ${currentIndex + 1} OF $totalQuestions",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SansFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            fontSize = 11.sp
                        ),
                        color = HighlightAntiqueGold
                    )
                    Text(
                        text = question.type.displayName.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp,
                            fontSize = 10.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Segmented Progress Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (i in 0 until totalQuestions) {
                        val segmentColor = when {
                            i < currentIndex -> MaterialTheme.colorScheme.primary
                            i == currentIndex -> HighlightAntiqueGold
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(segmentColor)
                        )
                    }
                }
            }
        }

        // Exam Paper Question Presentation (No card wrapper, large serif text)
        item {
            Column(modifier = Modifier.fillMaxWidth().testTag("active_question_card")) {
                Surface(
                    color = HighlightAntiqueGold.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = question.category,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = HighlightAntiqueGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = question.text,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = SerifFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 21.sp,
                        lineHeight = 29.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (question.type == QuestionType.SATA) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Select all applicable constitutional provisions, then submit.",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SansFontFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 12.sp
                        ),
                        color = AccentSaffron
                    )
                }
            }
        }

        // Light, roomy options with animated spring border on selection
        when (question.type) {
            QuestionType.MCQ -> {
                items(question.options.size) { idx ->
                    val opt = question.options[idx]
                    val isSelected = questionState.userSelection.contains(opt.id)
                    val isCorrectOption = question.correctAnswers.contains(opt.id)

                    val animatedBorderWidth by animateDpAsState(
                        targetValue = if (isSelected || (isSubmitted && isCorrectOption)) 2.dp else 1.dp,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "border_width"
                    )

                    val backgroundColor = when {
                        !isSubmitted && isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        isSubmitted && isCorrectOption -> SuccessGreenContainer.copy(alpha = 0.6f)
                        isSubmitted && isSelected && !isCorrectOption -> ErrorRedContainer.copy(alpha = 0.6f)
                        else -> MaterialTheme.colorScheme.surface
                    }

                    val borderColor = when {
                        !isSubmitted && isSelected -> MaterialTheme.colorScheme.primary
                        isSubmitted && isCorrectOption -> SuccessGreen
                        isSubmitted && isSelected && !isCorrectOption -> ErrorRed
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = backgroundColor,
                        border = BorderStroke(animatedBorderWidth, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSubmitted) {
                                onSelectOption(opt.id, false)
                            }
                            .testTag("mcq_option_${opt.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Letter badge
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isSubmitted && isCorrectOption -> SuccessGreen
                                            isSubmitted && isSelected && !isCorrectOption -> ErrorRed
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.background
                                        }
                                    )
                                    .then(
                                        if (!isSelected && !isSubmitted)
                                            Modifier.background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSubmitted && isCorrectOption) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else if (isSubmitted && isSelected && !isCorrectOption) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        text = opt.id.uppercase(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = SerifFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = opt.text,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = SansFontFamily,
                                    fontSize = 14.5.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (!isSubmitted) {
                    item {
                        Button(
                            onClick = onSubmitAnswer,
                            enabled = questionState.userSelection.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentSaffron,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("mcq_submit_btn")
                        ) {
                            Text(
                                text = if (questionState.userSelection.isNotEmpty()) "Confirm & Submit Answer" else "Choose an Option Above",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            QuestionType.SATA -> {
                items(question.options.size) { idx ->
                    val opt = question.options[idx]
                    val isChecked = questionState.userSelection.contains(opt.id)
                    val isCorrectOption = question.correctAnswers.contains(opt.id)

                    val animatedBorderWidth by animateDpAsState(
                        targetValue = if (isChecked || (isSubmitted && isCorrectOption)) 2.dp else 1.dp,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "sata_border"
                    )

                    val backgroundColor = when {
                        !isSubmitted && isChecked -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        isSubmitted && isCorrectOption -> SuccessGreenContainer.copy(alpha = 0.6f)
                        isSubmitted && isChecked && !isCorrectOption -> ErrorRedContainer.copy(alpha = 0.6f)
                        else -> MaterialTheme.colorScheme.surface
                    }

                    val borderColor = when {
                        !isSubmitted && isChecked -> MaterialTheme.colorScheme.primary
                        isSubmitted && isCorrectOption -> SuccessGreen
                        isSubmitted && isChecked && !isCorrectOption -> ErrorRed
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = backgroundColor,
                        border = BorderStroke(animatedBorderWidth, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSubmitted) {
                                onSelectOption(opt.id, true)
                            }
                            .testTag("sata_option_${opt.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = if (!isSubmitted) {
                                    { onSelectOption(opt.id, true) }
                                } else null,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = if (isSubmitted) {
                                        if (isCorrectOption) SuccessGreen else ErrorRed
                                    } else MaterialTheme.colorScheme.primary
                                )
                            )

                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = opt.text,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = SansFontFamily,
                                    fontSize = 14.5.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = if (isChecked) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (!isSubmitted) {
                    item {
                        Button(
                            onClick = onSubmitAnswer,
                            enabled = questionState.userSelection.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentSaffron,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("sata_submit_btn")
                        ) {
                            Text(
                                text = "Submit Selection (${questionState.userSelection.size} chosen)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            QuestionType.FILL_BLANK -> {
                item {
                    val typedAnswer = questionState.userSelection.firstOrNull() ?: ""
                    Column {
                        OutlinedTextField(
                            value = typedAnswer,
                            onValueChange = { onUpdateFillBlank(it) },
                            enabled = !isSubmitted,
                            label = { Text("Your Answer") },
                            placeholder = { Text("Enter statutory term, name, or article...") },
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
                                .testTag("fill_blank_input_field")
                        )

                        if (!isSubmitted) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (question.hint != null) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.clickable { showHint = !showHint }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.HelpOutline,
                                                contentDescription = null,
                                                tint = HighlightAntiqueGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (showHint) "Hint: ${question.hint}" else "Show Hint",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }

                                Button(
                                    onClick = onSubmitAnswer,
                                    enabled = typedAnswer.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AccentSaffron,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("fill_blank_submit_btn")
                                ) {
                                    Text("Submit Answer", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Submitted State: Immediate Feedback & Margin Note Style Annotation
        if (isSubmitted) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isCorrect) SuccessGreenContainer else ErrorRedContainer,
                    border = BorderStroke(1.dp, if (isCorrect) SuccessGreen.copy(alpha = 0.5f) else ErrorRed.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("feedback_result_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Outlined.CheckCircleOutline else Icons.Outlined.HighlightOff,
                            contentDescription = null,
                            tint = if (isCorrect) SuccessGreen else ErrorRed,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isCorrect) "Correct • +1 Point" else "Incorrect • 0 Points",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = SerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = if (isCorrect) SuccessGreen else ErrorRed
                                )
                            )
                            Text(
                                text = if (isCorrect)
                                    "Your constitutional reasoning is sound."
                                else
                                    "No point awarded. Review the legal annotation below.",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isCorrect) Color(0xFF14532D) else Color(0xFF7F1D1D)
                            )
                        }
                    }
                }
            }

            // Legal Annotation ("Margin Note" style with antique gold left rule and small caps reference)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explanation_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        // Gold Left Rule (legal margin note bar)
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .fillMaxHeight()
                                .background(HighlightAntiqueGold)
                        )

                        Column(modifier = Modifier.padding(16.dp).weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "CONSTITUTIONAL ANNOTATION",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = SansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.2.sp,
                                        fontSize = 10.sp
                                    ),
                                    color = HighlightAntiqueGold
                                )

                                Text(
                                    text = question.articleRef.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = SerifFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = SerifFontFamily,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Next / Proceed Button
            item {
                Button(
                    onClick = onProceedNext,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("quiz_next_question_btn")
                ) {
                    Text(
                        text = if (currentIndex + 1 < totalQuestions) "Proceed to Next Question" else "Complete Quiz & View Results",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
