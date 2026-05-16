package dev.mxolisi.vpn

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.mxolisi.vpn.ui.theme.CyanAccent
import dev.mxolisi.vpn.ui.theme.TealGlow

@Composable
fun ShieldIcon(isConnected: Boolean, size: Int = 40) {
    val connectedColor = CyanAccent
    val disconnectedColor = Color.White.copy(0.5f)
    val activeColor = if (isConnected) connectedColor else disconnectedColor

    Canvas(modifier = Modifier.size(size.dp)) {
        val w = this.size.width
        val h = this.size.height

        // Shield path
        val path = Path().apply {
            moveTo(w * 0.5f, 0f)
            lineTo(w * 0.95f, h * 0.2f)
            lineTo(w * 0.95f, h * 0.55f)
            cubicTo(w * 0.95f, h * 0.8f, w * 0.7f, h * 0.95f, w * 0.5f, h)
            cubicTo(w * 0.3f, h * 0.95f, w * 0.05f, h * 0.8f, w * 0.05f, h * 0.55f)
            lineTo(w * 0.05f, h * 0.2f)
            close()
        }

        // Glow fill
        if (isConnected) {
            drawPath(
                path,
                Brush.radialGradient(
                    colors = listOf(CyanAccent.copy(0.3f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.4f),
                    radius = w * 0.6f
                )
            )
        }

        // Shield outline
        drawPath(
            path,
            color = activeColor,
            style = Stroke(width = w * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Lock icon in center
        val lockW = w * 0.28f
        val lockH = h * 0.22f
        val lockX = w * 0.5f - lockW / 2f
        val lockY = h * 0.48f

        // Lock body
        drawRoundRect(
            color = activeColor,
            topLeft = Offset(lockX, lockY),
            size = Size(lockW, lockH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.05f)
        )

        // Lock shackle
        val shackleStroke = w * 0.055f
        drawArc(
            color = activeColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(lockX + lockW * 0.18f, lockY - lockH * 0.75f),
            size = Size(lockW * 0.64f, lockH * 0.75f),
            style = Stroke(width = shackleStroke, cap = StrokeCap.Round)
        )

        // Keyhole
        drawCircle(
            color = if (isConnected) CyanAccent.copy(0.25f) else Color.White.copy(0.1f),
            radius = w * 0.04f,
            center = Offset(w * 0.5f, lockY + lockH * 0.38f)
        )
    }
}

@Composable
fun ShieldLogo() {
    Canvas(modifier = Modifier.size(110.dp)) {
        val w = this.size.width
        val h = this.size.height

        val path = Path().apply {
            moveTo(w * 0.5f, 0f)
            lineTo(w * 0.95f, h * 0.18f)
            lineTo(w * 0.95f, h * 0.55f)
            cubicTo(w * 0.95f, h * 0.82f, w * 0.7f, h * 0.96f, w * 0.5f, h)
            cubicTo(w * 0.3f, h * 0.96f, w * 0.05f, h * 0.82f, w * 0.05f, h * 0.55f)
            lineTo(w * 0.05f, h * 0.18f)
            close()
        }

        // Fill gradient
        drawPath(
            path,
            Brush.verticalGradient(
                colors = listOf(CyanAccent.copy(0.35f), TealGlow.copy(0.1f)),
                startY = 0f,
                endY = h
            )
        )

        // Outline
        drawPath(
            path,
            Brush.sweepGradient(listOf(CyanAccent, TealGlow, CyanAccent)),
            style = Stroke(width = w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Check inside shield (for splash)
        val checkPath = Path().apply {
            moveTo(w * 0.3f, h * 0.52f)
            lineTo(w * 0.45f, h * 0.67f)
            lineTo(w * 0.7f, h * 0.4f)
        }
        drawPath(
            checkPath,
            color = CyanAccent,
            style = Stroke(width = w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}