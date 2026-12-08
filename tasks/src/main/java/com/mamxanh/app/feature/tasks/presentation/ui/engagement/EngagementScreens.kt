package com.mamxanh.app.feature.tasks.presentation.ui.engagement

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.*
import com.mamxanh.app.core.components.components.*
import com.mamxanh.app.core.components.design.AppColors
import com.mamxanh.app.core.components.design.AppDimensions
import com.mamxanh.app.core.components.design.AppTypography
import com.mamxanh.app.feature.tasks.presentation.ui.form.message
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey
import com.mamxanh.shared.model.*

@Composable
fun EngagementScreen(
    state: EngagementUiState,
    onOpen: (String, Long) -> Unit,
    onAct: (EngagementAction) -> Unit,
    onAdjust: (Task) -> Unit,
    onPermission: () -> Unit,
    onEntity: (MemoryEvent) -> Unit,
    onDismissMessage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MintBackdrop(modifier.fillMaxSize()) {
        ProvideTextStyle(MaterialTheme.typography.bodySmall.copy(fontSize = AppTypography.Sp15, lineHeight = AppTypography.Sp21)) {
            if (state.route == "ONBOARD") {
                OnboardingScreen(state, onAct)
            } else {
                Column(Modifier.fillMaxSize()) {
                    EngagementHeader(state.route) { onOpen("", 0) }
                    val scroll = key(state.route, state.selectedTask) { rememberScrollState() }
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .mintScrollEdges(scroll.canScrollBackward, scroll.canScrollForward)
                            .verticalScroll(scroll)
                            .padding(horizontal = AppDimensions.Dp24, vertical = AppDimensions.Dp12),
                        verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp16),
                    ) {
                        when (state.route) {
                            "FOCUS" -> FocusContent(state, onAct, onOpen)
                            "TEMPLATES" -> TemplateContent(state, onAct)
                            "REVIEW" -> {
                                ReviewContent(state, onAct)
                                GardenNavigationCard(AppText.text(TextKey.CopyLichNghiBaoVe8eda57), {
                                    onOpen("REST", 0)
                                }, AppText.text(TextKey.Copy0VeBaoVe8bf912, state.snapshot.protectionTickets))
                            }
                            "REST" -> RestContent(state, onAct)
                            "ACHIEVEMENTS" -> {
                                GardenScreenIntro(
                                    AppText.text(TextKey.CopyTungDauMocNhoA0b175),
                                    subtitle = AppText.text(TextKey.CopyGhiNhanHanhTrinhKhongThuongXu061899),
                                )
                                state.snapshot.achievements.forEach { badge ->
                                    GardenBotanicalFrame(
                                        Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(AppDimensions.Dp16),
                                        cornerSize = AppDimensions.Dp20,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp14),
                                        ) {
                                            Box(
                                                Modifier.size(AppDimensions.Dp44).background(
                                                    if (badge.unlockedAt >
                                                        0
                                                    ) {
                                                        Gold
                                                    } else {
                                                        AppColors.SwatchFFEEEEEE
                                                    },
                                                    androidx.compose.foundation.shape.CircleShape,
                                                ),
                                                contentAlignment = Alignment.Center,
                                            ) { GardenArtwork(GardenArt.RIBBON, Modifier.size(AppDimensions.Dp24)) }
                                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp6)) {
                                                Text(
                                                    badge.title,
                                                    color = Deep,
                                                    fontSize = AppTypography.Sp14,
                                                    lineHeight = AppTypography.Sp20,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                                Text(
                                                    badge.criterion,
                                                    color = Muted,
                                                    fontSize = AppTypography.Sp11,
                                                    lineHeight = AppTypography.Sp16,
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp8),
                                                ) {
                                                    MintProgress(badge.progress.toFloat() / badge.target, Modifier.weight(1f))
                                                    Text(
                                                        "${badge.progress.coerceAtMost(badge.target)}/${badge.target}" +
                                                            if (badge.unlockedAt >
                                                                0
                                                            ) {
                                                                AppText.text(TextKey.CopyDaGhiNhanEbd27e)
                                                            } else {
                                                                ""
                                                            },
                                                        color = Green,
                                                        fontSize = AppTypography.Sp10,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            "TIMELINE" -> {
                                GardenScreenIntro(AppText.text(TextKey.CopyDieuMinhMuonNho665bc8))
                                if (state.snapshot.memories.isEmpty()) {
                                    Text(
                                        AppText.text(TextKey.CopyKyNiemSeXuatHienTuNhungViecBanThucSuDaLaDf826a),
                                        color = Muted,
                                        fontSize = AppTypography.Sp12,
                                    )
                                }
                                state.snapshot.memories.forEach { event ->
                                    var note by rememberSaveable(event.id, event.note) { mutableStateOf(event.note) }
                                    Row(
                                        Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                                        horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp14),
                                    ) {
                                        Column(
                                            Modifier.width(AppDimensions.Dp10).fillMaxHeight().padding(top = AppDimensions.Dp4),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Box(
                                                Modifier
                                                    .size(
                                                        AppDimensions.Dp8,
                                                    ).background(Green, androidx.compose.foundation.shape.CircleShape),
                                            )
                                            Spacer(Modifier.height(AppDimensions.Dp5))
                                            Box(Modifier.width(AppDimensions.Dp1).weight(1f).background(AppColors.SwatchFFD8DFD0))
                                        }
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp10)) {
                                            if (event.at >
                                                0
                                            ) {
                                                Text(
                                                    java.text
                                                        .SimpleDateFormat(
                                                            "dd/MM · HH:mm",
                                                            java.util.Locale.getDefault(),
                                                        ).format(java.util.Date(event.at)),
                                                    color = Muted,
                                                    fontSize = AppTypography.Sp11,
                                                )
                                            }
                                            Text(
                                                event.title,
                                                color = Deep,
                                                fontSize = AppTypography.Sp14,
                                                lineHeight = AppTypography.Sp20,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            if (event.entity >
                                                0
                                            ) {
                                                TextButton(
                                                    onClick = { onEntity(event) },
                                                ) { Text(AppText.text(TextKey.CopyXemLienQuan127914), fontSize = AppTypography.Sp13) }
                                            }
                                            OutlinedTextField(
                                                note,
                                                { note = it.take(1000) },
                                                Modifier.fillMaxWidth().semantics {
                                                    contentDescription =
                                                        AppText.text(TextKey.CopyGhiChu0E5b4bc, event.title)
                                                },
                                                placeholder = {
                                                    Text(
                                                        AppText.text(TextKey.CopyMotDieuMuonNho200cc4),
                                                        fontSize = AppTypography.Sp12,
                                                    )
                                                },
                                                minLines = 3,
                                                maxLines = 6,
                                                shape =
                                                    androidx.compose.foundation.shape
                                                        .RoundedCornerShape(AppDimensions.Dp14),
                                                textStyle = MaterialTheme.typography.bodySmall,
                                                colors =
                                                    OutlinedTextFieldDefaults.colors(
                                                        unfocusedContainerColor = AppColors.White,
                                                        focusedContainerColor = AppColors.White,
                                                    ),
                                            )
                                            TextButton(onClick = {
                                                onAct(EngagementAction.MemoryNote(event.id, note))
                                            }, enabled = !state.busy) {
                                                Text(
                                                    AppText.text(TextKey.CopyLuuGhiChuE3d8bd),
                                                    fontSize = AppTypography.Sp13,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            "SETTINGS" ->
                                SettingsContent(
                                    state,
                                    onAct,
                                    onPermission,
                                    onData = { onOpen("DATA", 0) },
                                    onTaskReminders = { onOpen("INSIGHTS", 0) },
                                )
                            "INSIGHTS" -> InsightsContent(state, onAct, onAdjust, onOpen)
                            else -> {
                                GardenScreenIntro(
                                    AppText.text(TextKey.CopyChamMotChutMoiNgayE8732c),
                                    subtitle = AppText.text(TextKey.CopyMotNhipSongVuaSucTheoCachCuaBan0f4521),
                                )
                                listOf(
                                    "FOCUS" to AppText.text(TextKey.CopyTapTrung964002),
                                    "TEMPLATES" to AppText.text(TextKey.CopyThemTuViecMau4e3260),
                                    "REVIEW" to AppText.text(TextKey.CopyNhinLaiTuanFf3f0c),
                                    "ACHIEVEMENTS" to AppText.text(TextKey.CopyDauMocDffd66),
                                    "TIMELINE" to AppText.text(TextKey.CopyKyNiemE3e113),
                                    "INSIGHTS" to AppText.text(TextKey.CopyNhipTungThoiQuen8481ee),
                                    "SETTINGS" to AppText.text(TextKey.CopyTuyChonNhacViecA44d85),
                                ).forEach { (route, title) ->
                                    GardenNavigationCard(
                                        title,
                                        { onOpen(route, 0) },
                                        art =
                                            when (route) {
                                                "FOCUS" -> GardenArt.LANTERN
                                                "REVIEW" -> GardenArt.CALENDAR
                                                "TIMELINE" -> GardenArt.JOURNAL
                                                "TEMPLATES" -> GardenArt.CHECKLIST
                                                "ACHIEVEMENTS" -> GardenArt.RIBBON
                                                else -> GardenArt.CATEGORY
                                            },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (state.message.isNotBlank())MintFeedback(state.message, onDismissMessage)
        }
    }
}

@Preview(name = "Focus engagement", widthDp = 375, heightDp = 812)
@Preview(name = "Focus engagement at large text", widthDp = 320, heightDp = 812, fontScale = 1.5f)
@Composable
private fun EngagementScreenPreview() {
    MamXanhPreviewTheme {
        EngagementScreen(
            state = EngagementUiState(route = "FOCUS", loading = false),
            onOpen = { _, _ -> },
            onAct = {},
            onAdjust = {},
            onPermission = {},
            onEntity = {},
            onDismissMessage = {},
        )
    }
}

@Preview(widthDp = 414, heightDp = 1000, device = "spec:width=414dp,height=1000dp,dpi=160")
@Composable
fun FocusWebDesignPreview() {
    MamXanhPreviewTheme {
        MintBackdrop {
            Column(Modifier.padding(AppDimensions.Dp24), verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp18)) {
                FocusContent(
                    EngagementUiState(
                        loading = false,
                        snapshot =
                            EngagementSnapshot(
                                focus =
                                    listOf(
                                        FocusSession(
                                            "preview",
                                            0,
                                            AppText.text(TextKey.CopyMotKhoangChoRiengMinhCcf66e),
                                            "2026-11-16",
                                            1500,
                                            750,
                                            "PAUSED",
                                        ),
                                    ),
                            ),
                    ),
                    {},
                    { _, _ -> },
                )
            }
        }
    }
}

@Preview(widthDp = 414, heightDp = 1100, device = "spec:width=414dp,height=1100dp,dpi=160")
@Composable
fun FocusIdleWebDesignPreview() {
    MamXanhPreviewTheme {
        MintBackdrop {
            Column(Modifier.padding(AppDimensions.Dp24), verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp18)) {
                FocusContent(EngagementUiState(loading = false), {}, { _, _ -> })
            }
        }
    }
}

private fun webEngagementState(route: String) =
    EngagementUiState(
        loading = false,
        route = route,
        tasks =
            listOf(
                Task(
                    1,
                    AppText.text(TextKey.CopyDoc10TrangSachA3c873),
                    "HABIT",
                    AppText.canonical(TextKey.CopyHocTapA51516),
                    8,
                    "EVERY_DAY",
                    "",
                    "",
                    4,
                    "",
                ),
            ),
        snapshot =
            EngagementSnapshot(
                insights =
                    listOf(
                        TaskInsight(
                            1,
                            AppText.text(TextKey.CopyDoc10TrangSachA3c873),
                            (1..7).map {
                                ReviewDay(
                                    "2026-11-${it.toString().padStart(2, '0')}",
                                    if (it == 3) "MISSED" else "SUCCESS",
                                )
                            },
                            86,
                            4,
                            6,
                            "20:30",
                            45,
                            AppText.text(TextKey.CopyChonMotKhungGioVuaSucD8a536),
                        ),
                    ),
                review =
                    WeeklyReview(
                        "2026-11-09",
                        15,
                        10,
                        null,
                        45,
                        40,
                        0,
                        3,
                        0,
                        AppText.canonical(TextKey.CopyHocTapA51516),
                        AppText.canonical(TextKey.CopyNepSong8d1a98),
                        "",
                    ),
                achievements =
                    listOf(
                        Achievement(
                            "first",
                            AppText.text(TextKey.CopyViecDauTien28bcbf),
                            AppText.text(TextKey.CopyHoanThanhMotViec1c20b2),
                            1,
                            1,
                            1,
                        ),
                        Achievement(
                            "three",
                            AppText.text(TextKey.CopyBaNgayXanh0c655e),
                            AppText.text(TextKey.CopyGiuNhipBaNgayB90ddb),
                            2,
                            3,
                        ),
                    ),
                memories =
                    listOf(
                        MemoryEvent("first", "TASK", 1, AppText.text(TextKey.CopyViecDauTienDaXongB1f060), 1794819600000),
                    ),
                days =
                    (1..12).map {
                        ReviewDay("2026-11-${it.toString().padStart(2, '0')}", if (it % 3 == 0) "REST" else "SUCCESS")
                    },
                tomorrow = "2026-11-17",
            ),
    )

@Preview(widthDp = 414, heightDp = 1400, device = "spec:width=414dp,height=1400dp,dpi=160")
@Composable
fun TemplatesWebDesignPreview() {
    MamXanhPreviewTheme { EngagementScreen(webEngagementState("TEMPLATES"), { _, _ -> }, {}, {}, {}, {}, {}) }
}

@Preview(widthDp = 414, heightDp = 1400, device = "spec:width=414dp,height=1400dp,dpi=160")
@Composable
fun ReviewWebDesignPreview() {
    MamXanhPreviewTheme { EngagementScreen(webEngagementState("REVIEW"), { _, _ -> }, {}, {}, {}, {}, {}) }
}

@Preview(widthDp = 414, heightDp = 1400, device = "spec:width=414dp,height=1400dp,dpi=160")
@Composable
fun RestWebDesignPreview() {
    MamXanhPreviewTheme { EngagementScreen(webEngagementState("REST"), { _, _ -> }, {}, {}, {}, {}, {}) }
}

@Preview(widthDp = 414, heightDp = 1400, device = "spec:width=414dp,height=1400dp,dpi=160")
@Composable
fun AchievementsWebDesignPreview() {
    MamXanhPreviewTheme { EngagementScreen(webEngagementState("ACHIEVEMENTS"), { _, _ -> }, {}, {}, {}, {}, {}) }
}

@Preview(widthDp = 414, heightDp = 1400, device = "spec:width=414dp,height=1400dp,dpi=160")
@Composable
fun TimelineWebDesignPreview() {
    MamXanhPreviewTheme { EngagementScreen(webEngagementState("TIMELINE"), { _, _ -> }, {}, {}, {}, {}, {}) }
}

@Preview(widthDp = 414, heightDp = 1400, device = "spec:width=414dp,height=1400dp,dpi=160")
@Composable
fun InsightsWebDesignPreview() {
    MamXanhPreviewTheme { EngagementScreen(webEngagementState("INSIGHTS"), { _, _ -> }, {}, {}, {}, {}, {}) }
}

@Preview(widthDp = 414, heightDp = 1400, device = "spec:width=414dp,height=1400dp,dpi=160")
@Composable
fun InsightDetailWebDesignPreview() {
    MamXanhPreviewTheme { EngagementScreen(webEngagementState("INSIGHTS").copy(selectedTask = 1), { _, _ -> }, {}, {}, {}, {}, {}) }
}

@Preview(widthDp = 414, heightDp = 1000, device = "spec:width=414dp,height=1000dp,dpi=160")
@Composable
fun MoreWebDesignPreview() {
    MamXanhPreviewTheme { EngagementScreen(webEngagementState("MORE"), { _, _ -> }, {}, {}, {}, {}, {}) }
}

private fun previewEngagement() =
    EngagementUiState(
        loading = false,
        snapshot =
            EngagementSnapshot(
                focus =
                    listOf(
                        FocusSession(
                            "preview",
                            0,
                            AppText.text(TextKey.CopyMotKhoangChoRiengMinhCcf66e),
                            "2026-11-12",
                            1500,
                            300,
                            "PAUSED",
                        ),
                    ),
                review =
                    WeeklyReview(
                        "2026-11-09",
                        15,
                        10,
                        null,
                        45,
                        40,
                        0,
                        3,
                        0,
                        AppText.canonical(TextKey.CopyHocTapA51516),
                        AppText.canonical(TextKey.CopyNepSong8d1a98),
                        "",
                    ),
                days =
                    (1..12).map {
                        ReviewDay(
                            "2026-11-${it.toString().padStart(2, '0')}",
                            if (it % 3 == 0) {
                                "REST"
                            } else if (it % 2 == 0) {
                                "SUCCESS"
                            } else {
                                "MISSED"
                            },
                        )
                    },
                tomorrow = "2026-11-13",
                focusCompleted = 2,
            ),
    )

@Composable
private fun FullDocument(body: @Composable ColumnScope.() -> Unit) {
    MamXanhPreviewTheme {
        ProvideTextStyle(
            MaterialTheme.typography.bodySmall.copy(fontSize = AppTypography.Sp12, lineHeight = AppTypography.Sp16),
        ) {
            MintBackdrop {
                Column(
                    Modifier.fillMaxWidth().padding(AppDimensions.Dp12),
                    verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp8),
                    content = body,
                )
            }
        }
    }
}

@Preview(name = "Phase3 templates · complete document", widthDp = 360, heightDp = 1200, device = "spec:width=360dp,height=1200dp,dpi=160")
@Composable
fun PhaseThreeTemplatesDocumentPreview() {
    FullDocument { TemplateContent(previewEngagement(), {}) }
}

@Preview(
    name = "Phase3 weekly review · complete document",
    widthDp = 360,
    heightDp = 1000,
    device = "spec:width=360dp,height=1000dp,dpi=160",
)
@Composable
fun PhaseThreeReviewDocumentPreview() {
    FullDocument { ReviewContent(previewEngagement(), {}) }
}

@Preview(
    name = "Phase3 focus · narrow large text",
    widthDp = 320,
    heightDp = 500,
    fontScale = 1.3f,
    device = "spec:width=320dp,height=500dp,dpi=160",
)
@Composable
fun PhaseThreeFocusDocumentPreview() {
    FullDocument { FocusContent(previewEngagement(), {}, { _, _ -> }) }
}

@Preview(name = "Phase3 settings · complete document", widthDp = 360, heightDp = 720, device = "spec:width=360dp,height=720dp,dpi=160")
@Composable
fun PhaseThreeSettingsDocumentPreview() {
    FullDocument { SettingsContent(previewEngagement(), {}, {}) }
}
