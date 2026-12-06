package com.mamxanh.app.presentation.bio

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupAction
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupEvent
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupOperation
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupViewModel
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey
import kotlinx.coroutines.CancellationException

@Composable
internal fun BindAndroidBackup(
    ui: BioController,
    backupModel: BackupViewModel,
    refresh: suspend () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentRefresh by rememberUpdatedState(refresh)
    val export =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
            backupModel.dispatch(BackupAction.DocumentReceived(BackupOperation.Export, uri?.toString()))
        }
    val diagnostics =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
            backupModel.dispatch(BackupAction.DocumentReceived(BackupOperation.Diagnostics, uri?.toString()))
        }
    val import =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            backupModel.dispatch(BackupAction.DocumentReceived(BackupOperation.Import, uri?.toString()))
        }
    LaunchedEffect(backupModel, lifecycleOwner) {
        if (ui.route == "data" && ui.modal.isBlank() && backupModel.state.value.importSummary != null) {
            ui.show("confirm-import")
        }
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            backupModel.events.collect { event ->
                when (event) {
                    BackupEvent.ConfirmClear -> ui.show("clear")
                    BackupEvent.ConfirmFinalClear -> ui.show("clear-final")
                    BackupEvent.ConfirmRecover -> ui.show("recover")
                    BackupEvent.ConfirmImport -> ui.show("confirm-import")
                    BackupEvent.ShowLicense -> ui.show("license")
                    is BackupEvent.OpenDocument ->
                        when (event.operation) {
                            BackupOperation.Export -> export.launch("MamXanh-" + System.currentTimeMillis() + ".mamxanh")
                            BackupOperation.Diagnostics -> diagnostics.launch("MamXanh-diagnostics.txt")
                            BackupOperation.Import ->
                                import.launch(
                                    arrayOf("application/octet-stream", "text/plain", "application/zip", "application/json"),
                                )
                            BackupOperation.Clear, BackupOperation.Recover, BackupOperation.Restore -> error("No document picker")
                        }
                    is BackupEvent.Completed -> {
                        val route =
                            if (!event.success) {
                                ""
                            } else {
                                when (event.operation) {
                                    BackupOperation.Clear -> "onboard"
                                    BackupOperation.Recover, BackupOperation.Restore -> "home"
                                    else -> ""
                                }
                            }
                        val message = AppText.text(backupResultMessage(event))
                        if (route.isNotEmpty()) {
                            try {
                                currentRefresh()
                            } catch (cancelled: CancellationException) {
                                ui.result(BioResult(true, message, route))
                                throw cancelled
                            } catch (failure: Exception) {
                                android.util.Log.w("BioNativeHost", "Backup completed before display refresh failed", failure)
                            }
                        }
                        if (event.success) {
                            ui.result(BioResult(true, message, route))
                        } else if (event.operation !in setOf(BackupOperation.Clear, BackupOperation.Recover, BackupOperation.Restore)) {
                            ui.message = message
                        }
                    }
                }
            }
        }
    }
}

private fun backupResultMessage(event: BackupEvent.Completed): TextKey {
    if (!event.success) return TextKey.CopyKhongTheXuLyTepDuLieuHienTaiGiuNguyenAa333d
    return when (event.operation) {
        BackupOperation.Clear -> TextKey.CopyDaXoaDuLieu1841a6
        BackupOperation.Recover, BackupOperation.Restore -> TextKey.CopyDaKhoiPhucDuLieuB0b459
        else -> TextKey.CopyDaLuuDuLieuD8a848
    }
}
