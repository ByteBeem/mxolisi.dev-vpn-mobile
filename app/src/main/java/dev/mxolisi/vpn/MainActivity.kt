package dev.mxolisi.vpn

import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import dev.mxolisi.vpn.ui.theme.MxolisidevvpnltsTheme

class MainActivity : ComponentActivity() {

    var onVpnPermissionGranted: (() -> Unit)? = null

    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            onVpnPermissionGranted?.invoke()
        }
    }

    fun requestVpnAndStart(onGranted: () -> Unit) {
        onVpnPermissionGranted = onGranted
        val intent = VpnService.prepare(this)
        if (intent != null) {
            vpnPermissionLauncher.launch(intent)
        } else {
            onGranted()
        }
    }

    fun startVpnService() {
        startService(Intent(this, MxolisiVpnService::class.java).apply {
            action = MxolisiVpnService.ACTION_START
        })
    }

    fun stopVpnService() {
        startService(Intent(this, MxolisiVpnService::class.java).apply {
            action = MxolisiVpnService.ACTION_STOP
        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = false
        setContent {
            MxolisidevvpnltsTheme {
                VpnMainScreen(activity = this)
            }
        }
    }
}