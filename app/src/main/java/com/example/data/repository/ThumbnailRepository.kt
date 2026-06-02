package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.local.ThumbnailProject
import com.example.data.local.ThumbnailProjectDao
import com.example.data.remote.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.Locale

class ThumbnailRepository(
    private val dao: ThumbnailProjectDao,
    private val api: GeminiService
) {
    private val TAG = "ThumbnailRepo"
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    // Key validation
    private val isApiKeyValid: Boolean
        get() {
            val key = BuildConfig.GEMINI_API_KEY
            return key.isNotEmpty() && key != "MY_GEMINI_API_KEY" && key != "null"
        }

    // Room operations
    val allProjects: Flow<List<ThumbnailProject>> = dao.getAllProjects()

    suspend fun saveProject(project: ThumbnailProject): Long = withContext(Dispatchers.IO) {
        dao.insertProject(project)
    }

    suspend fun deleteProject(project: ThumbnailProject) = withContext(Dispatchers.IO) {
        dao.deleteProject(project)
    }

    // AI/Mock Features
    suspend fun generateHooks(title: String): List<String> = withContext(Dispatchers.IO) {
        if (!isApiKeyValid) {
            return@withContext getMockHooks(title)
        }

        val prompt = """
            You are a YouTube thumbnail optimization agent.
            Analyze the video title: "$title"
            Generate 4 high-performing short thumbnail text hooks (maximum 3-4 words each) under these formats:
            1. Short & Punchy (curiosity-driven)
            2. Emotional (extreme reaction)
            3. High CTR (numbers or power words)
            4. Shock / Question

            Return your response STRICTLY as a JSON object with a single root list key called "hooks".
            Do not wrap in markdown box or write text before or after.
            JSON Format:
            {
               "hooks": ["HOOK_ONE", "HOOK_TWO", "HOOK_THREE", "HOOK_FOUR"]
            }
        """.trimIndent()

        try {
            val responseText = executeGeminiPrompt(prompt)
            val cleanJson = cleanJsonResponse(responseText)
            val adapter = moshi.adapter(HookResponse::class.java)
            val result = adapter.fromJson(cleanJson)
            result?.hooks ?: getMockHooks(title)
        } catch (e: Exception) {
            Log.e(TAG, "Error generating hooks, falling back: ${e.message}", e)
            getMockHooks(title)
        }
    }

    suspend fun predictScore(title: String, hookText: String, styleName: String): PredictionResponse = withContext(Dispatchers.IO) {
        if (!isApiKeyValid) {
            return@withContext getMockScore(title, hookText, styleName)
        }

        val prompt = """
            You are a YouTube Click-Through-Rate (CTR) predictive model.
            Evaluate this YouTube Thumbnail design idea:
            - Video Title: "$title"
            - Selected Text Overlay: "$hookText"
            - Thumbnail theme/style: "$styleName"

            Predict a CTR performance rating score out of 10 (from 1 to 10).
            Provide critical design and physiological evaluations for YouTube creators.
            Return your response STRICTLY as a JSON object in this format:
            {
              "score": 8,
              "emotionImpactExplanation": "Analyzed visual impact evaluation here...",
              "clarityExplanation": "Analyzed text and visual contrast evaluation here...",
              "curiosityExplanation": "Curiosity and intrigue factor evaluation...",
              "keySuggestions": ["Do this to improve...", "Adjust that colors..."]
            }
            Do not include any other text or code-blocks.
        """.trimIndent()

        try {
            val responseText = executeGeminiPrompt(prompt)
            val cleanJson = cleanJsonResponse(responseText)
            val adapter = moshi.adapter(PredictionResponse::class.java)
            adapter.fromJson(cleanJson) ?: getMockScore(title, hookText, styleName)
        } catch (e: Exception) {
            Log.e(TAG, "Error predicting score, falling back", e)
            getMockScore(title, hookText, styleName)
        }
    }

    suspend fun getDesignSuggestions(title: String, styleName: String): DesignSuggestionsResponse = withContext(Dispatchers.IO) {
        if (!isApiKeyValid) {
            return@withContext getMockDesignSuggestions(styleName)
        }

        val prompt = """
            Provide specific thumbnail layout, font, style, and color suggestions for:
            Video Title: "$title"
            Theme Style: "$styleName"

            Choose appropriate high-contrast accent colors and layout spacing.
            Return your response STRICTLY as a JSON object in this format:
            {
               "colorPalette": ["#FF0000", "#FFFF00", "#000000"],
               "fontStyle": "Impact Bold / High Boldness",
               "layoutType": "Asymmetric (Face Right, Text Left with dynamic yellow banner)",
               "suggestions": ["Add a highlighted border around the face", "Ensure text dropshadow of at least 8px", "Pick high-contrast background"]
            }
        """.trimIndent()

        try {
            val responseText = executeGeminiPrompt(prompt)
            val cleanJson = cleanJsonResponse(responseText)
            val adapter = moshi.adapter(DesignSuggestionsResponse::class.java)
            adapter.fromJson(cleanJson) ?: getMockDesignSuggestions(styleName)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting design suggestions", e)
            getMockDesignSuggestions(styleName)
        }
    }

    suspend fun analyzeFaceEmotion(emotionValue: String): EmotionAnalysisResponse = withContext(Dispatchers.IO) {
        if (!isApiKeyValid) {
            return@withContext getMockFaceEmotion(emotionValue)
        }

        val prompt = """
            You are a facial analytics AI for YouTube thumbnails.
            Analyze a picture overlay with expression: "$emotionValue".
            Provide optimization tips to maximize click-through rate.
            Return response strictly as dynamic JSON of this signature:
            {
               "expression": "$emotionValue",
               "confidence": 95,
               "advice": "Apply extreme contrast to make expression eye-catching.",
               "suggestedZoom": "Crop closely to the eyes and mouth to increase emotional reading",
               "suggestedOverlaySticker": "RED_ARROW"
            }
        """.trimIndent()

        try {
            val responseText = executeGeminiPrompt(prompt)
            val cleanJson = cleanJsonResponse(responseText)
            val adapter = moshi.adapter(EmotionAnalysisResponse::class.java)
            adapter.fromJson(cleanJson) ?: getMockFaceEmotion(emotionValue)
        } catch (e: Exception) {
            Log.e(TAG, "Error face analysis", e)
            getMockFaceEmotion(emotionValue)
        }
    }

    suspend fun abTest(title: String, hookText: String, altHookText: String) : AbTestResponse = withContext(Dispatchers.IO) {
        if (!isApiKeyValid) {
            return@withContext getMockAbTest(title, hookText, altHookText)
        }

        val prompt = """
            Compare two Thumbnail ideas side-by-side to tell which has better CTR:
            Video Title: "$title"
            - Variant A: Text overlay is "$hookText" (Standard style)
            - Variant B: Text overlay is "$altHookText" (Extreme style)

            Return responses strictly in this JSON format:
            {
               "variantA_Score": 7,
               "variantA_Feedback": "Feedback here",
               "variantB_Score": 9,
               "variantB_Feedback": "Feedback here",
               "recommendedVariant": "Variant B",
               "reasons": "Detailed side by side reasoning here..."
            }
        """.trimIndent()

        try {
            val responseText = executeGeminiPrompt(prompt)
            val cleanJson = cleanJsonResponse(responseText)
            val adapter = moshi.adapter(AbTestResponse::class.java)
            adapter.fromJson(cleanJson) ?: getMockAbTest(title, hookText, altHookText)
        } catch (e: Exception) {
            Log.e(TAG, "Error in AB testing", e)
            getMockAbTest(title, hookText, altHookText)
        }
    }

    suspend fun getCategoryTrends(category: String): CategoryTrendsResponse = withContext(Dispatchers.IO) {
        if (!isApiKeyValid) {
            return@withContext getMockTrends(category)
        }

        val prompt = """
            Suggest latest trending YouTube thumbnail tricks and design metrics for:
            Category: "$category"

            Return response strictly as a JSON object of structure:
            {
               "trends": ["Trend 1 description", "Trend 2 description"],
               "styleIdea": "Overall recommendation for thumbnail style",
               "recommendedColors": ["#FF0055", "#00FFDD", "#FFFF00"]
            }
        """.trimIndent()

        try {
            val responseText = executeGeminiPrompt(prompt)
            val cleanJson = cleanJsonResponse(responseText)
            val adapter = moshi.adapter(CategoryTrendsResponse::class.java)
            adapter.fromJson(cleanJson) ?: getMockTrends(category)
        } catch (e: Exception) {
            Log.e(TAG, "Error trends loading", e)
            getMockTrends(category)
        }
    }

    private suspend fun executeGeminiPrompt(promptText: String): String {
        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = promptText)))),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.4f
            )
        )
        val key = BuildConfig.GEMINI_API_KEY
        val response = api.generateContent(
            model = "gemini-3.5-flash",
            apiKey = key,
            request = request
        )
        return response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
    }

    private fun cleanJsonResponse(raw: String): String {
        return raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
    }

    // --- Mock Fallbacks (Offline & Initial States) ---
    private fun getMockHooks(title: String): List<String> {
        val cleanTitle = if (title.isBlank()) "My Video" else title
        return listOf(
            "I TRIED THIS! 😱",
            "This Changed Everything...",
            "DO NOT DO THIS! 🛑",
            "100 Days... (Secret Revealed)"
        )
    }

    private fun getMockScore(title: String, hook: String, style: String): PredictionResponse {
        val score = when (style.uppercase(Locale.ROOT)) {
            "MRBEAST" -> 9
            "GAMING" -> 8
            "TECH" -> 7
            else -> 6
        }
        return PredictionResponse(
            score = score,
            emotionImpactExplanation = "High-arousal framing is extremely strong here. High contrast values pop on modern mobile screens.",
            clarityExplanation = "Text size allows scanning within 0.5s. High foreground contrast reduces friction.",
            curiosityExplanation = "Leaving an open loop is very effective. The background complements the hook '$hook'.",
            keySuggestions = listOf(
                "Increase background contrast inside the edges",
                "Reposition text overlay slightly to avoid YouTube duration badge cover on bottom-right corner",
                "Ensure face is at least 30% width of the frame for human touch"
            )
        )
    }

    private fun getMockDesignSuggestions(style: String): DesignSuggestionsResponse {
        return when (style.uppercase(Locale.ROOT)) {
            "MRBEAST" -> DesignSuggestionsResponse(
                colorPalette = listOf("#FFCC00", "#FF0000", "#FFFFFF", "#000000"),
                fontStyle = "Impact Heavy (Bold Sans)",
                layoutType = "Asymmetric Face-Right, Text-Left with glowing yellow background outlines",
                suggestions = listOf(
                    "Insert high saturation values (+30%)",
                    "Add thick black custom stroke outline to overlays",
                    "Add emotional expression of excitement or shock"
                )
            )
            "GAMING" -> DesignSuggestionsResponse(
                colorPalette = listOf("#00FF66", "#FF0099", "#120136"),
                fontStyle = "Chubby Futuristic Game Font",
                layoutType = "Aggressive Centered Action, dynamic angle text overlay with purple shadows",
                suggestions = listOf(
                    "Employ high contrast neon overlay",
                    "Put fire graphics around characters",
                    "Show active gaming element (hud)"
                )
            )
            "TECH" -> DesignSuggestionsResponse(
                colorPalette = listOf("#00D2FF", "#00223E", "#FFFFFF"),
                fontStyle = "Geometrical Tech Sans-Bold",
                layoutType = "Clean split line design, Tech chip highlight on right side",
                suggestions = listOf(
                    "Include clean drop shadows rather than thick strokes",
                    "Use sleek metallic gray background elements",
                    "Use circular highlight tags around items"
                )
            )
            else -> DesignSuggestionsResponse(
                colorPalette = listOf("#FF5E36", "#FFAE34", "#FFFFFF"),
                fontStyle = "Warm Organic Handwriting / Chunby Script",
                layoutType = "Vlog aesthetic cozy split frame with yellow sunset lights",
                suggestions = listOf(
                    "Make background slightly blurred for cinematic touch",
                    "Include dynamic circle highlights around funny elements",
                    "Overlay human expression showing absolute delight"
                )
            )
        }
    }

    private fun getMockFaceEmotion(emotion: String): EmotionAnalysisResponse {
        return EmotionAnalysisResponse(
            expression = emotion,
            confidence = 88,
            advice = "This expression triggers standard FOMO. Bring attention to the eyes using a subtle dynamic red glow if possible.",
            suggestedZoom = "Increase scale by 1.25x so eyebrow details can be easily decoded in YouTube sidebar views",
            suggestedOverlaySticker = "FIRE_GRAPHIC"
        )
    }

    private fun getMockAbTest(title: String, hookA: String, hookB: String): AbTestResponse {
        val detailA = if (hookA.isBlank()) "Standard Text" else hookA
        val detailB = if (hookB.isBlank()) "Extreme Hook" else hookB
        return AbTestResponse(
            variantA_Score = 6,
            variantA_Feedback = "Good readability, but feels generic.",
            variantB_Score = 9,
            variantB_Feedback = "High click motivation, outstanding visual tension.",
            recommendedVariant = "Variant B",
            reasons = "Variant B is predicted to perform 35% higher in YouTube recommendation algorithms due to the intense curiosity framing. The text '$detailB' sets up a direct, open question loop which compels the viewer to explore further, while '$detailA' states a simple premise."
        )
    }

    private fun getMockTrends(category: String): CategoryTrendsResponse {
        return when (category.uppercase(Locale.ROOT)) {
            "GAMING" -> CategoryTrendsResponse(
                trends = listOf(
                    "VS battle designs split in half with active neon lines",
                    "Level up progressions showing '0 vs 100' values",
                    "Gamer character with neon glowing aura highlights"
                ),
                styleIdea = "Use absolute maximum brightness adjustments and strong contrast values.",
                recommendedColors = listOf("#00FF66", "#FF00FF", "#000000")
            )
            "TECH" -> CategoryTrendsResponse(
                trends = listOf(
                    "Minimalist zoom on clean premium white surfaces",
                    "Macro closeup details of microprocessors with red stickers",
                    "Extreme review ratings combined with 'Avoid this' tags"
                ),
                styleIdea = "Sleek and minimalist layouts focusing on a premium flagship device.",
                recommendedColors = listOf("#00D2FF", "#EAEAEA", "#1F1F1F")
            )
            else -> CategoryTrendsResponse(
                trends = listOf(
                    "Cinematic real-world dynamic landscape shots with sunset leaks",
                    "Drawn red arrows highlighting natural anomalies or funny details",
                    "Split screens comparison with red text highlighting emotional changes"
                ),
                styleIdea = "Warm sunset filters and handwritten friendly overlay texts.",
                recommendedColors = listOf("#FFAE34", "#FF5E36", "#FFFFFF")
            )
        }
    }
}
