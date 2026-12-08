package com.mamxanh.app.di

import com.mamxanh.app.BuildConfig
import com.mamxanh.app.core.config.HabiTreeConfigProvider
import com.mamxanh.app.core.data.assets.LocalAssetDeliveryRepository
import com.mamxanh.app.core.data.auth.OfflineFirstAuthRepository
import com.mamxanh.app.core.data.sync.OfflineFirstCloudSyncRepository
import com.mamxanh.app.core.domain.RepositoryResult
import com.mamxanh.app.core.domain.assets.AssetDeliveryRepository
import com.mamxanh.app.core.domain.assets.AssetManifest
import com.mamxanh.app.core.domain.assets.AssetPackDescriptor
import com.mamxanh.app.core.domain.assets.AssetPackId
import com.mamxanh.app.core.domain.assets.AssetPackKind
import com.mamxanh.app.core.domain.assets.DownloadAssetPackUseCase
import com.mamxanh.app.core.domain.assets.EvictAssetPackUseCase
import com.mamxanh.app.core.domain.assets.GetAssetCacheUsageUseCase
import com.mamxanh.app.core.domain.auth.AuthRepository
import com.mamxanh.app.core.domain.auth.SignInWithGoogleUseCase
import com.mamxanh.app.core.domain.auth.SignOutUseCase
import com.mamxanh.app.core.domain.sync.CloudSyncRepository
import com.mamxanh.app.core.domain.sync.TriggerCloudSyncUseCase
import com.mamxanh.app.core.presentation.navigation.HabiTreeFeatureDestination
import com.mamxanh.app.core.presentation.navigation.HabiTreeRouteRegistry
import com.mamxanh.app.data.BackupService
import com.mamxanh.app.data.local.GardenDatabase
import com.mamxanh.app.feature.catalog.data.repository.catalogDataModule
import com.mamxanh.app.feature.catalog.presentation.di.catalogPresentationModule
import com.mamxanh.app.feature.garden.data.di.gardenDataModule
import com.mamxanh.app.feature.garden.presentation.di.gardenPresentationModule
import com.mamxanh.app.feature.home.data.di.homeDashboardDataModule
import com.mamxanh.app.feature.home.data.di.homeTreeSelectionDataModule
import com.mamxanh.app.feature.home.presentation.di.homePresentationModule
import com.mamxanh.app.feature.inventory.data.di.inventoryDataModule
import com.mamxanh.app.feature.inventory.presentation.di.inventoryPresentationModule
import com.mamxanh.app.feature.settings.data.di.settingsDataModule
import com.mamxanh.app.feature.settings.domain.model.TaskReminderSettings
import com.mamxanh.app.feature.settings.domain.repository.BackupMetadata
import com.mamxanh.app.feature.settings.domain.repository.BackupMetadataRepository
import com.mamxanh.app.feature.settings.domain.repository.BackupOperations
import com.mamxanh.app.feature.settings.domain.usecase.SaveReminderSettingsUseCase
import com.mamxanh.app.feature.settings.presentation.di.settingsPresentationModule
import com.mamxanh.app.feature.shop.data.di.shopDataModule
import com.mamxanh.app.feature.shop.presentation.di.shopPresentationModule
import com.mamxanh.app.feature.stats.data.di.statsDataModule
import com.mamxanh.app.feature.stats.presentation.di.statsPresentationModule
import com.mamxanh.app.feature.tasks.data.di.taskDataModule
import com.mamxanh.app.feature.tasks.data.repository.focusSessionDataModule
import com.mamxanh.app.feature.tasks.domain.repository.TaskOperationResult
import com.mamxanh.app.feature.tasks.domain.repository.TaskReminderWriter
import com.mamxanh.app.feature.tasks.presentation.di.tasksPresentationModule
import com.mamxanh.app.feature.tree.data.di.treeDataModule
import com.mamxanh.app.feature.tree.presentation.di.treePresentationModule
import com.mamxanh.shared.data.GameDatabase
import com.mamxanh.shared.di.sharedModule
import com.mamxanh.shared.network.NetworkConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import org.koin.dsl.onClose

fun appModule(configProvider: HabiTreeConfigProvider = HabiTreeConfigProvider()) =
    module {
        includes(sharedModule(NetworkConfig(configProvider.config.apiBaseUrl)))
        single { configProvider }
        includes(*featureNavigation.map { it.navigationModule }.toTypedArray())
        includes(
            homeDashboardDataModule,
            homeTreeSelectionDataModule,
            focusSessionDataModule,
            taskDataModule,
            inventoryDataModule,
            inventoryPresentationModule,
            shopDataModule,
            treeDataModule,
            catalogDataModule,
            catalogPresentationModule,
            gardenDataModule,
            statsDataModule,
            settingsDataModule,
        )
        single<TaskReminderWriter> {
            val save = get<SaveReminderSettingsUseCase>()
            TaskReminderWriter { taskId, mode, minute, followUp ->
                when (val result = save(TaskReminderSettings(taskId, mode, minute, followUp))) {
                    is RepositoryResult.Success -> TaskOperationResult(true, result.value)
                    is RepositoryResult.Error -> TaskOperationResult(false, result.message)
                }
            }
        }
        single { HabiTreeRouteRegistry(getAll<HabiTreeFeatureDestination>()) }
        includes(
            homePresentationModule,
            tasksPresentationModule,
            gardenPresentationModule,
            shopPresentationModule,
            treePresentationModule,
            statsPresentationModule,
            settingsPresentationModule,
        )
        single { GardenDatabase(androidContext()) } onClose { it?.close() }
        single<GameDatabase> { get<GardenDatabase>() }
        single { BackupService(androidContext(), get(), BuildConfig.VERSION_NAME) }
        single<BackupOperations> { AndroidBackupOperations(get()) }
        single<BackupMetadataRepository> {
            val backupService = get<BackupService>()
            BackupMetadataRepository {
                withContext(Dispatchers.IO) {
                    BackupMetadata(backupService.sizeBytes(), backupService.hasSafety())
                }
            }
        }
        single<AuthRepository> { OfflineFirstAuthRepository() }
        single<CloudSyncRepository> { OfflineFirstCloudSyncRepository(get()) }
        single<AssetDeliveryRepository> { LocalAssetDeliveryRepository(defaultAssetManifest()) }
        factory { SignInWithGoogleUseCase(get()) }
        factory { SignOutUseCase(get()) }
        factory { TriggerCloudSyncUseCase(get()) }
        factory { DownloadAssetPackUseCase(get()) }
        factory { EvictAssetPackUseCase(get()) }
        factory { GetAssetCacheUsageUseCase(get()) }
    }

private fun defaultAssetManifest(): AssetManifest =
    AssetManifest(
        schemaVersion = 1,
        packs =
            listOf(
                AssetPackDescriptor(
                    id = AssetPackId("starter-core"),
                    kind = AssetPackKind.STARTER_CORE,
                    version = 1,
                    sizeBytes = 4_200_000L,
                    sha256 = "bundled",
                    bundled = true,
                ),
                AssetPackDescriptor(
                    id = AssetPackId("species-sakura-growth"),
                    kind = AssetPackKind.GROWTH_ANIMATION,
                    version = 1,
                    sizeBytes = 12_500_000L,
                    sha256 = "pending-remote-sha256",
                    bundled = false,
                ),
                AssetPackDescriptor(
                    id = AssetPackId("species-mandarin-bonsai-growth"),
                    kind = AssetPackKind.GROWTH_ANIMATION,
                    version = 1,
                    sizeBytes = 11_800_000L,
                    sha256 = "pending-remote-sha256",
                    bundled = false,
                ),
            ),
    )
