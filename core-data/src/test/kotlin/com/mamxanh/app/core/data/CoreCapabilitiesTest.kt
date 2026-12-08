package com.mamxanh.app.core.data

import com.mamxanh.app.core.data.assets.AssetDownloaderPort
import com.mamxanh.app.core.data.assets.DownloadedAssetPayload
import com.mamxanh.app.core.data.assets.LocalAssetDeliveryRepository
import com.mamxanh.app.core.data.auth.GoogleAuthPort
import com.mamxanh.app.core.data.auth.OfflineFirstAuthRepository
import com.mamxanh.app.core.data.sync.OfflineFirstCloudSyncRepository
import com.mamxanh.app.core.data.sync.RemoteSyncTransportPort
import com.mamxanh.app.core.domain.RepositoryResult
import com.mamxanh.app.core.domain.assets.AssetManifest
import com.mamxanh.app.core.domain.assets.AssetPackDescriptor
import com.mamxanh.app.core.domain.assets.AssetPackId
import com.mamxanh.app.core.domain.assets.AssetPackKind
import com.mamxanh.app.core.domain.assets.AssetPackState
import com.mamxanh.app.core.domain.assets.DownloadAssetPackUseCase
import com.mamxanh.app.core.domain.assets.EvictAssetPackUseCase
import com.mamxanh.app.core.domain.assets.GetAssetCacheUsageUseCase
import com.mamxanh.app.core.domain.auth.AuthSession
import com.mamxanh.app.core.domain.auth.AuthUser
import com.mamxanh.app.core.domain.auth.SignInWithGoogleUseCase
import com.mamxanh.app.core.domain.auth.SignOutUseCase
import com.mamxanh.app.core.domain.sync.SyncConflictStrategy
import com.mamxanh.app.core.domain.sync.SyncState
import com.mamxanh.app.core.domain.sync.TriggerCloudSyncUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine

class CoreCapabilitiesTest {
    private fun <T> runSuspend(block: suspend () -> T): T {
        var outcome: Result<T>? = null
        block.startCoroutine(
            object : Continuation<T> {
                override val context = EmptyCoroutineContext

                override fun resumeWith(result: Result<T>) {
                    outcome = result
                }
            },
        )
        return requireNotNull(outcome).getOrThrow()
    }

    @Test
    fun assetDeliveryVerifiesChecksumsAndManagesCache() {
        val starter =
            AssetPackDescriptor(
                id = AssetPackId("starter-core"),
                kind = AssetPackKind.STARTER_CORE,
                version = 1,
                sizeBytes = 1024L,
                sha256 = "aaa",
                bundled = true,
            )
        val sakura =
            AssetPackDescriptor(
                id = AssetPackId("species-sakura"),
                kind = AssetPackKind.GROWTH_ANIMATION,
                version = 1,
                sizeBytes = 4_200_000L,
                sha256 = "expected-sha256",
                bundled = false,
                remoteUrl = "https://cdn.example.test/packs/species-sakura.zip",
            )
        val manifest = AssetManifest(schemaVersion = 1, packs = listOf(starter, sakura))
        val progressSteps = mutableListOf<Int>()
        val downloader =
            object : AssetDownloaderPort {
                override suspend fun download(
                    descriptor: AssetPackDescriptor,
                    onProgress: (Int) -> Unit,
                ): RepositoryResult<DownloadedAssetPayload> {
                    onProgress(50)
                    onProgress(100)
                    return RepositoryResult.Success(
                        DownloadedAssetPayload(
                            localPath = "/cache/packs/${descriptor.id.value}",
                            sha256 = descriptor.sha256,
                            sizeBytes = descriptor.sizeBytes,
                        ),
                    )
                }
            }
        val repo = LocalAssetDeliveryRepository(manifest, downloader)
        val download = DownloadAssetPackUseCase(repo)
        val evict = EvictAssetPackUseCase(repo)
        val cacheUsage = GetAssetCacheUsageUseCase(repo)

        assertEquals(AssetPackState.Bundled, repo.getPackState(starter.id))
        assertEquals(AssetPackState.NotDownloaded, repo.getPackState(sakura.id))
        assertEquals(0L, cacheUsage())

        val downloaded = runSuspend { download(sakura.id) { progressSteps += it } }
        assertTrue(downloaded is RepositoryResult.Success)
        assertEquals(listOf(50, 100), progressSteps)
        assertEquals(4_200_000L, cacheUsage())
        assertTrue(repo.getPackState(sakura.id) is AssetPackState.Downloaded)

        assertTrue(runSuspend { evict(starter.id) } is RepositoryResult.Error)
        assertTrue(runSuspend { evict(sakura.id) } is RepositoryResult.Success)
        assertEquals(0L, cacheUsage())
        assertEquals(AssetPackState.NotDownloaded, repo.getPackState(sakura.id))
    }

    @Test
    fun assetDeliveryRejectsChecksumMismatch() {
        val pack =
            AssetPackDescriptor(
                id = AssetPackId("species-bonsai"),
                kind = AssetPackKind.SPECIES_ART,
                version = 1,
                sizeBytes = 2048L,
                sha256 = "valid-sha",
                bundled = false,
            )
        val badDownloader =
            object : AssetDownloaderPort {
                override suspend fun download(
                    descriptor: AssetPackDescriptor,
                    onProgress: (Int) -> Unit,
                ): RepositoryResult<DownloadedAssetPayload> =
                    RepositoryResult.Success(
                        DownloadedAssetPayload("/cache/bad", "corrupted-sha", descriptor.sizeBytes),
                    )
            }
        val repo = LocalAssetDeliveryRepository(AssetManifest(1, listOf(pack)), badDownloader)
        val result = runSuspend { repo.downloadPack(pack.id) }
        assertTrue(result is RepositoryResult.Error)
        assertTrue(repo.getPackState(pack.id) is AssetPackState.Failed)
        assertEquals(0L, repo.cachedBytes())
    }

    @Test
    fun authAndCloudSyncPreserveOfflineGuestAndUpgradeCleanly() {
        var upgradedUid: String? = null
        val user = AuthUser(uid = "user-123", displayName = "Tri", email = "tri@example.test")
        val authPort =
            object : GoogleAuthPort {
                override suspend fun signIn(): RepositoryResult<AuthSession.Authenticated> =
                    RepositoryResult.Success(AuthSession.Authenticated(user, expiresAtEpochMs = 999_999L))

                override suspend fun signOut(): RepositoryResult<Unit> = RepositoryResult.Success(Unit)
            }
        val authRepo =
            OfflineFirstAuthRepository(
                googleAuthPort = authPort,
                onGuestUpgraded = { session -> upgradedUid = session.user.uid },
            )
        val transport =
            object : RemoteSyncTransportPort {
                override suspend fun pushAndPull(
                    uid: String,
                    localRevision: Long,
                    strategy: SyncConflictStrategy,
                ): RepositoryResult<SyncState.Synced> =
                    RepositoryResult.Success(SyncState.Synced(lastSyncedAtEpochMs = 123_456L, syncedRevision = localRevision))
            }
        val syncRepo = OfflineFirstCloudSyncRepository(authRepo, transport)
        val signIn = SignInWithGoogleUseCase(authRepo)
        val signOut = SignOutUseCase(authRepo)
        val triggerSync = TriggerCloudSyncUseCase(syncRepo)

        assertEquals(AuthSession.Guest, authRepo.currentSession())
        assertTrue(runSuspend { triggerSync(localRevision = 4L) } is RepositoryResult.Error)
        assertEquals(SyncState.Offline, syncRepo.currentState())

        val signedIn = runSuspend { signIn() }
        assertTrue(signedIn is RepositoryResult.Success)
        assertEquals("user-123", upgradedUid)

        val synced = runSuspend { triggerSync(localRevision = 7L) }
        assertTrue(synced is RepositoryResult.Success)
        assertEquals(SyncState.Synced(123_456L, 7L), syncRepo.currentState())

        assertTrue(runSuspend { signOut() } is RepositoryResult.Success)
        assertEquals(AuthSession.Guest, authRepo.currentSession())
    }
}
