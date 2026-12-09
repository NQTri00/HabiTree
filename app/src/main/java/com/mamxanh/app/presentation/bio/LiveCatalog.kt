package com.mamxanh.app.presentation.bio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.mamxanh.app.feature.catalog.presentation.ui.encyclopedia.CatalogAction
import com.mamxanh.app.feature.catalog.presentation.ui.encyclopedia.CatalogEvent
import com.mamxanh.app.feature.catalog.presentation.ui.encyclopedia.CatalogState
import com.mamxanh.app.feature.catalog.presentation.ui.encyclopedia.CatalogViewModel
import com.mamxanh.shared.model.lifecycleProfiles
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun bindLiveCatalog(
    refresh: LiveDataVersion,
    ui: BioController,
): LiveCatalog {
    val model = koinViewModel<CatalogViewModel>()
    val state by model.state.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val speciesId =
        ui.param.takeIf { ui.route == "species" }?.let { argument ->
            lifecycleProfiles.firstOrNull { it.id == argument }?.id ?: lifecycleProfiles.first().id
        }
    var lastSyncedRevision by remember(model) { mutableStateOf<Long?>(null) }
    var lastSyncedSpecies by remember(model) { mutableStateOf<String?>(null) }
    val active = ui.route == "encyclopedia" || ui.route == "species"
    LaunchedEffect(model, refresh, speciesId, active) {
        if (
            !refresh.loading &&
            (lastSyncedRevision == null || (active && (lastSyncedRevision != refresh.revision || lastSyncedSpecies != speciesId)))
        ) {
            lastSyncedRevision = refresh.revision
            lastSyncedSpecies = speciesId
            model.dispatch(CatalogAction.Refresh(speciesId))
        }
    }
    LaunchedEffect(model, lifecycle, ui) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            model.events.collect { event ->
                if (ui.route != "encyclopedia" && ui.route != "species") return@collect
                when (event) {
                    is CatalogEvent.OpenSpecies -> ui.go("species", event.id)
                    is CatalogEvent.OpenTree -> ui.go("tree", event.id)
                    CatalogEvent.OpenSeeds -> {
                        ui.requestShopTab("seeds")
                        ui.go("shop")
                    }
                    is CatalogEvent.Feedback -> ui.message = event.message
                }
            }
        }
    }
    return LiveCatalog(state) { source, action ->
        if (ui.route == source.routeId && ui.param == source.argument && ui.modal.isBlank()) {
            model.dispatch(action)
        }
    }
}

internal class LiveCatalog(
    val state: CatalogState,
    private val dispatch: (BioDestination, CatalogAction) -> Unit,
) {
    fun openSpecies(id: String) = dispatch(BioDestination(BioRoute.ENCYCLOPEDIA), CatalogAction.OpenSpecies(id))

    fun openTree(
        species: String,
        id: String,
    ) = dispatch(BioDestination(BioRoute.SPECIES, species), CatalogAction.OpenTree(id))

    fun openSeeds(species: String) = dispatch(BioDestination(BioRoute.SPECIES, species), CatalogAction.OpenSeeds)
}
