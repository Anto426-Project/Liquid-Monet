package com.anto426.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import androidx.compose.animation.core.animate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import com.anto426.app.demo.DemoSettingsState
import com.anto426.app.demo.DemoThemeMode
import com.anto426.app.demo.demoCatalogEntries
import com.anto426.app.demo.displayName
import com.anto426.app.demo.rememberDemoSettingsState
import com.anto426.app.navigation.DemoRoute
import com.anto426.app.navigation.DemoScreenTransitions
import com.anto426.app.navigation.DemoTopTab
import com.anto426.app.navigation.demoTopLevelRoutes
import com.anto426.app.navigation.presentation
import com.anto426.app.navigation.rememberDecoratedEntries
import com.anto426.app.navigation.rememberDemoNavigationState
import com.anto426.app.navigation.topLevelParent
import com.anto426.app.screens.DemoSectionMotion
import com.anto426.app.screens.LocalDemoSectionMotion
import com.anto426.app.ui.components.DemoScreenColumn
import com.anto426.app.ui.components.LocalDemoScreenPadding
import com.anto426.app.ui.components.LocalDemoScrollToTopTick
import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetGroup
import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetRow
import com.anto426.app.ui.screens.BackgroundLabScreen
import com.anto426.app.ui.screens.CatalogScreen
import com.anto426.app.ui.screens.ColorLabScreen
import com.anto426.app.ui.screens.HomeScreen
import com.anto426.app.ui.screens.LabButtonsScreen
import com.anto426.app.ui.screens.LabChartsScreen
import com.anto426.app.ui.screens.LabFeedbackScreen
import com.anto426.app.ui.screens.LabInputsScreen
import com.anto426.app.ui.screens.LabListsNavScreen
import com.anto426.app.ui.screens.LabMotionScreen
import com.anto426.app.ui.screens.LabOverlaysScreen
import com.anto426.app.ui.screens.LabPickersScreen
import com.anto426.app.ui.screens.LabSelectionScreen
import com.anto426.app.ui.screens.LabSurfacesScreen
import com.anto426.app.ui.screens.QuickSettingsSheet
import com.anto426.app.ui.screens.SettingsScreen
import com.anto426.app.ui.screens.StudioScreen
import com.anto426.liquidmonet.components.buttons.floatingactionbutton.LiquidFloatingActionButton
import com.anto426.liquidmonet.components.display.emptystate.LiquidEmptyState
import com.anto426.liquidmonet.components.feedback.toast.LiquidToastHost
import com.anto426.liquidmonet.components.feedback.toast.rememberLiquidToastState
import com.anto426.liquidmonet.components.feedback.toast.state.LiquidToastState
import com.anto426.liquidmonet.components.layout.animatedswitcher.rememberLiquidNavigationTransitions
import com.anto426.liquidmonet.glass.runtime.LocalLiquidGlassPerformance
import com.anto426.liquidmonet.motion.LiquidMotion
import com.anto426.liquidmonet.components.navigation.navigationbar.LiquidNavigationBar
import com.anto426.liquidmonet.components.navigation.navigationbar.LiquidNavigationItem
import com.anto426.liquidmonet.components.navigation.topbar.LiquidTopBar
import com.anto426.liquidmonet.components.navigation.topbar.LiquidTopBarAction
import com.anto426.liquidmonet.glass.LiquidBackground
import com.anto426.liquidmonet.glass.LiquidGlassScene
import com.anto426.liquidmonet.glass.runtime.LiquidGlassQualityTier
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.theme.LiquidMonetTheme
import com.anto426.liquidmonet.theme.LocalLiquidDarkTheme
import com.anto426.liquidmonet.theme.LocalLiquidThemeTransitionController
import androidx.compose.ui.platform.LocalWindowInfo

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings = rememberDemoSettingsState()
            val navigationState = rememberDemoNavigationState()
            val navigator = navigationState.navigator
            val systemDark = isSystemInDarkTheme()
            val requestedDark = settings.resolveDarkTheme(systemDark)

            LiquidMonetTheme(
                darkTheme = requestedDark,
                useMonetEngine = settings.useSystemDynamicColor,
                customMonetSeed = settings.activeMonetSeed,
                liquidIntensity = settings.liquidIntensity,
                maximumGlassQuality = settings.glassQuality,
                reduceMotion = settings.reduceMotion,
                legibility = settings.legibility,
            ) {
                val isDark = LocalLiquidDarkTheme.current
                DisposableEffect(isDark) {
                    enableEdgeToEdge(
                        statusBarStyle = if (isDark) {
                            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT,
                            )
                        },
                        navigationBarStyle = if (isDark) {
                            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT,
                            )
                        },
                    )
                    onDispose {}
                }
                val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
                val toastState = rememberLiquidToastState()

                var isSearchOpen by remember { mutableStateOf(false) }
                var searchQuery by remember { mutableStateOf("") }
                var isQuickSettingsOpen by remember { mutableStateOf(false) }
                var isNavBarVisible by remember { mutableStateOf(true) }
                var topBarHeight by remember { mutableStateOf(136.dp) }

                val route = navigator.currentRoute
                val routePresentation = route.presentation()
                val showBottomBar = !isSearchOpen

                // Close search overlay via NavigationEvent predictive back; NavDisplay handles stack & predictive Back.
                val searchBackState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
                NavigationBackHandler(
                    state = searchBackState,
                    isBackEnabled = isSearchOpen,
                    onBackCompleted = {
                        isSearchOpen = false
                        searchQuery = ""
                    },
                )

                val performance = LocalLiquidGlassPerformance.current
                LaunchedEffect(route) {
                    scrollBehavior.state.contentOffset = 0f
                    isNavBarVisible = true
                    if (isSearchOpen) {
                        isSearchOpen = false
                        searchQuery = ""
                    }
                    val startOffset = scrollBehavior.state.heightOffset
                    if (startOffset != 0f) {
                        animate(
                            initialValue = startOffset,
                            targetValue = 0f,
                            animationSpec = LiquidMotion.screenSpring(performance),
                        ) { value, _ ->
                            scrollBehavior.state.heightOffset = value
                        }
                    }
                }

                LaunchedEffect(settings.autoHideNavBar) {
                    if (!settings.autoHideNavBar) isNavBarVisible = true
                }

                val autoHideState = rememberUpdatedState(settings.autoHideNavBar)
                val navBarScrollConnection = remember {
                    object : NestedScrollConnection {
                        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                            if (!autoHideState.value) return Offset.Zero
                            when {
                                available.y < -2f -> isNavBarVisible = false
                                available.y > 2f -> isNavBarVisible = true
                            }
                            return Offset.Zero
                        }
                    }
                }

                val sectionMotion = remember(settings.sectionEntrance, settings.sectionReplayCounter) {
                    DemoSectionMotion(
                        animation = settings.sectionEntrance,
                        onAnimationSelected = { settings.sectionEntrance = it },
                        replay = settings.sectionReplayCounter,
                        onReplay = settings::replaySections,
                    )
                }

                val navItems = remember(settings.showNavBarLabels) {
                    DemoTopTab.entries.map { tab ->
                        LiquidNavigationItem(
                            label = if (settings.showNavBarLabels) tab.label else "",
                            icon = tab.icon,
                        )
                    }
                }

                val navigateTo: (DemoRoute) -> Unit = { destination ->
                    isSearchOpen = false
                    searchQuery = ""
                    isNavBarVisible = true
                    navigator.navigate(destination)
                }

                val goBack: () -> Unit = { navigator.goBack() }

                CompositionLocalProvider(
                    LocalDemoSectionMotion provides sectionMotion,
                    LocalDemoScrollToTopTick provides navigator.scrollToTopTick,
                ) {
                    LiquidGlassScene(
                        modifier = Modifier.fillMaxSize(),
                        scrollBehavior = scrollBehavior,
                        background = {
                            LiquidBackground(
                                effect = settings.backgroundEffect,
                                isDark = isDark,
                                monetSeed = if (settings.useSystemDynamicColor) null else settings.activeMonetSeed,
                                speedFactor = settings.backgroundSpeed,
                                intensity = settings.backgroundIntensity,
                                showVignette = settings.showVignette,
                            )
                        },
                        topBar = { contentBackdrop ->
                            LiquidTopBar(
                                title = routePresentation.title,
                                subtitle = routePresentation.subtitle,
                                statusBadge = routePresentation.statusBadge,
                                showNavigationIcon = navigator.canNavigateUp,
                                onNavigationClick = goBack,
                                backdrop = contentBackdrop,
                                scrollBehavior = scrollBehavior,
                                isSearchActive = isSearchOpen,
                                searchQuery = searchQuery,
                                onQueryChange = { searchQuery = it },
                                onSearchActiveChange = { active ->
                                    isSearchOpen = active
                                    if (!active) searchQuery = ""
                                },
                                searchPlaceholder = "Cerca componenti, Studio, Color Lab...",
                                onHeightChanged = { topBarHeight = it },
                                actionItems = demoTopBarActions(
                                    route = route,
                                    isDark = isDark,
                                    isSearchOpen = isSearchOpen,
                                    settings = settings,
                                    toastState = toastState,
                                    onToggleSearch = {
                                        isSearchOpen = !isSearchOpen
                                        if (!isSearchOpen) searchQuery = ""
                                    },
                                    onNavigate = navigateTo,
                                ),
                            )
                        },
                        bottomBar = { contentBackdrop ->
                            if (showBottomBar) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth(),
                                ) {
                                    val selectedRoot =
                                        navigator.currentTopLevelRoute
                                            .takeIf { it in demoTopLevelRoutes }
                                            ?: route.topLevelParent()
                                    val selectedIndex = demoTopLevelRoutes.indexOf(selectedRoot).coerceAtLeast(0)
                                    LiquidNavigationBar(
                                        selectedIndex = selectedIndex,
                                        onItemSelected = { index ->
                                            navigator.selectTopLevel(demoTopLevelRoutes[index])
                                        },
                                        items = navItems,
                                        visible = !settings.autoHideNavBar || isNavBarVisible,
                                        backdrop = contentBackdrop,
                                    )
                                }
                            }
                        },
                        overlay = { contentBackdrop ->
                            if (settings.showFab && showBottomBar) {
                                LiquidFloatingActionButton(
                                    onClick = { isQuickSettingsOpen = true },
                                    visible = !settings.autoHideNavBar || isNavBarVisible,
                                    backdrop = contentBackdrop,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .navigationBarsPadding()
                                        .padding(end = 18.dp, bottom = 92.dp),
                                ) {
                                    Icon(
                                        imageVector = LiquidIcons.Palette,
                                        contentDescription = "Controlli rapidi",
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }

                            LiquidToastHost(
                                state = toastState,
                                backdrop = contentBackdrop,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 86.dp),
                            )

                            if (isQuickSettingsOpen) {
                                QuickSettingsSheet(
                                    settings = settings,
                                    onDismiss = { isQuickSettingsOpen = false },
                                    onOpenStudio = { navigateTo(DemoRoute.Studio) },
                                    onOpenColorLab = { navigateTo(DemoRoute.ColorLab) },
                                    backdrop = contentBackdrop,
                                )
                            }
                        },
                    ) { backdrop ->
                        Scaffold(
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(scrollBehavior.nestedScrollConnection)
                                .nestedScroll(navBarScrollConnection),
                            containerColor = Color.Transparent,
                            topBar = {
                                Spacer(Modifier.height(topBarHeight))
                            },
                        ) { innerPadding ->
                            val screenPadding = PaddingValues(
                                top = innerPadding.calculateTopPadding() + 12.dp,
                                bottom = if (showBottomBar) 88.dp else innerPadding.calculateBottomPadding() + 16.dp,
                            )
                            CompositionLocalProvider(LocalDemoScreenPadding provides screenPadding) {
                                val showingSearch = isSearchOpen && searchQuery.isNotBlank()
                                if (showingSearch) {
                                    val normalized = searchQuery.trim().lowercase()
                                    val matches = remember(normalized) {
                                        demoCatalogEntries.filter { entry ->
                                            entry.title.lowercase().contains(normalized) ||
                                                entry.description.lowercase().contains(normalized) ||
                                                entry.keywords.lowercase().contains(normalized)
                                        }
                                    }
                                    DemoScreenColumn {
                                        if (matches.isEmpty()) {
                                            LiquidEmptyState(
                                                title = "Nessun risultato",
                                                description = "Prova con \"chip\", \"studio\", \"color\", \"grafici\", \"dialog\" o \"motion\".",
                                                icon = LiquidIcons.Search,
                                                actionButtonText = "Cancella ricerca",
                                                onActionClick = { searchQuery = "" },
                                                backdrop = backdrop,
                                            )
                                        } else {
                                            LiquidInsetGroup(
                                                title = "Risultati (${matches.size})",
                                            ) {
                                                matches.forEachIndexed { idx, entry ->
                                                    LiquidInsetRow(
                                                        title = entry.title,
                                                        subtitle = "${entry.category} · ${entry.description}",
                                                        icon = entry.icon,
                                                        iconTint = MaterialTheme.colorScheme.primary,
                                                        showDivider = idx < matches.lastIndex,
                                                        onClick = { navigateTo(entry.route) },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    val currentRouteContent = rememberUpdatedState<@Composable (DemoRoute) -> Unit> { entryRoute ->
                                        when (entryRoute) {
                                            DemoRoute.Home -> HomeScreen(
                                                settings = settings,
                                                isDark = isDark,
                                                toastState = toastState,
                                                backdrop = backdrop,
                                                onNavigate = navigateTo,
                                            )
                                            DemoRoute.Catalog -> CatalogScreen(
                                                onNavigate = navigateTo,
                                            )
                                            DemoRoute.Studio -> StudioScreen(
                                                settings = settings,
                                                toastState = toastState,
                                                backdrop = backdrop,
                                                onNavigate = navigateTo,
                                            )
                                            DemoRoute.Settings -> SettingsScreen(
                                                settings = settings,
                                                toastState = toastState,
                                                backdrop = backdrop,
                                                onNavigate = navigateTo,
                                            )
                                            DemoRoute.ColorLab -> ColorLabScreen(
                                                settings = settings,
                                                toastState = toastState,
                                                backdrop = backdrop,
                                            )
                                            DemoRoute.BackgroundLab -> BackgroundLabScreen(
                                                settings = settings,
                                                backdrop = backdrop,
                                            )
                                            DemoRoute.LabButtons -> LabButtonsScreen(
                                                toastState = toastState,
                                                backdrop = backdrop,
                                            )
                                            DemoRoute.LabInputs -> LabInputsScreen(
                                                toastState = toastState,
                                                backdrop = backdrop,
                                            )
                                            DemoRoute.LabSelection -> LabSelectionScreen(
                                                backdrop = backdrop,
                                            )
                                            DemoRoute.LabPickers -> LabPickersScreen(
                                                settings = settings,
                                                toastState = toastState,
                                                backdrop = backdrop,
                                                onNavigate = navigateTo,
                                            )
                                            DemoRoute.LabOverlays -> LabOverlaysScreen(
                                                toastState = toastState,
                                                backdrop = backdrop,
                                            )
                                            DemoRoute.LabFeedback -> LabFeedbackScreen(
                                                backdrop = backdrop,
                                            )
                                            DemoRoute.LabListsNav -> LabListsNavScreen(
                                                toastState = toastState,
                                                backdrop = backdrop,
                                            )
                                            DemoRoute.LabCharts -> LabChartsScreen(
                                                backdrop = backdrop,
                                            )
                                            DemoRoute.LabSurfaces -> LabSurfacesScreen(
                                                toastState = toastState,
                                                backdrop = backdrop,
                                            )
                                            DemoRoute.LabMotion -> LabMotionScreen(
                                                settings = settings,
                                                toastState = toastState,
                                                backdrop = backdrop,
                                            )
                                        }
                                    }

                                    val entries = navigationState.rememberDecoratedEntries { key ->
                                        val entryRoute = key as DemoRoute
                                        NavEntry(
                                            key = key,
                                            metadata = mapOf(DemoScreenTransitions.RouteMetadataKey to entryRoute),
                                        ) {
                                            Box(Modifier.fillMaxSize().graphicsLayer(clip = false)) {
                                                currentRouteContent.value(entryRoute)
                                            }
                                        }
                                    }

                                    val navTransitions = rememberLiquidNavigationTransitions<Scene<NavKey>>(
                                        transition = settings.screenTransition,
                                        isForward = { from, to, isPop ->
                                            DemoScreenTransitions.isForward(from, to, isPop = isPop)
                                        },
                                    )

                                    NavDisplay(
                                        modifier = Modifier.fillMaxSize(),
                                        entries = entries,
                                        onBack = goBack,
                                        transitionSpec = navTransitions.transitionSpec,
                                        popTransitionSpec = navTransitions.popTransitionSpec,
                                        predictivePopTransitionSpec = navTransitions.predictivePopTransitionSpec,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Contextual TopBar actions per route, modeled after UniApp's `AppNavigationTopBar.kt`. */
@Composable
private fun demoTopBarActions(
    route: DemoRoute,
    isDark: Boolean,
    isSearchOpen: Boolean,
    settings: DemoSettingsState,
    toastState: LiquidToastState,
    onToggleSearch: () -> Unit,
    onNavigate: (DemoRoute) -> Unit,
): List<LiquidTopBarAction> {
    val contextual = when (route) {
        DemoRoute.Studio -> listOf(
            LiquidTopBarAction(
                icon = LiquidIcons.Refresh,
                label = "Ripristina lente",
                onClick = {
                    settings.applyCardPreset("Predefinito")
                    toastState.show("Ottica ripristinata", icon = LiquidIcons.Refresh)
                },
            ),
        )
        DemoRoute.LabMotion -> listOf(
            LiquidTopBarAction(
                icon = LiquidIcons.PlayArrow,
                label = "Riproduci ingressi",
                onClick = {
                    settings.replaySections()
                    toastState.show("Ingressi riprodotti", settings.sectionEntrance.displayName(), LiquidIcons.PlayArrow)
                },
            ),
        )
        else -> listOf(
            LiquidTopBarAction(
                icon = if (isSearchOpen) LiquidIcons.Close else LiquidIcons.Search,
                label = if (isSearchOpen) "Chiudi ricerca" else "Cerca",
                onClick = onToggleSearch,
            ),
        )
    }

    val themeController = LocalLiquidThemeTransitionController.current
    val containerSize = LocalWindowInfo.current.containerSize
    val overflow = LiquidTopBarAction(
        icon = LiquidIcons.MoreVert,
        label = "Azioni rapide",
        subItems = listOf(
            LiquidTopBarAction(
                icon = if (isDark) LiquidIcons.LightMode else LiquidIcons.DarkMode,
                label = if (isDark) "Tema Chiaro" else "Tema Scuro",
                onClick = {
                    themeController?.setOrigin(
                        Offset(
                            x = containerSize.width * 0.88f,
                            y = containerSize.height * 0.08f,
                        )
                    )
                    settings.themeMode = if (isDark) DemoThemeMode.Light else DemoThemeMode.Dark
                },
            ),
            LiquidTopBarAction(
                icon = LiquidIcons.Sparkles,
                label = "Qualità vetro (${settings.glassQuality.displayName()})",
                onClick = {
                    val tiers = listOf(
                        LiquidGlassQualityTier.MINIMAL,
                        LiquidGlassQualityTier.BALANCED,
                        LiquidGlassQualityTier.HIGH,
                        LiquidGlassQualityTier.ULTRA,
                    )
                    val next = tiers[(tiers.indexOf(settings.glassQuality) + 1) % tiers.size]
                    settings.glassQuality = next
                    toastState.show("Qualità vetro", next.displayName(), LiquidIcons.Sparkles)
                },
            ),
            LiquidTopBarAction(
                icon = LiquidIcons.Palette,
                label = "Color Lab",
                onClick = { onNavigate(DemoRoute.ColorLab) },
            ),
            LiquidTopBarAction(
                icon = LiquidIcons.PlayArrow,
                label = "Riproduci ingressi",
                onClick = {
                    settings.replaySections()
                    toastState.show("Ingressi riprodotti", settings.sectionEntrance.displayName(), LiquidIcons.PlayArrow)
                },
            ),
        ),
    )

    return contextual + overflow
}
