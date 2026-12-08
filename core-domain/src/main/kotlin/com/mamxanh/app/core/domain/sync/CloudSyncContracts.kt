package com.mamxanh.app.core.domain.sync

import com.mamxanh.app.core.domain.RepositoryResult

enum class SyncConflictStrategy {
    LAST_WRITE_WINS,
    MERGE_MONOTONIC,
}

sealed interface SyncState {
    data object Idle : SyncState

    data object Syncing : SyncState

    data object Offline : SyncState

    data class Synced(
        val lastSyncedAtEpochMs: Long,
        val syncedRevision: Long,
    ) : SyncState

    data class Error(
        val message: String,
    ) : SyncState
}

interface CloudSyncRepository {
    fun currentState(): SyncState

    suspend fun syncNow(
        localRevision: Long,
        strategy: SyncConflictStrategy = SyncConflictStrategy.MERGE_MONOTONIC,
    ): RepositoryResult<SyncState.Synced>
}

class GetSyncStateUseCase(
    private val repository: CloudSyncRepository,
) {
    operator fun invoke(): SyncState = repository.currentState()
}

class TriggerCloudSyncUseCase(
    private val repository: CloudSyncRepository,
) {
    suspend operator fun invoke(
        localRevision: Long,
        strategy: SyncConflictStrategy = SyncConflictStrategy.MERGE_MONOTONIC,
    ): RepositoryResult<SyncState.Synced> = repository.syncNow(localRevision, strategy)
}
