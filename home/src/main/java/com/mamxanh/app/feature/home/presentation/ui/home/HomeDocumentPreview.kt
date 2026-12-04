package com.mamxanh.app.feature.home.presentation.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.MamXanhPreviewTheme
import com.mamxanh.app.feature.home.domain.model.HomeTaskSummary
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey

@Preview(name = "Web design comparison", widthDp = 414, heightDp = 1200, device = "spec:width=414dp,height=1200dp,dpi=160")
@Composable
fun HomeWebDesignPreview() {
    MamXanhPreviewTheme {
        val base = previewHomeState()
        HomeScreen(
            base.copy(
                dashboard =
                    base.dashboard.copy(
                        coins = 620,
                        completedTasks = 1,
                        seedCount = 2,
                        nextGoal = AppText.text(TextKey.CopyChonHatChoGocVuon3c30f3),
                        trees =
                            base.dashboard.trees.map {
                                it.copy(
                                    status =
                                        it.status.copy(
                                            percentage = 46,
                                            stageProgress = .46f,
                                            stageIndex = 3,
                                            stageCount = 9,
                                            stageLabel = AppText.text(TextKey.CopyGiaiDoan01C0a0f8, 4, 9),
                                        ),
                                )
                            },
                        nextTasks =
                            listOf(
                                HomeTaskSummary(
                                    1,
                                    AppText.text(TextKey.CopyDoc10TrangSachA3c873),
                                    AppText.canonical(TextKey.CopyHocTapA51516),
                                    8,
                                ),
                            ),
                        earnedToday = 24,
                        streak = 5,
                    ),
            ),
            {},
            3,
        )
    }
}
