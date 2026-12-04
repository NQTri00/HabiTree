package com.mamxanh.app.feature.garden.presentation.ui.livinggarden

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.*
import com.mamxanh.app.core.components.components.*
import com.mamxanh.app.core.components.design.AppColors
import com.mamxanh.app.core.components.design.AppDimensions
import com.mamxanh.app.core.components.design.AppOpacity
import com.mamxanh.app.core.components.design.AppTypography
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey
import com.mamxanh.shared.model.SpeciesRecord
import com.mamxanh.shared.model.catalog

@Composable internal fun SpeciesDetail(
    state: LivingGardenUiState,
    onTree: (Long) -> Unit,
    onShop: () -> Unit,
) {
    val s =
        catalog.firstOrNull { it.id == state.selected } ?: run {
            GardenCaption(AppText.text(TextKey.CopyLoaiChuaDuocHoTro9107c4))
            return
        }
    val r = state.snapshot.species.firstOrNull { it.id == s.id } ?: SpeciesRecord(s.id)
    GardenBotanicalFrame(
        Modifier.fillMaxWidth(),
        skin = GardenPanelSkin.HINT,
        contentPadding = PaddingValues(AppDimensions.Dp18),
        cornerSize = AppDimensions.Dp28,
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp8),
        ) {
            MintStatusPill("${s.tier} · ${r.status}")
            if (r.discoveredAt > 0) {
                GardenPlantPortrait(s.id, "NONE", Modifier.fillMaxWidth().height(AppDimensions.Dp220))
            } else {
                Box(Modifier.fillMaxWidth().height(AppDimensions.Dp220), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Spa, null, Modifier.size(AppDimensions.Dp72), tint = Green)
                }
            }
            Text(s.name, color = Deep, fontSize = AppTypography.Sp26, lineHeight = AppTypography.Sp34, fontWeight = FontWeight.Bold)
            GardenCaption(s.description)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp12)) {
        Row(Modifier.fillMaxWidth()) {
            GardenHeading(AppText.text(TextKey.CopyCacGiaiDoanD4547f), Modifier.weight(1f))
            GardenCaption("${(r.highestStage + 1).coerceAtLeast(0)}/${s.formCount}")
        }
        val columns = 3
        s.profile.stageThresholds.indices.toList().chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp5)) {
                row.forEach { index ->
                    Column(
                        Modifier
                            .weight(1f)
                            .background(
                                if (index <=
                                    r.highestStage
                                ) {
                                    AppColors.SwatchFFEDF5E9
                                } else {
                                    AppColors.SwatchFFF0F4EF
                                },
                                RoundedCornerShape(AppDimensions.Dp9),
                            ).padding(vertical = AppDimensions.Dp4),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp2),
                    ) {
                        if (index <= r.highestStage) {
                            GardenPlantPortrait(s.id, "NONE", Modifier.size(AppDimensions.Dp64))
                        } else {
                            Box(Modifier.size(AppDimensions.Dp64), contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.Lock,
                                    null,
                                    Modifier.size(AppDimensions.Dp14),
                                    tint = Muted.copy(alpha = AppOpacity.VALUE_55),
                                )
                            }
                        }
                        Text((index + 1).toString(), color = Muted, fontSize = AppTypography.Sp9, lineHeight = AppTypography.Sp12)
                    }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    GardenPanel {
        listOf(
            AppText.text(TextKey.CopyDaTrong42fa2b) to r.planted.toString(),
            AppText.text(TextKey.CopyTrongTui905deb) to r.ownedSeeds.toString(),
            AppText.text(TextKey.CopyDangSongE3573d) to r.living.toString(),
            AppText.text(TextKey.CopyTrongDauTien2e1aed) to dateLabel(r.firstPlanted),
            AppText.text(TextKey.CopyTruongThanhDauDd677a) to dateLabel(r.firstMatured),
            AppText.text(TextKey.CopyCayCaoNhatDangSong7d778f) to
                if (r.tallestStage >=
                    0
                ) {
                    "${r.tallestStage + 1}/${s.formCount}"
                } else {
                    AppText.text(TextKey.CopyChuaGhiNhanF7654d)
                },
        ).forEachIndexed { index, (label, value) ->
            if (index > 0)HorizontalDivider(color = AppColors.SwatchFFE4E7DC)
            Row(
                Modifier.fillMaxWidth().padding(vertical = AppDimensions.Dp8),
                horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp12),
            ) {
                Text(label, Modifier.weight(1f), color = Muted, fontSize = AppTypography.Sp12)
                Text(value, color = Deep, fontSize = AppTypography.Sp12)
            }
        }
    }
    GardenExpandableSection(AppText.text(TextKey.CopyChamSocLoaiF520bc)) {
        GardenCaption(AppText.text(TextKey.CopyBinhTuoi8121824GioPhanBonDungKhiCayDangDe84c6))
    }
    state.garden.trees
        .filter { it.speciesId == s.id }
        .forEach { tree -> GardenNavigationCard(tree.name, { onTree(tree.id) }) }
    GardenPaintedButton(AppText.text(TextKey.CopyTimHatA56320), onShop, Modifier.fillMaxWidth())
}

@Preview(widthDp = 414, heightDp = 1400, device = "spec:width=414dp,height=1400dp,dpi=160")
@Composable
fun SpeciesWebDesignPreview() {
    MamXanhPreviewTheme {
        LivingGardenScreen(webComparisonGardenState().copy(route = "SPECIES", selected = "cherry"), { _, _ -> }, {
        }, {}, { _, _ -> }, {}, {}, {}, {}, {}, {}, {}, false, {}, true)
    }
}
