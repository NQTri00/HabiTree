package com.mamxanh.app.feature.settings.presentation.ui.backup

import com.mamxanh.app.core.presentation.UiAction

sealed interface BackupAction : UiAction {
    data object RefreshMetadata : BackupAction

    data class Screen(
        val action: BackupScreenAction,
    ) : BackupAction

    data object Cancelled : BackupAction

    data class DocumentReceived(
        val operation: BackupOperation,
        val document: String?,
    ) : BackupAction

    data object ClearNext : BackupAction

    data class Confirm(
        val operation: BackupOperation,
    ) : BackupAction
}
