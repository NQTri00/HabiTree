package com.mamxanh.app.core.domain.assets

import com.mamxanh.app.core.domain.RepositoryResult

@JvmInline
value class AssetPackId(
    val value: String,
)

enum class AssetPackKind {
    STARTER_CORE,
    SPECIES_ART,
    GROWTH_ANIMATION,
    BOTANICAL_THEME,
    AMBIENT_AUDIO,
}

data class AssetPackDescriptor(
    val id: AssetPackId,
    val kind: AssetPackKind,
    val version: Int,
    val sizeBytes: Long,
    val sha256: String,
    val bundled: Boolean,
    val remoteUrl: String? = null,
)

sealed interface AssetPackState {
    data object Bundled : AssetPackState

    data object NotDownloaded : AssetPackState

    data class Downloading(
        val progressPercent: Int,
    ) : AssetPackState

    data class Downloaded(
        val localPath: String,
        val sha256: String,
        val sizeBytes: Long,
    ) : AssetPackState

    data class Failed(
        val reason: String,
    ) : AssetPackState
}

data class AssetManifest(
    val schemaVersion: Int,
    val packs: List<AssetPackDescriptor>,
)

interface AssetDeliveryRepository {
    fun getManifest(): AssetManifest

    fun getPackState(id: AssetPackId): AssetPackState

    fun getAllPackStates(): Map<AssetPackId, AssetPackState>

    suspend fun downloadPack(
        id: AssetPackId,
        onProgress: (Int) -> Unit = {},
    ): RepositoryResult<AssetPackState.Downloaded>

    suspend fun evictPack(id: AssetPackId): RepositoryResult<Unit>

    fun cachedBytes(): Long
}

class GetAssetPackStateUseCase(
    private val repository: AssetDeliveryRepository,
) {
    operator fun invoke(id: AssetPackId): AssetPackState = repository.getPackState(id)
}

class DownloadAssetPackUseCase(
    private val repository: AssetDeliveryRepository,
) {
    suspend operator fun invoke(
        id: AssetPackId,
        onProgress: (Int) -> Unit = {},
    ): RepositoryResult<AssetPackState.Downloaded> = repository.downloadPack(id, onProgress)
}

class EvictAssetPackUseCase(
    private val repository: AssetDeliveryRepository,
) {
    suspend operator fun invoke(id: AssetPackId): RepositoryResult<Unit> = repository.evictPack(id)
}

class GetAssetCacheUsageUseCase(
    private val repository: AssetDeliveryRepository,
) {
    operator fun invoke(): Long = repository.cachedBytes()
}
