package com.mamxanh.app.feature.home.presentation.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.design.*
import com.mamxanh.core.ui.R
import com.mamxanh.shared.model.catalog

@Composable
fun BioTreePickerBody(
    choices: List<HomeTreeChoice>,
    selectedId: String,
    loading: Boolean,
    onPlant: () -> Unit,
    onSelect: (String) -> Unit,
) {
    Bt(
        stringResource(R.string.copy_chon_cay_sac_mau_se_di_cung_ban_58b284),
        Modifier.padding(top = AppDimensions.Dp8),
        size = AppTypography.SIZE_12,
        tint = bp.muted,
    )
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp9)) {
        choices.forEach { tree ->
            BioChoice(
                tree.name,
                tree.palette,
                tree.species,
                selectedId == tree.id,
                { onSelect(tree.id) },
                stage = tree.stage,
                stages = tree.stages,
            )
        }
    }
    if (!loading && choices.isEmpty()) {
        BioButton(stringResource(R.string.copy_gieo_cay_dau_tien_afd3c1), onPlant, Modifier.fillMaxWidth(), "plus")
    }
}

data class HomeTreeChoice(
    val id: String,
    val name: String,
    val species: String,
    val palette: String,
    val stage: Int = 0,
    val stages: Int = 0,
)

fun homeTreeChoice(
    id: String,
    name: String,
    species: String,
    stage: Int = 0,
    stages: Int = 0,
) = HomeTreeChoice(id, name, species, bioPaletteNameForSpecies(species), stage, stages)

@Preview(name = "Home tree picker", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Home tree picker", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun HomeTreePickerPreview() {
    syncBioPreviewLanguage()
    val species = catalog.first { it.id == "cherry" }
    val tree = homeTreeChoice("1", species.name, species.id)
    Column {
        BioTreePickerBody(listOf(tree), tree.id, loading = false, onPlant = {}) {}
    }
}
