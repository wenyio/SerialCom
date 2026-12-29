package com.iscolt.serialcom.ui.components

import android.view.RoundedCorner
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch

@Composable
fun AppDrawerLayout(
    swipeEnabled: Boolean,
    onDismissInput: () -> Unit,
    drawerContent: @Composable ColumnScope.(closeDrawer: () -> Unit) -> Unit,
    content: @Composable BoxScope.(openDrawer: () -> Unit) -> Unit
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val drawerAnimation = remember { Animatable(0f) }
    var drawerOffsetPx by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)
    ) {
        val drawerWidth = minOf(maxWidth * 0.82f, 400.dp)
        val density = LocalDensity.current
        val drawerWidthPx = with(density) { drawerWidth.toPx() }
        val mainOffset = with(density) { drawerOffsetPx.toDp() }
        val drawerOffset = mainOffset - drawerWidth
        val drawerProgress = if (drawerWidthPx > 0f) {
            (drawerOffsetPx / drawerWidthPx).coerceIn(0f, 1f)
        } else {
            0f
        }
        val screenCornerRadius = remember(view, density) {
            val insets = view.rootWindowInsets
            val radiusPx = maxOf(
                insets?.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT)?.radius ?: 0,
                insets?.getRoundedCorner(RoundedCorner.POSITION_TOP_RIGHT)?.radius ?: 0,
                insets?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT)?.radius ?: 0,
                insets?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_RIGHT)?.radius ?: 0
            )
            if (radiusPx > 0) with(density) { radiusPx.toDp() } else 32.dp
        }
        val mainContentShape = RoundedCornerShape(
            topStart = screenCornerRadius,
            bottomStart = screenCornerRadius
        )

        fun animateDrawerTo(target: Float) {
            scope.launch {
                drawerAnimation.stop()
                drawerAnimation.snapTo(drawerOffsetPx)
                drawerAnimation.animateTo(
                    target,
                    animationSpec = tween(durationMillis = 220),
                    block = { drawerOffsetPx = value }
                )
            }
        }

        fun settleDrawer() {
            animateDrawerTo(if (drawerOffsetPx >= drawerWidthPx * 0.5f) drawerWidthPx else 0f)
        }

        fun dragModifier(enabled: Boolean): Modifier = if (enabled) {
            Modifier.pointerInput(drawerWidthPx) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, dragAmount ->
                        drawerOffsetPx = (drawerOffsetPx + dragAmount).coerceIn(0f, drawerWidthPx)
                    },
                    onDragEnd = ::settleDrawer,
                    onDragCancel = ::settleDrawer
                )
            }
        } else {
            Modifier
        }

        LaunchedEffect(drawerWidthPx) {
            if (drawerOffsetPx > drawerWidthPx) drawerOffsetPx = drawerWidthPx
        }

        BackHandler(enabled = drawerProgress > 0f) {
            onDismissInput()
            animateDrawerTo(0f)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = mainOffset)
                .clip(mainContentShape)
                .then(dragModifier(swipeEnabled))
        ) {
            content { 
                onDismissInput()
                animateDrawerTo(drawerWidthPx)
            }
        }

        if (drawerProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(x = mainOffset)
                    .clip(mainContentShape)
                    .pointerInput(drawerWidthPx) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { _, dragAmount ->
                                drawerOffsetPx = (drawerOffsetPx + dragAmount).coerceIn(0f, drawerWidthPx)
                            },
                            onDragEnd = ::settleDrawer,
                            onDragCancel = ::settleDrawer
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onDismissInput()
                        animateDrawerTo(0f)
                    }
                    .zIndex(1f)
            )
        }

        Column(
            modifier = Modifier
                .width(drawerWidth)
                .fillMaxHeight()
                .offset(x = drawerOffset)
                .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)
                .then(dragModifier(true))
                .zIndex(2f)
        ) {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                drawerContent {
                    onDismissInput()
                    animateDrawerTo(0f)
                }
            }
        }
    }
}
