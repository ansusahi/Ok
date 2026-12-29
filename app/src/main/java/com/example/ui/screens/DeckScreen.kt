package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.WorkspaceTab
import com.example.ui.components.DeckActionPill
import com.example.ui.components.QueuedCodeChip
import com.example.ui.components.StatusTogglePill
import com.example.ui.components.WorkspaceWebViewCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.MultiDeckUiState
import com.example.ui.viewmodel.MultiDeckViewModel

@Composable
fun DeckScreen(
    uiState: MultiDeckUiState,
    viewModel: MultiDeckViewModel,
    onNavigateToProfiles: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var showAddCodeDialog by remember { mutableStateOf(false) }
    var manualCodeInput by remember { mutableStateOf("") }

    val settings = uiState.settings

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("deck_screen"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header Brand & Quick Paste / Hide Toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Layers,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "V9.0",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${uiState.activeProfiles.size} active · ${uiState.queuedCodes.count { !it.isUsed }} queued",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DeckActionPill(
                        text = stringResource(R.string.action_paste),
                        icon = Icons.Filled.ContentPaste,
                        onClick = {
                            val clipText = clipboard.getText()?.text
                            viewModel.pasteFromClipboardText(clipText)
                        },
                        testTag = "deck_paste_button",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        IconButton(
                            onClick = viewModel::toggleControlBarExpanded,
                            modifier = Modifier.testTag("toggle_control_bar_button")
                        ) {
                            Icon(
                                imageVector = if (settings.controlBarExpanded) Icons.Filled.KeyboardArrowUp
                                else Icons.Filled.KeyboardArrowDown,
                                contentDescription = stringResource(R.string.cd_toggle_bar),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Collapsible Control Bar (AUTO, OMNI, Filter, Popup X, Login All, Refresh All, Redeem Again, Manage IDs)
        item {
            AnimatedVisibility(
                visible = settings.controlBarExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    tonalElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusTogglePill(
                                label = stringResource(R.string.toggle_auto),
                                checked = settings.autoMode,
                                onClick = viewModel::toggleAutoMode,
                                testTag = "toggle_auto_pill",
                                accentColor = MaterialTheme.colorScheme.secondary
                            )
                            StatusTogglePill(
                                label = stringResource(R.string.toggle_omni),
                                checked = settings.omniMode,
                                onClick = viewModel::toggleOmniMode,
                                testTag = "toggle_omni_pill",
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                            StatusTogglePill(
                                label = stringResource(R.string.toggle_filter),
                                checked = settings.filterEnabled,
                                onClick = viewModel::toggleFilter,
                                testTag = "toggle_filter_pill",
                                accentColor = MaterialTheme.colorScheme.tertiary
                            )
                            StatusTogglePill(
                                label = stringResource(R.string.toggle_popup_x),
                                checked = settings.popupGuard,
                                onClick = viewModel::togglePopupGuard,
                                testTag = "toggle_popup_x_pill",
                                accentColor = MaterialTheme.colorScheme.secondary
                            )
                            StatusTogglePill(
                                label = stringResource(R.string.toggle_grid_view),
                                checked = settings.gridView,
                                onClick = viewModel::toggleGridView,
                                testTag = "toggle_grid_pill",
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DeckActionPill(
                                text = stringResource(R.string.action_login_all),
                                icon = Icons.Filled.Login,
                                onClick = viewModel::loginAll,
                                testTag = "login_all_button",
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                            DeckActionPill(
                                text = stringResource(R.string.action_refresh_all),
                                icon = Icons.Filled.Refresh,
                                onClick = viewModel::refreshAll,
                                testTag = "refresh_all_button",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            DeckActionPill(
                                text = stringResource(R.string.action_redeem_again),
                                icon = Icons.Filled.CardGiftcard,
                                onClick = viewModel::redeemAgain,
                                testTag = "redeem_again_button",
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            DeckActionPill(
                                text = stringResource(R.string.action_manage_ids),
                                icon = Icons.Filled.ManageAccounts,
                                onClick = onNavigateToProfiles,
                                testTag = "manage_ids_button",
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Dismissible Popup Guard Status Banner
        if (settings.popupGuard && uiState.popupBannerVisible) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Popup X Guard active — JS alert popups and extra windows are suppressed.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 10.dp)
                        )
                        IconButton(
                            onClick = viewModel::dismissPopupBanner,
                            modifier = Modifier.testTag("dismiss_popup_banner")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_close_popup),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Code Queue Strip
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.section_queue_strip),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (uiState.activeCodeText.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = uiState.activeCodeText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showAddCodeDialog = true },
                                modifier = Modifier.testTag("add_manual_code_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = stringResource(R.string.cd_add_code),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            if (uiState.queuedCodes.isNotEmpty()) {
                                IconButton(
                                    onClick = viewModel::clearQueue,
                                    modifier = Modifier.testTag("clear_queue_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteSweep,
                                        contentDescription = stringResource(R.string.cd_clear_queue),
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.queuedCodes.isEmpty()) {
                        Text(
                            text = stringResource(R.string.queue_empty_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(uiState.queuedCodes, key = { it.id }) { code ->
                                QueuedCodeChip(
                                    entity = code,
                                    isActive = code.code == uiState.activeCodeText,
                                    multiSelectEnabled = settings.multiCodeSelector,
                                    onTap = { viewModel.selectOrActivateCode(code) },
                                    onCopy = {
                                        clipboard.setText(AnnotatedString(code.code))
                                        viewModel.emitMessage("Copied ${code.code}")
                                    },
                                    onToggleUsed = { viewModel.markCodeUsed(code) },
                                    onDelete = { viewModel.deleteCode(code.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Workspace Profiles Deck
        if (uiState.activeProfiles.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GridView,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = stringResource(R.string.empty_profiles_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.empty_profiles_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onNavigateToProfiles,
                            modifier = Modifier.testTag("empty_manage_ids_button")
                        ) {
                            Text(stringResource(R.string.action_manage_ids))
                        }
                    }
                }
            }
        } else if (settings.gridView) {
            val rows = uiState.activeProfiles.chunked(2)
            items(rows.size) { rowIndex ->
                val pair = rows[rowIndex]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { profile ->
                        WorkspaceWebViewCard(
                            profile = profile,
                            activeTab = uiState.activeTabsByProfile[profile.id] ?: WorkspaceTab.HOME,
                            settings = settings,
                            activeCode = uiState.activeCodeText,
                            reloadToken = uiState.reloadTokensByProfile[profile.id] ?: 0,
                            clearCacheSignal = uiState.clearWebViewCacheSignal,
                            isFocused = profile.id == uiState.focusedProfileId,
                            isCompactGrid = true,
                            onFocus = { viewModel.focusProfile(profile.id) },
                            onSelectTab = { tab -> viewModel.selectTab(profile.id, tab) },
                            onRefresh = { viewModel.refreshProfile(profile.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        } else if (!settings.verticalScroll) {
            // Horizontal deck carousel when Vertical Scroll is OFF
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(uiState.activeProfiles, key = { it.id }) { profile ->
                        WorkspaceWebViewCard(
                            profile = profile,
                            activeTab = uiState.activeTabsByProfile[profile.id] ?: WorkspaceTab.HOME,
                            settings = settings,
                            activeCode = uiState.activeCodeText,
                            reloadToken = uiState.reloadTokensByProfile[profile.id] ?: 0,
                            clearCacheSignal = uiState.clearWebViewCacheSignal,
                            isFocused = profile.id == uiState.focusedProfileId,
                            isCompactGrid = false,
                            onFocus = { viewModel.focusProfile(profile.id) },
                            onSelectTab = { tab -> viewModel.selectTab(profile.id, tab) },
                            onRefresh = { viewModel.refreshProfile(profile.id) },
                            modifier = Modifier.width(330.dp)
                        )
                    }
                }
            }
        } else {
            // Default Vertical Scroll stacked workspace cards
            items(uiState.activeProfiles, key = { it.id }) { profile ->
                WorkspaceWebViewCard(
                    profile = profile,
                    activeTab = uiState.activeTabsByProfile[profile.id] ?: WorkspaceTab.HOME,
                    settings = settings,
                    activeCode = uiState.activeCodeText,
                    reloadToken = uiState.reloadTokensByProfile[profile.id] ?: 0,
                    clearCacheSignal = uiState.clearWebViewCacheSignal,
                    isFocused = profile.id == uiState.focusedProfileId,
                    isCompactGrid = false,
                    onFocus = { viewModel.focusProfile(profile.id) },
                    onSelectTab = { tab -> viewModel.selectTab(profile.id, tab) },
                    onRefresh = { viewModel.refreshProfile(profile.id) }
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showAddCodeDialog) {
        AlertDialog(
            onDismissRequest = { showAddCodeDialog = false },
            title = { Text(stringResource(R.string.action_add_manual_code)) },
            text = {
                OutlinedTextField(
                    value = manualCodeInput,
                    onValueChange = { manualCodeInput = it },
                    label = { Text("Paste one or more codes") },
                    placeholder = { Text("GIFT2026-ALPHA") },
                    singleLine = false,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_code_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addManualCode(manualCodeInput)
                        manualCodeInput = ""
                        showAddCodeDialog = false
                    },
                    modifier = Modifier.testTag("confirm_add_code_button")
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCodeDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
