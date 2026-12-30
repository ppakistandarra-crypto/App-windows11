package com.example.ui.apps

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.ui.theme.LocalFluentColors
import java.io.File

@Composable
fun MediaPlayerApp(initialMediaUri: String? = null) {
    val fluent = LocalFluentColors.current
    val context = LocalContext.current
    var selectedUri by remember(initialMediaUri) { mutableStateOf(initialMediaUri) }
    var mimeType by remember(initialMediaUri) {
        val detected = when {
            initialMediaUri == null -> ""
            initialMediaUri.endsWith(".png", true) || initialMediaUri.endsWith(".jpg", true) -> "image/*"
            initialMediaUri.startsWith("content://") -> context.contentResolver.getType(Uri.parse(initialMediaUri)).orEmpty()
            else -> "image/*"
        }
        mutableStateOf(detected)
    }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri.toString()
            mimeType = context.contentResolver.getType(uri).orEmpty()
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri.toString()
            mimeType = context.contentResolver.getType(uri) ?: "audio/*"
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF121418))) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1C2026))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                },
                modifier = Modifier.testTag("media_pick_visual_btn")
            ) {
                Icon(Icons.Rounded.PermMedia, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("صور وفيديو")
            }
            Button(onClick = { audioPicker.launch(arrayOf("audio/*")) }) {
                Icon(Icons.Rounded.AudioFile, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("صوت")
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val uriStr = selectedUri
            when {
                uriStr.isNullOrBlank() -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Rounded.PlayCircleOutline,
                            null,
                            tint = fluent.accent.copy(alpha = 0.8f),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("اختر صورة أو فيديو أو ملف صوتي لتشغيله", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.titleMedium)
                    }
                }
                mimeType.startsWith("image/") -> {
                    val model: Any = if (uriStr.startsWith("/")) File(uriStr) else Uri.parse(uriStr)
                    AsyncImage(
                        model = model,
                        contentDescription = "عرض الصورة",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(12.dp)
                    )
                }
                else -> {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                val controller = MediaController(ctx)
                                controller.setAnchorView(this)
                                setMediaController(controller)
                                setVideoURI(Uri.parse(uriStr))
                                start()
                            }
                        },
                        update = { vv ->
                            vv.setVideoURI(Uri.parse(uriStr))
                            vv.start()
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
