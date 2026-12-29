package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.MonitorConfigEntity
import com.example.data.local.QueuedCodeEntity
import com.example.data.local.WorkspaceProfileEntity
import com.example.data.model.DeckSettings
import com.example.data.model.WorkspaceTab
import com.example.data.repository.MultiDeckRepository
import com.example.data.repository.SettingsRepository
import com.example.data.util.CodeParser
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MultiDeckUiState(
    val settings: DeckSettings = DeckSettings(),
    val allProfiles: List<WorkspaceProfileEntity> = emptyList(),
    val activeProfiles: List<WorkspaceProfileEntity> = emptyList(),
    val queuedCodes: List<QueuedCodeEntity> = emptyList(),
    val monitors: List<MonitorConfigEntity> = emptyList(),
    val activeTabsByProfile: Map<Long, WorkspaceTab> = emptyMap(),
    val reloadTokensByProfile: Map<Long, Int> = emptyMap(),
    val activeCodeText: String = "",
    val focusedProfileId: Long? = null,
    val webCacheSizeText: String = "0 KB",
    val mediaCacheSizeText: String = "0 KB",
    val popupBannerVisible: Boolean = true,
    val clearWebViewCacheSignal: Int = 0
)

class MultiDeckViewModel(
    private val repository: MultiDeckRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _activeTabs = MutableStateFlow<Map<Long, WorkspaceTab>>(emptyMap())
    private val _reloadTokens = MutableStateFlow<Map<Long, Int>>(emptyMap())
    private val _activeCodeText = MutableStateFlow("")
    private val _focusedProfileId = MutableStateFlow<Long?>(null)
    private val _webCacheSize = MutableStateFlow("0 KB")
    private val _mediaCacheSize = MutableStateFlow("0 KB")
    private val _popupBannerVisible = MutableStateFlow(true)
    private val _clearWebViewCacheSignal = MutableStateFlow(0)

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val uiState: StateFlow<MultiDeckUiState> = combine(
        combine(
            settingsRepository.settings,
            repository.allProfiles,
            repository.activeProfiles,
            repository.queuedCodes,
            repository.monitors
        ) { settings, allProfiles, activeProfiles, codes, monitors ->
            BaseData(settings, allProfiles, activeProfiles, codes, monitors)
        },
        combine(
            _activeTabs,
            _reloadTokens,
            _activeCodeText,
            _focusedProfileId
        ) { tabs, reloads, code, focused ->
            SessionState(tabs, reloads, code, focused)
        },
        combine(
            _webCacheSize,
            _mediaCacheSize,
            _popupBannerVisible,
            _clearWebViewCacheSignal
        ) { webCache, mediaCache, popupVisible, clearSignal ->
            RuntimeState(webCache, mediaCache, popupVisible, clearSignal)
        }
    ) { base, session, runtime ->
        val effectiveCode = session.activeCodeText.ifEmpty {
            base.codes.firstOrNull { !it.isUsed }?.code ?: ""
        }
        val effectiveFocused = session.focusedProfileId
            ?.takeIf { id -> base.activeProfiles.any { it.id == id } }
            ?: base.activeProfiles.firstOrNull()?.id

        MultiDeckUiState(
            settings = base.settings,
            allProfiles = base.allProfiles,
            activeProfiles = base.activeProfiles,
            queuedCodes = base.codes,
            monitors = base.monitors,
            activeTabsByProfile = session.activeTabs,
            reloadTokensByProfile = session.reloadTokens,
            activeCodeText = effectiveCode,
            focusedProfileId = effectiveFocused,
            webCacheSizeText = runtime.webCache,
            mediaCacheSizeText = runtime.mediaCache,
            popupBannerVisible = runtime.popupVisible,
            clearWebViewCacheSignal = runtime.clearSignal
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MultiDeckUiState()
    )

    init {
        refreshCacheSizes()
    }

    // ---- Toggle Actions ----
    fun toggleAutoMode() = settingsRepository.update { it.copy(autoMode = !it.autoMode) }
    fun toggleOmniMode() = settingsRepository.update { it.copy(omniMode = !it.omniMode) }
    fun toggleFilter() = settingsRepository.update { it.copy(filterEnabled = !it.filterEnabled) }
    fun togglePopupGuard() {
        settingsRepository.update { it.copy(popupGuard = !it.popupGuard) }
        _popupBannerVisible.value = !settingsRepository.settings.value.popupGuard
    }
    fun dismissPopupBanner() { _popupBannerVisible.value = false }
    fun toggleOcrAssist() = settingsRepository.update { it.copy(ocrAssistEnabled = !it.ocrAssistEnabled) }
    fun toggleMultiTap() = settingsRepository.update { it.copy(multiTap = !it.multiTap) }
    fun toggleKeyboardFull() = settingsRepository.update { it.copy(keyboardFull = !it.keyboardFull) }
    fun toggleBlockLoading() {
        settingsRepository.update { it.copy(blockLoading = !it.blockLoading) }
        refreshAll()
    }
    fun toggleFullUi() = settingsRepository.update { it.copy(fullUi = !it.fullUi) }
    fun toggleVerticalScroll() = settingsRepository.update { it.copy(verticalScroll = !it.verticalScroll) }
    fun toggleGridView() = settingsRepository.update { it.copy(gridView = !it.gridView) }
    fun toggleDarkMode() = settingsRepository.update { it.copy(darkMode = !it.darkMode) }
    fun toggleWebViewAnimations() = settingsRepository.update { it.copy(webViewAnimations = !it.webViewAnimations) }
    fun toggleCrossProfileSync() = settingsRepository.update { it.copy(crossProfileSync = !it.crossProfileSync) }
    fun toggleMultiCodeSelector() {
        val next = !settingsRepository.settings.value.multiCodeSelector
        settingsRepository.update { it.copy(multiCodeSelector = next) }
        if (!next) {
            viewModelScope.launch { repository.clearCodeSelections() }
        }
    }
    fun toggleControlBarExpanded() = settingsRepository.update {
        it.copy(controlBarExpanded = !it.controlBarExpanded)
    }

    fun saveTgApiEndpoint(endpoint: String) {
        settingsRepository.update { it.copy(tgApiEndpoint = endpoint.trim()) }
        emitMessage("API configuration saved locally")
    }

    // ---- Session & Navigation Actions ----
    fun selectTab(profileId: Long, tab: WorkspaceTab) {
        val settings = settingsRepository.settings.value
        val targets = if (settings.omniMode || settings.crossProfileSync) {
            uiState.value.activeProfiles.map { it.id }
        } else {
            listOf(profileId)
        }
        _activeTabs.update { current ->
            val updated = current.toMutableMap()
            targets.forEach { updated[it] = tab }
            updated
        }
        _focusedProfileId.value = profileId
    }

    fun focusProfile(profileId: Long) {
        _focusedProfileId.value = profileId
    }

    fun refreshProfile(profileId: Long) {
        _reloadTokens.update { current ->
            current + (profileId to ((current[profileId] ?: 0) + 1))
        }
    }

    fun refreshAll() {
        val activeIds = uiState.value.activeProfiles.map { it.id }
        _reloadTokens.update { current ->
            val updated = current.toMutableMap()
            activeIds.forEach { id -> updated[id] = (updated[id] ?: 0) + 1 }
            updated
        }
        emitMessage("Refreshed all active panes")
    }

    fun loginAll() {
        val activeIds = uiState.value.activeProfiles.map { it.id }
        _activeTabs.update { current ->
            val updated = current.toMutableMap()
            activeIds.forEach { id -> updated[id] = WorkspaceTab.ACCOUNT }
            updated
        }
        emitMessage("Switched all active panes to Account tab")
    }

    fun redeemAgain() {
        val settings = settingsRepository.settings.value
        val targets = if (settings.omniMode) {
            uiState.value.activeProfiles.map { it.id }
        } else {
            listOfNotNull(uiState.value.focusedProfileId ?: uiState.value.activeProfiles.firstOrNull()?.id)
        }
        _activeTabs.update { current ->
            val updated = current.toMutableMap()
            targets.forEach { id -> updated[id] = WorkspaceTab.GIFT }
            updated
        }
        _reloadTokens.update { current ->
            val updated = current.toMutableMap()
            targets.forEach { id -> updated[id] = (updated[id] ?: 0) + 1 }
            updated
        }
        emitMessage("Reloaded Gift Page with active code")
    }

    // ---- Code Queue Actions ----
    fun pasteFromClipboardText(rawText: String?) {
        if (rawText.isNullOrBlank()) {
            emitMessage("Clipboard is empty")
            return
        }
        val filterEnabled = settingsRepository.settings.value.filterEnabled
        viewModelScope.launch {
            val count = repository.addCodesFromText(rawText, filterEnabled, "Clipboard")
            if (count > 0) {
                val parsedFirst = CodeParser.extractCodes(rawText, filterEnabled).firstOrNull().orEmpty()
                _activeCodeText.value = parsedFirst
                emitMessage(
                    if (count == 1) "Queued 1 code: $parsedFirst"
                    else "Queued $count codes"
                )
            } else {
                emitMessage(
                    if (filterEnabled) "No valid alphanumeric codes matched Filter"
                    else "No codes found in clipboard"
                )
            }
        }
    }

    fun addManualCode(rawText: String) {
        if (rawText.isBlank()) return
        viewModelScope.launch {
            val count = repository.addCodesFromText(
                rawText = rawText,
                filterEnabled = settingsRepository.settings.value.filterEnabled,
                source = "Manual"
            )
            if (count > 0) {
                _activeCodeText.value = CodeParser.extractCodes(
                    rawText,
                    settingsRepository.settings.value.filterEnabled
                ).firstOrNull().orEmpty()
                emitMessage("Added $count code${if (count == 1) "" else "s"} to queue")
            } else {
                emitMessage("Code did not match active filter")
            }
        }
    }

    fun selectOrActivateCode(code: QueuedCodeEntity) {
        val multi = settingsRepository.settings.value.multiCodeSelector
        _activeCodeText.value = code.code
        if (multi) {
            viewModelScope.launch { repository.toggleCodeSelected(code) }
        }
    }

    fun markCodeUsed(code: QueuedCodeEntity) {
        viewModelScope.launch {
            repository.setCodeUsed(code.id, !code.isUsed)
            if (!code.isUsed && settingsRepository.settings.value.autoMode) {
                val next = uiState.value.queuedCodes.firstOrNull { !it.isUsed && it.id != code.id }
                _activeCodeText.value = next?.code.orEmpty()
                val active = uiState.value.activeProfiles
                if (active.size > 1) {
                    val currentIdx = active.indexOfFirst { it.id == uiState.value.focusedProfileId }
                    val nextProfile = active[(currentIdx + 1) % active.size]
                    _focusedProfileId.value = nextProfile.id
                }
            }
        }
    }

    fun deleteCode(id: Long) {
        viewModelScope.launch { repository.deleteCode(id) }
    }

    fun clearQueue() {
        _activeCodeText.value = ""
        viewModelScope.launch {
            repository.clearQueue()
            emitMessage("Code queue cleared")
        }
    }

    // ---- Profile CRUD ----
    fun saveProfile(profile: WorkspaceProfileEntity) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            emitMessage("Saved ${profile.name}")
        }
    }

    fun toggleProfileActive(profile: WorkspaceProfileEntity) {
        viewModelScope.launch {
            repository.saveProfile(profile.copy(isActiveInDeck = !profile.isActiveInDeck))
        }
    }

    fun deleteProfile(profile: WorkspaceProfileEntity) {
        viewModelScope.launch {
            repository.deleteProfile(profile)
            emitMessage("Removed ${profile.name}")
        }
    }

    // ---- Monitor CRUD ----
    fun saveMonitor(monitor: MonitorConfigEntity) {
        viewModelScope.launch {
            repository.saveMonitor(monitor)
            emitMessage("Saved monitor ${monitor.name}")
        }
    }

    fun toggleMonitorEnabled(monitor: MonitorConfigEntity) {
        viewModelScope.launch {
            repository.saveMonitor(monitor.copy(isEnabled = !monitor.isEnabled))
        }
    }

    fun deleteMonitor(monitor: MonitorConfigEntity) {
        viewModelScope.launch {
            repository.deleteMonitor(monitor)
            emitMessage("Deleted monitor ${monitor.name}")
        }
    }

    // ---- Cache Maintenance ----
    fun refreshCacheSizes() {
        viewModelScope.launch {
            val (web, media) = repository.measureCacheBytes()
            _webCacheSize.value = CodeParser.formatBytes(web)
            _mediaCacheSize.value = CodeParser.formatBytes(media)
        }
    }

    fun clearWebCache() {
        viewModelScope.launch {
            _clearWebViewCacheSignal.update { it + 1 }
            val freed = repository.clearWebCache()
            refreshCacheSizes()
            emitMessage("WebView cache cleared (${CodeParser.formatBytes(freed)})")
        }
    }

    fun clearImageCssCache() {
        viewModelScope.launch {
            _clearWebViewCacheSignal.update { it + 1 }
            val freed = repository.clearImageCssCache()
            refreshCacheSizes()
            emitMessage("Image & CSS cache cleared (${CodeParser.formatBytes(freed)})")
        }
    }

    fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    private data class BaseData(
        val settings: DeckSettings,
        val allProfiles: List<WorkspaceProfileEntity>,
        val activeProfiles: List<WorkspaceProfileEntity>,
        val codes: List<QueuedCodeEntity>,
        val monitors: List<MonitorConfigEntity>
    )

    private data class SessionState(
        val activeTabs: Map<Long, WorkspaceTab>,
        val reloadTokens: Map<Long, Int>,
        val activeCodeText: String,
        val focusedProfileId: Long?
    )

    private data class RuntimeState(
        val webCache: String,
        val mediaCache: String,
        val popupVisible: Boolean,
        val clearSignal: Int
    )

    class Factory(
        private val repository: MultiDeckRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MultiDeckViewModel(repository, settingsRepository) as T
        }
    }
}
