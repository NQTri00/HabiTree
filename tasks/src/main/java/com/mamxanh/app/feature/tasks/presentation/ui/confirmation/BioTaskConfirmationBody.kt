package com.mamxanh.app.feature.tasks.presentation.ui.confirmation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.design.*
import com.mamxanh.core.ui.R

enum class TaskConfirmation(
    val dialogId: String,
) {
    Archive("archive"),
    Discard("discard"),
    Ticket("ticket"),
    Adjust("adjust"),
    FocusEnd("focus-end"),
}

@Composable
fun BioTaskConfirmationBody(type: TaskConfirmation) {
    when (type) {
        TaskConfirmation.Archive ->
            Bt(
                stringResource(R.string.copy_luu_tru_viec_giu_nguyen_lich_su_630f63),
                size = AppTypography.SIZE_12,
                tint = bp.muted,
            )
        TaskConfirmation.Discard ->
            Bt(
                stringResource(R.string.copy_noi_dung_chua_luu_se_mat_20dc15),
                size = AppTypography.SIZE_12,
                tint = bp.muted,
            )
        TaskConfirmation.Ticket ->
            Bt(
                stringResource(R.string.copy_250_xu_bao_ve_mot_ngay_bo_lo_6a13cf),
                size = AppTypography.SIZE_12,
                tint = bp.muted,
            )
        TaskConfirmation.Adjust ->
            Bt(
                stringResource(R.string.copy_chuyen_sang_ngay_thuong_tu_ngay_mai_giu_lich_su_va_k_02be72),
                size = AppTypography.SIZE_12,
                tint = bp.muted,
            )
        TaskConfirmation.FocusEnd ->
            Bt(
                stringResource(R.string.copy_phan_da_lam_se_duoc_luu_1e29e9),
                size = AppTypography.SIZE_12,
                tint = bp.muted,
            )
    }
}

@Preview(name = "Archive confirmation body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Archive confirmation body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioArchiveBodyPreview() {
    syncBioPreviewLanguage()
    BioTaskConfirmationBody(TaskConfirmation.Archive)
}

@Preview(name = "Discard confirmation body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Discard confirmation body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioDiscardBodyPreview() {
    syncBioPreviewLanguage()
    BioTaskConfirmationBody(TaskConfirmation.Discard)
}

@Preview(name = "Ticket confirmation body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Ticket confirmation body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioTicketBodyPreview() {
    syncBioPreviewLanguage()
    BioTaskConfirmationBody(TaskConfirmation.Ticket)
}

@Preview(name = "Adjust confirmation body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Adjust confirmation body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioAdjustBodyPreview() {
    syncBioPreviewLanguage()
    BioTaskConfirmationBody(TaskConfirmation.Adjust)
}

@Preview(name = "End focus confirmation body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "End focus confirmation body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioFocusEndBodyPreview() {
    syncBioPreviewLanguage()
    BioTaskConfirmationBody(TaskConfirmation.FocusEnd)
}
