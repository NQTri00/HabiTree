package com.mamxanh.app.feature.tree.presentation.ui.detail.component

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.design.AppDimensions
import com.mamxanh.app.core.components.design.BioPlant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val MATTED_SPECIES =
    setOf("pine", "cactus", "pilea", "lavender", "snake", "aloe", "mandarin", "cherry")

private const val MAX_STAGE_INDEX = 4
private const val BITMAP_CACHE_CAPACITY = 16

private val plantBitmapCache = LruCache<String, ImageBitmap>(BITMAP_CACHE_CAPACITY)

@Composable
internal fun MattedGrowthPlantArtwork(
    species: String,
    stage: Int,
    stages: Int,
    modifier: Modifier,
    dead: Boolean,
) {
    if (species !in MATTED_SPECIES) {
        BioPlant(species, modifier, dead)
        return
    }
    val stageIndex =
        (((stage - 1).coerceAtLeast(0) * (MAX_STAGE_INDEX - 1)) / (stages - 1).coerceAtLeast(1) + 1)
            .coerceIn(1, MAX_STAGE_INDEX)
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
        BioPlant(species, modifier, dead)
        return
    }
    val deadFilter =
        remember(dead) {
            if (dead) {
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.18f) })
            } else {
                null
            }
        }
    Image(
        bitmap = decoded,
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit,
        colorFilter = deadFilter,
    )
}

@Preview(showBackground = true)
@Composable
private fun MattedGrowthPlantArtworkPreview() {
    Box(Modifier.size(AppDimensions.Dp100)) {
        MattedGrowthPlantArtwork(
            species = "cherry",
            stage = 4,
            stages = 4,
            modifier = Modifier.size(AppDimensions.Dp100),
            dead = false,
        )
    }
}
