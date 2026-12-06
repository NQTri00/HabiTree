package com.mamxanh.app.feature.inventory.presentation.ui.inventory

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.mamxanh.app.core.presentation.BaseViewModel
import com.mamxanh.app.feature.inventory.domain.repository.InventoryRepository
import com.mamxanh.shared.model.careProducts
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class InventoryViewModel(
    private val repository: InventoryRepository,
    private val savedState: SavedStateHandle,
) : BaseViewModel<InventoryState, InventoryEvent, InventoryAction>(
        InventoryState(tab = savedState["inventory"] ?: "seeds"),
    ) {
    private var refreshJob: Job? = null

    override fun handleAction(action: InventoryAction) {
        val current = state.value
        when (action) {
            InventoryAction.Refresh -> {
                refreshJob?.cancel()
                refreshJob = viewModelScope.launch { refresh() }
            }
            InventoryAction.OpenShop -> send(InventoryEvent.OpenShop(current.tab))
            is InventoryAction.SelectTab -> {
                savedState["inventory"] = action.tab
                mutableState.value = current.copy(tab = action.tab)
            }
            is InventoryAction.UseItem -> useItem(current, action)
        }
    }

    private fun useItem(
        current: InventoryState,
        action: InventoryAction.UseItem,
    ) {
        if (current.busy || current.tab != action.tab || !current.contains(action.id)) return
        when (action.tab) {
            "seeds" -> send(InventoryEvent.Plant(action.id))
            "accessories" -> send(InventoryEvent.Accessory(action.id, action.target))
            "care" -> {
                val product = careProducts.firstOrNull { it.id == action.id } ?: return
                if (product.permanent) equip(action.id) else send(InventoryEvent.FertilizerHelp)
            }
        }
    }

    private fun send(event: InventoryEvent) {
        viewModelScope.launch { emitEvent(event) }
    }

    private suspend fun refresh() {
        try {
            val (quantities, accessories, equippedCan) =
                withContext(Dispatchers.IO) {
                    Triple(repository.quantities(), repository.accessoryQuantities(), repository.equippedCan())
                }
            mutableState.value =
                state.value.copy(
                    quantities = quantities,
                    accessories = accessories,
                    equippedCan = equippedCan,
                    loading = false,
                )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            mutableState.value = state.value.copy(loading = false)
            emitEvent(InventoryEvent.Feedback("", false))
        }
    }

    private fun equip(id: String) {
        if (state.value.busy || !state.value.contains(id)) return
        mutableState.value = state.value.copy(busy = true)
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) { repository.equipWateringCan(id) }
                emitEvent(InventoryEvent.Feedback(result.message, result.success))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                emitEvent(InventoryEvent.Feedback("", false))
            } finally {
                mutableState.value = state.value.copy(busy = false)
            }
        }
    }
}
