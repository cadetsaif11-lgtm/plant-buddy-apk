package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CareActionType
import com.example.data.local.CareLogEntity
import com.example.data.local.DateUtils
import com.example.data.local.PlantEntity
import com.example.data.local.UserPreferences
import com.example.ui.components.PlantAvatarImage
import com.example.ui.theme.HealthyGreen
import com.example.ui.theme.HealthyGreenSoft
import com.example.ui.theme.TerracottaTertiary
import com.example.ui.theme.WaterBlue
import com.example.ui.theme.WaterBlueSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ScheduleDay(
    val offsetDays: Int,
    val dayMs: Long,
    val shortWeekday: String,
    val dayNumber: String
)

@Composable
fun ScheduleScreen(
    plants: List<PlantEntity>,
    recentLogs: List<CareLogEntity>,
    preferences: UserPreferences,
    onPlantClick: (PlantEntity) -> Unit,
    onLogCare: (PlantEntity, CareActionType) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedOffset by rememberSaveable { mutableIntStateOf(0) }

    val weekDays = remember {
        val todayMs = DateUtils.startOfDay(System.currentTimeMillis())
        val weekdayFmt = SimpleDateFormat("EEE", Locale.getDefault())
        val dayFmt = SimpleDateFormat("d", Locale.getDefault())
        (0..6).map { offset ->
            val dayMs = DateUtils.daysFromNow(todayMs, offset)
            ScheduleDay(
                offsetDays = offset,
                dayMs = dayMs,
                shortWeekday = weekdayFmt.format(Date(dayMs)),
                dayNumber = dayFmt.format(Date(dayMs))
            )
        }
    }

    val selectedDay = weekDays[selectedOffset]
    val selectedDateTitle = remember(selectedDay) {
        if (selectedOffset == 0) "Today's Care"
        else if (selectedOffset == 1) "Tomorrow"
        else SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date(selectedDay.dayMs))
    }

    val waterDue by remember(plants, selectedDay) {
        derivedStateOf {
            plants.filter { DateUtils.isWaterDueOnDay(it, selectedDay.dayMs) }
                .sortedBy { DateUtils.daysUntilWater(it) }
        }
    }

    val fertilizeDue by remember(plants, selectedDay) {
        derivedStateOf {
            plants.filter { DateUtils.isFertilizeDueOnDay(it, selectedDay.dayMs) }
        }
    }

    val plantsById = remember(plants) { plants.associateBy { it.id } }
    val logTimeFmt = remember { SimpleDateFormat("MMM d · h:mm a", Locale.getDefault()) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .testTag("schedule_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Care Schedule",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Your upcoming 7-day watering and feeding rhythm",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Smart Reminder Status Pill
            item(key = "reminder_banner") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (preferences.remindersEnabled) HealthyGreenSoft
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (preferences.remindersEnabled) Icons.Rounded.NotificationsActive
                                    else Icons.Rounded.NotificationsOff,
                                    contentDescription = null,
                                    tint = if (preferences.remindersEnabled) HealthyGreen
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (preferences.remindersEnabled) "Daily reminder active"
                                    else "Reminders paused",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (preferences.remindersEnabled) {
                                        "Next alert at ${DateUtils.formatTime12Hour(preferences.reminderHour, preferences.reminderMinute)}"
                                    } else {
                                        "Turn on gentle daily watering alerts"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        TextButton(onClick = onOpenSettings) {
                            Text(if (preferences.remindersEnabled) "Edit" else "Enable")
                        }
                    }
                }
            }

            // 7-Day Horizontal Strip
            item(key = "calendar_strip") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    weekDays.forEach { day ->
                        val isSelected = day.offsetDays == selectedOffset
                        val hasWater = plants.any { DateUtils.isWaterDueOnDay(it, day.dayMs) }
                        val hasFert = plants.any { DateUtils.isFertilizeDueOnDay(it, day.dayMs) }

                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { selectedOffset = day.offsetDays }
                                .testTag("schedule_day_${day.offsetDays}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = day.shortWeekday.take(2),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = day.dayNumber,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.height(6.dp)
                                ) {
                                    if (hasWater) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                    else WaterBlue
                                                )
                                        )
                                    }
                                    if (hasFert) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                                    else HealthyGreen
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Selected Day Heading
            item(key = "selected_heading") {
                Text(
                    text = selectedDateTitle,
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (waterDue.isEmpty() && fertilizeDue.isEmpty()) {
                item(key = "all_clear") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = HealthyGreen,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = "All caught up!",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "No watering or feeding scheduled for this day.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(waterDue, key = { "water_${selectedOffset}_${it.id}" }) { plant ->
                    val daysUntil = DateUtils.daysUntilWater(plant)
                    ScheduleTaskCard(
                        plant = plant,
                        actionType = CareActionType.WATER,
                        subtitle = if (selectedOffset == 0) DateUtils.formatDueLabel(daysUntil)
                        else "Every ${plant.waterIntervalDays} days · ${plant.room}",
                        isUrgent = selectedOffset == 0 && daysUntil < 0,
                        showCompleteButton = selectedOffset == 0,
                        onPlantClick = { onPlantClick(plant) },
                        onComplete = { onLogCare(plant, CareActionType.WATER) }
                    )
                }

                items(fertilizeDue, key = { "fert_${selectedOffset}_${it.id}" }) { plant ->
                    ScheduleTaskCard(
                        plant = plant,
                        actionType = CareActionType.FERTILIZE,
                        subtitle = "Feeding cycle · every ${plant.fertilizeIntervalDays} days",
                        isUrgent = false,
                        showCompleteButton = selectedOffset == 0,
                        onPlantClick = { onPlantClick(plant) },
                        onComplete = { onLogCare(plant, CareActionType.FERTILIZE) }
                    )
                }
            }

            // Recent Activity Feed
            if (recentLogs.isNotEmpty()) {
                item(key = "recent_header") {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Recent Care Log",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                items(recentLogs.take(6), key = { "log_${it.id}" }) { log ->
                    val plantName = plantsById[log.plantId]?.name ?: "Houseplant"
                    val action = CareActionType.fromKey(log.actionType)
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${action.pastTense} · $plantName",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (log.note.isNotBlank()) {
                                    Text(
                                        text = log.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = logTimeFmt.format(Date(log.timestamp)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleTaskCard(
    plant: PlantEntity,
    actionType: CareActionType,
    subtitle: String,
    isUrgent: Boolean,
    showCompleteButton: Boolean,
    onPlantClick: () -> Unit,
    onComplete: () -> Unit
) {
    val isWater = actionType == CareActionType.WATER
    val badgeBg = if (isWater) WaterBlueSoft else HealthyGreenSoft
    val badgeFg = if (isWater) WaterBlue else HealthyGreen

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isUrgent) TerracottaTertiary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onPlantClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlantAvatarImage(
                plant = plant,
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(color = badgeBg, shape = RoundedCornerShape(999.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isWater) Icons.Rounded.WaterDrop else Icons.Rounded.Science,
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = actionType.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeFg
                            )
                        }
                    }
                }
                Text(text = plant.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isUrgent) TerracottaTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (showCompleteButton) {
                Button(
                    onClick = onComplete,
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Done", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
