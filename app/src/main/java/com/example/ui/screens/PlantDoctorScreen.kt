package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.DiagnosisRecordEntity
import com.example.data.local.DiagnosisSeverity
import com.example.data.local.PlantEntity
import com.example.data.local.PlantIssue
import com.example.data.local.PlantIssueGuide
import com.example.data.remote.PlantDiagnosisResult
import com.example.ui.DoctorUiState
import com.example.ui.components.SeverityBadge
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedSoft
import com.example.ui.theme.SunAmber
import com.example.ui.theme.SunAmberSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val symptomChips = listOf(
    "Yellow leaves",
    "Brown crispy tips",
    "Drooping stems",
    "White powdery spots",
    "Tiny webbing",
    "Soggy soil"
)

@Composable
fun PlantDoctorScreen(
    plants: List<PlantEntity>,
    preselectedPlantId: Long?,
    diagnosesHistory: List<DiagnosisRecordEntity>,
    doctorState: DoctorUiState,
    isGeminiKeyConfigured: Boolean,
    onRunDiagnosis: (plantId: Long?, plantName: String, symptoms: String, photoUri: Uri?, bitmap: Bitmap?) -> Unit,
    onResetDoctor: () -> Unit,
    onDeleteDiagnosis: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = AI Scan, 1 = Issue Guide
    var selectedPlantId by rememberSaveable { mutableStateOf<Long?>(null) }
    var symptomsText by rememberSaveable { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    var guideSearch by rememberSaveable { mutableStateOf("") }
    var guideCategory by rememberSaveable { mutableStateOf("All") }
    var expandedIssueId by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(preselectedPlantId) {
        if (preselectedPlantId != null) {
            selectedPlantId = preselectedPlantId
            selectedTab = 0
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
            capturedBitmap = null
        }
    }

    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            capturedBitmap = bitmap
            selectedPhotoUri = null
        }
    }

    val guideCategories = remember {
        listOf("All") + PlantIssueGuide.issues.map { it.category }.distinct()
    }

    val filteredIssues by remember(guideSearch, guideCategory) {
        derivedStateOf {
            PlantIssueGuide.issues.filter { issue ->
                val matchesCat = guideCategory == "All" || issue.category == guideCategory
                val q = guideSearch.trim().lowercase()
                val matchesQ = q.isEmpty() ||
                    issue.title.lowercase().contains(q) ||
                    issue.symptoms.any { it.lowercase().contains(q) } ||
                    issue.causes.any { it.lowercase().contains(q) }
                matchesCat && matchesQ
            }
        }
    }

    val selectedPlant = remember(plants, selectedPlantId) {
        plants.firstOrNull { it.id == selectedPlantId }
    }

    val historyFmt = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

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
                .testTag("doctor_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Plant Doctor",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "AI disease scanning & offline houseplant remedy guide",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "segmented") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("doctor_tab_ai")
                    ) {
                        Text("AI Scan")
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("doctor_tab_guide")
                    ) {
                        Text("Issue Guide")
                    }
                }
            }

            if (selectedTab == 0) {
                // Honest Configuration Notice when GEMINI_API_KEY is not set
                if (!isGeminiKeyConfigured) {
                    item(key = "key_notice") {
                        Surface(
                            color = SunAmberSoft,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = SunAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Live AI Scan requires GEMINI_API_KEY",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Add GEMINI_API_KEY in the AI Studio Secrets panel to enable Gemini photo diagnosis without Firebase. You can also browse the full offline Issue Guide anytime.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Scan Input Card
                item(key = "scan_card") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Photo attachment preview or picker buttons
                            if (selectedPhotoUri != null || capturedBitmap != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(210.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                ) {
                                    if (capturedBitmap != null) {
                                        Image(
                                            bitmap = capturedBitmap!!.asImageBitmap(),
                                            contentDescription = stringResource(R.string.cd_selected_photo),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        AsyncImage(
                                            model = selectedPhotoUri,
                                            contentDescription = stringResource(R.string.cd_selected_photo),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            selectedPhotoUri = null
                                            capturedBitmap = null
                                        },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove photo",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .testTag("doctor_pick_photo_button")
                                    ) {
                                        Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Gallery")
                                    }
                                    OutlinedButton(
                                        onClick = { cameraPreviewLauncher.launch(null) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .testTag("doctor_camera_button")
                                    ) {
                                        Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Camera")
                                    }
                                }
                            }

                            // Optional plant link chips
                            if (plants.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "Link to a plant (optional)",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(plants, key = { it.id }) { plant ->
                                            val selected = selectedPlantId == plant.id
                                            FilterChip(
                                                selected = selected,
                                                onClick = {
                                                    selectedPlantId = if (selected) null else plant.id
                                                },
                                                label = { Text(plant.name) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                                ),
                                                shape = RoundedCornerShape(999.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = symptomsText,
                                onValueChange = { symptomsText = it },
                                label = { Text("Describe what you notice") },
                                placeholder = { Text("e.g., Lower leaves turning yellow with brown edges") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("doctor_symptoms_input")
                            )

                            // Quick symptom chips
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(symptomChips, key = { it }) { chip ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier.clickable {
                                            symptomsText = if (symptomsText.isBlank()) chip
                                            else if (!symptomsText.contains(chip, ignoreCase = true)) "$symptomsText, $chip"
                                            else symptomsText
                                        }
                                    ) {
                                        Text(
                                            text = "+ $chip",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    onRunDiagnosis(
                                        selectedPlant?.id,
                                        selectedPlant?.name ?: "Houseplant",
                                        symptomsText.trim(),
                                        selectedPhotoUri,
                                        capturedBitmap
                                    )
                                },
                                enabled = doctorState !is DoctorUiState.Analyzing,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("doctor_diagnose_button")
                            ) {
                                if (doctorState is DoctorUiState.Analyzing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Analyzing foliage…")
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Diagnose Plant")
                                }
                            }
                        }
                    }
                }

                // Diagnosis State Output
                when (doctorState) {
                    is DoctorUiState.Success -> {
                        item(key = "diagnosis_result") {
                            DiagnosisResultCard(
                                result = doctorState.result,
                                onDismiss = onResetDoctor
                            )
                        }
                    }
                    DoctorUiState.MissingApiKey -> {
                        item(key = "diagnosis_missing_key") {
                            Surface(
                                color = SunAmberSoft,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "GEMINI_API_KEY not configured",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Open the Secrets panel in AI Studio, add your Gemini API key under GEMINI_API_KEY, and rebuild to run live plant disease diagnosis. Meanwhile, tap Issue Guide above for instant offline diagnostics.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    OutlinedButton(onClick = { selectedTab = 1 }) {
                                        Text("Open Issue Guide")
                                    }
                                }
                            }
                        }
                    }
                    is DoctorUiState.Error -> {
                        item(key = "diagnosis_error") {
                            Surface(
                                color = AlertRedSoft,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = doctorState.message,
                                    color = AlertRed,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                    else -> Unit
                }

                // Saved Scan History
                if (diagnosesHistory.isNotEmpty()) {
                    item(key = "history_heading") {
                        Text(
                            text = "Recent Scans",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    items(diagnosesHistory, key = { it.id }) { record ->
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
                                    .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(record.diagnosisTitle, style = MaterialTheme.typography.titleSmall)
                                        SeverityBadge(severity = DiagnosisSeverity.fromKey(record.severity))
                                    }
                                    Text(
                                        text = "${record.plantName} · ${historyFmt.format(Date(record.createdAt))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = record.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteDiagnosis(record.id) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete scan",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Offline Issue Guide Tab
                item(key = "guide_search") {
                    OutlinedTextField(
                        value = guideSearch,
                        onValueChange = { guideSearch = it },
                        placeholder = { Text("Search symptoms (e.g., yellow, mites, rot)") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("issue_guide_search")
                    )
                }

                item(key = "guide_categories") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(guideCategories, key = { it }) { cat ->
                            val selected = guideCategory == cat
                            FilterChip(
                                selected = selected,
                                onClick = { guideCategory = cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(999.dp)
                            )
                        }
                    }
                }

                items(filteredIssues, key = { it.id }) { issue ->
                    IssueGuideCard(
                        issue = issue,
                        expanded = expandedIssueId == issue.id,
                        onToggle = {
                            expandedIssueId = if (expandedIssueId == issue.id) null else issue.id
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DiagnosisResultCard(
    result: PlantDiagnosisResult,
    onDismiss: () -> Unit
) {
    val severity = DiagnosisSeverity.fromKey(result.severity)
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    Icon(
                        imageVector = Icons.Rounded.LocalHospital,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = result.title,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close result")
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SeverityBadge(severity = severity)
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "Confidence: ${result.confidence}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = result.summary,
                style = MaterialTheme.typography.bodyMedium
            )

            if (result.causes.isNotEmpty()) {
                BulletSection(title = "Likely Causes", items = result.causes)
            }
            if (result.treatments.isNotEmpty()) {
                BulletSection(title = "Action Plan", items = result.treatments)
            }
            if (result.prevention.isNotEmpty()) {
                BulletSection(title = "Prevention", items = result.prevention)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Saved to on-device scan history",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun IssueGuideCard(
    issue: PlantIssue,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .clickable(onClick = onToggle)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(issue.title, style = MaterialTheme.typography.titleMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SeverityBadge(severity = issue.severity)
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = issue.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BulletSection(title = "Symptoms", items = issue.symptoms)
                    BulletSection(title = "Common Causes", items = issue.causes)
                    BulletSection(title = "How to Treat", items = issue.remedies)
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Spa,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Prevention: ${issue.prevention}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BulletSection(title: String, items: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        items.forEach { line ->
            Text(
                text = "• $line",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
