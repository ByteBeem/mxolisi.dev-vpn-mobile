package dev.mxolisi.vpn

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.mxolisi.vpn.ui.theme.*
import kotlinx.coroutines.delay
import androidx.core.view.WindowCompat

@SuppressLint("CustomSplashScreen")
class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
        setContent {
            MxolisidevvpnltsTheme {
                SplashScreen(
                    onFinished = {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var animStarted by remember { mutableStateOf(false) }

    val logoScale by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0.4f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "logoScale"
    )

    val logoAlpha by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0f,
        animationSpec = tween(700),
        label = "logoAlpha"
    )

    val textAlpha by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0f,
        animationSpec = tween(900, delayMillis = 300),
        label = "textAlpha"
    )

    val ringScale by animateFloatAsState(
        targetValue = if (animStarted) 1.35f else 0.6f,
        animationSpec = tween(1100, easing = FastOutSlowInEasing),
        label = "ringScale"
    )

    val ringAlpha by animateFloatAsState(
        targetValue = if (animStarted) 0f else 0.7f,
        animationSpec = tween(1100),
        label = "ringAlpha"
    )

    LaunchedEffect(Unit) {
        animStarted = true
        delay(2400)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(DeepNavy, MidnightBlue, BackgroundDark),
                    radius = 1200f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Outer pulse ring
        Box(
            modifier = Modifier
                .size(220.dp)
                .scale(ringScale)
                .alpha(ringAlpha)
                .background(
                    Brush.radialGradient(
                        listOf(CyanAccent.copy(alpha = 0.18f), Color.Transparent)
                    ),
                    shape = androidx.compose.foundation.shape.CircleShape
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo shield
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .scale(logoScale)
                    .alpha(logoAlpha),
                contentAlignment = Alignment.Center
            ) {
                ShieldLogo()
            }

            Spacer(modifier = Modifier.height(28.dp))

            Column(
                modifier = Modifier.alpha(textAlpha),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "mxolisi.dev",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "VPN",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyanAccent,
                    letterSpacing = 6.sp,
                    lineHeight = 44.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Your Privacy. Our Promise.",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    letterSpacing = 0.5.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}