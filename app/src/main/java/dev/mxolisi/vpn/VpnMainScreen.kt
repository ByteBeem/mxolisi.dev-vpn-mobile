package dev.mxolisi.vpn

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.mxolisi.vpn.ui.theme.*

data class ServerLocation(
    val country: String,
    val city: String,
    val code: String,
    val ping: Int,
    val load: Int
)

val sampleServers = listOf(
    ServerLocation("South Africa", "Cape Town", "ZA", 18, 22)

)

@Composable
fun VpnMainScreen(activity: MainActivity) {
    var isConnected by remember { mutableStateOf(false) }
    var isConnecting by remember { mutableStateOf(false) }
    var selectedServer by remember { mutableStateOf(sampleServers[0]) }
    var showServerList by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    fun toggleVpn() {
        if (isConnected) {
            activity.stopVpnService()
            isConnected = false
        } else {
            isConnecting = true
            activity.requestVpnAndStart {
                activity.startVpnService()
                isConnecting = false
                isConnected = true
            }
        }
    }

    when {
        showSettings -> SettingsScreen(onBack = { showSettings = false })
        showMenu -> MenuScreen(onBack = { showMenu = false })
        showServerList -> ServerListScreen(
            servers = sampleServers,
            selected = selectedServer,
            onSelect = { selectedServer = it; showServerList = false },
            onBack = { showServerList = false }
        )
        else -> VpnHomeScreen(
            isConnected = isConnected,
            isConnecting = isConnecting,
            selectedServer = selectedServer,
            onToggleConnect = { toggleVpn() },
            onOpenServers = { showServerList = true },
            onOpenSettings = { showSettings = true },
            onOpenMenu = { showMenu = true }
        )
    }
}

@Composable
fun VpnHomeScreen(
    isConnected: Boolean,
    isConnecting: Boolean,
    selectedServer: ServerLocation,
    onToggleConnect: () -> Unit,
    onOpenServers: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DeepNavy, MidnightBlue, BackgroundDark)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // ── Top bar ──────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "mxolisi.dev",
                        fontSize = 13.sp,
                        color = CyanAccent,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        "VPN",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White.copy(0.8f))
                    }
                    IconButton(onClick = onOpenMenu) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White.copy(0.8f))
                    }
                }
            }

            // ── Protection status + IP row ───────────────────────────
            ProtectionStatusRow(isConnected = isConnected)

            Spacer(modifier = Modifier.height(16.dp))

            // ── World map ────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF0A1628))
                    .border(1.dp, Color.White.copy(0.05f), RoundedCornerShape(20.dp))
            ) {
                WorldMapWithDot(
                    isConnected = isConnected,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(8.dp)
                )

                // Map label bottom left
                Text(
                    "South Africa",
                    fontSize = 10.sp,
                    color = CyanAccent.copy(0.7f),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Server selector ──────────────────────────────────────
            ServerCard(server = selectedServer, onClick = onOpenServers)

            Spacer(modifier = Modifier.height(16.dp))

            // ── Connect button ───────────────────────────────────────
            ConnectButton(
                isConnected = isConnected,
                isConnecting = isConnecting,
                onClick = onToggleConnect
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ── Stats when connected ─────────────────────────────────
            if (isConnected) {
                StatsRow()
                Spacer(modifier = Modifier.height(16.dp))
            }



            Spacer(modifier = Modifier.height(24.dp))

            // ── Footer ───────────────────────────────────────────────
            VpnFooter()

            Spacer(modifier = Modifier.navigationBarsPadding().height(20.dp))
        }
    }
}

// ── Protection status + IP ───────────────────────────────────────────────────

@Composable
fun ProtectionStatusRow(isConnected: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isConnected) GreenSuccess.copy(0.08f) else ErrorRed.copy(0.08f)
            )
            .border(
                1.dp,
                if (isConnected) GreenSuccess.copy(0.2f) else ErrorRed.copy(0.2f),
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                if (isConnected) Icons.Default.Shield else Icons.Default.ShieldMoon,
                contentDescription = null,
                tint = if (isConnected) GreenSuccess else ErrorRed,
                modifier = Modifier.size(18.dp)
            )
            Text(
                if (isConnected) "You are protected" else "You are not protected",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isConnected) GreenSuccess else ErrorRed
            )
        }
        Text(
            if (isConnected) "196.45.12.88" else "41.XXX.XXX.XX",
            fontSize = 12.sp,
            color = Color.White.copy(0.45f),
            fontWeight = FontWeight.Medium
        )
    }
}

// ── Connect button ───────────────────────────────────────────────────────────

@Composable
fun ConnectButton(isConnected: Boolean, isConnecting: Boolean, onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "btn")
    val shimmer by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "shimmer"
    )

    val bgBrush = when {
        isConnected -> Brush.horizontalGradient(listOf(Color(0xFF00C853), Color(0xFF00E676)))
        isConnecting -> Brush.horizontalGradient(
            listOf(CyanAccent.copy(0.5f + shimmer * 0.5f), TealGlow.copy(0.5f + shimmer * 0.5f))
        )
        else -> Brush.horizontalGradient(listOf(CyanAccent, TealGlow))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgBrush)
            .clickable(enabled = !isConnecting) { onClick() }
            .padding(vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isConnecting) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
                Text("Connecting...", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            } else {
                Icon(
                    if (isConnected) Icons.Default.LinkOff else Icons.Default.Link,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    if (isConnected) "Disconnect" else "Connect Now",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

// ── Server card ──────────────────────────────────────────────────────────────

@Composable
fun ServerCard(server: ServerLocation, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceCard)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color(0xFF007A4D)),
            contentAlignment = Alignment.Center
        ) {
            Text("ZA", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(server.country, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
            Text(server.city, color = Color.White.copy(0.5f), fontSize = 12.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${server.ping}ms", fontSize = 13.sp, color = pingColor(server.ping), fontWeight = FontWeight.SemiBold)
            Text("${server.load}% load", fontSize = 11.sp, color = Color.White.copy(0.4f))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.White.copy(0.3f))
    }
}

// ── Stats row ────────────────────────────────────────────────────────────────

@Composable
fun StatsRow() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard("Download", "12.4 MB/s", Icons.Default.KeyboardArrowDown, Modifier.weight(1f))
        StatCard("Upload", "3.8 MB/s", Icons.Default.KeyboardArrowUp, Modifier.weight(1f))
        StatCard("Uptime", "00:04:22", Icons.Default.Timer, Modifier.weight(1f))
    }
}

@Composable
fun StatCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
        Text(label, fontSize = 9.sp, color = Color.White.copy(0.4f), textAlign = TextAlign.Center)
    }
}


// ── Footer ───────────────────────────────────────────────────────────────────

@Composable
fun VpnFooter() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceCard)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FooterFeature(Icons.Default.Lock, "No Logs")
            FooterFeature(Icons.Default.Security, "AES-256")
            FooterFeature(Icons.Default.Verified, "Free VPN")
        }
        HorizontalDivider(color = Color.White.copy(0.06f))
        Text(
            "mxolisi.dev VPN — Free & Private",
            fontSize = 12.sp,
            color = Color.White.copy(0.3f),
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.5.sp
        )
        Text(
            "Zero logs. Zero tracking. Always free.",
            fontSize = 11.sp,
            color = Color.White.copy(0.2f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun FooterFeature(icon: ImageVector, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(20.dp))
        Text(label, fontSize = 11.sp, color = Color.White.copy(0.5f), fontWeight = FontWeight.Medium)
    }
}

// ── Settings screen ───────────────────────────────────────────────────────────

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DeepNavy, MidnightBlue, BackgroundDark)))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingsItem(Icons.Default.NetworkCheck, "Protocol", "WireGuard")
                SettingsItem(Icons.Default.Block, "Kill Switch", "Enabled")
                SettingsItem(Icons.Default.Dns, "DNS", "Auto")
                SettingsItem(Icons.Default.NotificationsActive, "Notifications", "On")
                SettingsItem(Icons.Default.Info, "App Version", "1.0.0")
            }
        }
    }
}

@Composable
fun SettingsItem(icon: ImageVector, title: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(title, color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(value, color = Color.White.copy(0.4f), fontSize = 13.sp)
        Spacer(modifier = Modifier.width(6.dp))
        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.White.copy(0.15f))
    }
}

// ── Menu screen ───────────────────────────────────────────────────────────────

@Composable
fun MenuScreen(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DeepNavy, MidnightBlue, BackgroundDark)))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("Menu", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(SurfaceCard)
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(CyanAccent.copy(0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text("mxolisi.dev", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                    Text("Free Plan", color = CyanAccent, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuItem(Icons.Default.Home, "Home", onBack)
                MenuItem(Icons.Default.Public, "Servers", {})
                MenuItem(Icons.Default.BarChart, "Statistics", {})
                MenuItem(Icons.Default.Help, "Help & Support", {})
                MenuItem(Icons.Default.Share, "Share App", {})
                MenuItem(Icons.Default.Logout, "Sign Out", {})
            }
        }
    }
}
fun pingColor(ping: Int) = when {
    ping < 50 -> Color(0xFF4ADE80)
    ping < 100 -> Color(0xFFFBBF24)
    else -> Color(0xFFF87171)
}
@Composable
fun MenuItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(label, color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.White.copy(0.2f))
    }
}
