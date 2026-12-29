package com.example.data.model

data class DeckSettings(
    val autoMode: Boolean = false,
    val omniMode: Boolean = false,
    val filterEnabled: Boolean = false,
    val popupGuard: Boolean = true,
    val ocrAssistEnabled: Boolean = false,
    val multiTap: Boolean = false,
    val keyboardFull: Boolean = false,
    val blockLoading: Boolean = false,
    val fullUi: Boolean = true,
    val verticalScroll: Boolean = true,
    val gridView: Boolean = false,
    val darkMode: Boolean = true,
    val webViewAnimations: Boolean = false,
    val crossProfileSync: Boolean = false,
    val multiCodeSelector: Boolean = false,
    val controlBarExpanded: Boolean = true,
    val tgApiEndpoint: String = ""
)

enum class WorkspaceTab(val label: String) {
    HOME("Home"),
    GIFT("Gift Page"),
    ACTIVITY("Activity"),
    ACCOUNT("Account")
}
