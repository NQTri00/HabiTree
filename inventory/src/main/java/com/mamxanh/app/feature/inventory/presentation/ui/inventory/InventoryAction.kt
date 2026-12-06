package com.mamxanh.app.feature.inventory.presentation.ui.inventory

import com.mamxanh.app.core.presentation.UiAction

sealed interface InventoryAction : UiAction {
    data object Refresh : InventoryAction

    data object OpenShop : InventoryAction

    data class SelectTab(
        val tab: String,
    ) : InventoryAction

    data class UseItem(
        val id: String,
        val tab: String,
        val target: String,
    ) : InventoryAction
}
