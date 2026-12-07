package com.anto426.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.anto426.app.navigation.DemoRoute
import com.anto426.app.screens.DemoAnimatedSection
import com.anto426.liquidmonet.components.cards.bento.LiquidBentoRow
import com.anto426.liquidmonet.components.cards.bento.LiquidBentoTile
import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetGroup
import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetRow
import com.anto426.liquidmonet.components.layout.screen.LiquidScreenLazyColumn
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.theme.LiquidGlassTheme

@Composable
fun CatalogScreen(
    onNavigate: (DemoRoute) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val glassColors = LiquidGlassTheme.colors

    LiquidScreenLazyColumn(verticalSpacing = 18.dp) {
        // 1. Featured 2x2 Bento Grid
        item(key = "catalog-bento") {
        DemoAnimatedSection(order = 0) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LiquidBentoRow(
                    item1 = {
                        LiquidBentoTile(
                            title = "Pulsanti & Azioni",
                            subtitle = "Button, Split, Group, FAB Sizes, FabMenu e Banner",
                            icon = LiquidIcons.PlayArrow,
                            iconTint = colorScheme.primary,
                            badgeLabel = "9",
                            onClick = { onNavigate(DemoRoute.LabButtons) },
                        )
                    },
                    item2 = {
                        LiquidBentoTile(
                            title = "Input & Form",
                            subtitle = "TextField, Autocomplete, Search, OTP e PinPad",
                            icon = LiquidIcons.Edit,
                            iconTint = colorScheme.tertiary,
                            badgeLabel = "7",
                            onClick = { onNavigate(DemoRoute.LabInputs) },
                        )
                    },
                )
                LiquidBentoRow(
                    item1 = {
                        LiquidBentoTile(
                            title = "Selettori & Chip",
                            subtitle = "ChipRow, MultiSelect, Switch, Slider e Select",
                            icon = LiquidIcons.AutoMode,
                            iconTint = glassColors.success,
                            badgeLabel = "11",
                            onClick = { onNavigate(DemoRoute.LabSelection) },
                        )
                    },
                    item2 = {
                        LiquidBentoTile(
                            title = "Overlay & Modali",
                            subtitle = "Sheet Detent, ActionSheet, ContextMenu, Popover, Lightbox",
                            icon = LiquidIcons.Notifications,
                            iconTint = glassColors.warning,
                            badgeLabel = "11",
                            onClick = { onNavigate(DemoRoute.LabOverlays) },
                        )
                    },
                )
            }
        }
        }

        // 2. Inset Grouped Directory — Tutti i laboratori
        item(key = "catalog-directory") {
        DemoAnimatedSection(order = 1) {
            LiquidInsetGroup(
                title = "Feedback, Dati & Navigazione",
                subtitle = "Ogni famiglia ha un laboratorio dedicato e pulito.",
            ) {
                LiquidInsetRow(
                    title = "Picker Data, Range & Colori",
                    subtitle = "DateRangePicker, calendario, ora, ColorPickerDialog e palette",
                    icon = LiquidIcons.Calendar,
                    iconTint = colorScheme.primary,
                    onClick = { onNavigate(DemoRoute.LabPickers) },
                )
                LiquidInsetRow(
                    title = "Loading, Refresh & Stati",
                    subtitle = "PullToRefresh, SkeletonPresets, StateHost e progress fluidi",
                    icon = LiquidIcons.Sync,
                    iconTint = colorScheme.secondary,
                    onClick = { onNavigate(DemoRoute.LabFeedback) },
                )
                LiquidInsetRow(
                    title = "Liste, Carousel & Navigazione",
                    subtitle = "Carousel, Rail, Drawer, BottomAppBar, SwipeActions e Timeline",
                    icon = LiquidIcons.NavigationBar,
                    iconTint = colorScheme.tertiary,
                    onClick = { onNavigate(DemoRoute.LabListsNav) },
                )
                LiquidInsetRow(
                    title = "Grafici, Gauge & Metriche",
                    subtitle = "LineChart, BarChart, DonutChart, LiquidGauge e Sparkline",
                    icon = LiquidIcons.Analytics,
                    iconTint = glassColors.success,
                    onClick = { onNavigate(DemoRoute.LabCharts) },
                )
                LiquidInsetRow(
                    title = "Card, Superfici & Icone",
                    subtitle = "HeroCard, PersistentSheet, AvatarGroup, Media e nuove icone",
                    icon = LiquidIcons.CreditCard,
                    iconTint = glassColors.warning,
                    onClick = { onNavigate(DemoRoute.LabSurfaces) },
                )
                LiquidInsetRow(
                    title = "Motion & Transizioni",
                    subtitle = "9 preset LiquidSwitcherTransition, TabContentHost e ingressi",
                    icon = LiquidIcons.PageTransition,
                    iconTint = colorScheme.primary,
                    showDivider = false,
                    onClick = { onNavigate(DemoRoute.LabMotion) },
                )
            }
        }
        }

        // 3. Strumenti Creativi
        item(key = "catalog-tools") {
        DemoAnimatedSection(order = 2) {
            LiquidInsetGroup(
                title = "Strumenti Creativi",
            ) {
                LiquidInsetRow(
                    title = "Studio Ottico",
                    subtitle = "Lente draggabile e controlli per-elemento LiquidGlassAppearance",
                    icon = LiquidIcons.Sparkles,
                    iconTint = colorScheme.primary,
                    onClick = { onNavigate(DemoRoute.Studio) },
                )
                LiquidInsetRow(
                    title = "Color Lab",
                    subtitle = "Spettro HSV interattivo e anteprima armonia Monet",
                    icon = LiquidIcons.Palette,
                    iconTint = colorScheme.tertiary,
                    onClick = { onNavigate(DemoRoute.ColorLab) },
                )
                LiquidInsetRow(
                    title = "Sfondo Dinamico",
                    subtitle = "Aurora, Orbital Pulse, Mesh Glow e Radiant Beam",
                    icon = LiquidIcons.Wallpaper,
                    iconTint = colorScheme.secondary,
                    showDivider = false,
                    onClick = { onNavigate(DemoRoute.BackgroundLab) },
                )
            }
        }
        }
    }
}
