package com.mamxanh.app.feature.tree.presentation.ui.detail.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.util.Locale

private const val COUNTDOWN_TICK_MS = 1_000L
private const val SECONDS_PER_HOUR = 3_600L
private const val SECONDS_PER_MINUTE = 60L

fun formatEffectCountdown(remainingMillis: Long): String? {
    if (remainingMillis <= 0L) return null
    val totalSeconds = (remainingMillis + COUNTDOWN_TICK_MS - 1L) / COUNTDOWN_TICK_MS
    val hours = totalSeconds / SECONDS_PER_HOUR
    val minutes = (totalSeconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE
    val seconds = totalSeconds % SECONDS_PER_MINUTE
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

@Composable
fun rememberEffectCountdownText(untilMillis: Long): String? {
    var nowMillis by remember(untilMillis) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(untilMillis) {
        if (untilMillis <= 0L) return@LaunchedEffect
        nowMillis = System.currentTimeMillis()
        while (untilMillis > nowMillis) {
            delay(COUNTDOWN_TICK_MS)
            nowMillis = System.currentTimeMillis()
        }
    }
    return formatEffectCountdown(untilMillis - nowMillis)
}
