package com.mamxanh.app.feature.garden.presentation.ui.garden

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.design.*
import com.mamxanh.core.ui.R
import com.mamxanh.shared.model.catalog

data class SeedPickerChoice(
    val id: String,
    val name: String,
    val stock: Int,
)

fun plantingSeeds(state: PlantingState): List<SeedPickerChoice> = catalog.map { SeedPickerChoice(it.id, it.name, state.stock[it.id] ?: 0) }

fun plantingSeedName(id: String): String = catalog.firstOrNull { it.id == id }?.name.orEmpty()

@Composable
fun BioSeedPickerBody(
    seeds: List<SeedPickerChoice>,
    onSeed: (String) -> Unit,
    onShop: () -> Unit,
    loading: Boolean = false,
) {
    val available = seeds.filter { it.stock > 0 }
    Bt(stringResource(R.string.copy_hat_dang_co_chon_de_gieo_237689), size = AppTypography.SIZE_12, tint = bp.muted)
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp9)) {
        available.forEach { (id, name, stock) ->
            BioChoice(
                name,
                stringResource(R.string.copy_con_0_hat_149c5e, stock),
                id,
                false,
                { onSeed(id) },
                "plus",
                seedPreview = true,
            )
        }
    }
    if (available.isEmpty() && !loading) {
        Bt(
            stringResource(R.string.copy_chua_co_hat_trong_tui_095661),
            size = AppTypography.SIZE_12,
            tint = bp.muted,
        )
    }
    BioButton(stringResource(R.string.copy_chon_hat_o_tiem_a4c334), onShop, Modifier.fillMaxWidth(), "shop", true)
}

@Composable
fun BioPlantBody(
    id: String,
    seedName: String,
    full: Boolean,
    stock: Int,
    plantName: String,
    selectedPlot: String,
    eligiblePlots: List<Int>,
    onName: (String) -> Unit,
    onPlot: (String) -> Unit,
    onPlant: () -> Unit,
    canPlant: Boolean,
    loading: Boolean = false,
) {
    if (full && !loading) {
        Bt(
            stringResource(R.string.copy_hat_van_o_trong_tui_mo_them_o_de_gieo_17fb08),
            size = AppTypography.SIZE_12,
            tint = bp.muted,
        )
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp16),
        ) {
            Box(
                Modifier.size(AppDimensions.Dp85).background(bp.soft, bioShape(AppRadii.VALUE_16)),
                contentAlignment = Alignment.Center,
            ) {
                BioSeedPreviewArtwork(id, Modifier.fillMaxSize())
            }
            Column {
                Bt(seedName, size = AppTypography.SIZE_17, bold = true)
                Bt(
                    stringResource(R.string.copy_trong_tui_0_hat_d56e0e, stock),
                    size = AppTypography.SIZE_12,
                    tint = bp.muted,
                )
            }
        }
        BioField(stringResource(R.string.copy_ten_cay_tuy_chon_1af251), plantName, {
            onName(it)
        }, placeholder = stringResource(R.string.copy_mam_binh_yen_df7062))
        BioSelect(
            stringResource(R.string.copy_o_trong_5da6bd),
            eligiblePlots.map {
                it.toString() to
                    stringResource(R.string.copy_o_5b7240, it.toString().padStart(2, '0'))
            },
            selectedPlot,
            onSelect = onPlot,
        )
        Bt(
            stringResource(R.string.copy_dung_1_hat_de_trong_ten_de_dung_ten_loai_61bbff),
            size = AppTypography.SIZE_12,
            tint = bp.muted,
        )
        BioButton(stringResource(R.string.copy_gieo_hat_6d82a9), onPlant, Modifier.fillMaxWidth(), enabled = canPlant)
    }
}

@Preview(name = "Garden seed picker", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Garden seed picker", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun GardenSeedPickerPreview() {
    syncBioPreviewLanguage()
    Column {
        BioSeedPickerBody(plantingSeeds(PlantingState(stock = mapOf("succulent" to 1))), {}, {})
    }
}

@Preview(name = "Garden planting form", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Garden planting form", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun GardenPlantingFormPreview() {
    syncBioPreviewLanguage()
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp12)) {
        BioPlantBody(
            id = "succulent",
            seedName = plantingSeedName("succulent"),
            full = false,
            stock = 1,
            plantName = "",
            selectedPlot = "1",
            eligiblePlots = listOf(1, 2),
            onName = {},
            onPlot = {},
            onPlant = {},
            canPlant = true,
        )
    }
}
