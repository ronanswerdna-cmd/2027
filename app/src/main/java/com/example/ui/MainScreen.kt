package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AppAnnouncement
import com.example.domain.AppFeedPayload
import com.example.domain.AppTab
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PrOrangeAccent
import com.example.ui.theme.PrOrangePrimary
import com.example.ui.theme.PrOrangeSoft
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun MainScreen(viewModel: MainViewModel) {

    val session by viewModel.sessionState.collectAsState()
    val permissions by viewModel.permissions.collectAsState()
    val appFeed by viewModel.appFeed.collectAsState()
    val entryNotification by viewModel.entryNotification.collectAsState()
    val hasUnreadUpdates by viewModel.hasUnreadUpdates.collectAsState()
    val isUnlocked by viewModel.isBrowserUnlocked.collectAsState()
    val activeTab by viewModel.activeTab.collectAsState()
    val activeSite by viewModel.activeSite.collectAsState()
    val config by viewModel.config.collectAsState()
    val snapshot by viewModel.engineSnapshot.collectAsState()

    val context = LocalContext.current

    val showFollow by viewModel.showFollow.collectAsState()
    val showDonation by viewModel.showDonation.collectAsState()

    if (showDonation) {
        DonationDialog(onDismiss = viewModel::dismissDonation)
    } else if (showFollow && entryNotification == null) {
        FollowPageDialog(onDismiss = viewModel::dismissFollow)
    }

    entryNotification?.let { announcement ->

        AlertDialog(
            onDismissRequest = {
                if (!announcement.isMandatory) {
                    viewModel.dismissEntryNotification()
                }
            },
            containerColor = Color(0xFF20222B),
            shape = RoundedCornerShape(26.dp),

            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {

                    Image(
                        painter = painterResource(id = R.drawable.ic_pr_team_logo),
                        contentDescription = null,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = announcement.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )

                        Text(
                            text = "Annonce officielle · Crypto MG",
                            fontSize = 11.sp,
                            color = PrOrangeAccent
                        )
                    }
                }
            },

            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    if (announcement.versionName.isNotBlank()) {
                        Text(
                            text = "Version ${announcement.versionName}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrOrangePrimary
                        )
                    }

                    Text(
                        text = announcement.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            },

            confirmButton = {

                if (!announcement.apkDownloadUrl.isNullOrBlank()) {

                    Button(
                        onClick = {
                            runCatching {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(announcement.apkDownloadUrl)
                                )
                                context.startActivity(intent)
                            }

                            if (!announcement.isMandatory) {
                                viewModel.dismissEntryNotification()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrOrangePrimary,
                            contentColor = ObsidianBg
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Mettre à jour", fontWeight = FontWeight.Bold)
                    }

                } else {

                    Button(
                        onClick = {
                            viewModel.dismissEntryNotification()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrOrangePrimary,
                            contentColor = ObsidianBg
                        )
                    ) {
                        Text("Compris", fontWeight = FontWeight.Bold)
                    }
                }
            },

            dismissButton = {

                if (!announcement.isMandatory &&
                    !announcement.apkDownloadUrl.isNullOrBlank()
                ) {
                    TextButton(
                        onClick = viewModel::dismissEntryNotification
                    ) {
                        Text("Plus tard", color = TextMuted)
                    }
                }
            }
        )
    }

    if (!isUnlocked) {

        ConnectionGateScreen(
            session = session,
            permissions = permissions,
            appFeed = appFeed,
            webViewFactory = viewModel.webViewFactory,
            onConfirmAccount = viewModel::confirmAccount,
            onResetAccount = viewModel::resetAccount,
            onRefreshPermissions = viewModel::refreshPermissions,
            onUnlockBrowser = viewModel::unlockBrowser,
            onStartFromGate = viewModel::startFromGate
        )

        return
    }

    BackHandler(enabled = activeTab != AppTab.BROWSER) {
        viewModel.selectTab(AppTab.BROWSER)
    }

    BackHandler(enabled = activeTab == AppTab.BROWSER) {

        val webView = viewModel.webViewFactory.getOrCreate(activeSite)

        if (webView.canGoBack()) {
            webView.goBack()
        }
    }

    GlassBackground {

        Scaffold(
            containerColor = Color.Transparent,

            bottomBar = {

                Surface(
                    color = Color(0xDD191B23),
                    shape = RoundedCornerShape(30.dp),
                    border = BorderStroke(1.dp, GlassBorder),
                    shadowElevation = 20.dp,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 30.dp, vertical = 9.dp)
                ) {

                    NavigationBar(
                        containerColor = Color.Transparent,
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        modifier = Modifier.height(68.dp)
                    ) {

                        AppTab.entries.forEach { tab ->

                            val icon = when (tab) {
                                AppTab.BROWSER -> Icons.Default.Public
                                AppTab.UPDATES -> Icons.Default.Notifications
                            }

                            NavigationBarItem(
                                selected = activeTab == tab,

                                onClick = {
                                    viewModel.selectTab(tab)
                                },

                                icon = {

                                    if (tab == AppTab.UPDATES && hasUnreadUpdates) {

                                        BadgedBox(
                                            badge = {
                                                Badge(
                                                    containerColor = PrOrangePrimary
                                                )
                                            }
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = tab.label
                                            )
                                        }

                                    } else {

                                        Icon(
                                            imageVector = icon,
                                            contentDescription = tab.label
                                        )
                                    }
                                },

                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                },

                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PrOrangePrimary,
                                    selectedTextColor = PrOrangePrimary,
                                    indicatorColor = PrOrangeSoft,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }
            }

        ) { padding ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {

                when (activeTab) {

                    AppTab.BROWSER -> BrowserScreen(
                        activeSite = activeSite,
                        config = config,
                        snapshot = snapshot,
                        factory = viewModel.webViewFactory,
                        onSelectSite = viewModel::selectSite,
                        onBackToMenu = viewModel::backToMenu,
                        onToggleEngine = viewModel::toggleEngine,
                        onSelectMode = viewModel::setTaskMode,
                        onToggleDataSaver = viewModel::setDataSaver,
                        onToggleSoftwareRendering = viewModel::setSoftwareRendering
                    )

                    AppTab.UPDATES -> UpdatesScreen(
                        appFeed = appFeed,
                        onFollow = viewModel::openFollow,
                        onDonate = viewModel::openDonation,
                        onRefresh = {
                            viewModel.refreshUpdates(
                                showPopupOnEntry = false
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdatesScreen(
    appFeed: AppFeedPayload,
    onFollow: () -> Unit,
    onDonate: () -> Unit,
    onRefresh: () -> Unit
) {

    val context = LocalContext.current

    GlassBackground {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 18.dp),

            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // En-tête
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Image(
                    painter = painterResource(id = R.drawable.ic_pr_team_logo),
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(17.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {

                    Text(
                        text = "Mises à jour",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )

                    Text(
                        text = "PR Work · Crypto MG",
                        fontSize = 12.sp,
                        color = PrOrangeAccent
                    )
                }

                Surface(
                    color = Color(0x55FFFFFF),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, GlassBorder)
                ) {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualiser",
                            tint = PrOrangePrimary
                        )
                    }
                }
            }

            // Boutons créateur
            Button(
                onClick = onFollow,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrOrangePrimary,
                    contentColor = ObsidianBg
                )
            ) {
                Text(
                    "S'abonner à la page",
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onDonate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, GlassBorder)
            ) {
                Text(
                    "Faire un don au créateur",
                    color = TextPrimary
                )
            }

            HorizontalDivider(
                color = GlassBorder.copy(alpha = 0.65f)
            )

            Text(
                text = "Actualités et annonces",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )

            appFeed.announcements.forEach { item: AppAnnouncement ->

                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )

                            if (item.versionName.isNotBlank()) {
                                Text(
                                    text = "v${item.versionName}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrOrangePrimary
                                )
                            }
                        }

                        if (item.createdAt.isNotBlank()) {
                            Text(
                                text = item.createdAt,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }

                        Text(
                            text = item.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )

                        if (!item.apkDownloadUrl.isNullOrBlank()) {

                            Button(
                                onClick = {
                                    runCatching {
                                        val intent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse(item.apkDownloadUrl)
                                        )
                                        context.startActivity(intent)
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrOrangePrimary,
                                    contentColor = ObsidianBg
                                )
                            ) {
                                Text(
                                    "Télécharger la mise à jour",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}