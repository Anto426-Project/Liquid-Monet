package com.anto426.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.app.demo.DemoSettingsState
import com.anto426.app.demo.description
import com.anto426.app.demo.displayName
import com.anto426.app.screens.DemoAnimatedSection
import com.anto426.app.ui.components.DemoScreenColumn
import com.anto426.app.ui.components.DemoSliderRow
import com.anto426.liquidmonet.components.buttons.button.LiquidButton
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonSize
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonVariant
import com.anto426.liquidmonet.components.buttons.floatingactionbutton.LiquidFabSize
import com.anto426.liquidmonet.components.buttons.floatingactionbutton.LiquidFloatingActionButton
import com.anto426.liquidmonet.components.buttons.iconbutton.LiquidIconButton
import com.anto426.liquidmonet.components.buttons.iconbutton.LiquidIconButtonVariant
import com.anto426.liquidmonet.components.cards.accordion.LiquidExpandableCard
import com.anto426.liquidmonet.components.cards.bento.LiquidBentoRow
import com.anto426.liquidmonet.components.cards.bento.LiquidBentoTile
import com.anto426.liquidmonet.components.cards.card.LiquidCard
import com.anto426.liquidmonet.components.cards.card.LiquidCardSize
import com.anto426.liquidmonet.components.cards.card.LiquidCardVariant
import com.anto426.liquidmonet.components.cards.herocard.LiquidHeroCard
import com.anto426.liquidmonet.components.cards.herocard.LiquidHeroFlipTrigger
import com.anto426.liquidmonet.components.cards.herocard.LiquidHeroLensConfig
import com.anto426.liquidmonet.components.cards.herocard.LiquidHeroLensStyle
import com.anto426.liquidmonet.components.cards.herocard.LiquidHeroShaderConfig
import com.anto426.liquidmonet.components.cards.herocard.LiquidHeroShaderStyle
import com.anto426.liquidmonet.components.cards.herocard.generateLiquidHeroCardPalette
import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetGroup
import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetRow
import com.anto426.liquidmonet.components.cards.mediacontroller.LiquidMediaController
import com.anto426.liquidmonet.components.cards.statuscard.LiquidStatusCard
import com.anto426.liquidmonet.components.cards.statuscard.LiquidStatusType
import com.anto426.liquidmonet.components.charts.barchart.LiquidBarChart
import com.anto426.liquidmonet.components.charts.donutchart.LiquidDonutChart
import com.anto426.liquidmonet.components.charts.gauge.LiquidGauge
import com.anto426.liquidmonet.components.charts.linechart.LiquidLineChart
import com.anto426.liquidmonet.components.charts.model.LiquidBarChartStyle
import com.anto426.liquidmonet.components.charts.model.LiquidChartEntry
import com.anto426.liquidmonet.components.charts.model.LiquidDonutChartStyle
import com.anto426.liquidmonet.components.charts.model.LiquidLineChartStyle
import com.anto426.liquidmonet.components.charts.model.LiquidLineSeries
import com.anto426.liquidmonet.components.charts.model.LiquidLineStyle
import com.anto426.liquidmonet.components.charts.model.LiquidPieEntry
import com.anto426.liquidmonet.components.charts.sparkline.LiquidSparkline
import com.anto426.liquidmonet.components.display.avatar.LiquidAvatar
import com.anto426.liquidmonet.components.display.avatar.LiquidAvatarGroup
import com.anto426.liquidmonet.components.display.avatar.LiquidAvatarItem
import com.anto426.liquidmonet.components.display.avatar.LiquidAvatarPresence
import com.anto426.liquidmonet.components.display.badge.LiquidBadge
import com.anto426.liquidmonet.components.display.divider.LiquidDivider
import com.anto426.liquidmonet.components.display.divider.LiquidHorizontalDivider
import com.anto426.liquidmonet.components.display.emptystate.LiquidEmptyState
import com.anto426.liquidmonet.components.display.iconcontainer.liquidIconContainer
import com.anto426.liquidmonet.components.display.imageviewer.LiquidImageViewer
import com.anto426.liquidmonet.components.display.stat.LiquidStat
import com.anto426.liquidmonet.components.display.stat.LiquidStatStyle
import com.anto426.liquidmonet.components.display.swipetodismiss.LiquidSwipeAction
import com.anto426.liquidmonet.components.display.swipetodismiss.LiquidSwipeBox
import com.anto426.liquidmonet.components.display.timeline.LiquidProgressStep
import com.anto426.liquidmonet.components.display.timeline.LiquidProgressStepper
import com.anto426.liquidmonet.components.display.timeline.LiquidTimeline
import com.anto426.liquidmonet.components.display.timeline.LiquidTimelineItem
import com.anto426.liquidmonet.components.display.timeline.LiquidTimelineNodeState
import com.anto426.liquidmonet.components.feedback.dialog.LiquidDialog
import com.anto426.liquidmonet.components.feedback.loading.LiquidLoading
import com.anto426.liquidmonet.components.feedback.loading.LiquidLoadingSize
import com.anto426.liquidmonet.components.feedback.loading.LiquidLoadingStyle
import com.anto426.liquidmonet.components.feedback.progressbar.LiquidProgressIndicator
import com.anto426.liquidmonet.components.feedback.progressbar.LiquidProgressIndicatorStyle
import com.anto426.liquidmonet.components.feedback.pulltorefresh.LiquidPullToRefreshBox
import com.anto426.liquidmonet.components.feedback.sheet.LiquidSheet
import com.anto426.liquidmonet.components.feedback.sheet.LiquidSheetAction
import com.anto426.liquidmonet.components.feedback.sheet.LiquidSheetActionTone
import com.anto426.liquidmonet.components.feedback.sheet.LiquidSheetDetent
import com.anto426.liquidmonet.components.feedback.sheet.LiquidSheetMode
import com.anto426.liquidmonet.components.feedback.sheet.rememberLiquidSheetState
import com.anto426.liquidmonet.components.feedback.shimmer.LiquidShimmerBox
import com.anto426.liquidmonet.components.feedback.shimmer.LiquidSkeleton
import com.anto426.liquidmonet.components.feedback.shimmer.LiquidSkeletonPreset
import com.anto426.liquidmonet.components.feedback.snackbar.LiquidSnackbar
import com.anto426.liquidmonet.components.feedback.snackbar.LiquidSnackbarType
import com.anto426.liquidmonet.components.feedback.toast.state.LiquidToastState
import com.anto426.liquidmonet.components.feedback.tooltip.LiquidTooltip
import com.anto426.liquidmonet.components.layout.animatedswitcher.LiquidAnimatedSwitcher
import com.anto426.liquidmonet.components.layout.animatedswitcher.LiquidSwitcherTransition
import com.anto426.liquidmonet.components.layout.carousel.LiquidCarousel
import com.anto426.liquidmonet.components.layout.carousel.LiquidCarouselStyle
import com.anto426.liquidmonet.components.layout.expandablecontent.LiquidExpandableContent
import com.anto426.liquidmonet.components.layout.lazy.LiquidLazyColumn
import com.anto426.liquidmonet.components.layout.lazyfooter.LiquidLazyFooter
import com.anto426.liquidmonet.components.layout.lazyfooter.LiquidLazyFooterOrientation
import com.anto426.liquidmonet.components.layout.lazyfooter.LiquidLazyFooterState
import com.anto426.liquidmonet.components.layout.screenentrance.LiquidScreenEntrance
import com.anto426.liquidmonet.components.layout.screenentrance.LiquidScreenEntranceAnimation
import com.anto426.liquidmonet.components.layout.statehost.LiquidContentLoadState
import com.anto426.liquidmonet.components.layout.statehost.LiquidStateHost
import com.anto426.liquidmonet.components.layout.statehost.LiquidTabContentHost
import com.anto426.liquidmonet.components.menu.contextmenu.LiquidContextMenu
import com.anto426.liquidmonet.components.menu.contextmenu.LiquidPopover
import com.anto426.liquidmonet.components.menu.dropdownmenu.LiquidDropdownMenu
import com.anto426.liquidmonet.components.menu.menuitem.LiquidMenuItem
import com.anto426.liquidmonet.components.navigation.bottomappbar.LiquidBottomAppBar
import com.anto426.liquidmonet.components.navigation.breadcrumbs.LiquidBreadcrumbItem
import com.anto426.liquidmonet.components.navigation.breadcrumbs.LiquidBreadcrumbs
import com.anto426.liquidmonet.components.navigation.navigationbar.LiquidNavigationItem
import com.anto426.liquidmonet.components.navigation.navigationdrawer.LiquidDrawerItemRow
import com.anto426.liquidmonet.components.navigation.navigationdrawer.LiquidDrawerSectionHeader
import com.anto426.liquidmonet.components.navigation.navigationdrawer.LiquidNavigationDrawer
import com.anto426.liquidmonet.components.navigation.navigationdrawer.LiquidNavigationDrawerStyle
import com.anto426.liquidmonet.components.navigation.navigationdrawer.rememberLiquidDrawerState
import com.anto426.liquidmonet.components.navigation.navigationrail.LiquidNavigationRail
import com.anto426.liquidmonet.components.navigation.pagination.LiquidPageIndicator
import com.anto426.liquidmonet.components.navigation.pagination.LiquidPagination
import com.anto426.liquidmonet.components.navigation.tabbar.LiquidTabBar
import com.anto426.liquidmonet.components.selection.chip.LiquidChip
import com.anto426.liquidmonet.components.selection.chip.LiquidChipGroup
import com.anto426.liquidmonet.components.selection.chip.LiquidChipGroupLayout
import com.anto426.liquidmonet.components.selection.slider.LiquidSlider
import com.anto426.liquidmonet.components.selection.switch.LiquidSwitch
import com.anto426.liquidmonet.glass.overlay.LiquidGlassDropdownPlacement
import com.anto426.liquidmonet.glass.overlay.liquidGlassOverlayAnchor
import com.anto426.liquidmonet.glass.overlay.rememberLiquidGlassOverlayAnchorState
import com.anto426.liquidmonet.icons.LiquidIcons
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------
// 5. LAB OVERLAY & MODALI
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabOverlaysScreen(
    toastState: LiquidToastState,
    backdrop: Backdrop,
) {
    var dialogOpen by remember { mutableStateOf(false) }
    var sheetOpen by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var snackbarType by remember { mutableStateOf(LiquidSnackbarType.Info) }
    val menuAnchor = rememberLiquidGlassOverlayAnchorState()

    DemoScreenColumn {
        DemoAnimatedSection(order = 0) {
            LiquidInsetGroup(
                title = "Dialog, Sheet & Toast",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        LiquidButton(
                            text = "LiquidDialog",
                            leadingIcon = { Icon(LiquidIcons.Info, null, Modifier.size(16.dp)) },
                            onClick = { dialogOpen = true },
                            variant = LiquidButtonVariant.Primary,
                            backdrop = backdrop,
                            modifier = Modifier.weight(1f),
                        )
                        LiquidButton(
                            text = "LiquidSheet",
                            leadingIcon = { Icon(LiquidIcons.KeyboardArrowUp, null, Modifier.size(16.dp)) },
                            onClick = { sheetOpen = true },
                            variant = LiquidButtonVariant.Tonal,
                            backdrop = backdrop,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    LiquidButton(
                        text = "Mostra LiquidToast",
                        leadingIcon = { Icon(LiquidIcons.Notifications, null, Modifier.size(16.dp)) },
                        onClick = {
                            toastState.show(
                                message = "Notifica in vetro liquido",
                                subtitle = "Con rifrazione dal backdrop della scena",
                                icon = LiquidIcons.Sparkles,
                            )
                        },
                        variant = LiquidButtonVariant.Outlined,
                        backdrop = backdrop,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
        }
        }

        DemoAnimatedSection(order = 1) {
            LiquidInsetGroup(
                title = "Dropdown Menu & Tooltip",
                contentPadding = PaddingValues(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.liquidGlassOverlayAnchor(menuAnchor)) {
                        LiquidButton(
                            text = "Apri Menu",
                            leadingIcon = { Icon(LiquidIcons.MoreVert, null, Modifier.size(16.dp)) },
                            onClick = { menuOpen = true },
                            variant = LiquidButtonVariant.Tonal,
                            size = LiquidButtonSize.Small,
                            backdrop = backdrop,
                        )
                        LiquidDropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                            anchorState = menuAnchor,
                            placement = LiquidGlassDropdownPlacement.BelowStart,
                            offset = DpOffset(0.dp, 8.dp),
                            backdrop = backdrop,
                        ) {
                            LiquidMenuItem(
                                text = "Modifica",
                                icon = LiquidIcons.Edit,
                                onClick = {
                                    menuOpen = false
                                    toastState.show("Modifica selezionata", icon = LiquidIcons.Edit)
                                },
                            )
                            LiquidMenuItem(
                                text = "Condividi",
                                icon = LiquidIcons.Share,
                                onClick = {
                                    menuOpen = false
                                    toastState.show("Condividi selezionato", icon = LiquidIcons.Share)
                                },
                            )
                            LiquidMenuItem(
                                text = "Elimina",
                                icon = LiquidIcons.Delete,
                                contentColor = MaterialTheme.colorScheme.error,
                                onClick = {
                                    menuOpen = false
                                    toastState.show("Elimina selezionato", icon = LiquidIcons.Delete)
                                },
                            )
                        }
                    }

                    LiquidTooltip(
                        tooltip = "Tooltip in vetro liquido (pressione prolungata)",
                        backdrop = backdrop,
                    ) {
                        LiquidButton(
                            text = "Tieni premuto",
                            onClick = { toastState.show("Tieni premuto per il tooltip") },
                            variant = LiquidButtonVariant.Outlined,
                            size = LiquidButtonSize.Small,
                            backdrop = backdrop,
                        )
                    }
                }
        }
        }

        DemoAnimatedSection(order = 2) {
            LiquidInsetGroup(
                title = "LiquidSnackbar",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LiquidChipGroup {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LiquidSnackbarType.entries.forEach { type ->
                                LiquidChip(
                                    label = type.name,
                                    selected = snackbarType == type,
                                    onClick = { snackbarType = type },
                                    backdrop = backdrop,
                                )
                            }
                        }
                    }
                    LiquidSnackbar(
                        message = "Stato ${snackbarType.name}: operazione completata.",
                        type = snackbarType,
                        actionLabel = "Annulla",
                        onActionClick = { toastState.show("Azione annullata", icon = LiquidIcons.Refresh) },
                        backdrop = backdrop,
                    )
                }
        }
        }

        var actionSheetOpen by remember { mutableStateOf(false) }
        var popoverOpen by remember { mutableStateOf(false) }
        var richTooltipOpen by remember { mutableStateOf(false) }
        var viewerOpen by remember { mutableStateOf(false) }
        val popoverAnchor = rememberLiquidGlassOverlayAnchorState()

        DemoAnimatedSection(order = 3) {
            LiquidInsetGroup(
                title = "ActionSheet, ContextMenu, Popover & Lightbox",
                subtitle = "Nuovi overlay espressivi su LiquidGlassOverlayHost e ModalHost.",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LiquidButton(
                            text = "ActionSheet",
                            onClick = { actionSheetOpen = true },
                            variant = LiquidButtonVariant.Primary,
                            size = LiquidButtonSize.Small,
                            backdrop = backdrop,
                        )
                        Box(modifier = Modifier.liquidGlassOverlayAnchor(popoverAnchor)) {
                            LiquidButton(
                                text = "Popover",
                                onClick = { popoverOpen = !popoverOpen },
                                variant = LiquidButtonVariant.Tonal,
                                size = LiquidButtonSize.Small,
                                backdrop = backdrop,
                            )
                            LiquidPopover(
                                expanded = popoverOpen,
                                onDismissRequest = { popoverOpen = false },
                                anchorState = popoverAnchor,
                                backdrop = backdrop,
                            ) {
                                Text("LiquidPopover", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Contenuto libero ancorato in vetro liquido sopra la scena.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        LiquidTooltip(
                            title = "Rifrazione Ottica",
                            description = "Il tooltip esteso supporta testo multi-riga e un'azione contestuale integrata.",
                            expanded = richTooltipOpen,
                            onDismissRequest = { richTooltipOpen = false },
                            actionLabel = "Capito",
                            onActionClick = { toastState.show("RichTooltip confermato") },
                            backdrop = backdrop,
                        ) {
                            LiquidButton(
                                text = "RichTooltip",
                                onClick = { richTooltipOpen = !richTooltipOpen },
                                variant = LiquidButtonVariant.Secondary,
                                size = LiquidButtonSize.Small,
                                backdrop = backdrop,
                            )
                        }
                        LiquidButton(
                            text = "ImageViewer",
                            leadingIcon = { Icon(LiquidIcons.Fullscreen, null, Modifier.size(16.dp)) },
                            onClick = { viewerOpen = true },
                            variant = LiquidButtonVariant.Outlined,
                            size = LiquidButtonSize.Small,
                            backdrop = backdrop,
                        )
                    }

                    LiquidContextMenu(
                        menuContent = { dismiss ->
                            LiquidMenuItem(text = "Fissa in alto", icon = LiquidIcons.PushPin, onClick = { dismiss(); toastState.show("Fissato") })
                            LiquidMenuItem(text = "Archivia", icon = LiquidIcons.Archive, onClick = { dismiss(); toastState.show("Archiviato") })
                            LiquidMenuItem(text = "Elimina", icon = LiquidIcons.Delete, destructive = true, onClick = { dismiss(); toastState.show("Eliminato") })
                        },
                        backdrop = backdrop,
                    ) {
                        LiquidCard(modifier = Modifier.fillMaxWidth(), backdrop = backdrop) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Tieni premuto qui per LiquidContextMenu",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Long-press con feedback aptico, sollevamento elastico e menu ancorato.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        LiquidSheet(
            visible = actionSheetOpen,
            onDismissRequest = { actionSheetOpen = false },
            title = "Azioni documento",
            message = "Scegli un'operazione da eseguire sull'elemento selezionato.",
            cancelLabel = "Annulla",
            actions = listOf(
                LiquidSheetAction("Condividi", LiquidIcons.Share, LiquidSheetActionTone.Primary) { toastState.show("Condiviso") },
                LiquidSheetAction("Archivia", LiquidIcons.Archive) { toastState.show("Archiviato") },
                LiquidSheetAction("Elimina definitivamente", LiquidIcons.Delete, LiquidSheetActionTone.Destructive) { toastState.show("Eliminato") },
            ),
            backdrop = backdrop,
        )

        LiquidImageViewer(
            visible = viewerOpen,
            onDismissRequest = { viewerOpen = false },
            title = "Aurora Lens Preview",
            subtitle = "Pinch o doppio tap per zoomare",
            backdrop = backdrop,
            bottomActions = {
                LiquidIconButton(
                    icon = LiquidIcons.Share,
                    onClick = { toastState.show("Condiviso") },
                    variant = LiquidIconButtonVariant.Ghost,
                    contentColor = Color.White,
                    backdrop = backdrop,
                )
                LiquidIconButton(
                    icon = LiquidIcons.Download,
                    onClick = { toastState.show("Salvato") },
                    variant = LiquidIconButtonVariant.Ghost,
                    contentColor = Color.White,
                    backdrop = backdrop,
                )
            },
        ) {
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .clip(RoundedRectangle(32.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.tertiary,
                                MaterialTheme.colorScheme.secondary,
                            )
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(LiquidIcons.Sparkles, null, tint = Color.White, modifier = Modifier.size(84.dp))
            }
        }
    }

    if (dialogOpen) {
        LiquidDialog(
            onDismissRequest = { dialogOpen = false },
            title = "Conferma operazione",
            backdrop = backdrop,
            confirmButton = {
                LiquidButton(
                    text = "Conferma",
                    onClick = {
                        dialogOpen = false
                        toastState.show("Confermato", icon = LiquidIcons.Check)
                    },
                    size = LiquidButtonSize.Small,
                    backdrop = backdrop,
                )
            },
            dismissButton = {
                LiquidButton(
                    text = "Chiudi",
                    onClick = { dialogOpen = false },
                    variant = LiquidButtonVariant.Outlined,
                    size = LiquidButtonSize.Small,
                    backdrop = backdrop,
                )
            },
        ) {
            Text(
                text = "LiquidDialog sfrutta il backdrop live della scena sottostante con blur e bordi speculari.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (sheetOpen) {
        val detentState = rememberLiquidSheetState(
            initialDetent = LiquidSheetDetent.Half,
            detents = listOf(LiquidSheetDetent.Half, LiquidSheetDetent.Expanded),
        )
        LiquidSheet(
            onDismissRequest = { sheetOpen = false },
            title = "Foglio Multi-Detent",
            subtitle = "Trascina su per espandere o giù per chiudere",
            sheetState = detentState,
            backdrop = backdrop,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Detent attivo: ${if (detentState.currentDetent == LiquidSheetDetent.Expanded) "Expanded (90%)" else "Half (50%)"}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    LiquidButton(
                        text = if (detentState.currentDetent == LiquidSheetDetent.Expanded) "Riduci (50%)" else "Espandi (90%)",
                        onClick = {
                            if (detentState.currentDetent == LiquidSheetDetent.Expanded) detentState.collapse() else detentState.expand()
                        },
                        variant = LiquidButtonVariant.Tonal,
                        backdrop = backdrop,
                        modifier = Modifier.weight(1f),
                    )
                    LiquidButton(
                        text = "Chiudi",
                        onClick = { sheetOpen = false },
                        backdrop = backdrop,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 6. LAB LOADING & PROGRESS
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabFeedbackScreen(
    backdrop: Backdrop,
) {
    var progress by remember { mutableFloatStateOf(0.68f) }

    DemoScreenColumn {
        DemoAnimatedSection(order = 0) {
            LiquidInsetGroup(
                title = "Stili LiquidLoading",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        listOf(
                            LiquidLoadingStyle.Circular,
                            LiquidLoadingStyle.Dots,
                            LiquidLoadingStyle.Pulse,
                        ).forEach { style ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                LiquidLoading(style = style, size = LiquidLoadingSize.Medium)
                                Text(
                                    text = style.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    LiquidDivider()
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Linear", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LiquidLoading(style = LiquidLoadingStyle.Linear, size = LiquidLoadingSize.Medium)
                    }
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Shimmer", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LiquidLoading(
                            style = LiquidLoadingStyle.Shimmer,
                            size = LiquidLoadingSize.Medium,
                            modifier = Modifier.fillMaxWidth().height(16.dp),
                        )
                    }
                    LiquidDivider()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        LiquidLoading(style = LiquidLoadingStyle.Overlay, size = LiquidLoadingSize.Medium)
                        Text("Overlay", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
        }
        }

        DemoAnimatedSection(order = 1) {
            LiquidInsetGroup(
                title = "Indicatori di Avanzamento",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    LiquidProgressIndicator(
                        style = LiquidProgressIndicatorStyle.Linear,
                        progress = progress,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LiquidProgressIndicator(
                                style = LiquidProgressIndicatorStyle.Circular,
                                progress = progress,
                                indicatorSize = 62.dp,
                                strokeWidth = 5.dp,
                            )
                            Text("${(progress * 100f).roundToInt()}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LiquidProgressIndicator(
                                style = LiquidProgressIndicatorStyle.Circular,
                                indicatorSize = 62.dp,
                                strokeWidth = 5.dp,
                            )
                            Text("Indeterminato", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    DemoSliderRow(
                        title = "Avanzamento",
                        valueLabel = "${(progress * 100f).roundToInt()}%",
                        value = progress,
                        onValueChange = { progress = it },
                    )
                }
        }
        }

        DemoAnimatedSection(order = 2) {
            LiquidInsetGroup(
                title = "LiquidSkeleton & StateHost",
                subtitle = "Preset unificati LiquidSkeleton (ProfileHeader, ListItem, BentoGrid, Card) e LiquidStateHost.",
                contentPadding = PaddingValues(16.dp),
            ) {
                var loadState by remember { mutableStateOf(LiquidContentLoadState.Loading) }
                var isRefreshing by remember { mutableStateOf(false) }
                LaunchedEffect(isRefreshing) {
                    if (isRefreshing) {
                        delay(1200)
                        isRefreshing = false
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LiquidChipGroup {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LiquidContentLoadState.entries.forEach { st ->
                                LiquidChip(
                                    label = st.name,
                                    selected = loadState == st,
                                    onClick = { loadState = st },
                                    backdrop = backdrop,
                                )
                            }
                        }
                    }

                    LiquidStateHost(
                        state = loadState,
                        loadingContent = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                LiquidSkeleton(preset = LiquidSkeletonPreset.ProfileHeader, backdrop = backdrop)
                                LiquidSkeleton(preset = LiquidSkeletonPreset.ListItem, showTrailing = true, backdrop = backdrop)
                                LiquidSkeleton(preset = LiquidSkeletonPreset.BentoGrid, columns = 2, tileCount = 2, backdrop = backdrop)
                                LiquidSkeleton(preset = LiquidSkeletonPreset.Card, showMedia = false, lineCount = 2, backdrop = backdrop)
                            }
                        },
                        errorContent = {
                            LiquidStatusCard(
                                title = "Impossibile caricare",
                                description = "Simulazione stato di errore gestito da LiquidStateHost.",
                                statusType = LiquidStatusType.Error,
                                actionLabel = "Riprova",
                                onAction = { loadState = LiquidContentLoadState.Content },
                                backdrop = backdrop,
                            )
                        },
                        emptyContent = {
                            LiquidEmptyState(
                                title = "Nessun elemento",
                                description = "Stato vuoto animato tramite LiquidStateHost.",
                                icon = LiquidIcons.Folder,
                                backdrop = backdrop,
                            )
                        },
                        content = {
                            LiquidPullToRefreshBox(
                                isRefreshing = isRefreshing,
                                onRefresh = { isRefreshing = true },
                                backdrop = backdrop,
                                modifier = Modifier.fillMaxWidth().height(110.dp),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    LiquidCard(modifier = Modifier.fillMaxWidth(), backdrop = backdrop) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("Trascina verso il basso per LiquidPullToRefreshBox", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                            Text(if (isRefreshing) "Aggiornamento in corso..." else "Pronto · Goccia liquida elastica con feedback aptico.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        },
                    )
                }
        }
        }
    }
}

// ---------------------------------------------------------------------------
// 7. LAB LISTE & NAVIGAZIONE
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabListsNavScreen(
    toastState: LiquidToastState,
    backdrop: Backdrop,
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    var currentPage by remember { mutableIntStateOf(2) }
    var accordionExpanded by remember { mutableStateOf(false) }
    var extraVisible by remember { mutableStateOf(false) }
    var footerState by remember { mutableStateOf(LiquidLazyFooterState.Loading) }

    DemoScreenColumn {
        DemoAnimatedSection(order = 0) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LiquidTabBar(
                    selectedIndex = tabIndex,
                    onTabSelected = { tabIndex = it },
                    items = listOf(
                        LiquidNavigationItem("Recenti"),
                        LiquidNavigationItem("Preferiti"),
                        LiquidNavigationItem("Archivio"),
                    ),
                    backdrop = backdrop,
                )
                LiquidBreadcrumbs(
                    items = listOf(
                        LiquidBreadcrumbItem("Home") { toastState.show("Breadcrumb: Home") },
                        LiquidBreadcrumbItem("Catalogo") { toastState.show("Breadcrumb: Catalogo") },
                        LiquidBreadcrumbItem("Liste"),
                    ),
                    backdrop = backdrop,
                )
            }
        }

        DemoAnimatedSection(order = 1) {
            LiquidInsetGroup(
                title = "Paginazione & Accordion",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    LiquidPagination(
                        currentPage = currentPage,
                        totalPages = 5,
                        onPageChange = { currentPage = it },
                        backdrop = backdrop,
                    )
                    LiquidPageIndicator(
                        pageCount = 5,
                        currentPage = currentPage - 1,
                    )
                    LiquidDivider()
                    LiquidExpandableCard(
                        title = "Accordion & Contenuto Espandibile",
                        subtitle = "Tocca per espandere con molla morbida",
                        isExpanded = accordionExpanded,
                        onExpandedChange = { accordionExpanded = it },
                        backdrop = backdrop,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "LiquidExpandableCard coordina rotazione chevron e apertura fluida del corpo.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            LiquidButton(
                                text = if (extraVisible) "Nascondi extra" else "Mostra extra",
                                onClick = { extraVisible = !extraVisible },
                                variant = LiquidButtonVariant.Tonal,
                                size = LiquidButtonSize.Small,
                                backdrop = backdrop,
                            )
                            LiquidExpandableContent(visible = extraVisible) {
                                Text(
                                    text = "Contenuto aggiuntivo montato e smontato in modo pulito.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
        }
        }

        DemoAnimatedSection(order = 2) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LiquidSwipeBox(
                    onDismissLeft = { toastState.show("Archiviato", icon = LiquidIcons.Info) },
                    onDismissRight = { toastState.show("Preferito", icon = LiquidIcons.Star) },
                    backdrop = backdrop,
                ) {
                    LiquidInsetRow(
                        title = "Scorri a destra o sinistra",
                        subtitle = "LiquidSwipeBox con pod adattivi al tema",
                        icon = LiquidIcons.Share,
                        showDivider = false,
                    )
                }

                LiquidInsetGroup(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LiquidAvatar(initials = "LM", presence = LiquidAvatarPresence.Online, backdrop = backdrop)
                            LiquidAvatar(initials = "AN", presence = LiquidAvatarPresence.Busy, backdrop = backdrop)
                            LiquidAvatar(presence = LiquidAvatarPresence.Away, backdrop = backdrop)
                        }
                        LiquidAvatarGroup(
                            avatars = listOf("AL", "MK", "ST", "DV", "RK"),
                            maxDisplay = 3,
                            backdrop = backdrop,
                        )
                    }
                }

                LiquidEmptyState(
                    title = "Tutto aggiornato",
                    description = "Nessun elemento in sospeso in questa vista dimostrativa.",
                    icon = LiquidIcons.Check,
                    actionButtonText = "Verifica di nuovo",
                    onActionClick = { toastState.show("Controllo completato", icon = LiquidIcons.Refresh) },
                    backdrop = backdrop,
                )
            }
        }

        DemoAnimatedSection(order = 3) {
            var railSelected by remember { mutableIntStateOf(0) }
            var railExpanded by remember { mutableStateOf(false) }
            var wizardStep by remember { mutableIntStateOf(1) }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                LiquidInsetGroup(
                    title = "LiquidCarousel",
                    subtitle = "HorizontalPager elastico con scala ottica e LiquidPageIndicator.",
                    contentPadding = PaddingValues(16.dp),
                ) {
                    LiquidCarousel(
                        items = listOf("Crystal Lens", "Aurora Borealis", "Monet Harmonies", "Spring Physics"),
                        style = LiquidCarouselStyle.Centered,
                        itemWidth = 220.dp,
                        backdrop = backdrop,
                    ) { title, idx, _ ->
                        LiquidCard(modifier = Modifier.fillMaxWidth().height(110.dp), backdrop = backdrop) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Slide #${idx + 1}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                LiquidInsetGroup(
                    title = "LiquidSwipeBox (Multi-Azione)",
                    subtitle = "Scorri a destra (Pin) o a sinistra (Archivia / Elimina) con snap.",
                    contentPadding = PaddingValues(16.dp),
                ) {
                    LiquidSwipeBox(
                        startActions = listOf(
                            LiquidSwipeAction(LiquidIcons.PushPin, "Pin", MaterialTheme.colorScheme.primary) { toastState.show("Elemento fissato") },
                        ),
                        endActions = listOf(
                            LiquidSwipeAction(LiquidIcons.Archive, "Archivia", MaterialTheme.colorScheme.tertiary) { toastState.show("Archiviato") },
                            LiquidSwipeAction(LiquidIcons.Delete, "Elimina") { toastState.show("Eliminato") },
                        ),
                        backdrop = backdrop,
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Messaggio interattivo", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Tray multi-azione in vetro con snap elastico.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                LiquidInsetGroup(
                    title = "LiquidNavigationRail & BottomAppBar",
                    subtitle = "Navigazione adattiva tablet/desktop e barra azioni inferiore.",
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LiquidChip(
                            label = if (railExpanded) "Rail Espansa" else "Rail Compatta",
                            selected = railExpanded,
                            onClick = { railExpanded = !railExpanded },
                            backdrop = backdrop,
                        )
                        LiquidNavigationRail(
                            items = listOf(
                                LiquidNavigationItem("Home", icon = LiquidIcons.Home),
                                LiquidNavigationItem("Esplora", icon = LiquidIcons.Search, badge = "3"),
                                LiquidNavigationItem("Opzioni", icon = LiquidIcons.Settings),
                            ),
                            selectedIndex = railSelected,
                            onItemSelected = { railSelected = it },
                            expanded = railExpanded,
                            backdrop = backdrop,
                        )
                        LiquidBottomAppBar(
                            applyNavigationBarsPadding = false,
                            actions = {
                                LiquidIconButton(icon = LiquidIcons.Menu, onClick = { toastState.show("Menu") }, backdrop = backdrop)
                                LiquidIconButton(icon = LiquidIcons.Search, onClick = { toastState.show("Cerca") }, backdrop = backdrop)
                                LiquidIconButton(icon = LiquidIcons.FilterList, onClick = { toastState.show("Filtri") }, backdrop = backdrop)
                            },
                            floatingActionButton = {
                                LiquidFloatingActionButton(
                                    onClick = { toastState.show("Azione rapida") },
                                    fabSize = LiquidFabSize.Small,
                                    backdrop = backdrop,
                                ) { Icon(LiquidIcons.Add, null, Modifier.size(18.dp)) }
                            },
                            backdrop = backdrop,
                        )
                    }
                }

                LiquidInsetGroup(
                    title = "LiquidNavigationDrawer (Modal & Permanent)",
                    subtitle = "Drawer modale con drag-to-close/predictive back e variante permanente tablet.",
                    contentPadding = PaddingValues(16.dp),
                ) {
                    val modalDrawerState = rememberLiquidDrawerState()
                    var drawerSel by remember { mutableIntStateOf(0) }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.fillMaxWidth().height(232.dp)) {
                            LiquidNavigationDrawer(
                                style = LiquidNavigationDrawerStyle.Modal,
                                drawerState = modalDrawerState,
                                drawerWidth = 216.dp,
                                applyWindowInsets = false,
                                backdrop = backdrop,
                                drawerContent = {
                                    LiquidDrawerSectionHeader("Menu modale")
                                    LiquidDrawerItemRow("Panoramica", drawerSel == 0, { drawerSel = 0; modalDrawerState.close() }, icon = LiquidIcons.Home, backdrop = backdrop)
                                    LiquidDrawerItemRow("Preferiti", drawerSel == 1, { drawerSel = 1; modalDrawerState.close() }, icon = LiquidIcons.Favorite, badge = "4", backdrop = backdrop)
                                    LiquidDrawerItemRow("Archivio", drawerSel == 2, { drawerSel = 2; modalDrawerState.close() }, icon = LiquidIcons.Archive, backdrop = backdrop)
                                },
                            ) {
                                LiquidCard(modifier = Modifier.fillMaxWidth(), backdrop = backdrop) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Area contenuto (Modal Drawer)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("Sezione attiva: #${drawerSel + 1}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        LiquidButton(
                                            text = "Apri Modal Drawer",
                                            leadingIcon = { Icon(LiquidIcons.Menu, null, Modifier.size(16.dp)) },
                                            onClick = { modalDrawerState.open() },
                                            variant = LiquidButtonVariant.Tonal,
                                            size = LiquidButtonSize.Small,
                                            backdrop = backdrop,
                                        )
                                    }
                                }
                            }
                        }

                        Box(modifier = Modifier.fillMaxWidth().height(184.dp)) {
                            LiquidNavigationDrawer(
                                style = LiquidNavigationDrawerStyle.Permanent,
                                drawerWidth = 136.dp,
                                backdrop = backdrop,
                                drawerContent = {
                                    LiquidDrawerSectionHeader("Tablet")
                                    LiquidDrawerItemRow("Home", drawerSel == 0, { drawerSel = 0 }, icon = LiquidIcons.Home, backdrop = backdrop)
                                    LiquidDrawerItemRow("Dati", drawerSel == 1, { drawerSel = 1 }, icon = LiquidIcons.Analytics, backdrop = backdrop)
                                },
                            ) {
                                LiquidCard(modifier = Modifier.fillMaxWidth(), backdrop = backdrop) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Permanent Drawer", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("Layout affiancato per tablet e desktop.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                LiquidInsetGroup(
                    title = "LiquidProgressStepper & LiquidTimeline",
                    subtitle = "Wizard multi-step e cronologia eventi con stati semantici.",
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        LiquidProgressStepper(
                            steps = listOf(
                                LiquidProgressStep("Dati"),
                                LiquidProgressStep("Ottica"),
                                LiquidProgressStep("Verifica"),
                                LiquidProgressStep("Pubblica"),
                            ),
                            currentStep = wizardStep,
                            onStepClick = { wizardStep = it },
                            backdrop = backdrop,
                        )
                        LiquidDivider()
                        LiquidTimeline(
                            items = listOf(
                                LiquidTimelineItem("Build SDK completata", "Tutti i moduli KMP compilati", "10:15", LiquidTimelineNodeState.Completed),
                                LiquidTimelineItem("Verifica ottica live", "Rifrazione AGSL & tema scuro", "10:42", LiquidTimelineNodeState.Active),
                                LiquidTimelineItem("Rilascio Maven", "In attesa di conferma finale", "Prossimo", LiquidTimelineNodeState.Pending),
                            ),
                            backdrop = backdrop,
                        )
                    }
                }
            }
        }

        DemoAnimatedSection(order = 4) {
            LiquidInsetGroup(
                title = "LiquidLazyColumn & Footer",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LiquidChipGroup {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                "Nascosto" to LiquidLazyFooterState.Hidden,
                                "Carica" to LiquidLazyFooterState.Loading,
                                "Fine" to LiquidLazyFooterState.End,
                                "Errore" to LiquidLazyFooterState.Error,
                            ).forEach { (label, state) ->
                                LiquidChip(
                                    label = label,
                                    selected = footerState == state,
                                    onClick = { footerState = state },
                                    backdrop = backdrop,
                                )
                            }
                        }
                    }
                    LiquidLazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(count = 3, key = { "lazy-$it" }) { idx ->
                            LiquidCard(modifier = Modifier.fillMaxWidth(), backdrop = backdrop) {
                                Text("Elemento lista #${idx + 1} · Scorri fino al footer", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        item(key = "footer") {
                            LiquidLazyFooter(
                                state = footerState,
                                orientation = LiquidLazyFooterOrientation.Vertical,
                                onRetry = {
                                    footerState = LiquidLazyFooterState.Loading
                                    toastState.show("Ricaricamento avviato", icon = LiquidIcons.Refresh)
                                },
                            )
                        }
                    }
                }
        }
        }
    }
}

// ---------------------------------------------------------------------------
// 8. LAB GRAFICI
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabChartsScreen(
    backdrop: Backdrop,
) {
    var lineDataset by remember { mutableIntStateOf(0) }
    var smoothCurves by remember { mutableStateOf(true) }
    var showGrid by remember { mutableStateOf(true) }
    var showArea by remember { mutableStateOf(true) }
    var barDataset by remember { mutableIntStateOf(0) }
    var roundCap by remember { mutableStateOf(true) }

    val lineSeries = remember(lineDataset, showArea) {
        val main = if (lineDataset == 0) {
            listOf(
                LiquidChartEntry("Gen", 25f),
                LiquidChartEntry("Feb", 27f),
                LiquidChartEntry("Mar", 26f),
                LiquidChartEntry("Apr", 29f),
                LiquidChartEntry("Mag", 28f),
                LiquidChartEntry("Giu", 30f),
            )
        } else {
            listOf(
                LiquidChartEntry("Lun", 62f),
                LiquidChartEntry("Mar", 78f),
                LiquidChartEntry("Mer", 74f),
                LiquidChartEntry("Gio", 91f),
                LiquidChartEntry("Ven", 88f),
                LiquidChartEntry("Sab", 96f),
            )
        }
        val avg = if (lineDataset == 0) {
            listOf(
                LiquidChartEntry("Gen", 25f),
                LiquidChartEntry("Feb", 26.1f),
                LiquidChartEntry("Mar", 26.0f),
                LiquidChartEntry("Apr", 27.0f),
                LiquidChartEntry("Mag", 27.3f),
                LiquidChartEntry("Giu", 27.9f),
            )
        } else {
            listOf(
                LiquidChartEntry("Lun", 62f),
                LiquidChartEntry("Mar", 70f),
                LiquidChartEntry("Mer", 71.3f),
                LiquidChartEntry("Gio", 76.2f),
                LiquidChartEntry("Ven", 78.6f),
                LiquidChartEntry("Sab", 81.5f),
            )
        }
        listOf(
            LiquidLineSeries("Principale", main, lineStyle = LiquidLineStyle.Solid, showArea = showArea, showPoints = true),
            LiquidLineSeries("Media", avg, lineStyle = LiquidLineStyle.Dashed),
        )
    }

    val barEntries = remember(barDataset) {
        if (barDataset == 0) {
            listOf(
                LiquidChartEntry("6 CFU", 8f),
                LiquidChartEntry("9 CFU", 6f),
                LiquidChartEntry("12 CFU", 3f),
                LiquidChartEntry("3 CFU", 4f),
            )
        } else {
            listOf(
                LiquidChartEntry("Q1", 42f),
                LiquidChartEntry("Q2", 58f),
                LiquidChartEntry("Q3", 51f),
                LiquidChartEntry("Q4", 74f),
            )
        }
    }

    val donutEntries = remember {
        listOf(
            LiquidPieEntry("30 / 30L", 9f),
            LiquidPieEntry("27 - 29", 7f),
            LiquidPieEntry("24 - 26", 4f),
            LiquidPieEntry("18 - 23", 2f),
        )
    }

    DemoScreenColumn {
        DemoAnimatedSection(order = 0) {
            LiquidInsetGroup(
                title = "LineChart Multi-Serie",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LiquidChipGroup {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LiquidChip(label = "Carriera", selected = lineDataset == 0, onClick = { lineDataset = 0 }, backdrop = backdrop)
                            LiquidChip(label = "Rendimenti", selected = lineDataset == 1, onClick = { lineDataset = 1 }, backdrop = backdrop)
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LiquidChip(label = "Curve morbide", selected = smoothCurves, onClick = { smoothCurves = !smoothCurves }, backdrop = backdrop)
                        LiquidChip(label = "Griglia", selected = showGrid, onClick = { showGrid = !showGrid }, backdrop = backdrop)
                        LiquidChip(label = "Area", selected = showArea, onClick = { showArea = !showArea }, backdrop = backdrop)
                    }
                    LiquidLineChart(
                        series = lineSeries,
                        showLegend = true,
                        showSelection = true,
                        style = LiquidLineChartStyle(
                            showGridLines = showGrid,
                            showYAxis = showGrid,
                            smoothCurves = smoothCurves,
                            dashedGridLines = true,
                        ),
                    )
                }
        }
        }

        DemoAnimatedSection(order = 1) {
            LiquidInsetGroup(
                title = "BarChart",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LiquidChipGroup {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LiquidChip(label = "CFU", selected = barDataset == 0, onClick = { barDataset = 0 }, backdrop = backdrop)
                            LiquidChip(label = "Trimestri", selected = barDataset == 1, onClick = { barDataset = 1 }, backdrop = backdrop)
                        }
                    }
                    LiquidBarChart(
                        entries = barEntries,
                        valueSuffix = if (barDataset == 0) "esami" else "pt",
                        showSelection = true,
                        style = LiquidBarChartStyle(barWidth = 24.dp, dashedGridLines = true),
                    )
                }
        }
        }

        DemoAnimatedSection(order = 2) {
            var gaugeVal by remember { mutableFloatStateOf(27.5f) }
            LiquidInsetGroup(
                title = "LiquidGauge, Sparkline & Metriche",
                subtitle = "KPI radiali, trend inline e statistiche tabulari tnum.",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    LiquidGauge(
                        value = gaugeVal,
                        valueRange = 18f..30f,
                        valueText = "${((gaugeVal * 10f).roundToInt() / 10f)}",
                        label = "Media / 30",
                    )
                    DemoSliderRow(
                        title = "Valore Gauge",
                        valueLabel = "${((gaugeVal * 10f).roundToInt() / 10f)}",
                        value = gaugeVal,
                        onValueChange = { gaugeVal = it },
                        valueRange = 18f..30f,
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LiquidStat(
                            label = "Rendimento",
                            value = "94.2",
                            style = LiquidStatStyle.Metric,
                            unit = "%",
                            prominent = true,
                            backdrop = backdrop,
                            modifier = Modifier.weight(1f),
                        )
                        LiquidStat(
                            label = "Frame Time",
                            value = "6.8",
                            style = LiquidStatStyle.Metric,
                            unit = "ms",
                            supportingText = "120 FPS stabili",
                            backdrop = backdrop,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    LiquidCard(modifier = Modifier.fillMaxWidth(), backdrop = backdrop) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text("Trend settimanale", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("+18.4% rispetto al mese scorso", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                LiquidSparkline(
                                    values = listOf(14f, 19f, 17f, 24f, 22f, 29f, 34f),
                                )
                            }
                            LiquidDivider()
                            LiquidStat(
                                label = "Picco sessione",
                                value = "34.0",
                                style = LiquidStatStyle.Inline,
                                unit = "k",
                            )
                        }
                    }
                }
            }
        }

        DemoAnimatedSection(order = 3) {
            LiquidInsetGroup(
                title = "DonutChart",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LiquidChip(
                        label = if (roundCap) "Estremità arrotondate" else "Estremità nette",
                        selected = roundCap,
                        onClick = { roundCap = !roundCap },
                        backdrop = backdrop,
                    )
                    LiquidDonutChart(
                        entries = donutEntries,
                        centerLabel = "Totale",
                        centerValue = "22",
                        showLegend = true,
                        style = LiquidDonutChartStyle(
                            strokeWidth = 20.dp,
                            strokeCap = if (roundCap) StrokeCap.Round else StrokeCap.Butt,
                        ),
                    )
                }
        }
        }
    }
}

// ---------------------------------------------------------------------------
// 9. LAB CARD & SUPERFICI
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabSurfacesScreen(
    toastState: LiquidToastState,
    backdrop: Backdrop,
) {
    val colorScheme = MaterialTheme.colorScheme
    var playing by remember { mutableStateOf(false) }
    var selectedCardVariant by remember { mutableStateOf(LiquidCardVariant.Prismatic) }
    var useCustomAccent by remember { mutableStateOf(false) }
    val activeAccent = if (useCustomAccent) colorScheme.tertiary else Color.Unspecified

    DemoScreenColumn {
        DemoAnimatedSection(order = 0) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "VARIANTI LIQUIDCARD (8 STILI)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.75.sp,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )

                LiquidChipGroup(
                    layout = com.anto426.liquidmonet.components.selection.chip.LiquidChipGroupLayout.HorizontalScroll,
                    clipToBounds = false,
                    fullBleed = true,
                ) {
                    LiquidCardVariant.entries.forEach { variant ->
                        LiquidChip(
                            label = variant.name,
                            selected = selectedCardVariant == variant,
                            onClick = { selectedCardVariant = variant },
                            backdrop = backdrop,
                        )
                    }
                }

                LiquidCard(
                    title = "LiquidCard · ${selectedCardVariant.name}",
                    subtitle = when (selectedCardVariant) {
                        LiquidCardVariant.Glass -> "Vetro liquido adattivo standard condiviso con il tema."
                        LiquidCardVariant.Frosted -> "Vetro satinato ad alta leggibilità con blur intenso."
                        LiquidCardVariant.Crystal -> "Cristallo trasparente con rifrazione Snell e dispersione cromatica."
                        LiquidCardVariant.Elevated -> "Superficie sospesa con ombra profonda e rim luminoso."
                        LiquidCardVariant.Tonal -> "Vetro tinto armonizzato col colore accent Monet."
                        LiquidCardVariant.Outlined -> "Contorno nitido su vetro arioso senza ombra esterna."
                        LiquidCardVariant.Filled -> "Superficie piena ad alto contrasto con leggibilità massima."
                        LiquidCardVariant.Prismatic -> "Rifrazione cristallo con riflesso iridescente primary → tertiary."
                    },
                    eyebrow = "CARD STRUTTURATA",
                    icon = LiquidIcons.Sparkles,
                    badge = selectedCardVariant.name,
                    variant = selectedCardVariant,
                    accentColor = activeAccent,
                    onClick = { toastState.show("Variante ${selectedCardVariant.name}", icon = LiquidIcons.Sparkles) },
                    backdrop = backdrop,
                    footerContent = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            LiquidChip(
                                label = if (useCustomAccent) "Accent: Tertiary" else "Accent: Primary",
                                selected = useCustomAccent,
                                onClick = { useCustomAccent = !useCustomAccent },
                                backdrop = backdrop,
                            )
                            LiquidButton(
                                text = "Prossima",
                                onClick = {
                                    val entries = LiquidCardVariant.entries
                                    selectedCardVariant = entries[(entries.indexOf(selectedCardVariant) + 1) % entries.size]
                                },
                                variant = LiquidButtonVariant.Tonal,
                                size = LiquidButtonSize.Small,
                                backdrop = backdrop,
                            )
                        }
                    },
                )

                val variantPairs = remember { LiquidCardVariant.entries.chunked(2) }
                variantPairs.forEach { pair ->
                    LiquidBentoRow(
                        item1 = {
                            val v = pair[0]
                            LiquidCard(
                                title = v.name,
                                subtitle = "Compact · tap",
                                icon = LiquidIcons.Sparkles,
                                variant = v,
                                size = LiquidCardSize.Compact,
                                accentColor = if (v == LiquidCardVariant.Filled) colorScheme.primary else activeAccent,
                                onClick = { selectedCardVariant = v },
                                backdrop = backdrop,
                            )
                        },
                        item2 = {
                            val v = pair[1]
                            LiquidCard(
                                title = v.name,
                                subtitle = "Compact · tap",
                                icon = LiquidIcons.Palette,
                                variant = v,
                                size = LiquidCardSize.Compact,
                                accentColor = if (v == LiquidCardVariant.Filled) colorScheme.primary else activeAccent,
                                onClick = { selectedCardVariant = v },
                                backdrop = backdrop,
                            )
                        },
                    )
                }
            }
        }

        DemoAnimatedSection(order = 1) {
            var heroStyle by remember { mutableStateOf(LiquidHeroShaderStyle.AuroraSilk) }
            var heroLensStyle by remember { mutableStateOf(LiquidHeroLensStyle.Orb) }
            var heroAnimated by remember { mutableStateOf(true) }
            var heroSpeed by remember { mutableFloatStateOf(1.0f) }
            var heroScale by remember { mutableFloatStateOf(1.0f) }
            var heroIntensity by remember { mutableFloatStateOf(1.05f) }
            var heroGlow by remember { mutableFloatStateOf(1.0f) }
            var heroAngle by remember { mutableFloatStateOf(0f) }
            var heroRefraction by remember { mutableFloatStateOf(42f) }
            var heroSeedIdx by remember { mutableIntStateOf(0) }

            val heroSeedChoices = remember(colorScheme.primary) {
                listOf(
                    "Tema" to colorScheme.primary,
                    "Oceano" to Color(0xFF0EA5E9),
                    "Corallo" to Color(0xFFF43F5E),
                    "Smeraldo" to Color(0xFF10B981),
                    "Viola" to Color(0xFF8B5CF6),
                    "Ambra" to Color(0xFFF59E0B),
                )
            }
            val isDarkSurface = colorScheme.surface.luminance() < 0.5f
            val heroPalette = remember(heroSeedIdx, heroSeedChoices, isDarkSurface) {
                generateLiquidHeroCardPalette(
                    seed = heroSeedChoices[heroSeedIdx].second,
                    isDark = isDarkSurface,
                )
            }
            val heroShaderConfig = remember(heroStyle, heroAnimated, heroSpeed, heroScale, heroIntensity, heroGlow, heroAngle) {
                LiquidHeroShaderConfig(
                    style = heroStyle,
                    animated = heroAnimated,
                    speed = heroSpeed,
                    scale = heroScale,
                    intensity = heroIntensity,
                    glowStrength = heroGlow,
                    angleDegrees = heroAngle,
                )
            }
            val heroLensConfig = remember(heroLensStyle, heroRefraction) {
                LiquidHeroLensConfig(
                    style = heroLensStyle,
                    refractionHeight = heroRefraction.dp,
                    refractionAmount = heroRefraction.dp,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "SHADER AGSL & LENTE SNELL (PERSONALIZZABILE)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.75.sp,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )

                LiquidHeroCard(
                    minHeight = 204.dp,
                    flipTrigger = LiquidHeroFlipTrigger.Click,
                    palette = heroPalette,
                    shaderConfig = heroShaderConfig,
                    lensConfig = heroLensConfig,
                    frontContent = {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "AGSL · ${heroStyle.name.uppercase()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                LiquidBadge(text = "Tocca per girare")
                            }
                            Text(
                                text = when (heroStyle) {
                                    LiquidHeroShaderStyle.HorizonDome -> "Orizzonte Diagonale + Cupola"
                                    LiquidHeroShaderStyle.AuroraSilk -> "Seta Aurora Boreale"
                                    LiquidHeroShaderStyle.LiquidMesh -> "Mesh Liquido 4 Nodi"
                                    LiquidHeroShaderStyle.PrismWaves -> "Onde Prismatiche"
                                    LiquidHeroShaderStyle.SolarOrb -> "Eclissi & Corona Solare"
                                    LiquidHeroShaderStyle.VortexFlow -> "Vortice Fluido a Spirale"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                LiquidStat(
                                    label = "Lente",
                                    value = heroLensStyle.name,
                                    style = LiquidStatStyle.Tile,
                                    icon = LiquidIcons.Sparkles,
                                    modifier = Modifier.weight(1f),
                                )
                                LiquidStat(
                                    label = "Motion",
                                    value = if (heroAnimated) "${((heroSpeed * 10f).roundToInt() / 10f)}x" else "Static",
                                    style = LiquidStatStyle.Tile,
                                    icon = LiquidIcons.Refresh,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    },
                    backContent = {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "CONFIGURAZIONE ATTIVA",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Shader ${heroStyle.name} · Scala ${((heroScale * 100f).roundToInt())}% · Intensità ${((heroIntensity * 100f).roundToInt())}% · Angolo ${heroAngle.roundToInt()}° · Lente ${heroLensStyle.name}.",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    },
                )

                LiquidBentoRow(
                    item1 = {
                        LiquidHeroCard(
                            size = LiquidCardSize.Compact,
                            palette = generateLiquidHeroCardPalette(Color(0xFF0EA5E9), isDarkSurface),
                            shaderConfig = LiquidHeroShaderConfig(
                                style = LiquidHeroShaderStyle.LiquidMesh,
                                animated = heroAnimated,
                                speed = 0.8f,
                            ),
                            lensConfig = LiquidHeroLensConfig(style = LiquidHeroLensStyle.Orb),
                            onClick = { heroStyle = LiquidHeroShaderStyle.LiquidMesh },
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text("COMPACT AGSL", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Text("LiquidMesh", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Lente auto-scalata", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    },
                    item2 = {
                        LiquidHeroCard(
                            size = LiquidCardSize.Compact,
                            palette = generateLiquidHeroCardPalette(Color(0xFFF43F5E), isDarkSurface),
                            shaderConfig = LiquidHeroShaderConfig(
                                style = LiquidHeroShaderStyle.SolarOrb,
                                animated = heroAnimated,
                                speed = 0.8f,
                            ),
                            lensConfig = LiquidHeroLensConfig(style = LiquidHeroLensStyle.PrismBar),
                            onClick = { heroStyle = LiquidHeroShaderStyle.SolarOrb },
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text("COMPACT AGSL", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                Text("SolarOrb", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("PrismBar compatto", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    },
                )

                LiquidInsetGroup(
                    title = "Personalizza Shader AGSL",
                    subtitle = "6 design procedurali, lente ottica, seed colore e parametri GPU live.",
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Design Shader", style = MaterialTheme.typography.labelMedium, color = colorScheme.onSurfaceVariant)
                        LiquidChipGroup(
                            layout = LiquidChipGroupLayout.HorizontalScroll,
                            clipToBounds = true,
                            fullBleed = false,
                        ) {
                            LiquidHeroShaderStyle.entries.forEach { st ->
                                LiquidChip(
                                    label = st.name,
                                    selected = heroStyle == st,
                                    compact = true,
                                    onClick = { heroStyle = st },
                                    backdrop = backdrop,
                                )
                            }
                        }

                        Text("Lente Ottica Snell", style = MaterialTheme.typography.labelMedium, color = colorScheme.onSurfaceVariant)
                        LiquidChipGroup(
                            layout = LiquidChipGroupLayout.HorizontalScroll,
                            clipToBounds = true,
                            fullBleed = false,
                        ) {
                            LiquidHeroLensStyle.entries.forEach { ls ->
                                LiquidChip(
                                    label = ls.name,
                                    selected = heroLensStyle == ls,
                                    compact = true,
                                    onClick = { heroLensStyle = ls },
                                    backdrop = backdrop,
                                )
                            }
                        }

                        Text("Palette Seed", style = MaterialTheme.typography.labelMedium, color = colorScheme.onSurfaceVariant)
                        LiquidChipGroup(
                            layout = LiquidChipGroupLayout.HorizontalScroll,
                            clipToBounds = true,
                            fullBleed = false,
                        ) {
                            heroSeedChoices.forEachIndexed { idx, (name, seedCol) ->
                                LiquidChip(
                                    label = name,
                                    selected = heroSeedIdx == idx,
                                    tint = seedCol,
                                    compact = true,
                                    onClick = { heroSeedIdx = idx },
                                    backdrop = backdrop,
                                )
                            }
                        }

                        LiquidDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Animazione Shader Live", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("Aggiornamento GPU in draw-phase a zero ricomposizioni", style = MaterialTheme.typography.labelSmall, color = colorScheme.onSurfaceVariant)
                            }
                            LiquidSwitch(
                                checked = heroAnimated,
                                onCheckedChange = { heroAnimated = it },
                                backdrop = backdrop,
                            )
                        }

                        if (heroAnimated) {
                            LiquidSlider(
                                title = "Velocità",
                                valueLabel = "${((heroSpeed * 10f).roundToInt() / 10f)}x",
                                value = heroSpeed,
                                onValueChange = { heroSpeed = it },
                                valueRange = 0.2f..2.5f,
                                backdrop = backdrop,
                            )
                        }

                        LiquidSlider(
                            title = "Scala Pattern",
                            valueLabel = "${(heroScale * 100f).roundToInt()}%",
                            value = heroScale,
                            onValueChange = { heroScale = it },
                            valueRange = 0.5f..2.0f,
                            backdrop = backdrop,
                        )
                        LiquidSlider(
                            title = "Intensità Pigmenti",
                            valueLabel = "${(heroIntensity * 100f).roundToInt()}%",
                            value = heroIntensity,
                            onValueChange = { heroIntensity = it },
                            valueRange = 0.4f..1.5f,
                            backdrop = backdrop,
                        )
                        LiquidSlider(
                            title = "Bagliore & Creste",
                            valueLabel = "${(heroGlow * 100f).roundToInt()}%",
                            value = heroGlow,
                            onValueChange = { heroGlow = it },
                            valueRange = 0f..1.5f,
                            backdrop = backdrop,
                        )
                        LiquidSlider(
                            title = "Rotazione",
                            valueLabel = "${heroAngle.roundToInt()}°",
                            value = heroAngle,
                            onValueChange = { heroAngle = it },
                            valueRange = -180f..180f,
                            backdrop = backdrop,
                        )
                        if (heroLensStyle != LiquidHeroLensStyle.None) {
                            LiquidSlider(
                                title = "Rifrazione Lente",
                                valueLabel = "${heroRefraction.roundToInt()} dp",
                                value = heroRefraction,
                                onValueChange = { heroRefraction = it },
                                valueRange = 8f..72f,
                                backdrop = backdrop,
                            )
                        }
                    }
                }
            }
        }

        DemoAnimatedSection(order = 1) {
            LiquidBentoRow(
                item1 = {
                    LiquidBentoTile(
                        title = "Bento Metrica",
                        subtitle = "Con valore numerico",
                        icon = LiquidIcons.Analytics,
                        iconTint = colorScheme.primary,
                        headlineValue = "98.4%",
                        badgeLabel = "SDK",
                        onClick = { toastState.show("LiquidBentoTile", icon = LiquidIcons.Analytics) },
                    )
                },
                item2 = {
                    LiquidBentoTile(
                        title = "Bento Azione",
                        subtitle = "Badge contatore",
                        icon = LiquidIcons.Notifications,
                        iconTint = colorScheme.tertiary,
                        badgeCount = 3,
                        onClick = { toastState.show("LiquidBentoTile con badge", icon = LiquidIcons.Notifications) },
                    )
                },
            )
        }

        DemoAnimatedSection(order = 2) {
            LiquidInsetGroup(
                title = "LiquidInsetGroup & LiquidInsetRow",
                subtitle = "Contenitore Apple Inset Grouped nativo dell'SDK.",
            ) {
                LiquidInsetRow(
                    title = "Riga interattiva",
                    subtitle = "Con icona squircle, chevron e divisore",
                    icon = LiquidIcons.Sparkles,
                    onClick = { toastState.show("LiquidInsetRow", icon = LiquidIcons.Sparkles) },
                )
                LiquidInsetRow(
                    title = "Riga con badge",
                    subtitle = "Trailing slot personalizzabile",
                    icon = LiquidIcons.Palette,
                    iconTint = colorScheme.tertiary,
                    showDivider = false,
                    showTrailingChevron = true,
                    trailingContent = { LiquidBadge(text = "Nuovo") },
                    onClick = { toastState.show("LiquidInsetRow badge", icon = LiquidIcons.Palette) },
                )
            }
        }

        DemoAnimatedSection(order = 3) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LiquidStatusCard(
                    title = "Motore Ottico Attivo",
                    description = "Rifrazione Snell e dispersione cromatica armonizzate col tema.",
                    statusType = LiquidStatusType.Success,
                    actionLabel = "Dettagli",
                    onAction = { toastState.show("Stato Success", icon = LiquidIcons.Check) },
                    backdrop = backdrop,
                )
                LiquidStatusCard(
                    title = "Modalità Risparmio Energetico",
                    description = "L'SDK scala automaticamente il budget ottico sotto carico.",
                    statusType = LiquidStatusType.Warning,
                    backdrop = backdrop,
                )
                LiquidStatusCard(
                    title = "Sincronizzazione Offline",
                    description = "Connessione assente: i dati locali restano accessibili.",
                    statusType = LiquidStatusType.Error,
                    backdrop = backdrop,
                )
            }
        }

        DemoAnimatedSection(order = 4) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidInsetGroup {
                    LiquidInsetRow(
                        title = "LiquidInsetRow",
                        subtitle = "Voce unificata con icona e feedback tattile in vetro",
                        icon = LiquidIcons.Settings,
                        showDivider = false,
                        onClick = { toastState.show("Preferenza selezionata", icon = LiquidIcons.Settings) },
                    )
                }
                LiquidMediaController(
                    title = "Crystal Horizon",
                    artist = "Liquid Monet Demo",
                    isPlaying = playing,
                    progress = 0.54f,
                    currentTime = "1:58",
                    totalTime = "3:40",
                    onPlayPauseClick = { playing = !playing },
                    onPreviousClick = { toastState.show("Traccia precedente") },
                    onNextClick = { toastState.show("Traccia successiva") },
                    backdrop = backdrop,
                )

                LiquidInsetGroup(
                    title = "Nuove LiquidIcons (+24 icone vettoriali)",
                    subtitle = "Set ampliato per azioni, media, filtri, biometria e file.",
                    contentPadding = PaddingValues(16.dp),
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        listOf(
                            LiquidIcons.Download, LiquidIcons.Upload, LiquidIcons.Fingerprint,
                            LiquidIcons.FilterList, LiquidIcons.Sort, LiquidIcons.PushPin,
                            LiquidIcons.Archive, LiquidIcons.ZoomIn, LiquidIcons.ZoomOut,
                            LiquidIcons.Fullscreen, LiquidIcons.VolumeUp, LiquidIcons.DateRange,
                            LiquidIcons.Contrast, LiquidIcons.Tune, LiquidIcons.Menu,
                            LiquidIcons.Bookmark, LiquidIcons.Favorite, LiquidIcons.Link,
                            LiquidIcons.Image, LiquidIcons.Folder,
                        ).forEach { vec ->
                            Icon(
                                imageVector = vec,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.liquidIconContainer(containerSize = 38.dp),
                            )
                        }
                    }
                }
                LiquidInsetGroup(
                    title = "LiquidAvatarGroup (Rich) & PersistentSheet",
                    subtitle = "Stack avatar con anello di separazione, presenze e sheet persistente.",
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        LiquidAvatarGroup(
                            items = listOf(
                                LiquidAvatarItem("AM", presence = LiquidAvatarPresence.Online),
                                LiquidAvatarItem("LM", presence = LiquidAvatarPresence.Away, containerColor = colorScheme.tertiaryContainer),
                                LiquidAvatarItem("UI", presence = LiquidAvatarPresence.Busy, containerColor = colorScheme.secondaryContainer),
                                LiquidAvatarItem("DS"),
                                LiquidAvatarItem("KP"),
                                LiquidAvatarItem("GL"),
                            ),
                            maxVisible = 4,
                            onOverflowClick = { toastState.show("Altri 2 membri nel team") },
                            backdrop = backdrop,
                        )
                        Box(modifier = Modifier.fillMaxWidth().height(224.dp)) {
                            LiquidSheet(
                                onDismissRequest = {},
                                mode = LiquidSheetMode.Persistent,
                                title = "LiquidSheet (Persistent)",
                                subtitle = "Non-modale · trascina la maniglia per cambiare detent",
                                peekHeight = 152.dp,
                                backdrop = backdrop,
                            ) {
                                Text(
                                    text = "Resta ancorato sopra il contenuto senza bloccare i tocchi sullo sfondo.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 10. LAB MOTION & TRANSIZIONI
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabMotionScreen(
    settings: DemoSettingsState,
    toastState: LiquidToastState,
    backdrop: Backdrop,
) {
    var labTransition by remember { mutableStateOf(settings.screenTransition) }
    var labPage by remember { mutableIntStateOf(0) }
    var labForward by remember { mutableStateOf(true) }
    var previewEntrance by remember { mutableStateOf(settings.sectionEntrance) }
    var entranceReplay by remember { mutableIntStateOf(0) }

    DemoScreenColumn {
        DemoAnimatedSection(order = 0) {
            LiquidInsetGroup(
                title = "Transizioni Schermata (LiquidSwitcherTransition)",
                subtitle = "Seleziona un preset, scorri o usa i pulsanti, poi applicalo globalmente.",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    LiquidChipGroup {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LiquidSwitcherTransition.entries.forEach { preset ->
                                LiquidChip(
                                    label = preset.displayName(),
                                    selected = labTransition == preset,
                                    onClick = { labTransition = preset },
                                    backdrop = backdrop,
                                )
                            }
                        }
                    }

                    Text(
                        text = labTransition.description(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    LiquidAnimatedSwitcher(
                        targetState = labPage,
                        transition = labTransition,
                        isForward = { _, _ -> labForward },
                        onSwipeForward = {
                            labForward = true
                            labPage = (labPage + 1) % 4
                        },
                        onSwipeBackward = {
                            labForward = false
                            labPage = (labPage + 3) % 4
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 112.dp),
                        label = "motionLabPreview",
                    ) { page ->
                        val (icon, title, desc) = when (page) {
                            0 -> Triple(LiquidIcons.Home, "Vista Panoramica", "Parallasse fluida e z-order corretto.")
                            1 -> Triple(LiquidIcons.Analytics, "Vista Statistiche", "Testo nitido anche durante la transizione.")
                            2 -> Triple(LiquidIcons.Palette, "Vista Monet", "Curve Emphasized calibrate senza overshoot.")
                            else -> Triple(LiquidIcons.Settings, "Vista Sistema", "Scorri a destra o sinistra per cambiare pagina.")
                        }
                        LiquidCard(modifier = Modifier.fillMaxWidth(), backdrop = backdrop) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.liquidIconContainer(
                                        containerSize = 42.dp,
                                        iconSize = 20.dp,
                                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                        shape = RoundedRectangle(13.dp),
                                    ),
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                LiquidBadge(text = "${page + 1}/4")
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        LiquidButton(
                            text = "Indietro",
                            onClick = {
                                labForward = false
                                labPage = (labPage + 3) % 4
                            },
                            variant = LiquidButtonVariant.Outlined,
                            size = LiquidButtonSize.Small,
                            backdrop = backdrop,
                            modifier = Modifier.weight(1f),
                        )
                        LiquidButton(
                            text = "Avanti",
                            onClick = {
                                labForward = true
                                labPage = (labPage + 1) % 4
                            },
                            variant = LiquidButtonVariant.Primary,
                            size = LiquidButtonSize.Small,
                            backdrop = backdrop,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    LiquidButton(
                        text = if (settings.screenTransition == labTransition) {
                            "Già attiva su tutta l'app"
                        } else {
                            "Applica \"${labTransition.displayName()}\" all'app"
                        },
                        enabled = settings.screenTransition != labTransition,
                        onClick = {
                            settings.screenTransition = labTransition
                            toastState.show("Transizione applicata", labTransition.displayName(), LiquidIcons.Check)
                        },
                        variant = LiquidButtonVariant.Tonal,
                        backdrop = backdrop,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
        }
        }

        DemoAnimatedSection(order = 1) {
            LiquidInsetGroup(
                title = "Ingressi Sezione (LiquidScreenEntrance)",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    LiquidChipGroup {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LiquidScreenEntranceAnimation.entries.forEach { anim ->
                                LiquidChip(
                                    label = anim.displayName(),
                                    selected = previewEntrance == anim,
                                    onClick = {
                                        previewEntrance = anim
                                        settings.sectionEntrance = anim
                                        entranceReplay++
                                    },
                                    backdrop = backdrop,
                                )
                            }
                        }
                    }

                    key(previewEntrance, entranceReplay) {
                        LiquidScreenEntrance(animation = previewEntrance) {
                            LiquidCard(modifier = Modifier.fillMaxWidth(), backdrop = backdrop) {
                                Text(
                                    text = "Anteprima ingresso: ${previewEntrance.displayName()}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    LiquidButton(
                        text = "Riproduci ingresso sezioni",
                        leadingIcon = { Icon(LiquidIcons.PlayArrow, null, Modifier.size(16.dp)) },
                        onClick = {
                            entranceReplay++
                            settings.replaySections()
                        },
                        variant = LiquidButtonVariant.Tonal,
                        size = LiquidButtonSize.Small,
                        backdrop = backdrop,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
        }
        }

        DemoAnimatedSection(order = 2) {
            var hostTab by remember { mutableIntStateOf(0) }
            LiquidInsetGroup(
                title = "LiquidTabContentHost",
                subtitle = "Cambio tab micro-glide con soppressione automatica delle doppie animazioni.",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LiquidChipGroup {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Ottica", "Fisica", "Token").forEachIndexed { idx, label ->
                                LiquidChip(label = label, selected = hostTab == idx, onClick = { hostTab = idx }, backdrop = backdrop)
                            }
                        }
                    }
                    LiquidTabContentHost(targetState = hostTab) { active ->
                        LiquidCard(modifier = Modifier.fillMaxWidth(), backdrop = backdrop) {
                            Text(
                                text = when (active) {
                                    0 -> "Tab 1 · Pipeline Snell & Dispersione Cromatica"
                                    1 -> "Tab 2 · Molle adattive con supporto reduceMotion"
                                    else -> "Tab 3 · Armonia dinamica Material Monet"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}
