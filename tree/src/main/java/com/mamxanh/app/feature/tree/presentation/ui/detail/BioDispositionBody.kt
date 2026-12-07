package com.mamxanh.app.feature.tree.presentation.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.design.*
import com.mamxanh.core.ui.R

@Composable
fun BioDispositionBody(
    name: String,
    sale: Int? = null,
    granted: Int = 0,
) {
    Bt(name, size = AppTypography.SIZE_17, bold = true)
    Bt(
        stringResource(R.string.copy_cay_roi_o_vinh_vien_khong_hoan_lai_hat_hoac_tien_tri_af5127),
        size = AppTypography.SIZE_12,
        tint = bp.muted,
    )
    if (sale != null) {
        BioFacts(
            listOf(
                stringResource(R.string.copy_gia_ban_358aea) to stringResource(R.string.copy_0_xu_251e68, sale),
                stringResource(R.string.copy_nhan_hom_nay_78a91a) to
                    stringResource(
                        R.string.copy_0_xu_251e68,
                        granted,
                    ),
            ),
        )
        Bt(
            stringResource(R.string.copy_phan_vuot_50_xu_ngay_se_mat_khong_de_danh_f04e9d),
            size = AppTypography.SIZE_12,
            tint = AppColors.Danger,
        )
    } else {
        BioTag(
            stringResource(R.string.copy_khong_nhan_xu_hoac_hat_a3884a),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun BioFertilizerHelpBody() {
    Bt(
        stringResource(R.string.copy_bon_phan_tai_cay_dang_lon_da_duoc_tuoi_ee5c0a),
        size = AppTypography.SIZE_12,
        tint = bp.muted,
    )
}

@Preview(name = "Tree fertilizer help", showBackground = true, locale = "en")
@Preview(name = "Tree fertilizer help", showBackground = true, locale = "vi")
@Composable
private fun TreeFertilizerHelpPreview() {
    syncBioPreviewLanguage()
    BioFertilizerHelpBody()
}

@Preview(name = "Sell tree confirmation body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Sell tree confirmation body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioSellTreeBodyPreview() {
    syncBioPreviewLanguage()
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp8)) {
        BioDispositionBody(stringResource(R.string.copy_dao_hong_xuan_c2fd99), sale = 120, granted = 38)
    }
}

@Preview(name = "Clear tree confirmation body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Clear tree confirmation body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioRemoveTreeBodyPreview() {
    syncBioPreviewLanguage()
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp8)) {
        BioDispositionBody(stringResource(R.string.copy_dao_hong_xuan_c2fd99))
    }
}
