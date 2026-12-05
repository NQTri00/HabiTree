package com.mamxanh.app.feature.tasks.presentation.ui.engagement

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.Deep
import com.mamxanh.app.core.components.design.AppDimensions
import com.mamxanh.app.core.components.design.AppTypography
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey

@Composable
internal fun EngagementHeader(
    route: String,
    onBack: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().padding(horizontal = AppDimensions.Dp8), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Text("‹", fontSize = AppTypography.Sp24, color = Deep) }
        Text(
            when (route) {
                "FOCUS" -> AppText.text(TextKey.CopyTapTrung964002)
                "TEMPLATES" -> AppText.text(TextKey.CopyViecMau535dc1)
                "REVIEW" -> AppText.text(TextKey.CopyNhinLaiTuanFf3f0c)
                "REST" -> AppText.text(TextKey.CopyLichNghi588c3f)
                "ACHIEVEMENTS" -> AppText.text(TextKey.CopyDauMocDffd66)
                "TIMELINE" -> AppText.text(TextKey.CopyKyNiemE3e113)
                "SETTINGS" -> AppText.text(TextKey.CopyTuyChon598c1b)
                "INSIGHTS" -> AppText.text(TextKey.CopyNhipThoiQuen1b8324)
                else -> AppText.text(TextKey.CopyHanhTrinh566b59)
            },
            color = Deep,
            fontSize = AppTypography.Sp15,
            lineHeight = AppTypography.Sp20,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun EngagementHeaderPreview() {
    EngagementHeader(route = "REVIEW", onBack = {})
}
