package com.secretsanta.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun DrawnChristmasTree(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val treeGreen = Color(0xFF1E6B43)
        val treeDark = Color(0xFF145332)
        val trunkBrown = Color(0xFF78350F)
        val ornamentRed = Color(0xFFB91C1C)
        val starGold = Color(0xFFF59E0B)

        // Trunk
        drawRoundRect(
            color = trunkBrown,
            topLeft = Offset(w * 0.42f, h * 0.80f),
            size = Size(w * 0.16f, h * 0.16f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Bottom tier
        val bottom = Path().apply {
            moveTo(w * 0.50f, h * 0.42f)
            lineTo(w * 0.10f, h * 0.82f)
            lineTo(w * 0.90f, h * 0.82f)
            close()
        }
        drawPath(bottom, color = treeDark)

        // Middle tier
        val middle = Path().apply {
            moveTo(w * 0.50f, h * 0.25f)
            lineTo(w * 0.18f, h * 0.58f)
            lineTo(w * 0.82f, h * 0.58f)
            close()
        }
        drawPath(middle, color = treeGreen)

        // Top tier
        val top = Path().apply {
            moveTo(w * 0.50f, h * 0.10f)
            lineTo(w * 0.28f, h * 0.36f)
            lineTo(w * 0.72f, h * 0.36f)
            close()
        }
        drawPath(top, color = Color(0xFF237A4B))

        // Star on top
        drawCircle(color = starGold, radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.08f))

        // Simple ornaments
        val r = w * 0.042f
        drawCircle(color = ornamentRed, radius = r, center = Offset(w * 0.43f, h * 0.29f))
        drawCircle(color = starGold, radius = r * 0.85f, center = Offset(w * 0.58f, h * 0.44f))
        drawCircle(color = ornamentRed, radius = r, center = Offset(w * 0.36f, h * 0.51f))
        drawCircle(color = ornamentRed, radius = r, center = Offset(w * 0.65f, h * 0.70f))
        drawCircle(color = starGold, radius = r * 0.85f, center = Offset(w * 0.34f, h * 0.72f))
    }
}

@Composable
fun PeekingBlackCat(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val fur = Color(0xFF18181B)
        val innerEar = Color(0xFFFDA4AF)
        val eyeGold = Color(0xFFFACC15)

        // Left ear
        val leftEar = Path().apply {
            moveTo(w * 0.20f, h * 0.42f)
            lineTo(w * 0.22f, h * 0.08f)
            lineTo(w * 0.42f, h * 0.28f)
            close()
        }
        drawPath(leftEar, color = fur)

        // Right ear
        val rightEar = Path().apply {
            moveTo(w * 0.80f, h * 0.42f)
            lineTo(w * 0.78f, h * 0.08f)
            lineTo(w * 0.58f, h * 0.28f)
            close()
        }
        drawPath(rightEar, color = fur)

        // Inner ears
        val leftInner = Path().apply {
            moveTo(w * 0.24f, h * 0.36f)
            lineTo(w * 0.25f, h * 0.16f)
            lineTo(w * 0.37f, h * 0.29f)
            close()
        }
        drawPath(leftInner, color = innerEar)

        val rightInner = Path().apply {
            moveTo(w * 0.76f, h * 0.36f)
            lineTo(w * 0.75f, h * 0.16f)
            lineTo(w * 0.63f, h * 0.29f)
            close()
        }
        drawPath(rightInner, color = innerEar)

        // Head
        drawOval(
            color = fur,
            topLeft = Offset(w * 0.16f, h * 0.24f),
            size = Size(w * 0.68f, h * 0.62f)
        )

        // Eyes
        drawCircle(color = eyeGold, radius = w * 0.075f, center = Offset(w * 0.38f, h * 0.52f))
        drawCircle(color = eyeGold, radius = w * 0.075f, center = Offset(w * 0.62f, h * 0.52f))
        drawCircle(color = Color.Black, radius = w * 0.036f, center = Offset(w * 0.38f, h * 0.52f))
        drawCircle(color = Color.Black, radius = w * 0.036f, center = Offset(w * 0.62f, h * 0.52f))

        // Tiny pink nose
        drawCircle(color = innerEar, radius = w * 0.032f, center = Offset(w * 0.50f, h * 0.63f))

        // Whiskers
        drawLine(
            color = Color(0xFF71717A),
            start = Offset(w * 0.24f, h * 0.60f),
            end = Offset(w * 0.04f, h * 0.56f),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF71717A),
            start = Offset(w * 0.24f, h * 0.66f),
            end = Offset(w * 0.05f, h * 0.68f),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF71717A),
            start = Offset(w * 0.76f, h * 0.60f),
            end = Offset(w * 0.96f, h * 0.56f),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF71717A),
            start = Offset(w * 0.76f, h * 0.66f),
            end = Offset(w * 0.95f, h * 0.68f),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )

        // Little paws peeking at bottom
        drawOval(color = fur, topLeft = Offset(w * 0.24f, h * 0.78f), size = Size(w * 0.16f, h * 0.18f))
        drawOval(color = fur, topLeft = Offset(w * 0.60f, h * 0.78f), size = Size(w * 0.16f, h * 0.18f))
        drawOval(
            color = Color(0xFF3F3F46),
            topLeft = Offset(w * 0.24f, h * 0.78f),
            size = Size(w * 0.16f, h * 0.18f),
            style = Stroke(width = 1.5f)
        )
        drawOval(
            color = Color(0xFF3F3F46),
            topLeft = Offset(w * 0.60f, h * 0.78f),
            size = Size(w * 0.16f, h * 0.18f),
            style = Stroke(width = 1.5f)
        )
    }
}
