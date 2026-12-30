package com.example.ui.shell

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.WindowInstance
import com.example.ui.theme.LocalFluentColors

@Composable
fun TaskViewOverlay(
    windows: List<WindowInstance>,
    focusedWindowId: String?,
    onSelectWindow: (String) -> Unit,
    onCloseWindow: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val fluent = LocalFluentColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(onClick = onDismiss)
            .padding(20.dp)
            .testTag("task_view_overlay")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "عرض المهام (${windows.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "إغلاق عرض المهام",
                        tint = Color.White
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            if (windows.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.DesktopWindows,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "لا توجد نوافذ مفتوحة حالياً",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 180.dp),
                    contentPadding = PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(windows, key = { it.id }) { win ->
                        val active = win.id == focusedWindowId && !win.isMinimized
                        Surface(
                            modifier = Modifier
                                .height(130.dp)
                                .clickable { onSelectWindow(win.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = fluent.mica,
                            border = BorderStroke(
                                width = if (active) 2.dp else 1.dp,
                                color = if (active) fluent.accent else fluent.border
                            )
                        ) {
                            Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BuiltInAppIcon(win.app, size = 24.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = win.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = fluent.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { onCloseWindow(win.id) },
                                        modifier = Modifier.testTag("taskview_close_${win.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "إغلاق النافذة",
                                            tint = fluent.danger,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = if (win.isMinimized) "مصغّرة في شريط المهام" else "مفتوحة الآن",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = fluent.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
