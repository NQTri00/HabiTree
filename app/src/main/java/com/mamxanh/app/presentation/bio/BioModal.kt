package com.mamxanh.app.presentation.bio

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mamxanh.app.core.components.design.*
import com.mamxanh.app.feature.garden.presentation.ui.garden.GardenViewModel
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupAction
import com.mamxanh.app.feature.settings.presentation.ui.settings.SettingsAction
import com.mamxanh.app.feature.shop.presentation.ui.shop.purchaseAvailability
import com.mamxanh.app.feature.tree.domain.repository.AccessoryTree
import com.mamxanh.app.feature.tree.presentation.ui.accessory.AccessoryAction
import com.mamxanh.shared.model.gardenCosmetics
import org.koin.androidx.compose.koinViewModel

@Composable internal fun BioModal(
    world: BioWorld,
    ui: BioController,
    planting: LivePlanting? = null,
    shop: LiveShop? = null,
    treeHomeSelection: LiveHome? = null,
    activeFocus: LiveFocus? = null,
) {
    val type = ui.modal
    val backup = if (world.native && ui.route == "data") backupViewModel() else null
    val backupState = backup?.state?.collectAsStateWithLifecycle()?.value
    val backupSummary = backupState?.importSummary
    val settingsModel = if (world.native && type.startsWith("permission")) settingsViewModel() else null
    val id = ui.modalId
    val cosmetic = if (world.native && type == "accessory") gardenCosmetics.firstOrNull { it.id == id } else null
    val referenceItem = if (world.native) null else world.product(id)
    val livePurchase = world.native && (type == "purchase" || type == "plant")
    val product = if (livePurchase) livePurchaseProduct(id) else null
    val details = product?.details ?: referenceItem?.referencePurchaseDetails() ?: BioPurchaseDetails(name = "", price = 0)
    val price = cosmetic?.price ?: details.price
    val disposition = type == "remove" || type == "sell"
    val treeDisposition =
        if (world.native && disposition && ui.route == "tree" && ui.param == id) {
            bindBioTreeDisposition(id, type == "sell")
        } else {
            null
        }
    val tree = if (world.native) null else world.tree(id)
    val seed = product?.seed ?: (!world.native && world.species.any { it.s("id") == id })
    val permanent = cosmetic?.permanent ?: product?.permanent ?: (referenceItem?.b("permanent") == true)
    val wallet = shop?.state?.wallet
    val stock = if (world.native) wallet?.inventory?.get(id) ?: 0 else world.count(id)
    val equippedCan = if (world.native) wallet?.equippedCan.orEmpty() else world.state.s("equipped")
    val plantStock = if (world.native) planting?.count(id) ?: 0 else world.count(id)
    val accessory =
        if (world.native && type == "accessory") {
            bindLiveAccessory(ui, id, ui.accessoryTargetArgument, ui.selectedHomeTreeId, world.liveDataVersion)
        } else {
            null
        }
    val accessorySnapshot = accessory?.state?.snapshot
    val owned =
        when {
            type != "accessory" -> permanent && stock > 0
            world.native -> accessorySnapshot?.owns(id) == true
            else -> world.owned(id) > 0
        }
    val coins =
        when {
            !world.native -> world.coins
            type == "accessory" -> accessorySnapshot?.coins ?: 0
            else -> wallet?.coins ?: 0
        }
    val accessoryTrees =
        when {
            type != "accessory" -> emptyList()
            world.native -> accessorySnapshot?.trees.orEmpty()
            else ->
                world.trees.map {
                    AccessoryTree(it.s("id"), it.s("name"), it.s("decor"), it.s("state") != "dead")
                }
        }
    val living = accessoryTrees.filter { it.living }
    val targetId =
        when {
            type != "accessory" -> null
            world.native -> accessory?.selected
            else -> ui.preview.shopSelection.accessoryTarget(living.map { it.id }, ui.selectedHomeTreeId)
        }
    val target = living.firstOrNull { it.id == targetId }
    val quantity = if (world.native) shop?.quantity(id) ?: 1 else ui.preview.shopSelection.quantity
    val checkoutUnavailable = world.native && type == "purchase" && (product == null || wallet == null)
    val purchase =
        purchaseAvailability(
            coins,
            price,
            owned,
            permanent,
            ui.busy ||
                checkoutUnavailable ||
                shop?.state?.isPurchasing == true ||
                shop?.state?.isLoading == true ||
                accessory?.busy == true ||
                accessory?.state?.loading == true,
            quantity,
        )
    val total = purchase.total
    val full =
        when {
            type == "plant" && planting != null -> planting.state.seed == id && planting.full
            type == "purchase" && shop != null -> !shop.state.isLoading && !shop.state.wallet.hasPlantingPlot
            !world.native && (type == "plant" || type == "purchase") -> world.emptyPlots().isEmpty()
            else -> false
        }
    val title = bioModalTitle(type, id, permanent, full) { cosmetic?.name ?: details.name }
    val garden =
        if (world.native && ui.route == "garden" && type in setOf("unlock", "water-all")) {
            koinViewModel<GardenViewModel>()
        } else {
            null
        }
    val gardenState = garden?.state?.collectAsStateWithLifecycle()?.value
    val gardenDetails = gardenState?.takeUnless { it.isLoading && it.garden.plots.isEmpty() }
    val dismiss = {
        if (!ui.busy &&
            planting?.state?.busy != true &&
            shop?.state?.isPurchasing != true &&
            accessory?.busy != true &&
            backupState?.pending == null &&
            gardenState?.isLoading != true &&
            treeDisposition?.loading != true
        ) {
            accessory?.close()
            treeDisposition?.dismiss()
            if (type == "confirm-import") backup?.dispatch(BackupAction.Cancelled)
            ui.modal = ""
            ui.modalMessage = ""
        }
    }
    val currentDismiss by rememberUpdatedState(dismiss)
    DisposableEffect(ui) {
        ui.dismissModal = { currentDismiss() }
        onDispose { ui.dismissModal = null }
    }
    val hasFooter =
        type !in listOf("tree-picker", "seed-picker", "accessory", "plant", "permission-choice", "permission-settings", "license") ||
            type == "plant" &&
            full
    BioModalSurface(
        title = title,
        busy = ui.busy,
        message = ui.modalMessage,
        scrollToBottom = !world.native && ui.preview.sheetBottom,
        dismiss = dismiss,
        content = {
            when (type) {
                "tree-picker" ->
                    if (world.native) {
                        if (treeHomeSelection != null) {
                            BioLiveTreePicker(treeHomeSelection) { ui.show("seed-picker") }
                        }
                    } else {
                        BioPreviewTreePicker(world, ui)
                    }
                "seed-picker" -> {
                    val onSeed: (String) -> Unit = { ui.show("plant", it) }
                    val onShop: () -> Unit = {
                        ui.requestShopTab("seeds")
                        ui.go("shop")
                    }
                    if (world.native) {
                        if (planting != null) BioLiveSeedPicker(planting, onSeed, onShop)
                    } else {
                        BioPreviewSeedPicker(world, onSeed, onShop)
                    }
                }
                "purchase" ->
                    BioPurchaseBody(
                        id = id,
                        item = details,
                        seed = seed,
                        permanent = permanent,
                        total = total,
                        full = full,
                        coins = coins,
                        stock = stock,
                        quantity = quantity,
                        quantityBusy = ui.busy || world.native && (shop?.state?.isLoading != false || shop.state.isPurchasing),
                        onQuantity = { value ->
                            if (!world.native) {
                                ui.preview.shopSelection.updateQuantity(value)
                            } else if (ui.modal == "purchase" && ui.modalId == id) {
                                shop?.setQuantity(id, value)
                            }
                        },
                    )
                "accessory" ->
                    BioAccessoryBody(
                        id = id,
                        price = price,
                        owned = owned,
                        purchase = purchase,
                        trees = accessoryTrees,
                        living = living,
                        target = target,
                        coins = coins,
                        equipping = accessory?.state?.pending == AccessoryAction.Equip,
                        buying = accessory?.state?.pending == AccessoryAction.Buy,
                        onSelect = {
                            if (world.native) {
                                accessory?.select(it)
                            } else {
                                ui.preview.shopSelection.targetTree = it
                            }
                        },
                        onEquip = { accessory?.equip() },
                        onBuy = { accessory?.buy() },
                    )
                "plant" ->
                    if (world.native) {
                        if (planting != null) {
                            BioLivePlantDialog(planting, id, details.name, full, plantStock, ui.busy)
                        }
                    } else {
                        BioPreviewPlantDialog(world, ui, id, details.name, full, plantStock)
                    }
                else ->
                    BioModalMessages(
                        type,
                        world,
                        ui,
                        tree,
                        dismiss,
                        importSummary = backupSummary,
                        dispositionName = treeDisposition?.name,
                        saleQuote = treeDisposition?.quote,
                        watering = gardenDetails?.garden?.waterAll,
                        unlockCost = gardenDetails?.nextUnlockCost,
                        unlockCoins = if (world.native) gardenDetails?.garden?.coins ?: 0 else world.coins,
                        requestPermission = settingsModel?.let { model -> { model.dispatch(SettingsAction.RequestPermission) } },
                        openPermissionSettings =
                            settingsModel?.let { model ->
                                { model.dispatch(SettingsAction.OpenPermissionSettings) }
                            },
                    )
            }
        },
        footer = {
            if (hasFooter) {
                val binding =
                    if (world.native) {
                        bindLiveModalConfirmation(
                            ui = ui,
                            shop = shop,
                            permanent = permanent,
                            owned = owned,
                            activeFocus = activeFocus,
                            garden = garden,
                            gardenState = gardenState,
                            treeDisposition = treeDisposition,
                            settings = settingsModel,
                            backup = backup,
                        )
                    } else {
                        previewModalConfirmation(world, ui)
                    }
                val canDismiss = !ui.busy && shop?.state?.isPurchasing != true
                val purchaseAvailable = type != "purchase" || purchase.canSubmit && !(owned && equippedCan == id)
                BioModalFooter(
                    type = type,
                    id = id,
                    purchase = purchase,
                    seed = seed,
                    permanent = permanent,
                    owned = owned,
                    full = full,
                    dismiss = dismiss,
                    confirm = binding.confirm ?: {},
                    canDismiss = canDismiss,
                    canConfirm = canDismiss && purchaseAvailable && binding.available && binding.confirm != null,
                    canCheckout = binding.checkout != null || !world.native,
                    confirmCheckout = binding.checkout,
                    pendingPurchase = if (world.native) shop?.state?.pendingAction else ui.preview.purchase,
                    quantity = quantity,
                    equippedCan = equippedCan,
                )
            }
        },
    )
}
