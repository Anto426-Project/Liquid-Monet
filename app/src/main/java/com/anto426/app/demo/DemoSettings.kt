package com.anto426.app.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.withContext
import com.anto426.app.navigation.DemoRoute
import com.anto426.liquidmonet.components.layout.animatedswitcher.LiquidSwitcherTransition
import com.anto426.liquidmonet.components.layout.screenentrance.LiquidScreenEntranceAnimation
import com.anto426.liquidmonet.components.pickers.paletteselector.LiquidPaletteOption
import com.anto426.liquidmonet.glass.LiquidBackgroundEffect
import com.anto426.liquidmonet.glass.LiquidGlassAppearance
import com.anto426.liquidmonet.glass.LiquidGlassAppearanceDefaults
import com.anto426.liquidmonet.glass.LiquidGlassLegibility
import com.anto426.liquidmonet.glass.LiquidGlassOpticalBudget
import com.anto426.liquidmonet.glass.runtime.LiquidGlassQualityTier
import com.anto426.liquidmonet.icons.LiquidIcons
import com.anto426.liquidmonet.theme.monet.LiquidMonetPresets
import com.anto426.liquidmonet.theme.monet.LiquidMonetSeed
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow

enum class DemoHighlightMode(val label: String) {
    Plain("Plain"),
    Directional("Direzionale"),
    Ambient("Ambient"),
    Off("Off"),
}

enum class DemoThemeMode(val label: String, val description: String) {
    System("Sistema", "Segue il tema del dispositivo"),
    Light("Chiaro", "Cristallo luminoso perlato"),
    Dark("Scuro", "Superficie scura ad alto contrasto"),
}

@Immutable
data class DemoPalettePreset(
    val name: String,
    val swatch: Color,
    val seed: LiquidMonetSeed,
)

@Immutable
data class DemoCatalogEntry(
    val title: String,
    val description: String,
    val category: String,
    val route: DemoRoute,
    val icon: ImageVector,
    val keywords: String,
)

val demoPalettes: List<DemoPalettePreset> = listOf(
    DemoPalettePreset("Zaffiro", Color(0xFF0061A4), LiquidMonetPresets.Sapphire),
    DemoPalettePreset("Smeraldo", Color(0xFF006C4C), LiquidMonetPresets.Emerald),
    DemoPalettePreset("Tramonto", Color(0xFFB86B00), LiquidMonetPresets.Sunset),
    DemoPalettePreset("Viola", Color(0xFF6B4EA2), LiquidMonetPresets.Violet),
    DemoPalettePreset("Rubino", Color(0xFFD81B60), LiquidMonetSeed.fromColor(Color(0xFFD81B60))),
    DemoPalettePreset("Ciano", Color(0xFF00838F), LiquidMonetSeed.fromColor(Color(0xFF00838F))),
    DemoPalettePreset("Indaco", Color(0xFF3949AB), LiquidMonetSeed.fromColor(Color(0xFF3949AB))),
    DemoPalettePreset("Corallo", Color(0xFFE64A19), LiquidMonetSeed.fromColor(Color(0xFFE64A19))),
)

val demoPaletteOptions: List<LiquidPaletteOption> =
    demoPalettes.map { LiquidPaletteOption(name = it.name, color = it.swatch) }

@Stable
class DemoSettingsState {
    var themeMode by mutableStateOf(DemoThemeMode.Light)
    var useSystemDynamicColor by mutableStateOf(true)
    var selectedPaletteIndex by mutableIntStateOf(0)
    var customSeedColor by mutableStateOf<Color?>(null)

    var glassQuality by mutableStateOf<LiquidGlassQualityTier?>(LiquidGlassQualityTier.ULTRA)
    var liquidIntensity by mutableFloatStateOf(0.85f)
    var legibility by mutableStateOf(LiquidGlassLegibility.Standard)

    var cardCustomAppearanceEnabled by mutableStateOf(true)
    var cardPresetName by mutableStateOf<String?>("Personalizzato")
    var cardCornerRadiusDp by mutableFloatStateOf(26f)
    var cardBlurRadiusDp by mutableFloatStateOf(8f)
    var cardRefractionHeightDp by mutableFloatStateOf(18f)
    var cardRefractionAmountDp by mutableFloatStateOf(36f)
    var cardChromaticAberration by mutableFloatStateOf(0.45f)
    var cardSaturation by mutableFloatStateOf(1.45f)
    var cardBrightness by mutableFloatStateOf(0f)
    var cardContrast by mutableFloatStateOf(1f)
    var cardDepthEffect by mutableStateOf(true)
    var cardInnerShadowEnabled by mutableStateOf(true)
    var cardHighlightMode by mutableStateOf(DemoHighlightMode.Directional)
    var cardHighlightAngle by mutableFloatStateOf(45f)
    var cardOpticalBudget by mutableStateOf(LiquidGlassOpticalBudget.Auto)

    var backgroundEffect by mutableStateOf(LiquidBackgroundEffect.Aurora)
    var backgroundIntensity by mutableFloatStateOf(0.95f)
    var backgroundSpeed by mutableFloatStateOf(1.0f)
    var showVignette by mutableStateOf(true)

    var screenTransition by mutableStateOf(LiquidSwitcherTransition.SlideHorizontal)
    var sectionEntrance by mutableStateOf(LiquidScreenEntranceAnimation.None)
    var sectionReplayCounter by mutableIntStateOf(0)
    var reduceMotion by mutableStateOf(false)

    var autoHideNavBar by mutableStateOf(true)
    var showNavBarLabels by mutableStateOf(true)
    var showFab by mutableStateOf(true)

    val activePalette: DemoPalettePreset
        get() = demoPalettes[selectedPaletteIndex.coerceIn(demoPalettes.indices)]

    val activeSeedColor: Color
        get() = customSeedColor ?: activePalette.swatch

    val activeMonetSeed: LiquidMonetSeed
        get() = customSeedColor?.let(LiquidMonetSeed::fromColor) ?: activePalette.seed

    val activePaletteDisplayName: String
        get() = when {
            useSystemDynamicColor -> "Monet Sistema"
            customSeedColor != null -> "Color Lab"
            else -> activePalette.name
        }

    fun selectPresetPalette(index: Int) {
        selectedPaletteIndex = index.coerceIn(demoPalettes.indices)
        customSeedColor = null
        useSystemDynamicColor = false
    }

    fun selectCustomColor(color: Color) {
        customSeedColor = color
        useSystemDynamicColor = false
    }

    fun resolveDarkTheme(systemDark: Boolean): Boolean =
        when (themeMode) {
            DemoThemeMode.System -> systemDark
            DemoThemeMode.Light -> false
            DemoThemeMode.Dark -> true
        }

    fun replaySections() {
        sectionReplayCounter++
    }

    fun resolveCardAppearance(): LiquidGlassAppearance {
        if (!cardCustomAppearanceEnabled) return LiquidGlassAppearance.Default
        val highlight =
            when (cardHighlightMode) {
                DemoHighlightMode.Plain -> Highlight.Plain
                DemoHighlightMode.Directional ->
                    Highlight(style = HighlightStyle.Default(angle = cardHighlightAngle, falloff = 1.2f))
                DemoHighlightMode.Ambient -> Highlight.Ambient
                DemoHighlightMode.Off -> LiquidGlassAppearanceDefaults.NoHighlight
            }
        return LiquidGlassAppearance(
            blurRadius = cardBlurRadiusDp.dp,
            refractionHeight = cardRefractionHeightDp.dp,
            refractionAmount = cardRefractionAmountDp.dp,
            depthEffect = cardDepthEffect,
            chromaticAberration = cardChromaticAberration,
            brightness = cardBrightness,
            contrast = cardContrast,
            saturation = cardSaturation,
            highlight = highlight,
            innerShadow =
                if (cardInnerShadowEnabled) {
                    InnerShadow(radius = 6.dp, alpha = 0.22f)
                } else {
                    LiquidGlassAppearanceDefaults.NoInnerShadow
                },
            opticalBudget = cardOpticalBudget,
        )
    }

    fun applyCardPreset(name: String) {
        cardPresetName = name
        cardCustomAppearanceEnabled = name != "Predefinito"
        when (name) {
            "Predefinito" -> {
                cardCornerRadiusDp = 24f
                cardBlurRadiusDp = 8f
                cardRefractionHeightDp = 16f
                cardRefractionAmountDp = 32f
                cardChromaticAberration = 0.35f
                cardSaturation = 1.35f
                cardBrightness = 0f
                cardContrast = 1f
                cardDepthEffect = true
                cardInnerShadowEnabled = true
                cardHighlightMode = DemoHighlightMode.Directional
                cardHighlightAngle = 45f
                cardOpticalBudget = LiquidGlassOpticalBudget.Auto
            }
            "Cristallo" -> {
                cardCornerRadiusDp = 28f
                cardBlurRadiusDp = 4f
                cardRefractionHeightDp = 22f
                cardRefractionAmountDp = 44f
                cardChromaticAberration = 0.85f
                cardSaturation = 1.65f
                cardBrightness = 0.04f
                cardContrast = 1.06f
                cardDepthEffect = true
                cardInnerShadowEnabled = true
                cardHighlightMode = DemoHighlightMode.Directional
                cardHighlightAngle = 45f
                cardOpticalBudget = LiquidGlassOpticalBudget.Unrestricted
            }
            "Satinato" -> {
                cardCornerRadiusDp = 24f
                cardBlurRadiusDp = 18f
                cardRefractionHeightDp = 10f
                cardRefractionAmountDp = 18f
                cardChromaticAberration = 0f
                cardSaturation = 1.25f
                cardBrightness = 0.06f
                cardContrast = 1f
                cardDepthEffect = false
                cardInnerShadowEnabled = false
                cardHighlightMode = DemoHighlightMode.Ambient
                cardOpticalBudget = LiquidGlassOpticalBudget.StrictDeviceBudget
            }
            "Lente Pura" -> {
                cardCornerRadiusDp = 34f
                cardBlurRadiusDp = 0f
                cardRefractionHeightDp = 28f
                cardRefractionAmountDp = 56f
                cardChromaticAberration = 1f
                cardSaturation = 1.55f
                cardBrightness = 0f
                cardContrast = 1.08f
                cardDepthEffect = true
                cardInnerShadowEnabled = true
                cardHighlightMode = DemoHighlightMode.Directional
                cardHighlightAngle = 35f
                cardOpticalBudget = LiquidGlassOpticalBudget.Unrestricted
            }
        }
    }

    fun resetDefaults() {
        themeMode = DemoThemeMode.Light
        useSystemDynamicColor = true
        selectedPaletteIndex = 0
        customSeedColor = null
        glassQuality = LiquidGlassQualityTier.ULTRA
        liquidIntensity = 0.85f
        legibility = LiquidGlassLegibility.Standard
        applyCardPreset("Predefinito")
        cardCustomAppearanceEnabled = true
        cardPresetName = "Personalizzato"
        cardCornerRadiusDp = 26f
        cardRefractionHeightDp = 18f
        cardRefractionAmountDp = 36f
        cardChromaticAberration = 0.45f
        cardSaturation = 1.45f
        backgroundEffect = LiquidBackgroundEffect.Aurora
        backgroundIntensity = 0.95f
        backgroundSpeed = 1.0f
        showVignette = true
        screenTransition = LiquidSwitcherTransition.SlideHorizontal
        sectionEntrance = LiquidScreenEntranceAnimation.None
        reduceMotion = false
        autoHideNavBar = true
        showNavBarLabels = true
        showFab = true
        replaySections()
    }
}

@Composable
fun rememberDemoSettingsState(): DemoSettingsState {
    val appContext = LocalContext.current.applicationContext
    val state = remember(appContext) {
        DemoSettingsState().apply {
            DemoSettingsStorage.load(appContext)?.let(::restoreFromSnapshot)
        }
    }
    var lastSavedSnapshot by remember(appContext) { mutableStateOf(state.toSnapshot()) }

    LaunchedEffect(state, appContext) {
        snapshotFlow { state.toSnapshot() }
            .distinctUntilChanged()
            .drop(1)
            .conflate()
            .collect { snapshot ->
                withContext(Dispatchers.IO) {
                    DemoSettingsStorage.save(appContext, snapshot)
                }
                lastSavedSnapshot = snapshot
            }
    }

    DisposableEffect(state, appContext) {
        onDispose {
            val latest = state.toSnapshot()
            if (latest != lastSavedSnapshot) {
                DemoSettingsStorage.save(appContext, latest)
                lastSavedSnapshot = latest
            }
        }
    }

    return state
}

fun LiquidGlassQualityTier?.displayName(): String = when (this) {
    null -> "Auto"
    LiquidGlassQualityTier.MINIMAL -> "Minima"
    LiquidGlassQualityTier.BALANCED -> "Bilanciata"
    LiquidGlassQualityTier.HIGH -> "Alta"
    LiquidGlassQualityTier.ULTRA -> "Ultra"
}

fun LiquidGlassQualityTier?.description(): String = when (this) {
    null -> "Rilevamento automatico basato su SDK e hardware del dispositivo."
    LiquidGlassQualityTier.MINIMAL -> "Superfici leggere senza blur e rifrazione, massime prestazioni."
    LiquidGlassQualityTier.BALANCED -> "Sfocatura morbida ottimizzata, ideale per uso continuo."
    LiquidGlassQualityTier.HIGH -> "Rifrazione ottica Snell con dispersione cromatica bilanciata."
    LiquidGlassQualityTier.ULTRA -> "Massima fedeltà AGSL: blur, rifrazione 3D, caustiche e cromatica."
}

fun LiquidGlassLegibility.displayName(): String = when (this) {
    LiquidGlassLegibility.Standard -> "Standard"
    LiquidGlassLegibility.Adaptive -> "Adattivo"
    LiquidGlassLegibility.Frosted -> "Satinato"
}

fun LiquidGlassLegibility.description(): String = when (this) {
    LiquidGlassLegibility.Standard -> "Trasparenza cristallina bilanciata su qualsiasi sfondo."
    LiquidGlassLegibility.Adaptive -> "Bilancia dinamicamente leggibilità e trasparenza in base al contrasto."
    LiquidGlassLegibility.Frosted -> "Aumenta la satinatura per la massima leggibilità del testo."
}

fun LiquidGlassOpticalBudget.displayName(): String = when (this) {
    LiquidGlassOpticalBudget.Auto -> "Auto"
    LiquidGlassOpticalBudget.StrictDeviceBudget -> "Budget Rigido"
    LiquidGlassOpticalBudget.Unrestricted -> "Senza Limiti"
}

fun LiquidBackgroundEffect.displayName(): String = when (this) {
    LiquidBackgroundEffect.Aurora -> "Aurora"
    LiquidBackgroundEffect.OrbitalPulse -> "Orbital"
    LiquidBackgroundEffect.MeshGlow -> "Mesh Glow"
    LiquidBackgroundEffect.RadiantBeam -> "Radiant"
}

fun LiquidSwitcherTransition.displayName(): String = when (this) {
    LiquidSwitcherTransition.DirectionalHorizontal -> "Scorrimento X"
    LiquidSwitcherTransition.DirectionalVertical -> "Scorrimento Y"
    LiquidSwitcherTransition.LiquidMorph -> "Liquid Morph"
    LiquidSwitcherTransition.SlideHorizontal -> "Slide Pagina X"
    LiquidSwitcherTransition.SlideVertical -> "Slide Pagina Y"
    LiquidSwitcherTransition.SharedAxisDepth -> "Profondità Z"
    LiquidSwitcherTransition.FadeThrough -> "Fade Through"
    LiquidSwitcherTransition.Crossfade -> "Crossfade"
    LiquidSwitcherTransition.None -> "Nessuna"
}

fun LiquidSwitcherTransition.description(): String = when (this) {
    LiquidSwitcherTransition.DirectionalHorizontal -> "Parallasse fluida orizzontale direzionale."
    LiquidSwitcherTransition.DirectionalVertical -> "Spostamento verticale morbido direzionale."
    LiquidSwitcherTransition.LiquidMorph -> "Morphing elastico fluido per viste allo stesso livello."
    LiquidSwitcherTransition.SlideHorizontal -> "Scorrimento pagina orizzontale a tutta larghezza."
    LiquidSwitcherTransition.SlideVertical -> "Scorrimento verticale dal basso verso l'alto."
    LiquidSwitcherTransition.SharedAxisDepth -> "Scala e profondità Z calibrata per drill-in gerarchici."
    LiquidSwitcherTransition.FadeThrough -> "Dissolvenza sequenziale pulita tra viste indipendenti."
    LiquidSwitcherTransition.Crossfade -> "Dissolvenza pura e immediata."
    LiquidSwitcherTransition.None -> "Cambio istantaneo senza animazione."
}

fun LiquidScreenEntranceAnimation.displayName(): String = when (this) {
    LiquidScreenEntranceAnimation.None -> "Nessuna"
    LiquidScreenEntranceAnimation.Fade -> "Fade"
    LiquidScreenEntranceAnimation.FadeUp -> "Fade Up"
    LiquidScreenEntranceAnimation.FadeDown -> "Fade Down"
    LiquidScreenEntranceAnimation.Scale -> "Scale"
}

val demoCatalogEntries: List<DemoCatalogEntry> = listOf(
    DemoCatalogEntry("Studio Ottico", "Playground live con lente draggabile, blur, rifrazione e luce", "Studio", DemoRoute.Studio, LiquidIcons.Sparkles, "studio ottica blur rifrazione chromatic aberration lens playground appearance"),
    DemoCatalogEntry("Color Lab", "LiquidColorPicker HSV, input Hex, WCAG e token Monet", "Studio", DemoRoute.ColorLab, LiquidIcons.Palette, "colore color lab picker hsv rgb hex wcag monet seed tema palette"),
    DemoCatalogEntry("Sfondo Dinamico", "Aurora, Orbital, Mesh Glow, Radiant Beam e parametri live", "Studio", DemoRoute.BackgroundLab, LiquidIcons.Wallpaper, "sfondo background aurora orbital mesh radiant vignette"),
    DemoCatalogEntry("Pulsanti & Azioni", "Button, SplitButton, ButtonGroup, FAB Sizes, FabMenu, Toolbar e Banner", "Controlli", DemoRoute.LabButtons, LiquidIcons.PlayArrow, "button splitbutton buttongroup iconbutton fab extended fabmenu speed dial floating toolbar banner azioni"),
    DemoCatalogEntry("Input & Form", "TextField, Autocomplete, SearchBar, OTP, PinPad, Number e TagInput", "Controlli", DemoRoute.LabInputs, LiquidIcons.Edit, "input form textfield autocomplete suggestions password email searchbar otp pinpad tag numberfield"),
    DemoCatalogEntry("Selettori & Chip Liquidi", "ChipGroup, HorizontalChipRow, MultiSelect, Switch, Slider e Rating", "Controlli", DemoRoute.LabSelection, LiquidIcons.AutoMode, "chip liquidchipgroup horizontalchiprow multiselect acqua water switch checkbox radio slider range select rating stepper segmented"),
    DemoCatalogEntry("Picker Data, Range & Colori", "DatePicker, DateRangePicker, TimePicker, ColorPickerDialog e Palette", "Controlli", DemoRoute.LabPickers, LiquidIcons.Calendar, "picker data range intervallo ora calendario time date color dialog palette"),
    DemoCatalogEntry("Overlay & Modali", "Dialog, Multi-Detent Sheet, ActionSheet, ContextMenu, Popover, RichTooltip e ImageViewer", "Feedback", DemoRoute.LabOverlays, LiquidIcons.Notifications, "dialog sheet detent actionsheet contextmenu popover richtooltip imageviewer lightbox modal menu dropdown tooltip snackbar toast overlay"),
    DemoCatalogEntry("Loading, Refresh & Stati", "PullToRefresh, LiquidLoading, Progress, SkeletonPresets e StateHost", "Feedback", DemoRoute.LabFeedback, LiquidIcons.Sync, "loading pulltorefresh refresh progress bar circular linear shimmer skeleton presets statehost caricamento"),
    DemoCatalogEntry("Liste, Navigazione & Carousel", "Carousel, NavigationRail, BottomAppBar, SwipeActions, Timeline e Stepper", "Struttura", DemoRoute.LabListsNav, LiquidIcons.NavigationBar, "liste navigazione carousel navigationrail navigationdrawer bottomappbar tabbar breadcrumbs pagination accordion swipe actions timeline stepper avatar empty state lazy footer"),
    DemoCatalogEntry("Grafici, Gauge & Metriche", "LineChart, BarChart, DonutChart, LiquidGauge, Sparkline e MetricTile", "Dati", DemoRoute.LabCharts, LiquidIcons.Analytics, "grafici chart line bar donut gauge sparkline metric tile inline stat statistiche dati"),
    DemoCatalogEntry("Card & Superfici", "HeroCard, PersistentSheet, AvatarGroup, StatusCard e MediaController", "Superfici", DemoRoute.LabSurfaces, LiquidIcons.CreditCard, "card superfici persistent sheet avatargroup status preference media controller player badge divider"),
    DemoCatalogEntry("Motion & Transizioni", "9 transizioni schermata, TabContentHost e 6 ingressi sezione", "Motion", DemoRoute.LabMotion, LiquidIcons.PageTransition, "motion animazioni transizioni switcher tabcontenthost entrance fadeup replay"),
)
