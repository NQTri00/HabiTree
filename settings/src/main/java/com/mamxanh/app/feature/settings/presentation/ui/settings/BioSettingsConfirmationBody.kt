package com.mamxanh.app.feature.settings.presentation.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.design.*
import com.mamxanh.app.feature.settings.presentation.BackupImportSummary
import com.mamxanh.core.ui.R

enum class SettingsConfirmation(
    val dialogId: String,
) {
    Permission("permission"),
    PermissionChoice("permission-choice"),
    PermissionSettings("permission-settings"),
    Clear("clear"),
    ClearFinal("clear-final"),
    Recover("recover"),
    ConfirmImport("confirm-import"),
}

@Composable
fun BioSettingsConfirmationBody(
    type: SettingsConfirmation,
    dismiss: () -> Unit,
    requestPermission: (() -> Unit)?,
    openPermissionSettings: (() -> Unit)?,
    importSummary: BackupImportSummary?,
) {
    when (type) {
        SettingsConfirmation.Permission ->
            Bt(
                stringResource(R.string.copy_chi_nhac_nhung_viec_da_chon_ton_trong_gio_yen_lang_t_ae6dcc),
                size = AppTypography.SIZE_12,
                tint = bp.muted,
            )
        SettingsConfirmation.PermissionChoice, SettingsConfirmation.PermissionSettings -> {
            BioButton(stringResource(R.string.copy_cho_phep_f1a437), { requestPermission?.invoke() }, Modifier.fillMaxWidth())
            BioButton(
                if (type ==
                    SettingsConfirmation.PermissionChoice
                ) {
                    stringResource(R.string.copy_de_sau_9be0a7)
                } else {
                    stringResource(R.string.copy_tat_thong_bao_9ba509)
                },
                {
                    if (type ==
                        SettingsConfirmation.PermissionChoice
                    ) {
                        dismiss()
                    } else {
                        openPermissionSettings?.invoke()
                    }
                },
                Modifier.fillMaxWidth(),
                secondary = true,
            )
        }
        SettingsConfirmation.Clear ->
            Bt(
                stringResource(R.string.copy_ban_co_the_xuat_ban_sao_truoc_khi_tiep_tuc_60f8b1),
                size = AppTypography.SIZE_12,
                tint = bp.muted,
            )
        SettingsConfirmation.ClearFinal ->
            Bt(
                stringResource(R.string.copy_xoa_du_lieu_va_bat_dau_lai_60edd1),
                size = AppTypography.SIZE_12,
                tint = bp.muted,
            )
        SettingsConfirmation.Recover ->
            Bt(
                stringResource(R.string.copy_thay_du_lieu_hien_tai_tren_thiet_bi_khong_gop_xuat_b_b779a4),
                size = AppTypography.SIZE_12,
                tint = bp.muted,
            )
        SettingsConfirmation.ConfirmImport -> {
            val summary = importSummary
            BioFacts(
                listOf(
                    stringResource(R.string.copy_viec_818768) to (summary?.tasks ?: "0"),
                    stringResource(R.string.copy_cay_c854d7) to (summary?.trees ?: "0"),
                    stringResource(
                        R.string.copy_luot_hoan_thanh_02de15,
                    ) to (summary?.occurrences ?: "0"),
                    stringResource(R.string.backup_version) to
                        (summary?.version?.takeIf { it.isNotBlank() } ?: stringResource(R.string.copy_khong_ro_8af7da)),
                    stringResource(R.string.copy_tao_luc_b1415f) to
                        (
                            summary
                                ?.created
                                ?.takeIf { it.isNotBlank() } ?: stringResource(
                                R.string.copy_khong_ro_8af7da,
                            )
                        ),
                ),
            )
            Bt(
                stringResource(R.string.copy_khong_gop_mot_ban_an_toan_duoc_luu_truoc_khi_thay_ca_11d8fa),
                size = AppTypography.SIZE_12,
                tint = bp.muted,
            )
        }
    }
}

@Preview(name = "Permission confirmation body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Permission confirmation body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioPermissionBodyPreview() {
    syncBioPreviewLanguage()
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp8)) {
        BioSettingsConfirmationBody(SettingsConfirmation.Permission, {}, {}, {}, null)
    }
}

@Preview(name = "Permission choice body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Permission choice body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioPermissionChoiceBodyPreview() {
    syncBioPreviewLanguage()
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp8)) {
        BioSettingsConfirmationBody(SettingsConfirmation.PermissionChoice, {}, {}, {}, null)
    }
}

@Preview(name = "Permission settings body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Permission settings body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioPermissionSettingsBodyPreview() {
    syncBioPreviewLanguage()
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp8)) {
        BioSettingsConfirmationBody(SettingsConfirmation.PermissionSettings, {}, {}, {}, null)
    }
}

@Preview(name = "Clear confirmation body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Clear confirmation body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioClearBodyPreview() {
    syncBioPreviewLanguage()
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp8)) {
        BioSettingsConfirmationBody(SettingsConfirmation.Clear, {}, {}, {}, null)
    }
}

@Preview(name = "Final clear confirmation body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Final clear confirmation body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioClearFinalBodyPreview() {
    syncBioPreviewLanguage()
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp8)) {
        BioSettingsConfirmationBody(SettingsConfirmation.ClearFinal, {}, {}, {}, null)
    }
}

@Preview(name = "Recover confirmation body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Recover confirmation body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioRecoverBodyPreview() {
    syncBioPreviewLanguage()
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp8)) {
        BioSettingsConfirmationBody(SettingsConfirmation.Recover, {}, {}, {}, null)
    }
}

@Preview(name = "Import confirmation body", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Import confirmation body", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioConfirmImportBodyPreview() {
    syncBioPreviewLanguage()
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp8)) {
        BioSettingsConfirmationBody(
            SettingsConfirmation.ConfirmImport,
            {},
            {},
            {},
            BackupImportSummary("12", "4", "21", "2026-11-17", "1.0"),
        )
    }
}
