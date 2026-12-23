package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Yard
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Yard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.CareActionType
import com.example.data.local.PlantEntity
import com.example.data.local.ThemeMode
import com.example.reminders.ReminderScheduler
import com.example.ui.PlantBuddyViewModel
import com.example.ui.screens.AddEditPlantSheet
import com.example.ui.screens.PlantDetailScreen
import com.example.ui.screens.PlantDoctorScreen
import com.example.ui.screens.PlantsHomeScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.PlantBuddyTheme

private object Routes {
    const val PLANTS = "plants"
    const val SCHEDULE = "schedule"
    const val DOCTOR = "doctor"
    const val SETTINGS = "settings"
    const val PLANT_DETAIL = "plant_detail/{plantId}"

    fun detail(plantId: Long) = "plant_detail/$plantId"
}

private data class TopDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topDestinations = listOf(
    TopDestination(
        route = Routes.PLANTS,
        labelRes = R.string.nav_plants,
        selectedIcon = Icons.Rounded.Yard,
        unselectedIcon = Icons.Outlined.Yard,
        testTag = "nav_plants"
    ),
    TopDestination(
        route = Routes.SCHEDULE,
        labelRes = R.string.nav_schedule,
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_schedule"
    ),
    TopDestination(
        route = Routes.DOCTOR,
        labelRes = R.string.nav_doctor,
        selectedIcon = Icons.Rounded.LocalHospital,
        unselectedIcon = Icons.Outlined.LocalHospital,
        testTag = "nav_doctor"
    ),
    TopDestination(
        route = Routes.SETTINGS,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ReminderScheduler.ensureNotificationChannel(this)
        enableEdgeToEdge()
        setContent {
            PlantBuddyApp()
        }
    }
}

@Composable
fun PlantBuddyApp(viewModel: PlantBuddyViewModel = viewModel()) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val useDarkTheme = when (prefs.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    PlantBuddyTheme(darkTheme = useDarkTheme) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        val plants by viewModel.plants.collectAsStateWithLifecycle()
        val recentLogs by viewModel.recentLogs.collectAsStateWithLifecycle()
        val diagnoses by viewModel.diagnoses.collectAsStateWithLifecycle()
        val doctorState by viewModel.doctorState.collectAsStateWithLifecycle()
        val preselectedDoctorPlantId by viewModel.preselectedDoctorPlantId.collectAsStateWithLifecycle()

        val snackbarHostState = remember { SnackbarHostState() }
        var showAddEditSheet by remember { mutableStateOf(false) }
        var editingPlant by remember { mutableStateOf<PlantEntity?>(null) }

        LaunchedEffect(Unit) {
            viewModel.toastMessage.collect { msg ->
                snackbarHostState.showSnackbar(msg)
            }
        }

        val showTopChrome = topDestinations.any { it.route == currentRoute }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 720.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavRail && showTopChrome) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    containerColor = MaterialTheme.colorScheme.background,
                    floatingActionButton = {
                        if (currentRoute == Routes.PLANTS) {
                            ExtendedFloatingActionButton(
                                onClick = {
                                    editingPlant = null
                                    showAddEditSheet = true
                                },
                                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                                text = { Text("Add Plant") },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.testTag("fab_add_plant")
                            )
                        }
                    },
                    bottomBar = {
                        if (!useNavRail && showTopChrome) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp
                            ) {
                                topDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    val label = stringResource(dest.labelRes)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(dest.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.PLANTS
                        ) {
                            composable(Routes.PLANTS) {
                                PlantsHomeScreen(
                                    plants = plants,
                                    onPlantClick = { plant ->
                                        navController.navigate(Routes.detail(plant.id))
                                    },
                                    onQuickWater = { plant ->
                                        viewModel.logCareAction(plant, CareActionType.WATER, "Quick watered")
                                    },
                                    onWaterAllDue = { viewModel.waterAllDueToday() },
                                    onAddPlantClick = {
                                        editingPlant = null
                                        showAddEditSheet = true
                                    },
                                    onRestoreStarters = { viewModel.restoreStarterCollection() }
                                )
                            }

                            composable(Routes.SCHEDULE) {
                                ScheduleScreen(
                                    plants = plants,
                                    recentLogs = recentLogs,
                                    preferences = prefs,
                                    onPlantClick = { plant ->
                                        navController.navigate(Routes.detail(plant.id))
                                    },
                                    onLogCare = { plant, action ->
                                        viewModel.logCareAction(plant, action)
                                    },
                                    onOpenSettings = {
                                        navController.navigate(Routes.SETTINGS) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }

                            composable(Routes.DOCTOR) {
                                PlantDoctorScreen(
                                    plants = plants,
                                    preselectedPlantId = preselectedDoctorPlantId,
                                    diagnosesHistory = diagnoses,
                                    doctorState = doctorState,
                                    isGeminiKeyConfigured = viewModel.isGeminiKeyConfigured,
                                    onRunDiagnosis = { plantId, plantName, symptoms, uri, bitmap ->
                                        viewModel.runDiagnosis(plantId, plantName, symptoms, uri, bitmap)
                                    },
                                    onResetDoctor = { viewModel.resetDoctorState() },
                                    onDeleteDiagnosis = { viewModel.deleteDiagnosis(it) }
                                )
                            }

                            composable(Routes.SETTINGS) {
                                SettingsScreen(
                                    preferences = prefs,
                                    plantCount = plants.size,
                                    onToggleReminders = { viewModel.setRemindersEnabled(it) },
                                    onChangeReminderTime = { h, m -> viewModel.setReminderTime(h, m) },
                                    onSendTestNotification = { viewModel.sendTestNotification() },
                                    onChangeTheme = { viewModel.setThemeMode(it) },
                                    onChangeDefaultRoom = { viewModel.setDefaultRoom(it) },
                                    onRestoreStarters = { viewModel.restoreStarterCollection() }
                                )
                            }

                            composable(
                                route = Routes.PLANT_DETAIL,
                                arguments = listOf(navArgument("plantId") { type = NavType.LongType })
                            ) { entry ->
                                val plantId = entry.arguments?.getLong("plantId") ?: -1L
                                val plant by viewModel.observePlant(plantId)
                                    .collectAsStateWithLifecycle(initialValue = null)
                                val logs by viewModel.observeLogsForPlant(plantId)
                                    .collectAsStateWithLifecycle(initialValue = emptyList())

                                PlantDetailScreen(
                                    plant = plant,
                                    logs = logs,
                                    onBack = { navController.popBackStack() },
                                    onEditClick = { target ->
                                        editingPlant = target
                                        showAddEditSheet = true
                                    },
                                    onDeleteClick = { target ->
                                        viewModel.deletePlant(target)
                                        navController.popBackStack()
                                    },
                                    onLogCare = { target, action, note ->
                                        viewModel.logCareAction(target, action, note)
                                    },
                                    onDeleteLog = { viewModel.deleteCareLog(it) },
                                    onUpdateHealth = { target, status ->
                                        viewModel.savePlant(
                                            target.copy(healthStatus = status.name),
                                            isEditing = true
                                        )
                                    },
                                    onDiagnoseClick = { target ->
                                        viewModel.selectPlantForDoctor(target.id)
                                        navController.navigate(Routes.DOCTOR) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (showAddEditSheet) {
                AddEditPlantSheet(
                    existingPlant = editingPlant,
                    defaultRoom = prefs.defaultRoom,
                    onDismiss = {
                        showAddEditSheet = false
                        editingPlant = null
                    },
                    onSave = { plant, isEditing ->
                        viewModel.savePlant(plant, isEditing)
                    }
                )
            }
        }
    }
}
