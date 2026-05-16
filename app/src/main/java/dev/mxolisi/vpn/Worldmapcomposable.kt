package dev.mxolisi.vpn

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import dev.mxolisi.vpn.ui.theme.CyanAccent
import dev.mxolisi.vpn.ui.theme.TealGlow
import kotlin.math.*

// Approximate world landmass dots as normalized (x=0..1, y=0..1) coordinates
// These map to a Mercator-style flat projection
val worldDots: List<Pair<Float, Float>> = buildList {
    // North America
    for (x in 5..22) for (y in 8..28) {
        val inside = when {
            y < 12 && x < 8 -> false
            y < 10 && x > 20 -> false
            y > 22 && x < 8 -> false
            y > 25 && x > 18 -> false
            else -> true
        }
        if (inside && (x + y) % 2 == 0) add(x / 100f to y / 100f)
    }
    // South America
    for (x in 10..20) for (y in 32..58) {
        val inside = when {
            y < 38 && x < 12 -> false
            y > 50 && x > 17 -> false
            y > 54 && x < 13 -> false
            else -> true
        }
        if (inside && (x + y) % 2 == 0) add(x / 100f to y / 100f)
    }
    // Europe
    for (x in 28..42) for (y in 6..20) {
        val inside = when {
            y < 8 && x < 30 -> false
            y < 8 && x > 40 -> false
            y > 16 && x < 30 -> false
            else -> true
        }
        if (inside && (x + y) % 2 == 0) add(x / 100f to y / 100f)
    }
    // Africa
    for (x in 28..42) for (y in 20..52) {
        val inside = when {
            y < 24 && x < 30 -> false
            y > 48 && x < 32 -> false
            y > 48 && x > 40 -> false
            y > 44 && x > 42 -> false
            else -> true
        }
        if (inside && (x + y) % 2 == 0) add(x / 100f to y / 100f)
    }
    // Asia
    for (x in 42..82) for (y in 4..36) {
        val inside = when {
            y < 6 && x < 50 -> false
            y < 6 && x > 78 -> false
            y > 30 && x < 46 -> false
            y > 32 && x > 78 -> false
            else -> true
        }
        if (inside && (x + y) % 2 == 0) add(x / 100f to y / 100f)
    }
    // Australia
    for (x in 64..80) for (y in 44..58) {
        val inside = when {
            y < 46 && x < 66 -> false
            y < 46 && x > 78 -> false
            y > 54 && x < 70 -> false
            else -> true
        }
        if (inside && (x + y) % 2 == 0) add(x / 100f to y / 100f)
    }
    // Greenland
    for (x in 14..22) for (y in 2..8) {
        if ((x + y) % 2 == 0) add(x / 100f to y / 100f)
    }
}

// South Africa approximate position on the map (Mercator)
// lon ~25°E, lat ~30°S => x~0.40, y~0.60
const val SA_DOT_X = 0.385f
const val SA_DOT_Y = 0.585f

@Composable
fun WorldMapWithDot(
    isConnected: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "map")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 2.2f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "pulse"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.8f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Restart),
        label = "pulseAlpha"
    )
    val dotGlow by infiniteTransition.animateFloat(
        initialValue = 0.6f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "dotGlow"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Draw world dot grid
        for ((nx, ny) in worldDots) {
            val x = nx * w
            val y = ny * h
            drawCircle(
                color = Color(0xFF1E3A5F),
                radius = 2.2f,
                center = Offset(x, y)
            )
        }

        // SA location dot
        val dotX = SA_DOT_X * w
        val dotY = SA_DOT_Y * h
        val dotRadius = 5.5f

        // Pulse rings
        drawCircle(
            color = CyanAccent.copy(alpha = pulseAlpha * 0.5f),
            radius = dotRadius * pulseScale,
            center = Offset(dotX, dotY)
        )
        drawCircle(
            color = CyanAccent.copy(alpha = pulseAlpha * 0.25f),
            radius = dotRadius * pulseScale * 1.5f,
            center = Offset(dotX, dotY)
        )

        // Inner glow
        drawCircle(
            color = CyanAccent.copy(alpha = dotGlow * 0.3f),
            radius = dotRadius * 2f,
            center = Offset(dotX, dotY)
        )

        // Core dot
        drawCircle(
            color = if (isConnected) CyanAccent else Color(0xFFFF6B6B),
            radius = dotRadius,
            center = Offset(dotX, dotY)
        )
        drawCircle(
            color = Color.White,
            radius = dotRadius * 0.45f,
            center = Offset(dotX, dotY)
        )

        // Status line label area — draw a subtle crosshair
        val lineLen = 16f
        val lineColor = (if (isConnected) CyanAccent else Color(0xFFFF6B6B)).copy(alpha = 0.4f)
        drawLine(lineColor, Offset(dotX - lineLen, dotY), Offset(dotX + lineLen, dotY), strokeWidth = 1f)
        drawLine(lineColor, Offset(dotX, dotY - lineLen), Offset(dotX, dotY + lineLen), strokeWidth = 1f)
    }
}