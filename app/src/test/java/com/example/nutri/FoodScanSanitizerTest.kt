package com.example.nutri

import com.example.nutri.data.ai.FoodScanSanitizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodScanSanitizerTest {

    @Test
    fun stripsMarkdownFences_andRecomputesTotalsFromItems() {
        val raw = """
            ```json
            {
              "isFood": true,
              "dishTitle": "Dal Tadka & 2 Phulka",
              "mealTypeSuggestion": "Dinner",
              "scaleReferenceUsed": "150ml steel katori",
              "overallConfidence": "high",
              "items": [
                {"name": "Dal Tadka", "estimatedPortion": "1 katori", "estimatedGrams": 150, "calories": 180, "proteinGrams": 9, "carbsGrams": 22, "fatGrams": 6, "confidence": "medium"},
                {"name": "Phulka", "estimatedPortion": "2 medium", "estimatedGrams": 70, "calories": 200, "proteinGrams": 6, "carbsGrams": 38, "fatGrams": 2, "confidence": "high"}
              ],
              "totals": {"calories": 999, "proteinGrams": 0, "carbsGrams": 0, "fatGrams": 0},
              "hiddenFatNotes": "Light ghee sheen on phulka",
              "suggestedFollowUpChips": ["+1 tsp Ghee", "Oil tadka inside?", "Half bowl only", "Extra chip ignored"],
              "warning": null
            }
            ```
        """.trimIndent()

        val result = FoodScanSanitizer.parseAndSanitize(raw)

        assertTrue(result.isFood)
        assertEquals(380, result.totals.calories) // recomputed from 180 + 200, ignoring LLM's wrong 999!
        assertEquals(15, result.totals.proteinGrams)
        assertEquals(60, result.totals.carbsGrams)
        assertEquals(8, result.totals.fatGrams)
        assertEquals(3, result.suggestedFollowUpChips.size)
    }

    @Test
    fun nonFoodImage_returnsEmptyItemsAndWarning() {
        val raw = """{"isFood": false, "items": [{"name": "Chair", "calories": 500}], "totals": {"calories": 500}}"""
        val result = FoodScanSanitizer.parseAndSanitize(raw)

        assertFalse(result.isFood)
        assertTrue(result.items.isEmpty())
        assertEquals(0, result.totals.calories)
        assertNotNull(result.warning)
    }
}
