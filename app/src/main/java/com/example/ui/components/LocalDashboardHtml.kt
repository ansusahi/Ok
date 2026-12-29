package com.example.ui.components

import com.example.data.local.WorkspaceProfileEntity
import com.example.data.model.WorkspaceTab

object LocalDashboardHtml {
    private fun escapeHtml(raw: String): String = raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")

    fun build(
        profile: WorkspaceProfileEntity,
        activeTab: WorkspaceTab,
        activeCode: String,
        darkMode: Boolean,
        blockLoading: Boolean,
        animationsEnabled: Boolean
    ): String {
        val bg = if (darkMode) "#0E141F" else "#F4F7FB"
        val card = if (darkMode) "#172030" else "#FFFFFF"
        val border = if (darkMode) "#28374F" else "#D5DFEB"
        val textPrimary = if (darkMode) "#F1F5F9" else "#0F172A"
        val textMuted = if (darkMode) "#94A3B8" else "#475569"
        val accent = when (profile.accentIndex % 3) {
            0 -> if (darkMode) "#22D3EE" else "#0891B2"
            1 -> if (darkMode) "#10B981" else "#059669"
            else -> if (darkMode) "#F59E0B" else "#D97706"
        }
        val animCss = if (animationsEnabled) {
            "@keyframes pulse { 0%,100%{opacity:.55;transform:scale(1);} 50%{opacity:1;transform:scale(1.15);} } .dot{animation:pulse 1.8s infinite;}"
        } else {
            "*{transition:none!important;animation:none!important;}"
        }

        val safeName = escapeHtml(profile.name)
        val safeTag = escapeHtml(profile.tag)
        val safeAmount = escapeHtml(profile.trackedAmount.ifBlank { "0.00" })
        val safeTab = escapeHtml(activeTab.label)
        val safeCode = escapeHtml(activeCode.ifBlank { "No queued code" })

        val tabHint = when (activeTab) {
            WorkspaceTab.HOME -> "Workspace dashboard ready. Configure a live https:// URL in IDs to load an external portal."
            WorkspaceTab.GIFT -> "Gift Page slot ready. Paste a code in the queue strip and copy directly into your target portal."
            WorkspaceTab.ACTIVITY -> "Activity view ready. Switch tabs or enable Omni mode to synchronize across active slots."
            WorkspaceTab.ACCOUNT -> "Account login slot ready. Sign in directly inside your configured https:// workspace URL."
        }

        val statusChip = if (blockLoading) "Low-Bandwidth Mode" else "Standard Render"

        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8"/>
              <meta name="viewport" content="width=device-width,initial-scale=1"/>
              <style>
                $animCss
                body {
                  margin: 0;
                  padding: 12px;
                  background: $bg;
                  color: $textPrimary;
                  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
                  box-sizing: border-box;
                }
                .shell {
                  background: $card;
                  border: 1px solid $border;
                  border-radius: 14px;
                  padding: 12px;
                }
                .row {
                  display: flex;
                  align-items: center;
                  justify-content: space-between;
                  gap: 8px;
                }
                .brand {
                  display: flex;
                  align-items: center;
                  gap: 8px;
                }
                .dot {
                  width: 9px;
                  height: 9px;
                  border-radius: 50%;
                  background: $accent;
                  flex-shrink: 0;
                }
                .title {
                  font-size: 14px;
                  font-weight: 700;
                  letter-spacing: 0.2px;
                }
                .tag {
                  font-size: 10px;
                  color: $accent;
                  border: 1px solid $accent;
                  border-radius: 999px;
                  padding: 2px 7px;
                  font-weight: 600;
                }
                .amount-box {
                  margin-top: 10px;
                  padding: 10px 12px;
                  border-radius: 10px;
                  background: $bg;
                  border: 1px dashed $border;
                  display: flex;
                  align-items: baseline;
                  justify-content: space-between;
                }
                .label {
                  font-size: 11px;
                  color: $textMuted;
                  text-transform: uppercase;
                  letter-spacing: 0.6px;
                }
                .amount {
                  font-family: monospace;
                  font-size: 18px;
                  font-weight: 700;
                  color: $accent;
                }
                .code-pill {
                  margin-top: 10px;
                  padding: 8px 10px;
                  border-radius: 10px;
                  border: 1px solid $border;
                  background: $bg;
                  font-family: monospace;
                  font-size: 12px;
                  color: $textPrimary;
                  word-break: break-all;
                }
                .hint {
                  margin-top: 10px;
                  font-size: 12px;
                  line-height: 1.45;
                  color: $textMuted;
                }
                .foot {
                  margin-top: 10px;
                  display: flex;
                  justify-content: space-between;
                  font-size: 10px;
                  color: $textMuted;
                  border-top: 1px solid $border;
                  padding-top: 8px;
                }
              </style>
            </head>
            <body>
              <div class="shell">
                <div class="row">
                  <div class="brand">
                    <span class="dot"></span>
                    <span class="title">$safeName</span>
                    <span class="tag">$safeTag</span>
                  </div>
                  <span style="font-size:11px;color:$accent;font-weight:600;">$safeTab</span>
                </div>
                <div class="amount-box">
                  <span class="label">Tracked Value</span>
                  <span class="amount">$safeAmount</span>
                </div>
                <div class="code-pill">
                  <span class="label" style="display:block;margin-bottom:3px;">Active Queue Code</span>
                  $safeCode
                </div>
                <div class="hint">$tabHint</div>
                <div class="foot">
                  <span>Local Dashboard</span>
                  <span>$statusChip</span>
                </div>
              </div>
            </body>
            </html>
        """.trimIndent()
    }
}
