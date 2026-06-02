package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun ThumbnailCanvas(
    title: String,
    hookText: String,
    styleName: String,
    customOverlayText: String,
    bgColorHex: String,
    textColorHex: String,
    stickerType: String,
    textAlignment: String,
    faceEmotion: String,
    modifier: Modifier = Modifier
) {
    // Parse Colors safely
    val parsedBgColor = runCatching { Color(android.graphics.Color.parseColor(bgColorHex)) }.getOrDefault(Color(0xFF1E1E24))
    val parsedTextColor = runCatching { Color(android.graphics.Color.parseColor(textColorHex)) }.getOrDefault(Color(0xFFFFFF00))

    // Define secondary colors based on style presets for dynamic gradients
    val gradientColors = when (styleName.uppercase(Locale.ROOT)) {
        "MRBEAST" -> listOf(parsedBgColor, Color(0xFFE50914), Color(0xFF000000))
        "GAMING" -> listOf(parsedBgColor, Color(0xFF7B2CBF), Color(0xFF120136))
        "TECH" -> listOf(parsedBgColor, Color(0xFF0F172A), Color(0xFF1E293B))
        "VLOG" -> listOf(parsedBgColor, Color(0xFFFF9F1C), Color(0xFFFFECCC))
        else -> listOf(parsedBgColor, Color(0xFF1F1F1F))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16 / 9f)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(gradientColors))
            .border(3.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .testTag("thumbnail_design_canvas")
    ) {
        // --- 1. Background Grid / Tech Accent Lines ---
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            // Glow aura circles on the right side where face resides
            drawCircle(
                color = parsedTextColor.copy(alpha = 0.15f),
                radius = canvasWidth * 0.35f,
                center = Offset(canvasWidth * 0.85f, canvasHeight * 0.5f)
            )

            // Dynamic grid lines for Gaming/Tech styles
            if (styleName.uppercase(Locale.ROOT) == "GAMING" || styleName.uppercase(Locale.ROOT) == "TECH") {
                val lineCount = 10
                for (i in 0..lineCount) {
                    val x = (canvasWidth / lineCount) * i
                    drawLine(
                        color = Color.White.copy(alpha = 0.05f),
                        start = Offset(x, 0f),
                        end = Offset(x, canvasHeight),
                        strokeWidth = 2f
                    )
                }
            }
        }

        // --- 2. Render Face Character Overlay on the Right ---
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.5f)
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp, top = 16.dp, bottom = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            // Radiant glow ring behind the emotion face
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(parsedTextColor.copy(alpha = 0.5f), Color.Transparent),
                                center = center,
                                radius = size.minDimension / 1.5f
                            )
                        )
                    }
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Large styled emoji representation of Face Emotion
                val (emoji, emotionText) = when (faceEmotion.uppercase(Locale.ROOT)) {
                    "SHOCKED" -> "😱" to "SO SHOCKED!"
                    "EXCITED" -> "🤑" to "JACKPOT!"
                    "CONFUSED" -> "🤨" to "HUH?!"
                    "SMILING" -> "😎" to "PRO LEVEL!"
                    else -> "😐" to "NORMAL"
                }

                Text(
                    text = emoji,
                    fontSize = 72.sp,
                    modifier = Modifier.graphicsLayer {
                        // Apply simulated slight zoom
                        scaleX = 1.15f
                        scaleY = 1.15f
                    }
                )

                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = emotionText,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        // --- 3. Dynamic Text Overlay & Layout Alignment on the Left ---
        val alignGravity = when (textAlignment.uppercase(Locale.ROOT)) {
            "CENTER" -> Alignment.Center
            "RIGHT" -> Alignment.CenterEnd
            else -> Alignment.CenterStart
        }

        val textAlign = when (textAlignment.uppercase(Locale.ROOT)) {
            "CENTER" -> TextAlign.Center
            "RIGHT" -> TextAlign.Right
            else -> TextAlign.Left
        }

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.65f)
                .align(alignGravity)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = alignGravity
        ) {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = if (textAlign == TextAlign.Center) Alignment.CenterHorizontally else if (textAlign == TextAlign.Right) Alignment.End else Alignment.Start
            ) {
                // 3.1 Slanted Highlight Banner containing dynamic main hook or custom text
                val textToDisplay = if (customOverlayText.isNotBlank()) customOverlayText else hookText

                Box(
                    modifier = Modifier
                        .rotate(-3.5f)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = when (styleName.uppercase(Locale.ROOT)) {
                                    "MRBEAST" -> listOf(Color(0xFFE50914), Color(0xFFFF3838))
                                    "GAMING" -> listOf(Color(0xFFFF007F), Color(0xFF7B2CBF))
                                    "TECH" -> listOf(Color(0xFF0052D4), Color(0xFF4364F7))
                                    "VLOG" -> listOf(Color(0xFFFF9F1C), Color(0xFFFFBF00))
                                    else -> listOf(Color.DarkGray, Color.Black)
                                }
                            ),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = textToDisplay.uppercase(Locale.ROOT),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 1.sp,
                        textAlign = textAlign,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 3.2 Dynamic secondary viral Hook showing high contrast layout
                Text(
                    text = hookText.uppercase(Locale.ROOT),
                    color = parsedTextColor,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = textAlign,
                    lineHeight = 28.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        shadow = Shadow(
                            color = Color.Black,
                            offset = Offset(4f, 4f),
                            blurRadius = 4f
                        )
                    )
                )

                // 3.3 Supporting subtle description for premium layouts
                if (title.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = title,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                        textAlign = textAlign,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            shadow = Shadow(
                                color = Color.Black,
                                offset = Offset(1f, 1f),
                                blurRadius = 1f
                            )
                        )
                    )
                }
            }
        }

        // --- 4. Render Selected Action Sticker ---
        if (stickerType != "NONE") {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                when (stickerType.uppercase(Locale.ROOT)) {
                    "RED_ARROW" -> {
                        // Position pointing from text layout toward character or center
                        Box(
                            modifier = Modifier
                                .absoluteOffset(x = 160.dp, y = 80.dp)
                                .rotate(-15f)
                                .background(Color(0xFFE50914), RoundedCornerShape(20.dp))
                                .border(2.dp, Color.White, RoundedCornerShape(20.dp))
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = "Red Click Arrow",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    "EXCLAMATION" -> {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp)
                                .rotate(12f)
                                .background(Color(0xFFFFCC00), RoundedCornerShape(4.dp))
                                .border(1.dp, Color.Black, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Warning alert",
                                    tint = Color.Black,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "OMG!",
                                    color = Color.Black,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    "FIRE" -> {
                        Text(
                            text = "🔥",
                            fontSize = 32.sp,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp)
                                .rotate(-10f)
                        )
                    }
                    "STAR" -> {
                        Text(
                            text = "⭐",
                            fontSize = 28.sp,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 12.dp, top = 8.dp)
                        )
                    }
                }
            }
        }

        // --- 5. Branding watermark (Optional top left tag) ---
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = "AI DESIGN PRO",
                color = Color.White,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }

        // --- 6. Estimated CTR Score Tag in Bottom Left ---
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .background(Color(0xFF4CAF50), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = "CTR HIGH",
                color = Color.White,
                fontSize = 8.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}
