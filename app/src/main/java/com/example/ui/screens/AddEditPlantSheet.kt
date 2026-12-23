package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.HumidityLevel
import com.example.data.local.PlantEntity
import com.example.data.local.StarterPlants
import com.example.data.local.SunlightLevel
import com.example.ui.components.PlantArtwork

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPlantSheet(
    existingPlant: PlantEntity?,
    defaultRoom: String,
    onDismiss: () -> Unit,
    onSave: (PlantEntity, Boolean) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf(existingPlant?.name ?: "") }
    var species by remember { mutableStateOf(existingPlant?.species ?: "") }
    var room by remember { mutableStateOf(existingPlant?.room ?: defaultRoom) }
    var sunlight by remember {
        mutableStateOf(SunlightLevel.fromKey(existingPlant?.sunlightLevel ?: SunlightLevel.BRIGHT_INDIRECT.name))
    }
    var humidity by remember {
        mutableStateOf(HumidityLevel.fromKey(existingPlant?.humidityLevel ?: HumidityLevel.MEDIUM.name))
    }
    var waterDays by remember { mutableIntStateOf(existingPlant?.waterIntervalDays ?: 7) }
    var fertilizeDays by remember { mutableIntStateOf(existingPlant?.fertilizeIntervalDays ?: 30) }
    var potSize by remember { mutableStateOf(existingPlant?.potSize ?: "6 in ceramic") }
    var notes by remember { mutableStateOf(existingPlant?.notes ?: "") }
    var presetKey by remember { mutableStateOf(existingPlant?.presetImageKey ?: "monstera") }
    var customImageUri by remember { mutableStateOf(existingPlant?.imageUri) }
    var showNameError by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker (Google Play compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Non-persistable URI still works for the current session
            }
            customImageUri = uri.toString()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existingPlant == null) "Add Houseplant" else "Edit Plant",
                    style = MaterialTheme.typography.headlineMedium
                )
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Photo")
                }
            }

            // Custom Photo Preview or Preset Botanical Portraits
            if (!customImageUri.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = customImageUri,
                        contentDescription = "Chosen plant photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Column {
                        Text("Custom photo selected", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Tap a preset below to switch back",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(PlantArtwork.presets, key = { it.key }) { preset ->
                    val selected = customImageUri == null && presetKey == preset.key
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.clickable {
                            customImageUri = null
                            presetKey = preset.key
                        }
                    ) {
                        Box {
                            Image(
                                painter = painterResource(id = preset.resId),
                                contentDescription = preset.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            )
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    showNameError = false
                },
                label = { Text("Plant nickname") },
                placeholder = { Text("e.g., Living Room Monstera") },
                isError = showNameError,
                supportingText = if (showNameError) {
                    { Text("Please enter a plant name") }
                } else null,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plant_name_input")
            )

            OutlinedTextField(
                value = species,
                onValueChange = { species = it },
                label = { Text("Species / variety") },
                placeholder = { Text("e.g., Monstera deliciosa") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plant_species_input")
            )

            Text("Room", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(StarterPlants.rooms, key = { it }) { roomOption ->
                    val selected = room == roomOption
                    FilterChip(
                        selected = selected,
                        onClick = { room = roomOption },
                        label = { Text(roomOption) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(999.dp)
                    )
                }
            }

            Text("Sunlight Needs", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SunlightLevel.entries, key = { it.name }) { level ->
                    val selected = sunlight == level
                    FilterChip(
                        selected = selected,
                        onClick = { sunlight = level },
                        label = { Text(level.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(999.dp)
                    )
                }
            }

            Text("Humidity Preference", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(HumidityLevel.entries, key = { it.name }) { level ->
                    val selected = humidity == level
                    FilterChip(
                        selected = selected,
                        onClick = { humidity = level },
                        label = { Text(level.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(999.dp)
                    )
                }
            }

            // Accessible Interval Steppers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IntervalStepperCard(
                    title = "Water every",
                    valueText = "$waterDays days",
                    onDecrement = { if (waterDays > 1) waterDays-- },
                    onIncrement = { if (waterDays < 60) waterDays++ },
                    modifier = Modifier.weight(1f)
                )
                IntervalStepperCard(
                    title = "Fertilize every",
                    valueText = "$fertilizeDays days",
                    onDecrement = { if (fertilizeDays > 7) fertilizeDays -= 7 },
                    onIncrement = { if (fertilizeDays < 120) fertilizeDays += 7 },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = potSize,
                onValueChange = { potSize = it },
                label = { Text("Pot size / material") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Care notes") },
                placeholder = { Text("Soil mix, window direction, quirks…") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        if (name.trim().isEmpty()) {
                            showNameError = true
                            return@Button
                        }
                        val saved = if (existingPlant != null) {
                            existingPlant.copy(
                                name = name.trim(),
                                species = species.trim().ifBlank { "Houseplant" },
                                room = room,
                                sunlightLevel = sunlight.name,
                                waterIntervalDays = waterDays,
                                fertilizeIntervalDays = fertilizeDays,
                                humidityLevel = humidity.name,
                                potSize = potSize.trim().ifBlank { "Standard pot" },
                                notes = notes.trim(),
                                imageUri = customImageUri,
                                presetImageKey = presetKey
                            )
                        } else {
                            PlantEntity(
                                name = name.trim(),
                                species = species.trim().ifBlank { "Houseplant" },
                                room = room,
                                sunlightLevel = sunlight.name,
                                waterIntervalDays = waterDays,
                                fertilizeIntervalDays = fertilizeDays,
                                humidityLevel = humidity.name,
                                potSize = potSize.trim().ifBlank { "Standard pot" },
                                notes = notes.trim(),
                                imageUri = customImageUri,
                                presetImageKey = presetKey,
                                lastWateredAt = System.currentTimeMillis(),
                                lastFertilizedAt = System.currentTimeMillis()
                            )
                        }
                        onSave(saved, existingPlant != null)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_plant_button")
                ) {
                    Text(if (existingPlant == null) "Add Plant" else "Save Changes")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun IntervalStepperCard(
    title: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.border(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant,
            RoundedCornerShape(16.dp)
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onDecrement) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Decrease $title",
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onIncrement) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Increase $title",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
