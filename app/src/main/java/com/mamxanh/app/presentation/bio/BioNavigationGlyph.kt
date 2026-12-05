package com.mamxanh.app.presentation.bio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.design.AppDimensions
import com.mamxanh.app.core.components.design.bp

private const val ICON_VIEWPORT = 24f
private const val SELECTED_STROKE_WIDTH = 2.2f
private const val DEFAULT_STROKE_WIDTH = 1.7f

internal enum class BioNavigationIcon(
    val pathData: String,
) {
    Home("m3 10 9-7 9 7M5 9v11h5v-6h4v6h5V9"),
    Tasks("M8 4h12v17H4V4h4M8 2h8v5H8ZM8 12l2 2 5-5M8 18h8"),
    Garden("M12 20v-8M12 13C2 14 2 4 3 3c7 0 10 3 9 10Zm0 2c0-9 5-10 10-10 0 8-4 11-10 10Z"),
    Shop("M3 9h18l-2-6H5L3 9Zm1 0v12h16V9M9 21v-8h6v8M3 9c0 4 4 4 4 0 0 4 5 4 5 0 0 4 5 4 5 0 0 4 4 4 4 0"),
    Book("M12 5C7 2 3 3 3 3v16s5-1 9 2c4-3 9-2 9-2V3s-4-1-9 2Zm0 0v16"),
}

@Composable
internal fun BioNavigationGlyph(
    icon: BioNavigationIcon,
    selected: Boolean,
) {
    val path = remember(icon) { PathParser().parsePathString(icon.pathData).toPath() }
    val color = if (selected) bp.deep else bp.muted
    val strokeWidth = if (selected) SELECTED_STROKE_WIDTH else DEFAULT_STROKE_WIDTH
    Canvas(Modifier.size(AppDimensions.Dp21)) {
        scale(size.width / ICON_VIEWPORT, pivot = Offset.Zero) {
            drawPath(path, color, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Preview(showBackground = true, widthDp = 120, heightDp = 48)
@Composable
private fun BioNavigationIconStrokePreview() {
    Row(
        modifier = Modifier.fillMaxSize().background(bp.surface),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BioNavigationGlyph(BioNavigationIcon.Home, selected = false)
        BioNavigationGlyph(BioNavigationIcon.Home, selected = true)
    }
}
