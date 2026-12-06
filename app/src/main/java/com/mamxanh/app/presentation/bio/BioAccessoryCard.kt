package com.mamxanh.app.presentation.bio

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.design.AppDimensions
import com.mamxanh.app.core.components.design.BioAccessoryCard

@Preview(name = "Tree accessory", widthDp = 335, showBackground = true)
@Composable
private fun BioAccessoryCardPreview() {
    val world = rememberBioPreviewWorld()
    val item = world.accessories.first()
    BioTheme(world, "1") {
        Box(Modifier.padding(AppDimensions.Dp16)) {
            BioAccessoryCard(item.s("id"), item.s("name"), item.i("price"), false, false, Modifier) {}
        }
    }
}
