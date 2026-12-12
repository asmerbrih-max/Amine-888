package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.SampleAgentRepository
import com.example.data.local.ActiveTaskEntity
import com.example.data.local.HarvestedAssetEntity
import com.example.data.local.SeedEntity
import com.example.data.local.SeedLabDatabase
import com.example.data.local.WorkspacePrefsEntity
import com.example.data.repository.SeedLabRepository
import com.example.domain.model.PurityCheckResult
import com.example.domain.model.RefinementCatalyst
import com.example.domain.model.SeedCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ValidatorModalState(
    val task: ActiveTaskEntity,
    val result: PurityCheckResult
)

data class SeedLabUiState(
    val isLoading: Boolean = true,
    val isArabic: Boolean = false,
    val selectedCategory: SeedCategory = SeedCategory.ALL,
    val vaultSearchQuery: String = "",
    val seeds: List<SeedEntity> = emptyList(),
    val activeTasks: List<ActiveTaskEntity> = emptyList(),
    val harvestedAssets: List<HarvestedAssetEntity> = emptyList(),
    val busyTaskId: Int? = null
)

class SeedLabViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SeedLabRepository

    init {
        val dao = SeedLabDatabase.getInstance(application).seedLabDao()
        repository = SeedLabRepository(
            dao = dao,
            agentRepository = SampleAgentRepository()
        )
        viewModelScope.launch {
            repository.initializeSeedData()
        }
    }

    private val _selectedCategory = MutableStateFlow(SeedCategory.ALL)
    private val _vaultQuery = MutableStateFlow("")
    private val _busyTaskId = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<SeedLabUiState> = combine(
        repository.prefs,
        repository.seeds,
        repository.activeTasks,
        repository.harvestedAssets,
        _selectedCategory,
        _vaultQuery,
        _busyTaskId
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val prefs = values[0] as WorkspacePrefsEntity?
        @Suppress("UNCHECKED_CAST")
        val seeds = values[1] as List<SeedEntity>
        @Suppress("UNCHECKED_CAST")
        val tasks = values[2] as List<ActiveTaskEntity>
        @Suppress("UNCHECKED_CAST")
        val assets = values[3] as List<HarvestedAssetEntity>
        val cat = values[4] as SeedCategory
        val query = values[5] as String
        val busyId = values[6] as Int?

        SeedLabUiState(
            isLoading = false,
            isArabic = prefs?.isArabic == true,
            selectedCategory = cat,
            vaultSearchQuery = query,
            seeds = seeds,
            activeTasks = tasks,
            harvestedAssets = assets,
            busyTaskId = busyId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SeedLabUiState()
    )

    private val _validatorModal = MutableStateFlow<ValidatorModalState?>(null)
    val validatorModal: StateFlow<ValidatorModalState?> = _validatorModal

    private val _harvestedCelebration = MutableStateFlow<HarvestedAssetEntity?>(null)
    val harvestedCelebration: StateFlow<HarvestedAssetEntity?> = _harvestedCelebration

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun dismissValidatorModal() {
        _validatorModal.value = null
    }

    fun dismissCelebration() {
        _harvestedCelebration.value = null
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            repository.toggleLanguage()
        }
    }

    fun selectCategory(category: SeedCategory) {
        _selectedCategory.value = category
    }

    fun updateVaultSearch(query: String) {
        _vaultQuery.value = query
    }

    fun plantSeed(seedId: Int, onPlanted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.plantSeed(seedId)
                .onSuccess {
                    val isAr = uiState.value.isArabic
                    _snackbarMessage.value = if (isAr) "تمت زراعة البذرة في حاضنة النمو!" else "Seed planted into Growth Incubator!"
                    onPlanted()
                }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun createCustomSeed(
        titleEn: String,
        titleAr: String,
        category: SeedCategory,
        description: String,
        systemPrompt: String
    ) {
        viewModelScope.launch {
            repository.createCustomSeed(
                titleEn = titleEn,
                titleAr = titleAr,
                category = if (category == SeedCategory.ALL) SeedCategory.RESEARCH.key else category.key,
                descriptionEn = description,
                systemPrompt = systemPrompt
            ).onSuccess {
                val isAr = uiState.value.isArabic
                _snackbarMessage.value = if (isAr) "تمت إضافة البذرة المخصصة للكتالوج" else "Custom Seed added to Catalog!"
            }.onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun feedContext(taskId: Int, contextText: String) {
        if (contextText.isBlank()) return
        viewModelScope.launch {
            _busyTaskId.value = taskId
            repository.feedContext(taskId, contextText)
                .onFailure { _snackbarMessage.value = it.message }
            _busyTaskId.value = null
        }
    }

    fun applyCatalyst(taskId: Int, catalyst: RefinementCatalyst) {
        viewModelScope.launch {
            _busyTaskId.value = taskId
            repository.applyCatalyst(taskId, catalyst)
                .onFailure { _snackbarMessage.value = it.message }
            _busyTaskId.value = null
        }
    }

    fun openPurityValidator(task: ActiveTaskEntity) {
        viewModelScope.launch {
            _busyTaskId.value = task.id
            repository.runPurityValidator(task.id)
                .onSuccess { result ->
                    val refreshed = uiState.value.activeTasks.firstOrNull { it.id == task.id } ?: task
                    _validatorModal.value = ValidatorModalState(task = refreshed, result = result)
                }
                .onFailure { _snackbarMessage.value = it.message }
            _busyTaskId.value = null
        }
    }

    fun harvestTask(taskId: Int) {
        viewModelScope.launch {
            _busyTaskId.value = taskId
            repository.harvestTaskToVault(taskId)
                .onSuccess { asset ->
                    _validatorModal.value = null
                    _harvestedCelebration.value = asset
                }
                .onFailure { _snackbarMessage.value = it.message }
            _busyTaskId.value = null
        }
    }

    fun discardTask(taskId: Int) {
        viewModelScope.launch {
            repository.discardTask(taskId)
        }
    }

    fun replantFromVault(assetId: Int, onReplanted: () -> Unit) {
        viewModelScope.launch {
            repository.replantAssetAsTemplate(assetId)
                .onSuccess {
                    val isAr = uiState.value.isArabic
                    _snackbarMessage.value = if (isAr) "تمت إعادة زرع القالب في الحاضنة!" else "Re-planted template into Incubator!"
                    onReplanted()
                }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun notifyCopied(message: String) {
        _snackbarMessage.value = message
    }
}
