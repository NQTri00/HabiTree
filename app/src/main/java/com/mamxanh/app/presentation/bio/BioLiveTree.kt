package com.mamxanh.app.presentation.bio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.mamxanh.app.feature.tree.domain.repository.AccessorySnapshot
import com.mamxanh.app.feature.tree.presentation.navigation.TreeRouteContent
import com.mamxanh.app.feature.tree.presentation.ui.detail.TreeAction
import com.mamxanh.app.feature.tree.presentation.ui.detail.TreeEvent
import com.mamxanh.app.feature.tree.presentation.ui.detail.TreeState
import com.mamxanh.app.feature.tree.presentation.ui.detail.TreeViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun liveTreeRouteContent(
    refresh: LiveDataVersion,
    ui: BioController,
    argument: String,
    compact: Boolean,
    accessoryCatalog: AccessorySnapshot?,
    selectHomeTree: (String) -> Unit,
): TreeRouteContent {
    val model = koinViewModel<TreeViewModel>()
    val state by model.state.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(model, refresh, argument) {
        argument.toLongOrNull()?.let { model.dispatch(TreeAction.Load(it)) }
    }
    val requestedTab = ui.pendingTreeTab
    LaunchedEffect(model, argument, requestedTab) {
        if (requestedTab != null && ui.route == "tree" && ui.param == argument) {
            model.dispatch(TreeAction.SelectTab(requestedTab))
            ui.pendingTreeTab = null
        }
    }
    LaunchedEffect(model, lifecycle, ui, argument) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            model.events.collect { event ->
                if (ui.route != "tree" || ui.param != argument) return@collect
                when (event) {
                    TreeEvent.Back -> ui.back()
                    is TreeEvent.BrowseTo -> {
                        ui.browseTree(event.fromId.toString(), event.treeId.toString())
                    }
                    TreeEvent.OpenFertilizerShop -> ui.openCareShop(argument)
                    TreeEvent.OpenAccessoryShop -> ui.openAccessoryShop(argument)
                    is TreeEvent.OpenAccessory -> if (ui.modal.isBlank()) ui.openAccessory(event.sku, argument)
                    is TreeEvent.ConfirmDisposition -> {
                        val modal = if (event.sell) "sell" else "remove"
                        if (event.id.toString() == argument && (ui.modal != modal || ui.modalId != argument)) {
                            ui.show(modal, argument)
                        }
                    }
                    is TreeEvent.Disposed -> {
                        if (event.treeId.toString() != argument) return@collect
                        ui.modal = ""
                        ui.go("garden", root = true)
                        ui.message = event.message
                    }
                    is TreeEvent.Feedback -> {
                        if (ui.modal == "sell" || ui.modal == "remove") ui.modalMessage = event.message else ui.message = event.message
                    }
                }
            }
        }
    }
    return liveTreeContent(
        ui,
        argument,
        compact,
        LiveTree(argument.toLongOrNull(), state, model::dispatch),
        accessoryCatalog,
        selectHomeTree,
    )
}

internal class LiveTree(
    private val treeId: Long?,
    val state: TreeState,
    val dispatch: (TreeAction) -> Unit,
) {
    fun water() {
        treeId?.let { dispatch(TreeAction.Water(it)) }
    }

    fun fertilize(tier: String) {
        treeId?.let { dispatch(TreeAction.Fertilize(it, tier)) }
    }

    fun unequip() {
        treeId?.let { dispatch(TreeAction.Unequip(it)) }
    }

    fun askDisposition(sell: Boolean) {
        treeId?.let { dispatch(TreeAction.AskDisposition(it, sell)) }
    }
}
