package com.anto426.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.savedstate.compose.serialization.serializers.MutableStateSerializer
import androidx.savedstate.serialization.SavedStateConfiguration
import com.anto426.liquidmonet.icons.LiquidIcons
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Immutable
data class DemoRoutePresentation(
    val title: String,
    val subtitle: String,
    val statusBadge: String? = null,
)

enum class DemoTopTab(
    val index: Int,
    val label: String,
    val icon: ImageVector,
    val route: DemoRoute,
) {
    Home(0, "Home", LiquidIcons.Home, DemoRoute.Home),
    Catalog(1, "Catalogo", LiquidIcons.MenuBook, DemoRoute.Catalog),
    Studio(2, "Studio", LiquidIcons.Sparkles, DemoRoute.Studio),
    Settings(3, "Opzioni", LiquidIcons.Settings, DemoRoute.Settings),
}

val demoTopLevelRoutes: List<DemoRoute> = DemoTopTab.entries.map { it.route }

@Serializable
sealed interface DemoRoute : NavKey {
    val isTopLevel: Boolean get() = false

    @Serializable
    data object Home : DemoRoute {
        override val isTopLevel = true
    }

    @Serializable
    data object Catalog : DemoRoute {
        override val isTopLevel = true
    }

    @Serializable
    data object Studio : DemoRoute {
        override val isTopLevel = true
    }

    @Serializable
    data object Settings : DemoRoute {
        override val isTopLevel = true
    }

    @Serializable
    data object ColorLab : DemoRoute

    @Serializable
    data object BackgroundLab : DemoRoute

    @Serializable
    data object LabButtons : DemoRoute

    @Serializable
    data object LabInputs : DemoRoute

    @Serializable
    data object LabSelection : DemoRoute

    @Serializable
    data object LabPickers : DemoRoute

    @Serializable
    data object LabOverlays : DemoRoute

    @Serializable
    data object LabFeedback : DemoRoute

    @Serializable
    data object LabListsNav : DemoRoute

    @Serializable
    data object LabCharts : DemoRoute

    @Serializable
    data object LabSurfaces : DemoRoute

    @Serializable
    data object LabMotion : DemoRoute
}

internal val DemoNavigationSavedStateConfiguration =
    SavedStateConfiguration {
        serializersModule =
            SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(DemoRoute.Home::class, DemoRoute.Home.serializer())
                    subclass(DemoRoute.Catalog::class, DemoRoute.Catalog.serializer())
                    subclass(DemoRoute.Studio::class, DemoRoute.Studio.serializer())
                    subclass(DemoRoute.Settings::class, DemoRoute.Settings.serializer())
                    subclass(DemoRoute.ColorLab::class, DemoRoute.ColorLab.serializer())
                    subclass(DemoRoute.BackgroundLab::class, DemoRoute.BackgroundLab.serializer())
                    subclass(DemoRoute.LabButtons::class, DemoRoute.LabButtons.serializer())
                    subclass(DemoRoute.LabInputs::class, DemoRoute.LabInputs.serializer())
                    subclass(DemoRoute.LabSelection::class, DemoRoute.LabSelection.serializer())
                    subclass(DemoRoute.LabPickers::class, DemoRoute.LabPickers.serializer())
                    subclass(DemoRoute.LabOverlays::class, DemoRoute.LabOverlays.serializer())
                    subclass(DemoRoute.LabFeedback::class, DemoRoute.LabFeedback.serializer())
                    subclass(DemoRoute.LabListsNav::class, DemoRoute.LabListsNav.serializer())
                    subclass(DemoRoute.LabCharts::class, DemoRoute.LabCharts.serializer())
                    subclass(DemoRoute.LabSurfaces::class, DemoRoute.LabSurfaces.serializer())
                    subclass(DemoRoute.LabMotion::class, DemoRoute.LabMotion.serializer())
                }
            }
    }

fun DemoRoute.topLevelParent(): DemoRoute = when (this) {
    DemoRoute.Home -> DemoRoute.Home
    DemoRoute.Catalog,
    DemoRoute.LabButtons,
    DemoRoute.LabInputs,
    DemoRoute.LabSelection,
    DemoRoute.LabPickers,
    DemoRoute.LabOverlays,
    DemoRoute.LabFeedback,
    DemoRoute.LabListsNav,
    DemoRoute.LabCharts,
    DemoRoute.LabSurfaces,
    DemoRoute.LabMotion,
    -> DemoRoute.Catalog
    DemoRoute.Studio -> DemoRoute.Studio
    DemoRoute.Settings,
    DemoRoute.ColorLab,
    DemoRoute.BackgroundLab,
    -> DemoRoute.Settings
}

fun DemoRoute.presentation(): DemoRoutePresentation = when (this) {
    DemoRoute.Home -> DemoRoutePresentation(
        title = "Liquid Monet",
        subtitle = "Design system in vetro liquido",
        statusBadge = "3.0",
    )
    DemoRoute.Catalog -> DemoRoutePresentation(
        title = "Catalogo",
        subtitle = "Componenti organizzati per famiglia",
    )
    DemoRoute.Studio -> DemoRoutePresentation(
        title = "Studio Ottico",
        subtitle = "Playground live di rifrazione, blur e luce",
    )
    DemoRoute.Settings -> DemoRoutePresentation(
        title = "Impostazioni",
        subtitle = "Tema Monet, qualità vetro e animazioni",
    )
    DemoRoute.ColorLab -> DemoRoutePresentation(
        title = "Color Lab",
        subtitle = "Spettro HSV, canali e armonia Monet",
    )
    DemoRoute.BackgroundLab -> DemoRoutePresentation(
        title = "Sfondo Dinamico",
        subtitle = "Effetti procedurali, velocità e vignettatura",
    )
    DemoRoute.LabButtons -> DemoRoutePresentation(
        title = "Pulsanti & Azioni",
        subtitle = "Varianti, icone, FAB, toolbar e banner",
    )
    DemoRoute.LabInputs -> DemoRoutePresentation(
        title = "Input & Form",
        subtitle = "Campi testo, OTP, PIN, tag e ricerca",
    )
    DemoRoute.LabSelection -> DemoRoutePresentation(
        title = "Selettori & Chip",
        subtitle = "Chip fluidi ad acqua, slider, switch e select",
    )
    DemoRoute.LabPickers -> DemoRoutePresentation(
        title = "Picker",
        subtitle = "Calendario, orologio e selettore palette",
    )
    DemoRoute.LabOverlays -> DemoRoutePresentation(
        title = "Overlay & Modali",
        subtitle = "Dialog, sheet, menu, tooltip, snackbar e toast",
    )
    DemoRoute.LabFeedback -> DemoRoutePresentation(
        title = "Loading & Progress",
        subtitle = "Indicatori fluidi, avanzamento e shimmer",
    )
    DemoRoute.LabListsNav -> DemoRoutePresentation(
        title = "Liste & Navigazione",
        subtitle = "Tab, breadcrumb, swipe, accordion e lazy footer",
    )
    DemoRoute.LabCharts -> DemoRoutePresentation(
        title = "Grafici",
        subtitle = "Linee multi-serie, barre e anello donut",
    )
    DemoRoute.LabSurfaces -> DemoRoutePresentation(
        title = "Card & Superfici",
        subtitle = "Card ottiche, stati, preferenze e media player",
    )
    DemoRoute.LabMotion -> DemoRoutePresentation(
        title = "Motion & Transizioni",
        subtitle = "Preset di transizione e ingressi di sezione",
    )
}

/**
 * Navigation 3 multi-stack transition direction policy, mirrored directly from UniApp's
 * `AppScreenTransitions`.
 */
internal object DemoScreenTransitions {
    const val RouteMetadataKey = "com.anto426.app.route"

    fun isForward(from: Scene<NavKey>, to: Scene<NavKey>, isPop: Boolean): Boolean =
        isForward(from.route(), to.route(), isPop)

    private fun Scene<NavKey>.route(): DemoRoute? =
        entries.lastOrNull()?.metadata?.get(RouteMetadataKey) as? DemoRoute

    fun isForward(from: DemoRoute?, to: DemoRoute?, isPop: Boolean): Boolean {
        val fromIndex = demoTopLevelRoutes.indexOf(from)
        val toIndex = demoTopLevelRoutes.indexOf(to)
        return if (fromIndex >= 0 && toIndex >= 0 && fromIndex != toIndex) {
            toIndex > fromIndex
        } else {
            !isPop
        }
    }
}

/**
 * Navigation 3 multiple-stack state matching UniApp's `AppNavigationState`.
 *
 * Each top-level tab owns its own `NavBackStack<NavKey>`. [stacksInUse] exposes Home followed by
 * the selected tab's stack ("exit through Home"), giving predictive Back a real previous
 * destination to preview.
 */
@Stable
internal class DemoNavigationState(
    val topLevelBackStacks: Map<DemoRoute, NavBackStack<NavKey>>,
    internal val activeRootState: MutableState<DemoRoute>,
    val navigator: DemoNavigator,
) {
    val activeRoot: DemoRoute
        get() = activeRootState.value

    val allBackStacks: List<NavBackStack<NavKey>>
        get() = demoTopLevelRoutes.map(topLevelBackStacks::getValue)

    val stacksInUse: List<NavBackStack<NavKey>>
        get() =
            if (activeRoot == DemoRoute.Home) {
                listOf(topLevelBackStacks.getValue(DemoRoute.Home))
            } else {
                listOf(
                    topLevelBackStacks.getValue(DemoRoute.Home),
                    topLevelBackStacks.getValue(activeRoot),
                )
            }
}

/**
 * Decorates every retained stack independently, as required by Navigation 3 for multiple stacks.
 * Only the active flow (plus Home for exit-through-Home) is exposed to `NavDisplay`.
 */
@Composable
internal fun DemoNavigationState.rememberDecoratedEntries(
    entryProvider: (NavKey) -> NavEntry<NavKey>,
): List<NavEntry<NavKey>> {
    val decoratedEntries =
        allBackStacks.associateWith { stack ->
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators =
                    listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                    ),
                entryProvider = entryProvider,
            )
        }

    return stacksInUse.flatMap { stack -> decoratedEntries.getValue(stack) }
}

/** Single mutator of all Navigation 3 back stacks, mirrored directly from UniApp's `AppNavigator`. */
@Stable
class DemoNavigator internal constructor(
    private val topLevelBackStacks: Map<DemoRoute, NavBackStack<NavKey>>,
    private val activeRootState: MutableState<DemoRoute>,
    private val scrollToTopTickState: MutableIntState,
) {
    val activeRoot: DemoRoute
        get() = activeRootState.value

    val activeTab: DemoTopTab
        get() = DemoTopTab.entries.firstOrNull { it.route == activeRoot } ?: DemoTopTab.Home

    private val activeBackStack: NavBackStack<NavKey>
        get() = topLevelBackStacks.getValue(activeRoot)

    val currentRoute: DemoRoute
        get() = activeBackStack.lastOrNull() as? DemoRoute ?: activeRoot

    val currentTopLevelRoute: DemoRoute
        get() = activeRoot

    /** Up arrow is hierarchical and shown only inside a tab's drill-in stack. */
    val canNavigateUp: Boolean
        get() = activeBackStack.size > 1

    /** System Back pops the active tab stack, or exits secondary tabs through Home. */
    val canGoBack: Boolean
        get() = canNavigateUp || activeRoot != DemoRoute.Home

    val scrollToTopTick: Int
        get() = scrollToTopTickState.intValue

    fun navigate(requested: DemoRoute) {
        if (currentRoute == requested) return
        if (requested.isTopLevel) {
            selectTopLevel(requested)
            return
        }
        Snapshot.withMutableSnapshot {
            if (activeBackStack.lastOrNull() != requested) {
                activeBackStack.add(requested)
            }
        }
    }

    fun selectTopLevel(requested: DemoRoute) {
        require(requested.isTopLevel) { "Only top-level routes can be selected by the navigation bar" }
        if (requested == activeRoot) {
            if (activeBackStack.size > 1) {
                Snapshot.withMutableSnapshot {
                    resetStack(activeBackStack, requested)
                }
            } else {
                scrollToTopTickState.intValue++
            }
            return
        }

        Snapshot.withMutableSnapshot {
            activeRootState.value = requested
        }
    }

    fun goBack(): Boolean {
        val stack = activeBackStack
        if (stack.size > 1) {
            stack.removeAt(stack.lastIndex)
            return true
        }
        if (activeRoot != DemoRoute.Home) {
            activeRootState.value = DemoRoute.Home
            return true
        }
        return false
    }

    private fun resetStack(
        stack: NavBackStack<NavKey>,
        root: DemoRoute,
    ) {
        stack.clear()
        stack.add(root)
    }
}

@Composable
internal fun rememberDemoNavigationState(): DemoNavigationState {
    val topLevelBackStacks =
        demoTopLevelRoutes.associateWith { route ->
            rememberNavBackStack(
                DemoNavigationSavedStateConfiguration,
                route,
            )
        }
    val activeRootState =
        rememberSerializable(
            serializer = MutableStateSerializer(DemoRoute.serializer()),
        ) {
            mutableStateOf<DemoRoute>(DemoRoute.Home)
        }
    val scrollToTopTickState = remember { mutableIntStateOf(0) }
    val navigator =
        remember(topLevelBackStacks, activeRootState, scrollToTopTickState) {
            DemoNavigator(
                topLevelBackStacks = topLevelBackStacks,
                activeRootState = activeRootState,
                scrollToTopTickState = scrollToTopTickState,
            )
        }
    return remember(topLevelBackStacks, activeRootState, navigator) {
        DemoNavigationState(
            topLevelBackStacks = topLevelBackStacks,
            activeRootState = activeRootState,
            navigator = navigator,
        )
    }
}
