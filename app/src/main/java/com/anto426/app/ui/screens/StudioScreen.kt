package com.anto426.app.ui.screens

import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetGroup
import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetRow
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.app.demo.DemoHighlightMode
import com.anto426.app.demo.DemoSettingsState
import com.anto426.app.demo.displayName
import com.anto426.app.navigation.DemoRoute
import com.anto426.app.screens.DemoAnimatedSection
import com.anto426.app.ui.components.DemoScreenColumn
import com.anto426.app.ui.components.DemoSliderRow
import com.anto426.liquidmonet.components.cards.card.LiquidCard
import com.anto426.liquidmonet.components.display.badge.LiquidBadge
import com.anto426.liquidmonet.components.display.divider.LiquidDivider
import com.anto426.liquidmonet.components.feedback.toast.state.LiquidToastState
import com.anto426.liquidmonet.components.selection.chip.LiquidChip
import com.anto426.liquidmonet.components.selection.chip.LiquidChipGroup
import com.anto426.liquidmonet.components.selection.segmentedcontrol.LiquidSegment
import com.anto426.liquidmonet.components.selection.segmentedcontrol.LiquidSegmentedControl
import com.anto426.liquidmonet.components.selection.switch.LiquidSwitch
import com.anto426.liquidmonet.glass.LiquidGlassBackdropPolicy
import com.anto426.liquidmonet.glass.LiquidGlassLegibility
import com.anto426.liquidmonet.glass.LiquidGlassOpticalBudget
import com.anto426.liquidmonet.glass.runtime.LiquidGlassQualityTier
import com.anto426.liquidmonet.icons.LiquidIcons
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.shapes.RoundedRectangle
import kotlin.math.roundToInt

private enum class StageScene(val label: String) {
    Gradient("Gradiente"),
    Checker("Scacchiera"),
    Editorial("Editoriale"),
    LiveScene("Sfondo Live"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioScreen(
    settings: DemoSettingsState,
    toastState: LiquidToastState,
    backdrop: Backdrop,
    onNavigate: (DemoRoute) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val density = LocalDensity.current

    var sceneIndex by remember { mutableIntStateOf(0) }
    val activeScene = StageScene.entries[sceneIndex]
    var controlTab by remember { mutableIntStateOf(0) }

    var lensOffsetX by remember { mutableFloatStateOf(0f) }
    var lensOffsetY by remember { mutableFloatStateOf(0f) }

    val stageBackdrop = rememberLayerBackdrop()
    val customAppearance = settings.resolveCardAppearance()
    val lensShape = RoundedRectangle(settings.cardCornerRadiusDp.dp)

    DemoScreenColumn {
        // 1. Interactive Optical Stage with draggable LiquidCard lens
        DemoAnimatedSection(order = 0) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "PALCO OTTICO INTERATTIVO",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.75.sp,
                        color = colorScheme.onSurfaceVariant,
                    )
                    LiquidBadge(
                        text = "Trascina la lente",
                        containerColor = colorScheme.primary.copy(alpha = 0.14f),
                        contentColor = colorScheme.primary,
                    )
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(248.dp)
                        .clip(RoundedRectangle(28.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    val stageWidthPx = with(density) { maxWidth.toPx() }
                    val stageHeightPx = with(density) { maxHeight.toPx() }
                    val lensWidthDp = 236.dp
                    val lensHeightDp = 128.dp
                    val maxX = ((stageWidthPx - with(density) { lensWidthDp.toPx() }) * 0.5f).coerceAtLeast(0f)
                    val maxY = ((stageHeightPx - with(density) { lensHeightDp.toPx() }) * 0.5f).coerceAtLeast(0f)

                    if (activeScene != StageScene.LiveScene) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .layerBackdrop(stageBackdrop),
                        ) {
                            OpticalStageArtwork(scene = activeScene)
                        }
                    }

                    LiquidCard(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = lensOffsetX.coerceIn(-maxX, maxX).roundToInt(),
                                    y = lensOffsetY.coerceIn(-maxY, maxY).roundToInt(),
                                )
                            }
                            .width(lensWidthDp)
                            .height(lensHeightDp)
                            .pointerInput(maxX, maxY) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    lensOffsetX = (lensOffsetX + dragAmount.x).coerceIn(-maxX, maxX)
                                    lensOffsetY = (lensOffsetY + dragAmount.y).coerceIn(-maxY, maxY)
                                }
                            },
                        shape = lensShape,
                        backdrop = if (activeScene == StageScene.LiveScene) backdrop else stageBackdrop,
                        backdropPolicy = if (activeScene == StageScene.LiveScene) {
                            LiquidGlassBackdropPolicy.SceneFirst
                        } else {
                            LiquidGlassBackdropPolicy.ExplicitFirst
                        },
                        appearance = customAppearance,
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = settings.cardPresetName ?: "Custom",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                LiquidBadge(
                                    text = "${settings.cardCornerRadiusDp.roundToInt()}dp",
                                )
                            }
                            Text(
                                text = "Blur ${settings.cardBlurRadiusDp.roundToInt()}dp · Snell ${settings.cardRefractionAmountDp.roundToInt()}dp · RGB ${(settings.cardChromaticAberration * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Scene selector strip
                LiquidChipGroup {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StageScene.entries.forEachIndexed { idx, scene ->
                            LiquidChip(
                                label = scene.label,
                                selected = sceneIndex == idx,
                                onClick = {
                                    sceneIndex = idx
                                    lensOffsetX = 0f
                                    lensOffsetY = 0f
                                },
                                backdrop = backdrop,
                            )
                        }
                    }
                }
            }
        }

        // 2. Preset rapido + toggle custom
        DemoAnimatedSection(order = 1) {
            LiquidInsetGroup(
                title = "Preset Ottici",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LiquidChipGroup {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf("Predefinito", "Cristallo", "Satinato", "Lente Pura").forEach { preset ->
                                LiquidChip(
                                    label = preset,
                                    selected = settings.cardPresetName == preset,
                                    onClick = {
                                        settings.applyCardPreset(preset)
                                        toastState.show("Preset $preset", icon = LiquidIcons.Sparkles)
                                    },
                                    backdrop = backdrop,
                                )
                            }
                        }
                    }

                    LiquidDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Override ottica attiva",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Applica LiquidGlassAppearance alla lente sopra",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                        LiquidSwitch(
                            checked = settings.cardCustomAppearanceEnabled,
                            onCheckedChange = {
                                settings.cardCustomAppearanceEnabled = it
                                if (it && settings.cardPresetName == "Predefinito") {
                                    settings.cardPresetName = "Personalizzato"
                                }
                            },
                            backdrop = backdrop,
                        )
                    }
                }
        }
        }

        // 3. Segmented control for Optics / Light / Budget
        DemoAnimatedSection(order = 2) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                LiquidSegmentedControl(
                    segments = listOf(
                        LiquidSegment("Ottica"),
                        LiquidSegment("Luce"),
                        LiquidSegment("Budget"),
                    ),
                    selectedIndex = controlTab,
                    onSegmentSelected = { controlTab = it },
                    backdrop = backdrop,
                    modifier = Modifier.fillMaxWidth(),
                )

                LiquidInsetGroup(
                    contentPadding = PaddingValues(16.dp),
                ) {
                    val enabled = settings.cardCustomAppearanceEnabled
                    when (controlTab) {
                        0 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            DemoSliderRow(
                                title = "Raggio angoli",
                                valueLabel = "${settings.cardCornerRadiusDp.roundToInt()} dp",
                                value = settings.cardCornerRadiusDp,
                                onValueChange = {
                                    settings.cardCornerRadiusDp = it
                                    settings.cardPresetName = "Personalizzato"
                                },
                                valueRange = 8f..48f,
                            )
                            DemoSliderRow(
                                title = "Sfocatura (blurRadius)",
                                valueLabel = "${settings.cardBlurRadiusDp.roundToInt()} dp",
                                value = settings.cardBlurRadiusDp,
                                onValueChange = {
                                    settings.cardBlurRadiusDp = it
                                    settings.cardPresetName = "Personalizzato"
                                },
                                valueRange = 0f..32f,
                                enabled = enabled,
                            )
                            DemoSliderRow(
                                title = "Altezza lente (refractionHeight)",
                                valueLabel = "${settings.cardRefractionHeightDp.roundToInt()} dp",
                                value = settings.cardRefractionHeightDp,
                                onValueChange = {
                                    settings.cardRefractionHeightDp = it
                                    settings.cardPresetName = "Personalizzato"
                                },
                                valueRange = 0f..40f,
                                enabled = enabled,
                            )
                            DemoSliderRow(
                                title = "Intensità rifrazione (Snell)",
                                valueLabel = "${settings.cardRefractionAmountDp.roundToInt()} dp",
                                value = settings.cardRefractionAmountDp,
                                onValueChange = {
                                    settings.cardRefractionAmountDp = it
                                    settings.cardPresetName = "Personalizzato"
                                },
                                valueRange = 0f..80f,
                                enabled = enabled,
                            )
                            DemoSliderRow(
                                title = "Aberrazione cromatica (RGB)",
                                valueLabel = "${(settings.cardChromaticAberration * 100f).roundToInt()}%",
                                value = settings.cardChromaticAberration,
                                onValueChange = {
                                    settings.cardChromaticAberration = it
                                    settings.cardPresetName = "Personalizzato"
                                },
                                valueRange = 0f..1f,
                                enabled = enabled,
                            )
                            LiquidDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Effetto profondità 3D (depthEffect)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                )
                                LiquidSwitch(
                                    checked = settings.cardDepthEffect,
                                    onCheckedChange = {
                                        settings.cardDepthEffect = it
                                        settings.cardPresetName = "Personalizzato"
                                    },
                                    enabled = enabled,
                                    backdrop = backdrop,
                                )
                            }
                        }

                        1 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "Stile Highlight speculare",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            LiquidChipGroup {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    DemoHighlightMode.entries.forEach { mode ->
                                        LiquidChip(
                                            label = mode.label,
                                            selected = settings.cardHighlightMode == mode,
                                            enabled = enabled,
                                            onClick = {
                                                settings.cardHighlightMode = mode
                                                settings.cardPresetName = "Personalizzato"
                                            },
                                            backdrop = backdrop,
                                        )
                                    }
                                }
                            }

                            if (settings.cardHighlightMode == DemoHighlightMode.Directional) {
                                DemoSliderRow(
                                    title = "Angolo sorgente luminosa",
                                    valueLabel = "${settings.cardHighlightAngle.roundToInt()}°",
                                    value = settings.cardHighlightAngle,
                                    onValueChange = {
                                        settings.cardHighlightAngle = it
                                        settings.cardPresetName = "Personalizzato"
                                    },
                                    valueRange = 0f..360f,
                                    enabled = enabled,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Ombra interna (innerShadow)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                )
                                LiquidSwitch(
                                    checked = settings.cardInnerShadowEnabled,
                                    onCheckedChange = {
                                        settings.cardInnerShadowEnabled = it
                                        settings.cardPresetName = "Personalizzato"
                                    },
                                    enabled = enabled,
                                    backdrop = backdrop,
                                )
                            }

                            LiquidDivider()

                            DemoSliderRow(
                                title = "Saturazione colore",
                                valueLabel = String.format("%.2fx", settings.cardSaturation),
                                value = settings.cardSaturation,
                                onValueChange = {
                                    settings.cardSaturation = it
                                    settings.cardPresetName = "Personalizzato"
                                },
                                valueRange = 0.5f..2.2f,
                                enabled = enabled,
                            )
                            DemoSliderRow(
                                title = "Luminosità (brightness)",
                                valueLabel = String.format("%+.2f", settings.cardBrightness),
                                value = settings.cardBrightness,
                                onValueChange = {
                                    settings.cardBrightness = it
                                    settings.cardPresetName = "Personalizzato"
                                },
                                valueRange = -0.35f..0.35f,
                                enabled = enabled,
                            )
                            DemoSliderRow(
                                title = "Contrasto (contrast)",
                                valueLabel = String.format("%.2fx", settings.cardContrast),
                                value = settings.cardContrast,
                                onValueChange = {
                                    settings.cardContrast = it
                                    settings.cardPresetName = "Personalizzato"
                                },
                                valueRange = 0.7f..1.5f,
                                enabled = enabled,
                            )
                        }

                        else -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                text = "Budget ottico elemento",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            LiquidChipGroup {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    LiquidGlassOpticalBudget.entries.forEach { budget ->
                                        LiquidChip(
                                            label = budget.displayName(),
                                            selected = settings.cardOpticalBudget == budget,
                                            enabled = enabled,
                                            onClick = {
                                                settings.cardOpticalBudget = budget
                                                settings.cardPresetName = "Personalizzato"
                                            },
                                            backdrop = backdrop,
                                        )
                                    }
                                }
                            }

                            LiquidDivider()

                            Text(
                                text = "Qualità globale SDK",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            LiquidChipGroup {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    listOf(
                                        null,
                                        LiquidGlassQualityTier.MINIMAL,
                                        LiquidGlassQualityTier.BALANCED,
                                        LiquidGlassQualityTier.HIGH,
                                        LiquidGlassQualityTier.ULTRA,
                                    ).forEach { tier ->
                                        LiquidChip(
                                            label = tier.displayName(),
                                            selected = settings.glassQuality == tier,
                                            onClick = { settings.glassQuality = tier },
                                            backdrop = backdrop,
                                        )
                                    }
                                }
                            }

                            LiquidDivider()

                            Text(
                                text = "Leggibilità superfici",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            LiquidChipGroup {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    LiquidGlassLegibility.entries.forEach { mode ->
                                        LiquidChip(
                                            label = mode.displayName(),
                                            selected = settings.legibility == mode,
                                            onClick = { settings.legibility = mode },
                                            backdrop = backdrop,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Quick jump to Color Lab & Background Lab
        DemoAnimatedSection(order = 3) {
            LiquidInsetGroup(
                title = "Altri Strumenti Studio",
            ) {
                LiquidInsetRow(
                    title = "Color Lab & Armonia Monet",
                    subtitle = "Spettro HSV interattivo e palette seed live",
                    icon = LiquidIcons.Palette,
                    iconTint = colorScheme.tertiary,
                    onClick = { onNavigate(DemoRoute.ColorLab) },
                )
                LiquidInsetRow(
                    title = "Sfondo Dinamico",
                    subtitle = "Effetto attivo: ${settings.backgroundEffect.displayName()}",
                    icon = LiquidIcons.Wallpaper,
                    iconTint = colorScheme.secondary,
                    showDivider = false,
                    onClick = { onNavigate(DemoRoute.BackgroundLab) },
                )
        }
        }
    }
}

@Composable
private fun OpticalStageArtwork(scene: StageScene) {
    val scheme = MaterialTheme.colorScheme
    when (scene) {
        StageScene.Gradient -> {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                scheme.primary,
                                scheme.tertiary,
                                scheme.secondary,
                            ),
                        ),
                    ),
            ) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = size.minDimension * 0.24f,
                    center = Offset(size.width * 0.18f, size.height * 0.28f),
                )
                drawCircle(
                    color = Color(0xFFFFD54F),
                    radius = size.minDimension * 0.28f,
                    center = Offset(size.width * 0.82f, size.height * 0.72f),
                )
                drawCircle(
                    color = Color(0xFF26C6DA),
                    radius = size.minDimension * 0.20f,
                    center = Offset(size.width * 0.74f, size.height * 0.24f),
                )
                drawRect(
                    color = Color.Black.copy(alpha = 0.25f),
                    topLeft = Offset(size.width * 0.12f, size.height * 0.64f),
                    size = Size(size.width * 0.42f, 22f),
                )
            }
        }

        StageScene.Checker -> {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cell = 28.dp.toPx()
                val cols = (size.width / cell).toInt() + 1
                val rows = (size.height / cell).toInt() + 1
                val light = scheme.surfaceContainerHighest
                val dark = scheme.primary
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val isAlt = (r + c) % 2 == 0
                        drawRect(
                            color = if (isAlt) light else dark,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell, cell),
                        )
                    }
                }
            }
        }

        StageScene.Editorial -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                scheme.surfaceContainerHigh,
                                scheme.primaryContainer,
                            ),
                        ),
                    )
                    .padding(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "REFRACTION 1.52",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1).sp,
                        color = scheme.primary,
                    )
                    Text(
                        text = "SNELL · CHROMATIC · CAUSTICS · BLUR",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSurface,
                    )
                    Text(
                        text = "Muovi la lente su questo testo per osservare la curvatura ottica ai bordi e la dispersione RGB in tempo reale.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
        }

        StageScene.LiveScene -> Unit
    }
}
