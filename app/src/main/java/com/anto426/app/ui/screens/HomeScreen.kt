package com.anto426.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.app.demo.DemoSettingsState
import com.anto426.app.demo.DemoThemeMode
import com.anto426.app.demo.displayName
import com.anto426.app.navigation.DemoRoute
import com.anto426.app.screens.DemoAnimatedSection
import com.anto426.app.ui.components.DemoScreenColumn
import com.anto426.app.ui.components.toHexString
import com.anto426.liquidmonet.components.buttons.button.LiquidButton
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonSize
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonVariant
import com.anto426.liquidmonet.components.cards.bento.LiquidBentoRow
import com.anto426.liquidmonet.components.cards.bento.LiquidBentoTile
import com.anto426.liquidmonet.components.cards.herocard.LiquidHeroCard
import com.anto426.liquidmonet.components.cards.herocard.LiquidHeroFlipTrigger
import com.anto426.liquidmonet.components.cards.herocard.rememberLiquidHeroCardPalette
import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetGroup
import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetRow
import com.anto426.liquidmonet.components.cards.mediacontroller.LiquidMediaController
import com.anto426.liquidmonet.components.feedback.toast.state.LiquidToastState
import com.anto426.liquidmonet.components.selection.chip.LiquidChip
import com.anto426.liquidmonet.components.selection.chip.LiquidChipGroup
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.anto426.liquidmonet.theme.liquidThemeOriginAnchor
import com.anto426.liquidmonet.theme.rememberLiquidThemeOriginAnchor
import com.kyant.backdrop.Backdrop
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private data class DemoTrack(val title: String, val artist: String, val totalSeconds: Int)

private val demoTracks = listOf(
    DemoTrack("Refraction Study No. 4", "Liquid Monet Ensemble", 224),
    DemoTrack("Aurora Over Glass", "Snell & Caustics", 198),
    DemoTrack("Monet Harmonics", "KMP Audio Lab", 246),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    settings: DemoSettingsState,
    isDark: Boolean,
    toastState: LiquidToastState,
    backdrop: Backdrop,
    onNavigate: (DemoRoute) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val performance = LocalLiquidGlassPerformance.current
    var heroFlipped by remember { mutableStateOf(false) }

    var trackIndex by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0.36f) }
    val activeTrack = demoTracks[trackIndex]

    LaunchedEffect(isPlaying, trackIndex) {
        while (isPlaying) {
            delay(500)
            progress = if (progress >= 0.99f) 0f else (progress + 0.01f).coerceAtMost(1f)
        }
    }

    val currentSec = (activeTrack.totalSeconds * progress).roundToInt()
    val currentTimeText = "${currentSec / 60}:${(currentSec % 60).toString().padStart(2, '0')}"
    val totalTimeText = "${activeTrack.totalSeconds / 60}:${(activeTrack.totalSeconds % 60).toString().padStart(2, '0')}"

    DemoScreenColumn {
        // 1. Minimal Flagship Hero Glass Card with subtle 3D telemetry flip
        DemoAnimatedSection(order = 0) {
            val activeQualityLabel = (performance.opticalQualityTier ?: performance.qualityTier).displayName()
            val intensityPct = (settings.liquidIntensity * 100f).roundToInt()

            LiquidHeroCard(
                minHeight = 164.dp,
                palette = rememberLiquidHeroCardPalette(colorScheme.primary),
                flipTrigger = LiquidHeroFlipTrigger.Click,
                isFlipped = heroFlipped,
                onFlippedChange = { heroFlipped = it },
                frontContent = {
                    val heroScheme = MaterialTheme.colorScheme
                    val themeOriginAnchor = rememberLiquidThemeOriginAnchor()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(heroScheme.primary),
                                )
                                Text(
                                    text = "LIQUID MONET 3.0",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = heroScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = LiquidIcons.Refresh,
                                contentDescription = "Gira card",
                                tint = heroScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.size(16.dp),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Vetro Ottico Adattivo",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.3).sp,
                                color = heroScheme.onSurface,
                            )
                            Text(
                                text = "Rifrazione Snell, armonia Monet e fisica fluida.",
                                style = MaterialTheme.typography.bodySmall,
                                color = heroScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "$activeQualityLabel · $intensityPct% · ${settings.activePaletteDisplayName}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = heroScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                            LiquidButton(
                                text = if (isDark) "Chiaro" else "Scuro",
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isDark) LiquidIcons.LightMode else LiquidIcons.DarkMode,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                    )
                                },
                                onClick = {
                                    themeOriginAnchor.trigger()
                                    settings.themeMode = if (isDark) DemoThemeMode.Light else DemoThemeMode.Dark
                                },
                                variant = LiquidButtonVariant.Tonal,
                                size = LiquidButtonSize.Small,
                                backdrop = backdrop,
                                modifier = Modifier.liquidThemeOriginAnchor(themeOriginAnchor),
                            )
                        }
                    }
                },
                backContent = {
                    val heroScheme = MaterialTheme.colorScheme
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "TELEMETRIA & MONET",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = heroScheme.onSurfaceVariant,
                            )
                            Text(
                                text = colorScheme.primary.toHexString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.SemiBold,
                                color = heroScheme.onSurfaceVariant,
                            )
                        }

                        Text(
                            text = "Blur ${(performance.blurScale * 100f).roundToInt()}%  ·  Snell ${(performance.refractionScale * 100f).roundToInt()}%  ·  Cromatica ${(performance.chromaticAberrationScale * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.SemiBold,
                            color = heroScheme.onSurface,
                            maxLines = 1,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                listOf(
                                    colorScheme.primary,
                                    colorScheme.secondary,
                                    colorScheme.tertiary,
                                    glassColors.success,
                                    glassColors.warning,
                                    colorScheme.error,
                                ).forEach { swatch ->
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                            .border(1.dp, heroScheme.outline, CircleShape),
                                    )
                                }
                            }
                            LiquidButton(
                                text = "Color Lab",
                                leadingIcon = { Icon(LiquidIcons.Palette, null, Modifier.size(15.dp)) },
                                onClick = { onNavigate(DemoRoute.ColorLab) },
                                variant = LiquidButtonVariant.Tonal,
                                size = LiquidButtonSize.Small,
                                backdrop = backdrop,
                            )
                        }
                    }
                },
            )
        }

        // 2. Bento 2x2 Quick Launch Grid (UniApp style)
        DemoAnimatedSection(order = 1) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LiquidBentoRow(
                    item1 = {
                        LiquidBentoTile(
                            title = "Studio Ottico",
                            subtitle = "Lente draggabile, blur, Snell e luce",
                            icon = LiquidIcons.Sparkles,
                            iconTint = colorScheme.primary,
                            badgeLabel = "LIVE",
                            onClick = { onNavigate(DemoRoute.Studio) },
                        )
                    },
                    item2 = {
                        LiquidBentoTile(
                            title = "Color Lab",
                            subtitle = "Spettro HSV, canali e seed Monet",
                            icon = LiquidIcons.Palette,
                            iconTint = colorScheme.tertiary,
                            badgeLabel = when {
                                settings.useSystemDynamicColor -> "Monet"
                                settings.customSeedColor != null -> "Custom"
                                else -> settings.activePalette.name
                            },
                            onClick = { onNavigate(DemoRoute.ColorLab) },
                        )
                    },
                )
                LiquidBentoRow(
                    item1 = {
                        LiquidBentoTile(
                            title = "Chip Liquidi",
                            subtitle = "Goccia condivisa fluida e selettori",
                            icon = LiquidIcons.AutoMode,
                            iconTint = glassColors.success,
                            badgeLabel = "NEW",
                            onClick = { onNavigate(DemoRoute.LabSelection) },
                        )
                    },
                    item2 = {
                        LiquidBentoTile(
                            title = "Grafici",
                            subtitle = "Linee multi-serie, barre e donut",
                            icon = LiquidIcons.Analytics,
                            iconTint = glassColors.warning,
                            onClick = { onNavigate(DemoRoute.LabCharts) },
                        )
                    },
                )
            }
        }

        // 3. Preset Ottico Rapido con LiquidChipGroup (animazione fluida condivisa tipo acqua)
        DemoAnimatedSection(order = 2) {
            LiquidInsetGroup(
                title = "Profilo Ottico Rapido",
                subtitle = "Seleziona un preset per aggiornare subito lo Studio Ottico con goccia liquida condivisa.",
                contentPadding = PaddingValues(16.dp),
            ) {
                val presets = listOf("Predefinito", "Cristallo", "Satinato", "Lente Pura")
                LiquidChipGroup {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        presets.forEach { preset ->
                            LiquidChip(
                                label = preset,
                                selected = settings.cardPresetName == preset,
                                onClick = {
                                    settings.applyCardPreset(preset)
                                    toastState.show(
                                        message = "Preset \"$preset\"",
                                        subtitle = "Applicato allo Studio Ottico",
                                        icon = LiquidIcons.Sparkles,
                                    )
                                },
                                backdrop = backdrop,
                            )
                        }
                    }
                }
        }
        }

        // 4. Live Media Controller showcase
        DemoAnimatedSection(order = 3) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "IN RIPRODUZIONE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.75.sp,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp),
                )
                LiquidMediaController(
                    title = activeTrack.title,
                    artist = activeTrack.artist,
                    isPlaying = isPlaying,
                    progress = progress,
                    currentTime = currentTimeText,
                    totalTime = totalTimeText,
                    onPlayPauseClick = { isPlaying = !isPlaying },
                    onPreviousClick = {
                        trackIndex = (trackIndex + demoTracks.lastIndex) % demoTracks.size
                        progress = 0.12f
                    },
                    onNextClick = {
                        trackIndex = (trackIndex + 1) % demoTracks.size
                        progress = 0.08f
                    },
                    backdrop = backdrop,
                )
            }
        }

        // 5. Esplora tutto (Apple Inset Grouped shortcuts)
        DemoAnimatedSection(order = 4) {
            LiquidInsetGroup(
                title = "Esplora l'SDK",
            ) {
                LiquidInsetRow(
                    title = "Catalogo Completo",
                    subtitle = "10 laboratori dedicati per ogni famiglia di componenti",
                    icon = LiquidIcons.MenuBook,
                    iconTint = colorScheme.primary,
                    onClick = { onNavigate(DemoRoute.Catalog) },
                )
                LiquidInsetRow(
                    title = "Motion & Transizioni",
                    subtitle = "Attiva: ${settings.screenTransition.displayName()} · Ingresso: ${settings.sectionEntrance.displayName()}",
                    icon = LiquidIcons.PageTransition,
                    iconTint = colorScheme.secondary,
                    onClick = { onNavigate(DemoRoute.LabMotion) },
                )
                LiquidInsetRow(
                    title = "Sfondo Dinamico",
                    subtitle = "Effetto: ${settings.backgroundEffect.displayName()} · Velocità ${String.format("%.1fx", settings.backgroundSpeed)}",
                    icon = LiquidIcons.Wallpaper,
                    iconTint = colorScheme.tertiary,
                    showDivider = false,
                    onClick = { onNavigate(DemoRoute.BackgroundLab) },
                )
        }
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}
