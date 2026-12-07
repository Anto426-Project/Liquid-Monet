package com.anto426.liquidmonet.components.display.imageviewer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.buttons.iconbutton.LiquidIconButton
import com.anto426.liquidmonet.components.buttons.iconbutton.LiquidIconButtonVariant
import com.anto426.liquidmonet.glass.LiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LocalLiquidGlassContainerMode
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.overlay.LocalLiquidGlassModalOverlayState
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.motion.animateLiquidFloatAsState
import com.anto426.liquidmonet.motion.rememberLiquidPredictiveBackState
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import kotlin.math.abs
import kotlin.math.roundToInt

/** Clamps pan offset so zoomed media never detaches completely outside the viewport. */
fun clampLiquidImagePan(
    offsetX: Float,
    offsetY: Float,
    scale: Float,
    viewportWidth: Float,
    viewportHeight: Float,
): Pair<Float, Float> {
    if (scale <= 1f || viewportWidth <= 0f || viewportHeight <= 0f) return 0f to 0f
    val maxPanX = ((scale - 1f) * viewportWidth) * 0.5f
    val maxPanY = ((scale - 1f) * viewportHeight) * 0.5f
    return offsetX.coerceIn(-maxPanX, maxPanX) to offsetY.coerceIn(-maxPanY, maxPanY)
}

/** Toggles between `minScale` and `zoomedScale` on double-tap. */
fun nextLiquidDoubleTapZoom(
    currentScale: Float,
    minScale: Float = 1f,
    zoomedScale: Float = 2.5f,
): Float = if (currentScale > minScale + 0.15f) minScale else zoomedScale

/**
 * Full-screen refractive lightbox viewer with pinch-to-zoom, double-tap zoom, constrained pan,
 * high-contrast dark-glass chrome bars, zoom indicator, and predictive back dismissal.
 */
@Composable
fun LiquidImageViewer(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    minScale: Float = 1f,
    maxScale: Float = 4f,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    bottomActions: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    if (!visible) return
    val modalOverlayState = LocalLiquidGlassModalOverlayState.current
    val hosted: @Composable () -> Unit = {
        LiquidImageViewerLayer(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            title = title,
            subtitle = subtitle,
            minScale = minScale,
            maxScale = maxScale,
            backdrop = backdrop,
            bottomActions = bottomActions,
            content = content,
        )
    }

    if (modalOverlayState == null) {
        hosted()
        return
    }
    val overlayKey = remember { Any() }
    val latestHosted by rememberUpdatedState(hosted)
    DisposableEffect(modalOverlayState, overlayKey) {
        modalOverlayState.show(overlayKey) { latestHosted() }
        onDispose { modalOverlayState.remove(overlayKey) }
    }
}

@Composable
private fun LiquidImageViewerLayer(
    onDismissRequest: () -> Unit,
    modifier: Modifier,
    title: String?,
    subtitle: String?,
    minScale: Float,
    maxScale: Float,
    backdrop: Backdrop,
    bottomActions: (@Composable RowScope.() -> Unit)?,
    content: @Composable BoxScope.() -> Unit,
) {
    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop)
    val performance = LocalLiquidGlassPerformance.current
    var targetScale by remember { mutableFloatStateOf(minScale) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var dismissDragY by remember { mutableFloatStateOf(0f) }
    var chromeVisible by remember { mutableStateOf(true) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }

    val predictiveBack =
        rememberLiquidPredictiveBackState(
            onPredictiveBack = onDismissRequest,
            enabled = true,
        )

    val animatedScale by
        animateLiquidFloatAsState(
            targetValue = targetScale,
            animationSpec = LiquidMotion.spring(performance, LiquidMotion.SnappyDampingRatio, LiquidMotion.SnappyStiffness),
            label = "imageViewerScale",
        )

    val scrimAlpha =
        (0.94f * (1f - (abs(dismissDragY) / 480f).coerceIn(0f, 0.55f)) * (1f - predictiveBack.progress * 0.35f))
            .coerceIn(0.35f, 0.96f)
    val darkPillFill = Color(0xCC181B24)
    val darkPillRim = Color.White.copy(alpha = 0.20f)
    val pillShape = Capsule()

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(Color(0xFF0A0C12).copy(alpha = scrimAlpha))
                .onSizeChanged { viewportSize = it }
                .pointerInput(minScale, maxScale) {
                    detectTapGestures(
                        onTap = { chromeVisible = !chromeVisible },
                        onDoubleTap = {
                            val next = nextLiquidDoubleTapZoom(targetScale, minScale, 2.5f.coerceAtMost(maxScale))
                            targetScale = next
                            if (next <= minScale + 0.01f) {
                                panX = 0f
                                panY = 0f
                            }
                        },
                    )
                }
                .pointerInput(minScale, maxScale) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (targetScale * zoom).coerceIn(minScale, maxScale)
                        targetScale = nextScale
                        if (nextScale <= minScale + 0.05f && abs(pan.y) > abs(pan.x)) {
                            dismissDragY += pan.y
                            if (abs(dismissDragY) > 220f) {
                                onDismissRequest()
                            }
                        } else {
                            dismissDragY = 0f
                            val (clampedX, clampedY) =
                                clampLiquidImagePan(
                                    offsetX = panX + pan.x,
                                    offsetY = panY + pan.y,
                                    scale = nextScale,
                                    viewportWidth = viewportSize.width.toFloat(),
                                    viewportHeight = viewportSize.height.toFloat(),
                                )
                            panX = clampedX
                            panY = clampedY
                        }
                    }
                },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier.fillMaxSize().graphicsLayer {
                    val backScale = 1f - predictiveBack.progress * 0.10f
                    scaleX = animatedScale * backScale
                    scaleY = animatedScale * backScale
                    translationX = panX
                    translationY = panY + dismissDragY
                },
            contentAlignment = Alignment.Center,
            content = content,
        )

        CompositionLocalProvider(
            LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Layered,
            LocalContentColor provides Color.White,
        ) {
            // Top high-contrast dark-glass chrome bar
            AnimatedVisibility(
                visible = chromeVisible,
                enter = fadeIn(LiquidMotion.tween(performance, LiquidMotion.FastDurationMillis)),
                exit = fadeOut(LiquidMotion.tween(performance, 140)),
                modifier = Modifier.align(Alignment.TopCenter),
            ) {
                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!title.isNullOrBlank() || !subtitle.isNullOrBlank()) {
                        Column(
                            modifier =
                                Modifier.weight(1f, fill = false)
                                    .clip(pillShape)
                                    .background(darkPillFill)
                                    .border(1.dp, darkPillRim, pillShape)
                                    .padding(horizontal = 16.dp, vertical = 9.dp),
                        ) {
                            if (!title.isNullOrBlank()) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (!subtitle.isNullOrBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else {
                        Box(modifier = Modifier.weight(1f))
                    }

                    Row(
                        modifier =
                            Modifier.clip(pillShape)
                                .background(darkPillFill)
                                .border(1.dp, darkPillRim, pillShape)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val tenths = (animatedScale * 10f).roundToInt()
                        Text(
                            text = "${tenths / 10}.${tenths % 10}×",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.86f),
                            modifier = Modifier.padding(start = 8.dp, end = 2.dp),
                        )
                        LiquidIconButton(
                            icon = if (targetScale > minScale + 0.15f) LiquidIcons.ZoomOut else LiquidIcons.ZoomIn,
                            contentDescription = "Toggle zoom",
                            onClick = {
                                val next = nextLiquidDoubleTapZoom(targetScale, minScale, 2.5f.coerceAtMost(maxScale))
                                targetScale = next
                                if (next <= minScale + 0.01f) {
                                    panX = 0f
                                    panY = 0f
                                }
                            },
                            size = 36.dp,
                            iconSize = 20.dp,
                            variant = LiquidIconButtonVariant.Ghost,
                            contentColor = Color.White,
                            backdrop = effectiveBackdrop,
                        )
                        LiquidIconButton(
                            icon = LiquidIcons.Close,
                            contentDescription = "Close",
                            onClick = onDismissRequest,
                            size = 36.dp,
                            iconSize = 20.dp,
                            variant = LiquidIconButtonVariant.Ghost,
                            contentColor = Color.White,
                            backdrop = effectiveBackdrop,
                        )
                    }
                }
            }

            // Bottom high-contrast dark-glass actions bar
            if (bottomActions != null) {
                AnimatedVisibility(
                    visible = chromeVisible,
                    enter = fadeIn(LiquidMotion.tween(performance, LiquidMotion.FastDurationMillis)),
                    exit = fadeOut(LiquidMotion.tween(performance, 140)),
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    Row(
                        modifier =
                            Modifier.navigationBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                                .clip(pillShape)
                                .background(darkPillFill)
                                .border(1.dp, darkPillRim, pillShape)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        content = bottomActions,
                    )
                }
            }
        }
    }
}
