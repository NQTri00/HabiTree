package com.mamxanh.app.feature.tree.presentation.ui.accessory

import com.mamxanh.app.core.presentation.UiState
import com.mamxanh.app.feature.tree.domain.repository.AccessorySnapshot
import com.mamxanh.app.feature.tree.domain.repository.AccessoryTree

data class AccessoryState(
    val sku: String = "",
    val selected: String = "",
    val snapshot: AccessorySnapshot = AccessorySnapshot(),
    val pending: AccessoryAction? = null,
    val loading: Boolean = true,
    val error: String = "",
) : UiState {
    val busy: Boolean get() = pending != null
    val eligibleTargets: List<String> get() = snapshot.trees.filter { it.living }.map { it.id }
    val target: AccessoryTree? get() = snapshot.trees.firstOrNull { it.living && it.id == selected }

    fun canBuy(price: Int): Boolean = !loading && !busy && !snapshot.owns(sku) && snapshot.coins >= price

    fun canEquip(price: Int): Boolean {
        val tree = target ?: return false
        return !loading && !busy && tree.decoration != sku && (snapshot.owns(sku) || snapshot.coins >= price)
    }
}
