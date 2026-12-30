package com.example.ui.apps

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.BookmarkEntity
import com.example.data.HistoryEntity
import com.example.ui.theme.LocalFluentColors
import java.net.URLEncoder
import java.util.UUID

private data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "صفحة جديدة",
    val url: String = ""
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EdgeBrowserApp(
    bookmarks: List<BookmarkEntity>,
    history: List<HistoryEntity>,
    initialUrl: String? = null,
    onAddBookmark: (title: String, url: String) -> Unit,
    onRecordHistory: (title: String, url: String) -> Unit,
    onClearHistory: () -> Unit
) {
    val fluent = LocalFluentColors.current
    val tabs = remember {
        mutableStateListOf(
            BrowserTab(
                title = if (initialUrl.isNullOrBlank()) "صفحة جديدة" else initialUrl,
                url = initialUrl.orEmpty()
            )
        )
    }
    var activeTabId by remember { mutableStateOf(tabs.first().id) }
    val activeTab = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()

    var addressInput by remember(activeTabId) { mutableStateOf(activeTab.url) }
    var progress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var desktopMode by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    fun resolveInputToUrl(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() -> ""
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> "https://www.google.com/search?q=${URLEncoder.encode(trimmed, "UTF-8")}"
        }
    }

    fun navigateTo(raw: String) {
        val target = resolveInputToUrl(raw)
        val idx = tabs.indexOfFirst { it.id == activeTabId }
        if (idx >= 0) {
            tabs[idx] = tabs[idx].copy(url = target, title = if (target.isEmpty()) "صفحة جديدة" else target)
        }
        addressInput = target
        if (target.isNotEmpty()) {
            webViewRef?.loadUrl(target)
        }
    }

    val isBookmarked = bookmarks.any { it.url == activeTab.url && activeTab.url.isNotBlank() }

    Column(modifier = Modifier.fillMaxSize().background(fluent.windowSurface)) {
        // Tab bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(fluent.titleBar)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEach { tab ->
                val selected = tab.id == activeTabId
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) fluent.windowSurface else fluent.card.copy(alpha = 0.55f),
                    border = if (selected) BorderStroke(0.5.dp, fluent.border) else null,
                    modifier = Modifier
                        .height(38.dp)
                        .clickable {
                            activeTabId = tab.id
                            addressInput = tab.url
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Language, null, tint = fluent.accent, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = fluent.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.width(96.dp)
                        )
                        if (tabs.size > 1) {
                            IconButton(onClick = {
                                val remIdx = tabs.indexOfFirst { it.id == tab.id }
                                if (remIdx >= 0) {
                                    tabs.removeAt(remIdx)
                                    if (activeTabId == tab.id) {
                                        activeTabId = tabs.first().id
                                        addressInput = tabs.first().url
                                    }
                                }
                            }) {
                                Icon(Icons.Rounded.Close, "إغلاق تبويب", modifier = Modifier.size(14.dp), tint = fluent.textSecondary)
                            }
                        } else {
                            Spacer(Modifier.width(8.dp))
                        }
                    }
                }
            }
            IconButton(
                onClick = {
                    val t = BrowserTab()
                    tabs.add(t)
                    activeTabId = t.id
                    addressInput = ""
                },
                modifier = Modifier.testTag("edge_new_tab_btn")
            ) {
                Icon(Icons.Rounded.Add, "تبويب جديد", tint = fluent.textPrimary, modifier = Modifier.size(20.dp))
            }
        }

        // Address bar row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { webViewRef?.goBack() }) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, "رجوع", tint = fluent.textPrimary, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = { webViewRef?.goForward() }) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "تقدم", tint = fluent.textPrimary, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = { webViewRef?.reload() }) {
                Icon(Icons.Rounded.Refresh, "تحديث", tint = fluent.textPrimary, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = { navigateTo("") }) {
                Icon(Icons.Rounded.Home, "الصفحة الرئيسية", tint = fluent.textPrimary, modifier = Modifier.size(20.dp))
            }

            OutlinedTextField(
                value = addressInput,
                onValueChange = { addressInput = it },
                placeholder = { Text("ابحث في الويب أو أدخل رابطاً...", style = MaterialTheme.typography.bodySmall) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { navigateTo(addressInput) }),
                modifier = Modifier
                    .weight(1f)
                    .testTag("edge_address_input")
            )

            IconButton(onClick = {
                if (activeTab.url.isNotBlank() && !isBookmarked) {
                    onAddBookmark(activeTab.title, activeTab.url)
                }
            }) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = "إضافة للمفضلة",
                    tint = if (isBookmarked) fluent.accent else fluent.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = {
                desktopMode = !desktopMode
                webViewRef?.settings?.userAgentString = if (desktopMode) {
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                } else null
                webViewRef?.reload()
            }) {
                Icon(
                    Icons.Rounded.DesktopWindows,
                    contentDescription = "وضع سطح المكتب",
                    tint = if (desktopMode) fluent.accent else fluent.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = { showHistory = true }) {
                Icon(Icons.Rounded.History, "السجل", tint = fluent.textPrimary, modifier = Modifier.size(20.dp))
            }
        }

        if (isLoading && progress in 1..99) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth().height(2.5.dp),
                color = fluent.accent
            )
        } else {
            HorizontalDivider(color = fluent.border)
        }

        // Body: Home quick-dial OR live WebView
        if (activeTab.url.isBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "متصفح Edge",
                    style = MaterialTheme.typography.headlineMedium,
                    color = fluent.accent
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "تصفح الإنترنت بسرعة مع دعم التبويبات والمفضلة ووضع سطح المكتب",
                    style = MaterialTheme.typography.bodySmall,
                    color = fluent.textSecondary
                )
                Spacer(Modifier.height(20.dp))
                Text("المفضلة السريعة", style = MaterialTheme.typography.titleMedium, color = fluent.textPrimary)
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 110.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(bookmarks, key = { it.id }) { bm ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = fluent.card,
                            border = BorderStroke(0.5.dp, fluent.border),
                            modifier = Modifier.clickable { navigateTo(bm.url) }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.Language, null, tint = fluent.accent, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.height(6.dp))
                                Text(bm.title, style = MaterialTheme.typography.bodySmall, color = fluent.textPrimary, maxLines = 1)
                            }
                        }
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            settings.setSupportZoom(true)
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false
                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    isLoading = true
                                    url?.let {
                                        addressInput = it
                                        val idx = tabs.indexOfFirst { t -> t.id == activeTabId }
                                        if (idx >= 0) tabs[idx] = tabs[idx].copy(url = it)
                                    }
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                    val t = view?.title?.ifBlank { url } ?: url.orEmpty()
                                    val u = url.orEmpty()
                                    val idx = tabs.indexOfFirst { tab -> tab.id == activeTabId }
                                    if (idx >= 0) tabs[idx] = tabs[idx].copy(title = t, url = u)
                                    if (u.startsWith("http")) onRecordHistory(t, u)
                                }
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress
                                }
                            }
                            loadUrl(activeTab.url)
                            webViewRef = this
                        }
                    },
                    update = { wv ->
                        webViewRef = wv
                        if (activeTab.url.isNotBlank() && wv.url != activeTab.url && !isLoading) {
                            wv.loadUrl(activeTab.url)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
            DisposableEffect(Unit) {
                onDispose {
                    webViewRef?.destroy()
                    webViewRef = null
                }
            }
        }
    }

    if (showHistory) {
        AlertDialog(
            onDismissRequest = { showHistory = false },
            title = { Text("سجل التصفح") },
            text = {
                if (history.isEmpty()) {
                    Text("السجل فارغ حالياً")
                } else {
                    LazyColumn(modifier = Modifier.height(260.dp)) {
                        items(history, key = { it.id }) { h ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showHistory = false
                                        navigateTo(h.url)
                                    }
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(h.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(h.url, style = MaterialTheme.typography.labelSmall, color = fluent.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            HorizontalDivider(color = fluent.border)
                        }
                    }
                }
            },
            confirmButton = {
                if (history.isNotEmpty()) {
                    TextButton(onClick = { onClearHistory() }) { Text("مسح السجل") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showHistory = false }) { Text("إغلاق") }
            }
        )
    }
}
