package com.mamxanh.app.presentation.bio

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.feature.shop.presentation.ui.shop.BioPurchaseBody
import com.mamxanh.app.feature.tree.domain.repository.AccessorySnapshot
import com.mamxanh.app.feature.tree.domain.repository.AccessoryTree
import com.mamxanh.app.feature.tree.presentation.ui.accessory.AccessoryState

internal fun referenceAccessoryState(
    world: BioWorld,
    ui: BioController,
    sku: String,
): AccessoryState {
    val trees = world.trees.map { AccessoryTree(it.s("id"), it.s("name"), it.s("decor"), it.s("state") != "dead") }
    val living = trees.filter { it.living }.map { it.id }
    val selected = ui.preview.shopSelection.accessoryTarget(living, ui.selectedHomeTreeId)
    return AccessoryState(
        sku = sku,
        selected = selected.orEmpty(),
        snapshot = AccessorySnapshot(mapOf(sku to world.owned(sku)), trees, world.coins),
        loading = false,
    )
}

@Preview(name = "Seed purchase content", widthDp = 335, showBackground = true)
@Composable
private fun BioPurchaseBodyPreview() {
    val world = rememberBioPreviewWorld()
    BioTheme(world, "1") {
        Column {
            val seed = world.species.first()
            val item = seed.referencePurchaseDetails()
            var quantity by remember { mutableIntStateOf(1) }
            BioPurchaseBody(
                id = seed.s("id"),
                item = item,
                seed = true,
                permanent = false,
                total = item.price * quantity,
                full = false,
                coins = world.coins,
                stock = world.count(seed.s("id")),
                quantity = quantity,
                quantityBusy = false,
                onQuantity = { quantity = it },
            )
        }
    }
}
