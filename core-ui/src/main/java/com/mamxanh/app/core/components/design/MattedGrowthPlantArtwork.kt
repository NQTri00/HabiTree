package com.mamxanh.app.core.components.design

import android.graphics.BitmapFactory
import android.provider.Settings
import android.util.LruCache
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Exact documented tier stage counts from `docs/economy-and-growth-balancing.md` §13 + `TreeLifecycle.kt`:
 * Common = 6 visual forms, Rare = 9 visual forms, Legendary = 12 visual forms.
 */
private val MATTED_STAGE_COUNTS: Map<String, Int> =
    mapOf(
        "aloe" to 6,
        "cactus" to 6,
        "lavender" to 6,
        "snake" to 6,
        "cherry" to 9,
        "mandarin" to 9,
        "pilea" to 9,
        "pine" to 12,
    )

private const val BITMAP_CACHE_CAPACITY = 32
private const val STAGE_CROSSFADE_MS = 280
private const val DEAD_SATURATION = 0.18f
private const val CRITICAL_SATURATION = 0.55f
private const val WILTING_SATURATION = 0.78f
private const val NANOS_PER_SECOND = 1_000_000_000f
private const val GUST_SHARPNESS = 4.0
private const val WIND_BIAS = 0.25f
private const val MASK_INNER_STOP = 0.78f
private const val SOIL_FEATHER_FRACTION = 0.035f

private val plantBitmapCache = LruCache<String, ImageBitmap>(BITMAP_CACHE_CAPACITY)

fun mattedStageCountFor(species: String): Int = MATTED_STAGE_COUNTS[species] ?: 0

internal fun resolveMattedStageIndex(
    species: String,
    stage: Int,
    stages: Int,
): Int {
    val maxStage = MATTED_STAGE_COUNTS[species] ?: return 0
    if (stage <= 0) return maxStage
    val denominator = if (stages > 1) stages - 1 else maxStage - 1
    if (denominator <= 0) return maxStage
    return (((stage - 1).coerceAtLeast(0) * (maxStage - 1)) / denominator + 1)
        .coerceIn(1, maxStage)
}

val LocalPlantReviewEnabled = staticCompositionLocalOf { false }

@Composable
fun MattedGrowthPlantArtwork(
    species: String,
    stage: Int,
    stages: Int,
    modifier: Modifier,
    dead: Boolean = false,
    tint: Color? = null,
    careCue: String = "HEALTHY",
    animated: Boolean = false,
    interactive: Boolean = false,
    windScale: Float = 1f,
) {
    val stageIndex = resolveMattedStageIndex(species, stage, stages)
    if (stageIndex <= 0) {
        BioFallbackPlant(species, modifier, dead, tint)
        return
    }
    val context = LocalContext.current
    val inspection = LocalInspectionMode.current
    val reducedMotion =
        remember(context, inspection) {
            inspection ||
                runCatching {
                    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
                }.getOrDefault(false)
        }
    val colorFilter =
        remember(dead, tint, careCue) {
            when {
                tint != null -> ColorFilter.tint(tint)
                dead -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(DEAD_SATURATION) })
                careCue.equals("CRITICAL", ignoreCase = true) ->
                    ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(CRITICAL_SATURATION) })
                careCue.equals("WILTING", ignoreCase = true) ->
                    ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(WILTING_SATURATION) })
                else -> null
            }
        }
    val targetAlpha = if (dead && tint == null) AppOpacity.VALUE_55 else AppOpacity.VALUE_1
    val shouldAnimate = animated && !dead && !reducedMotion && tint == null && speciesMotionProfileFor(species) != null

    if (reducedMotion || tint != null) {
        MattedStageBitmapImage(
            species = species,
            stageIndex = stageIndex,
            modifier = modifier.alpha(targetAlpha),
            dead = dead,
            tint = tint,
            colorFilter = colorFilter,
            animated = false,
            interactive = false,
        )
    } else {
        Crossfade(
            targetState = stageIndex,
            animationSpec = tween(durationMillis = STAGE_CROSSFADE_MS),
            label = "plant-stage-crossfade",
        ) { targetStage ->
            MattedStageBitmapImage(
                species = species,
                stageIndex = targetStage,
                modifier = modifier.alpha(targetAlpha),
                dead = dead,
                tint = tint,
                colorFilter = colorFilter,
                animated = shouldAnimate,
                interactive = interactive && shouldAnimate,
                windScale = windScale,
            )
        }
    }
}

@Composable
private fun MattedStageBitmapImage(
    species: String,
    stageIndex: Int,
    modifier: Modifier,
    dead: Boolean,
    tint: Color?,
    colorFilter: ColorFilter?,
    animated: Boolean,
    interactive: Boolean,
    windScale: Float = 1f,
) {
    val context = LocalContext.current
    val cacheKey = "$species:$stageIndex"
    val decoded: ImageBitmap? =
        if (LocalInspectionMode.current) {
            remember(cacheKey) {
                runCatching {
                    context.assets.open("plant_growth/$species/stage_$stageIndex.png").use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        } else {
            val asyncBitmap by
                produceState<ImageBitmap?>(initialValue = plantBitmapCache.get(cacheKey), cacheKey) {
                    if (value == null) {
                        val loaded =
                            withContext(Dispatchers.IO) {
                                runCatching {
                                    context.assets.open("plant_growth/$species/stage_$stageIndex.png").use { stream ->
                                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                                    }
                                }.getOrNull()
                            }
                        if (loaded != null) {
                            plantBitmapCache.put(cacheKey, loaded)
                        }
                        value = loaded
                    }
                }
            asyncBitmap
        }
    if (decoded == null) {
        BioFallbackPlant(species, modifier, dead, tint)
        return
    }
    val profile = if (animated) speciesMotionProfileFor(species) else null
    val phase = if (animated) phaseMotionFor(species, stageIndex) else null
    if (profile == null || phase == null) {
        Image(
            bitmap = decoded,
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Fit,
            colorFilter = colorFilter,
        )
        return
    }
    MultiComponentAnimatedPlant(
        bitmap = decoded,
        profile = profile,
        phase = phase,
        modifier = modifier,
        colorFilter = colorFilter,
        interactive = interactive,
        windScale = windScale,
    )
}

@Composable
private fun MultiComponentAnimatedPlant(
    bitmap: ImageBitmap,
    profile: SpeciesMotionProfile,
    phase: PlantPhaseMotion,
    modifier: Modifier,
    colorFilter: ColorFilter?,
    interactive: Boolean,
    windScale: Float = 1f,
) {
    var timeSec by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(profile, phase) {
        var startNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (startNanos == 0L) startNanos = frameNanos
                timeSec = (frameNanos - startNanos) / NANOS_PER_SECOND
            }
        }
    }
    val pokeAngle = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val interaction = remember { MutableInteractionSource() }
    val pokeModifier =
        if (interactive) {
            Modifier.clickable(interactionSource = interaction, indication = null) {
                scope.launch {
                    pokeAngle.snapTo(profile.pokeImpulseDeg)
                    pokeAngle.animateTo(
                        targetValue = 0f,
                        animationSpec =
                            spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow,
                            ),
                    )
                }
            }
        } else {
            Modifier
        }

    Canvas(modifier = modifier.then(pokeModifier)) {
        val scale = minOf(size.width / bitmap.width.toFloat(), size.height / bitmap.height.toFloat())
        val drawW = bitmap.width * scale
        val drawH = bitmap.height * scale
        val offsetX = (size.width - drawW) * 0.5f
        val offsetY = (size.height - drawH) * 0.5f
        val dstOffset = IntOffset(offsetX.roundToInt(), offsetY.roundToInt())
        val dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1))
        val bounds = Rect(offsetX, offsetY, offsetX + drawW, offsetY + drawH)
        val soilLineY = offsetY + drawH * phase.soilY
        val soilFeatherH = drawH * SOIL_FEATHER_FRACTION
        val poke = pokeAngle.value

        // 1. Anchored static soil + lower trunk base
        if (phase.wholeBodyAmpDeg > 0f) {
            // Early/mid whole-body mode: keep soil mound below soilY 100% anchored
            drawIntoCanvas { canvas ->
                canvas.saveLayer(bounds, Paint())
                drawImage(bitmap, dstOffset = dstOffset, dstSize = dstSize, colorFilter = colorFilter)
                drawRect(
                    brush =
                        Brush.verticalGradient(
                            0f to Color.Black,
                            1f to Color.Transparent,
                            startY = soilLineY - soilFeatherH,
                            endY = soilLineY + soilFeatherH,
                        ),
                    topLeft = Offset(offsetX, offsetY),
                    size = Size(drawW, (soilLineY + soilFeatherH - offsetY).coerceAtLeast(1f)),
                    blendMode = BlendMode.DstOut,
                )
                canvas.restore()
            }
            // Whole stem + leaves above soilY rotate rigidly around soil-line base pivot (ZERO horizontal stretch!)
            val baseWind = coherentWindSignal(timeSec, profile) * windScale
            val bodyAngle = phase.wholeBodyAmpDeg * baseWind + poke * 0.65f
            val bodyScaleY = 1f + (phase.wholeBodyBreathe - 1f) * (0.5f + 0.5f * sin(timeSec * 1.5f))
            val bodyPivot = Offset(offsetX + drawW * phase.wholeBodyPivotX, offsetY + drawH * phase.wholeBodyPivotY)
            drawIntoCanvas { canvas ->
                canvas.saveLayer(bounds, Paint())
                withTransform({
                    rotate(degrees = bodyAngle, pivot = bodyPivot)
                    scale(scaleX = 1f, scaleY = bodyScaleY, pivot = bodyPivot)
                }) {
                    drawImage(bitmap, dstOffset = dstOffset, dstSize = dstSize, colorFilter = colorFilter)
                    // Mask out soil mound below soilLineY so soil never moves
                    drawRect(
                        brush =
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                1f to Color.Black,
                                startY = soilLineY - soilFeatherH,
                                endY = soilLineY + soilFeatherH,
                            ),
                        topLeft = Offset(offsetX, soilLineY - soilFeatherH),
                        size = Size(drawW, (offsetY + drawH - (soilLineY - soilFeatherH)).coerceAtLeast(1f)),
                        blendMode = BlendMode.DstOut,
                    )
                    // Punch out any sub-components that will move slightly more on top
                    phase.components.forEach { comp ->
                        drawFeatheredEllipse(offsetX, offsetY, drawW, drawH, comp, BlendMode.DstOut)
                    }
                }
                canvas.restore()
            }
            // Sub-components inherit base bodyAngle + add their own small lagged flex (same wind direction!)
            phase.components.forEach { comp ->
                val compWind = coherentWindSignal((timeSec - comp.lagSeconds).coerceAtLeast(0f), profile) * windScale
                val compAngle = bodyAngle + comp.ampDeg * compWind + poke * 0.35f
                val compScaleY = 1f + (comp.breatheScale - 1f) * (0.5f + 0.5f * sin((timeSec - comp.lagSeconds) * 1.5f))
                val compPivot = Offset(offsetX + drawW * comp.pivotX, offsetY + drawH * comp.pivotY)
                drawComponentLayer(
                    bitmap,
                    dstOffset,
                    dstSize,
                    bounds,
                    offsetX,
                    offsetY,
                    drawW,
                    drawH,
                    comp,
                    compAngle,
                    compScaleY,
                    compPivot,
                    colorFilter,
                )
            }
        } else {
            // Mature anchored-trunk mode: draw static trunk + soil with moving branch/leaf masks punched out
            drawIntoCanvas { canvas ->
                canvas.saveLayer(bounds, Paint())
                drawImage(bitmap, dstOffset = dstOffset, dstSize = dstSize, colorFilter = colorFilter)
                phase.components.forEach { comp ->
                    drawFeatheredEllipse(offsetX, offsetY, drawW, drawH, comp, BlendMode.DstOut)
                }
                canvas.restore()
            }
            // Draw each independent branch/leaf cluster with small coherent lag (same wind direction, never opposite!)
            phase.components.forEach { comp ->
                val compWind = coherentWindSignal((timeSec - comp.lagSeconds).coerceAtLeast(0f), profile) * windScale
                val compAngle = comp.ampDeg * compWind + poke
                val compScaleY = 1f + (comp.breatheScale - 1f) * (0.5f + 0.5f * sin((timeSec - comp.lagSeconds) * 1.5f))
                val compPivot = Offset(offsetX + drawW * comp.pivotX, offsetY + drawH * comp.pivotY)
                drawComponentLayer(
                    bitmap,
                    dstOffset,
                    dstSize,
                    bounds,
                    offsetX,
                    offsetY,
                    drawW,
                    drawH,
                    comp,
                    compAngle,
                    compScaleY,
                    compPivot,
                    colorFilter,
                )
            }
        }
    }
}

private fun DrawScope.drawComponentLayer(
    bitmap: ImageBitmap,
    dstOffset: IntOffset,
    dstSize: IntSize,
    bounds: Rect,
    offsetX: Float,
    offsetY: Float,
    drawW: Float,
    drawH: Float,
    comp: PlantMotionComponent,
    angleDeg: Float,
    scaleY: Float,
    pivot: Offset,
    colorFilter: ColorFilter?,
) {
    drawIntoCanvas { canvas ->
        canvas.saveLayer(bounds, Paint())
        withTransform({
            rotate(degrees = angleDeg, pivot = pivot)
            scale(scaleX = 1f, scaleY = scaleY, pivot = pivot)
        }) {
            drawImage(bitmap, dstOffset = dstOffset, dstSize = dstSize, colorFilter = colorFilter)
            drawFeatheredEllipse(offsetX, offsetY, drawW, drawH, comp, BlendMode.DstIn)
        }
        canvas.restore()
    }
}

private fun DrawScope.drawFeatheredEllipse(
    offsetX: Float,
    offsetY: Float,
    drawW: Float,
    drawH: Float,
    comp: PlantMotionComponent,
    blendMode: BlendMode,
) {
    val cx = offsetX + drawW * comp.centerX
    val cy = offsetY + drawH * comp.centerY
    val rx = (drawW * comp.radiusX).coerceAtLeast(1f)
    val ry = (drawH * comp.radiusY).coerceAtLeast(1f)
    withTransform({
        translate(left = cx, top = cy)
        scale(scaleX = 1f, scaleY = ry / rx, pivot = Offset.Zero)
    }) {
        drawCircle(
            brush =
                Brush.radialGradient(
                    0f to Color.Black,
                    MASK_INNER_STOP to Color.Black,
                    1f to Color.Transparent,
                    center = Offset.Zero,
                    radius = rx,
                ),
            radius = rx,
            center = Offset.Zero,
            blendMode = blendMode,
        )
    }
}

/**
 * Asymmetric coherent breeze + passing gust signal in roughly [-0.6, +1.6].
 * All components sample this same signal with small lag offsets (<= 0.24s) so branches
 * ripple naturally in the same wind direction and never fight oppositely.
 */
private fun coherentWindSignal(
    timeSec: Float,
    profile: SpeciesMotionProfile,
): Float {
    val breezeAngle = (timeSec / profile.breezePeriodSec) * (2.0 * PI)
    val breeze = sin(breezeAngle).toFloat() * 0.75f + WIND_BIAS
    val gustPhase = ((timeSec % profile.gustPeriodSec) / profile.gustPeriodSec).toDouble()
    val gust = sin(gustPhase * PI).coerceAtLeast(0.0).pow(GUST_SHARPNESS).toFloat() * profile.gustAmpFactor
    return breeze + gust
}

@Preview(showBackground = true)
@Composable
private fun MattedGrowthPlantArtworkPreview() {
    Row {
        Box(Modifier.size(AppDimensions.Dp80)) {
            MattedGrowthPlantArtwork(species = "aloe", stage = 6, stages = 6, modifier = Modifier.size(AppDimensions.Dp80))
        }
        Box(Modifier.size(AppDimensions.Dp80)) {
            MattedGrowthPlantArtwork(species = "cherry", stage = 9, stages = 9, modifier = Modifier.size(AppDimensions.Dp80))
        }
        Box(Modifier.size(AppDimensions.Dp80)) {
            MattedGrowthPlantArtwork(species = "pine", stage = 12, stages = 12, modifier = Modifier.size(AppDimensions.Dp80))
        }
    }
}
