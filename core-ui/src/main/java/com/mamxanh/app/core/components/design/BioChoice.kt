package com.mamxanh.app.core.components.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.core.ui.R

@Composable
fun BioChoice(
    title: String,
    subtitle: String,
    species: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: String = "next",
    stage: Int = 0,
    stages: Int = 0,
    seedPreview: Boolean = false,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(
                min = AppDimensions.Dp76,
            ).background(
                if (selected)bp.soft else bp.surface,
                bioShape(AppRadii.VALUE_16),
            ).border(
                AppDimensions.Dp1,
                if (selected)bp.deep else bp.line,
                bioShape(AppRadii.VALUE_16),
            ).clickable(onClick = onClick)
            .padding(AppDimensions.Dp12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp12),
    ) {
        if (seedPreview) {
            Box(
                Modifier.size(AppDimensions.Dp50).background(bp.soft, bioShape(AppRadii.VALUE_12)),
                contentAlignment = Alignment.Center,
            ) {
                BioSeedPreviewArtwork(species, Modifier.fillMaxSize())
            }
        } else {
            BioPlant(species, Modifier.size(AppDimensions.Dp50), stage = stage, stages = stages)
        }
        Column(Modifier.weight(1f)) {
            Bt(title, size = AppTypography.SIZE_13, semi = true)
            Spacer(Modifier.height(AppDimensions.Dp3))
            Bt(subtitle, size = AppTypography.SIZE_11, tint = bp.muted)
        }
        Bi(if (selected)"check"else icon, size = AppIcons.SIZE_18)
    }
}

@Preview(name = "Plant choice rows", widthDp = 335, showBackground = true, locale = "en")
@Preview(name = "Plant choice rows", widthDp = 335, showBackground = true, locale = "vi")
@Composable
private fun BioChoicePreview() {
    syncBioPreviewLanguage()
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp8)) {
        BioChoice(
            stringResource(R.string.copy_dao_hong_xuan_c2fd99),
            stringResource(R.string.copy_giai_doan_0_1_c0a0f8, 4, 9),
            "cherry",
            selected = true,
            onClick = {},
        )
        BioChoice(
            stringResource(R.string.copy_sen_da_ngoc_aba46f),
            stringResource(R.string.copy_giai_doan_0_1_c0a0f8, 1, 5),
            "succulent",
            selected = false,
            onClick = {},
        )
    }
}
