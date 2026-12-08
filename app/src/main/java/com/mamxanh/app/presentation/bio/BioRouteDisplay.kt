package com.mamxanh.app.presentation.bio

import android.provider.Settings
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.*
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.mamxanh.app.core.components.design.*
import com.mamxanh.app.core.presentation.navigation.HabiTreeRouteRegistry

private const val ROUTE_ENTER_DURATION_MS = 220
private const val ROUTE_EXIT_DURATION_MS = 160
private const val ROUTE_POP_DURATION_MS = 200

@Composable
internal fun BioRouteDisplay(
    world: BioWorld,
    ui: BioController,
    routes: HabiTreeRouteRegistry,
    holders: SaveableStateHolder,
    gutter: Dp,
    topInset: Dp,
    modifier: Modifier = Modifier,
    focusSetupGap: Dp? = null,
) {
    val backStack by remember(ui, routes) { derivedStateOf { ui.backStack.map(routes::keyFor) } }
    val context = LocalContext.current
    val reducedMotion =
        remember(context) {
            runCatching {
                Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
            }.getOrDefault(false)
        }
    val animateTransitions = world.native && !reducedMotion
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = ui::back,
        transitionSpec = {
            if (animateTransitions) {
                (
                    fadeIn(tween(ROUTE_ENTER_DURATION_MS, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(tween(ROUTE_ENTER_DURATION_MS, easing = FastOutSlowInEasing)) { it / 12 }
                ) togetherWith fadeOut(tween(ROUTE_EXIT_DURATION_MS, easing = FastOutSlowInEasing))
            } else {
                EnterTransition.None togetherWith ExitTransition.None
            }
        },
        popTransitionSpec = {
            if (animateTransitions) {
                (
                    fadeIn(tween(ROUTE_POP_DURATION_MS, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(tween(ROUTE_POP_DURATION_MS, easing = FastOutSlowInEasing)) { -it / 14 }
                ) togetherWith (
                    fadeOut(tween(ROUTE_EXIT_DURATION_MS, easing = FastOutSlowInEasing)) +
                        slideOutHorizontally(tween(ROUTE_EXIT_DURATION_MS, easing = FastOutSlowInEasing)) { it / 10 }
                )
            } else {
                EnterTransition.None togetherWith ExitTransition.None
            }
        },
        predictivePopTransitionSpec = {
            if (animateTransitions) {
                (
                    fadeIn(tween(ROUTE_POP_DURATION_MS, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(tween(ROUTE_POP_DURATION_MS, easing = FastOutSlowInEasing)) { -it / 14 }
                ) togetherWith (
                    fadeOut(tween(ROUTE_EXIT_DURATION_MS, easing = FastOutSlowInEasing)) +
                        slideOutHorizontally(tween(ROUTE_EXIT_DURATION_MS, easing = FastOutSlowInEasing)) { it / 10 }
                )
            } else {
                EnterTransition.None togetherWith ExitTransition.None
            }
        },
        entryProvider = { destination ->
            NavEntry(destination) {
                holders.SaveableStateProvider(destination.routeId + ":" + destination.argument) {
                    Column(Modifier.fillMaxSize()) {
                        val registeredContent = routes.contentFor(destination)
                        if (destination.routeId == BioRoute.ONBOARD.id) {
                            registeredContent?.invoke(this)
                        } else {
                            Column(
                                Modifier
                                    .fillMaxSize()
                                    .verticalScroll(
                                        rememberScrollState(
                                            if (!world.native && ui.preview.scrollBottom) {
                                                Int.MAX_VALUE
                                            } else {
                                                0
                                            },
                                        ),
                                    ).padding(
                                        start = gutter,
                                        end = gutter,
                                        top = topInset,
                                        bottom = BioShellTokens.ContentBottomInset,
                                    ),
                                verticalArrangement =
                                    Arrangement.spacedBy(
                                        if (destination.routeId == "focus") {
                                            focusSetupGap ?: BioShellTokens.ContentSectionGap
                                        } else {
                                            BioShellTokens.ContentSectionGap
                                        },
                                    ),
                            ) {
                                if (world.loading) {
                                    LinearProgressIndicator(
                                        Modifier.fillMaxWidth(),
                                        color = bp.deep,
                                        trackColor = bp.soft,
                                    )
                                }
                                if (registeredContent != null) {
                                    registeredContent(this)
                                } else if (destination.routeId == BioRoute.MORE.id) {
                                    BioMore(ui)
                                }
                            }
                        }
                    }
                }
            }
        },
    )
}
