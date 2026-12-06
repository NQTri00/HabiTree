package com.mamxanh.app.core.components.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun BioChoice(
    title: String,
    subtitle: String,
    species: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: String = "next",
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
        BioPlant(species, Modifier.size(AppDimensions.Dp50))
        Column(Modifier.weight(1f)) {
            Bt(title, size = AppTypography.SIZE_13, semi = true)
            Spacer(Modifier.height(AppDimensions.Dp3))
            Bt(subtitle, size = AppTypography.SIZE_11, tint = bp.muted)
        }
        Bi(if (selected)"check"else icon, size = AppIcons.SIZE_18)
    }
}
