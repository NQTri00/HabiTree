package com.mamxanh.app.feature.settings.presentation.ui.cloud

import androidx.lifecycle.viewModelScope
import com.mamxanh.app.core.domain.RepositoryResult
import com.mamxanh.app.core.domain.assets.AssetDeliveryRepository
import com.mamxanh.app.core.domain.assets.AssetPackId
import com.mamxanh.app.core.domain.assets.DownloadAssetPackUseCase
import com.mamxanh.app.core.domain.assets.EvictAssetPackUseCase
import com.mamxanh.app.core.domain.assets.GetAssetCacheUsageUseCase
import com.mamxanh.app.core.domain.auth.AuthRepository
import com.mamxanh.app.core.domain.auth.SignInWithGoogleUseCase
import com.mamxanh.app.core.domain.auth.SignOutUseCase
import com.mamxanh.app.core.domain.sync.CloudSyncRepository
import com.mamxanh.app.core.domain.sync.TriggerCloudSyncUseCase
import com.mamxanh.app.core.presentation.BaseViewModel
import kotlinx.coroutines.launch

class CloudStorageViewModel(
    private val authRepository: AuthRepository,
    private val syncRepository: CloudSyncRepository,
    private val assetRepository: AssetDeliveryRepository,
    private val signInWithGoogle: SignInWithGoogleUseCase = SignInWithGoogleUseCase(authRepository),
    private val signOut: SignOutUseCase = SignOutUseCase(authRepository),
    private val triggerCloudSync: TriggerCloudSyncUseCase = TriggerCloudSyncUseCase(syncRepository),
    private val downloadAssetPack: DownloadAssetPackUseCase = DownloadAssetPackUseCase(assetRepository),
    private val evictAssetPack: EvictAssetPackUseCase = EvictAssetPackUseCase(assetRepository),
    private val getAssetCacheUsage: GetAssetCacheUsageUseCase = GetAssetCacheUsageUseCase(assetRepository),
) : BaseViewModel<CloudStorageState, CloudStorageEvent, CloudStorageAction>(
        snapshotState(authRepository, syncRepository, assetRepository, getAssetCacheUsage),
    ) {
    override fun handleAction(action: CloudStorageAction) {
        when (action) {
            CloudStorageAction.Refresh -> refreshSnapshot()
            CloudStorageAction.SignInWithGoogle -> runSignIn()
            CloudStorageAction.SignOut -> runSignOut()
            is CloudStorageAction.TriggerSync -> runSync(action.localRevision)
            is CloudStorageAction.DownloadPack -> runDownload(action.id)
            is CloudStorageAction.EvictPack -> runEvict(action.id)
        }
    }

    private fun refreshSnapshot() {
        mutableState.value =
            snapshotState(authRepository, syncRepository, assetRepository, getAssetCacheUsage, busy = false)
    }

    private fun runSignIn() {
        if (state.value.busy) return
        mutableState.value = state.value.copy(busy = true)
        viewModelScope.launch {
            when (val result = signInWithGoogle()) {
                is RepositoryResult.Error -> emitEvent(CloudStorageEvent.Feedback(result.message))
                is RepositoryResult.Success -> emitEvent(CloudStorageEvent.Feedback("Signed in as ${result.value.user.displayName}"))
            }
            refreshSnapshot()
        }
    }

    private fun runSignOut() {
        if (state.value.busy) return
        mutableState.value = state.value.copy(busy = true)
        viewModelScope.launch {
            signOut()
            emitEvent(CloudStorageEvent.Feedback("Signed out to Guest mode"))
            refreshSnapshot()
        }
    }

    private fun runSync(localRevision: Long) {
        if (state.value.busy) return
        mutableState.value = state.value.copy(busy = true)
        viewModelScope.launch {
            when (val result = triggerCloudSync(localRevision)) {
                is RepositoryResult.Error -> emitEvent(CloudStorageEvent.Feedback(result.message))
                is RepositoryResult.Success -> emitEvent(CloudStorageEvent.Feedback("Cloud sync complete"))
            }
            refreshSnapshot()
        }
    }

    private fun runDownload(id: AssetPackId) {
        if (state.value.busy) return
        mutableState.value = state.value.copy(busy = true)
        viewModelScope.launch {
            when (val result = downloadAssetPack(id) { refreshSnapshot() }) {
                is RepositoryResult.Error -> emitEvent(CloudStorageEvent.Feedback(result.message))
                is RepositoryResult.Success -> emitEvent(CloudStorageEvent.Feedback("Downloaded ${id.value}"))
            }
            refreshSnapshot()
        }
    }

    private fun runEvict(id: AssetPackId) {
        if (state.value.busy) return
        mutableState.value = state.value.copy(busy = true)
        viewModelScope.launch {
            when (val result = evictAssetPack(id)) {
                is RepositoryResult.Error -> emitEvent(CloudStorageEvent.Feedback(result.message))
                is RepositoryResult.Success -> emitEvent(CloudStorageEvent.Feedback("Cleared cache for ${id.value}"))
            }
            refreshSnapshot()
        }
    }
}

private fun snapshotState(
    authRepository: AuthRepository,
    syncRepository: CloudSyncRepository,
    assetRepository: AssetDeliveryRepository,
    getAssetCacheUsage: GetAssetCacheUsageUseCase,
    busy: Boolean = false,
): CloudStorageState {
    val states = assetRepository.getAllPackStates()
    val rows =
        assetRepository.getManifest().packs.map { descriptor ->
            AssetPackRow(
                id = descriptor.id,
                kind = descriptor.kind,
                sizeBytes = descriptor.sizeBytes,
                bundled = descriptor.bundled,
                state = states[descriptor.id] ?: assetRepository.getPackState(descriptor.id),
            )
        }
    return CloudStorageState(
        session = authRepository.currentSession(),
        syncState = syncRepository.currentState(),
        packs = rows,
        cachedBytes = getAssetCacheUsage(),
        busy = busy,
    )
}
