package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class SunlightLevel(val label: String, val shortLabel: String, val description: String) {
    LOW("Low Light", "Low", "Shade-tolerant, away from direct sun"),
    MEDIUM_INDIRECT("Medium Indirect", "Medium", "Filtered light across the room"),
    BRIGHT_INDIRECT("Bright Indirect", "Bright", "Near an east or shaded south window"),
    BRIGHT_DIRECT("Bright Direct", "Direct", "Direct sunbeams 4+ hours daily");

    companion object {
        fun fromKey(key: String): SunlightLevel =
            entries.firstOrNull { it.name == key } ?: BRIGHT_INDIRECT
    }
}

enum class HumidityLevel(val label: String) {
    LOW("Low (30–40%)"),
    MEDIUM("Medium (40–60%)"),
    HIGH("High (60–80%)");

    companion object {
        fun fromKey(key: String): HumidityLevel =
            entries.firstOrNull { it.name == key } ?: MEDIUM
    }
}

enum class HealthStatus(val label: String) {
    HEALTHY("Healthy"),
    NEEDS_ATTENTION("Needs Care"),
    RECOVERING("Recovering");

    companion object {
        fun fromKey(key: String): HealthStatus =
            entries.firstOrNull { it.name == key } ?: HEALTHY
    }
}

enum class CareActionType(val label: String, val pastTense: String) {
    WATER("Water", "Watered"),
    FERTILIZE("Fertilize", "Fertilized"),
    MIST("Mist", "Misted"),
    PRUNE("Prune", "Pruned"),
    REPOT("Repot", "Repotted"),
    DIAGNOSIS("Diagnosis", "Health scan");

    companion object {
        fun fromKey(key: String): CareActionType =
            entries.firstOrNull { it.name == key } ?: WATER
    }
}

enum class DiagnosisSeverity(val label: String) {
    HEALTHY("Healthy"),
    MILD("Mild Issue"),
    MODERATE("Moderate"),
    SEVERE("Needs Action");

    companion object {
        fun fromKey(key: String): DiagnosisSeverity =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: MILD
    }
}

@Entity(tableName = "plants")
data class PlantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val species: String,
    val room: String,
    val sunlightLevel: String = SunlightLevel.BRIGHT_INDIRECT.name,
    val waterIntervalDays: Int = 7,
    val fertilizeIntervalDays: Int = 30,
    val humidityLevel: String = HumidityLevel.MEDIUM.name,
    val potSize: String = "6 in",
    val notes: String = "",
    val imageUri: String? = null,
    val presetImageKey: String = "monstera",
    val healthStatus: String = HealthStatus.HEALTHY.name,
    val lastWateredAt: Long = System.currentTimeMillis(),
    val lastFertilizedAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "care_logs",
    foreignKeys = [
        ForeignKey(
            entity = PlantEntity::class,
            parentColumns = ["id"],
            childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["plantId"])]
)
data class CareLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val plantId: Long,
    val actionType: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "diagnosis_records")
data class DiagnosisRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val plantId: Long? = null,
    val plantName: String,
    val symptomsInput: String,
    val diagnosisTitle: String,
    val severity: String,
    val confidence: String,
    val summary: String,
    val causesSerialized: String,
    val treatmentsSerialized: String,
    val preventionSerialized: String,
    val createdAt: Long = System.currentTimeMillis()
)
