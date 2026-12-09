package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QuestionType
import com.example.data.remote.GeneratedQuestionItem
import com.example.ui.components.OrnamentalDivider
import com.example.ui.theme.AccentSaffron
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.HighlightAntiqueGold
import com.example.ui.theme.SansFontFamily
import com.example.ui.theme.SerifFontFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateQuestionScreen(
    categories: List<String>,
    isGenerating: Boolean,
    generatedQuestions: List<GeneratedQuestionItem>,
    generationError: String?,
    selectedPdfName: String?,
    onGenerateFromPdf: (pdfBytes: ByteArray?, rawText: String?, fileName: String?, count: Int, preferredType: QuestionType?, category: String?) -> Unit,
    onToggleGeneratedQuestion: (String) -> Unit,
    onImportGeneratedQuestions: () -> Unit,
    onClearGeneratedQuestions: () -> Unit,
    onSaveManualQuestion: (
        text: String,
        type: QuestionType,
        category: String,
        options: List<String>,
        correctAnswers: List<String>,
        explanation: String,
        articleRef: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = PDF AI Importer, 1 = Manual Entry

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Tab Selector (Upload PDF vs Manual Entry)
        SecondaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = HighlightAntiqueGold,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedTab),
                    color = HighlightAntiqueGold,
                    height = 2.5.dp
                )
            },
            divider = {
                HorizontalDivider(
                    thickness = 0.8.dp,
                    color = HighlightAntiqueGold.copy(alpha = 0.3f)
                )
            },
            modifier = Modifier.fillMaxWidth().testTag("create_question_tab_row")
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (selectedTab == 0) HighlightAntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Upload PDF (AI)",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = if (selectedTab == 0) SerifFontFamily else SansFontFamily,
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selectedTab == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                modifier = Modifier.testTag("tab_upload_pdf")
            )

            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (selectedTab == 1) HighlightAntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Manual Entry",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = if (selectedTab == 1) SerifFontFamily else SansFontFamily,
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selectedTab == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                modifier = Modifier.testTag("tab_manual_entry")
            )
        }

        if (selectedTab == 0) {
            PdfImporterView(
                categories = categories,
                isGenerating = isGenerating,
                generatedQuestions = generatedQuestions,
                generationError = generationError,
                selectedPdfName = selectedPdfName,
                onGenerateFromPdf = onGenerateFromPdf,
                onToggleGeneratedQuestion = onToggleGeneratedQuestion,
                onImportGeneratedQuestions = onImportGeneratedQuestions,
                onClearGeneratedQuestions = onClearGeneratedQuestions
            )
        } else {
            ManualQuestionEntryView(
                categories = categories,
                onSaveQuestion = onSaveManualQuestion
            )
        }
    }
}

@Composable
private fun PdfImporterView(
    categories: List<String>,
    isGenerating: Boolean,
    generatedQuestions: List<GeneratedQuestionItem>,
    generationError: String?,
    selectedPdfName: String?,
    onGenerateFromPdf: (pdfBytes: ByteArray?, rawText: String?, fileName: String?, count: Int, preferredType: QuestionType?, category: String?) -> Unit,
    onToggleGeneratedQuestion: (String) -> Unit,
    onImportGeneratedQuestions: () -> Unit,
    onClearGeneratedQuestions: () -> Unit
) {
    val context = LocalContext.current
    var localPdfBytes by remember { mutableStateOf<ByteArray?>(null) }
    var localPdfName by remember { mutableStateOf<String?>(selectedPdfName) }
    var localPdfSizeStr by remember { mutableStateOf<String?>(null) }

    var pasteText by remember { mutableStateOf("") }
    var showPasteBox by remember { mutableStateOf(false) }

    var questionCount by remember { mutableIntStateOf(5) }
    var selectedType by remember { mutableStateOf<QuestionType?>(null) } // null = Mixed
    var selectedCategory by remember { mutableStateOf("All Categories") }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                var fileName = "Constitutional_Document.pdf"
                var fileSize = 0L

                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (cursor.moveToFirst()) {
                        if (nameIndex >= 0) fileName = cursor.getString(nameIndex)
                        if (sizeIndex >= 0) fileSize = cursor.getLong(sizeIndex)
                    }
                }

                val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.readBytes()
                }

                if (bytes != null) {
                    localPdfBytes = bytes
                    localPdfName = fileName
                    localPdfSizeStr = if (fileSize > 0) {
                        String.format("%.1f KB", fileSize / 1024f)
                    } else {
                        String.format("%.1f KB", bytes.size / 1024f)
                    }
                }
            } catch (e: Exception) {
                // Keep graceful state
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }

        // Hero Explainer Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, HighlightAntiqueGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().testTag("pdf_importer_hero_card")
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(HighlightAntiqueGold.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = HighlightAntiqueGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "AI PDF Questionnaire Importer",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = SerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Powered by Gemini 3.5 Flash",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = SansFontFamily,
                                    fontSize = 11.sp
                                ),
                                color = AccentSaffron
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Upload any study notes, court judgments, or past papers. Gemini AI will analyze the legal text and automatically generate structured questions with statutory explanations.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = SansFontFamily,
                            lineHeight = 18.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // PDF Document Picker / Upload Section
        item {
            Text(
                text = "1. Upload PDF Document",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (localPdfName == null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, HighlightAntiqueGold.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            pdfPickerLauncher.launch(arrayOf("application/pdf"))
                        }
                        .testTag("upload_pdf_dropzone")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(HighlightAntiqueGold.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.UploadFile,
                                contentDescription = "Upload PDF",
                                tint = HighlightAntiqueGold,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Tap to Select PDF Document",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = SerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Supports PDF files up to 20MB (bare acts, notes, judgments)",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, HighlightAntiqueGold),
                    modifier = Modifier.fillMaxWidth().testTag("selected_pdf_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(HighlightAntiqueGold.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = HighlightAntiqueGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localPdfName ?: "Document.pdf",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = SansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                ),
                                maxLines = 1
                            )
                            if (localPdfSizeStr != null) {
                                Text(
                                    text = localPdfSizeStr ?: "",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                pdfPickerLauncher.launch(arrayOf("application/pdf"))
                            },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, HighlightAntiqueGold.copy(alpha = 0.5f)),
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Text("Change", style = MaterialTheme.typography.labelSmall)
                        }

                        IconButton(
                            onClick = {
                                localPdfBytes = null
                                localPdfName = null
                                localPdfSizeStr = null
                                onClearGeneratedQuestions()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove file",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Expandable Text Paste Option
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showPasteBox = !showPasteBox }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showPasteBox) "Hide Direct Text Paste" else "Or paste constitutional study text directly",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = SansFontFamily,
                        color = HighlightAntiqueGold,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            AnimatedVisibility(visible = showPasteBox) {
                OutlinedTextField(
                    value = pasteText,
                    onValueChange = { pasteText = it },
                    label = { Text("Paste Study Text or Notes") },
                    placeholder = { Text("Paste bare act articles, summaries, or questions here...") },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HighlightAntiqueGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                )
            }
        }

        // 2. Generation Options
        item {
            Text(
                text = "2. Questions to Generate",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(3, 5, 8, 10).forEach { count ->
                    val isSelected = questionCount == count
                    FilterChip(
                        selected = isSelected,
                        onClick = { questionCount = count },
                        label = {
                            Text(
                                text = "$count Qs",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HighlightAntiqueGold.copy(alpha = 0.2f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            selectedBorderColor = HighlightAntiqueGold,
                            borderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("gen_count_$count")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Preferred Question Format
            Text(
                text = "Format Preference",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = SansFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val formatOptions = listOf<Pair<String, QuestionType?>>(
                    "Mixed" to null,
                    "MCQ" to QuestionType.MCQ,
                    "SATA" to QuestionType.SATA,
                    "Fill Blank" to QuestionType.FILL_BLANK
                )

                formatOptions.forEach { (label, type) ->
                    val isSelected = selectedType == type
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedType = type },
                        label = { Text(label, fontSize = 11.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Generate Action Button
        item {
            val hasContentToAnalyze = (localPdfBytes != null && localPdfBytes!!.isNotEmpty()) || pasteText.isNotBlank()

            Button(
                onClick = {
                    onGenerateFromPdf(
                        localPdfBytes,
                        pasteText.ifBlank { null },
                        localPdfName,
                        questionCount,
                        selectedType,
                        selectedCategory
                    )
                },
                enabled = hasContentToAnalyze && !isGenerating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentSaffron,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("start_pdf_ai_generation_btn")
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Analyzing PDF & Generating...",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                } else {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (hasContentToAnalyze) "Generate $questionCount Questions with Gemini" else "Select PDF or Paste Text Above",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        if (generationError != null) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = generationError,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.error),
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // Staged Questions Review Area
        if (generatedQuestions.isNotEmpty()) {
            item {
                OrnamentalDivider()
                Spacer(modifier = Modifier.height(6.dp))

                val selectedCount = generatedQuestions.count { it.isSelectedForImport }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Generated Questions (${generatedQuestions.size})",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = SerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )
                        )
                        Text(
                            text = "$selectedCount selected for import",
                            style = MaterialTheme.typography.bodySmall,
                            color = HighlightAntiqueGold
                        )
                    }

                    Button(
                        onClick = onImportGeneratedQuestions,
                        enabled = selectedCount > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HighlightAntiqueGold,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("import_selected_questions_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Import ($selectedCount)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            items(generatedQuestions) { q ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        if (q.isSelectedForImport) 1.5.dp else 1.dp,
                        if (q.isSelectedForImport) HighlightAntiqueGold else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleGeneratedQuestion(q.id) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = HighlightAntiqueGold.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "${q.type.displayName} • ${q.category}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = SansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp
                                    ),
                                    color = HighlightAntiqueGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            Checkbox(
                                checked = q.isSelectedForImport,
                                onCheckedChange = { onToggleGeneratedQuestion(q.id) },
                                colors = CheckboxDefaults.colors(checkedColor = HighlightAntiqueGold)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = q.text,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = SerifFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                lineHeight = 21.sp
                            )
                        )

                        if (q.options.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                q.options.forEachIndexed { idx, opt ->
                                    val optLetter = ('a'.code + idx).toChar().toString()
                                    val isCorrect = q.correctAnswers.contains(optLetter)

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (isCorrect) SuccessGreenContainer.copy(alpha = 0.6f)
                                                else MaterialTheme.colorScheme.background.copy(alpha = 0.5f)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = "$optLetter)",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCorrect) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = 13.sp,
                                                fontWeight = if (isCorrect) FontWeight.SemiBold else FontWeight.Normal
                                            ),
                                            color = if (isCorrect) SuccessGreen else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Legal Explanation Margin note
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = HighlightAntiqueGold.copy(alpha = 0.08f),
                            border = BorderStroke(0.8.dp, HighlightAntiqueGold.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "CITATION: ${q.articleRef.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = SansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        letterSpacing = 1.sp
                                    ),
                                    color = HighlightAntiqueGold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = q.explanation,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun ManualQuestionEntryView(
    categories: List<String>,
    onSaveQuestion: (
        text: String,
        type: QuestionType,
        category: String,
        options: List<String>,
        correctAnswers: List<String>,
        explanation: String,
        articleRef: String
    ) -> Unit
) {
    var questionText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(QuestionType.MCQ) }
    var selectedCategory by remember { mutableStateOf(categories.getOrNull(1) ?: "Fundamental Rights") }
    var explanation by remember { mutableStateOf("") }
    var articleRef by remember { mutableStateOf("") }

    // Options for MCQ / SATA
    var optionA by remember { mutableStateOf("") }
    var optionB by remember { mutableStateOf("") }
    var optionC by remember { mutableStateOf("") }
    var optionD by remember { mutableStateOf("") }

    // Correct selections
    var mcqCorrectId by remember { mutableStateOf("a") }
    val sataCorrectSet = remember { mutableStateListOf("a") }

    // Fill blank answer
    var fillBlankAnswer by remember { mutableStateOf("") }

    var validationError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }

        // Question Statement
        item {
            Text(
                text = "Question Statement",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = questionText,
                onValueChange = { questionText = it },
                placeholder = { Text("e.g. Which Article guarantees the Right to Equality before Law?") },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HighlightAntiqueGold,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth().testTag("custom_question_text_input")
            )
        }

        // Format & Category Selectors
        item {
            Text(
                text = "Format & Subject Category",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp
                )
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(QuestionType.MCQ, QuestionType.SATA, QuestionType.FILL_BLANK).forEach { type ->
                    val isSelected = selectedType == type
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedType = type },
                        label = { Text(type.displayName, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Options according to type
        when (selectedType) {
            QuestionType.MCQ -> {
                item {
                    Text(
                        text = "Options (Mark the correct answer)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Triple("a", optionA) { txt: String -> optionA = txt },
                            Triple("b", optionB) { txt: String -> optionB = txt },
                            Triple("c", optionC) { txt: String -> optionC = txt },
                            Triple("d", optionD) { txt: String -> optionD = txt }
                        ).forEach { (id, value, setter) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { mcqCorrectId = id }) {
                                    Icon(
                                        imageVector = if (mcqCorrectId == id) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = "Correct option $id",
                                        tint = if (mcqCorrectId == id) SuccessGreen else MaterialTheme.colorScheme.outlineVariant
                                    )
                                }
                                OutlinedTextField(
                                    value = value,
                                    onValueChange = setter,
                                    label = { Text("Option ${id.uppercase()}") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            QuestionType.SATA -> {
                item {
                    Text(
                        text = "Options (Check all that apply)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Triple("a", optionA) { txt: String -> optionA = txt },
                            Triple("b", optionB) { txt: String -> optionB = txt },
                            Triple("c", optionC) { txt: String -> optionC = txt },
                            Triple("d", optionD) { txt: String -> optionD = txt }
                        ).forEach { (id, value, setter) ->
                            val isChecked = sataCorrectSet.contains(id)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = {
                                        if (isChecked) sataCorrectSet.remove(id) else sataCorrectSet.add(id)
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = SuccessGreen)
                                )
                                OutlinedTextField(
                                    value = value,
                                    onValueChange = setter,
                                    label = { Text("Option ${id.uppercase()}") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            QuestionType.FILL_BLANK -> {
                item {
                    Text(
                        text = "Target Answer Term",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = fillBlankAnswer,
                        onValueChange = { fillBlankAnswer = it },
                        placeholder = { Text("e.g. Article 21, Basic Structure, Mandamus") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Citations & Explanation
        item {
            Text(
                text = "Statutory Citation & Explanation",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp
                )
            )
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = articleRef,
                onValueChange = { articleRef = it },
                label = { Text("Constitutional Article / Case Reference") },
                placeholder = { Text("e.g. Article 14 or Kesavananda Bharati (1973)") },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = explanation,
                onValueChange = { explanation = it },
                label = { Text("Legal Explanation") },
                placeholder = { Text("Explain why the answer is correct for future review...") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (validationError != null) {
            item {
                Text(
                    text = validationError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Save Button
        item {
            Button(
                onClick = {
                    if (questionText.isBlank()) {
                        validationError = "Please enter the question statement."
                        return@Button
                    }

                    val optionsList = when (selectedType) {
                        QuestionType.MCQ, QuestionType.SATA -> listOf(optionA, optionB, optionC, optionD)
                        QuestionType.FILL_BLANK -> emptyList()
                    }

                    val correctList = when (selectedType) {
                        QuestionType.MCQ -> listOf(mcqCorrectId)
                        QuestionType.SATA -> sataCorrectSet.toList()
                        QuestionType.FILL_BLANK -> listOf(fillBlankAnswer.trim())
                    }

                    if (selectedType != QuestionType.FILL_BLANK && optionsList.any { it.isBlank() }) {
                        validationError = "Please fill in all 4 options."
                        return@Button
                    }

                    if (selectedType == QuestionType.FILL_BLANK && fillBlankAnswer.isBlank()) {
                        validationError = "Please provide the target answer."
                        return@Button
                    }

                    onSaveQuestion(
                        questionText.trim(),
                        selectedType,
                        selectedCategory,
                        optionsList,
                        correctList,
                        explanation.trim().ifBlank { "Custom question." },
                        articleRef.trim().ifBlank { "Constitution of India" }
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentSaffron,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_manual_question_btn")
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save to Personal Bank", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
