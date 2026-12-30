package com.example.ui.apps

import android.content.Intent
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.VirtualFileEntity
import com.example.model.SystemSnapshot
import com.example.ui.theme.AccentExplorer
import com.example.ui.theme.LocalFluentColors
import java.io.File
import java.util.Locale

@Composable
fun FileExplorerApp(
    allFiles: List<VirtualFileEntity>,
    snapshot: SystemSnapshot,
    initialFolder: String = "THIS_PC",
    onOpenTextFile: (Long) -> Unit,
    onOpenMediaUri: (String) -> Unit,
    onCreateFolder: (parent: String, name: String) -> Unit,
    onCreateTextFile: (parent: String, name: String) -> Unit,
    onImportExternal: (parent: String, name: String, uri: String, mimeType: String, size: Long) -> Unit,
    onDeleteToTrash: (Long) -> Unit
) {
    val fluent = LocalFluentColors.current
    val context = LocalContext.current
    var currentFolder by remember(initialFolder) { mutableStateOf(initialFolder) }
    var searchQuery by remember { mutableStateOf("") }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var showNewFileDialog by remember { mutableStateOf(false) }
    var newItemName by remember { mutableStateOf("") }

    // Zero-permission Android Photo Picker
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri) ?: "image/*"
            val targetFolder = if (currentFolder == "THIS_PC") "/الصور" else currentFolder
            var name = "وسائط_${System.currentTimeMillis() % 10000}"
            var size = 0L
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val ni = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val si = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (ni >= 0) name = cursor.getString(ni) ?: name
                    if (si >= 0) size = cursor.getLong(si)
                }
            }
            onImportExternal(targetFolder, name, uri.toString(), mime, size)
        }
    }

    // Zero-permission Storage Access Framework (Documents)
    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
            val targetFolder = if (currentFolder == "THIS_PC") "/التنزيلات" else currentFolder
            var name = "ملف_${System.currentTimeMillis() % 10000}"
            var size = 0L
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val ni = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val si = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (ni >= 0) name = cursor.getString(ni) ?: name
                    if (si >= 0) size = cursor.getLong(si)
                }
            }
            onImportExternal(targetFolder, name, uri.toString(), mime, size)
        }
    }

    val displayedFiles = remember(allFiles, currentFolder, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isNotEmpty()) {
            allFiles.filter { it.name.lowercase().contains(q) }
        } else {
            val folderKey = if (currentFolder == "THIS_PC") "/" else currentFolder
            allFiles.filter { it.parentFolder == folderKey }
                .sortedWith(compareByDescending<VirtualFileEntity> { it.isDirectory }.thenBy { it.name })
        }
    }

    val quickLocations = listOf(
        "THIS_PC" to "هذا الكمبيوتر",
        "/" to "القرص المحلي (C:)",
        "/المستندات" to "المستندات",
        "/الصور" to "الصور",
        "/التنزيلات" to "التنزيلات",
        "/الموسيقى" to "الموسيقى"
    )

    Column(modifier = Modifier.fillMaxSize().background(fluent.windowSurface)) {
        // Toolbar Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = {
                    currentFolder = when {
                        currentFolder == "THIS_PC" || currentFolder == "/" -> "THIS_PC"
                        currentFolder.lastIndexOf("/") <= 0 -> "/"
                        else -> currentFolder.substringBeforeLast("/")
                    }
                },
                modifier = Modifier.testTag("explorer_up_btn")
            ) {
                Icon(Icons.Rounded.ArrowUpward, "أعلى", tint = fluent.textPrimary, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = { currentFolder = "THIS_PC"; searchQuery = "" }) {
                Icon(Icons.Rounded.Home, "الرئيسية", tint = fluent.textPrimary, modifier = Modifier.size(20.dp))
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = fluent.card,
                border = BorderStroke(0.5.dp, fluent.border),
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Folder, null, tint = AccentExplorer, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (currentFolder == "THIS_PC") "هذا الكمبيوتر" else "C:${currentFolder}",
                        style = MaterialTheme.typography.bodySmall,
                        color = fluent.textPrimary
                    )
                }
            }
            IconButton(onClick = { newItemName = ""; showNewFolderDialog = true }) {
                Icon(Icons.Rounded.CreateNewFolder, "مجلد جديد", tint = fluent.accent, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = { newItemName = ""; showNewFileDialog = true }) {
                Icon(Icons.Rounded.NoteAdd, "ملف نصي جديد", tint = fluent.accent, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
            }) {
                Icon(Icons.Rounded.PermMedia, "استيراد صورة/فيديو من الهاتف", tint = fluent.success, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = { docPicker.launch(arrayOf("*/*")) }) {
                Icon(Icons.Rounded.UploadFile, "فتح ملف من الهاتف", tint = fluent.textPrimary, modifier = Modifier.size(20.dp))
            }
        }

        // Quick-access chips + search
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickLocations.forEach { (path, label) ->
                    val selected = currentFolder == path && searchQuery.isEmpty()
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) fluent.accent.copy(alpha = 0.2f) else fluent.card,
                        border = BorderStroke(0.5.dp, if (selected) fluent.accent else fluent.border),
                        modifier = Modifier
                            .height(36.dp)
                            .clickable {
                                currentFolder = path
                                searchQuery = ""
                            }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) fluent.accent else fluent.textPrimary
                            )
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("ابحث في الملفات...", style = MaterialTheme.typography.bodySmall) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, modifier = Modifier.size(18.dp)) },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .testTag("explorer_search_input")
        )

        HorizontalDivider(color = fluent.border, modifier = Modifier.padding(top = 4.dp))

        // Main Area
        if (currentFolder == "THIS_PC" && searchQuery.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("الأجهزة ومحركات الأقراص", style = MaterialTheme.typography.titleMedium, color = fluent.textPrimary)
                val usedPct = (snapshot.storageUsedGb / snapshot.storageTotalGb.coerceAtLeast(1f)).coerceIn(0f, 1f)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = fluent.card,
                    border = BorderStroke(0.5.dp, fluent.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { currentFolder = "/" }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Computer, null, tint = fluent.accent, modifier = Modifier.size(38.dp))
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("القرص المحلي (C:)", style = MaterialTheme.typography.titleMedium, color = fluent.textPrimary)
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { usedPct },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = if (usedPct > 0.85f) fluent.danger else fluent.accent
                            )
                            Spacer(Modifier.height(4.dp))
                            val freeGb = (snapshot.storageTotalGb - snapshot.storageUsedGb).coerceAtLeast(0f)
                            Text(
                                text = String.format(
                                    Locale.ENGLISH,
                                    "متاح %.1f GB من أصل %.1f GB",
                                    freeGb,
                                    snapshot.storageTotalGb
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = fluent.textSecondary
                            )
                        }
                    }
                }

                Text("الوصول السريع", style = MaterialTheme.typography.titleMedium, color = fluent.textPrimary)
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(allFiles.filter { it.parentFolder == "/" && it.isDirectory }, key = { it.id }) { folder ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = fluent.card,
                            border = BorderStroke(0.5.dp, fluent.border),
                            modifier = Modifier.clickable { currentFolder = "/${folder.name}" }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.Folder, null, tint = AccentExplorer, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.height(6.dp))
                                Text(folder.name, style = MaterialTheme.typography.bodySmall, color = fluent.textPrimary, maxLines = 1)
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.PermMedia, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("استيراد وسائط")
                    }
                    Button(
                        onClick = { docPicker.launch(arrayOf("*/*")) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.UploadFile, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("استيراد ملفات")
                    }
                }
            }
        } else if (displayedFiles.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Folder, null, tint = fluent.textSecondary.copy(alpha = 0.5f), modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("هذا المجلد فارغ", style = MaterialTheme.typography.titleMedium, color = fluent.textSecondary)
                    Spacer(Modifier.height(6.dp))
                    Text("أنشئ ملفاً أو استورد وسائط من هاتفك باستخدام الشريط العلوي", style = MaterialTheme.typography.bodySmall, color = fluent.textSecondary)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 112.dp),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(displayedFiles, key = { it.id }) { file ->
                    val isImage = file.mimeType.startsWith("image/")
                    val isVideo = file.mimeType.startsWith("video/") || file.mimeType.startsWith("audio/")
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = fluent.card,
                        border = BorderStroke(0.5.dp, fluent.border),
                        modifier = Modifier
                            .clickable {
                                when {
                                    file.isDirectory -> {
                                        currentFolder = if (file.parentFolder == "/") "/${file.name}"
                                        else "${file.parentFolder}/${file.name}"
                                    }
                                    isImage || isVideo -> {
                                        file.externalUri?.let(onOpenMediaUri)
                                    }
                                    file.mimeType == "text/plain" -> onOpenTextFile(file.id)
                                    file.externalUri != null -> onOpenMediaUri(file.externalUri)
                                    else -> onOpenTextFile(file.id)
                                }
                            }
                            .testTag("file_item_${file.id}")
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                when {
                                    file.isDirectory -> Icon(
                                        Icons.Rounded.Folder, null, tint = AccentExplorer, modifier = Modifier.size(44.dp)
                                    )
                                    isImage && file.externalUri != null -> {
                                        val model = if (file.externalUri.startsWith("/")) File(file.externalUri) else file.externalUri
                                        AsyncImage(
                                            model = model,
                                            contentDescription = file.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(54.dp).clip(RoundedCornerShape(8.dp))
                                        )
                                    }
                                    isVideo -> Icon(
                                        Icons.Rounded.Movie, null, tint = Color(0xFFFF7043), modifier = Modifier.size(44.dp)
                                    )
                                    else -> Icon(
                                        Icons.Rounded.Description, null, tint = fluent.accent, modifier = Modifier.size(44.dp)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = file.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = fluent.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                            IconButton(
                                onClick = { onDeleteToTrash(file.id) },
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = "حذف إلى السلة",
                                    tint = fluent.textSecondary.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("إنشاء مجلد جديد") },
            text = {
                OutlinedTextField(
                    value = newItemName,
                    onValueChange = { newItemName = it },
                    placeholder = { Text("اسم المجلد") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val parent = if (currentFolder == "THIS_PC") "/" else currentFolder
                    onCreateFolder(parent, newItemName.ifBlank { "مجلد جديد" })
                    showNewFolderDialog = false
                }) { Text("إنشاء") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showNewFileDialog) {
        AlertDialog(
            onDismissRequest = { showNewFileDialog = false },
            title = { Text("إنشاء ملف نصي جديد") },
            text = {
                OutlinedTextField(
                    value = newItemName,
                    onValueChange = { newItemName = it },
                    placeholder = { Text("اسم الملف (مثال: ملاحظة.txt)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val parent = if (currentFolder == "THIS_PC") "/المستندات" else currentFolder
                    onCreateTextFile(parent, newItemName.ifBlank { "مستند جديد.txt" })
                    showNewFileDialog = false
                }) { Text("إنشاء") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFileDialog = false }) { Text("إلغاء") }
            }
        )
    }
}
