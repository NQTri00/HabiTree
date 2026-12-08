package com.mamxanh.app.presentation.bio

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import com.mamxanh.app.core.components.design.*
import com.mamxanh.app.core.components.design.AppColors
import com.mamxanh.app.core.components.design.AppDimensions
import com.mamxanh.app.core.components.design.AppIcons
import com.mamxanh.app.core.components.design.AppOpacity
import com.mamxanh.app.core.components.design.AppRadii
import com.mamxanh.app.core.components.design.AppSpacing
import com.mamxanh.app.core.components.design.AppTypography
import com.mamxanh.core.ui.R

private object ModalTokens {
    val Scrim = AppColors.Swatch60252A2E
    val ViewportHeightClearance = AppDimensions.Dp32
    val MaxWidth = AppDimensions.Dp432
    val ViewportSideInset = AppDimensions.Dp16
    val CornerRadius = AppDimensions.Dp28
    val TrailingHeaderRadius = AppDimensions.Dp14
    val Elevation = AppDimensions.Dp12
    val BorderWidth = AppDimensions.Dp1
    val ContentSideInset = AppDimensions.Dp16
    val HeaderTopInset = AppDimensions.Dp14
    val HeaderBottomInset = AppDimensions.Dp8
    val CompactHeaderTopInset = AppDimensions.Dp9
    val CompactHeaderBottomInset = AppDimensions.Dp3
    val LicenseHeaderBottomInset = AppDimensions.Dp5
    const val COMPACT_HEADER_FONT_SCALE = 1.3f
    val HeaderActionGap = AppDimensions.Dp8
    val BodyTopInset = AppDimensions.Dp12
    val BodyBottomInset = AppDimensions.Dp18
    val BodySectionGap = AppDimensions.Dp18
    val TitleSize = AppTypography.SIZE_22
    val TitleLineHeight = AppTypography.LINE_HEIGHT_30_8
    val TitleTracking = AppTypography.TRACKING_MINUS_7
    val CloseIconSize = AppIcons.SIZE_22
    const val FEEDBACK_PADDING = AppSpacing.VALUE_12
    const val FEEDBACK_RADIUS = AppRadii.VALUE_14
}

@Preview(name = "Modal surface", widthDp = 375, heightDp = 480, showBackground = true)
@Preview(name = "Modal surface at large text", widthDp = 320, heightDp = 420, fontScale = 1.5f, showBackground = true)
@Composable
private fun BioModalSurfacePreview() {
    BioModalSurface(
        title = stringResource(R.string.copy_khoi_phuc_ban_an_toan_9361dd),
        busy = false,
        message = "",
        scrollToBottom = false,
        dismiss = {},
        content = {
            Text(stringResource(R.string.copy_chon_tep_sao_luu_truoc_71112e), color = bp.muted, fontSize = AppTypography.Sp14)
        },
        footer = { BioButton(stringResource(R.string.copy_huy_74fcd3), {}, Modifier.fillMaxWidth(), secondary = true) },
    )
}

@Composable
internal fun BioModalSurface(
    title: String,
    busy: Boolean,
    message: String,
    scrollToBottom: Boolean,
    dismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    dismissEnabled: Boolean = !busy,
    compactHeader: Boolean = false,
    licenseHeader: Boolean = false,
    footer: @Composable ColumnScope.() -> Unit,
) {
    val useCompactHeader = compactHeader || licenseHeader || LocalDensity.current.fontScale >= ModalTokens.COMPACT_HEADER_FONT_SCALE
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(ModalTokens.Scrim)
                .clickable(enabled = dismissEnabled, onClick = dismiss)
                .clearAndSetSemantics { },
        )
        val limit = maxHeight - ModalTokens.ViewportHeightClearance
        val shape =
            RoundedCornerShape(
                topStart = ModalTokens.CornerRadius,
                topEnd = ModalTokens.TrailingHeaderRadius,
                bottomStart = ModalTokens.CornerRadius,
                bottomEnd = ModalTokens.CornerRadius,
            )
        Column(
            Modifier
                .align(
                    Alignment.Center,
                ).widthIn(
                    max = ModalTokens.MaxWidth,
                ).fillMaxWidth()
                .padding(
                    horizontal = ModalTokens.ViewportSideInset,
                ).heightIn(
                    max = limit,
                ).shadow(
                    ModalTokens.Elevation,
                    shape,
                ).background(
                    bp.bg,
                    shape,
                ).border(
                    ModalTokens.BorderWidth,
                    AppColors.White.copy(alpha = AppOpacity.VALUE_6),
                    shape,
                ).padding(ModalTokens.BorderWidth)
                .clip(shape)
                .semantics { paneTitle = title }
                .clickable(enabled = false) {
                },
        ) {
            Row(
                Modifier.fillMaxWidth().padding(
                    start = ModalTokens.ContentSideInset,
                    end = ModalTokens.ContentSideInset,
                    top = if (useCompactHeader) ModalTokens.CompactHeaderTopInset else ModalTokens.HeaderTopInset,
                    bottom =
                        when {
                            licenseHeader -> ModalTokens.LicenseHeaderBottomInset
                            useCompactHeader -> ModalTokens.CompactHeaderBottomInset
                            else -> ModalTokens.HeaderBottomInset
                        },
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ModalTokens.HeaderActionGap),
            ) {
                Bt(
                    title,
                    Modifier.weight(1f),
                    size = ModalTokens.TitleSize,
                    line = ModalTokens.TitleLineHeight,
                    bold = true,
                    spacing = ModalTokens.TitleTracking,
                )
                BioIconButton(
                    "close",
                    dismiss,
                    modifier = if (useCompactHeader) Modifier.offset(x = ModalTokens.HeaderActionGap) else Modifier,
                    enabled = dismissEnabled,
                    iconSize = ModalTokens.CloseIconSize,
                    tint = bp.muted,
                )
            }
            if (busy)LinearProgressIndicator(Modifier.fillMaxWidth(), color = bp.deep, trackColor = bp.soft)
            Column(
                Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .verticalScroll(
                        rememberScrollState(
                            if (scrollToBottom) {
                                Int.MAX_VALUE
                            } else {
                                0
                            },
                        ),
                    ).padding(
                        start = ModalTokens.ContentSideInset,
                        end = ModalTokens.ContentSideInset,
                        top = ModalTokens.BodyTopInset,
                        bottom = ModalTokens.BodyBottomInset,
                    ),
                verticalArrangement = Arrangement.spacedBy(ModalTokens.BodySectionGap),
            ) {
                if (message.isNotBlank()) {
                    BioCard(
                        Modifier.fillMaxWidth(),
                        bp.soft,
                        padding = ModalTokens.FEEDBACK_PADDING,
                        radius = ModalTokens.FEEDBACK_RADIUS,
                    ) {
                        Bt(message, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, size = AppTypography.SIZE_12)
                    }
                }
                content()
            }
            footer()
        }
    }
}

@Composable
internal fun bioModalTitle(
    type: String,
    id: String,
    permanent: Boolean,
    full: Boolean,
    accessoryName: () -> String,
): String =
    when (type) {
        "tree-picker" -> stringResource(R.string.copy_cay_tren_trang_chu_76c8b5)
        "seed-picker" -> stringResource(R.string.copy_gieo_mot_mam_moi_2a80ed)
        "purchase" ->
            if (permanent) {
                stringResource(
                    R.string.copy_dung_cu_cham_soc_9f1ca9,
                )
            } else {
                stringResource(R.string.copy_them_vao_tui_a0e7dc)
            }
        "accessory" -> accessoryName()
        "plant" ->
            if (full) {
                stringResource(
                    R.string.copy_chua_co_o_trong_6abd67,
                )
            } else {
                stringResource(R.string.copy_gieo_mot_mam_xanh_776075)
            }
        "water-all" -> stringResource(R.string.copy_tuoi_ca_vuon_20a14a)
        "unlock" -> stringResource(R.string.copy_mo_o_0_01668e, id)
        "fertilizer-help" -> stringResource(R.string.copy_dung_phan_bon_79fd5f)
        "remove" -> stringResource(R.string.copy_don_cay_e3d410)
        "sell" -> stringResource(R.string.copy_ban_cay_5210c7)
        "archive" -> stringResource(R.string.copy_luu_tru_viec_50123f)
        "discard" -> stringResource(R.string.copy_bo_thay_doi_b07820)
        "ticket" -> stringResource(R.string.copy_mua_ve_bao_ve_acdfc5)
        "adjust" -> stringResource(R.string.copy_dieu_chinh_lich_bdb141)
        "permission" -> stringResource(R.string.copy_nhac_viec_tuy_chon_907252)
        "permission-choice" -> stringResource(R.string.copy_cho_phep_thong_bao_6c0308)
        "permission-settings" -> stringResource(R.string.copy_cai_dat_thong_bao_765600)
        "clear" -> stringResource(R.string.copy_xoa_du_lieu_8ce180)
        "clear-final" -> stringResource(R.string.copy_xac_nhan_lan_cuoi_8421a1)
        "recover" -> stringResource(R.string.copy_khoi_phuc_ban_an_toan_9361dd)
        "confirm-import" -> stringResource(R.string.copy_khoi_phuc_du_lieu_feaa4a)
        "license" -> stringResource(R.string.copy_giay_phep_nguon_mo_2ecf92)
        "focus-end" -> stringResource(R.string.copy_ket_thuc_phien_7ea116)
        else -> stringResource(R.string.copy_xac_nhan_1503b0)
    }
