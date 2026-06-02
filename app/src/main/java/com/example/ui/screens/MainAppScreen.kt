package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.data.local.ThumbnailProject
import com.example.data.remote.*
import com.example.ui.components.ThumbnailCanvas
import com.example.ui.viewmodel.ThumbnailViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Simple Screen Enum
enum class AppScreen(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    CREATE("Studio", Icons.Default.Create),
    ANALYTICS("Analytics", Icons.Default.Analytics),
    AB_TEST("A/B Duel", Icons.Default.Compare),
    TRENDS("Trends", Icons.Default.TrendingUp),
    HISTORY("History", Icons.Default.History)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: ThumbnailViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(AppScreen.CREATE) }

    // Collect all States
    val videoTitle by viewModel.videoTitle.collectAsStateWithLifecycle()
    val selectedHook by viewModel.selectedHook.collectAsStateWithLifecycle()
    val altHook by viewModel.altHook.collectAsStateWithLifecycle()
    val activeStyle by viewModel.activeStyle.collectAsStateWithLifecycle()
    val customOverlayText by viewModel.customOverlayText.collectAsStateWithLifecycle()
    val textColorHex by viewModel.textColor.collectAsStateWithLifecycle()
    val bgColorHex by viewModel.bgColor.collectAsStateWithLifecycle()
    val stickerType by viewModel.stickerType.collectAsStateWithLifecycle()
    val textAlignment by viewModel.textAlignment.collectAsStateWithLifecycle()
    val faceEmotion by viewModel.faceEmotion.collectAsStateWithLifecycle()

    // Loading indicators
    val isGeneratingHooks by viewModel.isGeneratingHooks.collectAsStateWithLifecycle()
    val isPredictingScore by viewModel.isPredictingScore.collectAsStateWithLifecycle()
    val isAnalyzingFace by viewModel.isAnalyzingFace.collectAsStateWithLifecycle()
    val isAbTesting by viewModel.isAbTesting.collectAsStateWithLifecycle()
    val isGeneratingTrends by viewModel.isGeneratingTrends.collectAsStateWithLifecycle()

    // AI Outputs
    val generatedHooks by viewModel.generatedHooks.collectAsStateWithLifecycle()
    val predictionResponse by viewModel.prediction.collectAsStateWithLifecycle()
    val designSuggestions by viewModel.suggestions.collectAsStateWithLifecycle()
    val faceAnalysisResponse by viewModel.faceAnalysis.collectAsStateWithLifecycle()
    val abTestResultResponse by viewModel.abTestResult.collectAsStateWithLifecycle()
    val categoryTrendsResponse by viewModel.categoryTrends.collectAsStateWithLifecycle()

    // Voice
    val isListeningVoice by viewModel.isListeningWebSpeech.collectAsStateWithLifecycle()
    val voiceTranscript by viewModel.voiceTranscript.collectAsStateWithLifecycle()

    // History
    val historyItems by viewModel.savedProjects.collectAsStateWithLifecycle()

    // API check info
    val isApiActive = remember {
        val key = BuildConfig.GEMINI_API_KEY
        key.isNotEmpty() && key != "MY_GEMINI_API_KEY" && key != "null"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "AI Thumbnail Intel",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        if (isApiActive) Color(0xFF4CAF50) else Color(0xFFFF9800),
                                        CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isApiActive) "Gemini AI Active" else "Local Smart Simulation Mode",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.generateAllSuggestions() },
                        modifier = Modifier.testTag("refresh_action_button")
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Sync details")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                AppScreen.values().forEach { screen ->
                    NavigationBarItem(
                        selected = currentTab == screen,
                        onClick = { currentTab = screen },
                        label = { Text(screen.title, fontSize = 10.sp) },
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.title
                            )
                        },
                        modifier = Modifier.testTag("bottom_nav_${screen.name.lowercase(Locale.ROOT)}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Live Preview Canvas always visible on Create/Analytics dashboards to preserve feedback context
            if (currentTab == AppScreen.CREATE || currentTab == AppScreen.ANALYTICS) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                        .padding(16.dp)
                ) {
                    ThumbnailCanvas(
                        title = videoTitle,
                        hookText = selectedHook,
                        styleName = activeStyle,
                        customOverlayText = customOverlayText,
                        bgColorHex = bgColorHex,
                        textColorHex = textColorHex,
                        stickerType = stickerType,
                        textAlignment = textAlignment,
                        faceEmotion = faceEmotion
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Quick Presets Badges
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("MRBEAST", "GAMING", "TECH", "VLOG").forEach { preset ->
                                val active = activeStyle == preset
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable { viewModel.applyStylePreset(preset) }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = preset,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Save CTA
                        Button(
                            onClick = {
                                viewModel.persistActiveThumbnail()
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            modifier = Modifier.height(30.dp).testTag("save_project_button")
                        ) {
                            Icon(imageVector = Icons.Default.Save, contentDescription = "Save project", modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save UI", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }

            // Cross-Section Content
            Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                when (currentTab) {
                    AppScreen.CREATE -> CreateDashboardSection(viewModel)
                    AppScreen.ANALYTICS -> AnalyticsSection(viewModel, predictionResponse, designSuggestions)
                    AppScreen.AB_TEST -> AbTestingSection(viewModel, videoTitle, selectedHook, altHook, isAbTesting, abTestResultResponse)
                    AppScreen.TRENDS -> TrendsSection(viewModel, categoryTrendsResponse, isGeneratingTrends, faceEmotion, isAnalyzingFace, faceAnalysisResponse)
                    AppScreen.HISTORY -> HistorySection(viewModel, historyItems)
                }
            }
        }
    }
}

@Composable
fun CreateDashboardSection(viewModel: ThumbnailViewModel) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val videoTitle by viewModel.videoTitle.collectAsStateWithLifecycle()
    val customText by viewModel.customOverlayText.collectAsStateWithLifecycle()
    val selectedHook by viewModel.selectedHook.collectAsStateWithLifecycle()
    val textAlignment by viewModel.textAlignment.collectAsStateWithLifecycle()
    val stickerType by viewModel.stickerType.collectAsStateWithLifecycle()
    val faceEmotion by viewModel.faceEmotion.collectAsStateWithLifecycle()

    val generatedHooks by viewModel.generatedHooks.collectAsStateWithLifecycle()
    val isGeneratingHooks by viewModel.isGeneratingHooks.collectAsStateWithLifecycle()

    val isListeningVoice by viewModel.isListeningWebSpeech.collectAsStateWithLifecycle()
    val voiceTranscript by viewModel.voiceTranscript.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Voice speech inputs
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Voice Title Generator", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (isListeningVoice) "LISTENING... Speak now!" else voiceTranscript.ifBlank { "Tap Mic, speak raw video ideas & prompts" },
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isListeningVoice) Color.Red else MaterialTheme.colorScheme.primary)
                            .clickable {
                                if (isListeningVoice) {
                                    viewModel.stopListeningVoiceInput()
                                } else {
                                    viewModel.startListeningVoiceInput(context)
                                }
                            }
                            .testTag("voice_mic_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isListeningVoice) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = "Voice Input Toggle",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Title Input Card
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Step 1: Write Video Title & Hooks",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = videoTitle,
                        onValueChange = {
                            viewModel.videoTitle.value = it
                        },
                        label = { Text("Core YouTube Title") },
                        modifier = Modifier.fillMaxWidth().testTag("title_text_field"),
                        maxLines = 2,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            keyboardController?.hide()
                            viewModel.generateHooks()
                        })
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            keyboardController?.hide()
                            viewModel.generateHooks()
                        },
                        modifier = Modifier.fillMaxWidth().testTag("generate_hooks_button")
                    ) {
                        if (isGeneratingHooks) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Stars")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate Hooks with Gemini")
                        }
                    }
                }
            }
        }

        // Recommended CTR Hooks
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Step 2: Select Click CTR Hook Text",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    if (generatedHooks.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No hooks loaded. Write a title & click 'Generate'", fontSize = 12.sp, color = Color.Gray)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            generatedHooks.forEach { hook ->
                                val active = selectedHook == hook
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                        .border(1.dp, if (active) MaterialTheme.colorScheme.secondary else Color.Transparent, RoundedCornerShape(8.dp))
                                        .clickable {
                                            viewModel.selectedHook.value = hook
                                            viewModel.predictCurrentScore()
                                        }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (active) Icons.Default.CheckCircle else Icons.Default.Circle,
                                        contentDescription = "Radio selector",
                                        tint = if (active) MaterialTheme.colorScheme.primary else Color.Gray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = hook,
                                        fontSize = 13.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Display Custom Canvas Layer Settings
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Step 3: Canvas Layout Overlays",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Text custom banner entry
                    OutlinedTextField(
                        value = customText,
                        onValueChange = { viewModel.customOverlayText.value = it },
                        label = { Text("Alternative Custom Overlay Banner") },
                        modifier = Modifier.fillMaxWidth().testTag("custom_overlay_text_field"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Settings: Sticker configuration
                    Text("Select Sticker/Overlay Badge", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("NONE", "RED_ARROW", "EXCLAMATION", "FIRE", "STAR").forEach { choice ->
                            val active = stickerType == choice
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { viewModel.stickerType.value = choice }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (choice) {
                                        "NONE" -> "Clear"
                                        "RED_ARROW" -> "Arrow"
                                        "EXCLAMATION" -> "OMG"
                                        "FIRE" -> "Fire"
                                        "STAR" -> "Star"
                                        else -> choice
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Alignment selectors
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Text Align", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("LEFT", "CENTER", "RIGHT").forEach { align ->
                                val active = textAlignment == align
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { viewModel.textAlignment.value = align }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = align,
                                        fontSize = 10.sp,
                                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsSection(
    viewModel: ThumbnailViewModel,
    prediction: PredictionResponse?,
    suggestions: DesignSuggestionsResponse?
) {
    val isPredictingScore by viewModel.isPredictingScore.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Quick score predict trigger
        item {
            Button(
                onClick = { viewModel.predictCurrentScore() },
                modifier = Modifier.fillMaxWidth().testTag("predict_score_button_analytics")
            ) {
                if (isPredictingScore) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Icon(imageVector = Icons.Default.Analytics, contentDescription = "Query analytics")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Re-Analyze CTR Click Metrics")
                }
            }
        }

        // CTR Rating Scorecard
        item {
            Card(
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Predicted CTR Scorecard",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF4CAF50), Color(0xFF8BC34A))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${prediction?.score ?: 7}",
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = "out of 10",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if ((prediction?.score ?: 7) >= 8) "PREMIUM PERFORMANCE PROBABILITY" else "AVERAGE READABILITY PROBABILITY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if ((prediction?.score ?: 7) >= 8) Color(0xFF4CAF50) else Color(0xFFFF9800)
                    )
                }
            }
        }

        // CTR Dimension Expanations
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Click Performance Metrics (AI Guided)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))

                    AnalyticDetailItem(
                        icon = Icons.Default.Favorite,
                        title = "Emotion Impact",
                        description = prediction?.emotionImpactExplanation ?: "Human expressions trigger dynamic neural attraction in YouTube sidebars. Increase face sizes to enhance emotional readability."
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    AnalyticDetailItem(
                        icon = Icons.Default.Visibility,
                        title = "Visual Clarity",
                        description = prediction?.clarityExplanation ?: "Correct fonts and background gradients drop processing drag to under 0.2s. Current pairing is optimized."
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    AnalyticDetailItem(
                        icon = Icons.Default.HelpCenter,
                        title = "Curiosity Intrigue",
                        description = prediction?.curiosityExplanation ?: "The hook overlays set up a distinct open question or information gap. Recommended."
                    )
                }
            }
        }

        // Suggesstion engine details
        item {
            Card(
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Design Suggestion Engine", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("FONT FAMILY", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(suggestions?.fontStyle ?: "Impact Heavy Bold", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("LAYOUT TYPE", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(suggestions?.layoutType ?: "Asymmetric Left Banner", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("RECOMMENDED COLORS", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val palette = suggestions?.colorPalette ?: listOf("#FFFF00", "#FF0000", "#FFFFFF")
                        palette.forEach { color ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { viewModel.applyDesignSuggestion(color, suggestions?.layoutType ?: "") }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(runCatching { Color(android.graphics.Color.parseColor(color)) }.getOrDefault(Color.Gray))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(color, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("AI OPTIMIZATIONS TIPS:", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.height(4.dp))
                    val listItems = suggestions?.suggestions ?: listOf(
                        "Add a glowing yellow outline or stroke border around high contrast faces",
                        "Leverage tilted graphics texts rotation for a natural playful touch"
                    )
                    listItems.forEach { tip ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Text("💡", fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tip, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticDetailItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(2.dp))
            Text(description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AbTestingSection(
    viewModel: ThumbnailViewModel,
    videoTitle: String,
    selectedHook: String,
    altHook: String,
    isAbTesting: Boolean,
    result: AbTestResponse?
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "A/B Testing Simulator Dual",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Compare standard presentation vs emotional variations", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }

        // Variances Customizer inputs
        item {
            Card {
                Column(modifier = Modifier.padding(12.dp)) {
                    OutlinedTextField(
                        value = selectedHook,
                        onValueChange = { viewModel.selectedHook.value = it },
                        label = { Text("Variant A Hook Text") },
                        modifier = Modifier.fillMaxWidth().testTag("ab_variant_a_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = altHook,
                        onValueChange = { viewModel.altHook.value = it },
                        label = { Text("Variant B Alternative Hook Text") },
                        modifier = Modifier.fillMaxWidth().testTag("ab_variant_b_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.runAbTest() },
                        modifier = Modifier.fillMaxWidth().testTag("ab_duel_run_button")
                    ) {
                        if (isAbTesting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(imageVector = Icons.Default.Compare, contentDescription = "Run duel")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Run Click Prediction Battle")
                        }
                    }
                }
            }
        }

        // Side by Side Visuals
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Variant A
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Red)
                            .border(
                                2.dp,
                                if (result?.recommendedVariant == "Variant A") Color.Green else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Variant A", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (selectedHook.isNotBlank()) selectedHook else "No text",
                                color = Color.White,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Score: ${result?.variantA_Score ?: 7}/10",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Variant B
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Blue)
                            .border(
                                2.dp,
                                if (result?.recommendedVariant == "Variant B" || result == null) Color.Green else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Variant B", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (altHook.isNotBlank()) altHook else "No text",
                                color = Color.White,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Score: ${result?.variantB_Score ?: 9}/10",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Challenger Recommendations
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF4CAF50))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "🏆 STUNNING WINNER",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = result?.recommendedVariant ?: "Variant B (Alt Text)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Winner Reasoning (AI Analysis):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = result?.reasons ?: "Variant B performs higher because it leaves a strong curiosity loop. It uses active power phrases like 'Changed Everything' to drive urgent viewer curiosity, forcing recommendations engines inside YouTube algorithms to lift CTR estimations by 20% to 35%.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun TrendsSection(
    viewModel: ThumbnailViewModel,
    trends: CategoryTrendsResponse?,
    isGeneratingTrends: Boolean,
    faceEmotion: String,
    isAnalyzingFace: Boolean,
    faceAnalysisResponse: EmotionAnalysisResponse?
) {
    var selectedCategory by remember { mutableStateOf("Gaming") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Human Face Expression Analyzer
        item {
            Card(shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Face Expression Analyzer", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Pick mock camera uploaded face expression to optimize", fontSize = 11.sp, color = Color.Gray)

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("SHOCKED", "EXCITED", "CONFUSED", "SMILING").forEach { emotion ->
                            val active = faceEmotion == emotion
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable {
                                        viewModel.faceEmotion.value = emotion
                                        viewModel.triggerFaceAnalysis()
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = emotion,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.triggerFaceAnalysis() },
                        modifier = Modifier.fillMaxWidth().testTag("face_analyze_btn")
                    ) {
                        if (isAnalyzingFace) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(imageVector = Icons.Default.Face, contentDescription = "Query face")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyze Facial Click Value")
                        }
                    }

                    // Face Analyzer Outputs
                    AnimatedVisibility(visible = faceAnalysisResponse != null) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(8.dp))

                            Row {
                                Text("Confidence:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${faceAnalysisResponse?.confidence ?: 85}% Accurate", fontSize = 11.sp, color = Color.Green, fontWeight = FontWeight.Black)
                            }
                            Spacer(modifier = Modifier.height(4.dp))

                            Text("ZOOM TIPS AND ADVANCES:", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                            Text(
                                faceAnalysisResponse?.suggestedZoom ?: "Zoom closely by 1.5x on the head elements. Frame face so both eye sockets are fully highlighted and aligned in the right one-third grid line.",
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Text("PHYSIOLOGICAL CTR FEEDBACK:", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                            Text(
                                faceAnalysisResponse?.advice ?: "This high-arousal facial expression triggers extreme primitive brain triggers of surprise. Brighten shadows in De-Noise filters by +12% to make pupils shine.",
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Trends category selectors
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "YouTube Category Design Trends",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Gaming", "Tech", "Vlogs / Travel").forEach { category ->
                            val active = selectedCategory == category
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable {
                                        selectedCategory = category
                                        viewModel.loadTrends(category)
                                    }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = category,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isGeneratingTrends) {
                        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                    } else {
                        Column {
                            Text("MACRO TREND METRICS:", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.height(4.dp))
                            val trendList = trends?.trends ?: listOf(
                                "Extreme VS battles with splitting glowing bright neon grids",
                                "Progression highlights showing 'Before vs After' with arrows"
                            )
                            trendList.forEach { trend ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text("⚡", fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(trend, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text("CATEGORY THEME IDEA:", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Black)
                            Text(
                                trends?.styleIdea ?: "Employ full contrast saturations and add thick yellow drop shadow strokes to title texts.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistorySection(viewModel: ThumbnailViewModel, items: List<ThumbnailProject>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("history_list_column"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (items.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Your Saved Creations will show up here.\nDesign a layout and click 'Save UI'!",
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            items(items) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("saved_item_${item.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Style Preset: ${item.styleName} | Alignment: ${item.textAlignment}",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }

                            // Score Indicator
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF4CAF50))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "CTR ${item.ctrScore}/10",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Minimap-like values
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(android.graphics.Color.parseColor(item.bgColor)))
                                .padding(6.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = if (item.overlayText.isNotBlank()) item.overlayText else item.selectedHook,
                                color = Color(android.graphics.Color.parseColor(item.textColor)),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val timeStr = remember(item.createdAt) {
                                val sdf = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                                sdf.format(Date(item.createdAt))
                            }
                            Text(timeStr, fontSize = 10.sp, color = Color.Gray)

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Apply Button
                                Button(
                                    onClick = {
                                        viewModel.videoTitle.value = item.title
                                        viewModel.selectedHook.value = item.selectedHook
                                        viewModel.customOverlayText.value = item.overlayText
                                        viewModel.activeStyle.value = item.styleName
                                        viewModel.textColor.value = item.textColor
                                        viewModel.bgColor.value = item.bgColor
                                        viewModel.stickerType.value = item.stickerType
                                        viewModel.textAlignment.value = item.textAlignment
                                        viewModel.faceEmotion.value = item.faceEmotion
                                        viewModel.predictCurrentScore()
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text("Load Layout", fontSize = 10.sp)
                                }

                                // Delete
                                IconButton(
                                    onClick = { viewModel.deleteProject(item) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete from memory",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
