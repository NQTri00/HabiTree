package com.mamxanh.app.core.data.sync

import com.mamxanh.app.core.domain.RepositoryResult
import com.mamxanh.app.core.domain.auth.AuthRepository
import com.mamxanh.app.core.domain.auth.AuthSession
import com.mamxanh.app.core.domain.sync.CloudSyncRepository
import com.mamxanh.app.core.domain.sync.SyncConflictStrategy
import com.mamxanh.app.core.domain.sync.SyncState

interface RemoteSyncTransportPort {
    suspend fun pushAndPull(
        uid: String,
        localRevision: Long,
        strategy: SyncConflictStrategy,
    ): RepositoryResult<SyncState.Synced>
}

class OfflineFirstCloudSyncRepository(
    private val authRepository: AuthRepository,
    private val remoteTransport: RemoteSyncTransportPort? = null,
) : CloudSyncRepository {
    private var state: SyncState = SyncState.Idle

    override fun currentState(): SyncState = state

    override suspend fun syncNow(
        localRevision: Long,
        strategy: SyncConflictStrategy,
    ): RepositoryResult<SyncState.Synced> {
        val session = authRepository.currentSession()
        if (session !is AuthSession.Authenticated) {
            state = SyncState.Offline
            return RepositoryResult.Error("Cloud sync requires an authenticated account.")
        }
        val transport =
            remoteTransport
                ?: run {
                    state = SyncState.Offline
                    return RepositoryResult.Error("No remote sync transport configured.")
                }
        state = SyncState.Syncing
        return when (val result = transport.pushAndPull(session.user.uid, localRevision, strategy)) {
            is RepositoryResult.Error -> {
                state = SyncState.Error(result.message)
                result
            }

            is RepositoryResult.Success -> {
                state = result.value
                result
            }
        }
    }
}
