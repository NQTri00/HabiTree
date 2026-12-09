package com.mamxanh.app.feature.inventory.presentation.navigation

import com.mamxanh.app.core.components.design.BioAccessoryCard
import com.mamxanh.app.core.components.design.BioProductCard
import com.mamxanh.app.core.components.design.commerceProducts
import com.mamxanh.app.feature.inventory.presentation.ui.inventory.InventoryState

fun liveInventoryContent(
    state: InventoryState,
    onTab: (String) -> Unit,
    onShop: () -> Unit,
    equippedAccessory: (String) -> Boolean,
    onUse: (id: String) -> Unit,
): InventoryRouteContent {
    val items = commerceProducts(state.tab).filter { state.contains(it.id) }
    return InventoryRouteContent(
        tab = state.tab,
        itemCount = items.size,
        onTab = onTab,
        onShop = onShop,
        onBuy = onShop,
        item = { index, modifier ->
            val item = items[index]
            val use = { onUse(item.id) }
            if (state.tab == "accessories") {
                BioAccessoryCard(item.id, item.name, item.price, true, equippedAccessory(item.id), modifier, use)
            } else {
                val clickAction = if (state.tab == "care" && !item.permanent) null else use
                BioProductCard(item, modifier, state.count(item.id), state.equippedCan, inventory = true, onClick = clickAction)
            }
        },
        loading = state.loading,
    )
}
