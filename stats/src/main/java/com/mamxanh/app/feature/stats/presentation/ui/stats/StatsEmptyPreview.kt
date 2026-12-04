package com.mamxanh.app.feature.stats.presentation.ui.stats

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.MamXanhPreviewTheme

@Preview(
    name = "Journal · first use",
    widthDp = 360,
    heightDp = 680,
    device = "spec:width=360dp,height=680dp,dpi=160",
)
@Composable
fun StatsZeroHistoryPreview() {
    MamXanhPreviewTheme {
        StatsScreen(
            StatsState(
                com.mamxanh.app.feature.stats.domain.model.StatisticsSummary(
                    coins = 60,
                    total = 0,
                    today = 0,
                    week = 0,
                    streak = 0,
                    treeCount = 0,
                    recentDailyCompletions = List(7) { 0 },
                ),
                false,
            ),
            {},
        )
    }
}
