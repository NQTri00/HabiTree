package com.mamxanh.app.presentation.bio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.mamxanh.app.feature.shop.presentation.ui.shop.ShopAction
import com.mamxanh.app.feature.shop.presentation.ui.shop.ShopEvent
import com.mamxanh.app.feature.shop.presentation.ui.shop.ShopPendingAction
import com.mamxanh.app.feature.shop.presentation.ui.shop.ShopState
import com.mamxanh.app.feature.shop.presentation.ui.shop.ShopViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun bindLiveShop(
    refresh: LiveDataVersion,
    ui: BioController,
): LiveShop {
    val model = koinViewModel<ShopViewModel>()
    val state by model.state.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var lastSyncedRevision by remember(model) { mutableStateOf<Long?>(null) }
    val active = ui.route == "shop" || ui.modal == "purchase"
    LaunchedEffect(model, refresh, active) {
        if (!refresh.loading && (lastSyncedRevision == null || (active && lastSyncedRevision != refresh.revision))) {
            lastSyncedRevision = refresh.revision
            model.dispatch(ShopAction.Refresh)
        }
    }
    val tab = ui.pendingShopTab
    val purchaseId = ui.modalId.takeIf { ui.modal == "purchase" }.orEmpty()
    LaunchedEffect(model, purchaseId) { model.dispatch(ShopAction.OpenPurchase(purchaseId)) }
    DisposableEffect(ui, model) {
        ui.shopBuying = { model.state.value.isPurchasing }
        onDispose { ui.shopBuying = null }
    }
    LaunchedEffect(model, tab) {
        if (tab != null) {
            model.dispatch(ShopAction.SelectTab(tab))
            ui.pendingShopTab = null
        }
    }
    LaunchedEffect(model, lifecycle, ui) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            model.events.collect { event ->
                when (event) {
                    is ShopEvent.ShowProduct -> {
                        if (ui.route != "shop" || ui.modal.isNotBlank() || model.state.value.tab != event.sourceTab) return@collect
                        val target = event.accessoryTarget
                        if (target == null) ui.show("purchase", event.id) else ui.openAccessory(event.id, target)
                    }
                    is ShopEvent.PurchaseFinished -> {
                        if (event.success && ui.modal == "purchase" && ui.modalId == event.id) {
                            ui.modal = ""
                            if (event.openTree && event.treeId != null) ui.go("tree", event.treeId.toString())
                            ui.message = event.message
                        }
                    }
                    is ShopEvent.Feedback -> if (ui.route == "shop") ui.message = event.message else Unit
                    ShopEvent.OpenGarden -> if (ui.route == "shop" && ui.modal.isBlank()) ui.go("garden") else Unit
                    ShopEvent.InventoryChanged -> Unit
                }
            }
        }
    }
    return LiveShop(state, model::dispatch)
}

internal class LiveShop(
    val state: ShopState,
    private val dispatch: (ShopAction) -> Unit,
) {
    fun selectTab(tab: String) = dispatch(ShopAction.SelectTab(tab))

    fun selectProduct(
        id: String,
        accessoryTarget: String?,
    ) = dispatch(ShopAction.SelectProduct(id, state.tab, accessoryTarget))

    fun quantity(id: String): Int = if (state.purchaseId == id) state.quantity else 1

    fun checkoutError(id: String): String = if (state.purchaseId == id) state.checkoutError else ""

    fun setQuantity(
        id: String,
        quantity: Int,
    ) = dispatch(ShopAction.SetQuantity(id, quantity))

    fun confirmCheckout(
        id: String,
        action: ShopPendingAction,
        preferredPlot: Int?,
    ) = dispatch(ShopAction.ConfirmCheckout(id, action, preferredPlot))
}
