package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantDao {
    @Query("SELECT * FROM plants ORDER BY name ASC")
    fun observeAllPlants(): Flow<List<PlantEntity>>

    @Query("SELECT * FROM plants WHERE id = :id LIMIT 1")
    fun observePlantById(id: Long): Flow<PlantEntity?>

    @Query("SELECT * FROM plants")
    suspend fun getAllPlantsOnce(): List<PlantEntity>

    @Query("SELECT * FROM plants WHERE id = :id LIMIT 1")
    suspend fun getPlantByIdOnce(id: Long): PlantEntity?

    @Query("SELECT COUNT(*) FROM plants")
    suspend fun countPlants(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlant(plant: PlantEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlants(plants: List<PlantEntity>): List<Long>

    @Update
    suspend fun updatePlant(plant: PlantEntity)

    @Query("DELETE FROM plants WHERE id = :id")
    suspend fun deletePlantById(id: Long)

    @Query("SELECT * FROM care_logs WHERE plantId = :plantId ORDER BY timestamp DESC")
    fun observeLogsForPlant(plantId: Long): Flow<List<CareLogEntity>>

    @Query("SELECT * FROM care_logs ORDER BY timestamp DESC LIMIT 50")
    fun observeRecentLogs(): Flow<List<CareLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: CareLogEntity): Long

    @Query("DELETE FROM care_logs WHERE id = :id")
    suspend fun deleteLogById(id: Int)

    @Query("DELETE FROM care_logs WHERE id = :id")
    suspend fun deleteLogByLongId(id: Long)

    @Query("SELECT * FROM diagnosis_records ORDER BY createdAt DESC")
    fun observeAllDiagnoses(): Flow<List<DiagnosisRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiagnosis(record: DiagnosisRecordEntity): Long

    @Query("DELETE FROM diagnosis_records WHERE id = :id")
    suspend fun deleteDiagnosisById(id: Long)
}
