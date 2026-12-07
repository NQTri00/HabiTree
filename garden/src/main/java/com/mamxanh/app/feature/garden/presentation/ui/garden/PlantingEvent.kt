package com.mamxanh.app.feature.garden.presentation.ui.garden

import com.mamxanh.app.core.presentation.UiEvent

sealed interface PlantingEvent : UiEvent {
    data class Planted(
        val seed: String,
        val treeId: Long?,
    ) : PlantingEvent
}
