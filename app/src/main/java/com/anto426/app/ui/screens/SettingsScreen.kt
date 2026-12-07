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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anto426.app.demo.DemoSettingsState
import com.anto426.app.demo.DemoThemeMode
import com.anto426.app.demo.displayName
import com.anto426.app.navigation.DemoRoute
import com.anto426.app.screens.DemoAnimatedSection
import com.anto426.app.ui.components.DemoScreenColumn
import com.anto426.app.ui.components.DemoSliderRow
import com.anto426.app.ui.components.toHexString
import com.anto426.liquidmonet.components.buttons.button.LiquidButton
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonSize
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonVariant
import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetGroup
import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetRow
import com.anto426.liquidmonet.components.display.badge.LiquidBadge
import com.anto426.liquidmonet.components.display.divider.LiquidDivider
import com.anto426.liquidmonet.components.feedback.dialog.LiquidDialog
import com.anto426.liquidmonet.components.feedback.sheet.LiquidSheet
import com.anto426.liquidmonet.components.feedback.toast.state.LiquidToastState
import com.anto426.liquidmonet.components.selection.chip.LiquidChip
import com.anto426.liquidmonet.components.selection.chip.LiquidChipGroup
import com.anto426.liquidmonet.components.selection.switch.LiquidSwitch
import com.anto426.liquidmonet.glass.LiquidGlassLegibility
import com.anto426.liquidmonet.glass.runtime.LiquidGlassQualityTier
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.theme.liquidThemeOriginAnchor
import com.anto426.liquidmonet.theme.rememberLiquidThemeOriginAnchor
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: DemoSettingsState,
    toastState: LiquidToastState,
    backdrop: Backdrop,
    onNavigate: (DemoRoute) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors
    val performance = LocalLiquidGlassPerformance.current
    var showResetDialog by remember { mutableStateOf(false) }

    DemoScreenColumn {
        // 0. Active Theme & Monet Summary Card (UniApp Account-card inspired)
        DemoAnimatedSection(order = 0) {
            LiquidInsetGroup {
                LiquidInsetRow(
                    title = settings.activePaletteDisplayName,
                    subtitle = "Seed ${colorScheme.primary.toHexString()} · Qualità ${(performance.opticalQualityTier ?: performance.qualityTier).displayName()}",
                    onClick = { onNavigate(DemoRoute.ColorLab) },
                    showDivider = false,
                    showTrailingChevron = true,
                    leadingContent = {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(colorScheme.primary)
                                .border(2.dp, colorScheme.onSurface.copy(alpha = 0.16f), CircleShape),
                        )
                    },
                    trailingContent = {
                        LiquidBadge(
                            text = settings.themeMode.label,
                            containerColor = colorScheme.primary.copy(alpha = 0.14f),
                            contentColor = colorScheme.primary,
                        )
                    },
                )
        }
        }

        // 1. Aspetto & Tema
        DemoAnimatedSection(order = 1) {
            LiquidInsetGroup(
                title = "Aspetto & Tema",
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Modalità tema",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    LiquidChipGroup {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            DemoThemeMode.entries.forEach { mode ->
                                val chipAnchor = rememberLiquidThemeOriginAnchor()
                                LiquidChip(
                                    label = mode.label,
                                    selected = settings.themeMode == mode,
                                    onClick = {
                                        chipAnchor.trigger()
                                        settings.themeMode = mode
                                    },
                                    backdrop = backdrop,
                                    modifier = Modifier.liquidThemeOriginAnchor(chipAnchor),
                                )
                            }
                        }
                    }
                }
                LiquidDivider(modifier = Modifier.padding(horizontal = 16.dp))
                LiquidInsetRow(
                    title = "Monet Dinamico di Sistema",
                    subtitle = "Estrae la palette dallo sfondo Android 12+",
                    icon = LiquidIcons.AutoMode,
                    iconTint = colorScheme.primary,
                    trailingContent = {
                        LiquidSwitch(
                            checked = settings.useSystemDynamicColor,
                            onCheckedChange = { settings.useSystemDynamicColor = it },
                            backdrop = backdrop,
                        )
                    },
                )
                LiquidInsetRow(
                    title = "Color Lab",
                    subtitle = "Spettro HSV, canali HSB/RGB e preset Monet",
                    icon = LiquidIcons.Palette,
                    iconTint = colorScheme.tertiary,
                    onClick = { onNavigate(DemoRoute.ColorLab) },
                )
                LiquidInsetRow(
                    title = "Sfondo Dinamico",
                    subtitle = "${settings.backgroundEffect.displayName()} · Intensità ${(settings.backgroundIntensity * 100f).roundToInt()}%",
                    icon = LiquidIcons.Wallpaper,
                    iconTint = colorScheme.secondary,
                    showDivider = false,
                    onClick = { onNavigate(DemoRoute.BackgroundLab) },
                )
        }
        }

        // 2. Motore Ottico Vetro
        DemoAnimatedSection(order = 2) {
            LiquidInsetGroup(
                title = "Motore Ottico Vetro",
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Qualità massima AGSL",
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

                    DemoSliderRow(
                        title = "Intensità vetro",
                        valueLabel = "${(settings.liquidIntensity * 100f).roundToInt()}%",
                        value = settings.liquidIntensity,
                        onValueChange = { settings.liquidIntensity = it },
                        valueRange = 0f..1f,
                    )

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
                LiquidDivider(modifier = Modifier.padding(horizontal = 16.dp))
                LiquidInsetRow(
                    title = "Studio Ottico Card",
                    subtitle = "Personalizza blur, rifrazione, luce e budget live",
                    icon = LiquidIcons.Sparkles,
                    iconTint = colorScheme.primary,
                    showDivider = false,
                    onClick = { onNavigate(DemoRoute.Studio) },
                )
        }
        }

        // 3. Animazioni & Interfaccia
        DemoAnimatedSection(order = 3) {
            LiquidInsetGroup(
                title = "Animazioni & Interfaccia",
            ) {
                LiquidInsetRow(
                    title = "Motion & Transizioni",
                    subtitle = "${settings.screenTransition.displayName()} · ${settings.sectionEntrance.displayName()}",
                    icon = LiquidIcons.PageTransition,
                    iconTint = colorScheme.secondary,
                    onClick = { onNavigate(DemoRoute.LabMotion) },
                )
                LiquidInsetRow(
                    title = "Riduci animazioni",
                    subtitle = "Disattiva molle e sfondi animati (Reduce Motion)",
                    icon = LiquidIcons.SlowMotion,
                    iconTint = glassColors.warning,
                    trailingContent = {
                        LiquidSwitch(
                            checked = settings.reduceMotion,
                            onCheckedChange = { settings.reduceMotion = it },
                            backdrop = backdrop,
                        )
                    },
                )
                LiquidInsetRow(
                    title = "Nascondi barra allo scorrimento",
                    subtitle = "Compatta la navigation bar durante lo scroll",
                    icon = LiquidIcons.NavigationBar,
                    iconTint = colorScheme.primary,
                    trailingContent = {
                        LiquidSwitch(
                            checked = settings.autoHideNavBar,
                            onCheckedChange = { settings.autoHideNavBar = it },
                            backdrop = backdrop,
                        )
                    },
                )
                LiquidInsetRow(
                    title = "Etichette navigation bar",
                    subtitle = "Mostra i nomi sotto le icone della barra",
                    icon = LiquidIcons.Badge,
                    iconTint = colorScheme.tertiary,
                    trailingContent = {
                        LiquidSwitch(
                            checked = settings.showNavBarLabels,
                            onCheckedChange = { settings.showNavBarLabels = it },
                            backdrop = backdrop,
                        )
                    },
                )
                LiquidInsetRow(
                    title = "Pulsante rapido FAB",
                    subtitle = "Apre il pannello rapido tema e ottica ovunque",
                    icon = LiquidIcons.Add,
                    iconTint = glassColors.success,
                    showDivider = false,
                    trailingContent = {
                        LiquidSwitch(
                            checked = settings.showFab,
                            onCheckedChange = { settings.showFab = it },
                            backdrop = backdrop,
                        )
                    },
                )
        }
        }

        // 4. Sistema
        DemoAnimatedSection(order = 4) {
            LiquidInsetGroup(
                title = "Sistema",
            ) {
                LiquidInsetRow(
                    title = "Riproduci ingressi sezioni",
                    subtitle = "Rilancia l'animazione ${settings.sectionEntrance.displayName()}",
                    icon = LiquidIcons.PlayArrow,
                    iconTint = colorScheme.primary,
                    onClick = {
                        settings.replaySections()
                        toastState.show(
                            message = "Animazioni riprodotte",
                            subtitle = settings.sectionEntrance.displayName(),
                            icon = LiquidIcons.PlayArrow,
                        )
                    },
                )
                LiquidInsetRow(
                    title = "Ripristina predefiniti",
                    subtitle = "Riporta tema, vetro e transizioni ai valori iniziali",
                    icon = LiquidIcons.Refresh,
                    iconTint = colorScheme.error,
                    titleColor = colorScheme.error,
                    onClick = { showResetDialog = true },
                )
                LiquidInsetRow(
                    title = "Liquid Monet SDK",
                    subtitle = "Versione 2.0 · Risoluzione ${(performance.renderResolutionScale * 100f).roundToInt()}% · Motion ${if (performance.motionScale <= 0f) "Ridotto" else "Attivo"}",
                    icon = LiquidIcons.Info,
                    iconTint = colorScheme.onSurfaceVariant,
                    showDivider = false,
                )
        }
        }
    }

    if (showResetDialog) {
        LiquidDialog(
            onDismissRequest = { showResetDialog = false },
            title = "Ripristinare le impostazioni?",
            backdrop = backdrop,
            confirmButton = {
                LiquidButton(
                    text = "Ripristina",
                    onClick = {
                        settings.resetDefaults()
                        showResetDialog = false
                        toastState.show("Impostazioni ripristinate", icon = LiquidIcons.Check)
                    },
                    variant = LiquidButtonVariant.Primary,
                    size = LiquidButtonSize.Small,
                    backdrop = backdrop,
                )
            },
            dismissButton = {
                LiquidButton(
                    text = "Annulla",
                    onClick = { showResetDialog = false },
                    variant = LiquidButtonVariant.Outlined,
                    size = LiquidButtonSize.Small,
                    backdrop = backdrop,
                )
            },
        ) {
            Text(
                text = "Tutti i parametri di tema, qualità ottica, sfondo e motion verranno riportati ai valori predefiniti.",
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickSettingsSheet(
    settings: DemoSettingsState,
    onDismiss: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenColorLab: () -> Unit,
    backdrop: Backdrop,
) {
    val colorScheme = MaterialTheme.colorScheme
    LiquidSheet(
        onDismissRequest = onDismiss,
        title = "Controlli Rapidi",
        backdrop = backdrop,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Tema",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurfaceVariant,
            )
            LiquidChipGroup {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DemoThemeMode.entries.forEach { mode ->
                        val chipAnchor = rememberLiquidThemeOriginAnchor()
                        LiquidChip(
                            label = mode.label,
                            selected = settings.themeMode == mode,
                            onClick = {
                                chipAnchor.trigger()
                                settings.themeMode = mode
                            },
                            backdrop = backdrop,
                            modifier = Modifier.liquidThemeOriginAnchor(chipAnchor),
                        )
                    }
                }
            }

            LiquidDivider()

            Text(
                text = "Qualità vetro",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurfaceVariant,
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

            DemoSliderRow(
                title = "Intensità vetro",
                valueLabel = "${(settings.liquidIntensity * 100f).roundToInt()}%",
                value = settings.liquidIntensity,
                onValueChange = { settings.liquidIntensity = it },
                valueRange = 0f..1f,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LiquidButton(
                    text = "Color Lab",
                    leadingIcon = { Icon(LiquidIcons.Palette, null, Modifier.size(16.dp)) },
                    onClick = {
                        onDismiss()
                        onOpenColorLab()
                    },
                    variant = LiquidButtonVariant.Tonal,
                    size = LiquidButtonSize.Small,
                    backdrop = backdrop,
                    modifier = Modifier.weight(1f),
                )
                LiquidButton(
                    text = "Studio Ottico",
                    leadingIcon = { Icon(LiquidIcons.Sparkles, null, Modifier.size(16.dp)) },
                    onClick = {
                        onDismiss()
                        onOpenStudio()
                    },
                    variant = LiquidButtonVariant.Primary,
                    size = LiquidButtonSize.Small,
                    backdrop = backdrop,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
