package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.LocalizedPhrase
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGold
import com.example.ui.theme.ChestnutHighlight
import com.example.ui.theme.DisplaySerif
import com.example.ui.theme.IvoryStock
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.SlateLabel
import com.example.ui.theme.SlateLabelBorder
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WalnutDeep
import com.example.ui.theme.WalnutMid
import com.example.ui.theme.WalnutWarm
import kotlin.math.sin

/**
 * Warm dark walnut / chestnut Osteria wooden table surface with plank seams,
 * organic wood grain curves, subtle brass table inlay, and soft warm overhead lamp vignette.
 * Intentionally avoids bright casino green felt.
 */
@Composable
fun OsteriaTableSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Base warm walnut gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(WalnutDark, WalnutDeep, WalnutMid, WalnutDeep, WalnutDark)
                )
            )

            // Horizontal wood planks
            val plankCount = 7
            val plankH = size.height / plankCount
            for (i in 0 until plankCount) {
                val y0 = i * plankH
                val tint = when (i % 3) {
                    0 -> ChestnutHighlight.copy(alpha = 0.08f)
                    1 -> WalnutDark.copy(alpha = 0.14f)
                    else -> WalnutWarm.copy(alpha = 0.10f)
                }
                drawRect(
                    color = tint,
                    topLeft = Offset(0f, y0),
                    size = androidx.compose.ui.geometry.Size(size.width, plankH)
                )
                // Plank seam
                drawLine(
                    color = Color(0xFF140A05).copy(alpha = 0.65f),
                    start = Offset(0f, y0),
                    end = Offset(size.width, y0),
                    strokeWidth = 2f
                )
                drawLine(
                    color = ChestnutHighlight.copy(alpha = 0.12f),
                    start = Offset(0f, y0 + 2f),
                    end = Offset(size.width, y0 + 2f),
                    strokeWidth = 1f
                )

                // Organic wood grain lines within each plank
                val grainLines = 6
                for (g in 1..grainLines) {
                    val baseY = y0 + (plankH * g / (grainLines + 1))
                    val path = Path()
                    val step = (size.width / 18f).coerceAtLeast(24f)
                    var x = 0f
                    var first = true
                    while (x <= size.width + step) {
                        val wave = sin((x / 180f) + i * 1.7f + g * 0.9f) * (3.5f + (g % 2) * 2.5f)
                        val y = baseY + wave
                        if (first) {
                            path.moveTo(x, y)
                            first = false
                        } else {
                            path.lineTo(x, y)
                        }
                        x += step
                    }
                    drawPath(
                        path = path,
                        color = if (g % 2 == 0) Color(0xFF1A0D07).copy(alpha = 0.24f)
                        else ChestnutHighlight.copy(alpha = 0.08f),
                        style = Stroke(width = if (g % 3 == 0) 1.6f else 1f)
                    )
                }
            }

            // Subtle warm overhead tavern lantern pool
            val center = Offset(size.width * 0.5f, size.height * 0.44f)
            val maxR = maxOf(size.width, size.height) * 0.72f
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFE0A85B).copy(alpha = 0.16f),
                        Color(0xFF9C5E2D).copy(alpha = 0.06f),
                        Color(0xFF120804).copy(alpha = 0.58f)
                    ),
                    center = center,
                    radius = maxR
                )
            )

            // Faint inlaid brass table border ring
            drawRoundRect(
                color = BrassDark.copy(alpha = 0.22f),
                topLeft = Offset(10f, 10f),
                size = androidx.compose.ui.geometry.Size(
                    (size.width - 20f).coerceAtLeast(10f),
                    (size.height - 20f).coerceAtLeast(10f)
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f),
                style = Stroke(width = 1.5f)
            )
        }
        content()
    }
}

/**
 * Vintage slate chalkboard label used for "Noi / Loro" and "Smazzata X / 4".
 */
@Composable
fun SlateTag(
    text: String,
    modifier: Modifier = Modifier,
    subText: String? = null,
    highlight: Boolean = false
) {
    val shape = RoundedCornerShape(5.dp)
    Box(
        modifier = modifier
            .shadow(2.dp, shape)
            .background(SlateLabel.copy(alpha = 0.92f), shape)
            .border(1.dp, if (highlight) BrassGold else SlateLabelBorder, shape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = text,
                color = if (highlight) BrassGold else IvoryStock,
                fontFamily = DisplaySerif,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                lineHeight = 14.sp,
                maxLines = 1
            )
            if (subText != null) {
                Text(
                    text = subText,
                    color = IvoryStock.copy(alpha = 0.72f),
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Warm aged paper slip label for seat names, prompts, and tavern notes.
 */
@Composable
fun ParchmentSlip(
    text: String,
    modifier: Modifier = Modifier,
    isActive: Boolean = false
) {
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .shadow(if (isActive) 4.dp else 1.dp, shape)
            .background(
                if (isActive) IvoryStock else Color(0xFFE7DBC0).copy(alpha = 0.90f),
                shape
            )
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) BrassGold else SepiaMuted.copy(alpha = 0.65f),
                shape = shape
            )
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = SepiaInk,
            fontFamily = DisplaySerif,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            lineHeight = 13.sp,
            maxLines = 1
        )
    }
}

/**
 * Brief "Sapore d'osteria" speech bubble in Bolognese/Italian with tiny localized subtitle.
 */
@Composable
fun OsteriaSpeechBubble(
    phrase: LocalizedPhrase,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(8.dp)
    Column(
        modifier = modifier
            .shadow(5.dp, shape)
            .background(IvoryStock, shape)
            .border(1.4.dp, BrassDark, shape)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "«${phrase.bolognese}»",
            color = SepiaInk,
            fontFamily = DisplaySerif,
            fontWeight = FontWeight.Bold,
            fontStyle = FontStyle.Italic,
            fontSize = 13.sp,
            lineHeight = 14.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = phrase.subtitle,
            color = SepiaMuted,
            fontSize = 9.sp,
            lineHeight = 11.sp,
            textAlign = TextAlign.Center
        )
    }
}
