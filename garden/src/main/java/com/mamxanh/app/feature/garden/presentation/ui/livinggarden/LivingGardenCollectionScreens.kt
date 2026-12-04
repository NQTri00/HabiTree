package com.mamxanh.app.feature.garden.presentation.ui.livinggarden

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.*
import com.mamxanh.app.core.components.components.*
import com.mamxanh.app.core.components.design.AppDimensions
import com.mamxanh.app.core.components.design.AppOpacity
import com.mamxanh.app.core.components.design.AppThemeEffects
import com.mamxanh.app.core.components.design.AppTypography
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey
import com.mamxanh.shared.model.*

@Composable internal fun Encyclopedia(
    state: LivingGardenUiState,
    onOpen: (String, String) -> Unit,
) {
    val records = state.snapshot.species
    val discovered = records.count { it.discoveredAt > 0 }
    GardenScreenIntro(AppText.text(TextKey.CopyMoiLoaiMotCauChuyen3baf0d))
    GardenPanel {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            GardenHeading(AppText.text(TextKey.CopyBoSuuTam539bd6), Modifier.weight(1f))
            Text(
                "$discovered/${catalog.size} · ${discovered * 100 / catalog.size}%",
                color = Green,
                fontSize = AppTypography.Sp11,
                fontWeight = FontWeight.Bold,
            )
        }
        PlotProgress(discovered.toFloat() / catalog.size)
        GardenCaption(AppText.text(TextKey.Copy0LoaiTrongDanhMucGiuLichSuKhiDonHoacBanCAc2aaf, catalog.size))
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns =
            if (maxWidth < AppDimensions.Dp340 ||
                LocalDensity.current.fontScale > AppThemeEffects.COLLECTION_LARGE_FONT_SCALE
            ) {
                2
            } else {
                3
            }
        Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp12)) {
            catalog.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp12)) {
                    row.forEach { s ->
                        val r = records.firstOrNull { it.id == s.id } ?: SpeciesRecord(s.id)
                        Box(Modifier.weight(1f)) {
                            SmallCatalogTile(s.name, r.status, { onOpen("SPECIES", s.id) }) {
                                if (r.discoveredAt > 0) {
                                    GardenPlantPortrait(s.id, "NONE", it)
                                } else {
                                    Icon(
                                        Icons.Rounded.Spa,
                                        null,
                                        it.padding(AppDimensions.Dp5),
                                        tint = Green.copy(alpha = AppOpacity.VALUE_35),
                                    )
                                }
                            }
                        }
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
    GardenPanel {
        GardenHeading(AppText.text(TextKey.CopyDauMocSuuTam1b494b))
        state.snapshot.goals.forEachIndexed { index, goal ->
            if (index > 0)HorizontalDivider(color = Green.copy(alpha = AppOpacity.VALUE_08))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp16)) {
                val reward = gardenCosmetics.firstOrNull { it.id == goal.reward }
                if (reward != null) {
                    CosmeticArtwork(reward, Modifier.size(AppDimensions.Dp22))
                } else {
                    Icon(Icons.Rounded.WorkspacePremium, null, Modifier.size(AppDimensions.Dp22), tint = Green)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp3)) {
                    Text(
                        goal.title,
                        color = Deep,
                        fontSize = AppTypography.Sp11,
                        lineHeight = AppTypography.Sp14,
                        fontWeight = FontWeight.SemiBold,
                    )
                    GardenCaption(reward?.name ?: AppText.text(TextKey.CopyHuyHieuBoSuuTam521407))
                    PlotProgress(goal.progress.toFloat() / goal.target)
                }
                if (goal.unlockedAt > 0) {
                    Icon(Icons.Rounded.CheckCircle, null, Modifier.size(AppDimensions.Dp15), tint = Green)
                } else {
                    Text("${goal.progress.coerceAtMost(goal.target)}/${goal.target}", color = Muted, fontSize = AppTypography.Sp10)
                }
            }
        }
    }
}

internal fun webComparisonGardenState() =
    LivingGardenUiState(
        loading = false,
        route = "STUDIO",
        selected = "accent_lantern",
        snapshot =
            LivingGardenSnapshot(
                coins = 620,
                owned = mapOf("accent_lantern" to 1),
                species =
                    listOf(
                        SpeciesRecord(
                            "cherry",
                            discoveredAt = 1,
                            highestStage = 3,
                            planted = 1,
                            firstPlanted = 1793494800000,
                            ownedSeeds = 2,
                            living = 1,
                            tallestStage = 3,
                        ),
                        SpeciesRecord("pine", discoveredAt = 1, highestStage = 2, planted = 1, living = 1),
                        SpeciesRecord("succulent", discoveredAt = 1, highestStage = 5, planted = 1, firstMatured = 1),
                    ),
                sections =
                    (1..4).map { GardenSection(it, ((it - 1) * 6 + 1..it * 6).toList(), it == 1, 5400) },
            ),
        garden =
            Garden(
                trees =
                    listOf(
                        Tree(
                            1,
                            "cherry",
                            AppText.text(TextKey.CopyDaoHongXuanC2fd99),
                            45,
                            "2026-11-01",
                            status = TreeStatus(stageIndex = 3, stageCount = 9, stageProgress = .46f),
                        ),
                        Tree(2, "pine", AppText.text(TextKey.CopyThongNho84a4db), 24, "2026-11-04"),
                    ),
                plots =
                    (1..24).map { GardenPlot(it, it <= 5, if (it <= 2)it.toLong()else null) },
            ),
    )

@Preview(widthDp = 414, heightDp = 1000, device = "spec:width=414dp,height=1000dp,dpi=160")
@Composable
fun StudioWebDesignPreview() {
    MamXanhPreviewTheme {
        LivingGardenScreen(webComparisonGardenState(), { _, _ -> }, {}, {}, { _, _ -> }, {}, {}, {}, {}, {}, {}, {}, false, {}, true)
    }
}

@Preview(widthDp = 414, heightDp = 1000, device = "spec:width=414dp,height=1000dp,dpi=160")
@Composable
fun CosmeticWebDesignPreview() {
    MamXanhPreviewTheme {
        MintBackdrop {
            Column(Modifier.padding(AppDimensions.Dp24), verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp18)) {
                CosmeticDetail(webComparisonGardenState(), { _, _ -> }, {})
            }
        }
    }
}

@Preview(widthDp = 414, heightDp = 1400, device = "spec:width=414dp,height=1400dp,dpi=160")
@Composable
fun DecorShopWebDesignPreview() {
    MamXanhPreviewTheme {
        LivingGardenScreen(webComparisonGardenState().copy(route = "SHOP", selected = ""), { _, _ -> }, {
        }, {}, { _, _ -> }, {}, {}, {}, {}, {}, {}, {}, false, {}, true)
    }
}

@Preview(widthDp = 414, heightDp = 1400, device = "spec:width=414dp,height=1400dp,dpi=160")
@Composable
fun DecorInventoryWebDesignPreview() {
    MamXanhPreviewTheme {
        LivingGardenScreen(webComparisonGardenState().copy(route = "INVENTORY", selected = ""), { _, _ -> }, {
        }, {}, { _, _ -> }, {}, {}, {}, {}, {}, {}, {}, false, {}, true)
    }
}

@Preview(widthDp = 414, heightDp = 1400, device = "spec:width=414dp,height=1400dp,dpi=160")
@Composable
fun EncyclopediaWebDesignPreview() {
    MamXanhPreviewTheme {
        LivingGardenScreen(webComparisonGardenState().copy(route = "ENCYCLOPEDIA", selected = ""), { _, _ -> }, {
        }, {}, { _, _ -> }, {}, {}, {}, {}, {}, {}, {}, false, {}, true)
    }
}

@Preview(widthDp = 414, heightDp = 1400, device = "spec:width=414dp,height=1400dp,dpi=160")
@Composable
fun AppearanceWebDesignPreview() {
    MamXanhPreviewTheme {
        LivingGardenScreen(webComparisonGardenState().copy(route = "APPEARANCE", selected = ""), { _, _ -> }, {
        }, {}, { _, _ -> }, {}, {}, {}, {}, {}, {}, {}, false, {}, true)
    }
}

@Preview(widthDp = 414, heightDp = 1400, device = "spec:width=414dp,height=1400dp,dpi=160")
@Composable
fun ExpansionWebDesignPreview() {
    MamXanhPreviewTheme {
        LivingGardenScreen(webComparisonGardenState().copy(route = "EXPANSION", selected = "2"), { _, _ -> }, {
        }, {}, { _, _ -> }, {}, {}, {}, {}, {}, {}, {}, false, {}, true)
    }
}
