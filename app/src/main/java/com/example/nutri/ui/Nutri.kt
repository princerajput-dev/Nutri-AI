package com.example.nutri.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nutri.data.model.AgendaItem
import com.example.nutri.data.model.PlanCategory
import com.example.nutri.data.model.NutriDestination
import com.example.nutri.data.repository.FakeNutriRepository
import com.example.nutri.data.repository.NutriRepository
import com.example.nutri.ui.navigation.NutriBottomNavigationBar
import com.example.nutri.ui.screens.AutoPlanScreen
import com.example.nutri.ui.screens.InsightsScreen
import com.example.nutri.ui.screens.NutritionScreen
import com.example.nutri.ui.screens.PlanYourDayScreen
import com.example.nutri.ui.screens.ProfileScreen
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
import java.util.UUID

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

    val nutritionState by repository.nutritionState.collectAsState()
    val planState by repository.planState.collectAsState()
    val autoPlanState by repository.autoPlanState.collectAsState()
    val insightsState by repository.insightsState.collectAsState()
    val profileState by repository.profileState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showAddAgendaDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    fun notify(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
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
                    NutritionScreen(
                        uiState = nutritionState,
                        onSelectDay = repository::selectNutritionDay,
                        onSelectMeal = repository::selectMealFilter,
                        onToggleMealCompleted = repository::toggleMealCompleted,
                        onToggleFastingPaused = repository::toggleFastingPaused,
                        onRecipeClick = { recipe ->
                            repository.addRecipeToMealBag(recipe.id)
                            notify("Added ${recipe.title} to meal bag")
                        },
                        onAvatarClick = {
                            activeDestinationName = NutriDestination.Profile.name
                        },
                        onCartClick = {
                            notify("${nutritionState.cartCount} recipes ready in your meal bag")
                        }
                    )
                }

                NutriDestination.Plan -> {
                    PlanYourDayScreen(
                        uiState = planState,
                        onSelectCategory = repository::selectPlanCategory,
                        onSelectViewMode = repository::selectPlanViewMode,
                        onSelectCalendarDay = repository::selectCalendarDay,
                        onPreviousDay = { repository.shiftPlanDate(-1) },
                        onNextDay = { repository.shiftPlanDate(1) },
                        onAutoPlanClick = {
                            activeDestinationName = NutriDestination.AutoPlan.name
                        },
                        onAddAgendaClick = { showAddAgendaDialog = true },
                        onToggleAgendaItem = repository::toggleAgendaCompleted
                    )
                }

                NutriDestination.AutoPlan -> {
                    AutoPlanScreen(
                        uiState = autoPlanState,
                        onSelectFocus = repository::selectAutoPlanFocus,
                        onPromptChange = repository::updateAutoPlanPrompt,
                        onToggleSuggestion = repository::toggleAutoPlanSuggestionAccepted,
                        onApplyToPlan = {
                            repository.applyAcceptedSuggestionsToPlan()
                            activeDestinationName = NutriDestination.Plan.name
                            notify("Added selected AI suggestions to today's agenda")
                        },
                        onRegenerate = {
                            repository.regenerateAutoPlan()
                            notify("Updated AI suggestions")
                        }
                    )
                }

                NutriDestination.Insights -> {
                    InsightsScreen(
                        uiState = insightsState,
                        onSelectRange = repository::selectInsightRange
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

        // Snackbar positioned gracefully above the floating bottom navigation bar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp, start = 20.dp, end = 20.dp)
        )

        // Docked floating frosted bottom navigation bar
        NutriBottomNavigationBar(
            selectedDestination = activeDestination,
            onDestinationSelected = { destination ->
                activeDestinationName = destination.name
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showAddAgendaDialog) {
        AddAgendaDialog(
            initialCategory = planState.selectedCategory,
            onDismiss = { showAddAgendaDialog = false },
            onSave = { category, typeLabel, title, time ->
                repository.addAgendaItem(
                    AgendaItem(
                        id = UUID.randomUUID().toString(),
                        category = category,
                        typeLabel = typeLabel.ifBlank { category.label },
                        title = title.trim(),
                        timeLabel = time.ifBlank { null }
                    )
                )
                showAddAgendaDialog = false
                notify("Added \"$title\" to Agenda")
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
    initialCategory: PlanCategory,
    onDismiss: () -> Unit,
    onSave: (PlanCategory, String, String, String) -> Unit
) {
    var category by remember { mutableStateOf(initialCategory) }
    var typeLabel by remember { mutableStateOf(if (initialCategory == PlanCategory.Workout) "Strength" else "Snack") }
    var title by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("04:30 PM") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = "Add Agenda Item",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlanCategory.entries.forEach { option ->
                        FilterChip(
                            selected = category == option,
                            onClick = {
                                category = option
                                typeLabel = if (option == PlanCategory.Workout) "Strength" else "Meal"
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
                    label = { Text("Time (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(category, typeLabel, title, time) },
                enabled = title.isNotBlank(),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = NutriOrange)
            ) {
                Text("Add", color = Color.White)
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

