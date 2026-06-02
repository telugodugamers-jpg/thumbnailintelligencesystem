package com.example.data.remote

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null,
    val inlineData: InlineData? = null
)

@JsonClass(generateAdapter = true)
data class InlineData(
    val mimeType: String,
    val data: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val responseMimeType: String? = null,
    val temperature: Float? = null,
    val maxOutputTokens: Int? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content? = null
)

// Define specific response structures for our application so we can parse parsed results
@JsonClass(generateAdapter = true)
data class HookResponse(
    val hooks: List<String>
)

@JsonClass(generateAdapter = true)
data class PredictionResponse(
    val score: Int,
    val emotionImpactExplanation: String,
    val clarityExplanation: String,
    val curiosityExplanation: String,
    val keySuggestions: List<String>
)

@JsonClass(generateAdapter = true)
data class AbTestResponse(
    val variantA_Score: Int,
    val variantA_Feedback: String,
    val variantB_Score: Int,
    val variantB_Feedback: String,
    val recommendedVariant: String, // "Variant A" or "Variant B"
    val reasons: String
)

@JsonClass(generateAdapter = true)
data class DesignSuggestionsResponse(
    val colorPalette: List<String>,
    val fontStyle: String,
    val layoutType: String,
    val suggestions: List<String>
)

@JsonClass(generateAdapter = true)
data class EmotionAnalysisResponse(
    val expression: String,
    val confidence: Int,
    val advice: String,
    val suggestedZoom: String,
    val suggestedOverlaySticker: String
)

@JsonClass(generateAdapter = true)
data class CategoryTrendsResponse(
    val trends: List<String>,
    val styleIdea: String,
    val recommendedColors: List<String>
)
