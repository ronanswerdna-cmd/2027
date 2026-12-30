```kotlin
package com.example.ui

import androidx.compose.animation.animateContentSize
import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.browser.AccountLoginModal
import com.example.browser.RestrictedWebViewFactory
import com.example.data.CryptoMGBackendClient
import com.example.data.CryptoMGConfig
import com.example.domain.AccountSessionState
import com.example.domain.AppFeedPayload
import com.example.domain.PaymentOffer
import com.example.domain.PermissionStatus
import com.example.domain.SiteTarget
import com.example.ui.theme.BlockedRose
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PrOrangeAccent
import com.example.ui.theme.PrOrangePrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.launch

@Composable
fun ConnectionGateScreen(
    session: AccountSessionState,
    permissions: PermissionStatus,
    appFeed: AppFeedPayload,
    webViewFactory: RestrictedWebViewFactory,
    onConfirmAccount: (SiteTarget) -> Unit,
    onResetAccount: (SiteTarget) -> Unit,
    onRefreshPermissions: () -> Unit,
    onUnlockBrowser: () -> Unit,
    onStartFromGate: () -> Unit
) {
    val context = LocalContext.current

    var activeModal by remember { mutableStateOf<SiteTarget?>(null) }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { onRefreshPermissions() }

    val canEnterApp = session.allConnected

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_pr_team_logo),
                contentDescription = "Logo PR Work",
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PR Work",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = "Créé par Crypto MG",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrOrangeAccent
                )
            }
        }

        Text(
            text = "Comptes connectés (${session.connectedCount}/2)",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )

        AccountRowCard(
            title = "PR.SOCIAL (Obligatoire)",
            subtitle = if (session.prSocialConnected) "Session connectée" else "Connexion requise sur pr.social",
            connected = session.prSocialConnected,
            onOpen = { activeModal = SiteTarget.PR_SOCIAL },
            onReset = { onResetAccount(SiteTarget.PR_SOCIAL) }
        )

        AccountRowCard(
            title = "Instagram",
            subtitle = if (session.instagramConnected) {
                session.instagramUsername?.let { "Connecté : @${it.removePrefix("@")}" } ?: "Session connectée"
            } else {
                "Connectez Instagram pour les tâches IG"
            },
            connected = session.instagramConnected,
            onOpen = { activeModal = SiteTarget.INSTAGRAM },
            onReset = { onResetAccount(SiteTarget.INSTAGRAM) }
        )

        Text(
            text = "Autorisations système",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )

        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, ObsidianBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PermissionRow(
                    label = "Notifications",
                    granted = permissions.notificationsGranted,
                    onRequest = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )

                HorizontalDivider(color = ObsidianBorder)

                PermissionRow(
                    label = "Bulle flottante (Superposition)",
                    granted = permissions.overlayGranted,
                    onRequest = {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    }
                )

                HorizontalDivider(color = ObsidianBorder)

                PermissionRow(
                    label = "Batterie sans restriction",
                    granted = permissions.batteryIgnored,
                    onRequest = {
                        val intent = Intent(
                            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                            Uri.parse("package:${context.packageName}")
                        )
                        runCatching { context.startActivity(intent) }
                    }
                )
            }
        }

        if (canEnterApp) {
            Button(
                onClick = onStartFromGate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrOrangePrimary,
                    contentColor = ObsidianBg
                )
            ) {
                Text(
                    "Démarrer le travail",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            OutlinedButton(
                onClick = onUnlockBrowser,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ObsidianBorder)
            ) {
                Text("Ouvrir le navigateur", color = TextPrimary, fontSize = 13.sp)
            }
        } else {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ObsidianBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Connectez PR.SOCIAL + Instagram pour démarrer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrOrangeAccent,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Text(
            text = "PR Work · Créé par Crypto MG",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
    }

    // Affichage de la fenêtre de connexion
    activeModal?.let { target ->
        AccountLoginModal(
            target = target,
            factory = webViewFactory,
            onConfirmed = {
                onConfirmAccount(target)
                activeModal = null
            },
            onDismiss = {
                activeModal = null
            }
        )
    }
}

@Composable
private fun AccountRowCard(
    title: String,
    subtitle: String,
    connected: Boolean,
    onOpen: () -> Unit,
    onReset: () -> Unit
) {
    Surface(
        color = ObsidianSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            1.dp,
            if (connected) SuccessGreen.copy(alpha = 0.35f) else ObsidianBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = ObsidianElevated,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = title.take(1),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                    color = PrOrangeAccent
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (connected) SuccessGreen else TextMuted
                )
            }

            if (connected) {
                TextButton(onClick = onReset) {
                    Text("Déconnecter", color = BlockedRose, fontSize = 12.sp)
                }
            } else {
                Button(
                    onClick = onOpen,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrOrangePrimary,
                        contentColor = ObsidianBg
                    )
                ) {
                    Text(
                        "Connecter",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(
    label: String,
    granted: Boolean,
    onRequest: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
            Text(
                text = if (granted) "Autorisée" else "À activer",
                style = MaterialTheme.typography.bodySmall,
                color = if (granted) SuccessGreen else BlockedRose
            )
        }

        if (!granted) {
            OutlinedButton(
                onClick = onRequest,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ObsidianBorder)
            ) {
                Text("Activer", color = TextPrimary, fontSize = 12.sp)
            }
        }
    }
}
```
