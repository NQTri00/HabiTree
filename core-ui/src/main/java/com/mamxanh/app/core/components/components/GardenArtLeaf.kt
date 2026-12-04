package com.mamxanh.app.core.components.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import com.mamxanh.app.core.components.design.AppColors

internal fun DrawScope.leaf(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    color: Color = AppColors.LeafGreen,
    angle: Float = 0f,
) {
    rotate(angle, Offset(x, y)) {
        val p =
            Path().apply {
                moveTo(x, y)
                cubicTo(x - width * .6f, y - height * .25f, x - width * .75f, y - height, x, y - height)
                cubicTo(x + width * .75f, y - height, x + width * .6f, y - height * .25f, x, y)
            }
        drawPath(p, Brush.verticalGradient(listOf(AppColors.SwatchFFBED45B, color), y - height, y))
    }
}
