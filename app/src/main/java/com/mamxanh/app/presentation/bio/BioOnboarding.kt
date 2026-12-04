package com.mamxanh.app.presentation.bio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.mamxanh.app.feature.home.presentation.navigation.OnboardingRouteContent
import com.mamxanh.app.feature.home.presentation.ui.onboarding.OnboardingAction
import com.mamxanh.app.feature.home.presentation.ui.onboarding.OnboardingDisplay
import com.mamxanh.app.feature.home.presentation.ui.onboarding.OnboardingEvent
import com.mamxanh.app.feature.home.presentation.ui.onboarding.OnboardingState
import com.mamxanh.app.feature.home.presentation.ui.onboarding.OnboardingViewModel
import com.mamxanh.app.feature.tasks.presentation.ui.templates.TaskTemplateDisplay
import com.mamxanh.app.feature.tasks.presentation.ui.templates.TemplateRow
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey
import com.mamxanh.shared.model.catalog
import kotlinx.coroutines.CancellationException
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun liveOnboardingRouteContent(
    ui: BioController,
    gutter: Int,
    refreshWorld: suspend () -> Unit,
): OnboardingRouteContent {
    val viewModel = koinViewModel<OnboardingViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val refresh by rememberUpdatedState(refreshWorld)
    LaunchedEffect(viewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is OnboardingEvent.Feedback -> ui.message = event.message
                }
            }
        }
    }
    val completionMessage = state.completionMessage
    LaunchedEffect(viewModel, lifecycle, completionMessage) {
        if (completionMessage == null) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            try {
                refresh()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                android.util.Log.w("BioOnboarding", "Onboarding completed before display refresh failed", failure)
            }
            if (ui.route == "onboard") {
                ui.result(BioResult(true, completionMessage, "home"))
                viewModel.acknowledgeCompletion()
            }
        }
    }
    val seedNames = catalog.associate { it.id to it.name }
    return buildOnboardingRouteContent(state, displayedTemplates(null), gutter, viewModel::dispatch) {
        seedNames[it] ?: seedNames.values.first()
    }
}

internal fun previewOnboardingRouteContent(
    world: BioWorld,
    ui: BioController,
    gutter: Int,
): OnboardingRouteContent {
    val preview = ui.preview
    val selection = preview.onboarding
    val state =
        OnboardingState(
            step = selection.step,
            seed = selection.seed,
            category = selection.category,
            templateIds = selection.selectedTemplates.toList(),
            reminders = preview.onboardingReminders,
        )
    val onAction: (OnboardingAction) -> Unit = { action ->
        when (action) {
            OnboardingAction.Back -> selection.previousStep()
            OnboardingAction.Next -> selection.advance()
            OnboardingAction.Skip -> ui.go("home", root = true)
            is OnboardingAction.Choose ->
                if (action.step == 1) selection.seed = action.id else selection.category = action.id
            is OnboardingAction.Remind -> preview.onboardingReminders = action.enabled
            is OnboardingAction.ToggleTemplate ->
                if (!selection.toggleTemplate(action.id)) {
                    ui.message = AppText.text(TextKey.CopyBanDaChon5ViecBoChonMotViecDeDoi95f1ae)
                } else {
                    Unit
                }
        }
        Unit
    }
    return buildOnboardingRouteContent(state, displayedTemplates(world), gutter, onAction) {
        world.species(it).s("name")
    }
}

private fun buildOnboardingRouteContent(
    state: OnboardingState,
    templates: List<TaskTemplateDisplay>,
    gutter: Int,
    onAction: (OnboardingAction) -> Unit,
    seedName: (String) -> String,
): OnboardingRouteContent {
    val chosen = state.templateIds.toSet()
    val byCategory = templates.sortedBy { it.category != state.category }
    return OnboardingRouteContent(
        state =
            OnboardingDisplay(
                step = state.step,
                seed = state.seed,
                category = state.category,
                selectedCount = chosen.size,
                selectedTitles = templates.filter { it.id in chosen }.map { it.title },
                seedNames = (listOf("succulent", "monstera", "snake") + state.seed).associateWith(seedName),
                templateCount = byCategory.size,
                remind = state.reminders,
            ),
        gutter = gutter,
        onAction = onAction,
        templateRow = { index ->
            val template = byCategory[index]
            TemplateRow(template, template.id in chosen, onboarding = true) {
                onAction(OnboardingAction.ToggleTemplate(template.id))
            }
        },
    )
}
