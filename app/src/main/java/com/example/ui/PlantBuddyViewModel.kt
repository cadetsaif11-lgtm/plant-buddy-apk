package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PlantRepository
import com.example.data.local.CareActionType
import com.example.data.local.CareLogEntity
import com.example.data.local.DateUtils
import com.example.data.local.DiagnosisRecordEntity
import com.example.data.local.PlantDatabase
import com.example.data.local.PlantEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.ThemeMode
import com.example.data.local.UserPreferences
import com.example.data.remote.DiagnosisOutcome
import com.example.data.remote.GeminiDiagnosisService
import com.example.data.remote.PlantDiagnosisResult
import com.example.reminders.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DoctorUiState {
    data object Idle : DoctorUiState
    data object Analyzing : DoctorUiState
    data class Success(
        val result: PlantDiagnosisResult,
        val savedToHistory: Boolean = false
    ) : DoctorUiState
    data object MissingApiKey : DoctorUiState
    data class Error(val message: String) : DoctorUiState
}

class PlantBuddyViewModel(application: Application) : AndroidViewModel(application) {
    private val db = PlantDatabase.getInstance(application)
    private val prefsRepo = PreferencesRepository(application)
    private val repository = PlantRepository(db.plantDao(), prefsRepo)
    private val diagnosisService = GeminiDiagnosisService(application)

    val plants: StateFlow<List<PlantEntity>> = repository.allPlants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentLogs: StateFlow<List<CareLogEntity>> = repository.recentLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val diagnoses: StateFlow<List<DiagnosisRecordEntity>> = repository.allDiagnoses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preferences: StateFlow<UserPreferences> = repository.userPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    private val _doctorState = MutableStateFlow<DoctorUiState>(DoctorUiState.Idle)
    val doctorState: StateFlow<DoctorUiState> = _doctorState.asStateFlow()

    private val _preselectedDoctorPlantId = MutableStateFlow<Long?>(null)
    val preselectedDoctorPlantId: StateFlow<Long?> = _preselectedDoctorPlantId.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage = _toastMessage.asSharedFlow()

    val isGeminiKeyConfigured: Boolean
        get() = diagnosisService.isApiKeyConfigured()

    init {
        viewModelScope.launch {
            repository.seedIfNeeded()
        }
    }

    fun observePlant(plantId: Long): Flow<PlantEntity?> = repository.observePlant(plantId)
    fun observeLogsForPlant(plantId: Long): Flow<List<CareLogEntity>> =
        repository.observeLogsForPlant(plantId)

    fun savePlant(plant: PlantEntity, isEditing: Boolean) {
        viewModelScope.launch {
            if (isEditing) {
                repository.updatePlant(plant)
                _toastMessage.emit("Updated ${plant.name}")
            } else {
                repository.addPlant(plant)
                _toastMessage.emit("Added ${plant.name}")
            }
        }
    }

    fun deletePlant(plant: PlantEntity) {
        viewModelScope.launch {
            repository.deletePlant(plant.id)
            _toastMessage.emit("Removed ${plant.name}")
        }
    }

    fun logCareAction(plant: PlantEntity, actionType: CareActionType, note: String = "") {
        viewModelScope.launch {
            repository.logCareAction(plant.id, actionType, note)
            _toastMessage.emit("${actionType.pastTense} ${plant.name}")
        }
    }

    fun waterAllDueToday() {
        viewModelScope.launch {
            val due = plants.value.filter { DateUtils.daysUntilWater(it) <= 0 }
            due.forEach {
                repository.logCareAction(it.id, CareActionType.WATER, "Watered with daily batch")
            }
            if (due.isNotEmpty()) {
                _toastMessage.emit("Watered ${due.size} ${if (due.size == 1) "plant" else "plants"}")
            }
        }
    }

    fun deleteCareLog(logId: Long) {
        viewModelScope.launch {
            repository.deleteCareLog(logId)
            _toastMessage.emit("Log entry removed")
        }
    }

    fun restoreStarterCollection() {
        viewModelScope.launch {
            repository.restoreStarterPlants()
            _toastMessage.emit("Added 4 starter houseplants")
        }
    }

    fun selectPlantForDoctor(plantId: Long?) {
        _preselectedDoctorPlantId.value = plantId
    }

    fun runDiagnosis(
        plantId: Long?,
        plantName: String,
        symptomsDescription: String,
        photoUri: Uri?,
        capturedBitmap: Bitmap?
    ) {
        if (photoUri == null && capturedBitmap == null && symptomsDescription.isBlank()) {
            _doctorState.value = DoctorUiState.Error("Add a leaf photo or describe the symptoms first.")
            return
        }
        viewModelScope.launch {
            _doctorState.value = DoctorUiState.Analyzing
            when (val outcome = diagnosisService.diagnosePlant(
                plantName = plantName,
                symptomsDescription = symptomsDescription,
                photoUri = photoUri,
                capturedBitmap = capturedBitmap
            )) {
                is DiagnosisOutcome.Success -> {
                    repository.saveDiagnosis(
                        plantId = plantId,
                        plantName = plantName,
                        symptomsInput = symptomsDescription,
                        result = outcome.result
                    )
                    _doctorState.value = DoctorUiState.Success(outcome.result, savedToHistory = true)
                }
                DiagnosisOutcome.MissingApiKey -> {
                    _doctorState.value = DoctorUiState.MissingApiKey
                }
                is DiagnosisOutcome.Failure -> {
                    _doctorState.value = DoctorUiState.Error(outcome.message)
                }
            }
        }
    }

    fun resetDoctorState() {
        _doctorState.value = DoctorUiState.Idle
    }

    fun deleteDiagnosis(id: Long) {
        viewModelScope.launch {
            repository.deleteDiagnosis(id)
            _toastMessage.emit("Scan removed")
        }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setRemindersEnabled(enabled)
            val prefs = preferences.value
            if (enabled) {
                ReminderScheduler.scheduleDailyReminder(
                    getApplication(),
                    prefs.reminderHour,
                    prefs.reminderMinute
                )
                _toastMessage.emit("Daily reminder set for ${DateUtils.formatTime12Hour(prefs.reminderHour, prefs.reminderMinute)}")
            } else {
                ReminderScheduler.cancelDailyReminder(getApplication())
                _toastMessage.emit("Daily reminders paused")
            }
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.setReminderTime(hour, minute)
            if (preferences.value.remindersEnabled) {
                ReminderScheduler.scheduleDailyReminder(getApplication(), hour, minute)
            }
            _toastMessage.emit("Reminder time updated to ${DateUtils.formatTime12Hour(hour, minute)}")
        }
    }

    fun sendTestNotification() {
        val due = plants.value.filter { DateUtils.daysUntilWater(it) <= 0 }.map { it.name }
        val names = if (due.isNotEmpty()) due else listOf("your houseplants")
        ReminderScheduler.showDuePlantsNotification(getApplication(), names)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setDefaultRoom(room: String) {
        viewModelScope.launch { repository.setDefaultRoom(room) }
    }
}
