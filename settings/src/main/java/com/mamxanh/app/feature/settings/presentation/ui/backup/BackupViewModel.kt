package com.mamxanh.app.feature.settings.presentation.ui.backup

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.mamxanh.app.core.components.design.bioLocale
import com.mamxanh.app.core.presentation.BaseViewModel
import com.mamxanh.app.feature.settings.domain.repository.BackupMetadataRepository
import com.mamxanh.app.feature.settings.domain.repository.BackupOperations
import com.mamxanh.app.feature.settings.domain.repository.InspectedBackup
import com.mamxanh.app.feature.settings.presentation.BackupImportSummary
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

class BackupViewModel(
    private val savedState: SavedStateHandle,
    private val metadata: BackupMetadataRepository,
    private val operations: BackupOperations,
) : BaseViewModel<BackupState, BackupEvent, BackupAction>(
        pickerOperations
            .firstOrNull { it.name == savedState.get<String>(PICKER_KEY) }
            ?.let { BackupState(pending = it, awaitingDocument = true) }
            ?: BackupState(),
    ) {
    private var metadataRefresh: Job? = null
    private var inspectedBackup: InspectedBackup? = null

    override fun handleAction(action: BackupAction) {
        when (action) {
            BackupAction.RefreshMetadata -> refreshMetadata()
            is BackupAction.Screen -> onScreen(action.action)
            BackupAction.ClearNext -> if (state.value.pending == null) send(BackupEvent.ConfirmFinalClear)
            is BackupAction.Confirm -> start(action.operation)
            BackupAction.Cancelled -> {
                if (state.value.working) return
                savedState.remove<String>(PICKER_KEY)
                inspectedBackup = null
                mutableState.value =
                    state.value.copy(pending = null, importSummary = null, awaitingDocument = false, failedConfirmation = null)
            }
            is BackupAction.DocumentReceived -> documentReceived(action)
        }
    }

    private fun documentReceived(action: BackupAction.DocumentReceived) {
        val current = state.value
        if (current.pending != action.operation || !current.awaitingDocument) return
        val document = action.document
        if (document == null) {
            handleAction(BackupAction.Cancelled)
            return
        }
        savedState.remove<String>(PICKER_KEY)
        mutableState.value = current.copy(awaitingDocument = false)
        runOperation(action.operation, document)
    }

    private fun runOperation(
        operation: BackupOperation,
        document: String? = null,
    ) {
        viewModelScope.launch {
            val success =
                try {
                    when (operation) {
                        BackupOperation.Clear -> operations.clear()
                        BackupOperation.Recover -> operations.recover()
                        BackupOperation.Restore -> checkNotNull(inspectedBackup).restore()
                        BackupOperation.Export -> operations.export(checkNotNull(document))
                        BackupOperation.Diagnostics -> operations.diagnostics(checkNotNull(document))
                        BackupOperation.Import -> {
                            val backup = operations.inspect(checkNotNull(document))
                            inspectedBackup = backup
                            mutableState.value = state.value.copy(pending = null, importSummary = summary(backup))
                            emitEvent(BackupEvent.ConfirmImport)
                            return@launch
                        }
                    }
                    true
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    false
                }
            val retry = operation == BackupOperation.Restore && !success
            if (!retry) inspectedBackup = null
            mutableState.value =
                state.value.copy(
                    pending = null,
                    importSummary = state.value.importSummary.takeIf { retry },
                    failedConfirmation = operation.takeIf { !success && it !in pickerOperations },
                )
            refreshMetadata()
            emitEvent(BackupEvent.Completed(operation, success))
        }
    }

    private fun summary(backup: InspectedBackup): BackupImportSummary {
        val created =
            if (backup.createdAt > 0) {
                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, bioLocale()).format(Date(backup.createdAt))
            } else {
                AppText.text(TextKey.CopyKhongRo8af7da)
            }
        return BackupImportSummary(
            backup.tasks.toString(),
            backup.trees.toString(),
            backup.occurrences.toString(),
            created,
            backup.schema.toString(),
        )
    }

    private fun refreshMetadata() {
        metadataRefresh?.cancel()
        metadataRefresh =
            viewModelScope.launch {
                val current = metadata.read()
                val kilobytes = (current.sizeBytes / 1024).coerceIn(0, Int.MAX_VALUE.toLong()).toInt()
                mutableState.value = state.value.copy(display = BackupDisplay(kilobytes, current.hasRecoveryCopy))
            }
    }

    private fun onScreen(action: BackupScreenAction) {
        if (state.value.pending != null) return
        when (action) {
            BackupScreenAction.Export -> start(BackupOperation.Export)
            BackupScreenAction.Import -> start(BackupOperation.Import)
            BackupScreenAction.Diagnostics -> start(BackupOperation.Diagnostics)
            BackupScreenAction.Clear -> {
                mutableState.value = state.value.copy(failedConfirmation = null)
                send(BackupEvent.ConfirmClear)
            }
            BackupScreenAction.Recover -> {
                mutableState.value = state.value.copy(failedConfirmation = null)
                send(BackupEvent.ConfirmRecover)
            }
            BackupScreenAction.License -> send(BackupEvent.ShowLicense)
        }
    }

    private fun start(operation: BackupOperation) {
        if (state.value.pending != null) return
        if (operation == BackupOperation.Restore && state.value.importSummary == null) return
        val awaitingDocument = operation in pickerOperations
        if (awaitingDocument) savedState[PICKER_KEY] = operation.name
        mutableState.value = state.value.copy(pending = operation, awaitingDocument = awaitingDocument, failedConfirmation = null)
        if (awaitingDocument) send(BackupEvent.OpenDocument(operation)) else runOperation(operation)
    }

    private companion object {
        const val PICKER_KEY = "backupDocumentPicker"
        val pickerOperations = setOf(BackupOperation.Export, BackupOperation.Import, BackupOperation.Diagnostics)
    }

    private fun send(event: BackupEvent) {
        viewModelScope.launch { emitEvent(event) }
    }
}
