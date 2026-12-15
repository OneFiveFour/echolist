package net.onefivefour.echolist

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import net.onefivefour.echolist.core.deeplinks.data.DeepLinkIntents
import net.onefivefour.echolist.core.deeplinks.domain.DeepLink
import net.onefivefour.echolist.core.notifications.data.PermissionResultBridge
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val permissionBridge: PermissionResultBridge by inject()

    private var shouldShowRationaleDialog by mutableStateOf(false)
    private var shouldShowSettingsDialog by mutableStateOf(false)
    private var isAwaitingSettingsReturn by mutableStateOf(false)
    private var deepLink by mutableStateOf<DeepLink?>(null)

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        when {
            isGranted -> permissionBridge.deliverResult(true)
            else -> {
                // Check if permanently denied (shouldShowRationale is false after denial)
                val isPermanentlyDenied = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !ActivityCompat.shouldShowRequestPermissionRationale(
                        this,
                        Manifest.permission.POST_NOTIFICATIONS
                    )

                when {
                    isPermanentlyDenied -> shouldShowSettingsDialog = true
                    else -> permissionBridge.deliverResult(false)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        deepLink = when {
            savedInstanceState == null -> DeepLinkIntents.parse(intent)
            else -> savedInstanceState.getString(STATE_DEEP_LINK)?.let(DeepLinkIntents::parse)
        }

        setContent {
            val systemBarStyle = when {
                isSystemInDarkTheme() -> SystemBarStyle.dark(scrim = Color.TRANSPARENT)
                else -> {
                    SystemBarStyle.light(
                        scrim = Color.TRANSPARENT,
                        darkScrim = Color.TRANSPARENT
                    )
                }
            }

            enableEdgeToEdge(
                statusBarStyle = systemBarStyle,
                navigationBarStyle = systemBarStyle
            )

            // Observe permission bridge requests
            LaunchedEffect(Unit) {
                permissionBridge.requests.collect {
                    handlePermissionRequest()
                }
            }

            App(
                deepLink = deepLink,
                onDeepLinkConsumed = { deepLink = null }
            ) {
                // Rationale dialog — explains why notifications are needed
                if (shouldShowRationaleDialog) {
                    NotificationRationaleDialog(
                        onConfirm = {
                            shouldShowRationaleDialog = false
                            launchPermissionRequest()
                        },
                        onDismiss = {
                            shouldShowRationaleDialog = false
                            permissionBridge.deliverResult(false)
                        }
                    )
                }

                // Settings redirect dialog — user permanently denied permission
                if (shouldShowSettingsDialog) {
                    NotificationSettingsDialog(
                        onOpenSettings = {
                            shouldShowSettingsDialog = false
                            isAwaitingSettingsReturn = true
                            openAppNotificationSettings()
                        },
                        onDismiss = {
                            shouldShowSettingsDialog = false
                            permissionBridge.deliverResult(false)
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLink = DeepLinkIntents.parse(intent)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        deepLink?.let { outState.putString(STATE_DEEP_LINK, DeepLinkIntents.toUriString(it)) }
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        // After returning from app notification settings, check if permission was granted
        if (isAwaitingSettingsReturn) {
            isAwaitingSettingsReturn = false
            val isLessThanSdk33 = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
            val isGranted = isLessThanSdk33 ||
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            permissionBridge.deliverResult(isGranted)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        permissionBridge.cancel()
    }

    private fun handlePermissionRequest() {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            permissionBridge.deliverResult(true)
            return
        }

        // Already granted (race condition check)
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            permissionBridge.deliverResult(true)
            return
        }

        // Should we show rationale?
        val shouldShowRationale = ActivityCompat.shouldShowRequestPermissionRationale(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        )

        when {
            shouldShowRationale -> shouldShowRationaleDialog = true
            else -> launchPermissionRequest()
        }
    }

    private fun launchPermissionRequest() {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            else -> permissionBridge.deliverResult(true)
        }
    }

    private fun openAppNotificationSettings() {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        }
        startActivity(intent)
    }

    private companion object {
        const val STATE_DEEP_LINK = "deep_link"
    }
}

@Preview
@Composable
private fun AppAndroidPreview() {
    App()
}