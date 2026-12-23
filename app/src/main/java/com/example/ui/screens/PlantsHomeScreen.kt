package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CareActionType
import com.example.data.local.DateUtils
import com.example.data.local.HealthStatus
import com.example.data.local.PlantEntity
import com.example.data.local.SunlightLevel
import com.example.ui.components.HydrationProgressBar
import com.example.ui.components.PlantAvatarImage
import com.example.ui.components.SoftTagChip
import com.example.ui.components.WaterStatusPill
import com.example.ui.components.sunlightIcon
import com.example.ui.theme.HealthyGreen
import com.example.ui.theme.TerracottaTertiary
import com.example.ui.theme.WaterBlue
import com.example.ui.theme.WaterBlueSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PlantsHomeScreen(
    plants: List<PlantEntity>,
    onPlantClick: (PlantEntity) -> Unit,
    onQuickWater: (PlantEntity) -> Unit,
    onWaterAllDue: () -> Unit,
    onAddPlantClick: () -> Unit,
    onRestoreStarters: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedRoom by rememberSaveable { mutableStateOf("All") }

    val availableRooms by remember(plants) {
        derivedStateOf {
            listOf("All") + plants.map { it.room }.distinct().sorted()
        }
    }

    val dueTodayPlants by remember(plants) {
        derivedStateOf {
            plants.filter { DateUtils.daysUntilWater(it) <= 0 }
                .sortedBy { DateUtils.daysUntilWater(it) }
        }
    }

    val healthyCount by remember(plants) {
        derivedStateOf {
            plants.count { HealthStatus.fromKey(it.healthStatus) == HealthStatus.HEALTHY }
        }
    }

    val filteredPlants by remember(plants, searchQuery, selectedRoom) {
        derivedStateOf {
            plants.filter { plant ->
                val matchesRoom = selectedRoom == "All" || plant.room == selectedRoom
                val q = searchQuery.trim().lowercase()
                val matchesQuery = q.isEmpty() ||
                    plant.name.lowercase().contains(q) ||
                    plant.species.lowercase().contains(q) ||
                    plant.room.lowercase().contains(q)
                matchesRoom && matchesQuery
            }.sortedBy { DateUtils.daysUntilWater(it) }
        }
    }

    val todayFormatted = remember {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())
    }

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
                .testTag("plants_home_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Editorial Hero Card
            item(key = "hero") {
                BotanicalHeroHeader(
                    greeting = DateUtils.greetingForCurrentHour(),
                    dateLabel = todayFormatted,
                    totalPlants = plants.size,
                    dueCount = dueTodayPlants.size
                )
            }

            // Compact Summary Metrics Row
            item(key = "metrics") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMetricTile(
                        value = dueTodayPlants.size.toString(),
                        label = "Need water",
                        accent = if (dueTodayPlants.isNotEmpty()) TerracottaTertiary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricTile(
                        value = healthyCount.toString(),
                        label = "Healthy",
                        accent = HealthyGreen,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricTile(
                        value = plants.map { it.room }.distinct().size.toString(),
                        label = "Rooms",
                        accent = WaterBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Urgent Watering Card
            if (dueTodayPlants.isNotEmpty()) {
                item(key = "due_today") {
                    DueTodayActionCard(
                        duePlants = dueTodayPlants,
                        onWaterOne = onQuickWater,
                        onWaterAll = onWaterAllDue,
                        onPlantClick = onPlantClick
                    )
                }
            }

            // Search Bar
            if (plants.isNotEmpty()) {
                item(key = "search") {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "Search plants, species, or rooms",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("clear_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Clear,
                                        contentDescription = stringResource(R.string.cd_clear_search)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("plant_search_input")
                    )
                }
            }

            // Room Filter Chips
            if (availableRooms.size > 2) {
                item(key = "room_chips") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(availableRooms, key = { it }) { room ->
                            val selected = selectedRoom == room
                            FilterChip(
                                selected = selected,
                                onClick = { selectedRoom = room },
                                label = {
                                    Text(
                                        text = room,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.testTag("room_chip_${room.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }
            }

            // Collection Header
            if (plants.isNotEmpty()) {
                item(key = "section_title") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedRoom == "All") "Your Collection" else selectedRoom,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${filteredPlants.size} ${if (filteredPlants.size == 1) "plant" else "plants"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Empty States or Plant Cards
            if (plants.isEmpty()) {
                item(key = "empty_all") {
                    EmptyPlantsState(
                        onAddPlantClick = onAddPlantClick,
                        onRestoreStarters = onRestoreStarters
                    )
                }
            } else if (filteredPlants.isEmpty()) {
                item(key = "empty_search") {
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
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "No matching plants",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Try clearing your search or switching room filters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(onClick = {
                                searchQuery = ""
                                selectedRoom = "All"
                            }) {
                                Text("Reset filters")
                            }
                        }
                    }
                }
            } else {
                items(filteredPlants, key = { it.id }) { plant ->
                    PlantCollectionCard(
                        plant = plant,
                        onClick = { onPlantClick(plant) },
                        onQuickWater = { onQuickWater(plant) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BotanicalHeroHeader(
    greeting: String,
    dateLabel: String,
    totalPlants: Int,
    dueCount: Int
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_botanical_1798035428243),
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x28102018),
                                Color(0xB80E2318)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    color = Color(0x3DFFFFFF),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = dateLabel.uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$greeting, PlantBuddy",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = when {
                        totalPlants == 0 -> "Start your indoor jungle today"
                        dueCount == 0 -> "All $totalPlants plants are happily hydrated"
                        dueCount == 1 -> "1 of $totalPlants plants needs watering today"
                        else -> "$dueCount of $totalPlants plants need watering today"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xF0FFFFFF)
                )
            }
        }
    }
}

@Composable
private fun SummaryMetricTile(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 1.dp,
        modifier = modifier.border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
            shape = RoundedCornerShape(18.dp)
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DueTodayActionCard(
    duePlants: List<PlantEntity>,
    onWaterOne: (PlantEntity) -> Unit,
    onWaterAll: () -> Unit,
    onPlantClick: (PlantEntity) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
        ),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(WaterBlueSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = WaterBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Watering Due",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${duePlants.size} ${if (duePlants.size == 1) "plant waiting" else "plants waiting"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
                if (duePlants.size > 1) {
                    TextButton(
                        onClick = onWaterAll,
                        modifier = Modifier.testTag("water_all_button")
                    ) {
                        Text(
                            text = "Water all",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                duePlants.take(3).forEach { plant ->
                    val days = DateUtils.daysUntilWater(plant)
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlantClick(plant) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                PlantAvatarImage(
                                    plant = plant,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Column {
                                    Text(
                                        text = plant.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${plant.room} · ${DateUtils.formatDueLabel(days)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (days < 0) TerracottaTertiary else WaterBlue
                                    )
                                }
                            }
                            Button(
                                onClick = { onWaterOne(plant) },
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("due_water_button_${plant.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WaterDrop,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Water", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlantCollectionCard(
    plant: PlantEntity,
    onClick: () -> Unit,
    onQuickWater: () -> Unit
) {
    val daysUntil = DateUtils.daysUntilWater(plant)
    val progress = DateUtils.waterUrgencyProgress(plant)
    val sunlight = SunlightLevel.fromKey(plant.sunlightLevel)
    val isOverdue = daysUntil < 0

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isOverdue) TerracottaTertiary.copy(alpha = 0.35f)
                else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onClick)
            .testTag("plant_card_${plant.id}")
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
                    .size(88.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = plant.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = plant.species,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WaterStatusPill(daysUntilWater = daysUntil)
                    SoftTagChip(
                        icon = sunlightIcon(sunlight),
                        label = sunlight.shortLabel
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HydrationProgressBar(
                        progress = progress,
                        isOverdue = isOverdue,
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                    )
                    Text(
                        text = plant.room,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            IconButton(
                onClick = onQuickWater,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .testTag("quick_water_icon_${plant.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (daysUntil <= 0) WaterBlueSoft
                            else MaterialTheme.colorScheme.secondaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = stringResource(R.string.cd_water_plant),
                        tint = if (daysUntil <= 0) WaterBlue else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyPlantsState(
    onAddPlantClick: () -> Unit,
    onRestoreStarters: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Eco,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }
            Text(
                text = "Your shelf is waiting",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Add your first houseplant to start tracking watering schedules, sunlight needs, and care logs.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onAddPlantClick,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("empty_add_plant_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add my first plant")
            }
            OutlinedButton(
                onClick = onRestoreStarters,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("restore_starters_button")
            ) {
                Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Load 4 starter plants")
            }
        }
    }
}
