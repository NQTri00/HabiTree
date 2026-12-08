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
        "cactus" -> null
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

// 1. Cherry (Đào hồng xuân — Rare, 9 stages, Woody)
// Early (1-3): whole stem sways from soil pivot + upper leaves flex slightly more.
// Middle (4-6): anchored trunk + 3 budding branch clusters with coherent small lags.
// Mature (7-9): anchored trunk + left pad, upper crown, right pad with coherent lags.
private val CHERRY_MOTION =
    SpeciesMotionProfile(
        breezePeriodSec = 3.4f,
        gustPeriodSec = 8.8f,
        gustAmpFactor = 0.65f,
        pokeImpulseDeg = 4.5f,
        phases =
            listOf(
                PlantPhaseMotion(
                    maxStageInclusive = 3,
                    soilY = 0.83f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.83f,
                    wholeBodyAmpDeg = 1.8f,
                    components =
                        listOf(
                            PlantMotionComponent("early_crown", 0.50f, 0.72f, 0.50f, 0.54f, 0.38f, 0.26f, 0.55f, 0.08f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 6,
                    soilY = 0.83f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.83f,
                    wholeBodyAmpDeg = 0.45f,
                    components =
                        listOf(
                            PlantMotionComponent("mid_left", 0.45f, 0.54f, 0.25f, 0.43f, 0.29f, 0.28f, 1.55f, 0.06f),
                            PlantMotionComponent("mid_crown", 0.50f, 0.46f, 0.50f, 0.28f, 0.34f, 0.26f, 1.30f, 0.13f),
                            PlantMotionComponent("mid_right", 0.56f, 0.54f, 0.75f, 0.45f, 0.29f, 0.28f, 1.65f, 0.20f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 9,
                    soilY = 0.85f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.85f,
                    wholeBodyAmpDeg = 0.0f,
                    components =
                        listOf(
                            PlantMotionComponent("mat_lower_left", 0.42f, 0.54f, 0.20f, 0.54f, 0.28f, 0.26f, 1.75f, 0.04f),
                            PlantMotionComponent("mat_upper_left", 0.46f, 0.42f, 0.32f, 0.26f, 0.30f, 0.25f, 1.45f, 0.10f),
                            PlantMotionComponent("mat_upper_right", 0.55f, 0.42f, 0.68f, 0.27f, 0.30f, 0.25f, 1.40f, 0.16f),
                            PlantMotionComponent("mat_lower_right", 0.60f, 0.56f, 0.80f, 0.58f, 0.26f, 0.24f, 1.85f, 0.22f),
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
        pokeImpulseDeg = 3.8f,
        phases =
            listOf(
                PlantPhaseMotion(
                    maxStageInclusive = 4,
                    soilY = 0.81f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.81f,
                    wholeBodyAmpDeg = 1.6f,
                    components =
                        listOf(
                            PlantMotionComponent("early_needles", 0.50f, 0.72f, 0.50f, 0.56f, 0.34f, 0.22f, 0.45f, 0.08f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 8,
                    soilY = 0.82f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.82f,
                    wholeBodyAmpDeg = 0.35f,
                    components =
                        listOf(
                            PlantMotionComponent("mid_lower_left", 0.46f, 0.56f, 0.28f, 0.52f, 0.26f, 0.21f, 1.35f, 0.05f),
                            PlantMotionComponent("mid_top", 0.50f, 0.42f, 0.48f, 0.28f, 0.34f, 0.23f, 1.15f, 0.12f),
                            PlantMotionComponent("mid_right", 0.56f, 0.50f, 0.74f, 0.44f, 0.28f, 0.23f, 1.45f, 0.18f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 12,
                    soilY = 0.85f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.85f,
                    wholeBodyAmpDeg = 0.0f,
                    components =
                        listOf(
                            PlantMotionComponent("mat_lower_left", 0.45f, 0.58f, 0.21f, 0.56f, 0.27f, 0.20f, 1.35f, 0.05f),
                            PlantMotionComponent("mat_upper_left", 0.46f, 0.42f, 0.27f, 0.34f, 0.28f, 0.21f, 1.25f, 0.10f),
                            PlantMotionComponent("mat_crown", 0.52f, 0.36f, 0.54f, 0.22f, 0.36f, 0.23f, 1.10f, 0.16f),
                            PlantMotionComponent("mat_right", 0.58f, 0.48f, 0.80f, 0.46f, 0.28f, 0.23f, 1.45f, 0.22f),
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
        pokeImpulseDeg = 4.4f,
        phases =
            listOf(
                PlantPhaseMotion(
                    maxStageInclusive = 3,
                    soilY = 0.82f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.82f,
                    wholeBodyAmpDeg = 1.8f,
                    components =
                        listOf(
                            PlantMotionComponent("early_leaves", 0.50f, 0.72f, 0.50f, 0.54f, 0.36f, 0.25f, 0.50f, 0.08f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 6,
                    soilY = 0.83f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.83f,
                    wholeBodyAmpDeg = 0.40f,
                    components =
                        listOf(
                            PlantMotionComponent("mid_left", 0.45f, 0.52f, 0.25f, 0.44f, 0.29f, 0.27f, 1.50f, 0.06f),
                            PlantMotionComponent("mid_crown", 0.50f, 0.42f, 0.50f, 0.27f, 0.34f, 0.25f, 1.25f, 0.12f),
                            PlantMotionComponent("mid_right", 0.56f, 0.52f, 0.75f, 0.44f, 0.29f, 0.27f, 1.60f, 0.19f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 9,
                    soilY = 0.85f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.85f,
                    wholeBodyAmpDeg = 0.0f,
                    components =
                        listOf(
                            PlantMotionComponent("mat_lower_left", 0.44f, 0.54f, 0.20f, 0.51f, 0.29f, 0.30f, 1.65f, 0.04f),
                            PlantMotionComponent("mat_crown", 0.50f, 0.40f, 0.48f, 0.22f, 0.38f, 0.25f, 1.30f, 0.10f),
                            PlantMotionComponent("mat_upper_right", 0.57f, 0.44f, 0.76f, 0.36f, 0.27f, 0.24f, 1.55f, 0.16f),
                            PlantMotionComponent("mat_lower_right", 0.60f, 0.58f, 0.81f, 0.60f, 0.25f, 0.23f, 1.75f, 0.22f),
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
        pokeImpulseDeg = 5.0f,
        phases =
            listOf(
                PlantPhaseMotion(
                    maxStageInclusive = 3,
                    soilY = 0.76f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.76f,
                    wholeBodyAmpDeg = 1.9f,
                    components =
                        listOf(
                            PlantMotionComponent("early_coins", 0.50f, 0.62f, 0.50f, 0.48f, 0.36f, 0.30f, 0.65f, 0.08f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 6,
                    soilY = 0.78f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.78f,
                    wholeBodyAmpDeg = 0.45f,
                    components =
                        listOf(
                            PlantMotionComponent("mid_left", 0.46f, 0.64f, 0.26f, 0.50f, 0.27f, 0.28f, 1.70f, 0.06f),
                            PlantMotionComponent("mid_center", 0.50f, 0.56f, 0.50f, 0.34f, 0.30f, 0.26f, 1.45f, 0.13f),
                            PlantMotionComponent("mid_right", 0.54f, 0.64f, 0.74f, 0.50f, 0.27f, 0.28f, 1.80f, 0.20f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 9,
                    soilY = 0.82f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.82f,
                    wholeBodyAmpDeg = 0.20f,
                    components =
                        listOf(
                            PlantMotionComponent("mat_lower_left", 0.45f, 0.70f, 0.20f, 0.62f, 0.24f, 0.24f, 1.85f, 0.04f),
                            PlantMotionComponent("mat_upper_left", 0.46f, 0.60f, 0.28f, 0.38f, 0.25f, 0.25f, 1.70f, 0.09f),
                            PlantMotionComponent("mat_crown", 0.50f, 0.54f, 0.52f, 0.24f, 0.27f, 0.24f, 1.50f, 0.14f),
                            PlantMotionComponent("mat_upper_right", 0.55f, 0.60f, 0.74f, 0.40f, 0.25f, 0.25f, 1.75f, 0.19f),
                            PlantMotionComponent("mat_lower_right", 0.56f, 0.70f, 0.80f, 0.62f, 0.24f, 0.24f, 1.90f, 0.24f),
                        ),
                ),
            ),
    )

// 5. Aloe (Nha đam mọng — Common, 6 stages, Succulent breathing + slight outer blade flex)
private val ALOE_MOTION =
    SpeciesMotionProfile(
        breezePeriodSec = 4.2f,
        gustPeriodSec = 10.0f,
        gustAmpFactor = 0.30f,
        pokeImpulseDeg = 2.4f,
        phases =
            listOf(
                PlantPhaseMotion(
                    maxStageInclusive = 2,
                    soilY = 0.76f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.76f,
                    wholeBodyAmpDeg = 0.7f,
                    wholeBodyBreathe = 1.015f,
                    components = emptyList(),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 4,
                    soilY = 0.78f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.78f,
                    wholeBodyAmpDeg = 0.35f,
                    wholeBodyBreathe = 1.015f,
                    components =
                        listOf(
                            PlantMotionComponent("mid_left", 0.46f, 0.72f, 0.26f, 0.52f, 0.28f, 0.28f, 0.65f, 0.06f, 1.014f),
                            PlantMotionComponent("mid_right", 0.54f, 0.72f, 0.74f, 0.52f, 0.28f, 0.28f, 0.70f, 0.14f, 1.014f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 6,
                    soilY = 0.80f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.80f,
                    wholeBodyAmpDeg = 0.20f,
                    wholeBodyBreathe = 1.015f,
                    components =
                        listOf(
                            PlantMotionComponent("mat_outer_left", 0.44f, 0.74f, 0.19f, 0.60f, 0.25f, 0.24f, 0.80f, 0.04f, 1.015f),
                            PlantMotionComponent("mat_inner_left", 0.47f, 0.68f, 0.36f, 0.38f, 0.24f, 0.32f, 0.65f, 0.10f, 1.016f),
                            PlantMotionComponent("mat_inner_right", 0.53f, 0.68f, 0.64f, 0.38f, 0.24f, 0.32f, 0.65f, 0.16f, 1.016f),
                            PlantMotionComponent("mat_outer_right", 0.56f, 0.74f, 0.81f, 0.60f, 0.25f, 0.24f, 0.85f, 0.22f, 1.015f),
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
        pokeImpulseDeg = 5.8f,
        phases =
            listOf(
                PlantPhaseMotion(
                    maxStageInclusive = 2,
                    soilY = 0.81f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.81f,
                    wholeBodyAmpDeg = 2.2f,
                    components =
                        listOf(
                            PlantMotionComponent("early_tuft", 0.50f, 0.74f, 0.50f, 0.56f, 0.36f, 0.23f, 0.60f, 0.07f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 4,
                    soilY = 0.82f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.82f,
                    wholeBodyAmpDeg = 0.60f,
                    components =
                        listOf(
                            PlantMotionComponent("mid_left", 0.46f, 0.74f, 0.26f, 0.44f, 0.28f, 0.38f, 2.00f, 0.05f),
                            PlantMotionComponent("mid_center", 0.50f, 0.72f, 0.50f, 0.36f, 0.30f, 0.40f, 1.85f, 0.11f),
                            PlantMotionComponent("mid_right", 0.54f, 0.74f, 0.74f, 0.44f, 0.28f, 0.38f, 2.10f, 0.17f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 6,
                    soilY = 0.83f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.83f,
                    wholeBodyAmpDeg = 0.30f,
                    components =
                        listOf(
                            PlantMotionComponent("mat_far_left", 0.44f, 0.76f, 0.17f, 0.54f, 0.23f, 0.32f, 2.25f, 0.04f),
                            PlantMotionComponent("mat_mid_left", 0.47f, 0.75f, 0.34f, 0.36f, 0.22f, 0.38f, 2.05f, 0.09f),
                            PlantMotionComponent("mat_center", 0.50f, 0.74f, 0.50f, 0.32f, 0.23f, 0.42f, 1.90f, 0.14f),
                            PlantMotionComponent("mat_mid_right", 0.53f, 0.75f, 0.66f, 0.36f, 0.22f, 0.38f, 2.10f, 0.19f),
                            PlantMotionComponent("mat_far_right", 0.56f, 0.76f, 0.83f, 0.54f, 0.23f, 0.32f, 2.30f, 0.24f),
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
        pokeImpulseDeg = 2.6f,
        phases =
            listOf(
                PlantPhaseMotion(
                    maxStageInclusive = 2,
                    soilY = 0.80f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.80f,
                    wholeBodyAmpDeg = 0.85f,
                    wholeBodyBreathe = 1.015f,
                    components = emptyList(),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 4,
                    soilY = 0.82f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.82f,
                    wholeBodyAmpDeg = 0.35f,
                    wholeBodyBreathe = 1.015f,
                    components =
                        listOf(
                            PlantMotionComponent("mid_left", 0.46f, 0.74f, 0.29f, 0.46f, 0.26f, 0.36f, 0.75f, 0.05f, 1.014f),
                            PlantMotionComponent("mid_center", 0.50f, 0.72f, 0.50f, 0.38f, 0.25f, 0.39f, 0.65f, 0.10f, 1.015f),
                            PlantMotionComponent("mid_right", 0.54f, 0.74f, 0.71f, 0.46f, 0.26f, 0.36f, 0.80f, 0.15f, 1.014f),
                        ),
                ),
                PlantPhaseMotion(
                    maxStageInclusive = 6,
                    soilY = 0.83f,
                    wholeBodyPivotX = 0.50f,
                    wholeBodyPivotY = 0.83f,
                    wholeBodyAmpDeg = 0.20f,
                    wholeBodyBreathe = 1.015f,
                    components =
                        listOf(
                            PlantMotionComponent("mat_far_left", 0.44f, 0.76f, 0.22f, 0.54f, 0.22f, 0.32f, 0.85f, 0.04f, 1.015f),
                            PlantMotionComponent("mat_inner_left", 0.48f, 0.74f, 0.40f, 0.38f, 0.22f, 0.40f, 0.70f, 0.10f, 1.016f),
                            PlantMotionComponent("mat_inner_right", 0.52f, 0.74f, 0.60f, 0.38f, 0.22f, 0.40f, 0.72f, 0.16f, 1.016f),
                            PlantMotionComponent("mat_far_right", 0.56f, 0.76f, 0.78f, 0.54f, 0.22f, 0.32f, 0.90f, 0.22f, 1.015f),
                        ),
                ),
            ),
    )
