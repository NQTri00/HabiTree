package com.mamxanh.app.core.components.design

import androidx.compose.runtime.Immutable

@Immutable
data class PlantMotionComponent(
    val id: String,
    val pivotX: Float,
    val pivotY: Float,
    val centerX: Float,
    val centerY: Float,
    val radiusX: Float,
    val radiusY: Float,
    val ampDeg: Float,
    val lagSeconds: Float,
    val breatheScale: Float = 1.0f,
)

@Immutable
data class PlantPhaseMotion(
    val maxStageInclusive: Int,
    val soilY: Float,
    val wholeBodyPivotX: Float,
    val wholeBodyPivotY: Float,
    val wholeBodyAmpDeg: Float,
    val wholeBodyBreathe: Float = 1.0f,
    val components: List<PlantMotionComponent>,
)

@Immutable
data class SpeciesMotionProfile(
    val breezePeriodSec: Float,
    val gustPeriodSec: Float,
    val gustAmpFactor: Float,
    val pokeImpulseDeg: Float,
    val phases: List<PlantPhaseMotion>,
)

internal fun speciesMotionProfileFor(species: String): SpeciesMotionProfile? =
    when (species) {
        "cactus" -> CACTUS_MOTION
        "cherry" -> CHERRY_MOTION
        "pine" -> PINE_MOTION
        "mandarin" -> MANDARIN_MOTION
        "pilea" -> PILEA_MOTION
        "aloe" -> ALOE_MOTION
        "lavender" -> LAVENDER_MOTION
        "snake" -> SNAKE_MOTION
        else -> null
    }

internal fun phaseMotionFor(
    species: String,
    stageIndex: Int,
): PlantPhaseMotion? {
    val profile = speciesMotionProfileFor(species) ?: return null
    return profile.phases.firstOrNull { stageIndex <= it.maxStageInclusive } ?: profile.phases.lastOrNull()
}

// 0. Cactus (Xương rồng hoa — Common, 6 stages)
// Stages 1-4: rigid green cactus body + soil stay 100% static.
// Stage 5: green body stays 100% static; top pink bud sways gently with zero static halo.
// Stage 6: green body stays 100% static; all 3 open pink flowers sway gently with zero static halos.
private val CACTUS_MOTION =
    SpeciesMotionProfile(
        breezePeriodSec = 3.2f,
        gustPeriodSec = 8.4f,
        gustAmpFactor = 0.45f,
        pokeImpulseDeg = 2.8f,
        phases =
            listOf(
                PlantPhaseMotion(
                    maxStageInclusive = 4,
                    soilY = 0.75f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.75f,
                    wholeBodyAmpDeg = 0.0f,
                    components = emptyList(),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 5,
                    soilY = 0.75f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.75f,
                    wholeBodyAmpDeg = 0.0f,
                    components =
                        listOf(
                            PlantMotionComponent("s5_top_bud", 0.54f, 0.48f, 0.54f, 0.42f, 0.095f, 0.085f, 1.55f, 0.06f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 6,
                    soilY = 0.75f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.75f,
                    wholeBodyAmpDeg = 0.0f,
                    components =
                        listOf(
                            PlantMotionComponent("s6_left_flower", 0.31f, 0.63f, 0.25f, 0.57f, 0.145f, 0.10f, 1.50f, 0.04f),
                            PlantMotionComponent("s6_crown_flower", 0.54f, 0.49f, 0.54f, 0.40f, 0.20f, 0.12f, 1.35f, 0.10f),
                            PlantMotionComponent("s6_right_flower", 0.73f, 0.62f, 0.76f, 0.56f, 0.115f, 0.085f, 1.55f, 0.16f),
                        ),
                ),
            ),
    )

// 1. Cherry (Đào hồng xuân — Rare, 9 stages, Woody)
// Pivot-biased outer-complete cutout eliminates both static background ghosts AND 2.5x trunk splits.
private val CHERRY_MOTION =
    SpeciesMotionProfile(
        breezePeriodSec = 3.4f,
        gustPeriodSec = 8.8f,
        gustAmpFactor = 0.65f,
        pokeImpulseDeg = 4.0f,
        phases =
            listOf(
                PlantPhaseMotion(
                    maxStageInclusive = 3,
                    soilY = 0.77f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.77f,
                    wholeBodyAmpDeg = 1.5f,
                    components =
                        listOf(
                            PlantMotionComponent("early_crown", 0.50f, 0.66f, 0.50f, 0.50f, 0.30f, 0.22f, 0.50f, 0.08f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 6,
                    soilY = 0.77f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.77f,
                    wholeBodyAmpDeg = 0.0f,
                    components =
                        listOf(
                            PlantMotionComponent("mid_left", 0.44f, 0.55f, 0.26f, 0.46f, 0.24f, 0.20f, 1.35f, 0.06f),
                            PlantMotionComponent("mid_crown", 0.48f, 0.44f, 0.49f, 0.26f, 0.26f, 0.20f, 1.20f, 0.13f),
                            PlantMotionComponent("mid_right", 0.61f, 0.53f, 0.74f, 0.45f, 0.22f, 0.19f, 1.45f, 0.20f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 9,
                    soilY = 0.77f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.77f,
                    wholeBodyAmpDeg = 0.0f,
                    components =
                        listOf(
                            PlantMotionComponent("mat_lower_left", 0.45f, 0.55f, 0.22f, 0.55f, 0.25f, 0.17f, 1.55f, 0.04f),
                            PlantMotionComponent("mat_upper_left", 0.47f, 0.42f, 0.28f, 0.31f, 0.26f, 0.19f, 1.30f, 0.09f),
                            PlantMotionComponent("mat_crown", 0.52f, 0.39f, 0.50f, 0.21f, 0.26f, 0.17f, 1.15f, 0.14f),
                            PlantMotionComponent("mat_upper_right", 0.58f, 0.43f, 0.73f, 0.32f, 0.24f, 0.19f, 1.25f, 0.19f),
                            PlantMotionComponent("mat_lower_right", 0.69f, 0.60f, 0.83f, 0.60f, 0.17f, 0.14f, 1.60f, 0.24f),
                        ),
                ),
            ),
    )

// 2. Pine (Thông xanh biếc — Legendary, 12 stages, Woody Bonsai)
private val PINE_MOTION =
    SpeciesMotionProfile(
        breezePeriodSec = 3.8f,
        gustPeriodSec = 9.4f,
        gustAmpFactor = 0.55f,
        pokeImpulseDeg = 3.4f,
        phases =
            listOf(
                PlantPhaseMotion(
                    maxStageInclusive = 4,
                    soilY = 0.75f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.75f,
                    wholeBodyAmpDeg = 1.35f,
                    components =
                        listOf(
                            PlantMotionComponent("early_needles", 0.50f, 0.66f, 0.50f, 0.52f, 0.28f, 0.20f, 0.45f, 0.08f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 8,
                    soilY = 0.75f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.75f,
                    wholeBodyAmpDeg = 0.0f,
                    components =
                        listOf(
                            PlantMotionComponent("mid_lower_left", 0.43f, 0.56f, 0.25f, 0.55f, 0.21f, 0.13f, 1.20f, 0.05f),
                            PlantMotionComponent("mid_top", 0.50f, 0.38f, 0.48f, 0.27f, 0.27f, 0.16f, 1.05f, 0.12f),
                            PlantMotionComponent("mid_right", 0.62f, 0.48f, 0.76f, 0.46f, 0.21f, 0.14f, 1.30f, 0.18f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 12,
                    soilY = 0.75f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.75f,
                    wholeBodyAmpDeg = 0.0f,
                    components =
                        listOf(
                            PlantMotionComponent("mat_lower_left", 0.43f, 0.58f, 0.22f, 0.58f, 0.23f, 0.13f, 1.20f, 0.05f),
                            PlantMotionComponent("mat_upper_left", 0.45f, 0.40f, 0.26f, 0.38f, 0.22f, 0.13f, 1.15f, 0.10f),
                            PlantMotionComponent("mat_crown", 0.51f, 0.35f, 0.52f, 0.22f, 0.34f, 0.17f, 1.00f, 0.16f),
                            PlantMotionComponent("mat_right", 0.64f, 0.47f, 0.80f, 0.45f, 0.23f, 0.16f, 1.30f, 0.22f),
                        ),
                ),
            ),
    )

// 3. Mandarin (Quýt nắng — Rare, 9 stages, Woody + Fruit)
private val MANDARIN_MOTION =
    SpeciesMotionProfile(
        breezePeriodSec = 3.5f,
        gustPeriodSec = 8.6f,
        gustAmpFactor = 0.60f,
        pokeImpulseDeg = 3.8f,
        phases =
            listOf(
                PlantPhaseMotion(
                    maxStageInclusive = 3,
                    soilY = 0.76f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.76f,
                    wholeBodyAmpDeg = 1.45f,
                    components =
                        listOf(
                            PlantMotionComponent("early_leaves", 0.50f, 0.65f, 0.50f, 0.50f, 0.28f, 0.22f, 0.45f, 0.08f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 6,
                    soilY = 0.76f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.76f,
                    wholeBodyAmpDeg = 0.0f,
                    components =
                        listOf(
                            PlantMotionComponent("mid_left", 0.44f, 0.52f, 0.23f, 0.48f, 0.23f, 0.20f, 1.35f, 0.06f),
                            PlantMotionComponent("mid_crown", 0.50f, 0.38f, 0.49f, 0.23f, 0.28f, 0.19f, 1.15f, 0.12f),
                            PlantMotionComponent("mid_right", 0.63f, 0.50f, 0.77f, 0.47f, 0.22f, 0.20f, 1.40f, 0.19f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 9,
                    soilY = 0.76f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.76f,
                    wholeBodyAmpDeg = 0.0f,
                    components =
                        listOf(
                            PlantMotionComponent("mat_lower_left", 0.43f, 0.54f, 0.22f, 0.49f, 0.27f, 0.24f, 1.45f, 0.04f),
                            PlantMotionComponent("mat_crown", 0.50f, 0.38f, 0.49f, 0.21f, 0.36f, 0.22f, 1.20f, 0.10f),
                            PlantMotionComponent("mat_upper_right", 0.64f, 0.44f, 0.78f, 0.36f, 0.22f, 0.18f, 1.35f, 0.16f),
                            PlantMotionComponent("mat_lower_right", 0.67f, 0.57f, 0.82f, 0.58f, 0.19f, 0.16f, 1.50f, 0.22f),
                        ),
                ),
            ),
    )

// 4. Pilea (Cỏ đồng tiền — Rare, 9 stages, Broadleaf)
private val PILEA_MOTION =
    SpeciesMotionProfile(
        breezePeriodSec = 3.0f,
        gustPeriodSec = 8.0f,
        gustAmpFactor = 0.65f,
        pokeImpulseDeg = 4.2f,
        phases =
            listOf(
                PlantPhaseMotion(
                    maxStageInclusive = 3,
                    soilY = 0.75f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.75f,
                    wholeBodyAmpDeg = 1.55f,
                    components =
                        listOf(
                            PlantMotionComponent("early_coins", 0.50f, 0.62f, 0.50f, 0.46f, 0.34f, 0.28f, 0.55f, 0.08f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 6,
                    soilY = 0.75f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.75f,
                    wholeBodyAmpDeg = 0.0f,
                    components =
                        listOf(
                            PlantMotionComponent("mid_left", 0.46f, 0.66f, 0.23f, 0.47f, 0.28f, 0.28f, 1.50f, 0.06f),
                            PlantMotionComponent("mid_center", 0.50f, 0.58f, 0.50f, 0.30f, 0.30f, 0.28f, 1.30f, 0.13f),
                            PlantMotionComponent("mid_right", 0.54f, 0.66f, 0.77f, 0.47f, 0.28f, 0.28f, 1.55f, 0.20f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 9,
                    soilY = 0.75f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.75f,
                    wholeBodyAmpDeg = 0.0f,
                    components =
                        listOf(
                            PlantMotionComponent("mat_lower_left", 0.46f, 0.68f, 0.19f, 0.56f, 0.25f, 0.23f, 1.60f, 0.04f),
                            PlantMotionComponent("mat_upper_left", 0.46f, 0.58f, 0.26f, 0.33f, 0.26f, 0.24f, 1.45f, 0.09f),
                            PlantMotionComponent("mat_crown", 0.51f, 0.50f, 0.53f, 0.22f, 0.28f, 0.23f, 1.30f, 0.14f),
                            PlantMotionComponent("mat_upper_right", 0.55f, 0.58f, 0.76f, 0.35f, 0.26f, 0.24f, 1.50f, 0.19f),
                            PlantMotionComponent("mat_lower_right", 0.55f, 0.68f, 0.80f, 0.56f, 0.24f, 0.23f, 1.65f, 0.24f),
                        ),
                ),
            ),
    )

// 5. Aloe (Nha đam mọng — Common, 6 stages, Succulent breathing + outer blade flex)
private val ALOE_MOTION =
    SpeciesMotionProfile(
        breezePeriodSec = 4.2f,
        gustPeriodSec = 10.0f,
        gustAmpFactor = 0.30f,
        pokeImpulseDeg = 2.2f,
        phases =
            listOf(
                PlantPhaseMotion(
                    maxStageInclusive = 2,
                    soilY = 0.71f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.71f,
                    wholeBodyAmpDeg = 0.65f,
                    wholeBodyBreathe = 1.014f,
                    components = emptyList(),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 4,
                    soilY = 0.71f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.71f,
                    wholeBodyAmpDeg = 0.0f,
                    wholeBodyBreathe = 1.014f,
                    components =
                        listOf(
                            PlantMotionComponent("mid_left", 0.46f, 0.68f, 0.24f, 0.44f, 0.28f, 0.29f, 0.65f, 0.06f, 1.014f),
                            PlantMotionComponent("mid_right", 0.54f, 0.68f, 0.76f, 0.44f, 0.28f, 0.29f, 0.70f, 0.14f, 1.014f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 6,
                    soilY = 0.71f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.71f,
                    wholeBodyAmpDeg = 0.0f,
                    wholeBodyBreathe = 1.014f,
                    components =
                        listOf(
                            PlantMotionComponent("mat_outer_left", 0.44f, 0.68f, 0.18f, 0.52f, 0.24f, 0.22f, 0.80f, 0.04f, 1.014f),
                            PlantMotionComponent("mat_inner_left", 0.47f, 0.65f, 0.34f, 0.30f, 0.23f, 0.34f, 0.65f, 0.10f, 1.015f),
                            PlantMotionComponent("mat_inner_right", 0.53f, 0.65f, 0.66f, 0.30f, 0.23f, 0.34f, 0.65f, 0.16f, 1.015f),
                            PlantMotionComponent("mat_outer_right", 0.56f, 0.68f, 0.82f, 0.52f, 0.24f, 0.22f, 0.85f, 0.22f, 1.014f),
                        ),
                ),
            ),
    )

// 7. Lavender (Oải hương tím — Common, 6 stages, Grass/Herb coherent wave)
private val LAVENDER_MOTION =
    SpeciesMotionProfile(
        breezePeriodSec = 2.6f,
        gustPeriodSec = 7.4f,
        gustAmpFactor = 0.75f,
        pokeImpulseDeg = 4.6f,
        phases =
            listOf(
                PlantPhaseMotion(
                    maxStageInclusive = 2,
                    soilY = 0.76f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.76f,
                    wholeBodyAmpDeg = 1.75f,
                    components =
                        listOf(
                            PlantMotionComponent("early_tuft", 0.50f, 0.68f, 0.50f, 0.48f, 0.32f, 0.26f, 0.55f, 0.07f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 4,
                    soilY = 0.76f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.76f,
                    wholeBodyAmpDeg = 0.0f,
                    components =
                        listOf(
                            PlantMotionComponent("mid_left", 0.46f, 0.72f, 0.22f, 0.38f, 0.27f, 0.38f, 1.75f, 0.05f),
                            PlantMotionComponent("mid_center", 0.50f, 0.70f, 0.50f, 0.30f, 0.28f, 0.40f, 1.60f, 0.11f),
                            PlantMotionComponent("mid_right", 0.54f, 0.72f, 0.78f, 0.38f, 0.27f, 0.38f, 1.80f, 0.17f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 6,
                    soilY = 0.76f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.76f,
                    wholeBodyAmpDeg = 0.0f,
                    components =
                        listOf(
                            PlantMotionComponent("mat_far_left", 0.44f, 0.72f, 0.17f, 0.44f, 0.23f, 0.32f, 1.95f, 0.04f),
                            PlantMotionComponent("mat_mid_left", 0.47f, 0.71f, 0.34f, 0.30f, 0.22f, 0.39f, 1.75f, 0.09f),
                            PlantMotionComponent("mat_center", 0.50f, 0.70f, 0.50f, 0.26f, 0.23f, 0.42f, 1.65f, 0.14f),
                            PlantMotionComponent("mat_mid_right", 0.53f, 0.71f, 0.66f, 0.30f, 0.22f, 0.39f, 1.80f, 0.19f),
                            PlantMotionComponent("mat_far_right", 0.56f, 0.72f, 0.83f, 0.44f, 0.23f, 0.32f, 2.00f, 0.24f),
                        ),
                ),
            ),
    )

// 8. Snake (Lưỡi hổ xanh — Common, 6 stages, Upright Succulent Blades)
private val SNAKE_MOTION =
    SpeciesMotionProfile(
        breezePeriodSec = 4.0f,
        gustPeriodSec = 9.6f,
        gustAmpFactor = 0.35f,
        pokeImpulseDeg = 2.4f,
        phases =
            listOf(
                PlantPhaseMotion(
                    maxStageInclusive = 2,
                    soilY = 0.77f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.77f,
                    wholeBodyAmpDeg = 0.75f,
                    wholeBodyBreathe = 1.014f,
                    components = emptyList(),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 4,
                    soilY = 0.77f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.77f,
                    wholeBodyAmpDeg = 0.0f,
                    wholeBodyBreathe = 1.014f,
                    components =
                        listOf(
                            PlantMotionComponent("mid_left", 0.46f, 0.72f, 0.28f, 0.38f, 0.24f, 0.38f, 0.70f, 0.05f, 1.014f),
                            PlantMotionComponent("mid_center", 0.50f, 0.70f, 0.50f, 0.30f, 0.24f, 0.42f, 0.60f, 0.10f, 1.015f),
                            PlantMotionComponent("mid_right", 0.54f, 0.72f, 0.72f, 0.38f, 0.24f, 0.38f, 0.75f, 0.15f, 1.014f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 6,
                    soilY = 0.77f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.77f,
                    wholeBodyAmpDeg = 0.0f,
                    wholeBodyBreathe = 1.014f,
                    components =
                        listOf(
                            PlantMotionComponent("mat_far_left", 0.45f, 0.73f, 0.23f, 0.45f, 0.21f, 0.34f, 0.80f, 0.04f, 1.014f),
                            PlantMotionComponent("mat_inner_left", 0.48f, 0.71f, 0.40f, 0.30f, 0.21f, 0.42f, 0.65f, 0.10f, 1.015f),
                            PlantMotionComponent("mat_inner_right", 0.52f, 0.71f, 0.60f, 0.30f, 0.21f, 0.42f, 0.68f, 0.16f, 1.015f),
                            PlantMotionComponent("mat_far_right", 0.55f, 0.73f, 0.77f, 0.45f, 0.21f, 0.34f, 0.85f, 0.22f, 1.014f),
                        ),
                ),
            ),
    )
