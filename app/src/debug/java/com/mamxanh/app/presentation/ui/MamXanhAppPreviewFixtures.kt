package com.mamxanh.app.presentation.ui

import androidx.compose.runtime.*
import com.mamxanh.app.core.components.MamXanhPreviewTheme
import com.mamxanh.app.feature.garden.presentation.ui.garden.GardenIntent
import com.mamxanh.app.feature.garden.presentation.ui.garden.GardenState
import com.mamxanh.app.feature.home.domain.model.HomeDashboard
import com.mamxanh.app.feature.home.domain.model.HomeTree
import com.mamxanh.app.feature.home.presentation.ui.home.HomeAction
import com.mamxanh.app.feature.home.presentation.ui.home.HomeState
import com.mamxanh.app.feature.shop.domain.model.ShopWallet
import com.mamxanh.app.feature.shop.presentation.ui.shop.ShopState
import com.mamxanh.app.feature.stats.presentation.ui.stats.StatsState
import com.mamxanh.app.feature.tasks.presentation.ui.list.TasksState
import com.mamxanh.app.feature.tree.presentation.ui.detail.TreeAction
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey

@Composable
internal fun MamXanhAppHomePreviewContent() {
    var route by remember { mutableStateOf(AppUiState()) }

    fun navigate(intent: AppIntent) {
        route =
            when (intent) {
                is AppIntent.Navigate ->
                    if (intent.destination == route.destination && route.selectedTreeId == null) {
                        route
                    } else {
                        route.copy(
                            destination = intent.destination,
                            selectedTreeId = null,
                            backStack =
                                if (intent.destination ==
                                    route.destination
                                ) {
                                    route.backStack
                                } else {
                                    route.backStack + route.destination
                                },
                        )
                    }
                is AppIntent.OpenTree -> route.copy(selectedTreeId = intent.id)
                AppIntent.Back ->
                    if (route.selectedTreeId != null) {
                        route.copy(selectedTreeId = null)
                    } else if (route.backStack.isNotEmpty()) {
                        route.copy(
                            destination = route.backStack.last(),
                            backStack = route.backStack.dropLast(1),
                        )
                    } else {
                        route
                    }
                is AppIntent.ShowMessage -> route.copy(message = intent.message)
                AppIntent.DismissMessage -> route.copy(message = "")
                is AppIntent.OpenInventory -> route.copy(inventoryOpen = true, inventoryPlotId = intent.plotId)
                is AppIntent.SelectInventorySeed ->
                    route.copy(
                        inventoryOpen = false,
                        destination = AppDestination.GARDEN,
                        plantingSeedId = intent.seedId,
                    )
                AppIntent.DismissPlanting -> route.copy(plantingSeedId = null, inventoryPlotId = null)
            }
    }
    MamXanhPreviewTheme {
        MamXanhAppContent(
            state = route,
            dashboard =
                HomeState(
                    HomeDashboard(
                        listOf(HomeTree(1L, "cherry", AppText.text(TextKey.CopyDaoHongXuanC2fd99), 68, "FLOWERS", false)),
                        2,
                        4,
                        coins = 120,
                        equippedCan = "can_basic",
                    ),
                    false,
                ),
            tasks = TasksState(isLoading = false),
            garden =
                GardenState(
                    com.mamxanh.app.feature.garden.domain.model.Garden(
                        trees =
                            listOf(
                                com.mamxanh.app.feature.garden.domain.model.Tree(
                                    1L,
                                    "cherry",
                                    AppText.text(TextKey.CopyDaoHongXuanC2fd99),
                                    68,
                                    "2026-11-01",
                                    "FLOWERS",
                                ),
                            ),
                    ),
                    false,
                ),
            shop = ShopState(ShopWallet(120, mapOf("fertilizer" to 2)), false),
            stats = StatsState(isLoading = false),
            onAppIntent = ::navigate,
            onHomeIntent = {
                when (it) {
                    is HomeAction.OpenTree -> navigate(AppIntent.OpenTree(it.id))
                    HomeAction.OpenTasks -> navigate(AppIntent.Navigate(AppDestination.TASKS))
                    HomeAction.OpenGarden -> navigate(AppIntent.Navigate(AppDestination.GARDEN))
                    HomeAction.OpenShop -> navigate(AppIntent.Navigate(AppDestination.SHOP))
                    else -> Unit
                }
            },
            onGardenIntent = {
                when (it) {
                    is GardenIntent.OpenTree -> navigate(AppIntent.OpenTree(it.id))
                    GardenIntent.OpenShop -> navigate(AppIntent.Navigate(AppDestination.SHOP))
                    else -> Unit
                }
            },
            onTreeIntent = { if (it == TreeAction.Back) navigate(AppIntent.Back) },
        )
    }
}
