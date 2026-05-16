package dev.mxolisi.vpn

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.mxolisi.vpn.ui.theme.*


@Composable
fun ServerListScreen(
    servers: List<ServerLocation>,
    selected: ServerLocation,
    onSelect: (ServerLocation) -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(DeepNavy, MidnightBlue, BackgroundDark))
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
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
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Select Server",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Text(
                "${servers.size} locations available",
                fontSize = 13.sp,
                color = Color.White.copy(0.4f),
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(servers) { server ->
                    ServerListItem(
                        server = server,
                        isSelected = server == selected,
                        onClick = { onSelect(server) }
                    )
                }
            }
        }
    }
}

@Composable
fun ServerListItem(server: ServerLocation, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected)
                    Brush.horizontalGradient(listOf(CyanAccent.copy(0.18f), SurfaceCard))
                else
                    Brush.horizontalGradient(listOf(SurfaceCard, SurfaceCard))
            )
            .border(
                if (isSelected) 1.dp else 0.dp,
                if (isSelected) CyanAccent.copy(0.4f) else Color.Transparent,
                RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFF007A4D)),
            contentAlignment = Alignment.Center
        ) {
            Text("ZA", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(server.country, fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 15.sp)
            Text(server.city, color = Color.White.copy(0.4f), fontSize = 12.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            PingBar(ping = server.ping)
            Spacer(modifier = Modifier.height(2.dp))
            Text("${server.ping}ms", fontSize = 11.sp, color = pingColor(server.ping))
        }
        if (isSelected) {
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(CyanAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = DeepNavy, modifier = Modifier.size(13.dp))
            }
        }
    }
}

@Composable
fun PingBar(ping: Int) {
    val bars = 4
    val activeBars = when {
        ping < 30 -> 4
        ping < 60 -> 3
        ping < 100 -> 2
        else -> 1
    }
    val color = pingColor(ping)

    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        (1..bars).forEach { i ->
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height((4 + i * 3).dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(if (i <= activeBars) color else Color.White.copy(0.1f))
            )
        }
    }
}