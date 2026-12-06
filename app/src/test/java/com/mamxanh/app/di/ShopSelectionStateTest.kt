package com.mamxanh.app.di

import com.mamxanh.app.feature.shop.presentation.ui.shop.ShopSelectionState
import com.mamxanh.app.feature.tree.domain.repository.AccessorySnapshot
import com.mamxanh.app.feature.tree.domain.repository.AccessoryTree
import com.mamxanh.app.feature.tree.presentation.ui.accessory.AccessoryState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShopSelectionStateTest {
    @Test
    fun equipsOwnedAccessoryWithEmptyWalletButRequiresAnAvailableTree() {
        val tree = AccessoryTree("1", "Tree", "", living = true)
        val state =
            AccessoryState(
                sku = "ribbon",
                selected = tree.id,
                snapshot = AccessorySnapshot(quantities = mapOf("ribbon" to 1), trees = listOf(tree)),
                loading = false,
            )

        assertFalse(state.canBuy(100))
        assertTrue(state.canEquip(100))
        assertFalse(state.copy(selected = "").canEquip(100))
        assertFalse(state.copy(snapshot = state.snapshot.copy(trees = listOf(tree.copy(decoration = "ribbon")))).canEquip(100))
    }

    @Test
    fun fallsBackToHomeTreeAndThenFirstLivingTree() {
        val selection = ShopSelectionState().apply { targetTree = "removed" }
        assertEquals("home", selection.accessoryTarget(listOf("first", "home"), "home"))
        assertEquals("first", selection.accessoryTarget(listOf("first"), "home"))
    }
}
