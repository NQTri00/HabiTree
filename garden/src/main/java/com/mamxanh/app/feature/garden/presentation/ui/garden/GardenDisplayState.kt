package com.mamxanh.app.feature.garden.presentation.ui.garden

data class GardenDisplayState(
    val filter: String,
    val treeCount: Int,
    val emptyPlots: Int,
    val speciesCount: Int,
    val canWater: Boolean,
    val plots: List<GardenDisplayPlot>,
    val isLoading: Boolean = false,
)
