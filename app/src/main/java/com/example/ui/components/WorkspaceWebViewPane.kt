package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.webkit.JsResult
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.WorkspaceProfileEntity
import com.example.data.model.DeckSettings
import com.example.data.model.WorkspaceTab
import com.example.ui.theme.JetBrainsMonoFontFamily

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WorkspaceWebViewCard(
    profile: WorkspaceProfileEntity,
    activeTab: WorkspaceTab,
    settings: DeckSettings,
    activeCode: String,
    reloadToken: Int,
    clearCacheSignal: Int,
    isFocused: Boolean,
    isCompactGrid: Boolean,
    onFocus: () -> Unit,
    onSelectTab: (WorkspaceTab) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    val latestSettings by rememberUpdatedState(settings)

    val accentColor = when (profile.accentIndex % 3) {
        0 -> MaterialTheme.colorScheme.primary
        1 -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.tertiary
    }

    val targetUrl = remember(profile, activeTab) {
        when (activeTab) {
            WorkspaceTab.HOME -> profile.homeUrl.trim()
            WorkspaceTab.GIFT -> profile.giftUrl.trim().ifEmpty { profile.homeUrl.trim() }
            WorkspaceTab.ACTIVITY -> profile.activityUrl.trim().ifEmpty { profile.homeUrl.trim() }
            WorkspaceTab.ACCOUNT -> profile.accountUrl.trim().ifEmpty { profile.homeUrl.trim() }
        }
    }

    val cardBorder = if (isFocused) accentColor.copy(alpha = 0.85f)
    else MaterialTheme.colorScheme.outline

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("workspace_card_${profile.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isFocused) 1.5.dp else 1.dp, cardBorder),
        tonalElevation = if (isFocused) 4.dp else 1.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onFocus)
                    .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = accentColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = profile.tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1
                            )
                        }
                    }
                    Text(
                        text = targetUrl.ifEmpty { "Local Dashboard · ${activeTab.label}" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // Tracked Value Badge (e.g. 15.00)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = profile.trackedAmount.ifBlank { "0.00" },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        maxLines = 1
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("refresh_pane_${profile.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh ${profile.name}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (!isCompactGrid) {
                    IconButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier.testTag("expand_pane_${profile.id}")
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Filled.CloseFullscreen else Icons.Filled.OpenInFull,
                            contentDescription = "Toggle height for ${profile.name}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Loading progress strip
            AnimatedVisibility(visible = isLoading && progress in 1..99) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp),
                    color = accentColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            // WebView Viewport
            val paneHeight = when {
                isCompactGrid -> 195.dp
                expanded -> 400.dp
                settings.fullUi -> 230.dp
                else -> 185.dp
            }

            var webViewRef by remember { mutableStateOf<WebView?>(null) }
            var lastLoadedKey by remember { mutableStateOf("") }
            var lastClearSignal by remember { mutableIntStateOf(clearCacheSignal) }

            DisposableEffect(profile.id) {
                onDispose {
                    webViewRef?.destroy()
                    webViewRef = null
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(paneHeight)
                    .padding(horizontal = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.background)
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        WebView(context).apply {
                            webViewRef = this
                            setBackgroundColor(AndroidColor.TRANSPARENT)
                            val webSettings = this.settings
                            webSettings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                databaseEnabled = false
                                allowFileAccess = false
                                allowContentAccess = false
                                cacheMode = WebSettings.LOAD_DEFAULT
                                setSupportMultipleWindows(false)
                            }
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val scheme = request?.url?.scheme?.lowercase()
                                    return scheme != "https" && scheme != "about" && scheme != "data"
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    isLoading = false
                                    if (!latestSettings.webViewAnimations) {
                                        view?.evaluateJavascript(
                                            "(function(){var s=document.createElement('style');s.innerHTML='*{transition:none!important;animation:none!important;}';document.head&&document.head.appendChild(s);})();",
                                            null
                                        )
                                    }
                                }
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress
                                    isLoading = newProgress in 1..99
                                }

                                override fun onJsAlert(
                                    view: WebView?,
                                    url: String?,
                                    message: String?,
                                    result: JsResult?
                                ): Boolean {
                                    if (latestSettings.popupGuard) {
                                        result?.cancel()
                                        return true
                                    }
                                    return super.onJsAlert(view, url, message, result)
                                }
                            }
                        }
                    },
                    update = { webView ->
                        webView.settings.loadsImagesAutomatically = !settings.blockLoading
                        webView.settings.blockNetworkImage = settings.blockLoading
                        webView.settings.javaScriptCanOpenWindowsAutomatically = !settings.popupGuard

                        if (clearCacheSignal != lastClearSignal) {
                            lastClearSignal = clearCacheSignal
                            webView.clearCache(true)
                        }

                        val renderKey = listOf(
                            targetUrl,
                            activeTab.name,
                            activeCode,
                            settings.darkMode,
                            settings.blockLoading,
                            settings.webViewAnimations,
                            reloadToken
                        ).joinToString("|")

                        if (renderKey != lastLoadedKey) {
                            lastLoadedKey = renderKey
                            if (targetUrl.startsWith("https://", ignoreCase = true)) {
                                webView.loadUrl(targetUrl)
                            } else {
                                val html = LocalDashboardHtml.build(
                                    profile = profile,
                                    activeTab = activeTab,
                                    activeCode = activeCode,
                                    darkMode = settings.darkMode,
                                    blockLoading = settings.blockLoading,
                                    animationsEnabled = settings.webViewAnimations
                                )
                                webView.loadDataWithBaseURL(
                                    "https://multideck.local/",
                                    html,
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                            }
                        }
                    }
                )
            }

            // Quick Tabs Row inside card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                WorkspaceTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    val icon = when (tab) {
                        WorkspaceTab.HOME -> Icons.Filled.Home
                        WorkspaceTab.GIFT -> Icons.Filled.CardGiftcard
                        WorkspaceTab.ACTIVITY -> Icons.Filled.Timeline
                        WorkspaceTab.ACCOUNT -> Icons.Filled.Person
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectTab(tab) }
                            .testTag("tab_${profile.id}_${tab.name.lowercase()}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) accentColor.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) accentColor.copy(alpha = 0.65f)
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = if (selected) accentColor
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (isCompactGrid && tab == WorkspaceTab.GIFT) "Gift"
                                else if (isCompactGrid && tab == WorkspaceTab.ACTIVITY) "Act"
                                else if (isCompactGrid && tab == WorkspaceTab.ACCOUNT) "Acct"
                                else tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) accentColor
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
