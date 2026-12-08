package com.mamxanh.app.feature.tree.presentation.ui.detail.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.design.AppDimensions
import kotlinx.coroutines.launch

private const val BREEZE_SWAY_DEGREES = 1.6f
private const val BREEZE_DURATION_MS = 3200
private const val BREATHE_SCALE_MAX = 1.012f
private const val BREATHE_DURATION_MS = 4000
private const val POKE_IMPULSE_DEGREES = 5.5f
private const val HINGE_PIVOT_Y = 0.92f

internal fun Modifier.plantGrowthMotion(
    dead: Boolean,
    interactive: Boolean,
): Modifier =
    composed {
        if (dead || LocalInspectionMode.current) {
            return@composed this
        }
        val transition = rememberInfiniteTransition(label = "plant-breeze")
        val breezeAngle by transition.animateFloat(
            initialValue = -BREEZE_SWAY_DEGREES,
            targetValue = BREEZE_SWAY_DEGREES,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(BREEZE_DURATION_MS, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
            label = "breeze-angle",
        )
        val breatheScale by transition.animateFloat(
            initialValue = 1f,
            targetValue = BREATHE_SCALE_MAX,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(BREATHE_DURATION_MS, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
            label = "breathe-scale",
        )
        val pokeAngle = remember { Animatable(0f) }
        val scope = rememberCoroutineScope()
        val interaction = remember { MutableInteractionSource() }
        val pokeModifier =
            if (interactive) {
                Modifier.clickable(interactionSource = interaction, indication = null) {
                    scope.launch {
                        pokeAngle.snapTo(POKE_IMPULSE_DEGREES)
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
        this.then(pokeModifier).graphicsLayer {
            transformOrigin = TransformOrigin(0.5f, HINGE_PIVOT_Y)
            rotationZ = breezeAngle + pokeAngle.value
            scaleY = breatheScale
        }
    }

@Preview(showBackground = true)
@Composable
private fun PlantGrowthMotionPreview() {
    Box(Modifier.size(AppDimensions.Dp48).plantGrowthMotion(dead = false, interactive = true))
}
