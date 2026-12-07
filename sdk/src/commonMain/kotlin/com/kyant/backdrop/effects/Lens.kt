package com.kyant.backdrop.effects

import androidx.annotation.FloatRange
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.fastCoerceAtLeast
import androidx.compose.ui.util.fastCoerceAtMost
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.BackdropEffectScopeImpl
import com.kyant.backdrop.internal.RoundedRectRefractionShaderString
import com.kyant.backdrop.internal.RoundedRectRefractionWithDispersionShaderString
import com.kyant.backdrop.internal.RuntimeShaderEffect
import com.kyant.backdrop.isRuntimeShaderSupported

fun BackdropEffectScope.lens(
    @FloatRange(from = 0.0) refractionHeight: Float,
    @FloatRange(from = 0.0) refractionAmount: Float,
    depthEffect: Boolean = false,
    chromaticAberration: Boolean = false
) {
    lens(
        refractionHeight = refractionHeight,
        refractionAmount = refractionAmount,
        depthEffect = depthEffect,
        chromaticAberration = if (chromaticAberration) 1f else 0f
    )
}

fun BackdropEffectScope.lens(
    @FloatRange(from = 0.0) refractionHeight: Float,
    @FloatRange(from = 0.0) refractionAmount: Float,
    depthEffect: Boolean,
    @FloatRange(from = 0.0) chromaticAberration: Float
) {
    if (!isRuntimeShaderSupported()) return
    if (refractionHeight <= 0f || refractionAmount <= 0f) return
    val currentSize = size
    if (!currentSize.isSpecified || currentSize.width <= 0f || currentSize.height <= 0f) return

    if (padding > 0f) {
        padding = (padding - refractionHeight).fastCoerceAtLeast(0f)
    }

    val aberration = if (chromaticAberration.isFinite()) chromaticAberration.fastCoerceAtLeast(0f) else 0f
    val useDispersion = aberration > 0.001f

    val cornerRadii = cornerRadii
    val effect =
        if (cornerRadii != null) {
            val shader =
                if (!useDispersion) {
                    obtainRuntimeShader(
                        "Refraction",
                        RoundedRectRefractionShaderString
                    )
                } else {
                    obtainRuntimeShader(
                        "RefractionWithDispersion",
                        RoundedRectRefractionWithDispersionShaderString
                    )
                } ?: return
            shader.apply {
                setFloatUniform("size", currentSize.width, currentSize.height)
                setFloatUniform("offset", -padding, -padding)
                setFloatUniform("cornerRadii", cornerRadii)
                setFloatUniform("refractionHeight", refractionHeight)
                setFloatUniform("refractionAmount", -refractionAmount)
                setFloatUniform("depthEffect", if (depthEffect) 1f else 0f)
                if (useDispersion) {
                    setFloatUniform("chromaticAberration", aberration)
                }
            }
            RuntimeShaderEffect(shader, "content")
        } else {
            return
        }
    effect(effect)
}

private val BackdropEffectScope.cornerRadii: FloatArray?
    get() {
        val currentSize = size
        if (!currentSize.isSpecified || currentSize.width <= 0f || currentSize.height <= 0f) return null
        val out = (this as? BackdropEffectScopeImpl)?.cornerRadiiBuffer ?: FloatArray(4)
        return when (val shape = shape) {
            is AbsoluteRoundedCornerShape -> {
                val maxRadius = currentSize.minDimension / 2f
                out[0] = shape.topStart.toPx(currentSize, this).fastCoerceAtMost(maxRadius)
                out[1] = shape.topEnd.toPx(currentSize, this).fastCoerceAtMost(maxRadius)
                out[2] = shape.bottomEnd.toPx(currentSize, this).fastCoerceAtMost(maxRadius)
                out[3] = shape.bottomStart.toPx(currentSize, this).fastCoerceAtMost(maxRadius)
                out
            }

            is CornerBasedShape -> {
                val maxRadius = currentSize.minDimension / 2f
                val isLtr = layoutDirection == LayoutDirection.Ltr
                val topLeft =
                    if (isLtr) shape.topStart.toPx(currentSize, this)
                    else shape.topEnd.toPx(currentSize, this)
                val topRight =
                    if (isLtr) shape.topEnd.toPx(currentSize, this)
                    else shape.topStart.toPx(currentSize, this)
                val bottomRight =
                    if (isLtr) shape.bottomEnd.toPx(currentSize, this)
                    else shape.bottomStart.toPx(currentSize, this)
                val bottomLeft =
                    if (isLtr) shape.bottomStart.toPx(currentSize, this)
                    else shape.bottomEnd.toPx(currentSize, this)
                out[0] = topLeft.fastCoerceAtMost(maxRadius)
                out[1] = topRight.fastCoerceAtMost(maxRadius)
                out[2] = bottomRight.fastCoerceAtMost(maxRadius)
                out[3] = bottomLeft.fastCoerceAtMost(maxRadius)
                out
            }

            else -> null
        }
    }
