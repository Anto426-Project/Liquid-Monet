package com.anto426.liquidmonet.motion

import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import com.anto426.liquidmonet.components.layout.animatedswitcher.LiquidSwitcherMode
import com.anto426.liquidmonet.components.layout.animatedswitcher.LiquidSwitcherTransition
import com.anto426.liquidmonet.components.layout.animatedswitcher.motion.LiquidAnimatedSwitcherMotion
import com.anto426.liquidmonet.components.layout.animatedswitcher.motion.TransitionZOrderState
import com.anto426.liquidmonet.glass.runtime.LiquidGlassPerformanceState
import kotlin.test.*
import kotlinx.coroutines.test.runTest

class LiquidMotionTest {
    @Test
    fun invalidSpringParametersResolveToFinitePositiveValues() {
        val invalid = LiquidMotion.spring<Float>(Float.NaN, Float.POSITIVE_INFINITY)
        assertTrue(invalid.dampingRatio.isFinite() && invalid.dampingRatio > 0f)
        assertTrue(invalid.stiffness.isFinite() && invalid.stiffness > 0f)
        val negative = LiquidMotion.spring<Float>(-1f, -10f)
        assertTrue(negative.dampingRatio > 0f && negative.stiffness > 0f)
    }

    @Test
    fun reducedMotionSnapsInsteadOfStartingAnElasticReturn() {
        val reduced = LiquidGlassPerformanceState.Fallback.copy(motionScale = 0f)
        assertIs<SnapSpec<Float>>(LiquidMotion.spring<Float>(reduced))
        assertIs<SnapSpec<Float>>(LiquidMotion.tween<Float>(reduced))
        assertIs<SnapSpec<Float>>(LiquidMotion.tween<Float>(reduced, 320, delayMillis = 500))
    }

    @Test
    fun delayedMotionScalesDurationAndDelayTogether() {
        val performance = LiquidGlassPerformanceState.Fallback.copy(motionScale = 0.5f)
        val spec = assertIs<TweenSpec<Float>>(LiquidMotion.tween<Float>(performance, 320, delayMillis = 120))
        assertEquals(160, spec.durationMillis)
        assertEquals(60, spec.delay)
        val bounded = assertIs<TweenSpec<Float>>(
            LiquidMotion.tween<Float>(performance, Int.MAX_VALUE, delayMillis = Int.MAX_VALUE)
        )
        assertEquals(5_000, bounded.durationMillis)
        assertEquals(5_000, bounded.delay)
    }

    @Test
    fun durationNormalizationRejectsOverflowAndInvalidDeviceScales() {
        val invalid = LiquidGlassPerformanceState.Fallback.copy(motionScale = Float.NaN)
        assertEquals(10_000, LiquidMotion.durationMillis(invalid, Int.MAX_VALUE))
        assertEquals(0, LiquidMotion.durationMillis(invalid, -100))
        assertEquals(100, LiquidMotion.durationMillis(invalid, 100))
        assertEquals(0, LiquidMotion.durationMillis(invalid.copy(motionScale = -1f), 100))
    }

    @Test
    fun extremeDeviceScaleCannotCreateAnUnboundedSpring() {
        val state = LiquidGlassPerformanceState.Fallback.copy(motionScale = Float.POSITIVE_INFINITY)
        val spring = assertIs<SpringSpec<Float>>(LiquidMotion.spring<Float>(state))
        assertTrue(spring.stiffness.isFinite())
    }

    @Test
    fun rubberBandIsSymmetricAndBounded() {
        assertEquals(0f, liquidRubberBand(0f, 40f))
        assertEquals(-liquidRubberBand(100f, 40f), liquidRubberBand(-100f, 40f))
        assertTrue(liquidRubberBand(1_000_000f, 40f) <= 40f)
        assertTrue(liquidRubberBand(10f, 40f) < 10f)
    }

    @Test
    fun navbarAndPageSelectionsUseOneNavigationMotionContract() = runTest {
        val motion =
            createLiquidNavigationSelectionMotion(
                backgroundScope,
                { LiquidGlassPerformanceState.Fallback },
                99,
                5,
            )
        assertEquals(4f, motion.initialValue)
        assertEquals(0f..4f, motion.valueRange)
        assertEquals(LiquidDragMotion.NavigationPressedScale, motion.pressedScale)
        assertEquals(1f, motion.initialScale)
        assertEquals(1f, liquidNavigationSelectionScaleX(motion))
        assertEquals(1f, liquidNavigationSelectionScaleY(motion))
    }

    @Test
    fun screenSpringIsCriticallySmoothAndSnapsOnReducedMotion() {
        val normal = assertIs<SpringSpec<Float>>(LiquidMotion.screenSpring<Float>(LiquidGlassPerformanceState.Fallback))
        assertTrue(normal.dampingRatio >= 0.94f)
        assertTrue(normal.stiffness >= 400f)

        val reduced = LiquidGlassPerformanceState.Fallback.copy(motionScale = 0f)
        assertIs<SnapSpec<Float>>(LiquidMotion.screenSpring<Float>(reduced))
    }

    @Test
    fun transitionZOrderIsMonotonicAcrossPushPopAndIdempotentOnRecomposition() {
        val zOrder = TransitionZOrderState<String>()
        val zPush1 = zOrder.resolve("home", "grades", forward = true, layered = true)
        val zPush1Recomposed = zOrder.resolve("home", "grades", forward = true, layered = true)
        assertEquals(zPush1, zPush1Recomposed)
        assertTrue(zPush1 > 0f)

        val zPush2 = zOrder.resolve("grades", "detail", forward = true, layered = true)
        assertTrue(zPush2 > zPush1)

        val zPop1 = zOrder.resolve("detail", "grades", forward = false, layered = true)
        assertTrue(zPop1 < zPush2)

        val zPop2 = zOrder.resolve("grades", "home", forward = false, layered = true)
        assertTrue(zPop2 < zPop1)

        val zUnlayered = zOrder.resolve("home", "settings", forward = true, layered = false)
        assertEquals(zPop2, zUnlayered)
    }

    @Test
    fun everyScreenTransitionPresetBuildsForwardAndBackwardTransforms() {
        val performance = LiquidGlassPerformanceState.Fallback
        LiquidSwitcherMode.entries.forEach { mode ->
            LiquidSwitcherTransition.entries.forEach { preset ->
                val forward =
                    LiquidAnimatedSwitcherMotion.buildContentTransform(
                        performance = performance,
                        selectedTransition = preset,
                        forward = true,
                        horizontalDirection = 1,
                        targetContentZIndex = 2f,
                        mode = mode,
                    )
                assertEquals(2f, forward.targetContentZIndex)

                val backward =
                    LiquidAnimatedSwitcherMotion.buildContentTransform(
                        performance = performance,
                        selectedTransition = preset,
                        forward = false,
                        horizontalDirection = -1,
                        targetContentZIndex = -1f,
                        mode = mode,
                    )
                assertEquals(-1f, backward.targetContentZIndex)
            }
        }
    }

    @Test
    fun predictivePopPropagatesSharedZOrderAcrossAllPresets() {
        val performance = LiquidGlassPerformanceState.Fallback
        val zOrder = TransitionZOrderState<String>()
        val pushedZ = zOrder.resolve("home", "detail", forward = true, layered = true)
        val poppedZ = zOrder.resolve("detail", "home", forward = false, layered = true)
        assertTrue(poppedZ < pushedZ)

        LiquidSwitcherTransition.entries.forEach { preset ->
            val transform =
                LiquidAnimatedSwitcherMotion.buildPredictivePopTransform(
                    performance = performance,
                    selectedTransition = preset,
                    swipeEdge = 0,
                    targetContentZIndex = poppedZ,
                )
            assertEquals(poppedZ, transform.targetContentZIndex)
        }
    }
}
