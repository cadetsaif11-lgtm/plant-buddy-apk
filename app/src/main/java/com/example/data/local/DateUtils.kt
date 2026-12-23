package com.example.data.local

import java.util.Calendar
import java.util.concurrent.TimeUnit

object DateUtils {
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun startOfDay(timeMs: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timeMs
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun daysAgo(days: Int): Long = System.currentTimeMillis() - (days * DAY_MS)

    fun daysFromNow(baseDayMs: Long, offsetDays: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = startOfDay(baseDayMs)
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        return cal.timeInMillis
    }

    fun daysBetween(fromMs: Long, toMs: Long): Int {
        val diff = startOfDay(toMs) - startOfDay(fromMs)
        return TimeUnit.MILLISECONDS.toDays(diff).toInt()
    }

    fun nextWaterDueMs(plant: PlantEntity): Long {
        return daysFromNow(plant.lastWateredAt, plant.waterIntervalDays)
    }

    fun nextFertilizeDueMs(plant: PlantEntity): Long {
        return daysFromNow(plant.lastFertilizedAt, plant.fertilizeIntervalDays)
    }

    /** Negative = overdue, 0 = due today, positive = days remaining */
    fun daysUntilWater(plant: PlantEntity, referenceMs: Long = System.currentTimeMillis()): Int {
        return daysBetween(referenceMs, nextWaterDueMs(plant))
    }

    /** 0f = freshly watered, 1f = due or overdue */
    fun waterUrgencyProgress(plant: PlantEntity, referenceMs: Long = System.currentTimeMillis()): Float {
        if (plant.waterIntervalDays <= 0) return 1f
        val elapsed = daysBetween(plant.lastWateredAt, referenceMs).coerceAtLeast(0)
        return (elapsed.toFloat() / plant.waterIntervalDays.toFloat()).coerceIn(0f, 1f)
    }

    fun daysUntilFertilize(plant: PlantEntity, referenceMs: Long = System.currentTimeMillis()): Int {
        return daysBetween(referenceMs, nextFertilizeDueMs(plant))
    }

    fun isWaterDueOnDay(plant: PlantEntity, dayMs: Long): Boolean {
        val target = startOfDay(dayMs)
        val today = startOfDay(System.currentTimeMillis())
        val nextDue = nextWaterDueMs(plant)
        return if (target == today && nextDue <= today) {
            true
        } else if (nextDue == target) {
            true
        } else if (target > nextDue && plant.waterIntervalDays > 0) {
            val delta = daysBetween(nextDue, target)
            delta > 0 && delta % plant.waterIntervalDays == 0
        } else {
            false
        }
    }

    fun isFertilizeDueOnDay(plant: PlantEntity, dayMs: Long): Boolean {
        val target = startOfDay(dayMs)
        val nextDue = nextFertilizeDueMs(plant)
        return if (target == nextDue) {
            true
        } else if (target > nextDue && plant.fertilizeIntervalDays > 0) {
            val delta = daysBetween(nextDue, target)
            delta > 0 && delta % plant.fertilizeIntervalDays == 0
        } else {
            false
        }
    }

    fun formatDueLabel(daysUntil: Int): String = when {
        daysUntil < -1 -> "${-daysUntil}d overdue"
        daysUntil == -1 -> "1d overdue"
        daysUntil == 0 -> "Due today"
        daysUntil == 1 -> "Tomorrow"
        else -> "In ${daysUntil}d"
    }

    fun formatTime12Hour(hour: Int, minute: Int): String {
        val suffix = if (hour >= 12) "PM" else "AM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format("%d:%02d %s", displayHour, minute, suffix)
    }

    fun greetingForCurrentHour(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }
}
