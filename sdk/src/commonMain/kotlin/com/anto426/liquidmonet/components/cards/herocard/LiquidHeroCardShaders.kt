package com.anto426.liquidmonet.components.cards.herocard

import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Built-in procedural AGSL/SkSL backdrop designs for [LiquidHeroCard]. */
enum class LiquidHeroShaderStyle {
    /** Classic diagonal pearlescent/jewel horizon paired with a sculptural corner dome. */
    HorizonDome,

    /** Flowing Northern Lights silk curtains with phase-shifted atmospheric ribbons. */
    AuroraSilk,

    /** Four-node organic Monet mesh gradient with orbiting pigment pools and caustic bloom. */
    LiquidMesh,

    /** Layered translucent glass waves with folded light crests and topographic shimmer. */
    PrismWaves,

    /** Sculptural radial solar eclipse orb with concentric corona rings around [LiquidHeroShaderConfig.focalPoint]. */
    SolarOrb,

    /** Fluid spiral vortex with domain-warped satin folds and luminous swirling highlights. */
    VortexFlow,
}

/** Optical glass lens overlay styles for [LiquidHeroCard]. */
enum class LiquidHeroLensStyle {
    /** Classic circular optical glass lens anchored near a corner. */
    Orb,

    /** Primary corner glass sphere paired with a floating secondary accent droplet. */
    DualOrb,

    /** Angled capsule prism bar cutting softly across the hero corner. */
    PrismBar,

    /** Pure shader surface with no overlaid refractive glass lens. */
    None,
}

/**
 * Full runtime customization parameters for [LiquidHeroFluidBackground] and [LiquidHeroCard].
 *
 * All parameters are safely clamped before being forwarded to the AGSL/SkSL runtime shader.
 * Supply [customShaderSource] to render your own AGSL/SkSL program with the standard hero uniforms
 * (`resolution`, `time`, `isLight`, `intensity`, `scale`, `glowStrength`, `angleRad`, `focalPoint`,
 * `primaryColor`, `secondaryColor`, `tertiaryColor`, `glowColor`, `baseColor`).
 */
@Immutable
data class LiquidHeroShaderConfig(
    val style: LiquidHeroShaderStyle = LiquidHeroShaderStyle.HorizonDome,
    val animated: Boolean = false,
    val speed: Float = 1f,
    val scale: Float = 1f,
    val intensity: Float = 1f,
    val glowStrength: Float = 1f,
    val angleDegrees: Float = 0f,
    val focalPoint: Offset = Offset(0.24f, 0.82f),
    val customShaderSource: String? = null,
) {
    /** Returns a copy with all numeric uniforms clamped into safe, GPU-stable bounds. */
    fun normalized(): LiquidHeroShaderConfig =
        copy(
            speed = speed.takeIf { it.isFinite() }?.coerceIn(0f, 3f) ?: 1f,
            scale = scale.takeIf { it.isFinite() }?.coerceIn(0.4f, 2.5f) ?: 1f,
            intensity = intensity.takeIf { it.isFinite() }?.coerceIn(0.2f, 1.6f) ?: 1f,
            glowStrength = glowStrength.takeIf { it.isFinite() }?.coerceIn(0f, 1.5f) ?: 1f,
            angleDegrees = angleDegrees.takeIf { it.isFinite() }?.coerceIn(-180f, 180f) ?: 0f,
            focalPoint =
                Offset(
                    x = focalPoint.x.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0.24f,
                    y = focalPoint.y.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0.82f,
                ),
        )
}

/** Optical glass lens customization parameters for [LiquidHeroCard]. */
@Immutable
data class LiquidHeroLensConfig(
    val style: LiquidHeroLensStyle = LiquidHeroLensStyle.Orb,
    /** Explicit lens diameter, or [Dp.Unspecified] to auto-fit proportionally to card bounds. */
    val size: Dp = Dp.Unspecified,
    val blurRadius: Dp = 3.dp,
    val refractionHeight: Dp = 42.dp,
    val refractionAmount: Dp = 38.dp,
    val alignment: Alignment = Alignment.BottomEnd,
    val offsetXFraction: Float = 0.34f,
    val offsetYFraction: Float = 0.36f,
    val sheenAlpha: Float? = null,
) {
    fun normalized(): LiquidHeroLensConfig =
        copy(
            size = if (size == Dp.Unspecified) Dp.Unspecified else size.coerceIn(56.dp, 460.dp),
            blurRadius = blurRadius.coerceIn(0.dp, 28.dp),
            refractionHeight = refractionHeight.coerceIn(0.dp, 96.dp),
            refractionAmount = refractionAmount.coerceIn(0.dp, 96.dp),
            offsetXFraction = offsetXFraction.takeIf { it.isFinite() }?.coerceIn(-1f, 1f) ?: 0.34f,
            offsetYFraction = offsetYFraction.takeIf { it.isFinite() }?.coerceIn(-1f, 1f) ?: 0.36f,
            sheenAlpha = sheenAlpha?.takeIf { it.isFinite() }?.coerceIn(0f, 0.6f),
        )
}

/** Resolves the AGSL/SkSL source string for a [LiquidHeroShaderConfig]. */
fun resolveLiquidHeroShaderSource(config: LiquidHeroShaderConfig): String =
    config.customShaderSource?.takeIf { it.isNotBlank() }
        ?: when (config.style) {
            LiquidHeroShaderStyle.HorizonDome -> LiquidHeroCardShader
            LiquidHeroShaderStyle.AuroraSilk -> LiquidHeroAuroraSilkShader
            LiquidHeroShaderStyle.LiquidMesh -> LiquidHeroLiquidMeshShader
            LiquidHeroShaderStyle.PrismWaves -> LiquidHeroPrismWavesShader
            LiquidHeroShaderStyle.SolarOrb -> LiquidHeroSolarOrbShader
            LiquidHeroShaderStyle.VortexFlow -> LiquidHeroVortexFlowShader
        }

/** 1. HorizonDome: Classic diagonal sky horizon + sculptural corner dome. */
const val LiquidHeroCardShader: String = """
uniform float2 resolution;
uniform float time;
uniform float isLight;
uniform float intensity;
uniform float scale;
uniform float glowStrength;
uniform float angleRad;
uniform float2 focalPoint;
layout(color) uniform float4 primaryColor;
layout(color) uniform float4 secondaryColor;
layout(color) uniform float4 tertiaryColor;
layout(color) uniform float4 glowColor;
layout(color) uniform float4 baseColor;

float2 rot2(float2 v, float a) {
    float c = cos(a);
    float s = sin(a);
    return float2(v.x * c - v.y * s, v.x * s + v.y * c);
}

half4 main(float2 p) {
    float2 uvRaw = p / max(resolution, float2(1.0));
    float aspect = resolution.x / max(resolution.y, 1.0);
    float2 uv = rot2((uvRaw - 0.5) * scale, angleRad) + 0.5;
    float drift = sin(time * 0.55) * 0.032;

    float3 primary = primaryColor.rgb;
    float3 secondary = secondaryColor.rgb;
    float3 tertiary = tertiaryColor.rgb;
    float3 glow = glowColor.rgb;
    float3 baseTint = baseColor.rgb;
    float sat = clamp(intensity, 0.2, 1.6);
    float gStr = clamp(glowStrength, 0.0, 1.5);

    float diagY = 0.56 + 0.34 * uv.x + drift * 0.6;
    float gradT = clamp(uv.y / max(diagY, 0.05), 0.0, 1.0);
    float diagMask = smoothstep(-0.006, 0.006, uv.y - diagY);

    float2 domeCenter = float2(focalPoint.x * 0.75 + drift, 0.85 + focalPoint.y * 0.22);
    float2 domeDelta = (uvRaw - domeCenter) * float2(aspect, 1.0) * scale;
    float domeR = 0.50;
    float dDome = length(domeDelta) / domeR;
    float domeMask = 1.0 - smoothstep(0.985, 1.015, dDome);
    float domeHalo = (1.0 - smoothstep(1.0, 1.14, dDome)) * smoothstep(0.96, 1.0, dDome);
    float headerShade = 1.0 - smoothstep(0.06, 0.44, uvRaw.y);

    float4 lightOut = float4(0.0);
    if (isLight > 0.001) {
        float3 upperTop = mix(baseTint, secondary, clamp(0.34 * sat, 0.0, 1.0));
        float3 upperMid = mix(baseTint, primary, clamp(0.72 * sat, 0.0, 1.0));
        float3 upperEdge = mix(mix(primary, glow, 0.45), float3(1.0), 0.24 * gStr);
        float3 lowerPearl = mix(baseTint, secondary, clamp(0.62 * sat, 0.0, 1.0));

        float3 upperSky = mix(upperTop, upperMid, smoothstep(0.0, 0.58, gradT));
        upperSky = mix(upperSky, upperEdge, pow(max(gradT, 0.0001), 1.80));
        float3 col = mix(upperSky, lowerPearl, diagMask);

        float3 domeCore = mix(baseTint, tertiary, clamp(0.86 * sat, 0.0, 1.0));
        float3 domeRim = mix(mix(tertiary, glow, 0.58), float3(1.0), 0.26 * gStr);
        float3 domeBody = mix(domeCore, domeRim, smoothstep(0.42, 0.98, dDome));
        col = mix(col, domeBody, domeMask);
        col = mix(col, float3(1.0), domeHalo * 0.40 * gStr);
        col = mix(col, float3(1.0), headerShade * 0.14);
        lightOut = float4(clamp(col, 0.0, 1.0), 0.96);
    }

    float4 darkOut = float4(0.0);
    if (isLight < 0.999) {
        float3 upperTop = mix(baseTint, secondary, clamp(0.28 * sat, 0.0, 1.0));
        float3 upperMid = mix(baseTint, primary, clamp(0.72 * sat, 0.0, 1.0));
        float3 upperEdge = mix(mix(primary, glow, 0.72), float3(1.0), 0.14 * gStr);
        float3 lowerDeep = mix(baseTint, secondary, clamp(0.42 * sat, 0.0, 1.0));

        float3 upperSky = mix(upperTop, upperMid, smoothstep(0.0, 0.58, gradT));
        upperSky = mix(upperSky, upperEdge, pow(max(gradT, 0.0001), 1.85));
        float3 col = mix(upperSky, lowerDeep, diagMask);

        float3 domeCore = mix(baseTint, tertiary, clamp(0.84 * sat, 0.0, 1.0));
        float3 domeRim = mix(mix(tertiary, glow, 0.68), float3(1.0), 0.16 * gStr);
        float3 domeBody = mix(domeCore, domeRim, smoothstep(0.45, 0.98, dDome));
        col = mix(col, domeBody, domeMask);
        col = mix(col, domeRim, domeHalo * 0.28 * gStr);
        col = mix(col, baseTint, headerShade * 0.32);
        darkOut = float4(clamp(col, 0.0, 1.0), 0.94);
    }

    return half4(mix(darkOut, lightOut, clamp(isLight, 0.0, 1.0)));
}
"""

/** 2. AuroraSilk: Layered flowing Northern Lights silk curtains. */
const val LiquidHeroAuroraSilkShader: String = """
uniform float2 resolution;
uniform float time;
uniform float isLight;
uniform float intensity;
uniform float scale;
uniform float glowStrength;
uniform float angleRad;
uniform float2 focalPoint;
layout(color) uniform float4 primaryColor;
layout(color) uniform float4 secondaryColor;
layout(color) uniform float4 tertiaryColor;
layout(color) uniform float4 glowColor;
layout(color) uniform float4 baseColor;

float2 rot2(float2 v, float a) {
    float c = cos(a);
    float s = sin(a);
    return float2(v.x * c - v.y * s, v.x * s + v.y * c);
}

half4 main(float2 p) {
    float2 uvRaw = p / max(resolution, float2(1.0));
    float2 uv = rot2((uvRaw - 0.5) * scale, angleRad) + 0.5;
    float t = time * 0.65;
    float sat = clamp(intensity, 0.2, 1.6);
    float gStr = clamp(glowStrength, 0.0, 1.5);

    float wave1 = 0.34 + 0.14 * sin(uv.x * 4.4 + t) + 0.06 * cos(uv.x * 8.2 - t * 0.7);
    float wave2 = 0.58 + 0.16 * cos(uv.x * 3.6 - t * 0.85 + 1.1) + 0.05 * sin(uv.x * 7.4 + t * 1.1);
    float wave3 = 0.78 + 0.12 * sin(uv.x * 5.2 + t * 0.5 + 2.3);

    float r1 = exp(-abs(uv.y - wave1) * 5.2);
    float r2 = exp(-abs(uv.y - wave2) * 4.6);
    float r3 = exp(-abs(uv.y - wave3) * 5.8);
    float crest = smoothstep(0.65, 1.0, max(r1, r2)) * gStr;

    float3 bgLight = mix(baseColor.rgb, secondaryColor.rgb, 0.24 * sat);
    float3 bgDark = mix(baseColor.rgb, secondaryColor.rgb, 0.20 * sat);
    float3 col = mix(bgDark, bgLight, clamp(isLight, 0.0, 1.0));

    col = mix(col, primaryColor.rgb, clamp(r1 * 0.82 * sat, 0.0, 0.95));
    col = mix(col, tertiaryColor.rgb, clamp(r2 * 0.76 * sat, 0.0, 0.92));
    col = mix(col, secondaryColor.rgb, clamp(r3 * 0.65 * sat, 0.0, 0.85));

    float focalGlow = exp(-length(uvRaw - focalPoint) * 2.8) * 0.42 * gStr;
    col = mix(col, glowColor.rgb, clamp(crest * 0.45 + focalGlow, 0.0, 0.85));
    float sheen = (1.0 - smoothstep(0.0, 0.42, uvRaw.y)) * (isLight > 0.5 ? 0.16 : 0.08);
    col = mix(col, isLight > 0.5 ? float3(1.0) : baseColor.rgb, sheen);

    return half4(clamp(col, 0.0, 1.0), 0.96);
}
"""

/** 3. LiquidMesh: Four-node organic Monet metaball mesh gradient. */
const val LiquidHeroLiquidMeshShader: String = """
uniform float2 resolution;
uniform float time;
uniform float isLight;
uniform float intensity;
uniform float scale;
uniform float glowStrength;
uniform float angleRad;
uniform float2 focalPoint;
layout(color) uniform float4 primaryColor;
layout(color) uniform float4 secondaryColor;
layout(color) uniform float4 tertiaryColor;
layout(color) uniform float4 glowColor;
layout(color) uniform float4 baseColor;

float2 rot2(float2 v, float a) {
    float c = cos(a);
    float s = sin(a);
    return float2(v.x * c - v.y * s, v.x * s + v.y * c);
}

half4 main(float2 p) {
    float2 uvRaw = p / max(resolution, float2(1.0));
    float aspect = resolution.x / max(resolution.y, 1.0);
    float2 uv = rot2((uvRaw - 0.5) * scale, angleRad) + 0.5;
    float t = time * 0.52;
    float sat = clamp(intensity, 0.2, 1.6);
    float gStr = clamp(glowStrength, 0.0, 1.5);

    float2 n1 = float2(0.22 + 0.14 * sin(t), 0.24 + 0.12 * cos(t * 0.8));
    float2 n2 = float2(0.80 + 0.12 * cos(t * 0.9), 0.26 + 0.14 * sin(t * 1.1));
    float2 n3 = float2(focalPoint.x + 0.10 * cos(t * 0.7), focalPoint.y + 0.08 * sin(t * 0.6));
    float2 n4 = float2(0.76 + 0.12 * sin(t * 0.6 + 1.8), 0.78 + 0.10 * cos(t * 0.9));

    float2 asp = float2(aspect * 0.68, 1.0);
    float w1 = 1.0 / (0.14 + dot((uv - n1) * asp, (uv - n1) * asp) * 3.2);
    float w2 = 1.0 / (0.16 + dot((uv - n2) * asp, (uv - n2) * asp) * 3.0);
    float w3 = 1.0 / (0.14 + dot((uv - n3) * asp, (uv - n3) * asp) * 2.8);
    float w4 = 1.0 / (0.18 + dot((uv - n4) * asp, (uv - n4) * asp) * 3.1);
    float sumW = max(w1 + w2 + w3 + w4, 0.0001);

    float3 meshCol = (
        primaryColor.rgb * w1 +
        secondaryColor.rgb * w2 +
        tertiaryColor.rgb * w3 +
        glowColor.rgb * w4
    ) / sumW;

    float3 neutralBase = mix(baseColor.rgb, secondaryColor.rgb, 0.25);
    float3 col = mix(neutralBase, meshCol, clamp(0.78 * sat, 0.15, 1.0));

    float caustic = pow(clamp(w4 / sumW * 2.1, 0.0, 1.0), 2.0) * 0.42 * gStr;
    col = mix(col, isLight > 0.5 ? float3(1.0) : glowColor.rgb, clamp(caustic, 0.0, 0.65));
    float headerTint = (1.0 - smoothstep(0.05, 0.45, uvRaw.y)) * (isLight > 0.5 ? 0.14 : 0.22);
    col = mix(col, isLight > 0.5 ? float3(1.0) : baseColor.rgb, headerTint);

    return half4(clamp(col, 0.0, 1.0), 0.96);
}
"""

/** 4. PrismWaves: Layered folded glass wave bands with crisp specular crests. */
const val LiquidHeroPrismWavesShader: String = """
uniform float2 resolution;
uniform float time;
uniform float isLight;
uniform float intensity;
uniform float scale;
uniform float glowStrength;
uniform float angleRad;
uniform float2 focalPoint;
layout(color) uniform float4 primaryColor;
layout(color) uniform float4 secondaryColor;
layout(color) uniform float4 tertiaryColor;
layout(color) uniform float4 glowColor;
layout(color) uniform float4 baseColor;

float2 rot2(float2 v, float a) {
    float c = cos(a);
    float s = sin(a);
    return float2(v.x * c - v.y * s, v.x * s + v.y * c);
}

half4 main(float2 p) {
    float2 uvRaw = p / max(resolution, float2(1.0));
    float2 uv = rot2((uvRaw - 0.5) * scale, angleRad) + 0.5;
    float t = time * 0.72;
    float sat = clamp(intensity, 0.2, 1.6);
    float gStr = clamp(glowStrength, 0.0, 1.5);

    float b1 = 0.24 + 0.09 * sin(uv.x * 5.0 + t);
    float b2 = 0.46 + 0.11 * sin(uv.x * 4.2 - t * 0.8 + 1.2);
    float b3 = 0.68 + 0.10 * sin(uv.x * 5.6 + t * 0.65 + 2.4);
    float b4 = 0.86 + 0.08 * cos(uv.x * 4.8 - t * 0.55);

    float m1 = smoothstep(-0.015, 0.015, uv.y - b1);
    float m2 = smoothstep(-0.015, 0.015, uv.y - b2);
    float m3 = smoothstep(-0.015, 0.015, uv.y - b3);
    float m4 = smoothstep(-0.015, 0.015, uv.y - b4);

    float3 c0 = mix(baseColor.rgb, secondaryColor.rgb, clamp(0.38 * sat, 0.0, 1.0));
    float3 c1 = mix(baseColor.rgb, primaryColor.rgb, clamp(0.68 * sat, 0.0, 1.0));
    float3 c2 = mix(primaryColor.rgb, tertiaryColor.rgb, 0.52);
    float3 c3 = mix(baseColor.rgb, tertiaryColor.rgb, clamp(0.84 * sat, 0.0, 1.0));
    float3 c4 = mix(secondaryColor.rgb, glowColor.rgb, 0.55);

    float3 col = c0;
    col = mix(col, c1, m1);
    col = mix(col, c2, m2 * clamp(0.82 * sat, 0.0, 1.0));
    col = mix(col, c3, m3);
    col = mix(col, c4, m4 * 0.72);

    float edge =
        exp(-abs(uv.y - b1) * 42.0) +
        exp(-abs(uv.y - b2) * 38.0) +
        exp(-abs(uv.y - b3) * 38.0) +
        exp(-abs(uv.y - b4) * 44.0);
    float3 rimCol = isLight > 0.5 ? float3(1.0) : mix(glowColor.rgb, float3(1.0), 0.35);
    col = mix(col, rimCol, clamp(edge * 0.36 * gStr, 0.0, 0.75));

    float spot = exp(-length(uvRaw - focalPoint) * 2.5) * 0.24 * gStr;
    col = mix(col, glowColor.rgb, clamp(spot, 0.0, 0.5));

    return half4(clamp(col, 0.0, 1.0), 0.96);
}
"""

/** 5. SolarOrb: Sculptural radial eclipse orb with concentric atmospheric corona rings. */
const val LiquidHeroSolarOrbShader: String = """
uniform float2 resolution;
uniform float time;
uniform float isLight;
uniform float intensity;
uniform float scale;
uniform float glowStrength;
uniform float angleRad;
uniform float2 focalPoint;
layout(color) uniform float4 primaryColor;
layout(color) uniform float4 secondaryColor;
layout(color) uniform float4 tertiaryColor;
layout(color) uniform float4 glowColor;
layout(color) uniform float4 baseColor;

half4 main(float2 p) {
    float2 uv = p / max(resolution, float2(1.0));
    float aspect = resolution.x / max(resolution.y, 1.0);
    float t = time * 0.60;
    float sat = clamp(intensity, 0.2, 1.6);
    float gStr = clamp(glowStrength, 0.0, 1.5);

    float2 center = float2(
        clamp(focalPoint.x + 0.04 * sin(t), 0.05, 0.95),
        clamp(focalPoint.y + 0.03 * cos(t * 0.8), 0.05, 0.95)
    );
    float2 delta = (uv - center) * float2(aspect, 1.0) * scale;
    float dist = length(delta);

    float sweep = 0.5 + 0.5 * sin(atan(delta.y, delta.x) * 2.0 + angleRad + t * 0.7);
    float3 bg = mix(baseColor.rgb, secondaryColor.rgb, clamp((0.35 + 0.30 * uv.y) * sat, 0.0, 1.0));
    float3 corona = mix(primaryColor.rgb, tertiaryColor.rgb, sweep);

    float halo1 = exp(-dist * 2.2) * 0.85 * sat;
    float ring1 = exp(-abs(dist - (0.34 + 0.02 * sin(t))) * 14.0);
    float ring2 = exp(-abs(dist - (0.56 + 0.02 * cos(t * 0.9))) * 10.0) * 0.55;
    float coreMask = 1.0 - smoothstep(0.24, 0.27, dist);
    float rimGlow = exp(-abs(dist - 0.255) * 28.0) * gStr;

    float3 col = mix(bg, corona, clamp(halo1, 0.0, 0.92));
    col = mix(col, glowColor.rgb, clamp((ring1 + ring2) * 0.55 * gStr, 0.0, 0.85));

    float3 coreColor = mix(baseColor.rgb, tertiaryColor.rgb, clamp(0.75 * sat, 0.0, 1.0));
    float3 coreEdge = mix(glowColor.rgb, float3(1.0), isLight > 0.5 ? 0.35 : 0.18);
    float3 orb = mix(coreColor, coreEdge, smoothstep(0.06, 0.25, dist));
    col = mix(col, orb, coreMask);
    col = mix(col, isLight > 0.5 ? float3(1.0) : coreEdge, clamp(rimGlow * 0.65, 0.0, 0.85));

    return half4(clamp(col, 0.0, 1.0), 0.96);
}
"""

/** 6. VortexFlow: Fluid spiral swirl with domain-warped satin folds. */
const val LiquidHeroVortexFlowShader: String = """
uniform float2 resolution;
uniform float time;
uniform float isLight;
uniform float intensity;
uniform float scale;
uniform float glowStrength;
uniform float angleRad;
uniform float2 focalPoint;
layout(color) uniform float4 primaryColor;
layout(color) uniform float4 secondaryColor;
layout(color) uniform float4 tertiaryColor;
layout(color) uniform float4 glowColor;
layout(color) uniform float4 baseColor;

half4 main(float2 p) {
    float2 uv = p / max(resolution, float2(1.0));
    float aspect = resolution.x / max(resolution.y, 1.0);
    float t = time * 0.55;
    float sat = clamp(intensity, 0.2, 1.6);
    float gStr = clamp(glowStrength, 0.0, 1.5);

    float2 delta = (uv - focalPoint) * float2(aspect, 1.0) * scale;
    float r = length(delta);
    float a = atan(delta.y, delta.x) + angleRad;

    float swirl = a + 3.2 * exp(-r * 1.4) + t * 0.45;
    float fold1 = 0.5 + 0.5 * sin(swirl * 2.0 + r * 5.0 - t);
    float fold2 = 0.5 + 0.5 * cos(swirl * 3.0 - r * 4.2 + t * 0.8);
    float silk = smoothstep(0.18, 0.86, fold1 * 0.62 + fold2 * 0.38);

    float3 col = mix(baseColor.rgb, secondaryColor.rgb, clamp(0.38 * sat, 0.0, 1.0));
    col = mix(col, primaryColor.rgb, clamp(fold1 * 0.72 * sat, 0.0, 0.95));
    col = mix(col, tertiaryColor.rgb, clamp(fold2 * 0.64 * sat, 0.0, 0.90));

    float highlight = pow(max(silk, 0.0001), 2.6) * (0.42 + 0.32 * exp(-r * 2.0)) * gStr;
    float3 sheenCol = isLight > 0.5 ? mix(glowColor.rgb, float3(1.0), 0.45) : glowColor.rgb;
    col = mix(col, sheenCol, clamp(highlight, 0.0, 0.82));

    float headerShade = (1.0 - smoothstep(0.04, 0.38, uv.y)) * (isLight > 0.5 ? 0.12 : 0.24);
    col = mix(col, isLight > 0.5 ? float3(1.0) : baseColor.rgb, headerShade);

    return half4(clamp(col, 0.0, 1.0), 0.96);
}
"""
