package com.mamxanh.app.presentation.bio

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mamxanh.app.feature.garden.presentation.ui.garden.GardenIntent
import com.mamxanh.app.feature.garden.presentation.ui.garden.GardenState
import com.mamxanh.app.feature.garden.presentation.ui.garden.GardenViewModel
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupAction
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupOperation
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupState
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupViewModel
import com.mamxanh.app.feature.settings.presentation.ui.settings.SettingsAction
import com.mamxanh.app.feature.settings.presentation.ui.settings.SettingsViewModel
import com.mamxanh.app.feature.shop.presentation.ui.shop.ShopPendingAction
import com.mamxanh.app.feature.tasks.presentation.ui.detail.TaskDetailAction
import com.mamxanh.app.feature.tasks.presentation.ui.insights.InsightsAction
import com.mamxanh.app.feature.tasks.presentation.ui.rest.RestAction
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey
import java.util.UUID

internal class BioModalConfirmation(
    val confirm: (() -> Unit)?,
    val available: Boolean,
    val checkout: ((ShopPendingAction) -> Unit)? = null,
    val busy: Boolean = false,
    val message: String = "",
)

private fun backupFailureMessage(
    failed: BackupOperation?,
    expected: BackupOperation,
): String = if (failed == expected) AppText.text(TextKey.CopyKhongTheXuLyTepDuLieuHienTaiGiuNguyenAa333d) else ""

@Composable
internal fun bindLiveModalConfirmation(
    ui: BioController,
    shop: LiveShop?,
    activeFocus: LiveFocus?,
    garden: GardenViewModel?,
    gardenState: GardenState?,
    treeDisposition: BioTreeDisposition?,
    settings: SettingsViewModel?,
    backup: BackupViewModel?,
    backupState: BackupState?,
): BioModalConfirmation {
    val type = ui.modal
    val id = ui.modalId
    val route = ui.route
    val argument = ui.param

    fun isCurrentConfirmation() = ui.modal == type && ui.modalId == id && ui.route == route && ui.param == argument

    val archive = if (type == "archive" && ui.route == "task" && ui.param == id) taskDetailViewModel(id) else null
    val archiveState = archive?.state?.collectAsStateWithLifecycle()?.value
    val focus = activeFocus.takeIf { type == "focus-end" }
    val rest = if (ui.route == "rest" && type == "ticket") restViewModel() else null
    val restState = rest?.state?.collectAsStateWithLifecycle()?.value
    val insights = if (ui.route == "insights" && ui.param == id && type == "adjust") insightsViewModel() else null
    val insightsState = insights?.state?.collectAsStateWithLifecycle()?.value
    val checkout: ((ShopPendingAction) -> Unit)? =
        shop?.takeIf { type == "purchase" }?.let { live ->
            { action ->
                if (isCurrentConfirmation()) {
                    live.confirmCheckout(id, action, ui.preferredPlantingPlot)
                }
            }
        }
    val confirm: (() -> Unit)? =
        when (type) {
            "plant", "fertilizer-help" -> {
                { ui.go("garden") }
            }
            "discard" -> ui::discard
            "focus-end" -> focus?.let { it::end }
            "ticket" -> rest?.let { model -> { model.dispatch(RestAction.BuyTicket) } }
            "adjust" -> insights?.let { model -> { model.dispatch(InsightsAction.ApplyAdjustment(id)) } }
            "unlock" ->
                id.toIntOrNull()?.let { plot ->
                    garden?.let { model -> { model.dispatch(GardenIntent.UnlockPlot(plot)) } }
                }
            "water-all" ->
                garden?.let { model ->
                    { model.dispatch(GardenIntent.WaterAll(UUID.randomUUID().toString())) }
                }
            "remove", "sell" -> treeDisposition?.confirm
            "archive" -> archive?.let { model -> { model.dispatch(TaskDetailAction.Archive) } }
            "permission" -> settings?.let { model -> { model.dispatch(SettingsAction.RequestPermission) } }
            "clear" -> backup?.let { model -> { model.dispatch(BackupAction.ClearNext) } }
            "clear-final" -> backup?.let { model -> { model.dispatch(BackupAction.Confirm(BackupOperation.Clear)) } }
            "recover" -> backup?.let { model -> { model.dispatch(BackupAction.Confirm(BackupOperation.Recover)) } }
            "confirm-import" -> backup?.let { model -> { model.dispatch(BackupAction.Confirm(BackupOperation.Restore)) } }
            else -> null
        }
    val available =
        when (type) {
            "archive" -> archiveState?.let { !it.loading && !it.busy && it.task != null } == true
            "focus-end" -> focus?.busy == false
            "unlock" -> gardenState?.isLoading == false && gardenState.canUnlock(id.toIntOrNull())
            "water-all" -> gardenState?.isLoading == false
            "remove", "sell" -> treeDisposition?.quote != null && !treeDisposition.loading
            "ticket" -> restState?.busy == false && restState.schedule?.canBuyTicket == true
            "adjust" -> insightsState?.busy == false
            else -> true
        }
    val confirmCurrent = confirm?.let { submit -> { if (isCurrentConfirmation()) submit() } }
    val busy =
        when (type) {
            "archive" -> archiveState?.busy == true
            "focus-end" -> focus?.busy == true
            "ticket" -> restState?.busy == true
            "adjust" -> insightsState?.busy == true
            else -> false
        }
    val message =
        when (type) {
            "archive" -> archiveState?.archiveError.orEmpty()
            "focus-end" -> focus?.endError.orEmpty()
            "ticket" -> restState?.ticketError.orEmpty()
            "adjust" ->
                insightsState
                    ?.adjustmentError
                    ?.takeIf { (taskId, _) -> taskId == id }
                    ?.second
                    .orEmpty()
            "unlock", "water-all" ->
                gardenState
                    ?.confirmationError
                    ?.takeIf { (action, _) ->
                        when (action) {
                            is GardenIntent.UnlockPlot -> type == "unlock" && id == action.plotId.toString()
                            is GardenIntent.WaterAll -> type == "water-all"
                            else -> false
                        }
                    }?.second
                    .orEmpty()
            "clear-final" -> backupFailureMessage(backupState?.failedConfirmation, BackupOperation.Clear)
            "recover" -> backupFailureMessage(backupState?.failedConfirmation, BackupOperation.Recover)
            "confirm-import" -> backupFailureMessage(backupState?.failedConfirmation, BackupOperation.Restore)
            else -> ""
        }
    return BioModalConfirmation(confirmCurrent, available, checkout, busy, message)
}

internal fun previewModalConfirmation(
    world: BioWorld,
    ui: BioController,
): BioModalConfirmation {
    val type = ui.modal
    val confirm: () -> Unit = {
        when (type) {
            "plant", "fertilizer-help" -> ui.go("garden")
            "discard" -> ui.discard()
            "permission" -> ui.show("permission-choice")
            "clear" -> ui.show("clear-final")
            else -> Unit
        }
    }
    val available =
        when (type) {
            "unlock" -> world.coins >= 400 + (world.state.i("unlocked", 5) - 5).coerceAtLeast(0) * 200
            "ticket" -> world.coins >= 250
            else -> true
        }
    return BioModalConfirmation(confirm, available)
}
