package com.mamxanh.app.feature.tree.presentation.ui.accessory

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.design.*
import com.mamxanh.app.feature.tree.domain.repository.AccessorySnapshot
import com.mamxanh.app.feature.tree.domain.repository.AccessoryTree
import com.mamxanh.core.ui.R
import com.mamxanh.shared.model.gardenCosmetics

@Composable
fun BioAccessoryDialog(
    id: String,
    price: Int,
    state: AccessoryState,
    blocked: Boolean,
    onSelect: (String) -> Unit,
    onEquip: () -> Unit,
    onBuy: () -> Unit,
) {
    val trees = state.snapshot.trees
    val living = trees.filter { it.living }
    val target = state.target
    val owned = state.snapshot.owns(id)
    val coins = state.snapshot.coins
    val equipping = state.pending == AccessoryAction.Equip
    val buying = state.pending == AccessoryAction.Buy
    Box(
        Modifier
            .fillMaxWidth()
            .height(
                AppDimensions.Dp135,
            ).background(
                Brush.linearGradient(listOf(AppColors.White.copy(alpha = AppOpacity.VALUE_6), bp.soft)),
                bioShape(AppRadii.VALUE_20),
            ).border(AppDimensions.Dp1, AppColors.White.copy(alpha = AppOpacity.VALUE_6), bioShape(AppRadii.VALUE_20)),
        contentAlignment = Alignment.Center,
    ) {
        BioShopItemArtwork(id, Modifier.size(AppDimensions.Dp108))
        BioTag(
            if (owned) {
                stringResource(
                    R.string.copy_da_so_huu_822625,
                )
            } else {
                stringResource(R.string.copy_0_xu_251e68, price)
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(AppDimensions.Dp12),
        )
    }
    if (living.isNotEmpty()) {
        BioSelect(
            stringResource(R.string.copy_deo_cho_cay_afc821),
            living.map {
                it.id to
                    it.name
            },
            target?.id.orEmpty(),
            onSelect = onSelect,
        )
    } else if (!state.loading) {
        Bt(
            stringResource(R.string.copy_gieo_mot_cay_truoc_khi_deo_phu_kien_a3a9b9),
            size = AppTypography.SIZE_12,
            tint = bp.muted,
        )
    }
    val other = trees.firstOrNull { it.decoration == id && it.id != target?.id }
    if (other != null &&
        owned
    ) {
        Bt(
            stringResource(R.string.copy_chuyen_tu_0_khong_mat_them_xu_c8b60f, other.name),
            size = AppTypography.SIZE_12,
            tint = bp.muted,
        )
    }
    Bt(
        stringResource(R.string.copy_chi_trang_tri_khong_thay_doi_toc_do_lon_c1bae1),
        size = AppTypography.SIZE_12,
        tint = bp.muted,
    )
    if (!state.loading &&
        !owned &&
        coins < price
    ) {
        BioError(
            stringResource(
                R.string.copy_can_them_0_xu_d7d41b,
                price - coins,
            ),
        )
    }
    val using = target?.decoration == id
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp10)) {
        BioButton(
            if (equipping) {
                stringResource(if (owned) R.string.shop_equipping_accessory else R.string.copy_dang_mua_c2f9ae)
            } else if (using) {
                stringResource(R.string.copy_dang_dung_275ca2)
            } else if (owned) {
                stringResource(R.string.copy_deo_cho_cay_afc821)
            } else {
                stringResource(R.string.copy_mua_deo_d9c74d)
            },
            onEquip,
            Modifier.fillMaxWidth(),
            enabled = !blocked && state.canEquip(price),
        )
        if (!owned) {
            val buyLabel =
                if (buying) R.string.copy_dang_mua_c2f9ae else R.string.copy_chi_mua_vao_tui_cbc02d
            BioButton(stringResource(buyLabel), onBuy, Modifier.fillMaxWidth(), secondary = true, enabled = !blocked && state.canBuy(price))
        }
    }
}

@Preview(name = "Tree accessory checkout", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Tree accessory checkout", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioAccessoryDialogPreview() {
    syncBioPreviewLanguage()
    val item = gardenCosmetics.first { it.id == "tree_ribbon" }
    val tree = AccessoryTree("1", item.name, "", living = true)
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp12)) {
        BioAccessoryDialog(
            id = item.id,
            price = item.price,
            state =
                AccessoryState(
                    sku = item.id,
                    selected = tree.id,
                    snapshot = AccessorySnapshot(trees = listOf(tree), coins = 620),
                    loading = false,
                ),
            blocked = false,
            onSelect = {},
            onEquip = {},
            onBuy = {},
        )
    }
}
