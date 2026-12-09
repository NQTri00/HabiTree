package com.mamxanh.app.presentation.bio

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.feature.garden.presentation.ui.garden.BioPlantBody
import com.mamxanh.app.feature.garden.presentation.ui.garden.BioSeedPickerBody
import com.mamxanh.app.feature.garden.presentation.ui.garden.SeedPickerChoice
import com.mamxanh.app.feature.garden.presentation.ui.garden.plantingSeeds
import com.mamxanh.app.feature.home.presentation.ui.home.BioTreePickerBody
import com.mamxanh.app.feature.home.presentation.ui.home.HomeAction
import com.mamxanh.app.feature.home.presentation.ui.home.homeTreeChoice
import com.mamxanh.shared.localization.AppText

internal fun BioWorld.previewHomeTreeChoices() =
    trees.map {
        homeTreeChoice(
            it.s("id"),
            it.s("name"),
            it.s("species"),
            stage = it.i("stage"),
            stages = species(it.s("species")).i("stages"),
        )
    }

@Composable
internal fun BioLiveSeedPicker(
    planting: LivePlanting,
    onSeed: (String) -> Unit,
    onShop: () -> Unit,
) {
    val seeds = plantingSeeds(planting.state)
    BioSeedPickerBody(seeds, onSeed, onShop, loading = planting.state.loading)
}

@Composable
internal fun BioPreviewSeedPicker(
    world: BioWorld,
    onSeed: (String) -> Unit,
    onShop: () -> Unit,
) {
    val seeds = world.species.map { SeedPickerChoice(it.s("id"), it.s("name"), world.count(it.s("id"))) }
    BioSeedPickerBody(seeds, onSeed, onShop)
}

@Composable
internal fun BioLiveTreePicker(
    home: LiveHome,
    onPlant: () -> Unit,
) {
    val state = home.state
    val choices =
        state.dashboard.trees.map {
            homeTreeChoice(
                it.id.toString(),
                AppText.plantName(it.speciesId, it.name),
                it.speciesId,
                stage = it.status.stageIndex + 1,
                stages = it.status.stageCount,
            )
        }
    BioTreePickerBody(choices, state.selectedTreeId, loading = state.isLoading || state.selectingTree, onPlant = onPlant) {
        home.dispatch(HomeAction.SelectTree(it, fromPicker = true))
    }
}

@Composable
internal fun BioPreviewTreePicker(
    world: BioWorld,
    ui: BioController,
) {
    BioTreePickerBody(
        world.previewHomeTreeChoices(),
        ui.selectedHomeTreeId,
        loading = false,
        onPlant = { ui.show("seed-picker") },
        onSelect = ui::selectPreviewTree,
    )
}

@Composable
internal fun BioLivePlantDialog(
    planting: LivePlanting,
    id: String,
    seedName: String,
    full: Boolean,
    stock: Int,
    busy: Boolean,
) {
    val draft = planting.state.takeIf { it.seed == id }
    BioPlantBody(
        id,
        seedName,
        full,
        stock,
        draft?.name.orEmpty(),
        draft?.plotId?.toString().orEmpty(),
        draft?.eligible.orEmpty(),
        onName = { planting.setName(id, it) },
        onPlot = { planting.selectPlot(id, it) },
        onPlant = { planting.plant(id) },
        canPlant = draft != null && stock > 0 && !busy && planting.canPlant,
        loading = planting.state.loading,
    )
}

@Composable
internal fun BioPreviewPlantDialog(
    world: BioWorld,
    ui: BioController,
    id: String,
    seedName: String,
    full: Boolean,
    stock: Int,
) {
    val plots = world.emptyPlots()
    var plantName by rememberSaveable(id) { mutableStateOf("") }
    var selectedPlot by rememberSaveable(id) { mutableStateOf(ui.preview.plantingSelection.initialDialogPlot(plots)) }
    BioPlantBody(
        id,
        seedName,
        full,
        stock,
        plantName,
        selectedPlot,
        plots,
        onName = { plantName = it.take(100) },
        onPlot = { selectedPlot = it },
        onPlant = {},
        canPlant = stock > 0 && !ui.busy,
    )
}

@Preview(name = "Tree picker content", widthDp = 335, showBackground = true)
@Composable
private fun BioTreePickerBodyPreview() {
    val world = rememberBioPreviewWorld()
    val choices = world.previewHomeTreeChoices()
    BioTheme(world, "1") {
        Column {
            BioTreePickerBody(choices, choices.firstOrNull()?.id.orEmpty(), loading = false, onPlant = {}) {}
        }
    }
}
