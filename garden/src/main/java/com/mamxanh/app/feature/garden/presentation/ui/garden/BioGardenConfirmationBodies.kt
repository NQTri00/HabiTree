package com.mamxanh.app.feature.garden.presentation.ui.garden

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.design.*
import com.mamxanh.app.feature.garden.domain.model.GardenWatering
import com.mamxanh.core.ui.R

@Composable
fun BioWaterAllBody(counts: GardenWatering) {
    BioTag(stringResource(R.string.copy_mien_phi_dfc4f7), modifier = Modifier.fillMaxWidth())
    BioFacts(
        listOf(
            stringResource(R.string.copy_can_tuoi_a0957f) to counts.eligible.toString(),
            stringResource(R.string.copy_da_tuoi_de2042) to counts.active.toString(),
            stringResource(R.string.copy_kho_heo_bf546a) to counts.dead.toString(),
        ),
    )
    Bt(
        stringResource(R.string.copy_chi_tuoi_cay_song_can_nuoc_thoi_gian_khong_cong_don_6737f7),
        size = AppTypography.SIZE_12,
        tint = bp.muted,
    )
}

@Composable
fun BioUnlockPlotBody(
    cost: Int,
    unlockCoins: Int,
) {
    BioFacts(
        listOf(
            stringResource(R.string.copy_gia_mo_o_708ec3) to stringResource(R.string.copy_0_xu_251e68, cost),
            stringResource(R.string.copy_vi_hien_tai_127da5) to stringResource(R.string.copy_0_xu_251e68, unlockCoins),
        ),
    )
    if (unlockCoins < cost) {
        Bt(
            stringResource(R.string.copy_can_them_0_xu_d7d41b, cost - unlockCoins),
            size = AppTypography.SIZE_12,
            tint = bp.muted,
        )
    }
}

@Preview(name = "Water all confirmation body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Water all confirmation body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioWaterAllBodyPreview() {
    syncBioPreviewLanguage()
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp8)) {
        BioWaterAllBody(GardenWatering(eligible = 2, active = 1, dead = 0))
    }
}

@Preview(name = "Unlock plot confirmation body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Unlock plot confirmation body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioUnlockPlotBodyPreview() {
    syncBioPreviewLanguage()
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp8)) {
        BioUnlockPlotBody(cost = 400, unlockCoins = 250)
    }
}

@Preview(name = "Affordable plot confirmation body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Affordable plot confirmation body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioAffordablePlotBodyPreview() {
    syncBioPreviewLanguage()
    BioUnlockPlotBody(cost = 400, unlockCoins = 620)
}
