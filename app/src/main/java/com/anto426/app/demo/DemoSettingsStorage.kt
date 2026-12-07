package com.anto426.app.demo

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.anto426.liquidmonet.components.layout.animatedswitcher.LiquidSwitcherTransition
import com.anto426.liquidmonet.components.layout.screenentrance.LiquidScreenEntranceAnimation
import com.anto426.liquidmonet.glass.LiquidBackgroundEffect
import com.anto426.liquidmonet.glass.LiquidGlassLegibility
import com.anto426.liquidmonet.glass.LiquidGlassOpticalBudget
import com.anto426.liquidmonet.glass.runtime.LiquidGlassQualityTier
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class DemoSettingsSnapshot(
    val themeMode: String = DemoThemeMode.Light.name,
    val useSystemDynamicColor: Boolean = true,
    val selectedPaletteIndex: Int = 0,
    val customSeedColorArgb: Int? = null,
    val glassQuality: String? = LiquidGlassQualityTier.ULTRA.name,
    val liquidIntensity: Float = 0.85f,
    val legibility: String = LiquidGlassLegibility.Standard.name,
    val cardCustomAppearanceEnabled: Boolean = true,
    val cardPresetName: String? = "Personalizzato",
    val cardCornerRadiusDp: Float = 26f,
    val cardBlurRadiusDp: Float = 8f,
    val cardRefractionHeightDp: Float = 18f,
    val cardRefractionAmountDp: Float = 36f,
    val cardChromaticAberration: Float = 0.45f,
    val cardSaturation: Float = 1.45f,
    val cardBrightness: Float = 0f,
    val cardContrast: Float = 1f,
    val cardDepthEffect: Boolean = true,
    val cardInnerShadowEnabled: Boolean = true,
    val cardHighlightMode: String = DemoHighlightMode.Directional.name,
    val cardHighlightAngle: Float = 45f,
    val cardOpticalBudget: String = LiquidGlassOpticalBudget.Auto.name,
    val backgroundEffect: String = LiquidBackgroundEffect.Aurora.name,
    val backgroundIntensity: Float = 0.95f,
    val backgroundSpeed: Float = 1.0f,
    val showVignette: Boolean = true,
    val screenTransition: String = LiquidSwitcherTransition.SlideHorizontal.name,
    val sectionEntrance: String = LiquidScreenEntranceAnimation.None.name,
    val reduceMotion: Boolean = false,
    val autoHideNavBar: Boolean = true,
    val showNavBarLabels: Boolean = true,
    val showFab: Boolean = true,
)

internal object DemoSettingsStorage {
    private const val PrefsName = "liquid_monet_demo_settings"
    private const val KeySnapshotJson = "settings_snapshot_v1"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    fun load(context: Context): DemoSettingsSnapshot? {
        val raw = runCatching {
            context.getSharedPreferences(PrefsName, Context.MODE_PRIVATE)
                .getString(KeySnapshotJson, null)
        }.getOrNull() ?: return null
        return runCatching { json.decodeFromString<DemoSettingsSnapshot>(raw) }.getOrNull()
    }

    fun save(context: Context, snapshot: DemoSettingsSnapshot) {
        val encoded = runCatching { json.encodeToString(DemoSettingsSnapshot.serializer(), snapshot) }.getOrNull()
            ?: return
        try {
            context.getSharedPreferences(PrefsName, Context.MODE_PRIVATE)
                .edit()
                .putString(KeySnapshotJson, encoded)
                .apply()
        } catch (_: Throwable) {
            // Ignore storage write errors on restricted/ephemeral contexts.
        }
    }

    fun clear(context: Context) {
        try {
            context.getSharedPreferences(PrefsName, Context.MODE_PRIVATE)
                .edit()
                .remove(KeySnapshotJson)
                .apply()
        } catch (_: Throwable) {
            // Ignore storage clear errors on restricted/ephemeral contexts.
        }
    }
}

fun DemoSettingsState.toSnapshot(): DemoSettingsSnapshot =
    DemoSettingsSnapshot(
        themeMode = themeMode.name,
        useSystemDynamicColor = useSystemDynamicColor,
        selectedPaletteIndex = selectedPaletteIndex.coerceIn(demoPalettes.indices),
        customSeedColorArgb = customSeedColor?.toArgb(),
        glassQuality = glassQuality?.name,
        liquidIntensity = liquidIntensity.finiteOr(0.85f).coerceIn(0f, 1f),
        legibility = legibility.name,
        cardCustomAppearanceEnabled = cardCustomAppearanceEnabled,
        cardPresetName = cardPresetName,
        cardCornerRadiusDp = cardCornerRadiusDp.finiteOr(26f).coerceIn(0f, 64f),
        cardBlurRadiusDp = cardBlurRadiusDp.finiteOr(8f).coerceIn(0f, 64f),
        cardRefractionHeightDp = cardRefractionHeightDp.finiteOr(18f).coerceIn(0f, 64f),
        cardRefractionAmountDp = cardRefractionAmountDp.finiteOr(36f).coerceIn(0f, 128f),
        cardChromaticAberration = cardChromaticAberration.finiteOr(0.45f).coerceIn(0f, 2f),
        cardSaturation = cardSaturation.finiteOr(1.45f).coerceIn(0f, 3f),
        cardBrightness = cardBrightness.finiteOr(0f).coerceIn(-1f, 1f),
        cardContrast = cardContrast.finiteOr(1f).coerceIn(0f, 3f),
        cardDepthEffect = cardDepthEffect,
        cardInnerShadowEnabled = cardInnerShadowEnabled,
        cardHighlightMode = cardHighlightMode.name,
        cardHighlightAngle = cardHighlightAngle.finiteOr(45f),
        cardOpticalBudget = cardOpticalBudget.name,
        backgroundEffect = backgroundEffect.name,
        backgroundIntensity = backgroundIntensity.finiteOr(0.95f).coerceIn(0f, 2f),
        backgroundSpeed = backgroundSpeed.finiteOr(1.0f).coerceIn(0f, 4f),
        showVignette = showVignette,
        screenTransition = screenTransition.name,
        sectionEntrance = sectionEntrance.name,
        reduceMotion = reduceMotion,
        autoHideNavBar = autoHideNavBar,
        showNavBarLabels = showNavBarLabels,
        showFab = showFab,
    )

fun DemoSettingsState.restoreFromSnapshot(snapshot: DemoSettingsSnapshot) {
    themeMode = enumByNameOrDefault(snapshot.themeMode, DemoThemeMode.Light)
    useSystemDynamicColor = snapshot.useSystemDynamicColor
    selectedPaletteIndex = snapshot.selectedPaletteIndex.coerceIn(demoPalettes.indices)
    customSeedColor = snapshot.customSeedColorArgb?.let(::Color)

    glassQuality = snapshot.glassQuality?.let { enumByNameOrNull<LiquidGlassQualityTier>(it) }
    liquidIntensity = snapshot.liquidIntensity.finiteOr(0.85f).coerceIn(0f, 1f)
    legibility = enumByNameOrDefault(snapshot.legibility, LiquidGlassLegibility.Standard)

    cardCustomAppearanceEnabled = snapshot.cardCustomAppearanceEnabled
    cardPresetName = snapshot.cardPresetName
    cardCornerRadiusDp = snapshot.cardCornerRadiusDp.finiteOr(26f).coerceIn(0f, 64f)
    cardBlurRadiusDp = snapshot.cardBlurRadiusDp.finiteOr(8f).coerceIn(0f, 64f)
    cardRefractionHeightDp = snapshot.cardRefractionHeightDp.finiteOr(18f).coerceIn(0f, 64f)
    cardRefractionAmountDp = snapshot.cardRefractionAmountDp.finiteOr(36f).coerceIn(0f, 128f)
    cardChromaticAberration = snapshot.cardChromaticAberration.finiteOr(0.45f).coerceIn(0f, 2f)
    cardSaturation = snapshot.cardSaturation.finiteOr(1.45f).coerceIn(0f, 3f)
    cardBrightness = snapshot.cardBrightness.finiteOr(0f).coerceIn(-1f, 1f)
    cardContrast = snapshot.cardContrast.finiteOr(1f).coerceIn(0f, 3f)
    cardDepthEffect = snapshot.cardDepthEffect
    cardInnerShadowEnabled = snapshot.cardInnerShadowEnabled
    cardHighlightMode = enumByNameOrDefault(snapshot.cardHighlightMode, DemoHighlightMode.Directional)
    cardHighlightAngle = snapshot.cardHighlightAngle.finiteOr(45f)
    cardOpticalBudget = enumByNameOrDefault(snapshot.cardOpticalBudget, LiquidGlassOpticalBudget.Auto)

    backgroundEffect = enumByNameOrDefault(snapshot.backgroundEffect, LiquidBackgroundEffect.Aurora)
    backgroundIntensity = snapshot.backgroundIntensity.finiteOr(0.95f).coerceIn(0f, 2f)
    backgroundSpeed = snapshot.backgroundSpeed.finiteOr(1.0f).coerceIn(0f, 4f)
    showVignette = snapshot.showVignette

    screenTransition = enumByNameOrDefault(snapshot.screenTransition, LiquidSwitcherTransition.SlideHorizontal)
    sectionEntrance = enumByNameOrDefault(snapshot.sectionEntrance, LiquidScreenEntranceAnimation.None)
    reduceMotion = snapshot.reduceMotion

    autoHideNavBar = snapshot.autoHideNavBar
    showNavBarLabels = snapshot.showNavBarLabels
    showFab = snapshot.showFab
}

private fun Float.finiteOr(fallback: Float): Float = if (isFinite()) this else fallback

private inline fun <reified T : Enum<T>> enumByNameOrNull(name: String): T? =
    enumValues<T>().firstOrNull { it.name == name }

private inline fun <reified T : Enum<T>> enumByNameOrDefault(name: String, default: T): T =
    enumByNameOrNull<T>(name) ?: default
