package com.example.nutri.ui.screens

import androidx.compose.foundation.horizontalScroll
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.nutri.data.ai.FoodScanResult
import com.example.nutri.data.local.entity.MealEntity
import com.example.nutri.data.local.entity.NutritionGoalEntity
import com.example.nutri.data.model.MealType
import com.example.nutri.data.model.RecipePreview
import com.example.nutri.ui.theme.NutriOrange
import com.example.nutri.ui.theme.NutriOrangeSoft
import com.example.nutri.ui.theme.NutriTextPrimary

/**
 * Dialog for adding a new meal or editing an existing [MealEntity].
 * Keeps validation minimal and local to form fields (non-blank name, non-negative numbers).
 */
@Composable
fun MealEntryDialog(
    initialMeal: MealEntity?,
    initialMealType: MealType,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        mealType: MealType,
        servingSize: String,
        calories: Int,
        proteinGrams: Int,
        carbsGrams: Int,
        fatGrams: Int
    ) -> Unit,
    prefillRecipe: RecipePreview? = null,
    prefillScan: FoodScanResult? = null
) {
    val isEditing = initialMeal != null
    var name by remember(initialMeal, prefillRecipe, prefillScan) {
        mutableStateOf(initialMeal?.name ?: prefillScan?.dishTitle ?: prefillRecipe?.title.orEmpty())
    }
    var mealType by remember(initialMeal, initialMealType, prefillRecipe, prefillScan) {
        val scanMealType = prefillScan?.mealTypeSuggestion?.let { suggestion ->
            runCatching { MealType.valueOf(suggestion) }.getOrNull()
        }
        mutableStateOf(initialMeal?.mealType ?: scanMealType ?: initialMealType)
    }
    var servingSize by remember(initialMeal, prefillRecipe, prefillScan) {
        mutableStateOf(
            initialMeal?.servingSize
                ?: prefillScan?.scaleReferenceUsed?.takeIf { it.isNotBlank() }
                ?: "1 serving"
        )
    }
    var caloriesText by remember(initialMeal, prefillRecipe, prefillScan) {
        mutableStateOf(
            (initialMeal?.calories ?: prefillScan?.totals?.calories ?: prefillRecipe?.calories)
                ?.toString().orEmpty()
        )
    }
    var proteinText by remember(initialMeal, prefillRecipe, prefillScan) {
        mutableStateOf(
            (initialMeal?.proteinGrams ?: prefillScan?.totals?.proteinGrams ?: prefillRecipe?.proteinGrams)
                ?.toString().orEmpty()
        )
    }
    var carbsText by remember(initialMeal, prefillRecipe, prefillScan) {
        mutableStateOf((initialMeal?.carbsGrams ?: prefillScan?.totals?.carbsGrams)?.toString().orEmpty())
    }
    var fatText by remember(initialMeal, prefillRecipe, prefillScan) {
        mutableStateOf((initialMeal?.fatGrams ?: prefillScan?.totals?.fatGrams)?.toString().orEmpty())
    }

    val calories = caloriesText.toIntOrNull()
    val protein = proteinText.toIntOrNull() ?: 0
    val carbs = carbsText.toIntOrNull() ?: 0
    val fat = fatText.toIntOrNull() ?: 0
    val canSave = name.isNotBlank() && calories != null && calories >= 0

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = if (isEditing) "Edit Meal" else "Log Meal",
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
                    MealType.entries.forEach { option ->
                        FilterChip(
                            selected = mealType == option,
                            onClick = { mealType = option },
                            label = { Text(option.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NutriOrangeSoft,
                                selectedLabelColor = NutriOrange
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Meal Name") },
                    placeholder = { Text("e.g. Grilled Chicken Bowl") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = servingSize,
                    onValueChange = { servingSize = it },
                    label = { Text("Serving Size") },
                    placeholder = { Text("e.g. 1 bowl or 200g") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { text -> caloriesText = text.filter(Char::isDigit) },
                    label = { Text("Calories (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MacroNumberField(
                        label = "Protein (g)",
                        value = proteinText,
                        onValueChange = { proteinText = it },
                        modifier = Modifier.weight(1f)
                    )
                    MacroNumberField(
                        label = "Carbs (g)",
                        value = carbsText,
                        onValueChange = { carbsText = it },
                        modifier = Modifier.weight(1f)
                    )
                    MacroNumberField(
                        label = "Fat (g)",
                        value = fatText,
                        onValueChange = { fatText = it },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name.trim(),
                        mealType,
                        servingSize.trim().ifEmpty { "1 serving" },
                        calories ?: 0,
                        protein.coerceAtLeast(0),
                        carbs.coerceAtLeast(0),
                        fat.coerceAtLeast(0)
                    )
                },
                enabled = canSave,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = NutriOrange)
            ) {
                Text(if (isEditing) "Save" else "Add Meal", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = NutriTextPrimary)
            }
        }
    )
}

enum class GoalPreset(
    val label: String,
    val proteinPercent: Float,
    val carbsPercent: Float,
    val fatPercent: Float
) {
    Balanced("Balanced", 0.30f, 0.40f, 0.30f),
    HighProtein("High Protein", 0.40f, 0.35f, 0.25f),
    FatLoss("Fat Loss", 0.35f, 0.35f, 0.30f),
    Strength("Strength", 0.30f, 0.45f, 0.25f)
}

private fun calculatePresetMacros(calories: Int, preset: GoalPreset): Triple<Int, Int, Int> {
    val proteinGrams = ((calories * preset.proteinPercent) / 4f).roundToInt()
    val carbsGrams = ((calories * preset.carbsPercent) / 4f).roundToInt()
    val fatGrams = ((calories * preset.fatPercent) / 9f).roundToInt()
    return Triple(proteinGrams, carbsGrams, fatGrams)
}

/**
 * Dialog for editing daily nutrition targets.
 * Saves a versioned snapshot for the selected date via `GoalsRepository`.
 */
@Composable
fun EditGoalsDialog(
    currentGoal: NutritionGoalEntity,
    onDismiss: () -> Unit,
    onSave: (
        caloriesTarget: Int,
        proteinTargetGrams: Int,
        carbsTargetGrams: Int,
        fatTargetGrams: Int,
        hydrationTargetMl: Int
    ) -> Unit
) {
    var caloriesText by remember(currentGoal) {
        mutableStateOf(currentGoal.caloriesTarget.toString())
    }
    var selectedPreset by remember(currentGoal) {
        mutableStateOf<GoalPreset?>(null)
    }
    var proteinText by remember(currentGoal) {
        mutableStateOf(currentGoal.proteinTargetGrams.toString())
    }
    var carbsText by remember(currentGoal) {
        mutableStateOf(currentGoal.carbsTargetGrams.toString())
    }
    var fatText by remember(currentGoal) {
        mutableStateOf(currentGoal.fatTargetGrams.toString())
    }
    var hydrationText by remember(currentGoal) {
        mutableStateOf(currentGoal.hydrationTargetMl.toString())
    }

    val calories = caloriesText.toIntOrNull()
    val canSave = calories != null && calories >= 500

    fun applyPreset(preset: GoalPreset, cal: Int?) {
        selectedPreset = preset
        if (cal != null && cal > 0) {
            val (p, c, f) = calculatePresetMacros(cal, preset)
            proteinText = p.toString()
            carbsText = c.toString()
            fatText = f.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = "Daily Targets",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Goal Presets",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = NutriTextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoalPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = selectedPreset == preset,
                            onClick = { applyPreset(preset, caloriesText.toIntOrNull()) },
                            label = { Text(preset.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NutriOrangeSoft,
                                selectedLabelColor = NutriOrange
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { text ->
                        val filtered = text.filter(Char::isDigit)
                        caloriesText = filtered
                        val cal = filtered.toIntOrNull()
                        val currentPreset = selectedPreset
                        if (currentPreset != null && cal != null && cal > 0) {
                            val (p, c, f) = calculatePresetMacros(cal, currentPreset)
                            proteinText = p.toString()
                            carbsText = c.toString()
                            fatText = f.toString()
                        }
                    },
                    label = { Text("Calories (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MacroNumberField(
                        label = "Protein (g)",
                        value = proteinText,
                        onValueChange = {
                            proteinText = it
                            selectedPreset = null
                        },
                        modifier = Modifier.weight(1f)
                    )
                    MacroNumberField(
                        label = "Carbs (g)",
                        value = carbsText,
                        onValueChange = {
                            carbsText = it
                            selectedPreset = null
                        },
                        modifier = Modifier.weight(1f)
                    )
                    MacroNumberField(
                        label = "Fat (g)",
                        value = fatText,
                        onValueChange = {
                            fatText = it
                            selectedPreset = null
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = hydrationText,
                    onValueChange = { text -> hydrationText = text.filter(Char::isDigit) },
                    label = { Text("Hydration (ml)") },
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
                        calories ?: currentGoal.caloriesTarget,
                        proteinText.toIntOrNull() ?: currentGoal.proteinTargetGrams,
                        carbsText.toIntOrNull() ?: currentGoal.carbsTargetGrams,
                        fatText.toIntOrNull() ?: currentGoal.fatTargetGrams,
                        hydrationText.toIntOrNull() ?: currentGoal.hydrationTargetMl
                    )
                },
                enabled = canSave,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = NutriOrange)
            ) {
                Text("Save Targets", color = Color.White)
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
fun CustomWaterDialog(
    onDismiss: () -> Unit,
    onAdd: (amountMl: Int) -> Unit
) {
    var amountText by remember { mutableStateOf("350") }
    val amountMl = amountText.toIntOrNull()
    val canAdd = amountMl != null && amountMl in 1..5000

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = "Add Water",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        },
        text = {
            OutlinedTextField(
                value = amountText,
                onValueChange = { text -> amountText = text.filter(Char::isDigit) },
                label = { Text("Amount (ml)") },
                placeholder = { Text("e.g. 350") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onAdd(amountMl ?: 0) },
                enabled = canAdd,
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
private fun MacroNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { text -> onValueChange(text.filter(Char::isDigit)) },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = modifier
    )
}
