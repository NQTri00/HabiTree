package com.mamxanh.app.feature.shop.presentation.navigation

import com.mamxanh.app.core.components.design.BioAccessoryCard
import com.mamxanh.app.core.components.design.BioProductCard
import com.mamxanh.app.core.components.design.commerceProducts
import com.mamxanh.app.feature.shop.presentation.ui.shop.ShopState
import com.mamxanh.app.feature.shop.presentation.ui.shop.ShopTreeContext

fun liveShopContent(
    state: ShopState,
    shoppingTree: ShopTreeContext?,
    ownsAccessory: (String) -> Boolean,
    equippedAccessory: (String) -> Boolean,
    onTab: (String) -> Unit,
    onInventory: () -> Unit,
    onTree: (String) -> Unit,
    onShop: () -> Unit,
    onProduct: (id: String, accessory: Boolean) -> Unit,
): ShopRouteContent {
    val items = commerceProducts(state.tab).filterNot { state.tab == "care" && it.id == "can_basic" }
    return ShopRouteContent(
        tab = state.tab,
        shoppingTree = shoppingTree,
        itemCount = items.size,
        onTab = onTab,
        onInventory = onInventory,
        onTree = onTree,
        onShop = onShop,
        item = { index, modifier ->
            val item = items[index]
            if (state.tab == "accessories") {
                BioAccessoryCard(item.id, item.name, item.price, ownsAccessory(item.id), equippedAccessory(item.id), modifier) {
                    onProduct(item.id, true)
                }
            } else {
                BioProductCard(item, modifier, state.wallet.inventory[item.id] ?: 0, state.wallet.equippedCan) {
                    onProduct(item.id, false)
                }
            }
        },
        loading = state.isLoading,
    )
}
