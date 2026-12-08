package com.mamxanh.app.feature.settings.presentation.ui.cloud

import com.mamxanh.app.core.domain.assets.AssetPackId
import com.mamxanh.app.core.presentation.UiAction

sealed interface CloudStorageAction : UiAction {
    data object Refresh : CloudStorageAction

    data object SignInWithGoogle : CloudStorageAction

    data object SignOut : CloudStorageAction

    data class TriggerSync(
        val localRevision: Long,
    ) : CloudStorageAction

    data class DownloadPack(
        val id: AssetPackId,
    ) : CloudStorageAction

    data class EvictPack(
        val id: AssetPackId,
    ) : CloudStorageAction
}
