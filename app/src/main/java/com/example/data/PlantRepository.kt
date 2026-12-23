package com.example.data

import com.example.data.local.CareActionType
import com.example.data.local.CareLogEntity
import com.example.data.local.DiagnosisRecordEntity
import com.example.data.local.PlantDao
import com.example.data.local.PlantEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.StarterPlants
import com.example.data.local.UserPreferences
import com.example.data.remote.PlantDiagnosisResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class PlantRepository(
    private val dao: PlantDao,
    private val prefsRepo: PreferencesRepository
) {
    val allPlants: Flow<List<PlantEntity>> = dao.observeAllPlants()
    val recentLogs: Flow<List<CareLogEntity>> = dao.observeRecentLogs()
    val allDiagnoses: Flow<List<DiagnosisRecordEntity>> = dao.observeAllDiagnoses()
    val userPreferences: Flow<UserPreferences> = prefsRepo.preferences

    fun observePlant(id: Long): Flow<PlantEntity?> = dao.observePlantById(id)
    fun observeLogsForPlant(plantId: Long): Flow<List<CareLogEntity>> = dao.observeLogsForPlant(plantId)

    suspend fun seedIfNeeded() {
        val prefs = prefsRepo.preferences.first()
        if (!prefs.seedInitialized && dao.countPlants() == 0) {
            val ids = dao.insertPlants(StarterPlants.createStarterPlants())
            StarterPlants.createStarterLogs(ids).forEach { dao.insertLog(it) }
            prefsRepo.markSeedInitialized()
        }
    }

    suspend fun restoreStarterPlants() {
        val ids = dao.insertPlants(StarterPlants.createStarterPlants())
        StarterPlants.createStarterLogs(ids).forEach { dao.insertLog(it) }
    }

    suspend fun addPlant(plant: PlantEntity): Long {
        val newId = dao.insertPlant(plant)
        dao.insertLog(
            CareLogEntity(
                plantId = newId,
                actionType = CareActionType.WATER.name,
                note = "Added to PlantBuddy",
                timestamp = plant.lastWateredAt
            )
        )
        return newId
    }

    suspend fun updatePlant(plant: PlantEntity) {
        dao.updatePlant(plant)
    }

    suspend fun deletePlant(plantId: Long) {
        dao.deletePlantById(plantId)
    }

    suspend fun logCareAction(
        plantId: Long,
        actionType: CareActionType,
        note: String = ""
    ) {
        val now = System.currentTimeMillis()
        val plant = dao.getPlantByIdOnce(plantId) ?: return
        val updatedPlant = when (actionType) {
            CareActionType.WATER -> plant.copy(lastWateredAt = now)
            CareActionType.FERTILIZE -> plant.copy(lastFertilizedAt = now)
            else -> plant
        }
        if (updatedPlant != plant) {
            dao.updatePlant(updatedPlant)
        }
        dao.insertLog(
            CareLogEntity(
                plantId = plantId,
                actionType = actionType.name,
                note = note.ifBlank { "${actionType.pastTense} today" },
                timestamp = now
            )
        )
    }

    suspend fun deleteCareLog(logId: Long) {
        dao.deleteLogByLongId(logId)
    }

    suspend fun saveDiagnosis(
        plantId: Long?,
        plantName: String,
        symptomsInput: String,
        result: PlantDiagnosisResult
    ): Long {
        val record = DiagnosisRecordEntity(
            plantId = plantId,
            plantName = plantName.ifBlank { "Houseplant" },
            symptomsInput = symptomsInput,
            diagnosisTitle = result.title,
            severity = result.severity,
            confidence = result.confidence,
            summary = result.summary,
            causesSerialized = result.causes.joinToString("||"),
            treatmentsSerialized = result.treatments.joinToString("||"),
            preventionSerialized = result.prevention.joinToString("||")
        )
        val recordId = dao.insertDiagnosis(record)
        if (plantId != null) {
            dao.insertLog(
                CareLogEntity(
                    plantId = plantId,
                    actionType = CareActionType.DIAGNOSIS.name,
                    note = "Scan: ${result.title} (${result.severity.lowercase()})",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
        return recordId
    }

    suspend fun deleteDiagnosis(id: Long) {
        dao.deleteDiagnosisById(id)
    }

    suspend fun setRemindersEnabled(enabled: Boolean) = prefsRepo.setRemindersEnabled(enabled)
    suspend fun setReminderTime(hour: Int, minute: Int) = prefsRepo.setReminderTime(hour, minute)
    suspend fun setThemeMode(mode: com.example.data.local.ThemeMode) = prefsRepo.setThemeMode(mode)
    suspend fun setDefaultRoom(room: String) = prefsRepo.setDefaultRoom(room)
}
