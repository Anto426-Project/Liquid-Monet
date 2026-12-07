package com.anto426.liquidmonet.components.internal.motion

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.anto426.liquidmonet.components.internal.InteractiveHighlight
import com.anto426.liquidmonet.components.internal.LiquidControlDefaults
import kotlin.math.abs
import kotlin.math.tanh

internal enum class LiquidCardMotion {
    Standalone,
    Contained,
}

/** Computed elastic graphics transform for an interactive Liquid control. */
internal data class LiquidControlTransform(
    val translationX: Float = 0f,
    val translationY: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
)

/**
 * Computes the exact elastic translation and anisotropic stretch shared by interactive Liquid
 * controls and coordinated surfaces (such as [com.anto426.liquidmonet.components.selection.chip.LiquidChipGroup]).
 */
internal fun computeLiquidControlTransform(
    width: Float,
    height: Float,
    density: Density,
    interactiveHighlight: InteractiveHighlight,
    stretchFactor: Float = LiquidControlDefaults.deformationFactor,
    translationFactor: Float = LiquidControlDefaults.deformationFactor,
    cardMotion: LiquidCardMotion? = null,
): LiquidControlTransform {
    if (!interactiveHighlight.motionEnabled) return LiquidControlTransform()
    val safeWidth = width.coerceAtLeast(1f)
    val safeHeight = height.coerceAtLeast(1f)
    val minDim = minOf(safeWidth, safeHeight).coerceAtLeast(1f)
    val maxDim = maxOf(safeWidth, safeHeight).coerceAtLeast(1f)

    val progress = interactiveHighlight.pressProgress
    val baseScale = 1f + (LiquidControlDefaults.pressedScale - 1f) * progress

    val offset = interactiveHighlight.offset
    var tx: Float
    var ty: Float
    if (cardMotion != null) {
        val limit = minOf(with(density) { 24.dp.toPx() }, minDim * 0.25f)
        tx = limit * tanh(0.24f * offset.x / limit)
        ty = limit * tanh(0.24f * offset.y / limit)
    } else {
        val initialDerivative = 0.20f * translationFactor
        tx = minDim * translationFactor * tanh(initialDerivative * offset.x / minDim)
        ty = minDim * translationFactor * tanh(initialDerivative * offset.y / minDim)
    }

    // Fluid non-linear elastic stretching in all directions.
    val maxDragScale = (if (cardMotion != null) 0.30f else 0.15f) * progress * stretchFactor
    val aspectX = (safeWidth / safeHeight).coerceIn(0.5f, 2f)
    val aspectY = (safeHeight / safeWidth).coerceIn(0.5f, 2f)
    val distance = offset.getDistance()
    var sx: Float
    var sy: Float
    if (distance > 0f) {
        val fraction =
            if (cardMotion != null) tanh(distance / minOf(maxDim, with(density) { 100.dp.toPx() }))
            else distance / maxDim
        val stretch = maxDragScale * fraction
        val direction = offset / distance
        sx = baseScale + stretch * direction.x * direction.x * aspectX
        sy = baseScale + stretch * direction.y * direction.y * aspectY
    } else {
        sx = baseScale
        sy = baseScale
    }
    if (cardMotion == LiquidCardMotion.Contained) {
        tx = containTranslation(tx, safeWidth, baseScale)
        ty = containTranslation(ty, safeHeight, baseScale)
        sx = minOf(sx, 1f - 2f * abs(tx) / safeWidth)
        sy = minOf(sy, 1f - 2f * abs(ty) / safeHeight)
    }
    return LiquidControlTransform(
        translationX = tx,
        translationY = ty,
        scaleX = sx,
        scaleY = sy,
    )
}

/** Applies the elastic layer transform shared by every interactive Liquid control. */
internal fun liquidControlLayerBlock(
    enabled: Boolean,
    interactiveHighlight: InteractiveHighlight,
    stretchFactor: Float = LiquidControlDefaults.deformationFactor,
    translationFactor: Float = LiquidControlDefaults.deformationFactor,
    cardMotion: LiquidCardMotion? = null,
): (GraphicsLayerScope.() -> Unit)? =
    if (enabled) {
        layer@{
            clip = false
            val transform =
                computeLiquidControlTransform(
                    width = size.width,
                    height = size.height,
                    density = this,
                    interactiveHighlight = interactiveHighlight,
                    stretchFactor = stretchFactor,
                    translationFactor = translationFactor,
                    cardMotion = cardMotion,
                )
            translationX = transform.translationX
            translationY = transform.translationY
            scaleX = transform.scaleX
            scaleY = transform.scaleY
        }
    } else {
        null
    }

/** Creates an elastic graphics layer only when a control can react to input. */
internal fun Modifier.liquidControlLayer(
    enabled: Boolean,
    interactiveHighlight: InteractiveHighlight,
    cardMotion: LiquidCardMotion? = null,
): Modifier =
    liquidControlLayerBlock(
        enabled,
        interactiveHighlight,
        cardMotion = cardMotion,
    )?.let { graphicsLayer(it) } ?: this

private fun containTranslation(offset: Float, dimension: Float, scale: Float): Float {
    val availableSpace = dimension * (1f - scale) / 2f
    return if (availableSpace > 0f) availableSpace * tanh(offset / availableSpace) else 0f
}
