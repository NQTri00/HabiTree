package com.mamxanh.app.feature.settings.presentation.ui.cloud

import com.mamxanh.app.core.presentation.UiEvent

sealed interface CloudStorageEvent : UiEvent {
    data class SignedIn(
        val displayName: String,
    ) : CloudStorageEvent

    data object SignedOut : CloudStorageEvent

    data object SyncComplete : CloudStorageEvent

    data class PackDownloaded(
        val packId: String,
    ) : CloudStorageEvent

    data class PackCleared(
        val packId: String,
    ) : CloudStorageEvent

    data class OperationError(
        val message: String,
    ) : CloudStorageEvent
}
