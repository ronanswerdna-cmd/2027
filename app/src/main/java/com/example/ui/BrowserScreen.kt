package com.example.ui

import android.view.ViewGroup
import android.widget.FrameLayout

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

import com.example.browser.RestrictedWebViewFactory
import com.example.domain.EngineConfig
import com.example.domain.EngineSnapshot
import com.example.domain.SiteTarget
import com.example.domain.TaskMode

import com.example.ui.theme.BlockedRose
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PrOrangePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun BrowserScreen(
    activeSite: SiteTarget,
    config: EngineConfig,
    snapshot: EngineSnapshot,
    factory: RestrictedWebViewFactory,
    onSelectSite: (SiteTarget) -> Unit,
    onBackToMenu: () -> Unit,
    onToggleEngine: () -> Unit,
    onSelectMode: (TaskMode) -> Unit,
    onToggleDataSaver: (Boolean) -> Unit,
    onToggleSoftwareRendering: (Boolean) -> Unit
) {

    var modeMenuOpen by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {

        // Barre supérieure Liquid Glass
        GlassPanel(
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(
                bottomStart = 26.dp,
                bottomEnd = 26.dp
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // Plateformes et Start / Stop
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {

                    SiteTarget.available.forEach { target ->

                        val selected = activeSite == target

                        val shortLabel = when (target) {
                            SiteTarget.PR_SOCIAL -> "PR.SOCIAL"
                            SiteTarget.INSTAGRAM -> "Instagram"
                            SiteTarget.TIKTOK -> "TikTok"
                        }

                        val segmentColor by animateColorAsState(
                            targetValue = if (selected) {
                                PrOrangePrimary
                            } else {
                                Color(0x66262933)
                            },
                            label = "platform_segment"
                        )

                        Surface(
                            color = segmentColor,
                            shape = RoundedCornerShape(15.dp),
                            border = BorderStroke(
                                1.dp,
                                if (selected) {
                                    PrOrangePrimary.copy(alpha = 0.5f)
                                } else {
                                    GlassBorder
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clickable {
                                    onSelectSite(target)
                                }
                        ) {

                            Box(
                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    text = shortLabel,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Medium
                                    },
                                    color = if (selected) {
                                        ObsidianBg
                                    } else {
                                        TextPrimary
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onToggleEngine,
                        shape = RoundedCornerShape(15.dp),
                        contentPadding = PaddingValues(
                            horizontal = 12.dp,
                            vertical = 0.dp
                        ),
                        modifier = Modifier.height(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (snapshot.isRunning) {
                                BlockedRose
                            } else {
                                PrOrangePrimary
                            },
                            contentColor = if (snapshot.isRunning) {
                                Color.White
                            } else {
                                ObsidianBg
                            }
                        )
                    ) {

                        Text(
                            text = if (snapshot.isRunning) {
                                "STOP"
                            } else {
                                "START"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Sélecteur de mode et commandes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Box {

                        Surface(
                            color = ObsidianElevated.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(15.dp),
                            border = BorderStroke(1.dp, GlassBorder),
                            modifier = Modifier.clickable {
                                modeMenuOpen = true
                            }
                        ) {

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(
                                    horizontal = 10.dp,
                                    vertical = 7.dp
                                )
                            ) {

                                Text(
                                    text = "Mode : ${config.taskMode.label}",
                                    fontSize = 11.sp,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = PrOrangePrimary
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = modeMenuOpen,
                            onDismissRequest = {
                                modeMenuOpen = false
                            },
                            containerColor = ObsidianElevated,
                            shape = RoundedCornerShape(18.dp)
                        ) {

                            TaskMode.available.forEach { mode ->

                                DropdownMenuItem(
                                    text = {

                                        Text(
                                            text = mode.label,
                                            fontSize = 12.sp,
                                            fontWeight = if (
                                                mode == config.taskMode
                                            ) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            },
                                            color = if (
                                                mode == config.taskMode
                                            ) {
                                                PrOrangePrimary
                                            } else {
                                                TextPrimary
                                            }
                                        )
                                    },

                                    trailingIcon = {

                                        if (mode == config.taskMode) {

                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Mode actif",
                                                tint = PrOrangePrimary
                                            )
                                        }
                                    },

                                    onClick = {
                                        onSelectMode(mode)
                                        modeMenuOpen = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        IconButton(
                            onClick = {
                                factory.getOrCreate(activeSite).reload()
                            }
                        ) {

                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Actualiser",
                                tint = PrOrangePrimary
                            )
                        }

                        IconButton(
                            onClick = onBackToMenu,
                            enabled = !snapshot.isRunning
                        ) {

                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "Menu principal",
                                tint = if (snapshot.isRunning) {
                                    TextMuted
                                } else {
                                    PrOrangePrimary
                                }
                            )
                        }

                        Text(
                            text = "${snapshot.batchCompleted}/${config.batchTaskLimit} · ${snapshot.stats.formattedBalance}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        // Zone WebView : conservée, sans recréation volontaire
        AndroidView(
            factory = { ctx ->

                FrameLayout(ctx).apply {

                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },

            update = { container ->

                val targetView = factory.getOrCreate(activeSite)

                if (
                    container.childCount != 1 ||
                    container.getChildAt(0) !== targetView
                ) {

                    container.removeAllViews()

                    (targetView.parent as? ViewGroup)
                        ?.removeView(targetView)

                    targetView.layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )

                    container.addView(targetView)
                }
            },

            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}