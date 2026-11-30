package com.anto426.liquidmonet.components.cards.mediacontroller.motion

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State

internal object LiquidMediaControllerMotion {
    private val PlayPulseSpec =
        infiniteRepeatable<Float>(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        )

    @Composable
    fun rememberPlayPulse(
        transition: InfiniteTransition,
        initialValue: Float,
        targetValue: Float,
        label: String,
    ): State<Float> =
        transition.animateFloat(
            initialValue = initialValue,
            targetValue = targetValue,
            animationSpec = PlayPulseSpec,
            label = label,
        )
}
