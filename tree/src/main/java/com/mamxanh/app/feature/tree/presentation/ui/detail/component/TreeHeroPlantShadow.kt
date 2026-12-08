package com.mamxanh.app.feature.tree.presentation.ui.detail.component

import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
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
    stage: Int = 0,
    stages: Int = 0,
) {
    if (!dead && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        BioPlant(
            species,
            artwork.offset(y = PlantShadowOffset).blur(PlantShadowBlur, BlurredEdgeTreatment.Unbounded),
            tint = Color.hsl(hue, PLANT_SHADOW_SATURATION, PLANT_SHADOW_LIGHTNESS, PLANT_SHADOW_ALPHA),
            stage = stage,
            stages = stages,
        )
    }
}

@Preview(name = "Cherry artwork with shadow", widthDp = 200, heightDp = 200, apiLevel = 35, showBackground = true)
@Composable
private fun TreeHeroPlantShadowPreview() {
    val artwork = Modifier.size(AppDimensions.Dp140)
    Box(Modifier.size(AppDimensions.Dp200), contentAlignment = Alignment.Center) {
        TreeHeroPlantShadow("cherry", artwork, dead = false, hue = 340f)
        BioPlant("cherry", artwork)
    }
}
