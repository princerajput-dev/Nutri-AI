package com.example.nutri.data.ai

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.SerializationException
import java.io.IOException

/**
 * Live Gemini implementation powered by **Firebase AI Logic** (Gemini Developer API).
 *
 * Security notes:
 * - Zero raw Gemini API key is stored in the APK or Git history.
 * - Authenticated via `app/google-services.json` (gitignored).
 * - Enable Firebase App Check before public release to protect quota.
 */
class FirebaseAiAssistantRepository(
    private val modelName: String = DEFAULT_MODEL
) : AssistantRepository {

    override val isLiveAiConfigured: Boolean = true

    private val aiClient by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI())
    }

    private val visionModel by lazy {
        aiClient.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(FoodScanPrompt.VISION_SYSTEM_PROMPT)
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                temperature = 0.2f
            }
        )
    }

    override suspend fun askQuestion(
        prompt: String,
        nutritionContext: NutritionContextSnapshot?
    ): AiResult<String> = try {
        val chatModel = aiClient.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(FoodScanPrompt.buildAskAiSystemPrompt(nutritionContext))
            },
            generationConfig = generationConfig {
                temperature = 0.5f
            }
        )
        val response = withTimeout(ASK_TIMEOUT_MS) {
            chatModel.generateContent(prompt.trim())
        }
        val text = response.text?.trim()
        if (text.isNullOrEmpty()) {
            AiResult.Error("Gemini returned an empty reply. Please try again.", isRetryable = true)
        } else {
            AiResult.Success(text)
        }
    } catch (_: TimeoutCancellationException) {
        AiResult.Error("Request timed out. Check your connection and retry.", isRetryable = true)
    } catch (e: CancellationException) {
        throw e
    } catch (_: IOException) {
        AiResult.Error("No internet connection. Local meal tracking still works offline.", isRetryable = true)
    } catch (e: Exception) {
        AiResult.Error(friendlyMessage(e), isRetryable = true)
    }

    override suspend fun scanFood(
        imageBytes: ByteArray,
        cookingStyle: CookingStyle,
        userNote: String?,
        fixResult: String?,
        previousResult: FoodScanResult?
    ): AiResult<FoodScanResult> = try {
        val previousJson = previousResult?.let(FoodScanSanitizer::encodeToJson)
        val userMessage = FoodScanPrompt.buildVisionUserMessage(
            cookingStyle = cookingStyle,
            userNote = userNote,
            fixResult = fixResult,
            previousJson = previousJson
        )
        val response = withTimeout(SCAN_TIMEOUT_MS) {
            visionModel.generateContent(
                content {
                    inlineData(imageBytes, "image/jpeg")
                    text(userMessage)
                }
            )
        }
        val rawText = response.text.orEmpty()
        if (rawText.isBlank()) {
            AiResult.Error("Gemini returned no scan data. Try a clearer photo.", isRetryable = true)
        } else {
            val sanitized = FoodScanSanitizer.parseAndSanitize(rawText)
            if (!sanitized.isFood) {
                AiResult.Error(
                    sanitized.warning ?: "No food detected in this photo.",
                    isRetryable = false
                )
            } else {
                AiResult.Success(sanitized)
            }
        }
    } catch (_: TimeoutCancellationException) {
        AiResult.Error("Food scan timed out. Try again on a faster connection.", isRetryable = true)
    } catch (e: CancellationException) {
        throw e
    } catch (_: SerializationException) {
        AiResult.Error("AI returned an unexpected format. Please retry the scan.", isRetryable = true)
    } catch (_: IOException) {
        AiResult.Error("No internet connection. Your manual meal log still works offline.", isRetryable = true)
    } catch (e: Exception) {
        AiResult.Error(friendlyMessage(e), isRetryable = true)
    }

    private fun friendlyMessage(error: Exception): String {
        val msg = error.message.orEmpty()
        return when {
            msg.contains("API", ignoreCase = true) && msg.contains("enabled", ignoreCase = true) ->
                "Enable Firebase AI Logic (Gemini Developer API) in Firebase Console and try again."
            msg.contains("quota", ignoreCase = true) || msg.contains("429") ->
                "AI quota limit reached. Wait a moment and retry."
            msg.contains("App Check", ignoreCase = true) ->
                "App Check rejected this request. Configure App Check debug token for dev builds."
            msg.isNotBlank() -> "AI error: $msg"
            else -> "Unable to reach Gemini right now. Please retry."
        }
    }

    companion object {
        const val DEFAULT_MODEL = "gemini-3.5-flash-lite"
        private const val ASK_TIMEOUT_MS = 30_000L
        private const val SCAN_TIMEOUT_MS = 45_000L
    }
}
