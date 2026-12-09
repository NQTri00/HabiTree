package com.mamxanh.app.feature.catalog.presentation.ui.encyclopedia

import androidx.lifecycle.viewModelScope
import com.mamxanh.app.core.presentation.BaseViewModel
import com.mamxanh.app.feature.catalog.domain.repository.GardenCollectionRepository
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CatalogViewModel(
    private val repository: GardenCollectionRepository,
) : BaseViewModel<CatalogState, CatalogEvent, CatalogAction>(CatalogState()) {
    private var refreshJob: Job? = null

    override fun handleAction(action: CatalogAction) {
        when (action) {
            is CatalogAction.Refresh -> refresh(action.speciesId)
            is CatalogAction.OpenSpecies -> send(CatalogEvent.OpenSpecies(action.id))
            is CatalogAction.OpenTree -> send(CatalogEvent.OpenTree(action.id))
            CatalogAction.OpenSeeds -> send(CatalogEvent.OpenSeeds)
        }
    }

    private fun refresh(speciesId: String?) {
        refreshJob?.cancel()
        refreshJob =
            viewModelScope.launch {
                try {
                    val existingBySpecies = state.value.treesBySpecies
                    val next =
                        withContext(Dispatchers.IO) {
                            val loadedCollection = repository.load()
                            val loadedTrees = speciesId?.let(repository::loadTrees)
                            val updatedBySpecies =
                                if (speciesId != null && loadedTrees != null) {
                                    existingBySpecies + (speciesId to loadedTrees)
                                } else {
                                    existingBySpecies
                                }
                            CatalogState(
                                collection = loadedCollection,
                                loading = false,
                                treeSpeciesId = speciesId ?: state.value.treeSpeciesId,
                                trees = loadedTrees ?: state.value.trees,
                                treesBySpecies = updatedBySpecies,
                            )
                        }
                    mutableState.value = next
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    mutableState.value = state.value.copy(loading = false)
                    emitEvent(CatalogEvent.Feedback(AppText.text(TextKey.CopyChuaTheCapNhatVuiLongThuLai42c8ac)))
                }
            }
    }

    private fun send(event: CatalogEvent) {
        viewModelScope.launch { emitEvent(event) }
    }
}
