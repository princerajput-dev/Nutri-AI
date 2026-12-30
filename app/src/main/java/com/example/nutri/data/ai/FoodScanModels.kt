package com.example.nutri.data.ai

import kotlinx.serialization.Serializable

/**
 * Typed outcome wrapper for asynchronous AI operations (Ask AI & Scan Food).
 */
sealed interface AiResult<out T> {
    data class Success<T>(val data: T) : AiResult<T>
    data class Error(
        val message: String,
        val isRetryable: Boolean = true
    ) : AiResult<Nothing>
}

enum class AiTabMode(val label: String) {
    AskAi("Ask AI"),
    ScanFood("Scan Food")
}

/**
 * Biggest single calorie-error multiplier in Indian meals:
 * restaurant/dhaba gravies commonly contain 2x-3x more oil/butter/cream than home cooking.
 */
enum class CookingStyle(val label: String) {
    HomeCooked("Home cooked"),
    RestaurantDhaba("Restaurant / Dhaba")
}

@Serializable
data class ScannedFoodItem(
    val name: String = "",
    val estimatedPortion: String = "1 serving",
    val estimatedGrams: Int = 0,
    val calories: Int = 0,
    val proteinGrams: Int = 0,
    val carbsGrams: Int = 0,
    val fatGrams: Int = 0,
    val confidence: String = "medium"
)

@Serializable
data class ScannedTotals(
    val calories: Int = 0,
    val proteinGrams: Int = 0,
    val carbsGrams: Int = 0,
    val fatGrams: Int = 0
)

/**
 * Structured response returned by Gemini / backend vision endpoint for a food photo.
 * All nutrition numbers are ESTIMATES and must be reviewed by the user before saving to Room.
 */
@Serializable
data class FoodScanResult(
    val isFood: Boolean = false,
    val dishTitle: String = "",
    val mealTypeSuggestion: String = "Lunch",
    val scaleReferenceUsed: String = "",
    val overallConfidence: String = "medium",
    val items: List<ScannedFoodItem> = emptyList(),
    val totals: ScannedTotals = ScannedTotals(),
    val hiddenFatNotes: String = "",
    val suggestedFollowUpChips: List<String> = emptyList(),
    val warning: String? = null
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isError: Boolean = false
)

/**
 * Minimal, privacy-safe nutrition context sent to Gemini when the user asks a question.
 * No email, account ID, or raw database dump is ever included.
 */
data class NutritionContextSnapshot(
    val consumedCalories: Int,
    val targetCalories: Int,
    val remainingCalories: Int,
    val proteinGrams: Int,
    val proteinTargetGrams: Int,
    val carbsGrams: Int,
    val carbsTargetGrams: Int,
    val fatGrams: Int,
    val fatTargetGrams: Int,
    val waterConsumedMl: Int,
    val waterTargetMl: Int
)
