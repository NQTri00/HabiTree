package com.mamxanh.app.presentation.bio

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mamxanh.app.core.components.design.*
import com.mamxanh.app.core.presentation.navigation.HabiTreeRouteRegistry
import com.mamxanh.app.di.previewRouteRegistry
import com.mamxanh.app.feature.catalog.presentation.navigation.LocalEncyclopediaRouteContent
import com.mamxanh.app.feature.catalog.presentation.navigation.LocalSpeciesRouteContent
import com.mamxanh.app.feature.garden.presentation.navigation.LocalGardenRouteContent
import com.mamxanh.app.feature.home.presentation.navigation.LocalHomeRouteContent
import com.mamxanh.app.feature.home.presentation.navigation.LocalOnboardingRouteContent
import com.mamxanh.app.feature.home.presentation.ui.home.HomeAction
import com.mamxanh.app.feature.home.presentation.ui.home.HomeState
import com.mamxanh.app.feature.home.presentation.ui.home.HomeViewModel
import com.mamxanh.app.feature.inventory.presentation.navigation.LocalInventoryRouteContent
import com.mamxanh.app.feature.settings.presentation.navigation.BackupRouteContent
import com.mamxanh.app.feature.settings.presentation.navigation.LocalBackupRouteContent
import com.mamxanh.app.feature.settings.presentation.navigation.LocalSettingsRouteContent
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupAction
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
import com.mamxanh.app.feature.tree.presentation.navigation.LocalTreeRouteContent
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey

@Composable internal fun BioApplication(
    world: BioWorld,
    ui: BioController =
        remember {
            BioController()
        },
    modifier: Modifier = Modifier,
    routes: HabiTreeRouteRegistry = previewRouteRegistry,
    refreshWorld: suspend () -> Unit = {},
    home: HomeViewModel? = null,
    homeState: HomeState? = null,
) {
    ui.world = world
    val liveDataVersion = world.liveDataVersion
    val livePlanting = if (world.native) bindLivePlanting(liveDataVersion, ui) else null
    if (home != null) BindLiveHome(ui, home)
    val accessoryCatalog =
        if (world.native && ui.route in setOf("home", "shop", "inventory", "tree")) {
            bindLiveAccessoryCatalog(liveDataVersion, ui.modal)
        } else {
            null
        }
    val liveCatalog = if (world.native) bindLiveCatalog(liveDataVersion, ui) else null
    val liveShop = if (world.native) bindLiveShop(liveDataVersion, ui) else null
    val liveForm = if (world.native && ui.route == "task-new") bindLiveTaskForm(ui) else null
    val liveTemplates = if (world.native && ui.route == "templates") bindLiveTemplates(ui) else null
    val liveFocus = if (world.native && ui.route == "focus") bindLiveFocus(ui) else null
    val holders = rememberSaveableStateHolder()
    val primary = ui.route in listOf("home", "tasks", "garden", "shop", "stats")
    val inspection = LocalInspectionMode.current
    LaunchedEffect(ui.message) {
        if (ui.message.isNotBlank()) {
            kotlinx.coroutines.delay(BioShellTokens.FEEDBACK_DURATION_MILLIS)
            ui.message = ""
        }
    }
    val themeSpecies = homeState?.selectedTreeSpecies ?: world.treeSpecies(ui.selectedHomeTreeId).orEmpty()
    BioTheme(themeSpecies) {
        BoxWithConstraints(modifier.fillMaxSize().background(bp.bg)) {
            val gutter =
                when {
                    maxWidth < BioShellTokens.NarrowWidth -> BioShellTokens.NarrowGutter
                    maxWidth >= BioShellTokens.WideWidth -> BioShellTokens.WideGutter
                    else -> BioShellTokens.StandardGutter
                }
            val compactScreen = maxHeight < BioShellTokens.CompactHeight
            val shortScreen = maxHeight < BioShellTokens.ShortHeight
            val inlineLandscapeFocus =
                compactScreen &&
                    maxWidth >= BioShellTokens.FocusSideBySideWidth &&
                    ui.route == "focus" &&
                    !(
                        liveFocus?.hasSession ?: world.state
                            .o("focus")
                            .s("id")
                            .isNotBlank()
                    )
            val topInset =
                when {
                    inlineLandscapeFocus -> BioShellTokens.CompactFocusTopInset
                    compactScreen -> BioShellTokens.CompactTopInset
                    maxWidth < BioShellTokens.NarrowWidth -> BioShellTokens.NarrowTopInset
                    else -> BioShellTokens.StandardTopInset
                }
            val compactActions = compactScreen && ui.route in listOf("task-new", "templates", "focus")
            val actionDockVisible = compactActions && !inlineLandscapeFocus
            val navigationVisible = ui.route !in listOf("onboard", "data") && !compactActions
            CompositionLocalProvider(
                LocalBioExpanded provides (!world.native && ui.preview.expanded),
                LocalStatisticsRouteContent provides {
                    if (world.native) liveStatisticsRouteContent(liveDataVersion, ui) else statisticsRouteContent(world, ui)
                },
                LocalWeeklyReviewRouteContent provides {
                    if (world.native) {
                        liveWeeklyReviewRouteContent(world.date, bindLiveJournal(ui, liveDataVersion, loadTimeline = false))
                    } else {
                        previewWeeklyReviewRouteContent(world, ui)
                    }
                },
                LocalAchievementsRouteContent provides {
                    if (world.native) liveAchievements(liveDataVersion, ui) else previewAchievements()
                },
                LocalTimelineRouteContent provides {
                    if (world.native) {
                        liveTimelineRouteContent(bindLiveJournal(ui, liveDataVersion, loadTimeline = true))
                    } else {
                        previewTimelineRouteContent(world, ui)
                    }
                },
                LocalGardenRouteContent provides {
                    if (world.native) liveGardenRouteContent(liveDataVersion, ui) else gardenRouteContent(world, ui)
                },
                LocalEncyclopediaRouteContent provides {
                    if (liveCatalog == null) previewEncyclopediaRouteContent(world, ui) else liveEncyclopediaRouteContent(liveCatalog)
                },
                LocalSpeciesRouteContent provides { argument ->
                    if (liveCatalog ==
                        null
                    ) {
                        previewSpeciesRouteContent(world, ui, argument)
                    } else {
                        liveSpeciesRouteContent(argument, liveCatalog)
                    }
                },
                LocalSettingsRouteContent provides {
                    if (world.native) liveSettingsRouteContent(ui) else settingsRouteContent(world, ui)
                },
                LocalBackupRouteContent provides {
                    if (world.native) {
                        val model = backupViewModel()
                        val backup by model.state.collectAsStateWithLifecycle()
                        BackupRouteContent(backup.display) { model.dispatch(BackupAction.Screen(it)) }
                    } else {
                        previewBackupRouteContent(world, ui)
                    }
                },
                LocalRestRouteContent provides {
                    if (world.native) {
                        liveRestRouteContent(world.date, bindLiveRest(liveDataVersion, ui))
                    } else {
                        previewRestRouteContent(world, ui)
                    }
                },
                LocalInsightsRouteContent provides { argument ->
                    if (world.native) {
                        liveInsightsRouteContent(world.date, argument, bindLiveInsights(liveDataVersion, ui, argument))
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
                    if (world.native) liveTaskListRouteContent(ui) else taskListRouteContent(world, ui)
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
                    if (world.native) {
                        liveInventoryRouteContent(liveDataVersion, ui, accessoryCatalog)
                    } else {
                        previewInventoryRouteContent(world, ui)
                    }
                },
                LocalShopRouteContent provides { argument ->
                    if (liveShop ==
                        null
                    ) {
                        previewShopRouteContent(world, ui, argument)
                    } else {
                        liveShopRouteContent(ui, argument, liveShop, accessoryCatalog)
                    }
                },
                LocalHomeRouteContent provides {
                    if (home == null || homeState == null) {
                        previewHomeRouteContent(world, ui, shortScreen)
                    } else {
                        liveHomeRouteContent(world.date, shortScreen, ui.busy, homeState, home::dispatch, accessoryCatalog)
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
                        liveTreeRouteContent(liveDataVersion, ui, argument, compactScreen, accessoryCatalog) { id ->
                            home?.dispatch(HomeAction.SelectTree(id))
                        }
                    } else {
                        treeRouteContent(world, ui, argument, compactScreen)
                    }
                },
            ) {
                Column(Modifier.fillMaxSize()) {
                    val title =
                        if (ui.route ==
                            "task-new"
                        ) {
                            if (ui.param.isBlank()) {
                                AppText.text(TextKey.CopyThemViecC371c2)
                            } else {
                                AppText.text(TextKey.CopySuaViec55ba70)
                            }
                        } else {
                            bioRoutes[ui.route]
                                ?: AppText.text(TextKey.CopyMamXanh7d3324)
                        }
                    BioHeader(title, world.coins, primary, { ui.back() }, { ui.go("more") }, showWallet = ui.route != "onboard")
                    if (ui.busy)LinearProgressIndicator(Modifier.fillMaxWidth(), color = bp.deep, trackColor = bp.soft)
                    BioRouteDisplay(
                        world,
                        ui,
                        routes,
                        holders,
                        gutter,
                        topInset,
                        Modifier.weight(1f).fillMaxWidth(),
                        focusSetupGap = if (inlineLandscapeFocus) BioShellTokens.CompactFocusSectionGap else null,
                    )
                    if (actionDockVisible) {
                        BioActionDock {
                            when (ui.route) {
                                "task-new" -> if (liveForm == null) BioTaskFormActions(world, ui) else liveForm.Actions()
                                "templates" -> if (liveTemplates == null) BioTemplateActions(ui) else liveTemplates.Actions()
                                "focus" -> if (liveFocus == null) BioFocusActions(world, ui) else liveFocus.Actions(liveDataVersion.loading)
                                else -> Unit
                            }
                        }
                    }
                    if (navigationVisible) {
                        BioNav(ui.route) {
                            if (it == "shop") {
                                ui.resetShopContext()
                            }
                            ui.go(it, root = true)
                        }
                    }
                }
                if (ui.message.isNotBlank() && ui.modal.isBlank()) {
                    val bottom =
                        if (actionDockVisible ||
                            navigationVisible
                        ) {
                            BioShellTokens.FeedbackAboveDockInset
                        } else {
                            BioShellTokens.FeedbackBottomInset
                        }
                    BioToast(
                        ui.message,
                        { ui.message = "" },
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(start = BioShellTokens.FeedbackSideInset, end = BioShellTokens.FeedbackSideInset, bottom = bottom),
                    )
                }
                if (ui.modal.isNotBlank()) {
                    CompositionLocalProvider(LocalBioButtonSize provides AppTypography.SIZE_13) {
                        BioModal(world, ui, livePlanting, liveShop, home, activeFocus = liveFocus)
                    }
                }
            }
        }
    }
    if (!inspection)BackHandler(enabled = ui.modal.isNotBlank() || ui.route != "home") { ui.back() }
}

@Preview(name = "Application shell", widthDp = 375, heightDp = 812)
@Preview(name = "Application shell landscape", widthDp = 844, heightDp = 390)
@Composable
private fun BioApplicationShellPreview() {
    BioReferenceSurface("home")
}
