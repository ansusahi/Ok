package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.MultiDeckUiState
import com.example.ui.viewmodel.MultiDeckViewModel

@Composable
fun ControlsScreen(
    uiState: MultiDeckUiState,
    viewModel: MultiDeckViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = uiState.settings
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_deck_banner)
    } else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("controls_screen"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = R.drawable.img_deck_banner,
                        contentDescription = stringResource(R.string.cd_deck_banner),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 7.5f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Layout & WebView Display Section
        item {
            SectionHeader(title = stringResource(R.string.section_layout_display))
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column {
                    SettingToggleRow(
                        icon = Icons.Filled.DarkMode,
                        title = stringResource(R.string.toggle_dark_mode),
                        subtitle = "Obsidian control palette with high-contrast accents",
                        checked = settings.darkMode,
                        onToggle = viewModel::toggleDarkMode,
                        testTag = "switch_dark_mode"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingToggleRow(
                        icon = Icons.Filled.Animation,
                        title = stringResource(R.string.toggle_webview_anim),
                        subtitle = "Reduce CSS transitions when switched off",
                        checked = settings.webViewAnimations,
                        onToggle = viewModel::toggleWebViewAnimations,
                        testTag = "switch_webview_anim"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingToggleRow(
                        icon = Icons.Filled.Fullscreen,
                        title = stringResource(R.string.toggle_full_ui),
                        subtitle = "Use expanded viewport height for workspace cards",
                        checked = settings.fullUi,
                        onToggle = viewModel::toggleFullUi,
                        testTag = "switch_full_ui"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingToggleRow(
                        icon = Icons.Filled.SwapVert,
                        title = stringResource(R.string.toggle_vertical_scroll),
                        subtitle = "Stack panes vertically instead of horizontal carousel",
                        checked = settings.verticalScroll,
                        onToggle = viewModel::toggleVerticalScroll,
                        testTag = "switch_vertical_scroll"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingToggleRow(
                        icon = Icons.Filled.GridView,
                        title = stringResource(R.string.toggle_grid_view),
                        subtitle = "Display active workspaces in a 2-column grid",
                        checked = settings.gridView,
                        onToggle = viewModel::toggleGridView,
                        testTag = "switch_grid_view"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingToggleRow(
                        icon = Icons.Filled.Block,
                        title = stringResource(R.string.toggle_block_loading),
                        subtitle = "Block remote WebView images for faster low-bandwidth loads",
                        checked = settings.blockLoading,
                        onToggle = viewModel::toggleBlockLoading,
                        testTag = "switch_block_loading"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingToggleRow(
                        icon = Icons.Filled.Keyboard,
                        title = stringResource(R.string.toggle_keyboard_full),
                        subtitle = "Prefer expanded IME spacing inside forms",
                        checked = settings.keyboardFull,
                        onToggle = viewModel::toggleKeyboardFull,
                        testTag = "switch_keyboard_full"
                    )
                }
            }
        }

        // Queue & Code Assist Section
        item {
            SectionHeader(title = stringResource(R.string.section_automation_assist))
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column {
                    SettingToggleRow(
                        icon = Icons.Filled.AutoAwesome,
                        title = stringResource(R.string.toggle_auto),
                        subtitle = "Auto-advance focus to next slot after marking code used",
                        checked = settings.autoMode,
                        onToggle = viewModel::toggleAutoMode,
                        testTag = "switch_auto_mode"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingToggleRow(
                        icon = Icons.Filled.Layers,
                        title = stringResource(R.string.toggle_omni),
                        subtitle = "Broadcast tab switches & reloads across all active slots",
                        checked = settings.omniMode,
                        onToggle = viewModel::toggleOmniMode,
                        testTag = "switch_omni_mode"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingToggleRow(
                        icon = Icons.Filled.FilterAlt,
                        title = stringResource(R.string.toggle_filter),
                        subtitle = "Keep only strict alphanumeric codes when pasting",
                        checked = settings.filterEnabled,
                        onToggle = viewModel::toggleFilter,
                        testTag = "switch_filter"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingToggleRow(
                        icon = Icons.Filled.SelectAll,
                        title = stringResource(R.string.toggle_multi_code),
                        subtitle = "Enable multi-select tagging across queued code chips",
                        checked = settings.multiCodeSelector,
                        onToggle = viewModel::toggleMultiCodeSelector,
                        testTag = "switch_multi_code"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingToggleRow(
                        icon = Icons.Filled.SyncAlt,
                        title = stringResource(R.string.toggle_cross_sync),
                        subtitle = "Mirror quick-tab navigation across paired profiles",
                        checked = settings.crossProfileSync,
                        onToggle = viewModel::toggleCrossProfileSync,
                        testTag = "switch_cross_sync"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingToggleRow(
                        icon = Icons.Filled.Shield,
                        title = stringResource(R.string.toggle_popup_x),
                        subtitle = "Suppress WebView JS alert popups and extra windows",
                        checked = settings.popupGuard,
                        onToggle = viewModel::togglePopupGuard,
                        testTag = "switch_popup_x"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingToggleRow(
                        icon = Icons.Filled.TouchApp,
                        title = stringResource(R.string.toggle_multi_tap),
                        subtitle = "Quick-tap feedback preference for rapid card switching",
                        checked = settings.multiTap,
                        onToggle = viewModel::toggleMultiTap,
                        testTag = "switch_multi_tap"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingToggleRow(
                        icon = Icons.Filled.DocumentScanner,
                        title = stringResource(R.string.toggle_ocr_assist),
                        subtitle = "Manual note/text capture preference flag (no captcha bypass)",
                        checked = settings.ocrAssistEnabled,
                        onToggle = viewModel::toggleOcrAssist,
                        testTag = "switch_ocr_assist"
                    )
                }
            }
        }

        // Cache & Storage Maintenance
        item {
            SectionHeader(title = stringResource(R.string.section_cache_storage))
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CacheStatBox(
                            label = stringResource(R.string.cache_status_label),
                            value = uiState.webCacheSizeText,
                            modifier = Modifier.weight(1f)
                        )
                        CacheStatBox(
                            label = stringResource(R.string.cache_media_label),
                            value = uiState.mediaCacheSizeText,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = viewModel::clearWebCache,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("clear_cache_button")
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.action_clear_cache))
                    }
                    OutlinedButton(
                        onClick = viewModel::clearImageCssCache,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("clear_media_cache_button")
                    ) {
                        Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.action_clear_media_cache))
                    }
                }
            }
        }

        // Join Our Community Section
        item {
            SectionHeader(title = stringResource(R.string.section_community))
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CommunityTile(
                    title = stringResource(R.string.community_telegram),
                    badge = stringResource(R.string.community_tg_short),
                    icon = Icons.AutoMirrored.Filled.Send,
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = {
                        openExternalLink(context, "https://t.me/", viewModel)
                    },
                    testTag = "community_tg_button",
                    modifier = Modifier.weight(1f)
                )
                CommunityTile(
                    title = stringResource(R.string.community_youtube),
                    badge = stringResource(R.string.community_yt_short),
                    icon = Icons.Filled.PlayArrow,
                    accent = MaterialTheme.colorScheme.error,
                    onClick = {
                        openExternalLink(context, "https://youtube.com/", viewModel)
                    },
                    testTag = "community_yt_button",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { openExternalLink(context, "https://t.me/Sameer", viewModel) }
                    .testTag("contact_sameer_button"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SupportAgent,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.community_contact),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() }
        )
    }
}

@Composable
private fun CacheStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun CommunityTile(
    title: String,
    badge: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private fun openExternalLink(context: Context, url: String, viewModel: MultiDeckViewModel) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        viewModel.emitMessage("No app available to open link")
    }
}
