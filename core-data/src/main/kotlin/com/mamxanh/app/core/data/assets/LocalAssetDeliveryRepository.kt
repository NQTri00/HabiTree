package com.mamxanh.app.core.data.assets

import com.mamxanh.app.core.domain.RepositoryResult
import com.mamxanh.app.core.domain.assets.AssetDeliveryRepository
import com.mamxanh.app.core.domain.assets.AssetManifest
import com.mamxanh.app.core.domain.assets.AssetPackDescriptor
import com.mamxanh.app.core.domain.assets.AssetPackId
import com.mamxanh.app.core.domain.assets.AssetPackState

data class DownloadedAssetPayload(
    val localPath: String,
    val sha256: String,
    val sizeBytes: Long,
)

interface AssetDownloaderPort {
    suspend fun download(
        descriptor: AssetPackDescriptor,
        onProgress: (Int) -> Unit,
    ): RepositoryResult<DownloadedAssetPayload>
}

class LocalAssetDeliveryRepository(
    private val manifest: AssetManifest,
    private val downloader: AssetDownloaderPort? = null,
) : AssetDeliveryRepository {
    private val descriptorsById: Map<AssetPackId, AssetPackDescriptor> =
        manifest.packs.associateBy { it.id }

    private val states: MutableMap<AssetPackId, AssetPackState> =
        manifest.packs
            .associate { pack ->
                pack.id to if (pack.bundled) AssetPackState.Bundled else AssetPackState.NotDownloaded
            }.toMutableMap()

    override fun getManifest(): AssetManifest = manifest

    override fun getPackState(id: AssetPackId): AssetPackState = states[id] ?: AssetPackState.Failed("Unknown asset pack: ${id.value}")

    override fun getAllPackStates(): Map<AssetPackId, AssetPackState> = states.toMap()

    override suspend fun downloadPack(
        id: AssetPackId,
        onProgress: (Int) -> Unit,
    ): RepositoryResult<AssetPackState.Downloaded> {
        val descriptor =
            descriptorsById[id]
                ?: return RepositoryResult.Error("Unknown asset pack: ${id.value}")
        if (descriptor.bundled) {
            return RepositoryResult.Error("Asset pack ${id.value} is already bundled in the app.")
        }
        val current = states[id]
        if (current is AssetPackState.Downloaded && current.sha256.equals(descriptor.sha256, ignoreCase = true)) {
            return RepositoryResult.Success(current)
        }
        val activeDownloader =
            downloader
                ?: return RepositoryResult.Error("No remote asset downloader configured for offline mode.")
        states[id] = AssetPackState.Downloading(0)
        val result =
            activeDownloader.download(descriptor) { percent ->
                val clamped = percent.coerceIn(0, 100)
                states[id] = AssetPackState.Downloading(clamped)
                onProgress(clamped)
            }
        return when (result) {
            is RepositoryResult.Error -> {
                states[id] = AssetPackState.Failed(result.message)
                result
            }

            is RepositoryResult.Success -> {
                val payload = result.value
                if (!payload.sha256.equals(descriptor.sha256, ignoreCase = true)) {
                    val reason = "Checksum mismatch for ${id.value}: expected ${descriptor.sha256}, got ${payload.sha256}"
                    states[id] = AssetPackState.Failed(reason)
                    RepositoryResult.Error(reason)
                } else {
                    val downloaded =
                        AssetPackState.Downloaded(
                            localPath = payload.localPath,
                            sha256 = payload.sha256,
                            sizeBytes = payload.sizeBytes,
                        )
                    states[id] = downloaded
                    RepositoryResult.Success(downloaded)
                }
            }
        }
    }

    override suspend fun evictPack(id: AssetPackId): RepositoryResult<Unit> {
        val descriptor =
            descriptorsById[id]
                ?: return RepositoryResult.Error("Unknown asset pack: ${id.value}")
        if (descriptor.bundled) {
            return RepositoryResult.Error("Cannot evict bundled asset pack: ${id.value}")
        }
        states[id] = AssetPackState.NotDownloaded
        return RepositoryResult.Success(Unit)
    }

    override fun cachedBytes(): Long =
        states.values.sumOf { state ->
            if (state is AssetPackState.Downloaded) state.sizeBytes else 0L
        }
}
