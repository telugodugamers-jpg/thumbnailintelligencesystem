package com.example.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ThumbnailProject
import com.example.data.repository.ThumbnailRepository
import com.example.data.remote.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

class ThumbnailViewModel(private val repository: ThumbnailRepository) : ViewModel() {
    private val TAG = "ThumbnailViewModel"

    // --- Active Project Parameters ---
    val videoTitle = MutableStateFlow("My Day at the Beach with Monkeys")
    val selectedHook = MutableStateFlow("I TRIED THIS! 😱")
    val altHook = MutableStateFlow("This Changed Everything...")
    val activeStyle = MutableStateFlow("MRBEAST") // "MRBEAST", "GAMING", "TECH", "VLOG"
    val customOverlayText = MutableStateFlow("100% LIFE CHANGER")
    val textColor = MutableStateFlow("#FFFFCC00") // Default Beast Yellow
    val bgColor = MutableStateFlow("#FF1E1E24")
    val stickerType = MutableStateFlow("RED_ARROW") // "NONE", "RED_ARROW", "EXCLAMATION", "FIRE", "STAR", "SHOCKED_FACE"
    val textAlignment = MutableStateFlow("LEFT") // "LEFT", "CENTER", "RIGHT"
    val faceEmotion = MutableStateFlow("SHOCKED") // "SHOCKED", "EXCITED", "CONFUSED", "SMILING"

    // --- Loading States ---
    val isGeneratingHooks = MutableStateFlow(false)
    val isPredictingScore = MutableStateFlow(false)
    val isAnalyzingFace = MutableStateFlow(false)
    val isAbTesting = MutableStateFlow(false)
    val isGeneratingTrends = MutableStateFlow(false)

    // --- AI Generated Results ---
    val generatedHooks = MutableStateFlow<List<String>>(emptyList())
    val prediction = MutableStateFlow<PredictionResponse?>(null)
    val suggestions = MutableStateFlow<DesignSuggestionsResponse?>(null)
    val faceAnalysis = MutableStateFlow<EmotionAnalysisResponse?>(null)
    val abTestResult = MutableStateFlow<AbTestResponse?>(null)
    val categoryTrends = MutableStateFlow<CategoryTrendsResponse?>(null)

    // --- Voice Recognition State ---
    private val _isListeningWebSpeech = MutableStateFlow(false)
    val isListeningWebSpeech: StateFlow<Boolean> = _isListeningWebSpeech.asStateFlow()

    private val _voiceTranscript = MutableStateFlow("")
    val voiceTranscript: StateFlow<String> = _voiceTranscript.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null

    // --- Database History ---
    val savedProjects: StateFlow<List<ThumbnailProject>> = repository.allProjects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Run initial loading for default mockup or dynamic state
        generateAllSuggestions()
    }

    fun generateAllSuggestions() {
        generateHooks()
        predictCurrentScore()
        loadTrends("Gaming")
        getDesignSuggestions()
        triggerFaceAnalysis()
    }

    // --- API Interactions ---
    fun generateHooks() {
        viewModelScope.launch {
            isGeneratingHooks.value = true
            try {
                val hooks = repository.generateHooks(videoTitle.value)
                generatedHooks.value = hooks
                if (hooks.isNotEmpty() && !hooks.contains(selectedHook.value)) {
                    selectedHook.value = hooks.first()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error generating hooks: ${e.message}")
            } finally {
                isGeneratingHooks.value = false
            }
        }
    }

    fun predictCurrentScore() {
        viewModelScope.launch {
            isPredictingScore.value = true
            try {
                val result = repository.predictScore(
                    title = videoTitle.value,
                    hookText = selectedHook.value,
                    styleName = activeStyle.value
                )
                prediction.value = result
            } catch (e: Exception) {
                Log.e(TAG, "Error scoring thumbnail: ${e.message}")
            } finally {
                isPredictingScore.value = false
            }
        }
    }

    fun runAbTest() {
        viewModelScope.launch {
            isAbTesting.value = true
            try {
                val result = repository.abTest(
                    title = videoTitle.value,
                    hookText = selectedHook.value,
                    altHookText = altHook.value
                )
                abTestResult.value = result
            } catch (e: Exception) {
                Log.e(TAG, "Error in A/B test run: ${e.message}")
            } finally {
                isAbTesting.value = false
            }
        }
    }

    fun getDesignSuggestions() {
        viewModelScope.launch {
            try {
                val result = repository.getDesignSuggestions(
                    title = videoTitle.value,
                    styleName = activeStyle.value
                )
                suggestions.value = result
                // Auto adjust preset colors based on style suggestions
                if (result.colorPalette.isNotEmpty()) {
                    textColor.value = result.colorPalette.first()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading design suggestions: ${e.message}")
            }
        }
    }

    fun triggerFaceAnalysis() {
        viewModelScope.launch {
            isAnalyzingFace.value = true
            try {
                val result = repository.analyzeFaceEmotion(faceEmotion.value)
                faceAnalysis.value = result
                if (result.suggestedOverlaySticker.isNotEmpty() && result.suggestedOverlaySticker != "NONE") {
                    stickerType.value = result.suggestedOverlaySticker
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error in Face Emotion Analyzing: ${e.message}")
            } finally {
                isAnalyzingFace.value = false
            }
        }
    }

    fun loadTrends(category: String) {
        viewModelScope.launch {
            isGeneratingTrends.value = true
            try {
                val result = repository.getCategoryTrends(category)
                categoryTrends.value = result
            } catch (e: Exception) {
                Log.e(TAG, "Error listing trends: ${e.message}")
            } finally {
                isGeneratingTrends.value = false
            }
        }
    }

    // Apply specific Design Suggestion values in one tap
    fun applyDesignSuggestion(color: String, layout: String) {
        textColor.value = color
        textAlignment.value = if (layout.contains("Right", ignoreCase = true)) "RIGHT" else "LEFT"
        predictCurrentScore()
    }

    // Save project in Room
    fun persistActiveThumbnail() {
        viewModelScope.launch {
            val scoreVal = prediction.value?.score ?: 7
            val project = ThumbnailProject(
                title = videoTitle.value,
                styleName = activeStyle.value,
                selectedHook = selectedHook.value,
                overlayText = customOverlayText.value,
                bgColor = bgColor.value,
                textColor = textColor.value,
                stickerType = stickerType.value,
                textAlignment = textAlignment.value,
                faceEmotion = faceEmotion.value,
                ctrScore = scoreVal,
                suggestions = prediction.value?.keySuggestions?.joinToString(", ") ?: "No suggestions"
            )
            repository.saveProject(project)
            predictCurrentScore()
        }
    }

    fun deleteProject(project: ThumbnailProject) {
        viewModelScope.launch {
            repository.deleteProject(project)
        }
    }

    // Quick Apply style Preset values
    fun applyStylePreset(style: String) {
        activeStyle.value = style
        when (style.uppercase(Locale.ROOT)) {
            "MRBEAST" -> {
                bgColor.value = "#FFCC0000" // Red Base
                textColor.value = "#FFFFCC00" // Electric Beast Yellow
                stickerType.value = "RED_ARROW"
                textAlignment.value = "LEFT"
                faceEmotion.value = "SHOCKED"
                customOverlayText.value = "OOM OUT! 😨"
                selectedHook.value = "I TRIED THIS! 😱"
            }
            "GAMING" -> {
                bgColor.value = "#FF120136" // High Contrast Dark Purple
                textColor.value = "#FF00FF66" // Neon Game Green
                stickerType.value = "FIRE"
                textAlignment.value = "CENTER"
                faceEmotion.value = "EXCITED"
                customOverlayText.value = "NEW OP BUFF! 🚨"
                selectedHook.value = "This Changed Everything..."
            }
            "TECH" -> {
                bgColor.value = "#FF0A192F" // Tech Slate Blue
                textColor.value = "#FF00D2FF" // Futuristic Light Blue
                stickerType.value = "STAR"
                textAlignment.value = "RIGHT"
                faceEmotion.value = "CONFUSED"
                customOverlayText.value = "AVOID OR BUY? 💻"
                selectedHook.value = "DO NOT BUY! 🛑"
            }
            "VLOG" -> {
                bgColor.value = "#FFFFEECC" // Cozy Warm Sunset Yellow
                textColor.value = "#FFFF5E36" // Vlog Warm Terracotta
                stickerType.value = "EXCLAMATION"
                textAlignment.value = "LEFT"
                faceEmotion.value = "SMILING"
                customOverlayText.value = "BEST WEEK EVER"
                selectedHook.value = "100 Days... (Secret Revealed)"
            }
        }
        getDesignSuggestions()
        predictCurrentScore()
    }

    // Speech-to-Text Recognition API Handler for Voice input
    fun startListeningVoiceInput(context: Context) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _voiceTranscript.value = "Speech recognition is NOT available on this device"
            return
        }

        viewModelScope.launch {
            try {
                if (speechRecognizer == null) {
                    speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                        setRecognitionListener(object : RecognitionListener {
                            override fun onReadyForSpeech(params: Bundle?) {
                                _isListeningWebSpeech.value = true
                                _voiceTranscript.value = "Listening..."
                            }

                            override fun onBeginningOfSpeech() {}
                            override fun onRmsChanged(rmsdB: Float) {}
                            override fun onBufferReceived(buffer: ByteArray?) {}
                            override fun onEndOfSpeech() {
                                _isListeningWebSpeech.value = false
                            }

                            override fun onError(error: Int) {
                                val message = when (error) {
                                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                                    SpeechRecognizer.ERROR_CLIENT -> "Client-side support error"
                                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permissions required"
                                    SpeechRecognizer.ERROR_NETWORK -> "Network failure error"
                                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout error"
                                    SpeechRecognizer.ERROR_NO_MATCH -> "No speech matched"
                                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech service is busy"
                                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Speech timeout error"
                                    else -> "Speech error: $error"
                                }
                                _voiceTranscript.value = "Error: $message"
                                _isListeningWebSpeech.value = false
                            }

                            override fun onResults(results: Bundle?) {
                                val voiceMatches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                if (!voiceMatches.isNullOrEmpty()) {
                                    val transcript = voiceMatches[0]
                                    _voiceTranscript.value = transcript
                                    videoTitle.value = transcript
                                    generateHooks()
                                } else {
                                    _voiceTranscript.value = "Could not decode speech voice"
                                }
                                _isListeningWebSpeech.value = false
                            }

                            override fun onPartialResults(partialResults: Bundle?) {}
                            override fun onEvent(eventType: Int, params: Bundle?) {}
                        })
                    }
                }

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                }
                speechRecognizer?.startListening(intent)
            } catch (e: Exception) {
                _voiceTranscript.value = "Recognizer crash: ${e.message}"
                _isListeningWebSpeech.value = false
            }
        }
    }

    fun stopListeningVoiceInput() {
        speechRecognizer?.stopListening()
        _isListeningWebSpeech.value = false
    }

    override fun onCleared() {
        super.onCleared()
        speechRecognizer?.destroy()
        speechRecognizer = null
    }
}

// Factory Provider
class ThumbnailViewModelFactory(private val repository: ThumbnailRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ThumbnailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ThumbnailViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
