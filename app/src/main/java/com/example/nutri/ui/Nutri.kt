package com.example.nutri.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutri.NutriApplication
import com.example.nutri.data.ai.FoodScanResult
import com.example.nutri.data.ai.NutritionContextSnapshot
import com.example.nutri.data.local.entity.AgendaItemEntity
import com.example.nutri.data.local.entity.MealEntity
import com.example.nutri.data.model.MealType
import com.example.nutri.data.model.PlanCategory
import com.example.nutri.data.model.NutriDestination
import com.example.nutri.data.model.RecipePreview
import com.example.nutri.data.repository.FakeNutriRepository
import com.example.nutri.data.repository.NutriRepository
import com.example.nutri.ui.navigation.NutriBottomNavigationBar
import com.example.nutri.ui.screens.AiHubScreen
import com.example.nutri.ui.screens.CustomWaterDialog
import com.example.nutri.ui.screens.EditGoalsDialog
import com.example.nutri.ui.screens.InsightsScreen
import com.example.nutri.ui.screens.MealEntryDialog
import com.example.nutri.ui.screens.NutritionScreen
import com.example.nutri.ui.screens.PlanYourDayScreen
import com.example.nutri.ui.screens.ProfileScreen
import com.example.nutri.ui.viewmodel.AiViewModel
import com.example.nutri.ui.viewmodel.InsightsViewModel
import com.example.nutri.ui.viewmodel.PlanViewModel
import com.example.nutri.ui.viewmodel.formatMinutesToTimeLabel
import com.example.nutri.ui.viewmodel.NutritionViewModel
import com.example.nutri.ui.theme.NutriCanvas
import com.example.nutri.ui.theme.NutriOrange
import com.example.nutri.ui.theme.NutriOrangeSoft
import com.example.nutri.ui.theme.NutriOrbLavender
import com.example.nutri.ui.theme.NutriOrbPeach
import com.example.nutri.ui.theme.NutriOrbSky
import com.example.nutri.ui.theme.NutriTextPrimary
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.launch

/**
 * Root composable for the Nutri app.
 *
 * Accepts a [NutriRepository] so production builds can inject a Firebase-backed repository
 * while previews and tests use [FakeNutriRepository].
 */
@Composable
fun Nutri(
    repository: NutriRepository = remember { FakeNutriRepository() }
) {
    var activeDestinationName by rememberSaveable { mutableStateOf(NutriDestination.Nutrition.name) }
    val activeDestination = NutriDestination.valueOf(activeDestinationName)

    val context = LocalContext.current
    val appContainer = remember(context) {
        (context.applicationContext as NutriApplication).container
    }
    val nutritionViewModel: NutritionViewModel = viewModel(
        factory = NutritionViewModel.factory(appContainer)
    )
    val nutritionDashboardState by nutritionViewModel.state.collectAsStateWithLifecycle()

    val planViewModel: PlanViewModel = viewModel(
        factory = PlanViewModel.factory(appContainer)
    )
    val planDashboardState by planViewModel.state.collectAsStateWithLifecycle()
    val planState = planDashboardState.uiState

    val insightsViewModel: InsightsViewModel = viewModel(
        factory = InsightsViewModel.factory(appContainer)
    )
    val insightsDashboardState by insightsViewModel.state.collectAsStateWithLifecycle()

    val aiViewModel: AiViewModel = viewModel(
        factory = AiViewModel.factory(appContainer)
    )
    val aiState by aiViewModel.state.collectAsStateWithLifecycle()

    val nutritionState by repository.nutritionState.collectAsState()
    val profileState by repository.profileState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showAddAgendaDialog by remember { mutableStateOf(false) }
    var itemBeingEdited by remember { mutableStateOf<AgendaItemEntity?>(null) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showMealDialog by remember { mutableStateOf(false) }
    var mealBeingEdited by remember { mutableStateOf<MealEntity?>(null) }
    var prefillRecipe by remember { mutableStateOf<RecipePreview?>(null) }
    var prefillScan by remember { mutableStateOf<FoodScanResult?>(null) }
    var dialogInitialMealType by remember { mutableStateOf(MealType.Lunch) }
    var showEditGoalsDialog by remember { mutableStateOf(false) }
    var showCustomWaterDialog by remember { mutableStateOf(false) }
    var isScannerCameraOpen by remember { mutableStateOf(false) }

    fun notify(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(nutritionDashboardState.errorMessage) {
        val message = nutritionDashboardState.errorMessage ?: return@LaunchedEffect
        notify(message)
        nutritionViewModel.clearError()
    }

    LaunchedEffect(planDashboardState.errorMessage) {
        val message = planDashboardState.errorMessage ?: return@LaunchedEffect
        notify(message)
        planViewModel.clearError()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NutriCanvas)
            .drawBehind {
                // Ambient Mesh Background Orbs (design.md)
                // Top-left: Warm Peach (#FDE2CE at 55%)
                drawCircle(
                    color = NutriOrbPeach,
                    radius = size.minDimension * 0.65f,
                    center = Offset(size.width * 0.15f, size.height * 0.1f)
                )
                // Mid-right: Sky Blue (#D4E6F9 at 55%)
                drawCircle(
                    color = NutriOrbSky,
                    radius = size.minDimension * 0.6f,
                    center = Offset(size.width * 0.9f, size.height * 0.45f)
                )
                // Bottom-center: Soft Lavender (#E4E0F5 at 40%)
                drawCircle(
                    color = NutriOrbLavender,
                    radius = size.minDimension * 0.7f,
                    center = Offset(size.width * 0.5f, size.height * 0.9f)
                )
            }
    ) {
        AnimatedContent(
            targetState = activeDestination,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "nutriTabTransition",
            modifier = Modifier.fillMaxSize()
        ) { destination ->
            when (destination) {
                NutriDestination.Nutrition -> {
                    val roomUiState = nutritionDashboardState.uiState.copy(
                        userDisplayName = profileState.user.displayName,
                        cartCount = nutritionState.cartCount,
                        fasting = nutritionState.fasting,
                        recipes = nutritionState.recipes
                    )
                    NutritionScreen(
                        uiState = roomUiState,
                        onSelectDay = nutritionViewModel::selectDayById,
                        onSelectMeal = nutritionViewModel::selectMealFilter,
                        onToggleMealCompleted = { mealType ->
                            mealBeingEdited = null
                            prefillRecipe = null
                            prefillScan = null
                            dialogInitialMealType = mealType
                            showMealDialog = true
                        },
                        onRecipeClick = { recipe ->
                            mealBeingEdited = null
                            prefillRecipe = recipe
                            prefillScan = null
                            dialogInitialMealType = nutritionDashboardState.selectedMealType
                            showMealDialog = true
                        },
                        onAvatarClick = {
                            activeDestinationName = NutriDestination.Profile.name
                        },
                        selectedMealType = nutritionDashboardState.selectedMealType,
                        loggedMeals = nutritionDashboardState.filteredMeals,
                        remainingCalories = nutritionDashboardState.totals.remainingCalories,
                        overTargetCalories = nutritionDashboardState.totals.overTargetCalories,
                        onAddMealClick = {
                            mealBeingEdited = null
                            prefillRecipe = null
                            prefillScan = null
                            dialogInitialMealType = nutritionDashboardState.selectedMealType
                            showMealDialog = true
                        },
                        onEditMealClick = { meal ->
                            mealBeingEdited = meal
                            prefillRecipe = null
                            prefillScan = null
                            dialogInitialMealType = meal.mealType
                            showMealDialog = true
                        },
                        onDeleteMealClick = { meal ->
                            nutritionViewModel.deleteMeal(meal.id)
                            notify("Removed \"${meal.name}\"")
                        },
                        onEditGoalsClick = {
                            showEditGoalsDialog = true
                        },
                        waterConsumedMl = nutritionDashboardState.waterConsumedMl,
                        waterTargetMl = nutritionDashboardState.waterTargetMl,
                        canUndoWater = nutritionDashboardState.canUndoWater,
                        onQuickAddWater = { amountMl ->
                            nutritionViewModel.addWater(amountMl)
                            notify("Added $amountMl ml water")
                        },
                        onCustomWaterClick = {
                            showCustomWaterDialog = true
                        },
                        onUndoWaterClick = {
                            nutritionViewModel.undoLastWaterEntry()
                            notify("Undid last water entry")
                        }
                    )
                }

                NutriDestination.Plan -> {
                    PlanYourDayScreen(
                        uiState = planState,
                        onSelectCategory = planViewModel::selectCategory,
                        onSelectViewMode = planViewModel::selectViewMode,
                        onSelectCalendarDay = planViewModel::selectCalendarDay,
                        onPreviousDay = { planViewModel.shiftDate(-1) },
                        onNextDay = { planViewModel.shiftDate(1) },
                        onAutoPlanClick = {
                            activeDestinationName = NutriDestination.AutoPlan.name
                        },
                        onAddAgendaClick = {
                            itemBeingEdited = null
                            showAddAgendaDialog = true
                        },
                        onToggleAgendaItem = planViewModel::toggleAgendaCompleted,
                        onEditAgendaItem = { itemId ->
                            val item = planDashboardState.rawItemsForDay.firstOrNull { it.id == itemId }
                            if (item != null) {
                                itemBeingEdited = item
                                showAddAgendaDialog = true
                            }
                        },
                        onDeleteAgendaItem = planViewModel::deleteAgendaItem
                    )
                }

                NutriDestination.AutoPlan -> {
                    val contextSnapshot = NutritionContextSnapshot(
                        consumedCalories = nutritionDashboardState.totals.consumedCalories,
                        targetCalories = nutritionDashboardState.totals.targetCalories,
                        remainingCalories = nutritionDashboardState.totals.remainingCalories,
                        proteinGrams = nutritionDashboardState.totals.proteinGrams,
                        proteinTargetGrams = nutritionDashboardState.activeGoal.proteinTargetGrams,
                        carbsGrams = nutritionDashboardState.totals.carbsGrams,
                        carbsTargetGrams = nutritionDashboardState.activeGoal.carbsTargetGrams,
                        fatGrams = nutritionDashboardState.totals.fatGrams,
                        fatTargetGrams = nutritionDashboardState.activeGoal.fatTargetGrams,
                        waterConsumedMl = nutritionDashboardState.waterConsumedMl,
                        waterTargetMl = nutritionDashboardState.waterTargetMl
                    )
                    AiHubScreen(
                        uiState = aiState,
                        nutritionContext = contextSnapshot,
                        onSelectMode = aiViewModel::selectMode,
                        onPromptChange = aiViewModel::updatePromptInput,
                        onSendQuestion = { aiViewModel.sendQuestion(contextSnapshot) },
                        onSelectCookingStyle = aiViewModel::selectCookingStyle,
                        onUserNoteChange = aiViewModel::updateUserNote,
                        onFixResultInputChange = aiViewModel::updateFixResultInput,
                        onPhotoPicked = aiViewModel::onPhotoPicked,
                        onCameraBitmapCaptured = aiViewModel::onCameraBitmapCaptured,
                        onRetryScan = { aiViewModel.analyzeSelectedPhoto() },
                        onApplyFollowUpChip = aiViewModel::applyFollowUpChip,
                        onSubmitFixCorrection = aiViewModel::submitFixCorrection,
                        onClearScan = aiViewModel::clearScan,
                        onSaveScanToMealLog = { scan ->
                            mealBeingEdited = null
                            prefillRecipe = null
                            prefillScan = scan
                            dialogInitialMealType = runCatching {
                                MealType.valueOf(scan.mealTypeSuggestion)
                            }.getOrDefault(nutritionDashboardState.selectedMealType)
                            showMealDialog = true
                        },
                        onScannerVisibilityChanged = { isScannerCameraOpen = it }
                    )
                }

                NutriDestination.Insights -> {
                    InsightsScreen(
                        uiState = insightsDashboardState.uiState,
                        onSelectRange = insightsViewModel::selectRange,
                        hasData = insightsDashboardState.hasSufficientData
                    )
                }

                NutriDestination.Profile -> {
                    ProfileScreen(
                        uiState = profileState,
                        onEditProfileClick = { showEditProfileDialog = true },
                        onAddDeviceClick = {
                            repository.incrementConnectedDevices()
                            notify("Wearable device paired successfully")
                        },
                        onUpgradeClick = {
                            repository.upgradeToPremium()
                            notify("Welcome to Nutri AI Premium!")
                        },
                        onSettingClick = { item ->
                            notify("Opening ${item.title}")
                        },
                        onLogoutClick = {
                            notify("Sign-out will connect to Firebase Auth")
                        }
                    )
                }
            }
        }

        if (!isScannerCameraOpen) {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp, start = 20.dp, end = 20.dp)
            )

            NutriBottomNavigationBar(
                selectedDestination = activeDestination,
                onDestinationSelected = { destination ->
                    activeDestinationName = destination.name
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    if (showMealDialog) {
        MealEntryDialog(
            initialMeal = mealBeingEdited,
            initialMealType = dialogInitialMealType,
            prefillRecipe = prefillRecipe,
            prefillScan = prefillScan,
            onDismiss = {
                showMealDialog = false
                mealBeingEdited = null
                prefillRecipe = null
                prefillScan = null
            },
            onSave = { name, mealType, servingSize, calories, protein, carbs, fat ->
                val existing = mealBeingEdited
                if (existing != null) {
                    nutritionViewModel.updateMeal(
                        existing.copy(
                            name = name,
                            mealType = mealType,
                            servingSize = servingSize,
                            calories = calories,
                            proteinGrams = protein,
                            carbsGrams = carbs,
                            fatGrams = fat
                        )
                    )
                    notify("Updated \"$name\"")
                } else {
                    nutritionViewModel.addMeal(
                        name = name,
                        mealType = mealType,
                        servingSize = servingSize,
                        calories = calories,
                        proteinGrams = protein,
                        carbsGrams = carbs,
                        fatGrams = fat
                    )
                    notify("Logged \"$name\"")
                }
                showMealDialog = false
                mealBeingEdited = null
                prefillRecipe = null
                prefillScan = null
            }
        )
    }

    if (showEditGoalsDialog) {
        EditGoalsDialog(
            currentGoal = nutritionDashboardState.activeGoal,
            onDismiss = { showEditGoalsDialog = false },
            onSave = { calories, protein, carbs, fat, hydration ->
                nutritionViewModel.saveGoal(
                    caloriesTarget = calories,
                    proteinTargetGrams = protein,
                    carbsTargetGrams = carbs,
                    fatTargetGrams = fat,
                    hydrationTargetMl = hydration
                )
                showEditGoalsDialog = false
                notify("Daily targets updated")
            }
        )
    }

    if (showCustomWaterDialog) {
        CustomWaterDialog(
            onDismiss = { showCustomWaterDialog = false },
            onAdd = { amountMl ->
                nutritionViewModel.addWater(amountMl)
                showCustomWaterDialog = false
                notify("Added $amountMl ml water")
            }
        )
    }

    if (showAddAgendaDialog) {
        val editing = itemBeingEdited
        AddAgendaDialog(
            initialItem = editing,
            initialCategory = planState.selectedCategory,
            onDismiss = {
                showAddAgendaDialog = false
                itemBeingEdited = null
            },
            onSave = { category, typeLabel, title, timeText, durationMinutes ->
                if (editing != null) {
                    planViewModel.updateAgendaItem(
                        existing = editing,
                        category = category,
                        typeLabel = typeLabel,
                        title = title,
                        timeText = timeText,
                        durationMinutes = durationMinutes,
                        notes = editing.notes
                    )
                    notify("Updated \"$title\"")
                } else {
                    planViewModel.addAgendaItem(
                        category = category,
                        typeLabel = typeLabel,
                        title = title,
                        timeText = timeText,
                        durationMinutes = durationMinutes
                    )
                    notify("Added \"$title\" to Agenda")
                }
                showAddAgendaDialog = false
                itemBeingEdited = null
            }
        )
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            initialName = profileState.user.displayName,
            initialEmail = profileState.user.email,
            initialGoal = profileState.user.dailyCalorieGoal,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, email, goal ->
                repository.updateProfile(name, email, goal)
                showEditProfileDialog = false
                notify("Profile updated")
            }
        )
    }
}

@Composable
private fun AddAgendaDialog(
    initialItem: AgendaItemEntity?,
    initialCategory: PlanCategory,
    onDismiss: () -> Unit,
    onSave: (PlanCategory, String, String, String, Int?) -> Unit
) {
    val isEditing = initialItem != null
    var category by remember(initialItem, initialCategory) {
        mutableStateOf(initialItem?.category ?: initialCategory)
    }
    var typeLabel by remember(initialItem) {
        mutableStateOf(initialItem?.typeLabel ?: if (initialCategory == PlanCategory.Workout) "Strength" else "Snack")
    }
    var title by remember(initialItem) {
        mutableStateOf(initialItem?.title.orEmpty())
    }
    var time by remember(initialItem) {
        mutableStateOf(formatMinutesToTimeLabel(initialItem?.timeMinutesOfDay) ?: "04:30 PM")
    }
    var durationText by remember(initialItem) {
        mutableStateOf(initialItem?.durationMinutes?.toString().orEmpty())
    }

    val durationMinutes = durationText.toIntOrNull()
    val canSave = title.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = if (isEditing) "Edit Agenda Item" else "Add Agenda Item",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlanCategory.entries.forEach { option ->
                        FilterChip(
                            selected = category == option,
                            onClick = {
                                category = option
                                if (!isEditing) {
                                    typeLabel = if (option == PlanCategory.Workout) "Strength" else "Meal"
                                }
                            },
                            label = { Text(option.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NutriOrangeSoft,
                                selectedLabelColor = NutriOrange
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = typeLabel,
                    onValueChange = { typeLabel = it },
                    label = { Text("Category Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    placeholder = { Text("e.g. Core Circuit or Avocado Toast") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Time (optional, e.g. 04:30 PM)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { text -> durationText = text.filter(Char::isDigit) },
                    label = { Text("Duration in minutes (optional)") },
                    placeholder = { Text("e.g. 30") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        category,
                        typeLabel.trim().ifEmpty { category.label },
                        title.trim(),
                        time.trim(),
                        durationMinutes
                    )
                },
                enabled = canSave,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = NutriOrange)
            ) {
                Text(if (isEditing) "Save" else "Add", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = NutriTextPrimary)
            }
        }
    )
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialEmail: String,
    initialGoal: Int,
    onDismiss: () -> Unit,
    onSave: (String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }
    var goalText by remember { mutableStateOf(initialGoal.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = "Edit Profile",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { text -> goalText = text.filter { it.isDigit() } },
                    label = { Text("Daily Calorie Target (kcal)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, email, goalText.toIntOrNull() ?: initialGoal) },
                enabled = name.isNotBlank() && email.isNotBlank(),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = NutriOrange)
            ) {
                Text("Save", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = NutriTextPrimary)
            }
        }
    )
}

