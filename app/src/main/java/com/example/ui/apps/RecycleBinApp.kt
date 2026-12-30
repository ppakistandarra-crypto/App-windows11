package com.example.ui.apps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.VirtualFileEntity
import com.example.ui.theme.AccentExplorer
import com.example.ui.theme.LocalFluentColors

@Composable
fun RecycleBinApp(
    trashedFiles: List<VirtualFileEntity>,
    onRestore: (Long) -> Unit,
    onDeletePermanently: (Long) -> Unit,
    onEmptyAll: () -> Unit
) {
    val fluent = LocalFluentColors.current

    Column(modifier = Modifier.fillMaxSize().background(fluent.windowSurface)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("سلة المحذوفات (${trashedFiles.size})", style = MaterialTheme.typography.titleMedium, color = fluent.textPrimary)
            if (trashedFiles.isNotEmpty()) {
                Button(
                    onClick = onEmptyAll,
                    colors = ButtonDefaults.buttonColors(containerColor = fluent.danger)
                ) {
                    Text("إفراغ السلة")
                }
            }
        }
        HorizontalDivider(color = fluent.border)

        if (trashedFiles.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.DeleteOutline, null, tint = fluent.textSecondary.copy(0.5f), modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("سلة المحذوفات فارغة", style = MaterialTheme.typography.titleMedium, color = fluent.textSecondary)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(trashedFiles, key = { it.id }) { file ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = fluent.card,
                        border = BorderStroke(0.5.dp, fluent.border)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (file.isDirectory) Icons.Rounded.Folder else Icons.Rounded.Description,
                                null,
                                tint = if (file.isDirectory) AccentExplorer else fluent.accent,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.name, style = MaterialTheme.typography.labelLarge, color = fluent.textPrimary)
                                Text("المسار الأصلي: ${file.originalParent}", style = MaterialTheme.typography.labelSmall, color = fluent.textSecondary)
                            }
                            IconButton(onClick = { onRestore(file.id) }) {
                                Icon(Icons.Rounded.RestoreFromTrash, "استعادة", tint = fluent.success)
                            }
                            IconButton(onClick = { onDeletePermanently(file.id) }) {
                                Icon(Icons.Rounded.DeleteForever, "حذف نهائي", tint = fluent.danger)
                            }
                        }
                    }
                }
            }
        }
    }
}
