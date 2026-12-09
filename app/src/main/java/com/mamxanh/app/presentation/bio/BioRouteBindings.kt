package com.mamxanh.app.presentation.bio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.mamxanh.app.core.components.design.LocalBioExpanded
import com.mamxanh.app.core.components.design.bioDisplayDate
import com.mamxanh.app.feature.catalog.presentation.navigation.LocalEncyclopediaRouteContent
import com.mamxanh.app.feature.catalog.presentation.navigation.LocalSpeciesRouteContent
import com.mamxanh.app.feature.garden.presentation.navigation.LocalGardenRouteContent
import com.mamxanh.app.feature.home.presentation.navigation.LocalHomeRouteContent
import com.mamxanh.app.feature.home.presentation.navigation.LocalOnboardingRouteContent
import com.mamxanh.app.feature.home.presentation.ui.home.HomeAction
import com.mamxanh.app.feature.inventory.presentation.navigation.LocalInventoryRouteContent
import com.mamxanh.app.feature.settings.presentation.navigation.BackupRouteContent
import com.mamxanh.app.feature.settings.presentation.navigation.CloudRouteContent
import com.mamxanh.app.feature.settings.presentation.navigation.LocalBackupRouteContent
import com.mamxanh.app.feature.settings.presentation.navigation.LocalSettingsRouteContent
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupAction
import com.mamxanh.app.feature.settings.presentation.ui.cloud.CloudStorageEvent
import com.mamxanh.app.feature.settings.presentation.ui.cloud.CloudStorageViewModel
import com.mamxanh.app.feature.shop.presentation.navigation.LocalShopRouteContent
import com.mamxanh.app.feature.stats.presentation.navigation.LocalAchievementsRouteContent
import com.mamxanh.app.feature.stats.presentation.navigation.LocalStatisticsRouteContent
import com.mamxanh.app.feature.stats.presentation.navigation.LocalTimelineRouteContent
import com.mamxanh.app.feature.stats.presentation.navigation.LocalWeeklyReviewRouteContent
import com.mamxanh.app.feature.tasks.presentation.navigation.FocusRouteContent
import com.mamxanh.app.feature.tasks.presentation.navigation.LocalFocusRouteContent
import com.mamxanh.app.feature.tasks.presentation.navigation.LocalInsightsRouteContent
import com.mamxanh.app.feature.tasks.presentation.navigation.LocalRestRouteContent
import com.mamxanh.app.feature.tasks.presentation.navigation.LocalTaskDetailRouteContent
import com.mamxanh.app.feature.tasks.presentation.navigation.LocalTaskFormRouteContent
import com.mamxanh.app.feature.tasks.presentation.navigation.LocalTaskListRouteContent
import com.mamxanh.app.feature.tasks.presentation.navigation.LocalTemplatesRouteContent
import com.mamxanh.app.feature.tree.domain.repository.AccessorySnapshot
import com.mamxanh.app.feature.tree.presentation.navigation.LocalTreeRouteContent
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun BioRouteBindings(
    world: BioWorld,
    ui: BioController,
    liveDataVersion: LiveDataVersion,
    liveHome: LiveHome?,
    liveCatalog: LiveCatalog?,
    liveShop: LiveShop?,
    liveJournal: LiveJournal?,
    liveTree: LiveTree?,
    liveInsights: LiveInsights?,
    liveRest: LiveRest?,
    liveForm: LiveTaskForm?,
    liveTemplates: LiveTemplates?,
    liveFocus: LiveFocus?,
    accessoryCatalog: AccessorySnapshot?,
    gutter: Dp,
    compactScreen: Boolean,
    shortScreen: Boolean,
    actionDockVisible: Boolean,
    refreshWorld: suspend () -> Unit,
    content: @Composable () -> Unit,
) {
    val liveTasks = if (world.native) bindLiveTaskList(ui) else null
    val liveGarden = if (world.native) liveGardenRouteContent(liveDataVersion, ui) else null
    val liveStats = if (world.native) liveStatisticsRouteContent(liveDataVersion, ui) else null
    val liveInventory = if (world.native) liveInventoryRouteContent(liveDataVersion, ui, accessoryCatalog) else null
    val liveAchievements = if (world.native) liveAchievements(liveDataVersion, ui) else null
    CompositionLocalProvider(
        LocalBioExpanded provides (!world.native && ui.preview.expanded),
        LocalStatisticsRouteContent provides {
            if (world.native) requireNotNull(liveStats) else statisticsRouteContent(world, ui)
        },
        LocalWeeklyReviewRouteContent provides {
            if (world.native) {
                liveWeeklyReviewRouteContent(world.date, requireNotNull(liveJournal))
            } else {
                previewWeeklyReviewRouteContent(world, ui)
            }
        },
        LocalAchievementsRouteContent provides {
            if (world.native) requireNotNull(liveAchievements) else previewAchievements()
        },
        LocalTimelineRouteContent provides {
            if (world.native) {
                liveTimelineRouteContent(requireNotNull(liveJournal))
            } else {
                previewTimelineRouteContent(world, ui)
            }
        },
        LocalGardenRouteContent provides {
            if (world.native) requireNotNull(liveGarden) else gardenRouteContent(world, ui)
        },
        LocalEncyclopediaRouteContent provides {
            if (world.native) {
                liveEncyclopediaRouteContent(requireNotNull(liveCatalog))
            } else {
                previewEncyclopediaRouteContent(world, ui)
            }
        },
        LocalSpeciesRouteContent provides { argument ->
            if (world.native) {
                liveSpeciesRouteContent(argument, requireNotNull(liveCatalog))
            } else {
                previewSpeciesRouteContent(world, ui, argument)
            }
        },
        LocalSettingsRouteContent provides {
            if (world.native) liveSettingsRouteContent(ui) else settingsRouteContent(world, ui)
        },
        LocalBackupRouteContent provides {
            if (world.native) {
                val model = backupViewModel()
                val backup by model.state.collectAsStateWithLifecycle()
                val cloudModel: CloudStorageViewModel = koinViewModel()
                val cloudState by cloudModel.state.collectAsStateWithLifecycle()
                val lifecycleOwner = LocalLifecycleOwner.current
                val context = LocalContext.current
                LaunchedEffect(cloudModel, lifecycleOwner) {
                    lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        cloudModel.events.collect { event ->
                            val message =
                                when (event) {
                                    is CloudStorageEvent.SignedIn ->
                                        context.getString(com.mamxanh.feature.settings.R.string.settings_cloud_signed_in, event.displayName)
                                    CloudStorageEvent.SignedOut ->
                                        context.getString(com.mamxanh.feature.settings.R.string.settings_cloud_event_signed_out)
                                    CloudStorageEvent.SyncComplete ->
                                        context.getString(com.mamxanh.feature.settings.R.string.settings_cloud_event_sync_complete)
                                    is CloudStorageEvent.PackDownloaded ->
                                        context.getString(
                                            com.mamxanh.feature.settings.R.string.settings_cloud_event_pack_downloaded,
                                            event.packId,
                                        )
                                    is CloudStorageEvent.PackCleared ->
                                        context.getString(
                                            com.mamxanh.feature.settings.R.string.settings_cloud_event_pack_cleared,
                                            event.packId,
                                        )
                                    is CloudStorageEvent.OperationError -> event.message
                                }
                            ui.show(message)
                        }
                    }
                }
                BackupRouteContent(
                    state = backup.display,
                    cloud =
                        CloudRouteContent(
                            state = cloudState,
                            localRevision = liveDataVersion.revision,
                            onAction = {
                                if (ui.route == "data" && ui.modal.isBlank()) cloudModel.dispatch(it)
                            },
                        ),
                ) {
                    if (ui.route == "data" && ui.modal.isBlank()) model.dispatch(BackupAction.Screen(it))
                }
            } else {
                previewBackupRouteContent(world, ui)
            }
        },
        LocalRestRouteContent provides {
            if (world.native) {
                liveRestRouteContent(world.date, requireNotNull(liveRest))
            } else {
                previewRestRouteContent(world, ui)
            }
        },
        LocalInsightsRouteContent provides { argument ->
            if (world.native) {
                liveInsightsRouteContent(world.date, argument, requireNotNull(liveInsights).forDestination(argument))
            } else {
                previewInsightsRouteContent(world, ui, argument)
            }
        },
        LocalTemplatesRouteContent provides {
            val actions: (@Composable () -> Unit)? =
                when {
                    compactScreen -> null
                    liveTemplates != null -> {
                        { liveTemplates.Actions() }
                    }
                    !world.native -> {
                        { BioTemplateActions(ui) }
                    }
                    else -> null
                }
            if (world.native) {
                liveTemplates?.content(actions)
            } else {
                previewTemplatesRouteContent(world, ui, actions)
            }
        },
        LocalTaskListRouteContent provides {
            if (world.native) {
                liveTasks?.let { liveTaskListRouteContent(it) }
            } else {
                taskListRouteContent(world, ui)
            }
        },
        LocalTaskDetailRouteContent provides { argument ->
            if (world.native) liveTaskDetailRouteContent(ui, argument) else taskDetailRouteContent(world, ui, argument)
        },
        LocalTaskFormRouteContent provides { argument ->
            if (world.native) {
                liveForm?.takeIf { ui.param == argument }?.content(compactScreen)
            } else {
                previewTaskFormRouteContent(
                    world,
                    ui,
                    argument,
                    if (compactScreen) {
                        null
                    } else {
                        { BioTaskFormActions(world, ui) }
                    },
                )
            }
        },
        LocalFocusRouteContent provides { argument ->
            if (world.native) {
                liveFocus?.takeIf { ui.param == argument }?.let { focus ->
                    FocusRouteContent(
                        state = focus.display(bioDisplayDate(world.date)),
                        onTask = focus::selectTask,
                        onMinutes = focus::setMinutes,
                        actions =
                            if (actionDockVisible) {
                                null
                            } else {
                                { focus.Actions(liveDataVersion.loading) }
                            },
                    )
                }
            } else {
                previewFocusRouteContent(
                    world,
                    ui,
                    argument,
                    if (actionDockVisible) {
                        null
                    } else {
                        { BioFocusActions(world, ui) }
                    },
                )
            }
        },
        LocalInventoryRouteContent provides {
            if (world.native) requireNotNull(liveInventory) else previewInventoryRouteContent(world, ui)
        },
        LocalShopRouteContent provides { argument ->
            if (world.native) {
                liveShopRouteContent(ui, argument, requireNotNull(liveShop), accessoryCatalog)
            } else {
                previewShopRouteContent(world, ui, argument)
            }
        },
        LocalHomeRouteContent provides {
            if (world.native) {
                val home = requireNotNull(liveHome)
                liveHomeRouteContent(world.date, shortScreen, ui.busy, home.state, home.dispatch, accessoryCatalog)
            } else {
                previewHomeRouteContent(world, ui, shortScreen)
            }
        },
        LocalOnboardingRouteContent provides {
            if (world.native) {
                liveOnboardingRouteContent(
                    ui,
                    gutter.value.toInt(),
                    refreshWorld,
                )
            } else {
                previewOnboardingRouteContent(world, ui, gutter.value.toInt())
            }
        },
        LocalTreeRouteContent provides { argument ->
            if (world.native) {
                val tree = requireNotNull(liveTree).forDestination(argument)
                liveTreeContent(ui, argument, compactScreen, tree, accessoryCatalog) { id ->
                    if (ui.route == "tree" && ui.param == argument) liveHome?.dispatch?.invoke(HomeAction.SelectTree(id))
                }
            } else {
                treeRouteContent(world, ui, argument, compactScreen)
            }
        },
        content = content,
    )
}
