package dev.mxolisi.vpn

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import dev.mxolisi.vpn.ui.theme.*

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
        setContent {
            MxolisidevvpnltsTheme {
                LoginScreen(
                    onGitHubLogin = {
                        // GitHub OAuth — replace YOUR_CLIENT_ID with your actual GitHub OAuth App client ID
                        val githubAuthUrl = "https://github.com/login/oauth/authorize" +
                                "?client_id=YOUR_CLIENT_ID" +
                                "&scope=user:email" +
                                "&redirect_uri=dev.mxolisi.vpn://callback"
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(githubAuthUrl)))
                    },
                    onSkip = {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun LoginScreen(onGitHubLogin: () -> Unit, onSkip: () -> Unit) {
    var animStarted by remember { mutableStateOf(false) }

    val titleAlpha by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0f,
        animationSpec = tween(700), label = "title"
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0f,
        animationSpec = tween(800, delayMillis = 200), label = "card"
    )
    val cardSlide by animateFloatAsState(
        targetValue = if (animStarted) 0f else 40f,
        animationSpec = tween(800, delayMillis = 200, easing = FastOutSlowInEasing), label = "slide"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 0.7f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse),
        label = "glowAlpha"
    )

    LaunchedEffect(Unit) { animStarted = true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF0D1F3C), Color(0xFF050C18)),
                    radius = 1400f
                )
            )
    ) {
        // Background grid dots
        Canvas(modifier = Modifier.fillMaxSize(), onDraw = {
            // intentionally empty — grid drawn via Box pattern below
        })

        // Glow orb top
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = (-50).dp, y = (-80).dp)
                .alpha(glowAlpha * 0.25f)
                .background(
                    Brush.radialGradient(listOf(CyanAccent, Color.Transparent)),
                    CircleShape
                )
        )

        // Glow orb bottom right
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 60.dp, y = 60.dp)
                .alpha(glowAlpha * 0.15f)
                .background(
                    Brush.radialGradient(listOf(TealGlow, Color.Transparent)),
                    CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Logo + brand
            Column(
                modifier = Modifier.alpha(titleAlpha),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Shield logo
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(listOf(CyanAccent.copy(0.2f), TealGlow.copy(0.1f)))
                        )
                        .border(1.dp, CyanAccent.copy(0.3f), RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    ShieldLogo()
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    "mxolisi.dev",
                    fontSize = 15.sp,
                    color = CyanAccent,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )
                Text(
                    "VPN",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 4.sp,
                    lineHeight = 42.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Private. Secure. Always Free.",
                    fontSize = 14.sp,
                    color = Color.White.copy(0.45f),
                    letterSpacing = 0.5.sp
                )
            }

            // Login card
            Column(
                modifier = Modifier
                    .alpha(cardAlpha)
                    .offset(y = cardSlide.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF0F1D30))
                    .border(1.dp, Color.White.copy(0.07f), RoundedCornerShape(28.dp))
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Sign in to continue",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    "Your account keeps your settings and\nconnection history synced securely.",
                    fontSize = 13.sp,
                    color = Color.White.copy(0.4f),
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                // GitHub button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .clickable { onGitHubLogin() }
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // GitHub mark (drawn as text since no asset)
                    Text(
                        "⬡",
                        fontSize = 20.sp,
                        color = Color(0xFF24292E)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "Continue with GitHub",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF24292E)
                    )
                }

                // Divider
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White.copy(0.08f))
                    Text("or", fontSize = 12.sp, color = Color.White.copy(0.3f))
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White.copy(0.08f))
                }

                // Skip button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, Color.White.copy(0.12f), RoundedCornerShape(14.dp))
                        .clickable { onSkip() }
                        .padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Continue without account",
                        fontSize = 14.sp,
                        color = Color.White.copy(0.55f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Bottom trust badges
            Column(
                modifier = Modifier
                    .alpha(cardAlpha)
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TrustBadge(Icons.Default.Lock, "No Logs")
                    TrustBadge(Icons.Default.Security, "AES-256")
                }
                Text(
                    "We never store your browsing data.",
                    fontSize = 11.sp,
                    color = Color.White.copy(0.2f)
                )
            }
        }
    }
}

@Composable
fun TrustBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = null, tint = CyanAccent.copy(0.7f), modifier = Modifier.size(13.dp))
        Text(label, fontSize = 11.sp, color = Color.White.copy(0.3f))
    }
}

// Dummy Canvas import fix
@Composable
private fun Canvas(modifier: Modifier, onDraw: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit) {
    androidx.compose.foundation.Canvas(modifier = modifier, onDraw = onDraw)
}