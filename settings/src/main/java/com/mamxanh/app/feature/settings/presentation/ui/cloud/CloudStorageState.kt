package com.mamxanh.app.feature.settings.presentation.ui.cloud

import androidx.compose.runtime.Immutable
import com.mamxanh.app.core.domain.assets.AssetPackId
import com.mamxanh.app.core.domain.assets.AssetPackKind
import com.mamxanh.app.core.domain.assets.AssetPackState
import com.mamxanh.app.core.domain.auth.AuthSession
import com.mamxanh.app.core.domain.sync.SyncState
import com.mamxanh.app.core.presentation.UiState

@Immutable
data class AssetPackRow(
    val id: AssetPackId,
    val kind: AssetPackKind,
    val sizeBytes: Long,
    val bundled: Boolean,
    val state: AssetPackState,
)

@Immutable
data class CloudStorageState(
    val session: AuthSession = AuthSession.Guest,
    val syncState: SyncState = SyncState.Idle,
    val packs: List<AssetPackRow> = emptyList(),
    val cachedBytes: Long = 0L,
    val busy: Boolean = false,
) : UiState
