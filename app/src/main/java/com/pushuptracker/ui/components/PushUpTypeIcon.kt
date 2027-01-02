package com.pushuptracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private data class TypeVisualStyle(
    val key: String,
    val accentColor: Color
)

private fun resolveTypeStyle(typeName: String): TypeVisualStyle {
    return when (typeName.trim().lowercase()) {
        "standard" -> TypeVisualStyle("standard", Color(0xFFA3E635))       // Volt Lime
        "wide" -> TypeVisualStyle("wide", Color(0xFF22D3EE))               // Steel Cyan
        "diamond" -> TypeVisualStyle("diamond", Color(0xFF818CF8))         // Electric Indigo
        "close-grip", "close grip" -> TypeVisualStyle("close", Color(0xFF38BDF8)) // Sky Blue
        "incline" -> TypeVisualStyle("incline", Color(0xFF34D399))         // Emerald Mint
        "decline" -> TypeVisualStyle("decline", Color(0xFFFB923C))         // Forge Orange
        "knee" -> TypeVisualStyle("knee", Color(0xFF2DD4BF))               // Teal
        "pike" -> TypeVisualStyle("pike", Color(0xFFC084FC))               // Violet
        "archer" -> TypeVisualStyle("archer", Color(0xFFFACC15))           // Amber Gold
        "clap" -> TypeVisualStyle("clap", Color(0xFFF97316))               // Flame Orange
        "hindu" -> TypeVisualStyle("hindu", Color(0xFFFB7185))             // Coral Red
        "spiderman" -> TypeVisualStyle("spiderman", Color(0xFF4ADE80))     // Neon Green
        "one-arm", "one arm" -> TypeVisualStyle("onearm", Color(0xFFFBBF24)) // Gold
        "pseudo planche" -> TypeVisualStyle("planche", Color(0xFFA78BFA))  // Bright Purple
        else -> TypeVisualStyle("custom", Color(0xFF94A3B8))               // Slate Steel
    }
}

/**
 * Crisp, custom Canvas-drawn badge icon unique to each of the 14 push-up types
 * plus a clean athletic emblem for custom user types.
 */
@Composable
fun PushUpTypeIcon(
    typeName: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    val style = resolveTypeStyle(typeName)
    val accent = style.accentColor
    val cornerRadius = (size * 0.28f)

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(accent.copy(alpha = 0.16f))
            .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.68f)) {
            val w = this.size.width
            val h = this.size.height
            val strokeWidth = w * 0.11f
            val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val thinStroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)

            when (style.key) {
                "standard" -> drawStandardPushUp(w, h, accent, stroke, thinStroke)
                "wide" -> drawWideIcon(w, h, accent, stroke)
                "diamond" -> drawDiamondIcon(w, h, accent, stroke)
                "close" -> drawCloseGripIcon(w, h, accent, stroke)
                "incline" -> drawInclineIcon(w, h, accent, stroke, thinStroke)
                "decline" -> drawDeclineIcon(w, h, accent, stroke, thinStroke)
                "knee" -> drawKneeIcon(w, h, accent, stroke, thinStroke)
                "pike" -> drawPikeIcon(w, h, accent, stroke)
                "archer" -> drawArcherIcon(w, h, accent, stroke)
                "clap" -> drawClapIcon(w, h, accent, stroke, thinStroke)
                "hindu" -> drawHinduWaveIcon(w, h, accent, stroke)
                "spiderman" -> drawSpidermanIcon(w, h, accent, stroke)
                "onearm" -> drawOneArmStarIcon(w, h, accent, stroke)
                "planche" -> drawPlancheIcon(w, h, accent, stroke, thinStroke)
                else -> drawCustomDumbbellIcon(w, h, accent, stroke)
            }
        }
    }
}

private fun DrawScope.drawStandardPushUp(w: Float, h: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Floor line
    drawLine(c.copy(alpha = 0.55f), Offset(w * 0.08f, h * 0.80f), Offset(w * 0.92f, h * 0.80f), strokeWidth = thin.width, cap = StrokeCap.Round)
    // Body plank
    drawLine(c, Offset(w * 0.15f, h * 0.62f), Offset(w * 0.72f, h * 0.36f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    // Head
    drawCircle(c, radius = w * 0.11f, center = Offset(w * 0.83f, h * 0.28f))
    // Supporting arm
    drawLine(c, Offset(w * 0.68f, h * 0.39f), Offset(w * 0.76f, h * 0.72f), strokeWidth = stroke.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawWideIcon(w: Float, h: Float, c: Color, stroke: Stroke) {
    // Wide outward arrows
    val left = Path().apply {
        moveTo(w * 0.28f, h * 0.28f); lineTo(w * 0.08f, h * 0.50f); lineTo(w * 0.28f, h * 0.72f)
    }
    val right = Path().apply {
        moveTo(w * 0.72f, h * 0.28f); lineTo(w * 0.92f, h * 0.50f); lineTo(w * 0.72f, h * 0.72f)
    }
    drawPath(left, c, style = stroke)
    drawPath(right, c, style = stroke)
    drawLine(c, Offset(w * 0.14f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), strokeWidth = stroke.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawDiamondIcon(w: Float, h: Float, c: Color, stroke: Stroke) {
    val diamond = Path().apply {
        moveTo(w * 0.50f, h * 0.12f)
        lineTo(w * 0.86f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.88f)
        lineTo(w * 0.14f, h * 0.50f)
        close()
    }
    drawPath(diamond, c, style = stroke)
    drawCircle(c, radius = w * 0.09f, center = Offset(w * 0.50f, h * 0.50f))
}

private fun DrawScope.drawCloseGripIcon(w: Float, h: Float, c: Color, stroke: Stroke) {
    // Inward arrows showing narrow grip
    val left = Path().apply {
        moveTo(w * 0.16f, h * 0.28f); lineTo(w * 0.36f, h * 0.50f); lineTo(w * 0.16f, h * 0.72f)
    }
    val right = Path().apply {
        moveTo(w * 0.84f, h * 0.28f); lineTo(w * 0.64f, h * 0.50f); lineTo(w * 0.84f, h * 0.72f)
    }
    drawPath(left, c, style = stroke)
    drawPath(right, c, style = stroke)
    drawLine(c, Offset(w * 0.50f, h * 0.24f), Offset(w * 0.50f, h * 0.76f), strokeWidth = stroke.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawInclineIcon(w: Float, h: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Elevated box on right
    drawLine(c.copy(alpha = 0.6f), Offset(w * 0.64f, h * 0.56f), Offset(w * 0.92f, h * 0.56f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(c.copy(alpha = 0.6f), Offset(w * 0.88f, h * 0.56f), Offset(w * 0.88f, h * 0.84f), strokeWidth = thin.width, cap = StrokeCap.Round)
    // Upward body line
    drawLine(c, Offset(w * 0.14f, h * 0.78f), Offset(w * 0.64f, h * 0.28f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawCircle(c, radius = w * 0.10f, center = Offset(w * 0.74f, h * 0.19f))
    drawLine(c, Offset(w * 0.58f, h * 0.34f), Offset(w * 0.70f, h * 0.53f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawDeclineIcon(w: Float, h: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Elevated box on left (feet raised)
    drawLine(c.copy(alpha = 0.6f), Offset(w * 0.08f, h * 0.52f), Offset(w * 0.34f, h * 0.52f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(c.copy(alpha = 0.6f), Offset(w * 0.12f, h * 0.52f), Offset(w * 0.12f, h * 0.82f), strokeWidth = thin.width, cap = StrokeCap.Round)
    // Downward body line
    drawLine(c, Offset(w * 0.24f, h * 0.44f), Offset(w * 0.76f, h * 0.68f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawCircle(c, radius = w * 0.10f, center = Offset(w * 0.84f, h * 0.62f))
    drawLine(c, Offset(w * 0.68f, h * 0.64f), Offset(w * 0.72f, h * 0.84f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawKneeIcon(w: Float, h: Float, c: Color, stroke: Stroke, thin: Stroke) {
    drawLine(c.copy(alpha = 0.55f), Offset(w * 0.08f, h * 0.80f), Offset(w * 0.92f, h * 0.80f), strokeWidth = thin.width, cap = StrokeCap.Round)
    // Bent knee leg + torso
    val p = Path().apply {
        moveTo(w * 0.16f, h * 0.62f)
        lineTo(w * 0.32f, h * 0.74f)
        lineTo(w * 0.68f, h * 0.36f)
    }
    drawPath(p, c, style = stroke)
    drawCircle(c, radius = w * 0.10f, center = Offset(w * 0.80f, h * 0.28f))
    drawLine(c, Offset(w * 0.64f, h * 0.40f), Offset(w * 0.72f, h * 0.74f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawPikeIcon(w: Float, h: Float, c: Color, stroke: Stroke) {
    // Inverted V shape
    val pike = Path().apply {
        moveTo(w * 0.14f, h * 0.80f)
        lineTo(w * 0.50f, h * 0.18f)
        lineTo(w * 0.86f, h * 0.80f)
    }
    drawPath(pike, c, style = stroke)
    drawCircle(c, radius = w * 0.09f, center = Offset(w * 0.72f, h * 0.42f))
}

private fun DrawScope.drawArcherIcon(w: Float, h: Float, c: Color, stroke: Stroke) {
    // Bow & arrow athletic line
    val arrow = Path().apply {
        moveTo(w * 0.14f, h * 0.82f)
        lineTo(w * 0.82f, h * 0.18f)
        moveTo(w * 0.56f, h * 0.18f)
        lineTo(w * 0.82f, h * 0.18f)
        lineTo(w * 0.82f, h * 0.44f)
    }
    drawPath(arrow, c, style = stroke)
    drawLine(c.copy(alpha = 0.7f), Offset(w * 0.22f, h * 0.30f), Offset(w * 0.70f, h * 0.78f), strokeWidth = stroke.width * 0.8f, cap = StrokeCap.Round)
}

private fun DrawScope.drawClapIcon(w: Float, h: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Explosive lightning / burst lines
    drawLine(c, Offset(w * 0.50f, h * 0.10f), Offset(w * 0.50f, h * 0.30f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(c, Offset(w * 0.18f, h * 0.26f), Offset(w * 0.32f, h * 0.40f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(c, Offset(w * 0.82f, h * 0.26f), Offset(w * 0.68f, h * 0.40f), strokeWidth = thin.width, cap = StrokeCap.Round)
    // Two hands clapping chevron
    val clap = Path().apply {
        moveTo(w * 0.22f, h * 0.80f)
        lineTo(w * 0.46f, h * 0.48f)
        moveTo(w * 0.78f, h * 0.80f)
        lineTo(w * 0.54f, h * 0.48f)
    }
    drawPath(clap, c, style = stroke)
}

private fun DrawScope.drawHinduWaveIcon(w: Float, h: Float, c: Color, stroke: Stroke) {
    // Flowing dive-bomber wave arc
    val wave = Path().apply {
        moveTo(w * 0.10f, h * 0.72f)
        cubicTo(w * 0.28f, h * 0.12f, w * 0.48f, h * 0.12f, w * 0.54f, h * 0.52f)
        cubicTo(w * 0.60f, h * 0.86f, w * 0.76f, h * 0.66f, w * 0.90f, h * 0.24f)
    }
    drawPath(wave, c, style = stroke)
}

private fun DrawScope.drawSpidermanIcon(w: Float, h: Float, c: Color, stroke: Stroke) {
    // Dynamic staggered knee/web cross emblem
    drawLine(c, Offset(w * 0.50f, h * 0.12f), Offset(w * 0.50f, h * 0.88f), strokeWidth = stroke.width * 0.8f, cap = StrokeCap.Round)
    drawLine(c, Offset(w * 0.14f, h * 0.30f), Offset(w * 0.86f, h * 0.70f), strokeWidth = stroke.width * 0.8f, cap = StrokeCap.Round)
    drawLine(c, Offset(w * 0.86f, h * 0.30f), Offset(w * 0.14f, h * 0.70f), strokeWidth = stroke.width * 0.8f, cap = StrokeCap.Round)
    drawCircle(c, radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.50f))
}

private fun DrawScope.drawOneArmStarIcon(w: Float, h: Float, c: Color, stroke: Stroke) {
    // Bold vertical power pillar + "1" chevron
    drawLine(c, Offset(w * 0.50f, h * 0.16f), Offset(w * 0.50f, h * 0.82f), strokeWidth = stroke.width * 1.15f, cap = StrokeCap.Round)
    val top = Path().apply {
        moveTo(w * 0.32f, h * 0.34f)
        lineTo(w * 0.50f, h * 0.16f)
    }
    drawPath(top, c, style = stroke)
    drawLine(c, Offset(w * 0.30f, h * 0.82f), Offset(w * 0.70f, h * 0.82f), strokeWidth = stroke.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawPlancheIcon(w: Float, h: Float, c: Color, stroke: Stroke, thin: Stroke) {
    // Horizontal levitating body with forward-lean arms
    drawLine(c.copy(alpha = 0.5f), Offset(w * 0.12f, h * 0.82f), Offset(w * 0.88f, h * 0.82f), strokeWidth = thin.width, cap = StrokeCap.Round)
    drawLine(c, Offset(w * 0.14f, h * 0.36f), Offset(w * 0.76f, h * 0.36f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawCircle(c, radius = w * 0.09f, center = Offset(w * 0.86f, h * 0.32f))
    // Forward angled arm
    drawLine(c, Offset(w * 0.62f, h * 0.38f), Offset(w * 0.50f, h * 0.76f), strokeWidth = thin.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawCustomDumbbellIcon(w: Float, h: Float, c: Color, stroke: Stroke) {
    drawLine(c, Offset(w * 0.22f, h * 0.50f), Offset(w * 0.78f, h * 0.50f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(c, Offset(w * 0.22f, h * 0.28f), Offset(w * 0.22f, h * 0.72f), strokeWidth = stroke.width * 1.1f, cap = StrokeCap.Round)
    drawLine(c, Offset(w * 0.78f, h * 0.28f), Offset(w * 0.78f, h * 0.72f), strokeWidth = stroke.width * 1.1f, cap = StrokeCap.Round)
}

