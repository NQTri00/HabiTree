package com.mamxanh.app.feature.tree.presentation.ui.detail.component

import android.os.Build
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import com.mamxanh.app.core.components.design.AppDimensions
import com.mamxanh.app.core.components.design.BioPlant

private const val PLANT_SHADOW_SATURATION = 0.22f
private const val PLANT_SHADOW_LIGHTNESS = 0.30f
private const val PLANT_SHADOW_ALPHA = 0.12f
private val PlantShadowOffset = AppDimensions.Dp9
private val PlantShadowBlur = AppDimensions.Dp5

@Composable
internal fun TreeHeroPlantShadow(
    species: String,
    artwork: Modifier,
    dead: Boolean,
    hue: Float,
) {
    if (!dead && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        BioPlant(
            species,
            artwork.offset(y = PlantShadowOffset).blur(PlantShadowBlur, BlurredEdgeTreatment.Unbounded),
            tint = Color.hsl(hue, PLANT_SHADOW_SATURATION, PLANT_SHADOW_LIGHTNESS, PLANT_SHADOW_ALPHA),
        )
    }
}
