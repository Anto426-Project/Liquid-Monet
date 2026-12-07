package com.kyant.backdrop

import com.kyant.backdrop.shadow.computeShadowLayerGeometry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ShadowGeometryTest {
    @Test
    fun negativeOffsetsPreserveFullBlurPaddingOnAllSides() {
        val radius = 12f
        val offsetX = -10f
        val offsetY = -16f
        val width = 100f
        val height = 60f

        val geometry = computeShadowLayerGeometry(width, height, radius, offsetX, offsetY)

        // Blurred shadow origin inside the layer must leave at least 2*radius margin on top/left.
        assertTrue(geometry.padX + offsetX >= radius * 2f)
        assertTrue(geometry.padY + offsetY >= radius * 2f)
        // And on bottom/right as well.
        assertTrue(geometry.layerSize.width >= width + (geometry.padX + offsetX) + radius * 2f)
        assertTrue(geometry.layerSize.height >= height + (geometry.padY + offsetY) + radius * 2f)
    }

    @Test
    fun symmetricGeometryForPositiveAndNegativeOffsets() {
        val positive = computeShadowLayerGeometry(120f, 80f, 10f, 6f, 8f)
        val negative = computeShadowLayerGeometry(120f, 80f, 10f, -6f, -8f)

        assertEquals(positive.padX, negative.padX)
        assertEquals(positive.padY, negative.padY)
        assertEquals(positive.layerSize, negative.layerSize)
    }
}
