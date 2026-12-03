package com.mamxanh.app.feature.garden.presentation.ui.garden

import com.mamxanh.app.core.presentation.UiAction

sealed interface PlantingAction : UiAction {
    data class Open(
        val seed: String,
        val preferredPlot: Int?,
    ) : PlantingAction

    data class SelectPlot(
        val seed: String,
        val plotId: Int,
    ) : PlantingAction

    data class SetName(
        val seed: String,
        val name: String,
    ) : PlantingAction

    data class Plant(
        val seed: String,
    ) : PlantingAction

    data object Close : PlantingAction
}
