package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VirtualFileEntity
import com.example.ui.theme.ArabicSansFamily
import com.example.ui.theme.LocalFluentColors

@Composable
fun NotepadApp(
    launchFileId: Long?,
    loadFile: suspend (Long) -> VirtualFileEntity?,
    onSaveFile: suspend (id: Long?, name: String, content: String) -> Long,
    onSavedToast: (String) -> Unit
) {
    val fluent = LocalFluentColors.current
    var currentFileId by remember { mutableStateOf(launchFileId) }
    var fileName by remember { mutableStateOf("بدون عنوان.txt") }
    var text by remember { mutableStateOf("") }
    var fontSizeSp by remember { mutableFloatStateOf(15f) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var saveNameInput by remember { mutableStateOf(fileName) }
    var triggerSave by remember { mutableStateOf(false) }

    LaunchedEffect(launchFileId) {
        if (launchFileId != null) {
            loadFile(launchFileId)?.let { file ->
                currentFileId = file.id
                fileName = file.name
                text = file.textContent
            }
        }
    }

    LaunchedEffect(triggerSave) {
        if (triggerSave) {
            val savedId = onSaveFile(currentFileId, fileName, text)
            currentFileId = savedId
            onSavedToast("تم حفظ $fileName")
            triggerSave = false
        }
    }

    val wordCount = remember(text) {
        if (text.isBlank()) 0 else text.trim().split(Regex("\\s+")).size
    }

    Column(modifier = Modifier.fillMaxSize().background(fluent.windowSurface)) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(fluent.card)
                .padding(horizontal = 10.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = fileName,
                style = MaterialTheme.typography.labelLarge,
                color = fluent.textPrimary,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = {
                currentFileId = null
                fileName = "بدون عنوان.txt"
                text = ""
            }) {
                Icon(Icons.Rounded.Add, "مستند جديد", tint = fluent.textPrimary, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = { fontSizeSp = (fontSizeSp - 2f).coerceAtLeast(11f) }) {
                Icon(Icons.Rounded.TextDecrease, "تصغير الخط", tint = fluent.textPrimary, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = { fontSizeSp = (fontSizeSp + 2f).coerceAtMost(28f) }) {
                Icon(Icons.Rounded.TextIncrease, "تكبير الخط", tint = fluent.textPrimary, modifier = Modifier.size(20.dp))
            }
            IconButton(
                onClick = {
                    if (currentFileId == null) {
                        saveNameInput = fileName
                        showSaveDialog = true
                    } else {
                        triggerSave = true
                    }
                },
                modifier = Modifier.testTag("notepad_save_btn")
            ) {
                Icon(Icons.Rounded.Save, "حفظ", tint = fluent.accent, modifier = Modifier.size(20.dp))
            }
        }

        HorizontalDivider(color = fluent.border)

        BasicTextField(
            value = text,
            onValueChange = { text = it },
            textStyle = TextStyle(
                fontFamily = ArabicSansFamily,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 1.55f).sp,
                color = fluent.textPrimary
            ),
            cursorBrush = SolidColor(fluent.accent),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(14.dp)
                .testTag("notepad_editor_input"),
            decorationBox = { inner ->
                if (text.isEmpty()) {
                    Text(
                        text = "ابدأ بالكتابة هنا...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = fluent.textSecondary.copy(alpha = 0.6f)
                    )
                }
                inner()
            }
        )

        HorizontalDivider(color = fluent.border)

        // Status bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(fluent.card)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "الكلمات: $wordCount  |  الأحرف: ${text.length}",
                style = MaterialTheme.typography.labelSmall,
                color = fluent.textSecondary
            )
            Text(
                text = "UTF-8  |  ${fontSizeSp.toInt()}sp",
                style = MaterialTheme.typography.labelSmall,
                color = fluent.textSecondary
            )
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("حفظ الملف في المستندات") },
            text = {
                OutlinedTextField(
                    value = saveNameInput,
                    onValueChange = { saveNameInput = it },
                    singleLine = true,
                    placeholder = { Text("اسم الملف") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val cleaned = saveNameInput.trim().ifBlank { "مستند.txt" }
                    fileName = if (cleaned.endsWith(".txt", true)) cleaned else "$cleaned.txt"
                    showSaveDialog = false
                    triggerSave = true
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("إلغاء") }
            }
        )
    }
}
