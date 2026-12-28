package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.EnGuardiaContainer
import com.example.data.local.ScanHistoryEntity
import com.example.data.repository.OnboardingPreferencesRepository
import com.example.data.repository.ScanHistoryRepository
import com.example.forensics.CharacterAnomaly
import com.example.forensics.RiskLevel
import com.example.forensics.SampleMessagePreset
import com.example.forensics.ScanAnalysisResult
import com.example.forensics.ScamDetector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab(val labelEs: String) {
    SCAN("Escanear"),
    HISTORY("Historial"),
    TUTORIAL("Tutorial"),
    SETTINGS("Ajustes")
}

enum class RiskFilter(val labelEs: String, val riskLevel: RiskLevel?) {
    ALL("Todos", null),
    HIGH("Alto", RiskLevel.HIGH),
    MEDIUM("Medio", RiskLevel.MEDIUM),
    LOW("Seguro", RiskLevel.LOW)
}

data class EnGuardiaUiState(
    val onboardingLoaded: Boolean = false,
    val showOnboarding: Boolean = false,
    val activeTab: MainTab = MainTab.SCAN,
    val inputText: String = "",
    val currentResult: ScanAnalysisResult? = null,
    val selectedAnomaly: CharacterAnomaly? = null,
    val historyItems: List<ScanHistoryEntity> = emptyList(),
    val totalHistoryCount: Int = 0,
    val highRiskCount: Int = 0,
    val historyFilter: RiskFilter = RiskFilter.ALL,
    val historyQuery: String = "",
    val snackbarMessage: String? = null
)

class EnGuardiaViewModel(
    private val historyRepository: ScanHistoryRepository,
    private val onboardingRepository: OnboardingPreferencesRepository
) : ViewModel() {

    private val _localState = MutableStateFlow(
        LocalMutableState()
    )

    private data class LocalMutableState(
        val activeTab: MainTab = MainTab.SCAN,
        val inputText: String = "",
        val currentResult: ScanAnalysisResult? = null,
        val selectedAnomaly: CharacterAnomaly? = null,
        val historyFilter: RiskFilter = RiskFilter.ALL,
        val historyQuery: String = "",
        val snackbarMessage: String? = null
    )

    val uiState: StateFlow<EnGuardiaUiState> = combine(
        onboardingRepository.onboardingDoneFlow,
        historyRepository.historyFlow,
        _localState.asStateFlow()
    ) { onboardingDone, history, local ->
        val filteredHistory = history.filter { item ->
            val matchesFilter = local.historyFilter.riskLevel == null ||
                item.riskLevelName == local.historyFilter.riskLevel.name
            val q = local.historyQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.rawText.contains(q, ignoreCase = true) ||
                item.skeletonText.contains(q, ignoreCase = true) ||
                item.headlineEs.contains(q, ignoreCase = true) ||
                item.categoriesSummary.contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }

        EnGuardiaUiState(
            onboardingLoaded = onboardingDone != null,
            showOnboarding = onboardingDone == false || local.activeTab == MainTab.TUTORIAL,
            activeTab = local.activeTab,
            inputText = local.inputText,
            currentResult = local.currentResult,
            selectedAnomaly = local.selectedAnomaly,
            historyItems = filteredHistory,
            totalHistoryCount = history.size,
            highRiskCount = history.count { it.riskLevelName == RiskLevel.HIGH.name },
            historyFilter = local.historyFilter,
            historyQuery = local.historyQuery,
            snackbarMessage = local.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EnGuardiaUiState()
    )

    fun updateInputText(text: String) {
        _localState.update { it.copy(inputText = text) }
    }

    fun clearInput() {
        _localState.update {
            it.copy(
                inputText = "",
                currentResult = null,
                selectedAnomaly = null
            )
        }
    }

    fun applySamplePreset(preset: SampleMessagePreset) {
        val result = ScamDetector.analyze(preset.text)
        _localState.update {
            it.copy(
                inputText = preset.text,
                currentResult = result,
                selectedAnomaly = result.groupedChips.firstOrNull()
            )
        }
        viewModelScope.launch {
            historyRepository.saveAnalysis(result)
        }
    }

    fun analyzeCurrentInput() {
        val text = _localState.value.inputText
        if (text.isBlank()) {
            _localState.update {
                it.copy(snackbarMessage = "Pega un mensaje o enlace antes de analizar.")
            }
            return
        }
        val result = ScamDetector.analyze(text)
        _localState.update {
            it.copy(
                currentResult = result,
                selectedAnomaly = result.groupedChips.firstOrNull()
            )
        }
        viewModelScope.launch {
            historyRepository.saveAnalysis(result)
        }
    }

    fun selectAnomaly(anomaly: CharacterAnomaly?) {
        _localState.update { state ->
            val next = if (state.selectedAnomaly?.id == anomaly?.id) null else anomaly
            state.copy(selectedAnomaly = next)
        }
    }

    fun selectTab(tab: MainTab) {
        _localState.update { it.copy(activeTab = tab) }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            onboardingRepository.setOnboardingDone(true)
        }
        _localState.update { it.copy(activeTab = MainTab.SCAN) }
    }

    fun resetOnboarding() {
        viewModelScope.launch {
            onboardingRepository.setOnboardingDone(false)
        }
        _localState.update { it.copy(activeTab = MainTab.TUTORIAL) }
    }

    fun setHistoryFilter(filter: RiskFilter) {
        _localState.update { it.copy(historyFilter = filter) }
    }

    fun setHistoryQuery(query: String) {
        _localState.update { it.copy(historyQuery = query) }
    }

    fun inspectHistoryItem(entity: ScanHistoryEntity) {
        val reanalyzed = ScamDetector.analyze(entity.rawText)
        _localState.update {
            it.copy(
                activeTab = MainTab.SCAN,
                inputText = entity.rawText,
                currentResult = reanalyzed,
                selectedAnomaly = reanalyzed.groupedChips.firstOrNull()
            )
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            historyRepository.deleteScan(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            historyRepository.clearAll()
            _localState.update { it.copy(snackbarMessage = "Historial local eliminado.") }
        }
    }

    fun showMessage(message: String) {
        _localState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        _localState.update { it.copy(snackbarMessage = null) }
    }

    companion object {
        fun provideFactory(container: EnGuardiaContainer): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return EnGuardiaViewModel(
                        historyRepository = container.historyRepository,
                        onboardingRepository = container.onboardingRepository
                    ) as T
                }
            }
        }
    }
}
