package com.mamxanh.app.feature.home.presentation.ui.home

import androidx.lifecycle.viewModelScope
import com.mamxanh.app.core.presentation.BaseViewModel
import com.mamxanh.app.feature.home.domain.usecase.HomeDashboardRepository
import com.mamxanh.app.feature.home.domain.usecase.HomeTreeSelection
import com.mamxanh.app.feature.home.domain.usecase.LoadHomeDashboard
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class HomeViewModel(
    private val repository: HomeDashboardRepository,
    private val treeSelection: HomeTreeSelection,
) : BaseViewModel<HomeState, HomeEvent, HomeAction>(
        initialState = HomeState(),
    ) {
    private var dismissedRewardDate = ""
    private var refreshJob: Job? = null
    private val selectionLock = Mutex()
    val uiState get() = state
    val effects get() = events

    init {
        dispatch(HomeAction.Refresh)
    }

    override fun handleAction(action: HomeAction) {
        val intent = action
        when (intent) {
            is HomeAction.Shortcut -> viewModelScope.launch { emitEvent(HomeEvent.Shortcut(intent.action)) }
            HomeAction.ClaimReward -> {
                if (state.value.dashboard.canClaimReward) viewModelScope.launch { emitEvent(HomeEvent.ClaimReward) }
            }
            HomeAction.ChooseTree -> {
                if (state.value.selectingTree) return
                mutableState.value = state.value.copy(treePickerError = "")
                viewModelScope.launch { emitEvent(HomeEvent.ChooseTree) }
            }
            is HomeAction.SelectTree -> selectTree(intent)
            is HomeAction.OpenTask -> viewModelScope.launch { emitEvent(HomeEvent.OpenTask(intent.id, intent.startTimer)) }
            is HomeAction.CompleteTask -> viewModelScope.launch { emitEvent(HomeEvent.CompleteTask(intent.id)) }
            is HomeAction.DecorateTree -> viewModelScope.launch { emitEvent(HomeEvent.DecorateTree(intent.id)) }
            HomeAction.DismissDailyClear -> {
                dismissedRewardDate = mutableState.value.dashboard.dailyRewardDate
                mutableState.value = mutableState.value.copy(isDailyClearVisible = false)
            }
            HomeAction.Refresh -> refresh()
            is HomeAction.OpenTree -> viewModelScope.launch { emitEvent(HomeEvent.OpenTree(intent.id)) }
            HomeAction.OpenTasks -> viewModelScope.launch { emitEvent(HomeEvent.OpenTasks) }
            HomeAction.OpenGarden -> viewModelScope.launch { emitEvent(HomeEvent.OpenGarden) }
            HomeAction.OpenShop -> viewModelScope.launch { emitEvent(HomeEvent.OpenShop) }
            is HomeAction.WaterTree -> viewModelScope.launch { emitEvent(HomeEvent.WaterTree(intent.id)) }
            is HomeAction.FertilizeTree -> viewModelScope.launch { emitEvent(HomeEvent.FertilizeTree(intent.id)) }
        }
    }

    private fun selectTree(action: HomeAction.SelectTree) {
        if (state.value.selectingTree) return
        mutableState.value = state.value.copy(selectingTree = true, treePickerError = "")
        viewModelScope.launch {
            try {
                selectionLock.withLock {
                    treeSelection.save(action.id)
                    mutableState.value = state.value.copy(selectedTreeId = action.id)
                    emitEvent(HomeEvent.TreeSelected(action.id, action.fromPicker))
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                val message = AppText.text(TextKey.CopyChuaTheCapNhatVuiLongThuLai42c8ac)
                if (action.fromPicker) {
                    mutableState.value = state.value.copy(treePickerError = message)
                } else {
                    emitEvent(HomeEvent.Feedback(message))
                }
            } finally {
                mutableState.value = state.value.copy(selectingTree = false)
            }
        }
    }

    private fun refresh() {
        refreshJob?.cancel()
        refreshJob =
            viewModelScope.launch {
                try {
                    val dashboard = withContext(Dispatchers.IO) { LoadHomeDashboard(repository)() }
                    selectionLock.withLock {
                        val selectedId = treeSelection.resolve(treeSelection.savedId(), dashboard.trees.map { it.id.toString() })
                        mutableState.value =
                            state.value.copy(
                                dashboard = dashboard,
                                selectedTreeId = selectedId,
                                isLoading = false,
                                isDailyClearVisible =
                                    dashboard.dailyRewardDate.isNotBlank() && dashboard.dailyRewardDate != dismissedRewardDate,
                            )
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    mutableState.value = state.value.copy(isLoading = false)
                    emitEvent(HomeEvent.Feedback(AppText.text(TextKey.CopyChuaTheCapNhatVuiLongThuLai42c8ac)))
                }
            }
    }
}
