package com.mamxanh.app.feature.tree.presentation.ui.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.design.*
import com.mamxanh.core.ui.R
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

private const val GRID_STROKE_PIXELS = 1f
private const val REVIEW_MAX_WIND = 2.5f
private const val REVIEW_PLAY_STEP_MS = 700L

@Composable
fun TreeHero(
    state: TreeHeroState,
    onAction: (TreeHeroAction) -> Unit,
) {
    val home = state.home
    val dead = state.dead
    val p = bp
    val reviewEnabled = LocalPlantReviewEnabled.current && mattedStageCountFor(state.species) > 0 && !dead
    val maxReviewStage = state.stages.coerceAtLeast(mattedStageCountFor(state.species).coerceAtLeast(1))
    var reviewStage by remember(state.species, state.stage, maxReviewStage) {
        mutableIntStateOf(state.stage.coerceIn(1, maxReviewStage))
    }
    var reviewWind by remember(state.species) { mutableFloatStateOf(1f) }
    var reviewPlaying by remember(state.species) { mutableStateOf(false) }
    LaunchedEffect(reviewEnabled, reviewPlaying, state.species, maxReviewStage) {
        if (!reviewEnabled || !reviewPlaying) return@LaunchedEffect
        if (reviewStage >= maxReviewStage) reviewStage = 1
        while (reviewPlaying) {
            delay(REVIEW_PLAY_STEP_MS)
            reviewStage = if (reviewStage >= maxReviewStage) 1 else reviewStage + 1
        }
    }
    val displayedStage = if (reviewEnabled) reviewStage else state.stage
    val displayedWind = if (reviewEnabled) reviewWind else 1f
    val configuration = LocalConfiguration.current
    val narrow = configuration.screenWidthDp < AppThemeEffects.COMPACT_WIDTH
    val landscape = configuration.screenHeightDp < AppThemeEffects.COMPACT_HEIGHT
    val shape = bioShape(AppRadii.VALUE_26)
    val horizontalPadding = if (narrow) AppDimensions.Dp15 else AppDimensions.Dp19
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(
                AppDimensions.Dp5,
                shape,
                ambientColor = p.deep.copy(alpha = AppOpacity.VALUE_35),
                spotColor = p.deep.copy(alpha = AppOpacity.VALUE_30),
            ).background(remember(p) { bioHeroBrush(p) }, shape)
            .border(AppDimensions.Dp1, AppColors.White.copy(alpha = AppOpacity.VALUE_75), shape)
            .clip(shape)
            .drawBehind {
                val step = AppDimensions.Dp24.toPx()
                val grid = AppColors.White.copy(alpha = AppOpacity.VALUE_08)
                var x = 0f
                while (x < size.width) {
                    drawLine(grid, Offset(x, 0f), Offset(x, size.height), GRID_STROKE_PIXELS)
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(grid, Offset(0f, y), Offset(size.width, y), GRID_STROKE_PIXELS)
                    y += step
                }
                val right = size.width - AppDimensions.Dp12.toPx()
                val top = AppDimensions.Dp12.toPx()
                val length = AppDimensions.Dp18.toPx()
                val outline = p.deep.copy(alpha = AppOpacity.VALUE_45)
                drawLine(outline, Offset(right - length, top), Offset(right, top), AppDimensions.Dp1.toPx())
                drawLine(outline, Offset(right, top), Offset(right, top + length), AppDimensions.Dp1.toPx())
            }.padding(start = horizontalPadding, end = horizontalPadding, top = AppDimensions.Dp15, bottom = AppDimensions.Dp19),
    ) {
        Row(
            Modifier.fillMaxWidth().height(AppDimensions.Dp48),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BioTag(state.stageLabel, dot = true)
            if (home) {
                BioTextAction(stringResource(R.string.copy_doi_cay_fada9c), { onAction(TreeHeroAction.ChooseTree) }, "next")
            } else {
                BioTextAction(
                    if (state.selectedOnHome) {
                        stringResource(
                            R.string.copy_tren_trang_chu_e7c2f5,
                        )
                    } else {
                        stringResource(R.string.copy_dat_o_trang_chu_d8241c)
                    },
                    {
                        onAction(TreeHeroAction.PinTree)
                    },
                )
            }
        }
        Spacer(Modifier.height(AppDimensions.Dp2))
        val artHeight =
            when {
                home && landscape && !narrow -> AppDimensions.Dp104
                landscape -> AppDimensions.Dp100
                home && state.compact -> AppDimensions.HomeShortHeroArtworkHeight
                home -> AppDimensions.HomeHeroArtworkHeight
                state.compact -> AppDimensions.TreeShortHeroArtworkHeight
                narrow -> AppDimensions.TreeNarrowHeroArtworkHeight
                else -> AppDimensions.TreeHeroArtworkHeight
            }
        Box(
            Modifier.fillMaxWidth().height(artHeight).then(
                if (home) {
                    Modifier
                        .semantics { contentDescription = state.name }
                        .clickable { onAction(TreeHeroAction.OpenTree) }
                } else {
                    Modifier
                },
            ),
            contentAlignment = Alignment.Center,
        ) {
            val plantHeight = if (home) artHeight else artHeight - AppDimensions.Dp8
            val artwork =
                Modifier
                    .height(plantHeight)
                    .fillMaxWidth()
            MattedGrowthPlantArtwork(
                species = state.species,
                stage = displayedStage,
                stages = state.stages,
                modifier = artwork,
                dead = dead,
                animated = true,
                interactive = !home,
                windScale = displayedWind,
            )
            val accessory = state.accessoryIcon
            if (accessory != null &&
                !dead
            ) {
                Box(
                    Modifier
                        .align(
                            Alignment.TopEnd,
                        ).padding(
                            top = AppDimensions.Dp55,
                            end = AppDimensions.Dp14,
                        ).size(
                            AppDimensions.Dp32,
                        ).background(
                            AppColors.White.copy(alpha = AppOpacity.VALUE_6),
                            RoundedCornerShape(50),
                        ).border(AppDimensions.Dp1, p.accent, RoundedCornerShape(50)),
                    contentAlignment = Alignment.Center,
                ) {
                    Bi(accessory, size = AppIcons.SIZE_23)
                }
            }
            if (!home &&
                state.canBrowseTrees
            ) {
                BioIconButton(
                    "back",
                    {
                        onAction(TreeHeroAction.PreviousTree)
                    },
                    Modifier
                        .align(
                            Alignment.CenterStart,
                        ).offset(
                            x = AppDimensions.DpMinus6,
                        ),
                    boxed = true,
                    iconSize = AppIcons.SIZE_18,
                    tint = p.deep,
                    label = stringResource(R.string.copy_cay_truoc_6648b1),
                )
                BioIconButton(
                    "next",
                    {
                        onAction(TreeHeroAction.NextTree)
                    },
                    Modifier
                        .align(
                            Alignment.CenterEnd,
                        ).offset(
                            x = AppDimensions.Dp6,
                        ),
                    boxed = true,
                    iconSize = AppIcons.SIZE_18,
                    tint = p.deep,
                    label = stringResource(R.string.copy_cay_tiep_theo_242116),
                )
            }
        }
        Spacer(Modifier.height(AppDimensions.Dp10))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp8),
        ) {
            Column(Modifier.weight(1f)) {
                Bt(
                    state.name,
                    size = AppTypography.SIZE_21,
                    line = AppTypography.LINE_HEIGHT_28_35,
                    bold = true,
                    spacing = AppTypography.TRACKING_MINUS_7,
                )
                Bt(
                    stringResource(R.string.copy_0_1_giai_doan_869247, displayedStage, state.stages),
                    size = AppTypography.SIZE_12,
                    tint = p.muted,
                    line = AppTypography.LINE_HEIGHT_21_7,
                )
            }
            val waterCountdown = if (!dead && state.watered) rememberEffectCountdownText(state.wateredUntil) else null
            val fertilizerCountdown = if (!dead) rememberEffectCountdownText(state.fertilizerEndsAt) else null
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp4),
            ) {
                BioTag(
                    if (dead) {
                        stringResource(R.string.copy_kho_heo_bf546a)
                    } else if (state.watered) {
                        val wet = stringResource(R.string.copy_du_nuoc_c17aa8)
                        if (waterCountdown != null) "$wet · $waterCountdown" else wet
                    } else {
                        stringResource(R.string.copy_can_tuoi_a0957f)
                    },
                    "water",
                )
                if (fertilizerCountdown != null) {
                    BioTag(fertilizerCountdown, "fertilizer")
                }
            }
        }
        Spacer(Modifier.height(AppDimensions.Dp12))
        BioProgress(state.progress / 100f, white = true)
        Spacer(Modifier.height(AppDimensions.Dp6))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Bt(state.growthCaption, size = AppTypography.SIZE_10, tint = p.muted, line = AppTypography.LINE_HEIGHT_18_6)
            Bt("${state.progress}%", size = AppTypography.SIZE_11, tint = p.deep, mono = true, line = AppTypography.LINE_HEIGHT_18_6)
        }
        if (reviewEnabled) {
            Spacer(Modifier.height(AppDimensions.Dp12))
            FullAccessPlantReviewPanel(
                stage = reviewStage,
                maxStage = maxReviewStage,
                windScale = reviewWind,
                playing = reviewPlaying,
                onStageChange = {
                    reviewPlaying = false
                    reviewStage = it
                },
                onWindChange = { reviewWind = it },
                onTogglePlay = { reviewPlaying = !reviewPlaying },
                onReset = {
                    reviewPlaying = false
                    reviewStage = state.stage.coerceIn(1, maxReviewStage)
                    reviewWind = 1f
                },
            )
        }
        if (home) {
            Spacer(Modifier.height(AppDimensions.Dp13))
            if (LocalDensity.current.fontScale >
                AppThemeEffects.LARGE_FONT_SCALE
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp10)) {
                    BioButton(
                        if (state.watered)stringResource(R.string.copy_da_tuoi_de2042) else stringResource(R.string.copy_tuoi_cay_0990f6),
                        {
                            onAction(TreeHeroAction.Water)
                        },
                        Modifier.fillMaxWidth(),
                        "water",
                        enabled =
                            !state.watered && !dead && !state.busy,
                    )
                    BioButton(
                        stringResource(R.string.copy_trang_tri_d48231),
                        { onAction(TreeHeroAction.Decorate) },
                        Modifier.fillMaxWidth(),
                        "spark",
                        secondary = true,
                        enabled =
                            !dead && !state.busy,
                    )
                }
            } else {
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp10)) {
                    BioButton(
                        if (state.watered)stringResource(R.string.copy_da_tuoi_de2042) else stringResource(R.string.copy_tuoi_cay_0990f6),
                        {
                            onAction(TreeHeroAction.Water)
                        },
                        Modifier.weight(1f).fillMaxHeight(),
                        "water",
                        enabled =
                            !state.watered && !dead && !state.busy,
                        labelSize = if (narrow)AppTypography.SIZE_12 else AppTypography.SIZE_14,
                    )
                    BioButton(
                        stringResource(R.string.copy_trang_tri_d48231),
                        {
                            onAction(TreeHeroAction.Decorate)
                        },
                        Modifier.weight(1f).fillMaxHeight(),
                        "spark",
                        secondary = true,
                        enabled =
                            !dead && !state.busy,
                        labelSize = if (narrow)AppTypography.SIZE_12 else AppTypography.SIZE_14,
                    )
                }
            }
        }
    }
}

@Composable
private fun FullAccessPlantReviewPanel(
    stage: Int,
    maxStage: Int,
    windScale: Float,
    playing: Boolean,
    onStageChange: (Int) -> Unit,
    onWindChange: (Float) -> Unit,
    onTogglePlay: () -> Unit,
    onReset: () -> Unit,
) {
    val p = bp
    val panelShape = bioShape(AppRadii.VALUE_16)
    val chipShape = RoundedCornerShape(AppDimensions.Dp9)
    val sliderColors =
        SliderDefaults.colors(
            thumbColor = p.deep,
            activeTrackColor = p.deep,
            inactiveTrackColor = p.line,
        )
    Column(
        Modifier
            .fillMaxWidth()
            .background(AppColors.White.copy(alpha = AppOpacity.VALUE_65), panelShape)
            .border(AppDimensions.Dp1, AppColors.White.copy(alpha = AppOpacity.VALUE_8), panelShape)
            .padding(horizontal = AppDimensions.Dp12, vertical = AppDimensions.Dp10),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp6), verticalAlignment = Alignment.CenterVertically) {
                Bt("Growth", size = AppTypography.SIZE_11, tint = p.muted)
                Bt("$stage/$maxStage", size = AppTypography.SIZE_11, tint = p.deep, mono = true, semi = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp6)) {
                Box(
                    Modifier
                        .clip(chipShape)
                        .background(AppColors.White, chipShape)
                        .border(AppDimensions.Dp1, p.line, chipShape)
                        .clickable(onClick = onTogglePlay)
                        .padding(horizontal = AppDimensions.Dp9, vertical = AppDimensions.Dp4),
                ) {
                    Bt(if (playing) "Pause" else "Play", size = AppTypography.SIZE_11, tint = p.deep, semi = true)
                }
                Box(
                    Modifier
                        .clip(chipShape)
                        .background(AppColors.White, chipShape)
                        .border(AppDimensions.Dp1, p.line, chipShape)
                        .clickable(onClick = onReset)
                        .padding(horizontal = AppDimensions.Dp9, vertical = AppDimensions.Dp4),
                ) {
                    Bt("Reset", size = AppTypography.SIZE_11, tint = p.deep, semi = true)
                }
            }
        }
        Slider(
            value = stage.toFloat(),
            onValueChange = { onStageChange(it.roundToInt().coerceIn(1, maxStage)) },
            valueRange = 1f..maxStage.toFloat(),
            steps = (maxStage - 2).coerceAtLeast(0),
            colors = sliderColors,
            modifier = Modifier.fillMaxWidth().height(AppDimensions.Dp28),
        )
        Spacer(Modifier.height(AppDimensions.Dp4))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp6),
        ) {
            Bt("Wind", size = AppTypography.SIZE_11, tint = p.muted)
            Bt(
                String.format(Locale.US, "%.1fx", windScale),
                size = AppTypography.SIZE_11,
                tint = p.deep,
                mono = true,
                semi = true,
            )
        }
        Slider(
            value = windScale,
            onValueChange = { onWindChange(((it * 10f).roundToInt() / 10f).coerceIn(0f, REVIEW_MAX_WIND)) },
            valueRange = 0f..REVIEW_MAX_WIND,
            colors = sliderColors,
            modifier = Modifier.fillMaxWidth().height(AppDimensions.Dp28),
        )
    }
}

@Preview(name = "Home tree hero", widthDp = 335, showBackground = true)
@Preview(name = "Home tree hero at large text", widthDp = 280, fontScale = 1.5f, showBackground = true)
@Composable
private fun TreeHeroPreview() {
    TreeHero(
        TreeHeroState(
            species = "cherry",
            name = "Spring cherry",
            stageLabel = "Growing",
            growthCaption = "Growing with you",
            stage = 3,
            stages = 9,
            progress = 46,
            home = true,
            compact = false,
            dead = false,
            watered = true,
            busy = false,
            selectedOnHome = true,
            canBrowseTrees = false,
            accessoryIcon = null,
        ),
    ) {}
}

@Preview(name = "Full Access tree hero review controls", widthDp = 335, showBackground = true)
@Composable
fun TreeHeroFullAccessReviewPreview() {
    CompositionLocalProvider(LocalPlantReviewEnabled provides true) {
        TreeHero(
            TreeHeroState(
                species = "cherry",
                name = "Spring cherry",
                stageLabel = "Mature",
                growthCaption = "Fully grown",
                stage = 9,
                stages = 9,
                progress = 100,
                home = true,
                compact = false,
                dead = false,
                watered = false,
                busy = false,
                selectedOnHome = true,
                canBrowseTrees = false,
                accessoryIcon = null,
            ),
        ) {}
    }
}
