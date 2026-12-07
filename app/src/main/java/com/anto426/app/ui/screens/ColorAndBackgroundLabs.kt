package com.anto426.app.ui.screens

import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetGroup
import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetRow
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.app.demo.DemoSettingsState
import com.anto426.app.demo.demoPaletteOptions
import com.anto426.app.demo.displayName
import com.anto426.app.screens.DemoAnimatedSection
import com.anto426.app.ui.components.DemoScreenColumn
import com.anto426.app.ui.components.DemoSliderRow
import com.anto426.app.ui.components.contrastRatioBetween
import com.anto426.app.ui.components.demoHsvToColor
import com.anto426.app.ui.components.toDemoHsv
import com.anto426.app.ui.components.toHexString
import com.anto426.liquidmonet.components.buttons.button.LiquidButton
import com.anto426.liquidmonet.components.cards.herocard.LiquidHeroCard
import com.anto426.liquidmonet.components.cards.herocard.rememberLiquidHeroCardPalette
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonSize
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonVariant
import com.anto426.liquidmonet.components.display.badge.LiquidBadge
import com.anto426.liquidmonet.components.display.divider.LiquidDivider
import com.anto426.liquidmonet.components.feedback.toast.state.LiquidToastState
import com.anto426.liquidmonet.components.pickers.colorpicker.LiquidColorPicker
import com.anto426.liquidmonet.components.pickers.colorpicker.LiquidColorPickerDialog
import com.anto426.liquidmonet.components.pickers.paletteselector.LiquidPaletteSelector
import com.anto426.liquidmonet.components.selection.backgroundselector.LiquidBackgroundSelector
import com.anto426.liquidmonet.components.selection.chip.LiquidChip
import com.anto426.liquidmonet.components.selection.chip.LiquidChipGroup
import com.anto426.liquidmonet.components.selection.switch.LiquidSwitch
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle
import kotlin.math.roundToInt
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorLabScreen(
    settings: DemoSettingsState,
    toastState: LiquidToastState,
    backdrop: Backdrop,
) {
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors

    val initialHsv = remember { settings.activeSeedColor.toDemoHsv(fallbackHue = 210f) }
    var hue by remember { mutableFloatStateOf(initialHsv.hue) }
    var saturation by remember { mutableFloatStateOf(initialHsv.saturation.coerceAtLeast(0.35f)) }
    var brightness by remember { mutableFloatStateOf(initialHsv.value.coerceAtLeast(0.45f)) }
    var tabIndex by remember { mutableIntStateOf(0) }

    val activeColor = remember(hue, saturation, brightness) { demoHsvToColor(hue, saturation, brightness) }
    val contrastOnDark = remember(activeColor) { contrastRatioBetween(activeColor, Color(0xFF101318)) }
    val contrastOnLight = remember(activeColor) { contrastRatioBetween(activeColor, Color.White) }

    fun applyHsv(h: Float, s: Float, v: Float) {
        hue = h.coerceIn(0f, 360f)
        saturation = s.coerceIn(0f, 1f)
        brightness = v.coerceIn(0f, 1f)
        settings.selectCustomColor(demoHsvToColor(hue, saturation, brightness))
    }

    DemoScreenColumn {
        // 1. Color Lab Hero Preview
        DemoAnimatedSection(order = 0) {
            LiquidHeroCard(
                minHeight = 200.dp,
                palette = rememberLiquidHeroCardPalette(activeColor),
                frontContent = {
                    val heroScheme = MaterialTheme.colorScheme
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(activeColor)
                                        .border(2.dp, heroScheme.outline, CircleShape),
                                )
                                Column {
                                    Text(
                                        text = activeColor.toHexString(),
                                        style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.Black,
                                        color = heroScheme.onSurface,
                                    )
                                    Text(
                                        text = "H ${hue.roundToInt()}° · S ${(saturation * 100f).roundToInt()}% · V ${(brightness * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = heroScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            LiquidBadge(
                                text = if (settings.useSystemDynamicColor) "Sistema" else "Custom",
                                containerColor = heroScheme.surfaceContainerHigh,
                                contentColor = heroScheme.onSurface,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            LiquidButton(
                                text = "Casuale",
                                leadingIcon = { Icon(LiquidIcons.Sparkles, null, Modifier.size(16.dp)) },
                                onClick = {
                                    applyHsv(
                                        h = Random.nextFloat() * 360f,
                                        s = 0.55f + Random.nextFloat() * 0.35f,
                                        v = 0.62f + Random.nextFloat() * 0.30f,
                                    )
                                },
                                variant = LiquidButtonVariant.Primary,
                                size = LiquidButtonSize.Small,
                                backdrop = backdrop,
                                modifier = Modifier.weight(1f),
                            )
                            LiquidButton(
                                text = if (settings.useSystemDynamicColor) "Monet Attivo" else "Usa Sistema",
                                leadingIcon = { Icon(LiquidIcons.AutoMode, null, Modifier.size(16.dp)) },
                                onClick = {
                                    settings.useSystemDynamicColor = true
                                    toastState.show("Monet di sistema attivo", icon = LiquidIcons.AutoMode)
                                },
                                variant = LiquidButtonVariant.Tonal,
                                size = LiquidButtonSize.Small,
                                backdrop = backdrop,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                },
            )
        }

        // 2. Mode tabs (Water Chips)
        DemoAnimatedSection(order = 1) {
            LiquidChipGroup {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("Spettro", "Canali", "Preset").forEachIndexed { idx, label ->
                        LiquidChip(
                            label = label,
                            selected = tabIndex == idx,
                            onClick = { tabIndex = idx },
                            backdrop = backdrop,
                        )
                    }
                }
            }
        }

        // 3. Active tab body
        DemoAnimatedSection(order = 2) {
            LiquidInsetGroup(
                contentPadding = PaddingValues(16.dp),
            ) {
                when (tabIndex) {
                    0 -> LiquidColorPicker(
                        color = activeColor,
                        onColorChange = { nextColor ->
                            val nextHsv = nextColor.toDemoHsv(fallbackHue = hue)
                            applyHsv(nextHsv.hue, nextHsv.saturation, nextHsv.value)
                        },
                        showHexInput = true,
                        showContrastBadges = false,
                        spectrumHeight = 190.dp,
                        backdrop = backdrop,
                    )

                    1 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        DemoSliderRow(
                            title = "Tonalità (Hue)",
                            valueLabel = "${hue.roundToInt()}°",
                            value = hue,
                            onValueChange = { applyHsv(it, saturation, brightness) },
                            valueRange = 0f..360f,
                        )
                        DemoSliderRow(
                            title = "Saturazione",
                            valueLabel = "${(saturation * 100f).roundToInt()}%",
                            value = saturation,
                            onValueChange = { applyHsv(hue, it, brightness) },
                            valueRange = 0f..1f,
                        )
                        DemoSliderRow(
                            title = "Luminosità",
                            valueLabel = "${(brightness * 100f).roundToInt()}%",
                            value = brightness,
                            onValueChange = { applyHsv(hue, saturation, it) },
                            valueRange = 0.15f..1f,
                        )
                    }

                    else -> LiquidPaletteSelector(
                        options = demoPaletteOptions,
                        selectedIndex = settings.selectedPaletteIndex,
                        onSelectIndex = { index ->
                            settings.selectPresetPalette(index)
                            val hsv = demoPaletteOptions[index].color.toDemoHsv(fallbackHue = hue)
                            hue = hsv.hue
                            saturation = hsv.saturation
                            brightness = hsv.value
                            toastState.show("Palette ${demoPaletteOptions[index].name}", icon = LiquidIcons.Palette)
                        },
                        title = "Preset Monet curati",
                        backdrop = backdrop,
                    )
                }
        }
        }

        // 4. Generated Monet Semantic Tokens Preview
        DemoAnimatedSection(order = 3) {
            LiquidInsetGroup(
                title = "Token Generati (Armonia Monet)",
                subtitle = "Contrasto vs scuro ${String.format("%.1f:1", contrastOnDark)} · vs chiaro ${String.format("%.1f:1", contrastOnLight)}",
                contentPadding = PaddingValues(16.dp),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    listOf(
                        "Primary" to colorScheme.primary,
                        "Secondary" to colorScheme.secondary,
                        "Tertiary" to colorScheme.tertiary,
                        "Success" to glassColors.success,
                        "Warning" to glassColors.warning,
                        "Error" to colorScheme.error,
                    ).forEach { (name, tone) ->
                        val onTone = if (tone.luminance() > 0.45f) Color(0xFF111318) else Color.White
                        Column(
                            modifier = Modifier
                                .clip(RoundedRectangle(14.dp))
                                .background(tone)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = onTone,
                            )
                            Text(
                                text = tone.toHexString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                fontSize = 10.sp,
                                color = onTone.copy(alpha = 0.80f),
                            )
                        }
                    }
                }
        }
        }
    }
}

@Composable
fun BackgroundLabScreen(
    settings: DemoSettingsState,
    backdrop: Backdrop,
) {
    val colorScheme = MaterialTheme.colorScheme
    DemoScreenColumn {
        DemoAnimatedSection(order = 0) {
            LiquidInsetGroup(
                title = "Effetto Procedurale",
                subtitle = "Scegli l'atmosfera animata che alimenta tutte le superfici in vetro.",
                contentPadding = PaddingValues(16.dp),
            ) {
                LiquidBackgroundSelector(
                    selectedEffect = settings.backgroundEffect,
                    onEffectSelected = { settings.backgroundEffect = it },
                    backdrop = backdrop,
                )
        }
        }

        DemoAnimatedSection(order = 1) {
            LiquidInsetGroup(
                title = "Calibrazione Sfondo",
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    DemoSliderRow(
                        title = "Intensità cromatica",
                        valueLabel = "${(settings.backgroundIntensity * 100f).roundToInt()}%",
                        value = settings.backgroundIntensity,
                        onValueChange = { settings.backgroundIntensity = it },
                        valueRange = 0.2f..1.5f,
                    )
                    DemoSliderRow(
                        title = "Velocità animazione",
                        valueLabel = String.format("%.2fx", settings.backgroundSpeed),
                        value = settings.backgroundSpeed,
                        onValueChange = { settings.backgroundSpeed = it },
                        valueRange = 0f..2.5f,
                    )
                }
                LiquidDivider(modifier = Modifier.padding(horizontal = 16.dp))
                LiquidInsetRow(
                    title = "Vignettatura perimetrale",
                    subtitle = "Aumenta la profondità visiva ai bordi dello schermo",
                    icon = LiquidIcons.Visibility,
                    iconTint = colorScheme.primary,
                    showDivider = false,
                    trailingContent = {
                        LiquidSwitch(
                            checked = settings.showVignette,
                            onCheckedChange = { settings.showVignette = it },
                            backdrop = backdrop,
                        )
                    },
                )
        }
        }

        DemoAnimatedSection(order = 2) {
            LiquidInsetGroup(
                title = "Riepilogo Attivo",
            ) {
                LiquidInsetRow(
                    title = "Effetto: ${settings.backgroundEffect.displayName()}",
                    subtitle = "Intensità ${(settings.backgroundIntensity * 100f).roundToInt()}% · Velocità ${String.format("%.2fx", settings.backgroundSpeed)}",
                    icon = LiquidIcons.Wallpaper,
                    iconTint = colorScheme.tertiary,
                    showDivider = false,
                )
        }
        }
    }
}
