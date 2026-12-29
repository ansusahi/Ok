package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.DeckSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<DeckSettings> = _settings.asStateFlow()

    private fun loadSettings(): DeckSettings = DeckSettings(
        autoMode = prefs.getBoolean(KEY_AUTO, false),
        omniMode = prefs.getBoolean(KEY_OMNI, false),
        filterEnabled = prefs.getBoolean(KEY_FILTER, false),
        popupGuard = prefs.getBoolean(KEY_POPUP_X, true),
        ocrAssistEnabled = prefs.getBoolean(KEY_OCR_ASSIST, false),
        multiTap = prefs.getBoolean(KEY_MULTI_TAP, false),
        keyboardFull = prefs.getBoolean(KEY_KEYBOARD_FULL, false),
        blockLoading = prefs.getBoolean(KEY_BLOCK_LOADING, false),
        fullUi = prefs.getBoolean(KEY_FULL_UI, true),
        verticalScroll = prefs.getBoolean(KEY_VERTICAL_SCROLL, true),
        gridView = prefs.getBoolean(KEY_GRID_VIEW, false),
        darkMode = prefs.getBoolean(KEY_DARK_MODE, true),
        webViewAnimations = prefs.getBoolean(KEY_WEBVIEW_ANIM, false),
        crossProfileSync = prefs.getBoolean(KEY_CROSS_SYNC, false),
        multiCodeSelector = prefs.getBoolean(KEY_MULTI_CODE, false),
        controlBarExpanded = prefs.getBoolean(KEY_BAR_EXPANDED, true),
        tgApiEndpoint = prefs.getString(KEY_TG_API, "") ?: ""
    )

    fun update(transform: (DeckSettings) -> DeckSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        prefs.edit().apply {
            putBoolean(KEY_AUTO, next.autoMode)
            putBoolean(KEY_OMNI, next.omniMode)
            putBoolean(KEY_FILTER, next.filterEnabled)
            putBoolean(KEY_POPUP_X, next.popupGuard)
            putBoolean(KEY_OCR_ASSIST, next.ocrAssistEnabled)
            putBoolean(KEY_MULTI_TAP, next.multiTap)
            putBoolean(KEY_KEYBOARD_FULL, next.keyboardFull)
            putBoolean(KEY_BLOCK_LOADING, next.blockLoading)
            putBoolean(KEY_FULL_UI, next.fullUi)
            putBoolean(KEY_VERTICAL_SCROLL, next.verticalScroll)
            putBoolean(KEY_GRID_VIEW, next.gridView)
            putBoolean(KEY_DARK_MODE, next.darkMode)
            putBoolean(KEY_WEBVIEW_ANIM, next.webViewAnimations)
            putBoolean(KEY_CROSS_SYNC, next.crossProfileSync)
            putBoolean(KEY_MULTI_CODE, next.multiCodeSelector)
            putBoolean(KEY_BAR_EXPANDED, next.controlBarExpanded)
            putString(KEY_TG_API, next.tgApiEndpoint)
            apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "multideck_preferences"
        private const val KEY_AUTO = "auto_mode"
        private const val KEY_OMNI = "omni_mode"
        private const val KEY_FILTER = "filter_enabled"
        private const val KEY_POPUP_X = "popup_x"
        private const val KEY_OCR_ASSIST = "ocr_assist"
        private const val KEY_MULTI_TAP = "multi_tap"
        private const val KEY_KEYBOARD_FULL = "keyboard_full"
        private const val KEY_BLOCK_LOADING = "block_loading"
        private const val KEY_FULL_UI = "full_ui"
        private const val KEY_VERTICAL_SCROLL = "vertical_scroll"
        private const val KEY_GRID_VIEW = "grid_view"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_WEBVIEW_ANIM = "webview_anim"
        private const val KEY_CROSS_SYNC = "cross_sync"
        private const val KEY_MULTI_CODE = "multi_code"
        private const val KEY_BAR_EXPANDED = "bar_expanded"
        private const val KEY_TG_API = "tg_api_endpoint"
    }
}
