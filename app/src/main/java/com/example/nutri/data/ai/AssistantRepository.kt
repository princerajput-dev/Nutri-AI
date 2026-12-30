package com.example.nutri.data.ai

/**
 * Contract for Nutri AI's two core intelligence flows:
 * 1. [askQuestion]: Text Q&A grounded in today's user-authorized Room summary.
 * 2. [scanFood]: Multimodal meal photo + note + optional `fixResult` correction.
 *
 * Swapping in live Firebase AI Logic (Gemini) requires ONLY replacing the implementation
 * registered in `AppContainer` once `app/google-services.json` is added—zero UI changes.
 */
interface AssistantRepository {

    val isLiveAiConfigured: Boolean

    suspend fun askQuestion(
        prompt: String,
        nutritionContext: NutritionContextSnapshot?
    ): AiResult<String>

    suspend fun scanFood(
        imageBytes: ByteArray,
        cookingStyle: CookingStyle,
        userNote: String?,
        fixResult: String? = null,
        previousResult: FoodScanResult? = null
    ): AiResult<FoodScanResult>
}

/**
 * Safe placeholder active until `app/google-services.json` is added and Firebase AI Logic
 * (Gemini) is enabled in the Firebase Console.
 *
 * Never fabricates fake AI nutrition numbers—always tells the user plainly what is missing.
 */
class UnconfiguredAssistantRepository : AssistantRepository {

    override val isLiveAiConfigured: Boolean = false

    override suspend fun askQuestion(
        prompt: String,
        nutritionContext: NutritionContextSnapshot?
    ): AiResult<String> = AiResult.Error(
        message = "Live Gemini AI is not connected yet. Add app/google-services.json and enable Firebase AI Logic in Firebase Console to activate Ask AI.",
        isRetryable = false
    )

    override suspend fun scanFood(
        imageBytes: ByteArray,
        cookingStyle: CookingStyle,
        userNote: String?,
        fixResult: String?,
        previousResult: FoodScanResult?
    ): AiResult<FoodScanResult> = AiResult.Error(
        message = "Live Gemini Vision is not connected yet (${imageBytes.size / 1024} KB photo compressed & ready!). Add app/google-services.json to enable real food scanning.",
        isRetryable = false
    )
}
