package com.anto426.liquidmonet.components.cards.card

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anto426.liquidmonet.components.display.badge.LiquidBadge
import com.anto426.liquidmonet.components.display.divider.LiquidDivider
import com.anto426.liquidmonet.components.display.iconcontainer.liquidIconContainer
import com.anto426.liquidmonet.components.interaction.liquidClickable
import com.anto426.liquidmonet.components.internal.LiquidInputNormalization
import com.anto426.liquidmonet.components.internal.motion.LiquidCardMotion
import com.anto426.liquidmonet.glass.LiquidGlassAppearance
import com.anto426.liquidmonet.glass.LiquidGlassAppearanceDefaults
import com.anto426.liquidmonet.glass.LiquidGlassBackdropPolicy
import com.anto426.liquidmonet.glass.LiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LiquidGlassLegibility
import com.anto426.liquidmonet.glass.LiquidGlassRole
import com.anto426.liquidmonet.glass.LocalLiquidGlassContainerMode
import com.anto426.liquidmonet.glass.LocalLiquidGlassLegibility
import com.anto426.liquidmonet.glass.emptyLiquidGlassBackdrop
import com.anto426.liquidmonet.glass.liquidGlass
import com.anto426.liquidmonet.glass.overlay.LocalLiquidGlassContentBackdrop
import com.anto426.liquidmonet.glass.resolveLiquidGlassBackdrop
import com.anto426.liquidmonet.theme.LiquidGlassDefaults
import com.anto426.liquidmonet.theme.LiquidGlassTheme
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.BackdropEffectScope
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.RoundedRectangle

private val LocalLiquidCardClipsContent = staticCompositionLocalOf { false }

/**
 * Spatial density and optical scaling preset for [LiquidCard] and [com.anto426.liquidmonet.components.cards.herocard.LiquidHeroCard].
 *
 * Small cards automatically receive tighter corner geometry, compact padding, proportional
 * typography, and scaled-down refraction/shadows so they stay crisp instead of looking bloated.
 */
enum class LiquidCardSize(
    val cornerRadius: Dp,
    val contentPadding: PaddingValues,
    val iconContainerSize: Dp,
    val iconSize: Dp,
    val iconCornerRadius: Dp,
    val verticalSpacing: Dp,
    val opticsScale: Float,
) {
    /** Compact tiles, 2-column grid cards, dense metric/summary cards. */
    Compact(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 11.dp),
        iconContainerSize = 32.dp,
        iconSize = 16.dp,
        iconCornerRadius = 9.dp,
        verticalSpacing = 8.dp,
        opticsScale = 0.65f,
    ),

    /** Standard content cards and inset containers. */
    Medium(
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(16.dp),
        iconContainerSize = 40.dp,
        iconSize = 20.dp,
        iconCornerRadius = 12.dp,
        verticalSpacing = 12.dp,
        opticsScale = 1.0f,
    ),

    /** Expansive showcase, hero, and feature cards. */
    Large(
        cornerRadius = 28.dp,
        contentPadding = PaddingValues(20.dp),
        iconContainerSize = 46.dp,
        iconSize = 22.dp,
        iconCornerRadius = 14.dp,
        verticalSpacing = 14.dp,
        opticsScale = 1.08f,
    ),
}

/**
 * Visual surface presets for [LiquidCard].
 *
 * Each variant configures coordinated optical appearance, legibility, container tint, and rim
 * border while still allowing any explicit parameter on [LiquidCard] to override individual values.
 */
enum class LiquidCardVariant {
    /** Standard adaptive Liquid Glass surface delegating material to the shared theme pipeline. */
    Glass,

    /** Satin frosted glass with stronger blur and ambient rim lighting for dense or bright backdrops. */
    Frosted,

    /** High-clarity crystal lens with low blur, strong Snell refraction, chromatic dispersion, and specular sheen. */
    Crystal,

    /** Floating elevated glass surface with soft offset drop shadow and luminous lifted fill. */
    Elevated,

    /** Monet-tinted translucent glass surface driven by `accentColor` (or `MaterialTheme.colorScheme.primary`). */
    Tonal,

    /** Airy minimal glass with no outer shadow and a refined translucent hairline outline. */
    Outlined,

    /** High-emphasis solid Monet surface for maximum contrast and focal hierarchy. */
    Filled,

    /** Expressive iridescent crystal glass with a diagonal primary-to-tertiary sheen and prismatic border. */
    Prismatic,
}

/**
 * LiquidCard - Canonical Liquid Glass card surface with Snell optical refraction, 8 expressive
 * [LiquidCardVariant] presets, and 3 [LiquidCardSize] optical/geometric densities.
 *
 * Any explicitly supplied [shape], [contentPadding], [colors], [border], [legibility], or
 * [appearance] overrides the defaults derived from [variant], [size], and [accentColor].
 */
@Composable
fun LiquidCard(
    modifier: Modifier = Modifier,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    backdropPolicy: LiquidGlassBackdropPolicy = LiquidGlassBackdropPolicy.SceneFirst,
    legibility: LiquidGlassLegibility? = null,
    shape: Shape? = null,
    colors: LiquidCardColors? = null,
    contentPadding: PaddingValues? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    border: BorderStroke? = null,
    contentAlignment: Alignment = Alignment.TopStart,
    fillWidth: Boolean = true,
    contentModifier: Modifier = Modifier,
    clipContent: Boolean = true,
    enabled: Boolean = true,
    propagateMinConstraints: Boolean = false,
    appearance: LiquidGlassAppearance? = null,
    exportedBackdrop: LayerBackdrop? = null,
    extraEffects: (BackdropEffectScope.() -> Unit)? = null,
    variant: LiquidCardVariant = LiquidCardVariant.Glass,
    accentColor: Color = Color.Unspecified,
    size: LiquidCardSize = LiquidCardSize.Medium,
    content: @Composable BoxScope.() -> Unit,
) {
    val resolvedShape = shape ?: remember(size.cornerRadius) { RoundedRectangle(size.cornerRadius) }
    val resolvedPadding = contentPadding ?: size.contentPadding

    val layoutDirection = LocalLayoutDirection.current
    LiquidInputNormalization.nonNegative(
        resolvedPadding.calculateStartPadding(layoutDirection),
        "LiquidCard contentPadding",
    )
    LiquidInputNormalization.nonNegative(
        resolvedPadding.calculateEndPadding(layoutDirection),
        "LiquidCard contentPadding",
    )
    LiquidInputNormalization.nonNegative(
        resolvedPadding.calculateTopPadding(),
        "LiquidCard contentPadding",
    )
    LiquidInputNormalization.nonNegative(
        resolvedPadding.calculateBottomPadding(),
        "LiquidCard contentPadding",
    )

    val colorScheme = MaterialTheme.colorScheme
    val isLightSurface = colorScheme.surface.luminance() > 0.5f
    val resolvedColors = colors ?: LiquidCardDefaults.colorsFor(variant, accentColor)
    val resolvedBorder = border ?: LiquidCardDefaults.borderFor(variant, accentColor)
    val resolvedLegibility = legibility ?: LiquidCardDefaults.legibilityFor(variant)
    val resolvedAppearance =
        appearance ?: LiquidCardDefaults.appearanceFor(variant, isLightSurface, size)

    val surfaceSheenBrush =
        when (variant) {
            LiquidCardVariant.Prismatic -> {
                val primaryTone = if (accentColor.isSpecified) accentColor else colorScheme.primary
                val secondaryTone = colorScheme.secondary
                val tertiaryTone = colorScheme.tertiary
                val startAlpha = if (isLightSurface) 0.24f else 0.28f
                val midAlpha = if (isLightSurface) 0.08f else 0.12f
                val endAlpha = if (isLightSurface) 0.22f else 0.26f
                remember(primaryTone, secondaryTone, tertiaryTone, startAlpha, midAlpha, endAlpha) {
                    Brush.linearGradient(
                        colors =
                            listOf(
                                primaryTone.copy(alpha = startAlpha),
                                secondaryTone.copy(alpha = midAlpha),
                                tertiaryTone.copy(alpha = endAlpha),
                            )
                    )
                }
            }
            LiquidCardVariant.Crystal -> {
                val topAlpha = if (isLightSurface) 0.34f else 0.14f
                val bottomAlpha = if (isLightSurface) 0.04f else 0.02f
                remember(topAlpha, bottomAlpha) {
                    Brush.linearGradient(
                        colors =
                            listOf(
                                Color.White.copy(alpha = topAlpha),
                                Color.Transparent,
                                Color.White.copy(alpha = bottomAlpha),
                            )
                    )
                }
            }
            else -> null
        }

    val effectiveBackdrop = resolveLiquidGlassBackdrop(backdrop, policy = backdropPolicy)
    val childBackdrop = exportedBackdrop ?: effectiveBackdrop
    val ancestorClipsContent = LocalLiquidCardClipsContent.current
    val cardMotion =
        if (ancestorClipsContent) {
            LiquidCardMotion.Contained
        } else {
            LiquidCardMotion.Standalone
        }

    val interactiveModifier =
        modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .liquidClickable(
                shape = resolvedShape,
                clipContent = false,
                enabled = enabled,
                cardMotion = cardMotion,
                onClick = onClick,
                onLongClick = onLongClick,
            )

    val sheenModifier =
        if (surfaceSheenBrush != null) Modifier.background(surfaceSheenBrush, resolvedShape)
        else Modifier

    if (clipContent) {
        Box(
            modifier =
                interactiveModifier
                    .liquidGlass(
                        backdrop = effectiveBackdrop,
                        shape = resolvedShape,
                        isCardSurface = true,
                        role = LiquidGlassRole.Surface,
                        containerColor = resolvedColors.containerColor,
                        exportedBackdrop = exportedBackdrop,
                        backdropPolicy = backdropPolicy,
                        legibility = resolvedLegibility,
                        appearance = resolvedAppearance,
                        extraEffects = extraEffects,
                    )
                    .then(sheenModifier)
                    .then(
                        if (resolvedBorder != null) Modifier.border(resolvedBorder, resolvedShape)
                        else Modifier
                    )
                    .padding(resolvedPadding)
                    .then(contentModifier),
            contentAlignment = contentAlignment,
            propagateMinConstraints = propagateMinConstraints,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides resolvedColors.contentColor,
                LocalLiquidGlassContentBackdrop provides childBackdrop,
                LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Shared,
                LocalLiquidCardClipsContent provides true,
            ) {
                content()
            }
        }
    } else {
        Box(
            modifier = interactiveModifier,
            propagateMinConstraints = true,
        ) {
            Box(
                modifier =
                    Modifier.matchParentSize()
                        .liquidGlass(
                            backdrop = effectiveBackdrop,
                            shape = resolvedShape,
                            isCardSurface = true,
                            role = LiquidGlassRole.Surface,
                            containerColor = resolvedColors.containerColor,
                            exportedBackdrop = exportedBackdrop,
                            backdropPolicy = backdropPolicy,
                            legibility = resolvedLegibility,
                            appearance = resolvedAppearance,
                            extraEffects = extraEffects,
                        )
                        .then(sheenModifier)
                        .then(
                            if (resolvedBorder != null) Modifier.border(resolvedBorder, resolvedShape)
                            else Modifier
                        )
            )
            Box(
                modifier =
                    Modifier.then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
                        .padding(resolvedPadding)
                        .then(contentModifier),
                contentAlignment = contentAlignment,
                propagateMinConstraints = propagateMinConstraints,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides resolvedColors.contentColor,
                    LocalLiquidGlassContentBackdrop provides childBackdrop,
                    LocalLiquidGlassContainerMode provides LiquidGlassContainerMode.Shared,
                    LocalLiquidCardClipsContent provides ancestorClipsContent,
                ) {
                    content()
                }
            }
        }
    }
}

/**
 * Structured convenience overload of [LiquidCard] with size-adaptive icon container, eyebrow,
 * title, subtitle, badge/trailing slot, body slot, and separated footer slot.
 */
@Composable
fun LiquidCard(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    eyebrow: String? = null,
    icon: ImageVector? = null,
    badge: String? = null,
    variant: LiquidCardVariant = LiquidCardVariant.Glass,
    size: LiquidCardSize = LiquidCardSize.Medium,
    accentColor: Color = Color.Unspecified,
    shape: Shape? = null,
    contentPadding: PaddingValues? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    backdrop: Backdrop = emptyLiquidGlassBackdrop(),
    trailingContent: (@Composable () -> Unit)? = null,
    footerContent: (@Composable () -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val colorScheme = MaterialTheme.colorScheme
    val resolvedAccent = if (accentColor.isSpecified) accentColor else colorScheme.primary

    LiquidCard(
        modifier = modifier,
        backdrop = backdrop,
        shape = shape,
        contentPadding = contentPadding,
        onClick = onClick,
        onLongClick = onLongClick,
        enabled = enabled,
        variant = variant,
        accentColor = accentColor,
        size = size,
    ) {
        val currentContentColor = LocalContentColor.current
        val isAccentFilled = variant == LiquidCardVariant.Filled && accentColor.isSpecified
        val iconTint = if (isAccentFilled) currentContentColor else resolvedAccent
        val iconContainerColor =
            if (isAccentFilled) currentContentColor.copy(alpha = 0.18f)
            else resolvedAccent.copy(alpha = 0.14f)
        val secondaryColor = currentContentColor.copy(alpha = 0.72f)
        val isCompact = size == LiquidCardSize.Compact
        val titleStyle =
            when (size) {
                LiquidCardSize.Compact -> MaterialTheme.typography.titleSmall
                LiquidCardSize.Medium -> MaterialTheme.typography.titleMedium
                LiquidCardSize.Large -> MaterialTheme.typography.titleLarge
            }
        val subtitleStyle =
            when (size) {
                LiquidCardSize.Compact -> MaterialTheme.typography.labelSmall
                LiquidCardSize.Medium -> MaterialTheme.typography.bodySmall
                LiquidCardSize.Large -> MaterialTheme.typography.bodyMedium
            }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(size.verticalSpacing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 10.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier =
                            Modifier.liquidIconContainer(
                                containerSize = size.iconContainerSize,
                                iconSize = size.iconSize,
                                containerColor = iconContainerColor,
                                shape = RoundedRectangle(size.iconCornerRadius),
                            ),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(if (isCompact) 1.dp else 2.dp),
                ) {
                    if (!eyebrow.isNullOrBlank()) {
                        Text(
                            text = eyebrow.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isCompact) 9.sp else 10.sp,
                            letterSpacing = 0.65.sp,
                            color = if (isAccentFilled) secondaryColor else resolvedAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = title,
                        style = titleStyle,
                        fontWeight = FontWeight.Bold,
                        color = currentContentColor,
                        maxLines = if (isCompact) 1 else 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = subtitleStyle,
                            color = secondaryColor,
                            maxLines = if (isCompact) 2 else 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                when {
                    trailingContent != null -> trailingContent()
                    !badge.isNullOrBlank() ->
                        LiquidBadge(
                            text = badge,
                            containerColor =
                                if (isAccentFilled) currentContentColor.copy(alpha = 0.20f)
                                else resolvedAccent.copy(alpha = 0.16f),
                            contentColor = if (isAccentFilled) currentContentColor else resolvedAccent,
                        )
                }
            }

            if (content != null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 8.dp),
                    content = content,
                )
            }

            if (footerContent != null) {
                LiquidDivider(color = currentContentColor.copy(alpha = 0.14f))
                footerContent()
            }
        }
    }
}

/** Semantic colors for a Liquid card surface. */
@Immutable
data class LiquidCardColors(
    val containerColor: Color?,
    val contentColor: Color,
)

/** Defaults and variant resolvers shared by static, clickable, and structured Liquid cards. */
object LiquidCardDefaults {
    @Composable
    fun colors(
        // A normal card does not own a color. Null delegates its material to the shared glass
        // pipeline, whose ambient Monet reflection is then exported to every nested control.
        containerColor: Color? = null,
        contentColor: Color =
            LiquidGlassDefaults.contentColorFor(
                containerColor = containerColor,
                colorScheme = MaterialTheme.colorScheme,
            ),
    ): LiquidCardColors =
        remember(containerColor, contentColor) {
            LiquidCardColors(
                containerColor = containerColor,
                contentColor = contentColor,
            )
        }

    /** Resolves semantic container and content colors for a given [LiquidCardVariant]. */
    @Composable
    fun colorsFor(
        variant: LiquidCardVariant,
        accentColor: Color = Color.Unspecified,
    ): LiquidCardColors {
        val colorScheme = MaterialTheme.colorScheme
        val isLight = colorScheme.surface.luminance() > 0.5f
        val resolvedAccent = if (accentColor.isSpecified) accentColor else colorScheme.primary

        val containerColor: Color? =
            when (variant) {
                LiquidCardVariant.Glass,
                LiquidCardVariant.Frosted,
                LiquidCardVariant.Crystal,
                LiquidCardVariant.Prismatic -> null
                LiquidCardVariant.Elevated ->
                    if (isLight) colorScheme.surfaceContainerLowest.copy(alpha = 0.74f)
                    else colorScheme.surfaceContainerHigh.copy(alpha = 0.50f)
                LiquidCardVariant.Tonal ->
                    resolvedAccent.copy(alpha = if (isLight) 0.18f else 0.24f)
                LiquidCardVariant.Outlined ->
                    colorScheme.surface.copy(alpha = if (isLight) 0.14f else 0.08f)
                LiquidCardVariant.Filled ->
                    if (accentColor.isSpecified) accentColor.copy(alpha = 0.94f)
                    else colorScheme.surfaceContainerHigh.copy(alpha = 0.96f)
            }

        val contentColor =
            when {
                variant == LiquidCardVariant.Filled && accentColor.isSpecified ->
                    LiquidGlassDefaults.contentColorFor(
                        containerColor = accentColor,
                        colorScheme = colorScheme,
                    )
                variant == LiquidCardVariant.Tonal -> colorScheme.onSurface
                else ->
                    LiquidGlassDefaults.contentColorFor(
                        containerColor = containerColor,
                        colorScheme = colorScheme,
                    )
            }

        return remember(containerColor, contentColor) {
            LiquidCardColors(containerColor = containerColor, contentColor = contentColor)
        }
    }

    /** Resolves the rim [BorderStroke] for a given [LiquidCardVariant]. */
    @Composable
    fun borderFor(
        variant: LiquidCardVariant,
        accentColor: Color = Color.Unspecified,
    ): BorderStroke? {
        val colorScheme = MaterialTheme.colorScheme
        val glassColors = LiquidGlassTheme.colors
        val isLight = colorScheme.surface.luminance() > 0.5f
        val resolvedAccent = if (accentColor.isSpecified) accentColor else colorScheme.primary

        return when (variant) {
            LiquidCardVariant.Glass -> null
            LiquidCardVariant.Frosted ->
                BorderStroke(1.dp, glassColors.outline.copy(alpha = if (isLight) 0.34f else 0.38f))
            LiquidCardVariant.Crystal ->
                BorderStroke(
                    width = 1.dp,
                    brush =
                        Brush.linearGradient(
                            colors =
                                listOf(
                                    Color.White.copy(alpha = if (isLight) 0.85f else 0.42f),
                                    Color.White.copy(alpha = if (isLight) 0.26f else 0.12f),
                                    Color.White.copy(alpha = if (isLight) 0.58f else 0.26f),
                                )
                        ),
                )
            LiquidCardVariant.Elevated ->
                BorderStroke(1.dp, Color.White.copy(alpha = if (isLight) 0.72f else 0.22f))
            LiquidCardVariant.Tonal ->
                BorderStroke(1.dp, resolvedAccent.copy(alpha = if (isLight) 0.28f else 0.38f))
            LiquidCardVariant.Outlined ->
                BorderStroke(
                    width = 1.dp,
                    color =
                        if (accentColor.isSpecified) accentColor.copy(alpha = 0.56f)
                        else colorScheme.onSurface.copy(alpha = if (isLight) 0.24f else 0.28f),
                )
            LiquidCardVariant.Filled ->
                BorderStroke(
                    width = 1.dp,
                    color =
                        if (accentColor.isSpecified) Color.White.copy(alpha = 0.20f)
                        else glassColors.outline.copy(alpha = 0.28f),
                )
            LiquidCardVariant.Prismatic ->
                BorderStroke(
                    width = 1.25.dp,
                    brush =
                        Brush.linearGradient(
                            colors =
                                listOf(
                                    resolvedAccent.copy(alpha = if (isLight) 0.62f else 0.68f),
                                    Color.White.copy(alpha = if (isLight) 0.78f else 0.32f),
                                    colorScheme.tertiary.copy(alpha = if (isLight) 0.58f else 0.66f),
                                )
                        ),
                )
        }
    }

    /** Resolves the default [LiquidGlassLegibility] for a given [LiquidCardVariant]. */
    @Composable
    fun legibilityFor(variant: LiquidCardVariant): LiquidGlassLegibility =
        when (variant) {
            LiquidCardVariant.Frosted,
            LiquidCardVariant.Filled -> LiquidGlassLegibility.Frosted
            LiquidCardVariant.Crystal,
            LiquidCardVariant.Prismatic -> LiquidGlassLegibility.Standard
            LiquidCardVariant.Glass,
            LiquidCardVariant.Elevated,
            LiquidCardVariant.Tonal,
            LiquidCardVariant.Outlined -> LocalLiquidGlassLegibility.current
        }

    /** Pure optical [LiquidGlassAppearance] resolver for a given [LiquidCardVariant] and [LiquidCardSize]. */
    fun appearanceFor(
        variant: LiquidCardVariant,
        isLightSurface: Boolean = true,
        size: LiquidCardSize = LiquidCardSize.Medium,
    ): LiquidGlassAppearance {
        val s = size.opticsScale
        return when (variant) {
            LiquidCardVariant.Glass ->
                if (size == LiquidCardSize.Compact) {
                    LiquidGlassAppearance(
                        refractionHeight = 10.dp,
                        refractionAmount = 18.dp,
                    )
                } else {
                    LiquidGlassAppearance.Default
                }
            LiquidCardVariant.Frosted ->
                LiquidGlassAppearanceDefaults.Frosted.copy(
                    blurRadius = (18f * s).dp,
                    refractionHeight = (14f * s).dp,
                    refractionAmount = (24f * s).dp,
                )
            LiquidCardVariant.Crystal,
            LiquidCardVariant.Prismatic ->
                LiquidGlassAppearanceDefaults.Crystal.copy(
                    blurRadius = (4f * s).dp,
                    refractionHeight = (16f * s).dp,
                    refractionAmount = (30f * s).dp,
                )
            LiquidCardVariant.Elevated ->
                LiquidGlassAppearance(
                    blurRadius = (14f * s).dp,
                    refractionHeight = (12f * s).dp,
                    refractionAmount = (20f * s).dp,
                    highlight = Highlight.Default,
                    shadow =
                        Shadow(
                            radius = (24f * s).dp,
                            offset = DpOffset(0.dp, (8f * s).dp),
                            color = Color.Black.copy(alpha = if (isLightSurface) 0.16f else 0.42f),
                        ),
                    innerShadow =
                        InnerShadow(
                            radius = (3f * s).dp,
                            alpha = if (isLightSurface) 0.08f else 0.16f,
                        ),
                )
            LiquidCardVariant.Tonal ->
                LiquidGlassAppearance(
                    refractionHeight = if (size == LiquidCardSize.Compact) 10.dp else null,
                    refractionAmount = if (size == LiquidCardSize.Compact) 18.dp else null,
                    highlight = Highlight.Ambient,
                )
            LiquidCardVariant.Outlined ->
                LiquidGlassAppearance(
                    blurRadius = (6f * s).dp,
                    refractionHeight = (8f * s).dp,
                    refractionAmount = (12f * s).dp,
                    highlight = LiquidGlassAppearanceDefaults.NoHighlight,
                    shadow = LiquidGlassAppearanceDefaults.NoShadow,
                    innerShadow = LiquidGlassAppearanceDefaults.NoInnerShadow,
                )
            LiquidCardVariant.Filled ->
                LiquidGlassAppearance(
                    blurRadius = 0.dp,
                    refractionHeight = 0.dp,
                    refractionAmount = 0.dp,
                    chromaticAberration = 0f,
                    highlight = Highlight.Ambient,
                )
        }
    }
}
