package com.mamxanh.app.core.components.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.tooling.preview.Preview

/**
 * Balanced layered duotone botanical vector artwork (soft-ui-evolution style)
 * for all shop care items (watering cans, fertilizers) and tree decorations.
 */
@Composable
fun BioShopItemArtwork(
    id: String,
    modifier: Modifier = Modifier,
) {
    if (!hasCustomShopItemArtwork(id)) {
        Bi(accessoryIcon(id), size = AppIcons.SIZE_32)
        return
    }
    Canvas(modifier = modifier) {
        val unit = minOf(size.width, size.height) / 64f
        val ox = (size.width - 64f * unit) * 0.5f
        val oy = (size.height - 64f * unit) * 0.5f
        withTransform({
            translate(ox, oy)
            scale(unit, unit, pivot = Offset.Zero)
        }) {
            // Soft botanical ground shadow
            drawOval(
                color = Color(0x182D3C28),
                topLeft = Offset(14f, 52.4f),
                size = Size(36f, 7.2f),
            )
            when (id) {
                "can_basic" -> drawWateringCan(Color(0xFFA9C9A0), Color(0xFF7EA678), Color(0xFF3C5A3A), WateringCanAccent.NONE)
                "can_copper" -> drawWateringCan(Color(0xFFDF926A), Color(0xFFBD6B46), Color(0xFF6E3A23), WateringCanAccent.COPPER_DROP)
                "can_silver" -> drawWateringCan(Color(0xFFCFD9DF), Color(0xFF9FB0BC), Color(0xFF455866), WateringCanAccent.SILVER_DROP)
                "can_gold" -> drawWateringCan(Color(0xFFF2CA6B), Color(0xFFD29E3B), Color(0xFF6E4E15), WateringCanAccent.GOLD_SPARKLE)
                "fertilizer" -> drawFertilizerPouch(Color(0xFFE3CCA8), Color(0xFFC8AA7E), Color(0xFF634C32), Color(0xFFFBF4E6), 1)
                "fertilizer_rich" -> drawFertilizerPouch(Color(0xFFB9D8AE), Color(0xFF8CB880), Color(0xFF3A5A37), Color(0xFFF6FBF2), 2)
                "fertilizer_premium" -> drawFertilizerPouch(Color(0xFF77A88D), Color(0xFF4D7D65), Color(0xFF244738), Color(0xFFF5EFE0), 3)
                "tree_ribbon" -> drawRibbonBow()
                "tree_flowers" -> drawFlowerWreath()
                "tree_lantern" -> drawGardenLantern()
            }
        }
    }
}

fun hasCustomShopItemArtwork(id: String): Boolean =
    id in
        setOf(
            "can_basic",
            "can_copper",
            "can_silver",
            "can_gold",
            "fertilizer",
            "fertilizer_rich",
            "fertilizer_premium",
            "tree_ribbon",
            "tree_flowers",
            "tree_lantern",
        )

private enum class WateringCanAccent {
    NONE,
    COPPER_DROP,
    SILVER_DROP,
    GOLD_SPARKLE,
}

private fun DrawScope.drawWateringCan(
    body: Color,
    shade: Color,
    strokeColor: Color,
    accent: WateringCanAccent,
) {
    val outline = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val thinOutline = Stroke(width = 1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Rear handle
    val handle =
        Path().apply {
            moveTo(18f, 28f)
            cubicTo(10.5f, 28f, 10f, 38.5f, 18f, 41f)
        }
    drawPath(handle, strokeColor, style = Stroke(width = 2.5f, cap = StrokeCap.Round))

    // Spout
    val spout =
        Path().apply {
            moveTo(41f, 37f)
            lineTo(52.5f, 25.5f)
            lineTo(55.5f, 28.5f)
            lineTo(43.5f, 42f)
            close()
        }
    drawPath(spout, shade, style = Fill)
    drawPath(spout, strokeColor, style = thinOutline)

    // Sprinkler rose head
    withTransform({ rotate(-42f, pivot = Offset(55.2f, 25.5f)) }) {
        drawOval(body, topLeft = Offset(52f, 21f), size = Size(6.4f, 9f))
        drawOval(strokeColor, topLeft = Offset(52f, 21f), size = Size(6.4f, 9f), style = thinOutline)
    }

    // Top carry arch
    val topArch =
        Path().apply {
            moveTo(23f, 25f)
            cubicTo(23f, 18.5f, 38f, 18.5f, 38f, 25f)
        }
    drawPath(topArch, strokeColor, style = outline)

    // Main can body
    drawRoundRect(body, topLeft = Offset(18f, 25f), size = Size(25f, 26f), cornerRadius = CornerRadius(7f, 7f))
    // Lower shade band
    drawRoundRect(
        shade.copy(alpha = 0.65f),
        topLeft = Offset(19.2f, 41f),
        size = Size(22.6f, 9f),
        cornerRadius = CornerRadius(5.5f, 5.5f),
    )
    drawRoundRect(
        strokeColor,
        topLeft = Offset(18f, 25f),
        size = Size(25f, 26f),
        cornerRadius = CornerRadius(7f, 7f),
        style = outline,
    )

    // Soft vertical specular highlight
    drawLine(
        color = Color.White.copy(alpha = 0.58f),
        start = Offset(23f, 30.5f),
        end = Offset(23f, 38.5f),
        strokeWidth = 2.4f,
        cap = StrokeCap.Round,
    )

    when (accent) {
        WateringCanAccent.COPPER_DROP -> drawWaterDrop(56f, 35.5f, Color(0xFF7AB8D6), Color(0xFF3F6E87))
        WateringCanAccent.SILVER_DROP -> {
            drawWaterDrop(56f, 35.5f, Color(0xFF8DC6E8), Color(0xFF456D87))
            drawCircle(Color.White.copy(alpha = 0.45f), radius = 2.8f, center = Offset(30.5f, 34f))
        }
        WateringCanAccent.GOLD_SPARKLE -> drawSparkleStar(48f, 17.5f, 5f, Color(0xFFFFF2B8), Color(0xFF8A6216))
        WateringCanAccent.NONE -> Unit
    }
}

private fun DrawScope.drawWaterDrop(
    cx: Float,
    topY: Float,
    fill: Color,
    stroke: Color,
) {
    val drop =
        Path().apply {
            moveTo(cx, topY)
            cubicTo(cx + 3.2f, topY + 3.5f, cx + 3.2f, topY + 7.2f, cx, topY + 7.2f)
            cubicTo(cx - 3.2f, topY + 7.2f, cx - 3.2f, topY + 3.5f, cx, topY)
            close()
        }
    drawPath(drop, fill, style = Fill)
    drawPath(drop, stroke, style = Stroke(width = 1.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawSparkleStar(
    cx: Float,
    cy: Float,
    radius: Float,
    fill: Color,
    stroke: Color,
) {
    val inner = radius * 0.34f
    val star =
        Path().apply {
            moveTo(cx, cy - radius)
            lineTo(cx + inner, cy - inner)
            lineTo(cx + radius, cy)
            lineTo(cx + inner, cy + inner)
            lineTo(cx, cy + radius)
            lineTo(cx - inner, cy + inner)
            lineTo(cx - radius, cy)
            lineTo(cx - inner, cy - inner)
            close()
        }
    drawPath(star, fill, style = Fill)
    drawPath(star, stroke, style = Stroke(width = 1.2f, join = StrokeJoin.Round))
}

private fun DrawScope.drawFertilizerPouch(
    body: Color,
    shade: Color,
    strokeColor: Color,
    labelFill: Color,
    tier: Int,
) {
    val outline = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val thin = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Folded top flap
    val topFlap =
        Path().apply {
            moveTo(21f, 15f)
            lineTo(43f, 15f)
            lineTo(40f, 21f)
            lineTo(24f, 21f)
            close()
        }
    drawPath(topFlap, shade, style = Fill)
    drawPath(topFlap, strokeColor, style = thin)

    // Main pouch body
    drawRoundRect(body, topLeft = Offset(18f, 21f), size = Size(28f, 31f), cornerRadius = CornerRadius(7f, 7f))
    drawRoundRect(
        shade.copy(alpha = 0.62f),
        topLeft = Offset(19.2f, 42f),
        size = Size(25.6f, 8.8f),
        cornerRadius = CornerRadius(5.5f, 5.5f),
    )
    if (tier == 3) {
        drawLine(Color(0xFFE8BE62), Offset(19f, 24.2f), Offset(45f, 24.2f), strokeWidth = 2.8f)
    }
    drawRoundRect(
        strokeColor,
        topLeft = Offset(18f, 21f),
        size = Size(28f, 31f),
        cornerRadius = CornerRadius(7f, 7f),
        style = outline,
    )

    // Cream botanical label
    drawRoundRect(
        labelFill.copy(alpha = 0.88f),
        topLeft = Offset(22f, 28f),
        size = Size(20f, 14f),
        cornerRadius = CornerRadius(4f, 4f),
    )

    // Sprout emblem
    val leafFill =
        when (tier) {
            1 -> Color(0xFF75AB68)
            2 -> Color(0xFF5D9B59)
            else -> Color(0xFF4E8E6A)
        }
    val leafStroke = Color(0xFF2F5230)
    drawLine(leafStroke, Offset(32f, 39.5f), Offset(32f, 31f), strokeWidth = 1.8f, cap = StrokeCap.Round)
    val leftLeaf =
        Path().apply {
            moveTo(32f, 35.5f)
            cubicTo(28.5f, 31.5f, 25.5f, 32f, 26f, 34.5f)
            cubicTo(27.5f, 36.5f, 30f, 36.5f, 32f, 35.5f)
            close()
        }
    val rightLeaf =
        Path().apply {
            moveTo(32f, 34.2f)
            cubicTo(35.5f, 30.2f, 38.5f, 30.8f, 38f, 33.2f)
            cubicTo(36.5f, 35.2f, 34f, 35.2f, 32f, 34.2f)
            close()
        }
    drawPath(leftLeaf, leafFill, style = Fill)
    drawPath(leftLeaf, leafStroke, style = Stroke(width = 1.4f, join = StrokeJoin.Round))
    drawPath(rightLeaf, leafFill, style = Fill)
    drawPath(rightLeaf, leafStroke, style = Stroke(width = 1.4f, join = StrokeJoin.Round))

    if (tier == 2) {
        drawCircle(Color(0xFFE2A44F), radius = 2f, center = Offset(25f, 46.2f))
        drawCircle(Color(0xFFE2A44F), radius = 2f, center = Offset(39f, 46.2f))
    } else if (tier == 3) {
        drawSparkleStar(50.5f, 18.5f, 4.2f, Color(0xFFF6D478), Color(0xFF7A5A16))
    }
}

private fun DrawScope.drawRibbonBow() {
    val fill = Color(0xFFF3A8BA)
    val shade = Color(0xFFD97791)
    val knotFill = Color(0xFFE889A1)
    val strokeColor = Color(0xFF703347)
    val outline = Stroke(width = 2.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    val leftTail =
        Path().apply {
            moveTo(27f, 33f)
            lineTo(18f, 50f)
            lineTo(24f, 47f)
            lineTo(28f, 52f)
            lineTo(31f, 36f)
            close()
        }
    val rightTail =
        Path().apply {
            moveTo(37f, 33f)
            lineTo(46f, 50f)
            lineTo(40f, 47f)
            lineTo(36f, 52f)
            lineTo(33f, 36f)
            close()
        }
    drawPath(leftTail, shade, style = Fill)
    drawPath(leftTail, strokeColor, style = outline)
    drawPath(rightTail, shade, style = Fill)
    drawPath(rightTail, strokeColor, style = outline)

    val leftLoop =
        Path().apply {
            moveTo(32f, 30f)
            cubicTo(23f, 19f, 11f, 21f, 12f, 31f)
            cubicTo(13f, 39f, 24f, 38f, 32f, 33f)
            close()
        }
    val rightLoop =
        Path().apply {
            moveTo(32f, 30f)
            cubicTo(41f, 19f, 53f, 21f, 52f, 31f)
            cubicTo(51f, 39f, 40f, 38f, 32f, 33f)
            close()
        }
    drawPath(leftLoop, fill, style = Fill)
    drawPath(leftLoop, strokeColor, style = outline)
    drawPath(rightLoop, fill, style = Fill)
    drawPath(rightLoop, strokeColor, style = outline)

    drawCircle(knotFill, radius = 5.2f, center = Offset(32f, 31.5f))
    drawCircle(strokeColor, radius = 5.2f, center = Offset(32f, 31.5f), style = outline)

    val sheen =
        Path().apply {
            moveTo(19f, 27f)
            cubicTo(22f, 25f, 25f, 26f, 27f, 28f)
        }
    drawPath(sheen, Color.White.copy(alpha = 0.55f), style = Stroke(width = 2f, cap = StrokeCap.Round))
}

private fun DrawScope.drawFlowerWreath() {
    val ringCenter = Offset(32f, 32f)
    drawCircle(Color(0xFF84B678), radius = 16f, center = ringCenter, style = Stroke(width = 6f))
    drawCircle(Color(0xFF3E5F39), radius = 16f, center = ringCenter, style = Stroke(width = 2f))

    fun blossom(
        cx: Float,
        cy: Float,
        petalColor: Color,
        petalStroke: Color,
        centerColor: Color,
    ) {
        val c = Offset(cx, cy)
        drawCircle(petalColor, radius = 5.6f, center = c)
        drawCircle(petalStroke, radius = 5.6f, center = c, style = Stroke(width = 1.8f))
        drawCircle(centerColor, radius = 2.2f, center = c)
    }
    blossom(32f, 15.5f, Color(0xFFFFF3D2), Color(0xFF6E5228), Color(0xFFE09438))
    blossom(48f, 31.5f, Color(0xFFF8CBD4), Color(0xFF753E4D), Color(0xFFE09438))
    blossom(32f, 48f, Color(0xFFF6DC84), Color(0xFF6E5228), Color(0xFFD47E28))
    blossom(16f, 31.5f, Color(0xFFFFF3D2), Color(0xFF6E5228), Color(0xFFE09438))
}

private fun DrawScope.drawGardenLantern() {
    val bronzeFill = Color(0xFF6F5646)
    val bronzeStroke = Color(0xFF423127)
    val lanternStroke = Color(0xFF5E493C)
    val outline = Stroke(width = 2.0f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Soft warm glow halo
    drawCircle(Color(0x52FBE2A4), radius = 20f, center = Offset(32f, 33f))

    // Hanging cord
    drawLine(lanternStroke, Offset(32f, 10f), Offset(32f, 16f), strokeWidth = 2.4f, cap = StrokeCap.Round)

    // Top cap
    drawRoundRect(bronzeFill, topLeft = Offset(24f, 16f), size = Size(16f, 4.5f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(
        bronzeStroke,
        topLeft = Offset(24f, 16f),
        size = Size(16f, 4.5f),
        cornerRadius = CornerRadius(2f, 2f),
        style = Stroke(width = 1.8f),
    )

    // Glowing lantern body
    drawRoundRect(Color(0xFFF9C97B), topLeft = Offset(20f, 20.5f), size = Size(24f, 24f), cornerRadius = CornerRadius(10f, 10f))
    drawOval(Color(0xCCFDE4A8), topLeft = Offset(26f, 21.5f), size = Size(12f, 22f))
    drawOval(Color(0xCCC98A3C), topLeft = Offset(26f, 21.5f), size = Size(12f, 22f), style = Stroke(width = 1.4f))
    drawRoundRect(
        lanternStroke,
        topLeft = Offset(20f, 20.5f),
        size = Size(24f, 24f),
        cornerRadius = CornerRadius(10f, 10f),
        style = outline,
    )

    // Base cap
    drawRoundRect(bronzeFill, topLeft = Offset(25f, 44.5f), size = Size(14f, 4f), cornerRadius = CornerRadius(2f, 2f))
    drawRoundRect(
        bronzeStroke,
        topLeft = Offset(25f, 44.5f),
        size = Size(14f, 4f),
        cornerRadius = CornerRadius(2f, 2f),
        style = Stroke(width = 1.8f),
    )

    // Warm crimson tassel
    val tasselColor = Color(0xFFC45C4B)
    drawLine(tasselColor, Offset(32f, 48.5f), Offset(32f, 54f), strokeWidth = 2f, cap = StrokeCap.Round)
    drawLine(tasselColor, Offset(29.5f, 51f), Offset(32f, 54f), strokeWidth = 1.9f, cap = StrokeCap.Round)
    drawLine(tasselColor, Offset(34.5f, 51f), Offset(32f, 54f), strokeWidth = 1.9f, cap = StrokeCap.Round)
}

@Preview(name = "Shop & Decoration Item Artwork Gallery", showBackground = true, widthDp = 360)
@Composable
private fun BioShopItemArtworkPreview() {
    Column(Modifier.padding(AppDimensions.Dp16), verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp12)) {
        Row(horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp12)) {
            BioShopItemArtwork("can_basic", Modifier.size(AppDimensions.Dp64))
            BioShopItemArtwork("can_copper", Modifier.size(AppDimensions.Dp64))
            BioShopItemArtwork("can_silver", Modifier.size(AppDimensions.Dp64))
            BioShopItemArtwork("can_gold", Modifier.size(AppDimensions.Dp64))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp12)) {
            BioShopItemArtwork("fertilizer", Modifier.size(AppDimensions.Dp64))
            BioShopItemArtwork("fertilizer_rich", Modifier.size(AppDimensions.Dp64))
            BioShopItemArtwork("fertilizer_premium", Modifier.size(AppDimensions.Dp64))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp12)) {
            BioShopItemArtwork("tree_ribbon", Modifier.size(AppDimensions.Dp64))
            BioShopItemArtwork("tree_flowers", Modifier.size(AppDimensions.Dp64))
            BioShopItemArtwork("tree_lantern", Modifier.size(AppDimensions.Dp64))
        }
    }
}
