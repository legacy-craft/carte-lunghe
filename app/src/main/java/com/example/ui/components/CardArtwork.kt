package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CourtRank
import com.example.game.Suit
import com.example.game.TarocchinoCard
import com.example.game.TrionfoKind
import com.example.ui.theme.BolognaCrimson
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGold
import com.example.ui.theme.DisplaySerif
import com.example.ui.theme.IvoryAged
import com.example.ui.theme.IvoryEdge
import com.example.ui.theme.IvoryStock
import com.example.ui.theme.OliveBaton
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.SteelSword
import com.example.ui.theme.TrionfoIndigo
import com.example.ui.theme.TrionfoPurple
import com.example.ui.theme.WineVelvet
import kotlin.math.cos
import kotlin.math.sin

fun suitAccentColor(suit: Suit): Color = when (suit) {
    Suit.DENARI -> Color(0xFFB57C1C)
    Suit.COPPE -> BolognaCrimson
    Suit.SPADE -> SteelSword
    Suit.BASTONI -> OliveBaton
    Suit.TRIONFI -> TrionfoPurple
}

/**
 * Tall, narrow Bolognese "Carta Lunga" card face rendered on warm aged ivory stock (#F4ECD8)
 * with dark sepia ink borders and woodcut-style vector emblems.
 * Printed numerals appear ONLY on Trionfi 5..16; Bégato, Mori, Luna, Sole, Mondo, Angelo,
 * and Matto remain strictly unnumbered.
 */
@Composable
fun CartaLungaView(
    card: TarocchinoCard,
    modifier: Modifier = Modifier,
    width: Dp = 64.dp,
    height: Dp = 116.dp,
    highlighted: Boolean = false,
    selected: Boolean = false,
    dimmed: Boolean = false,
    compact: Boolean = false
) {
    val accent = suitAccentColor(card.suit)
    val frameColor = when {
        selected -> BrassBright
        highlighted -> BrassGold
        else -> SepiaInk
    }
    val borderWidth = if (selected || highlighted) 2.dp else 1.2.dp
    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .shadow(if (selected) 10.dp else if (highlighted) 6.dp else 3.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(IvoryStock, IvoryAged, Color(0xFFE7DBC0))
                )
            )
            .border(borderWidth, frameColor, shape)
            .alpha(if (dimmed) 0.56f else 1f)
            .padding(2.5.dp)
    ) {
        // Double-ruled woodcut inner frame
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = 0.8.dp,
                    color = if (card.suit == Suit.TRIONFI) accent.copy(alpha = 0.65f) else SepiaMuted.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(4.dp)
                )
                .padding(horizontal = if (compact) 2.dp else 3.dp, vertical = if (compact) 2.dp else 3.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top corner row: printed numeral ONLY for Trionfi 5..16 (and suit ranks/labels for standard suits)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val topLabel = when {
                        card.suit == Suit.TRIONFI -> card.printedNumber?.toString() ?: ""
                        else -> card.shortCornerLabel
                    }
                    if (topLabel.isNotEmpty()) {
                        Text(
                            text = topLabel,
                            color = accent,
                            fontFamily = DisplaySerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 11.sp else 13.sp,
                            lineHeight = if (compact) 11.sp else 13.sp
                        )
                    } else if (card.isTarocco) {
                        // Subtle gold dot marker for unnumbered 5-pt Tarocchi (no numeral!)
                        Box(
                            modifier = Modifier
                                .size(if (compact) 5.dp else 6.dp)
                                .clip(CircleShape)
                                .background(BrassGold)
                                .border(0.6.dp, SepiaInk, CircleShape)
                        )
                    } else {
                        Spacer(modifier = Modifier.size(4.dp))
                    }

                    if (!compact && card.pointValue > 0) {
                        Text(
                            text = "${card.pointValue}",
                            color = SepiaMuted.copy(alpha = 0.72f),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 9.sp
                        )
                    }
                }

                // Central woodcut SVG-style emblem
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CardEmblemCanvas(
                        card = card,
                        modifier = Modifier.fillMaxSize(if (compact) 0.90f else 0.92f)
                    )
                }

                // Bottom traditional Bolognese title strip
                val bottomName = when {
                    card.suit == Suit.TRIONFI -> card.traditionalName
                    card.courtRank == CourtRank.RE -> "Re"
                    card.courtRank == CourtRank.REGINA -> "Regina"
                    card.courtRank == CourtRank.CAVALLO -> "Cavallo"
                    card.courtRank == CourtRank.FANTE -> "Fante"
                    card.courtRank == CourtRank.ASSO -> "Asso"
                    else -> when (card.suit) {
                        Suit.DENARI -> "Denari"
                        Suit.COPPE -> "Coppe"
                        Suit.SPADE -> "Spade"
                        Suit.BASTONI -> "Bastoni"
                        Suit.TRIONFI -> ""
                    }
                }
                Text(
                    text = bottomName,
                    color = if (card.suit == Suit.TRIONFI) accent else SepiaInk,
                    fontFamily = DisplaySerif,
                    fontWeight = FontWeight.Bold,
                    fontStyle = if (card.isMatto) FontStyle.Italic else FontStyle.Normal,
                    fontSize = if (compact) 7.5.sp else 9.sp,
                    lineHeight = if (compact) 8.sp else 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Ornate Bolognese woodblock-style card back (deep crimson/walnut lattice with brass rosettes).
 */
@Composable
fun CartaLungaBack(
    modifier: Modifier = Modifier,
    width: Dp = 32.dp,
    height: Dp = 56.dp
) {
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .shadow(2.dp, shape)
            .clip(shape)
            .background(IvoryEdge)
            .border(1.dp, SepiaInk, shape)
            .padding(2.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(2.5.dp))
                .background(WineVelvet)
        ) {
            val step = (size.minDimension / 3.2f).coerceAtLeast(6f)
            var y = -step
            while (y < size.height + step) {
                var x = -step
                while (x < size.width + step) {
                    val p = Path().apply {
                        moveTo(x, y - step / 2f)
                        lineTo(x + step / 2f, y)
                        lineTo(x, y + step / 2f)
                        lineTo(x - step / 2f, y)
                        close()
                    }
                    drawPath(p, color = BrassGold.copy(alpha = 0.28f), style = Stroke(width = 1f))
                    drawCircle(
                        color = BrassGold.copy(alpha = 0.35f),
                        radius = step * 0.10f,
                        center = Offset(x, y)
                    )
                    x += step
                }
                y += step
            }
            drawRoundRect(
                color = BrassGold.copy(alpha = 0.72f),
                style = Stroke(width = 1.4f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
    }
}

/**
 * Brass dealer token placed beside the current Smazzata dealer.
 */
@Composable
fun BrassDealerToken(
    label: String = "M",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(22.dp)
            .shadow(3.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(listOf(BrassBright, BrassGold, BrassDark))
            )
            .border(1.dp, SepiaInk, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = SepiaInk,
            fontFamily = DisplaySerif,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = 11.sp
        )
    }
}

/**
 * Woodcut-style vector emblems for the 4 Italian suits and all 22 Bolognese Trionfi.
 */
@Composable
fun CardEmblemCanvas(
    card: TarocchinoCard,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.42f

        if (card.suit == Suit.TRIONFI) {
            drawTrionfoEmblem(card.trionfoKind ?: TrionfoKind.AMORE, cx, cy, r)
        } else {
            // Subtle court crown halo for face cards
            if (card.courtRank in listOf(CourtRank.RE, CourtRank.REGINA, CourtRank.CAVALLO, CourtRank.FANTE)) {
                drawCircle(
                    color = BrassGold.copy(alpha = 0.22f),
                    radius = r * 1.05f,
                    center = Offset(cx, cy)
                )
                drawCourtBanner(card.courtRank!!, cx, cy - r * 0.72f, r * 0.58f, suitAccentColor(card.suit))
            }
            when (card.suit) {
                Suit.DENARI -> drawDenaro(cx, cy + if (card.courtRank == CourtRank.NUM) 0f else r * 0.08f, r * 0.78f)
                Suit.COPPE -> drawCoppa(cx, cy + if (card.courtRank == CourtRank.NUM) 0f else r * 0.12f, r * 0.80f)
                Suit.SPADE -> drawSpada(cx, cy + if (card.courtRank == CourtRank.NUM) 0f else r * 0.10f, r * 0.88f)
                Suit.BASTONI -> drawBastone(cx, cy + if (card.courtRank == CourtRank.NUM) 0f else r * 0.10f, r * 0.86f)
                Suit.TRIONFI -> Unit
            }
        }
    }
}

private fun DrawScope.drawCourtBanner(rank: CourtRank, cx: Float, cy: Float, w: Float, color: Color) {
    when (rank) {
        CourtRank.RE -> {
            // 3-point crown
            val p = Path().apply {
                moveTo(cx - w, cy + w * 0.35f)
                lineTo(cx - w * 0.85f, cy - w * 0.38f)
                lineTo(cx - w * 0.35f, cy)
                lineTo(cx, cy - w * 0.58f)
                lineTo(cx + w * 0.35f, cy)
                lineTo(cx + w * 0.85f, cy - w * 0.38f)
                lineTo(cx + w, cy + w * 0.35f)
                close()
            }
            drawPath(p, BrassGold)
            drawPath(p, SepiaInk, style = Stroke(width = 1.6f, join = StrokeJoin.Round))
        }
        CourtRank.REGINA -> {
            // Diadem with jewel
            val p = Path().apply {
                moveTo(cx - w * 0.85f, cy + w * 0.25f)
                lineTo(cx - w * 0.5f, cy - w * 0.35f)
                lineTo(cx, cy - w * 0.05f)
                lineTo(cx + w * 0.5f, cy - w * 0.35f)
                lineTo(cx + w * 0.85f, cy + w * 0.25f)
                close()
            }
            drawPath(p, color.copy(alpha = 0.85f))
            drawPath(p, SepiaInk, style = Stroke(width = 1.4f))
            drawCircle(BrassBright, radius = w * 0.18f, center = Offset(cx, cy - w * 0.18f))
        }
        CourtRank.CAVALLO -> {
            // Chevron crest for mounted knight
            val p = Path().apply {
                moveTo(cx - w * 0.7f, cy + w * 0.15f)
                lineTo(cx, cy - w * 0.45f)
                lineTo(cx + w * 0.7f, cy + w * 0.15f)
            }
            drawPath(p, color, style = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawCircle(BrassGold, radius = w * 0.16f, center = Offset(cx, cy + w * 0.10f))
        }
        CourtRank.FANTE -> {
            // Plume / feather dot
            drawLine(
                color = color,
                start = Offset(cx - w * 0.4f, cy + w * 0.2f),
                end = Offset(cx + w * 0.4f, cy - w * 0.25f),
                strokeWidth = 2.2f,
                cap = StrokeCap.Round
            )
            drawCircle(BrassGold, radius = w * 0.18f, center = Offset(cx + w * 0.4f, cy - w * 0.25f))
        }
        else -> Unit
    }
}

private fun DrawScope.drawDenaro(cx: Float, cy: Float, r: Float) {
    drawCircle(BrassGold, radius = r, center = Offset(cx, cy))
    drawCircle(SepiaInk, radius = r, center = Offset(cx, cy), style = Stroke(width = 1.6f))
    drawCircle(BolognaCrimson.copy(alpha = 0.9f), radius = r * 0.68f, center = Offset(cx, cy), style = Stroke(width = 1.2f))
    // 8-ray sunburst star
    val star = Path()
    for (i in 0 until 16) {
        val angle = i * Math.PI / 8.0
        val rad = if (i % 2 == 0) r * 0.58f else r * 0.25f
        val x = cx + (cos(angle) * rad).toFloat()
        val y = cy + (sin(angle) * rad).toFloat()
        if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
    }
    star.close()
    drawPath(star, BolognaCrimson)
    drawCircle(IvoryStock, radius = r * 0.18f, center = Offset(cx, cy))
    drawCircle(SepiaInk, radius = r * 0.18f, center = Offset(cx, cy), style = Stroke(width = 1f))
}

private fun DrawScope.drawCoppa(cx: Float, cy: Float, r: Float) {
    // Chalice bowl
    val bowl = Path().apply {
        moveTo(cx - r * 0.72f, cy - r * 0.65f)
        lineTo(cx + r * 0.72f, cy - r * 0.65f)
        cubicTo(cx + r * 0.72f, cy + r * 0.15f, cx + r * 0.22f, cy + r * 0.18f, cx + r * 0.12f, cy + r * 0.24f)
        lineTo(cx + r * 0.12f, cy + r * 0.62f)
        lineTo(cx + r * 0.52f, cy + r * 0.85f)
        lineTo(cx - r * 0.52f, cy + r * 0.85f)
        lineTo(cx - r * 0.12f, cy + r * 0.62f)
        lineTo(cx - r * 0.12f, cy + r * 0.24f)
        cubicTo(cx - r * 0.22f, cy + r * 0.18f, cx - r * 0.72f, cy + r * 0.15f, cx - r * 0.72f, cy - r * 0.65f)
        close()
    }
    drawPath(bowl, BolognaCrimson)
    drawPath(bowl, SepiaInk, style = Stroke(width = 1.6f, join = StrokeJoin.Round))
    // Gold rim & knop
    drawLine(BrassBright, Offset(cx - r * 0.68f, cy - r * 0.42f), Offset(cx + r * 0.68f, cy - r * 0.42f), strokeWidth = 2f)
    drawCircle(BrassGold, radius = r * 0.16f, center = Offset(cx, cy + r * 0.36f))
    drawCircle(SepiaInk, radius = r * 0.16f, center = Offset(cx, cy + r * 0.36f), style = Stroke(width = 1f))
}

private fun DrawScope.drawSpada(cx: Float, cy: Float, r: Float) {
    rotate(degrees = 22f, pivot = Offset(cx, cy)) {
        // Curved blade
        val blade = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r * 0.20f, cy - r * 0.1f)
            lineTo(cx + r * 0.14f, cy + r * 0.32f)
            lineTo(cx - r * 0.14f, cy + r * 0.32f)
            lineTo(cx - r * 0.20f, cy - r * 0.1f)
            close()
        }
        drawPath(blade, SteelSword)
        drawPath(blade, SepiaInk, style = Stroke(width = 1.5f, join = StrokeJoin.Round))
        // Crossguard
        drawLine(BrassGold, Offset(cx - r * 0.46f, cy + r * 0.32f), Offset(cx + r * 0.46f, cy + r * 0.32f), strokeWidth = 4f, cap = StrokeCap.Round)
        drawLine(SepiaInk, Offset(cx - r * 0.46f, cy + r * 0.32f), Offset(cx + r * 0.46f, cy + r * 0.32f), strokeWidth = 1.2f)
        // Grip & pommel
        drawLine(WineVelvet, Offset(cx, cy + r * 0.34f), Offset(cx, cy + r * 0.78f), strokeWidth = 4f)
        drawCircle(BrassGold, radius = r * 0.14f, center = Offset(cx, cy + r * 0.85f))
        drawCircle(SepiaInk, radius = r * 0.14f, center = Offset(cx, cy + r * 0.85f), style = Stroke(width = 1f))
    }
}

private fun DrawScope.drawBastone(cx: Float, cy: Float, r: Float) {
    rotate(degrees = -22f, pivot = Offset(cx, cy)) {
        // Ceremonial club shaft
        val shaft = Path().apply {
            moveTo(cx - r * 0.16f, cy + r * 0.82f)
            lineTo(cx + r * 0.16f, cy + r * 0.82f)
            lineTo(cx + r * 0.24f, cy - r * 0.72f)
            quadraticTo(cx, cy - r * 0.96f, cx - r * 0.24f, cy - r * 0.72f)
            close()
        }
        drawPath(shaft, OliveBaton)
        drawPath(shaft, SepiaInk, style = Stroke(width = 1.5f, join = StrokeJoin.Round))
        // Woodcut cross bands
        drawLine(BrassGold, Offset(cx - r * 0.22f, cy - r * 0.28f), Offset(cx + r * 0.22f, cy - r * 0.28f), strokeWidth = 2.6f)
        drawLine(BrassGold, Offset(cx - r * 0.18f, cy + r * 0.26f), Offset(cx + r * 0.18f, cy + r * 0.26f), strokeWidth = 2.6f)
        // Side buds/leaves
        drawOval(OliveBaton, topLeft = Offset(cx + r * 0.16f, cy - r * 0.56f), size = Size(r * 0.36f, r * 0.20f))
        drawOval(OliveBaton, topLeft = Offset(cx - r * 0.52f, cy + r * 0.02f), size = Size(r * 0.36f, r * 0.20f))
    }
}

private fun DrawScope.drawTrionfoEmblem(kind: TrionfoKind, cx: Float, cy: Float, r: Float) {
    // Woodcut oval medallion background
    val bgTint = when (kind) {
        TrionfoKind.ANGELO, TrionfoKind.SOLE -> BrassGold.copy(alpha = 0.28f)
        TrionfoKind.MONDO, TrionfoKind.STELLA -> TrionfoIndigo.copy(alpha = 0.18f)
        TrionfoKind.LUNA -> TrionfoIndigo.copy(alpha = 0.22f)
        TrionfoKind.MATTO -> BolognaCrimson.copy(alpha = 0.18f)
        TrionfoKind.BEGATO -> OliveBaton.copy(alpha = 0.20f)
        TrionfoKind.MORO_1, TrionfoKind.MORO_2, TrionfoKind.MORO_3, TrionfoKind.MORO_4 -> WineVelvet.copy(alpha = 0.18f)
        else -> TrionfoPurple.copy(alpha = 0.16f)
    }
    drawOval(bgTint, topLeft = Offset(cx - r * 0.92f, cy - r * 1.15f), size = Size(r * 1.84f, r * 2.30f))
    drawOval(
        TrionfoPurple.copy(alpha = 0.55f),
        topLeft = Offset(cx - r * 0.92f, cy - r * 1.15f),
        size = Size(r * 1.84f, r * 2.30f),
        style = Stroke(width = 1.2f)
    )

    when (kind) {
        TrionfoKind.ANGELO -> {
            // Sunburst wings + trumpet
            val wingL = Path().apply {
                moveTo(cx, cy - r * 0.1f)
                quadraticTo(cx - r * 0.9f, cy - r * 0.7f, cx - r * 0.7f, cy + r * 0.2f)
                close()
            }
            val wingR = Path().apply {
                moveTo(cx, cy - r * 0.1f)
                quadraticTo(cx + r * 0.9f, cy - r * 0.7f, cx + r * 0.7f, cy + r * 0.2f)
                close()
            }
            drawPath(wingL, BrassGold)
            drawPath(wingR, BrassGold)
            drawPath(wingL, SepiaInk, style = Stroke(width = 1.2f))
            drawPath(wingR, SepiaInk, style = Stroke(width = 1.2f))
            drawCircle(BolognaCrimson, radius = r * 0.28f, center = Offset(cx, cy - r * 0.42f))
            drawLine(SepiaInk, Offset(cx, cy - r * 0.15f), Offset(cx, cy + r * 0.75f), strokeWidth = 3f)
            drawLine(BrassBright, Offset(cx - r * 0.4f, cy + r * 0.15f), Offset(cx + r * 0.55f, cy - r * 0.25f), strokeWidth = 2.6f)
        }
        TrionfoKind.MONDO -> {
            // Laurel globe
            drawCircle(TrionfoIndigo, radius = r * 0.55f, center = Offset(cx, cy))
            drawCircle(BrassGold, radius = r * 0.72f, center = Offset(cx, cy), style = Stroke(width = 2.4f))
            drawLine(IvoryStock, Offset(cx - r * 0.52f, cy), Offset(cx + r * 0.52f, cy), strokeWidth = 1.4f)
            drawLine(IvoryStock, Offset(cx, cy - r * 0.52f), Offset(cx, cy + r * 0.52f), strokeWidth = 1.4f)
            drawOval(IvoryStock, topLeft = Offset(cx - r * 0.28f, cy - r * 0.52f), size = Size(r * 0.56f, r * 1.04f), style = Stroke(width = 1.2f))
        }
        TrionfoKind.SOLE -> {
            // Blazing face sun
            for (i in 0 until 12) {
                val a = i * Math.PI / 6.0
                drawLine(
                    BrassGold,
                    Offset(cx + (cos(a) * r * 0.46f).toFloat(), cy + (sin(a) * r * 0.46f).toFloat()),
                    Offset(cx + (cos(a) * r * 0.86f).toFloat(), cy + (sin(a) * r * 0.86f).toFloat()),
                    strokeWidth = if (i % 2 == 0) 2.8f else 1.8f,
                    cap = StrokeCap.Round
                )
            }
            drawCircle(BrassBright, radius = r * 0.44f, center = Offset(cx, cy))
            drawCircle(SepiaInk, radius = r * 0.44f, center = Offset(cx, cy), style = Stroke(width = 1.4f))
            drawCircle(SepiaInk, radius = r * 0.06f, center = Offset(cx - r * 0.14f, cy - r * 0.08f))
            drawCircle(SepiaInk, radius = r * 0.06f, center = Offset(cx + r * 0.14f, cy - r * 0.08f))
        }
        TrionfoKind.LUNA -> {
            // Crescent moon
            drawCircle(BrassGold, radius = r * 0.62f, center = Offset(cx, cy))
            drawCircle(IvoryAged, radius = r * 0.50f, center = Offset(cx + r * 0.24f, cy - r * 0.14f))
            drawCircle(TrionfoIndigo, radius = r * 0.10f, center = Offset(cx + r * 0.34f, cy - r * 0.30f))
            drawCircle(TrionfoIndigo, radius = r * 0.08f, center = Offset(cx + r * 0.48f, cy + r * 0.08f))
        }
        TrionfoKind.STELLA -> {
            // 8-point bright star
            val star = Path()
            for (i in 0 until 16) {
                val a = i * Math.PI / 8.0 - Math.PI / 2.0
                val rad = if (i % 2 == 0) r * 0.78f else r * 0.28f
                val x = cx + (cos(a) * rad).toFloat()
                val y = cy + (sin(a) * rad).toFloat()
                if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
            }
            star.close()
            drawPath(star, BrassGold)
            drawPath(star, SepiaInk, style = Stroke(width = 1.2f))
        }
        TrionfoKind.SAETTA -> {
            // Tower + bolt
            drawRect(SteelSword, topLeft = Offset(cx - r * 0.34f, cy - r * 0.45f), size = Size(r * 0.68f, r * 1.15f))
            drawRect(SepiaInk, topLeft = Offset(cx - r * 0.34f, cy - r * 0.45f), size = Size(r * 0.68f, r * 1.15f), style = Stroke(width = 1.3f))
            val bolt = Path().apply {
                moveTo(cx + r * 0.46f, cy - r * 0.85f)
                lineTo(cx, cy - r * 0.15f)
                lineTo(cx + r * 0.25f, cy - r * 0.05f)
                lineTo(cx - r * 0.28f, cy + r * 0.58f)
            }
            drawPath(bolt, BrassBright, style = Stroke(width = 3.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(bolt, BolognaCrimson, style = Stroke(width = 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        TrionfoKind.MATTO -> {
            // Jester's cap with 3 bells
            val cap = Path().apply {
                moveTo(cx - r * 0.68f, cy + r * 0.25f)
                quadraticTo(cx - r * 0.55f, cy - r * 0.72f, cx - r * 0.12f, cy - r * 0.18f)
                quadraticTo(cx, cy - r * 0.85f, cx + r * 0.12f, cy - r * 0.18f)
                quadraticTo(cx + r * 0.55f, cy - r * 0.72f, cx + r * 0.68f, cy + r * 0.25f)
                close()
            }
            drawPath(cap, BolognaCrimson)
            drawPath(cap, SepiaInk, style = Stroke(width = 1.4f))
            drawCircle(BrassBright, radius = r * 0.13f, center = Offset(cx - r * 0.58f, cy - r * 0.36f))
            drawCircle(BrassBright, radius = r * 0.13f, center = Offset(cx, cy - r * 0.72f))
            drawCircle(BrassBright, radius = r * 0.13f, center = Offset(cx + r * 0.58f, cy - r * 0.36f))
            drawRect(BrassGold, topLeft = Offset(cx - r * 0.60f, cy + r * 0.25f), size = Size(r * 1.20f, r * 0.26f))
            drawRect(SepiaInk, topLeft = Offset(cx - r * 0.60f, cy + r * 0.25f), size = Size(r * 1.20f, r * 0.26f), style = Stroke(width = 1.1f))
        }
        TrionfoKind.BEGATO -> {
            // Juggler's wand + table cups
            drawLine(OliveBaton, Offset(cx - r * 0.58f, cy + r * 0.55f), Offset(cx + r * 0.58f, cy - r * 0.55f), strokeWidth = 4f, cap = StrokeCap.Round)
            drawCircle(BrassBright, radius = r * 0.18f, center = Offset(cx + r * 0.58f, cy - r * 0.55f))
            drawCircle(SepiaInk, radius = r * 0.18f, center = Offset(cx + r * 0.58f, cy - r * 0.55f), style = Stroke(width = 1.2f))
            drawRect(SepiaMuted, topLeft = Offset(cx - r * 0.62f, cy + r * 0.22f), size = Size(r * 1.24f, r * 0.22f))
            drawCircle(BolognaCrimson, radius = r * 0.15f, center = Offset(cx - r * 0.32f, cy + r * 0.08f))
            drawCircle(BrassGold, radius = r * 0.15f, center = Offset(cx + r * 0.16f, cy + r * 0.08f))
        }
        TrionfoKind.MORO_1, TrionfoKind.MORO_2, TrionfoKind.MORO_3, TrionfoKind.MORO_4 -> {
            // Historical turbaned Moor emblem (equal rank 1725 Bolognese pack)
            val turban = Path().apply {
                moveTo(cx - r * 0.60f, cy + r * 0.1f)
                quadraticTo(cx, cy - r * 0.90f, cx + r * 0.60f, cy + r * 0.1f)
                close()
            }
            drawPath(turban, WineVelvet)
            drawPath(turban, SepiaInk, style = Stroke(width = 1.4f))
            drawCircle(BrassGold, radius = r * 0.20f, center = Offset(cx, cy - r * 0.42f))
            drawCircle(SepiaInk, radius = r * 0.32f, center = Offset(cx, cy + r * 0.26f))
            drawArc(
                BrassBright,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.42f, cy + r * 0.25f),
                size = Size(r * 0.84f, r * 0.44f),
                style = Stroke(width = 2.4f)
            )
        }
        TrionfoKind.RUOTA -> {
            // Wheel of Fortune
            drawCircle(BrassGold, radius = r * 0.62f, center = Offset(cx, cy), style = Stroke(width = 3f))
            drawCircle(SepiaInk, radius = r * 0.62f, center = Offset(cx, cy), style = Stroke(width = 1.2f))
            for (i in 0 until 6) {
                val a = i * Math.PI / 3.0
                drawLine(SepiaInk, Offset(cx, cy), Offset(cx + (cos(a) * r * 0.60f).toFloat(), cy + (sin(a) * r * 0.60f).toFloat()), strokeWidth = 1.6f)
            }
            drawCircle(BolognaCrimson, radius = r * 0.16f, center = Offset(cx, cy))
        }
        TrionfoKind.GIUSTIZIA -> {
            // Balance scales
            drawLine(SepiaInk, Offset(cx, cy - r * 0.62f), Offset(cx, cy + r * 0.68f), strokeWidth = 2.6f)
            drawLine(BrassGold, Offset(cx - r * 0.64f, cy - r * 0.38f), Offset(cx + r * 0.64f, cy - r * 0.38f), strokeWidth = 3f)
            drawLine(SepiaInk, Offset(cx - r * 0.64f, cy - r * 0.38f), Offset(cx - r * 0.64f, cy + r * 0.16f), strokeWidth = 1.4f)
            drawLine(SepiaInk, Offset(cx + r * 0.64f, cy - r * 0.38f), Offset(cx + r * 0.64f, cy + r * 0.16f), strokeWidth = 1.4f)
            drawCircle(BrassGold, radius = r * 0.22f, center = Offset(cx - r * 0.64f, cy + r * 0.20f))
            drawCircle(BrassGold, radius = r * 0.22f, center = Offset(cx + r * 0.64f, cy + r * 0.20f))
        }
        TrionfoKind.VECCHIO -> {
            // Hourglass (Old Man / Hermit / Tempo)
            val top = Path().apply {
                moveTo(cx - r * 0.45f, cy - r * 0.64f)
                lineTo(cx + r * 0.45f, cy - r * 0.64f)
                lineTo(cx, cy)
                close()
            }
            val bot = Path().apply {
                moveTo(cx, cy)
                lineTo(cx - r * 0.45f, cy + r * 0.64f)
                lineTo(cx + r * 0.45f, cy + r * 0.64f)
                close()
            }
            drawPath(top, BrassGold.copy(alpha = 0.7f))
            drawPath(bot, BrassGold)
            drawPath(top, SepiaInk, style = Stroke(width = 1.5f))
            drawPath(bot, SepiaInk, style = Stroke(width = 1.5f))
        }
        TrionfoKind.AMORE -> {
            // Heart pierced by arrow
            val heart = Path().apply {
                moveTo(cx, cy + r * 0.56f)
                cubicTo(cx - r * 0.85f, cy + r * 0.05f, cx - r * 0.62f, cy - r * 0.72f, cx, cy - r * 0.25f)
                cubicTo(cx + r * 0.62f, cy - r * 0.72f, cx + r * 0.85f, cy + r * 0.05f, cx, cy + r * 0.56f)
                close()
            }
            drawPath(heart, BolognaCrimson)
            drawPath(heart, SepiaInk, style = Stroke(width = 1.3f))
            drawLine(BrassBright, Offset(cx - r * 0.72f, cy - r * 0.50f), Offset(cx + r * 0.72f, cy + r * 0.44f), strokeWidth = 2.6f, cap = StrokeCap.Round)
        }
        TrionfoKind.MORTE -> {
            // Scythe emblem
            drawLine(SepiaInk, Offset(cx - r * 0.48f, cy + r * 0.70f), Offset(cx + r * 0.36f, cy - r * 0.60f), strokeWidth = 3f, cap = StrokeCap.Round)
            val scythe = Path().apply {
                moveTo(cx + r * 0.36f, cy - r * 0.60f)
                quadraticTo(cx - r * 0.58f, cy - r * 0.62f, cx - r * 0.64f, cy - r * 0.08f)
                quadraticTo(cx - r * 0.16f, cy - r * 0.38f, cx + r * 0.36f, cy - r * 0.40f)
                close()
            }
            drawPath(scythe, SteelSword)
            drawPath(scythe, SepiaInk, style = Stroke(width = 1.2f))
        }
        TrionfoKind.DIAVOLO -> {
            // Horns + trident
            drawLine(BolognaCrimson, Offset(cx, cy - r * 0.66f), Offset(cx, cy + r * 0.72f), strokeWidth = 3f)
            val fork = Path().apply {
                moveTo(cx - r * 0.44f, cy - r * 0.62f)
                quadraticTo(cx - r * 0.44f, cy - r * 0.08f, cx, cy - r * 0.08f)
                quadraticTo(cx + r * 0.44f, cy - r * 0.08f, cx + r * 0.44f, cy - r * 0.62f)
            }
            drawPath(fork, BolognaCrimson, style = Stroke(width = 3f, cap = StrokeCap.Round))
        }
        else -> {
            // Chariot / Temperance / Fortitude / Hanged Man clean architectural crest
            val diamond = Path().apply {
                moveTo(cx, cy - r * 0.68f)
                lineTo(cx + r * 0.56f, cy)
                lineTo(cx, cy + r * 0.68f)
                lineTo(cx - r * 0.56f, cy)
                close()
            }
            drawPath(diamond, when (kind) {
                TrionfoKind.CARRO -> BrassGold
                TrionfoKind.TEMPERANZA -> TrionfoIndigo
                TrionfoKind.FORTEZZA -> OliveBaton
                TrionfoKind.TRADITORE -> WineVelvet
                else -> TrionfoPurple
            })
            drawPath(diamond, SepiaInk, style = Stroke(width = 1.4f))
            drawCircle(IvoryStock, radius = r * 0.22f, center = Offset(cx, cy))
        }
    }
}
