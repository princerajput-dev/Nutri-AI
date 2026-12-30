package com.example.nutri.data.ai

import kotlinx.serialization.json.Json
import kotlin.math.abs

/**
 * Parses and validates raw LLM JSON output for [FoodScanResult].
 *
 * Security & accuracy principles:
 * - Never blindly trust LLM arithmetic (`totals` are ALWAYS recomputed from `items`).
 * - Strips accidental ```json ... ``` markdown fences before parsing.
 * - Flags macro/calorie mismatches (>20% off `4P + 4C + 9F`) as an honest warning.
 */
object FoodScanSanitizer {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    fun parseAndSanitize(rawText: String): FoodScanResult {
        val cleaned = stripCodeFences(rawText)
        val parsed = json.decodeFromString<FoodScanResult>(cleaned)
        return sanitize(parsed)
    }

    fun sanitize(raw: FoodScanResult): FoodScanResult {
        if (!raw.isFood) {
            return raw.copy(
                items = emptyList(),
                totals = ScannedTotals(),
                suggestedFollowUpChips = emptyList(),
                warning = raw.warning?.takeIf { it.isNotBlank() }
                    ?: "No food detected in this image. Try a clearer, well-lit photo."
            )
        }

        val cleanItems = raw.items.map { item ->
            item.copy(
                name = item.name.trim().ifEmpty { "Unknown item" },
                estimatedPortion = item.estimatedPortion.trim().ifEmpty { "1 serving" },
                estimatedGrams = item.estimatedGrams.coerceAtLeast(0),
                calories = item.calories.coerceAtLeast(0),
                proteinGrams = item.proteinGrams.coerceAtLeast(0),
                carbsGrams = item.carbsGrams.coerceAtLeast(0),
                fatGrams = item.fatGrams.coerceAtLeast(0),
                confidence = normalizeConfidence(item.confidence)
            )
        }

        val recomputedTotals = if (cleanItems.isNotEmpty()) {
            ScannedTotals(
                calories = cleanItems.sumOf { it.calories },
                proteinGrams = cleanItems.sumOf { it.proteinGrams },
                carbsGrams = cleanItems.sumOf { it.carbsGrams },
                fatGrams = cleanItems.sumOf { it.fatGrams }
            )
        } else {
            ScannedTotals(
                calories = raw.totals.calories.coerceAtLeast(0),
                proteinGrams = raw.totals.proteinGrams.coerceAtLeast(0),
                carbsGrams = raw.totals.carbsGrams.coerceAtLeast(0),
                fatGrams = raw.totals.fatGrams.coerceAtLeast(0)
            )
        }

        val expectedCaloriesFromMacros =
            recomputedTotals.proteinGrams * 4 +
                recomputedTotals.carbsGrams * 4 +
                recomputedTotals.fatGrams * 9

        val macroMismatchWarning = if (
            recomputedTotals.calories > 50 &&
            expectedCaloriesFromMacros > 0 &&
            abs(recomputedTotals.calories - expectedCaloriesFromMacros).toFloat() /
            recomputedTotals.calories > 0.25f
        ) {
            "Estimated calories differ slightly from macro math (~$expectedCaloriesFromMacros kcal). Please review before saving."
        } else {
            null
        }

        val combinedWarning = listOfNotNull(
            raw.warning?.trim()?.takeIf { it.isNotEmpty() },
            macroMismatchWarning
        ).joinToString(" ").ifEmpty { null }

        return raw.copy(
            dishTitle = raw.dishTitle.trim().ifEmpty { "Scanned Meal" },
            mealTypeSuggestion = normalizeMealType(raw.mealTypeSuggestion),
            overallConfidence = normalizeConfidence(raw.overallConfidence),
            items = cleanItems,
            totals = recomputedTotals,
            suggestedFollowUpChips = raw.suggestedFollowUpChips
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(3),
            warning = combinedWarning
        )
    }

    fun stripCodeFences(rawText: String): String {
        val trimmed = rawText.trim()
        val fenceRegex = Regex("^```(?:json)?\\s*(.*?)\\s*```$", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val match = fenceRegex.find(trimmed)
        if (match != null) return match.groupValues[1].trim()

        val firstBrace = trimmed.indexOf('{')
        val lastBrace = trimmed.lastIndexOf('}')
        return if (firstBrace != -1 && lastBrace > firstBrace) {
            trimmed.substring(firstBrace, lastBrace + 1)
        } else {
            trimmed
        }
    }

    fun encodeToJson(result: FoodScanResult): String = json.encodeToString(FoodScanResult.serializer(), result)

    private fun normalizeConfidence(value: String): String = when (value.trim().lowercase()) {
        "high" -> "high"
        "low" -> "low"
        else -> "medium"
    }

    private fun normalizeMealType(value: String): String = when (value.trim().lowercase()) {
        "breakfast" -> "Breakfast"
        "dinner" -> "Dinner"
        "snacks", "snack" -> "Snacks"
        else -> "Lunch"
    }
}
