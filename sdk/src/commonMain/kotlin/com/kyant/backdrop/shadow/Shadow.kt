package com.kyant.backdrop.shadow

import androidx.annotation.FloatRange
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.ceil

@Immutable
data class Shadow(
    val radius: Dp = 24f.dp,
    val offset: DpOffset = DpOffset(0f.dp, radius / 6f),
    val color: Color = Color.Black.copy(alpha = 0.1f),
    @param:FloatRange(from = 0.0, to = 1.0) val alpha: Float = 1f,
    val blendMode: BlendMode = DrawScope.DefaultBlendMode
) {

    companion object {

        @Stable
        val Default: Shadow = Shadow()
    }
}

internal data class ShadowLayerGeometry(
    val padX: Float,
    val padY: Float,
    val layerSize: IntSize
)

internal fun computeShadowLayerGeometry(
    width: Float,
    height: Float,
    radius: Float,
    offsetX: Float,
    offsetY: Float
): ShadowLayerGeometry {
    val safeRadius = radius.coerceAtLeast(0f)
    val padX = safeRadius * 2f + abs(offsetX)
    val padY = safeRadius * 2f + abs(offsetY)
    val layerSize = IntSize(
        ceil(width + padX * 2f).toInt().coerceAtLeast(1),
        ceil(height + padY * 2f).toInt().coerceAtLeast(1)
    )
    return ShadowLayerGeometry(padX = padX, padY = padY, layerSize = layerSize)
}
