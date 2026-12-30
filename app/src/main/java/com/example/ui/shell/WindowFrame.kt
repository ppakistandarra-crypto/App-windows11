package com.example.ui.shell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.model.SnapMode
import com.example.model.WindowInstance
import com.example.ui.theme.LocalFluentColors
import kotlin.math.roundToInt

@Composable
fun WindowFrame(
    window: WindowInstance,
    isFocused: Boolean,
    isCompactPortrait: Boolean,
    maxContainerWidth: Dp,
    maxContainerHeight: Dp,
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit,
    onSnap: (SnapMode) -> Unit,
    onDragDelta: (Float, Float) -> Unit,
    onResizeDelta: (Float, Float) -> Unit,
    content: @Composable () -> Unit
) {
    val fluent = LocalFluentColors.current
    val density = LocalDensity.current
    var showSnapMenu by remember { mutableStateOf(false) }

    val effectiveSnap = if (isCompactPortrait) SnapMode.MAXIMIZED else window.snapMode
    val isFloating = effectiveSnap == SnapMode.NONE

    val shape = if (effectiveSnap == SnapMode.MAXIMIZED || isCompactPortrait) {
        RoundedCornerShape(0.dp)
    } else {
        RoundedCornerShape(12.dp)
    }

    val targetW: Dp
    val targetH: Dp
    val posX: Dp
    val posY: Dp

    when (effectiveSnap) {
        SnapMode.MAXIMIZED -> {
            targetW = maxContainerWidth
            targetH = maxContainerHeight
            posX = 0.dp
            posY = 0.dp
        }
        SnapMode.RIGHT_HALF -> {
            targetW = maxContainerWidth / 2
            targetH = maxContainerHeight
            posX = 0.dp
            posY = 0.dp
        }
        SnapMode.LEFT_HALF -> {
            targetW = maxContainerWidth / 2
            targetH = maxContainerHeight
            posX = maxContainerWidth / 2
            posY = 0.dp
        }
        SnapMode.TOP_RIGHT -> {
            targetW = maxContainerWidth / 2
            targetH = maxContainerHeight / 2
            posX = 0.dp
            posY = 0.dp
        }
        SnapMode.TOP_LEFT -> {
            targetW = maxContainerWidth / 2
            targetH = maxContainerHeight / 2
            posX = maxContainerWidth / 2
            posY = 0.dp
        }
        SnapMode.BOTTOM_RIGHT -> {
            targetW = maxContainerWidth / 2
            targetH = maxContainerHeight / 2
            posX = 0.dp
            posY = maxContainerHeight / 2
        }
        SnapMode.BOTTOM_LEFT -> {
            targetW = maxContainerWidth / 2
            targetH = maxContainerHeight / 2
            posX = maxContainerWidth / 2
            posY = maxContainerHeight / 2
        }
        SnapMode.NONE -> {
            targetW = window.widthDp.dp.coerceIn(290.dp, (maxContainerWidth - 16.dp).coerceAtLeast(290.dp))
            targetH = window.heightDp.dp.coerceIn(240.dp, (maxContainerHeight - 16.dp).coerceAtLeast(240.dp))
            val centerX = (maxContainerWidth - targetW) / 2
            val centerY = (maxContainerHeight - targetH) / 2
            posX = (centerX + window.offsetXDp.dp).coerceIn(0.dp, (maxContainerWidth - 80.dp).coerceAtLeast(0.dp))
            posY = (centerY + window.offsetYDp.dp).coerceIn(0.dp, (maxContainerHeight - 56.dp).coerceAtLeast(0.dp))
        }
    }

    val shadowDp = if (isFloating) (if (isFocused) 18.dp else 8.dp) else 0.dp
    val borderStroke = if (effectiveSnap != SnapMode.MAXIMIZED && !isCompactPortrait) {
        BorderStroke(
            width = if (isFocused) 1.dp else 0.5.dp,
            color = if (isFocused) fluent.accent.copy(alpha = 0.55f) else fluent.border
        )
    } else {
        null
    }

    Box(
        modifier = Modifier
            .zIndex(window.zIndex.toFloat())
            .offset {
                IntOffset(
                    x = with(density) { posX.toPx() }.roundToInt(),
                    y = with(density) { posY.toPx() }.roundToInt()
                )
            }
            .width(targetW)
            .height(targetH)
            .shadow(shadowDp, shape)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(window.id) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.changes.any { it.pressed }) onFocus()
                        }
                    }
                },
            shape = shape,
            color = fluent.windowSurface,
            border = borderStroke
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Title bar (RTL: App icon & title on the RIGHT, Controls on the LEFT)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(if (isFocused) fluent.titleBar else fluent.titleBar.copy(alpha = 0.85f))
                        .then(
                            if (isFloating) {
                                Modifier.pointerInput(window.id, effectiveSnap) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        // In RTL offset X moves from start (right) to end (left)
                                        val dxDp = with(density) { (-dragAmount.x).toDp().value }
                                        val dyDp = with(density) { dragAmount.y.toDp().value }
                                        onDragDelta(dxDp, dyDp)
                                    }
                                }
                            } else Modifier
                        )
                        .padding(start = 12.dp, end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BuiltInAppIcon(app = window.app, size = 22.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = window.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = fluent.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (!isCompactPortrait) {
                        Box {
                            IconButton(
                                onClick = {
                                    onFocus()
                                    showSnapMenu = true
                                },
                                modifier = Modifier.testTag("snap_menu_btn_${window.app.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ViewQuilt,
                                    contentDescription = "تخطيطات المحاذاة",
                                    tint = fluent.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showSnapMenu,
                                onDismissRequest = { showSnapMenu = false },
                                containerColor = fluent.acrylic
                            ) {
                                SnapLayoutsPicker(
                                    currentSnap = effectiveSnap,
                                    onSelect = { mode ->
                                        showSnapMenu = false
                                        onSnap(mode)
                                    }
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onMinimize,
                        modifier = Modifier.testTag("minimize_btn_${window.app.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HorizontalRule,
                            contentDescription = "تصغير",
                            tint = fluent.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (!isCompactPortrait) {
                        IconButton(
                            onClick = onToggleMaximize,
                            modifier = Modifier.testTag("maximize_btn_${window.app.id}")
                        ) {
                            Icon(
                                imageVector = if (effectiveSnap == SnapMode.MAXIMIZED) {
                                    Icons.Rounded.FilterNone
                                } else {
                                    Icons.Rounded.CropSquare
                                },
                                contentDescription = if (effectiveSnap == SnapMode.MAXIMIZED) "استعادة" else "تكبير",
                                tint = fluent.textPrimary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_btn_${window.app.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "إغلاق",
                            tint = fluent.danger,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Window content
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    content()

                    // Resize grip on bottom-left corner (end corner in RTL)
                    if (isFloating) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(32.dp)
                                .pointerInput(window.id) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        val dw = with(density) { (-dragAmount.x).toDp().value }
                                        val dh = with(density) { dragAmount.y.toDp().value }
                                        onResizeDelta(dw, dh)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInFull,
                                contentDescription = "تغيير حجم النافذة",
                                tint = fluent.textSecondary.copy(alpha = 0.5f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SnapLayoutsPicker(
    currentSnap: SnapMode,
    onSelect: (SnapMode) -> Unit
) {
    val fluent = LocalFluentColors.current
    Column(
        modifier = Modifier
            .padding(10.dp)
            .width(220.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "تخطيطات المحاذاة (Snap)",
            style = MaterialTheme.typography.labelLarge,
            color = fluent.textPrimary
        )
        // 50/50 split
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SnapTile(
                label = "يمين",
                selected = currentSnap == SnapMode.RIGHT_HALF,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onSelect(SnapMode.RIGHT_HALF) }
            )
            SnapTile(
                label = "يسار",
                selected = currentSnap == SnapMode.LEFT_HALF,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onSelect(SnapMode.LEFT_HALF) }
            )
        }
        // 4 corners grid
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SnapTile(
                label = "أعلى يمين",
                selected = currentSnap == SnapMode.TOP_RIGHT,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onSelect(SnapMode.TOP_RIGHT) }
            )
            SnapTile(
                label = "أعلى يسار",
                selected = currentSnap == SnapMode.TOP_LEFT,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onSelect(SnapMode.TOP_LEFT) }
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SnapTile(
                label = "أسفل يمين",
                selected = currentSnap == SnapMode.BOTTOM_RIGHT,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onSelect(SnapMode.BOTTOM_RIGHT) }
            )
            SnapTile(
                label = "أسفل يسار",
                selected = currentSnap == SnapMode.BOTTOM_LEFT,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onSelect(SnapMode.BOTTOM_LEFT) }
            )
        }
        // Full / floating
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SnapTile(
                label = "ملء الشاشة",
                selected = currentSnap == SnapMode.MAXIMIZED,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onSelect(SnapMode.MAXIMIZED) }
            )
            SnapTile(
                label = "نافذة عائمة",
                selected = currentSnap == SnapMode.NONE,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onSelect(SnapMode.NONE) }
            )
        }
    }
}

@Composable
private fun SnapTile(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val fluent = LocalFluentColors.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        color = if (selected) fluent.accent.copy(alpha = 0.25f) else fluent.subtleHover,
        border = BorderStroke(1.dp, if (selected) fluent.accent else fluent.border),
        shape = RoundedCornerShape(6.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) fluent.accent else fluent.textPrimary
            )
        }
    }
}
