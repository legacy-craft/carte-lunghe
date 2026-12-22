package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import com.example.game.CardStyle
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

fun suitAccentColor(suit: Suit, cardStyle: CardStyle = CardStyle.BOLOGNESE_MAMLUK): Color =
    when (cardStyle) {
        CardStyle.BOLOGNESE_MAMLUK -> when (suit) {
            Suit.DENARI -> Color(0xFFB57C1C)
            Suit.COPPE -> BolognaCrimson
            Suit.SPADE -> SteelSword
            Suit.BASTONI -> OliveBaton
            Suit.TRIONFI -> TrionfoIndigo
        }
        CardStyle.FRENCH_PLUS -> when (suit) {
            Suit.DENARI -> Color(0xFFC1392B) // Diamonds ♦
            Suit.COPPE -> BolognaCrimson     // Hearts ♥
            Suit.SPADE -> Color(0xFF23272D)  // Spades ♠
            Suit.BASTONI -> Color(0xFF213C2E) // Clubs ♣
            Suit.TRIONFI -> TrionfoIndigo
        }
    }

private fun trionfoBannerPalette(card: TarocchinoCard): Pair<Color, Color> = when {
    card.isMatto -> Color(0xFF8F2424) to IvoryStock                  // Crimson / Special
    card.isTarocco -> Color(0xFFC99A32) to SepiaInk                  // Antique Gold (Angelo, Mondo, Bégato)
    card.isMoro -> Color(0xFF5C3038) to IvoryStock                   // Deep Bronze/Plum (4 Mori)
    card.trionfoKind == TrionfoKind.SOLE ||
        card.trionfoKind == TrionfoKind.LUNA ||
        (card.printedNumber ?: 0) >= 10 -> TrionfoIndigo to IvoryStock // High Trionfi (Sole, Luna, 16..10)
    else -> Color(0xFF4B6352) to IvoryStock                          // Mid/Low Trionfi (9..5)
}

/**
 * Smartphone-first 2:1 "Carta Lunga" card face rendered in 100% vector Canvas (0 KB extra assets).
 * Supports both:
 * - BOLOGNESE_MAMLUK: stylized Mamluk/Topkapi suits (smooth straight polo batons, curved scimitar,
 *   gilded chalice, dinar medallion) + historical Trionfi.
 * - FRENCH_PLUS: crisp classic French suits (♥♦♠♣) + bold French-Tarot-style Trionfi.
 *
 * Always shows a left-aligned stacked corner index (label + mini suit emblem) so cards stay
 * instantly readable even when 15-17 cards overlap in smartphone landscape, plus a bold
 * French-Tarot-style color-coded bottom name banner for Trionfi.
 */
@Composable
fun CartaLungaView(
    card: TarocchinoCard,
    modifier: Modifier = Modifier,
    width: Dp = 50.dp,
    height: Dp = 100.dp,
    highlighted: Boolean = false,
    selected: Boolean = false,
    dimmed: Boolean = false,
    compact: Boolean = false,
    cardStyle: CardStyle = CardStyle.BOLOGNESE_MAMLUK
) {
    val accent = suitAccentColor(card.suit, cardStyle)
    val frameColor = when {
        selected -> BrassBright
        highlighted -> BrassGold
        else -> SepiaInk
    }
    val borderWidth = if (selected || highlighted) 2.dp else 1.1.dp
    val shape = RoundedCornerShape(6.dp)
    val isTrionfo = card.suit == Suit.TRIONFI
    val (bannerBg, bannerFg) = if (isTrionfo) trionfoBannerPalette(card)
    else IvoryAged.copy(alpha = 0.92f) to SepiaInk

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .shadow(if (selected) 10.dp else if (highlighted) 6.dp else 2.5.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(IvoryStock, IvoryAged, Color(0xFFE7DBC0))
                )
            )
            .border(borderWidth, frameColor, shape)
            .alpha(if (dimmed) 0.56f else 1f)
            .padding(2.dp)
    ) {
        // Double-ruled inner border
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(4.dp))
                .border(
                    width = 0.8.dp,
                    color = if (isTrionfo) bannerBg.copy(alpha = 0.7f) else SepiaMuted.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(4.dp)
                )
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // 1. TRUE CENTER single large emblem (never pushed down by the corner index!)
                CardEmblemCanvas(
                    card = card,
                    cardStyle = cardStyle,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(0.94f)
                        .fillMaxHeight(0.76f)
                )

                // 2. Top-left stacked corner index + mini suit icon (ALWAYS visible when half-overlapped!)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 2.5.dp, top = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    val cornerLabel = card.shortCornerLabel
                    if (cornerLabel.isNotEmpty()) {
                        Text(
                            text = cornerLabel,
                            color = if (isTrionfo) bannerBg else accent,
                            fontFamily = DisplaySerif,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = when {
                                cornerLabel.length >= 2 && compact -> 9.5.sp
                                compact -> 11.sp
                                else -> 12.sp
                            },
                            lineHeight = 11.sp
                        )
                    }
                    if (!isTrionfo) {
                        Canvas(modifier = Modifier.size(if (compact) 7.5.dp else 9.dp)) {
                            drawMiniSuitEmblem(
                                suit = card.suit,
                                cardStyle = cardStyle,
                                cx = size.width / 2f,
                                cy = size.height / 2f,
                                r = size.minDimension * 0.46f
                            )
                        }
                    } else if (card.isTarocco) {
                        Box(
                            modifier = Modifier
                                .size(if (compact) 5.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (card.isMatto) Color(0xFF8F2424) else BrassBright)
                                .border(0.6.dp, SepiaInk, CircleShape)
                        )
                    }
                }

                // 3. Prominent French-Tarot-style bottom banner strip (anchored cleanly at bottom)
                val bottomName = when {
                    isTrionfo -> card.traditionalName.uppercase()
                    card.courtRank == CourtRank.RE -> "RE"
                    card.courtRank == CourtRank.REGINA -> "REGINA"
                    card.courtRank == CourtRank.CAVALLO -> "CAV."
                    card.courtRank == CourtRank.FANTE -> "FANTE"
                    card.courtRank == CourtRank.ASSO -> "ASSO"
                    else -> when (card.suit) {
                        Suit.DENARI -> if (cardStyle == CardStyle.FRENCH_PLUS) "QUADRI" else "DENARI"
                        Suit.COPPE -> if (cardStyle == CardStyle.FRENCH_PLUS) "CUORI" else "COPPE"
                        Suit.SPADE -> if (cardStyle == CardStyle.FRENCH_PLUS) "PICCHE" else "SPADE"
                        Suit.BASTONI -> if (cardStyle == CardStyle.FRENCH_PLUS) "FIORI" else "BASTONI"
                        Suit.TRIONFI -> ""
                    }
                }
                val bannerFontSize = if (compact) {
                    when {
                        bottomName.length >= 10 -> 5.0.sp
                        bottomName.length >= 9 -> 5.4.sp
                        bottomName.length >= 8 -> 5.8.sp
                        bottomName.length >= 7 -> 6.1.sp
                        else -> 6.5.sp
                    }
                } else {
                    when {
                        bottomName.length >= 10 -> 6.6.sp
                        bottomName.length >= 9 -> 7.0.sp
                        else -> 7.8.sp
                    }
                }
                val bannerLetterSpacing = if (compact && bottomName.length >= 8) (-0.15).sp else 0.15.sp
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(bannerBg)
                        .padding(horizontal = 1.dp, vertical = if (compact) 1.5.dp else 2.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = bottomName,
                        color = bannerFg,
                        fontFamily = DisplaySerif,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = if (card.isMatto) FontStyle.Italic else FontStyle.Normal,
                        fontSize = bannerFontSize,
                        lineHeight = if (compact) 7.sp else 9.sp,
                        letterSpacing = bannerLetterSpacing,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        textAlign = TextAlign.Center
                    )
                }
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
    width: Dp = 30.dp,
    height: Dp = 60.dp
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

@Composable
fun CardEmblemCanvas(
    card: TarocchinoCard,
    cardStyle: CardStyle = CardStyle.BOLOGNESE_MAMLUK,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val minD = size.minDimension
        val r = minD * 0.45f
        val tallR = (size.height * 0.42f).coerceAtMost(size.width * 0.86f)

        if (card.suit == Suit.TRIONFI) {
            drawTrionfoEmblem(card.trionfoKind ?: TrionfoKind.AMORE, cx, cy, r, cardStyle)
        } else {
            val accent = suitAccentColor(card.suit, cardStyle)
            val isCourt = card.courtRank in listOf(CourtRank.RE, CourtRank.REGINA, CourtRank.CAVALLO, CourtRank.FANTE)
            if (isCourt) {
                drawCircle(
                    color = BrassGold.copy(alpha = 0.16f),
                    radius = minD * 0.47f,
                    center = Offset(cx, cy)
                )
                drawCourtBanner(card.courtRank!!, cx, cy - size.height * 0.36f, minD * 0.24f, accent)
            }
            val scale = if (isCourt) 0.80f else 1.0f
            val oy = cy + if (isCourt) size.height * 0.04f else 0f
            if (cardStyle == CardStyle.FRENCH_PLUS) {
                val fr = minOf(size.width * 0.40f, size.height * 0.32f) * scale
                when (card.suit) {
                    Suit.DENARI -> drawFrenchDiamond(cx, oy, fr, accent)
                    Suit.COPPE -> drawFrenchHeart(cx, oy, fr, accent)
                    Suit.SPADE -> drawFrenchSpade(cx, oy, fr, accent)
                    Suit.BASTONI -> drawFrenchClub(cx, oy, fr, accent)
                    Suit.TRIONFI -> Unit
                }
            } else {
                when (card.suit) {
                    Suit.DENARI -> drawMamlukDenaro(cx, oy, minOf(size.width * 0.45f, size.height * 0.34f) * scale)
                    Suit.COPPE -> drawMamlukCoppa(cx, oy, tallR * 0.86f * scale)
                    Suit.SPADE -> drawMamlukScimitar(cx, oy, tallR * 0.96f * scale)
                    Suit.BASTONI -> drawSmoothPoloBaton(cx, oy, tallR * 0.96f * scale)
                    Suit.TRIONFI -> Unit
                }
            }
        }
    }
}

private fun DrawScope.drawMiniSuitEmblem(
    suit: Suit,
    cardStyle: CardStyle,
    cx: Float,
    cy: Float,
    r: Float
) {
    val accent = suitAccentColor(suit, cardStyle)
    if (cardStyle == CardStyle.FRENCH_PLUS) {
        when (suit) {
            Suit.DENARI -> drawFrenchDiamond(cx, cy, r, accent)
            Suit.COPPE -> drawFrenchHeart(cx, cy, r, accent)
            Suit.SPADE -> drawFrenchSpade(cx, cy, r, accent)
            Suit.BASTONI -> drawFrenchClub(cx, cy, r, accent)
            Suit.TRIONFI -> Unit
        }
    } else {
        when (suit) {
            Suit.DENARI -> {
                drawCircle(BrassGold, radius = r, center = Offset(cx, cy))
                drawCircle(BolognaCrimson, radius = r * 0.45f, center = Offset(cx, cy))
            }
            Suit.COPPE -> drawMamlukCoppa(cx, cy, r)
            Suit.SPADE -> drawMamlukScimitar(cx, cy, r * 1.05f)
            Suit.BASTONI -> drawSmoothPoloBaton(cx, cy, r * 1.05f)
            Suit.TRIONFI -> Unit
        }
    }
}

// --- FRENCH+ CLASSIC SUITS (♥ ♦ ♠ ♣) ---

private fun DrawScope.drawFrenchDiamond(cx: Float, cy: Float, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + r * 0.72f, cy)
        lineTo(cx, cy + r)
        lineTo(cx - r * 0.72f, cy)
        close()
    }
    drawPath(p, color)
}

private fun DrawScope.drawFrenchHeart(cx: Float, cy: Float, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(cx, cy + r * 0.88f)
        cubicTo(cx - r * 1.05f, cy + r * 0.25f, cx - r * 1.02f, cy - r * 0.78f, cx, cy - r * 0.28f)
        cubicTo(cx + r * 1.02f, cy - r * 0.78f, cx + r * 1.05f, cy + r * 0.25f, cx, cy + r * 0.88f)
        close()
    }
    drawPath(p, color)
}

private fun DrawScope.drawFrenchSpade(cx: Float, cy: Float, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(cx, cy - r * 0.92f)
        cubicTo(cx - r * 1.02f, cy - r * 0.12f, cx - r * 0.98f, cy + r * 0.62f, cx - r * 0.12f, cy + r * 0.34f)
        lineTo(cx - r * 0.28f, cy + r * 0.86f)
        lineTo(cx + r * 0.28f, cy + r * 0.86f)
        lineTo(cx + r * 0.12f, cy + r * 0.34f)
        cubicTo(cx + r * 0.98f, cy + r * 0.62f, cx + r * 1.02f, cy - r * 0.12f, cx, cy - r * 0.92f)
        close()
    }
    drawPath(p, color)
}

private fun DrawScope.drawFrenchClub(cx: Float, cy: Float, r: Float, color: Color) {
    drawCircle(color, radius = r * 0.36f, center = Offset(cx, cy - r * 0.42f))
    drawCircle(color, radius = r * 0.36f, center = Offset(cx - r * 0.38f, cy + r * 0.08f))
    drawCircle(color, radius = r * 0.36f, center = Offset(cx + r * 0.38f, cy + r * 0.08f))
    val stem = Path().apply {
        moveTo(cx, cy + r * 0.05f)
        lineTo(cx - r * 0.26f, cy + r * 0.86f)
        lineTo(cx + r * 0.26f, cy + r * 0.86f)
        close()
    }
    drawPath(stem, color)
}

// --- ORNATE TRADITIONAL BOLOGNESE SUITS (SINGLE LARGE CENTERED EMBLEMS) ---

private fun DrawScope.drawMamlukDenaro(cx: Float, cy: Float, r: Float) {
    // Rich golden Bolognese coin medallion with beaded border & 12-ray sunburst rosette
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(BrassBright, BrassGold, Color(0xFF9F6B14)),
            center = Offset(cx - r * 0.2f, cy - r * 0.22f),
            radius = r * 1.25f
        ),
        radius = r,
        center = Offset(cx, cy)
    )
    drawCircle(SepiaInk, radius = r, center = Offset(cx, cy), style = Stroke(width = 1.6f))
    // Outer beaded pearl ring
    val beadCount = 16
    for (i in 0 until beadCount) {
        val a = i * (2.0 * Math.PI / beadCount)
        val bx = cx + (cos(a) * r * 0.86f).toFloat()
        val by = cy + (sin(a) * r * 0.86f).toFloat()
        drawCircle(SepiaInk.copy(alpha = 0.75f), radius = (r * 0.055f).coerceAtLeast(0.8f), center = Offset(bx, by))
    }
    drawCircle(IvoryStock, radius = r * 0.74f, center = Offset(cx, cy))
    drawCircle(BolognaCrimson, radius = r * 0.74f, center = Offset(cx, cy), style = Stroke(width = 1.4f))
    // 12-point crimson & gold compass rosette
    val star = Path()
    for (i in 0 until 24) {
        val a = i * Math.PI / 12.0 - Math.PI / 2.0
        val rad = if (i % 2 == 0) r * 0.68f else r * 0.29f
        val x = cx + (cos(a) * rad).toFloat()
        val y = cy + (sin(a) * rad).toFloat()
        if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
    }
    star.close()
    drawPath(star, BolognaCrimson)
    drawPath(star, SepiaInk, style = Stroke(width = 0.9f, join = StrokeJoin.Round))
    // Inner gilded floral ring & ivory boss
    drawCircle(BrassGold, radius = r * 0.30f, center = Offset(cx, cy))
    drawCircle(SepiaInk, radius = r * 0.30f, center = Offset(cx, cy), style = Stroke(width = 1.0f))
    drawCircle(IvoryStock, radius = r * 0.14f, center = Offset(cx, cy))
    drawCircle(BolognaCrimson, radius = r * 0.07f, center = Offset(cx, cy))
}

private fun DrawScope.drawMamlukCoppa(cx: Float, cy: Float, r: Float) {
    // Tall ornate Bolognese Renaissance chalice / standing goblet
    val bowlW = r * 0.56f
    val bowlTop = cy - r * 0.86f
    val bowlMid = cy - r * 0.12f
    val neckY = cy + r * 0.12f
    val baseY = cy + r * 0.88f

    // Decorative curved scroll ears on rim
    val leftEar = Path().apply {
        moveTo(cx - bowlW * 0.92f, bowlTop + r * 0.20f)
        cubicTo(cx - bowlW * 1.25f, bowlTop + r * 0.18f, cx - bowlW * 1.22f, bowlMid - r * 0.10f, cx - bowlW * 0.66f, bowlMid - r * 0.04f)
    }
    val rightEar = Path().apply {
        moveTo(cx + bowlW * 0.92f, bowlTop + r * 0.20f)
        cubicTo(cx + bowlW * 1.25f, bowlTop + r * 0.18f, cx + bowlW * 1.22f, bowlMid - r * 0.10f, cx + bowlW * 0.66f, bowlMid - r * 0.04f)
    }
    drawPath(leftEar, BrassGold, style = Stroke(width = (r * 0.09f).coerceAtLeast(1.4f), cap = StrokeCap.Round))
    drawPath(rightEar, BrassGold, style = Stroke(width = (r * 0.09f).coerceAtLeast(1.4f), cap = StrokeCap.Round))

    // Main crimson & gold embossed bowl
    val cup = Path().apply {
        moveTo(cx - bowlW, bowlTop)
        lineTo(cx + bowlW, bowlTop)
        cubicTo(cx + bowlW * 0.98f, bowlMid + r * 0.04f, cx + r * 0.18f, neckY - r * 0.05f, cx + r * 0.11f, neckY)
        lineTo(cx + r * 0.11f, cy + r * 0.56f)
        cubicTo(cx + r * 0.28f, cy + r * 0.66f, cx + bowlW * 0.86f, cy + r * 0.72f, cx + bowlW * 0.86f, baseY)
        lineTo(cx - bowlW * 0.86f, baseY)
        cubicTo(cx - bowlW * 0.86f, cy + r * 0.72f, cx - r * 0.28f, cy + r * 0.66f, cx - r * 0.11f, cy + r * 0.56f)
        lineTo(cx - r * 0.11f, neckY)
        cubicTo(cx - r * 0.18f, neckY - r * 0.05f, cx - bowlW * 0.98f, bowlMid + r * 0.04f, cx - bowlW, bowlTop)
        close()
    }
    drawPath(
        cup,
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFF7B1B1B), BolognaCrimson, Color(0xFFC43A32), BolognaCrimson, Color(0xFF6B1717)),
            startX = cx - bowlW,
            endX = cx + bowlW
        )
    )
    drawPath(cup, SepiaInk, style = Stroke(width = 1.5f, join = StrokeJoin.Round))

    // Flared gilded rim & ornamental band
    drawRoundRect(
        color = BrassBright,
        topLeft = Offset(cx - bowlW * 1.04f, bowlTop - r * 0.05f),
        size = Size(bowlW * 2.08f, r * 0.13f),
        cornerRadius = CornerRadius(r * 0.06f, r * 0.06f)
    )
    drawRoundRect(
        color = SepiaInk,
        topLeft = Offset(cx - bowlW * 1.04f, bowlTop - r * 0.05f),
        size = Size(bowlW * 2.08f, r * 0.13f),
        cornerRadius = CornerRadius(r * 0.06f, r * 0.06f),
        style = Stroke(width = 1.1f)
    )
    // Vertical embossing ribs inside the bowl
    for (dx in listOf(-0.34f, 0f, 0.34f)) {
        drawLine(
            color = BrassGold.copy(alpha = 0.65f),
            start = Offset(cx + bowlW * dx, bowlTop + r * 0.14f),
            end = Offset(cx + bowlW * dx * 0.45f, bowlMid),
            strokeWidth = 1.1f,
            cap = StrokeCap.Round
        )
    }
    // Mid brass collar band
    drawLine(BrassBright, Offset(cx - bowlW * 0.80f, bowlTop + r * 0.30f), Offset(cx + bowlW * 0.80f, bowlTop + r * 0.30f), strokeWidth = 2.0f)
    // Sculpted baluster knop on the stem
    drawOval(
        color = BrassGold,
        topLeft = Offset(cx - r * 0.22f, cy + r * 0.24f),
        size = Size(r * 0.44f, r * 0.22f)
    )
    drawOval(
        color = SepiaInk,
        topLeft = Offset(cx - r * 0.22f, cy + r * 0.24f),
        size = Size(r * 0.44f, r * 0.22f),
        style = Stroke(width = 1.1f)
    )
    // Domed base trim
    drawLine(BrassBright, Offset(cx - bowlW * 0.80f, baseY - r * 0.07f), Offset(cx + bowlW * 0.80f, baseY - r * 0.07f), strokeWidth = 2.0f)
}

private fun DrawScope.drawMamlukScimitar(cx: Float, cy: Float, r: Float) {
    // Tall ornate ceremonial Bolognese curved sword / scimitar
    rotate(degrees = 12f, pivot = Offset(cx, cy)) {
        val blade = Path().apply {
            moveTo(cx + r * 0.12f, cy - r * 0.96f)
            cubicTo(cx - r * 0.34f, cy - r * 0.48f, cx - r * 0.32f, cy + r * 0.02f, cx - r * 0.08f, cy + r * 0.34f)
            lineTo(cx + r * 0.18f, cy + r * 0.34f)
            cubicTo(cx - r * 0.02f, cy + r * 0.02f, cx + r * 0.04f, cy - r * 0.48f, cx + r * 0.12f, cy - r * 0.96f)
            close()
        }
        drawPath(
            blade,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF607082), Color(0xFFB7C4D1), SteelSword),
                startX = cx - r * 0.30f,
                endX = cx + r * 0.20f
            )
        )
        drawPath(blade, SepiaInk, style = Stroke(width = 1.5f, join = StrokeJoin.Round))

        // Engraved central fuller line along blade spine
        val fuller = Path().apply {
            moveTo(cx + r * 0.08f, cy - r * 0.72f)
            quadraticTo(cx - r * 0.12f, cy - r * 0.20f, cx + r * 0.05f, cy + r * 0.26f)
        }
        drawPath(fuller, IvoryStock.copy(alpha = 0.72f), style = Stroke(width = 1.2f, cap = StrokeCap.Round))

        // Ornate S-curved brass crossguard with quillon finials
        val guard = Path().apply {
            moveTo(cx - r * 0.38f, cy + r * 0.26f)
            cubicTo(cx - r * 0.24f, cy + r * 0.38f, cx + r * 0.28f, cy + r * 0.30f, cx + r * 0.42f, cy + r * 0.40f)
        }
        drawPath(guard, SepiaInk, style = Stroke(width = 5.4f, cap = StrokeCap.Round))
        drawPath(guard, BrassGold, style = Stroke(width = 3.2f, cap = StrokeCap.Round))
        drawCircle(BrassBright, radius = r * 0.09f, center = Offset(cx - r * 0.38f, cy + r * 0.26f))
        drawCircle(BrassBright, radius = r * 0.09f, center = Offset(cx + r * 0.42f, cy + r * 0.40f))

        // Wrapped wine-velvet grip
        drawLine(SepiaInk, Offset(cx + r * 0.05f, cy + r * 0.35f), Offset(cx + r * 0.05f, cy + r * 0.80f), strokeWidth = 6.2f)
        drawLine(WineVelvet, Offset(cx + r * 0.05f, cy + r * 0.35f), Offset(cx + r * 0.05f, cy + r * 0.80f), strokeWidth = 4.2f)
        for (y in listOf(0.45f, 0.56f, 0.67f)) {
            drawLine(BrassGold, Offset(cx - r * 0.03f, cy + r * y), Offset(cx + r * 0.13f, cy + r * (y + 0.05f)), strokeWidth = 1.2f)
        }

        // Fluted brass pommel
        drawCircle(BrassGold, radius = r * 0.15f, center = Offset(cx + r * 0.05f, cy + r * 0.86f))
        drawCircle(SepiaInk, radius = r * 0.15f, center = Offset(cx + r * 0.05f, cy + r * 0.86f), style = Stroke(width = 1.2f))
        drawCircle(BrassBright, radius = r * 0.06f, center = Offset(cx + r * 0.02f, cy + r * 0.83f))
    }
}

private fun DrawScope.drawSmoothPoloBaton(cx: Float, cy: Float, r: Float) {
    // Authentic Bolognese "Bastone": TALL, STRAIGHT, SMOOTH ceremonial shaft (ZERO knots!)
    rotate(degrees = -12f, pivot = Offset(cx, cy)) {
        val topW = r * 0.17f
        val botW = r * 0.14f
        val shaft = Path().apply {
            moveTo(cx - botW, cy + r * 0.82f)
            lineTo(cx + botW, cy + r * 0.82f)
            lineTo(cx + topW, cy - r * 0.82f)
            quadraticTo(cx, cy - r * 0.96f, cx - topW, cy - r * 0.82f)
            close()
        }
        drawPath(
            shaft,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF33472A), OliveBaton, Color(0xFF7B9459), OliveBaton, Color(0xFF283721)),
                startX = cx - topW,
                endX = cx + topW
            )
        )
        drawPath(shaft, SepiaInk, style = Stroke(width = 1.5f, join = StrokeJoin.Round))

        // Rounded brass finial caps at both ends
        drawOval(
            color = BrassGold,
            topLeft = Offset(cx - botW * 1.18f, cy + r * 0.78f),
            size = Size(botW * 2.36f, r * 0.16f)
        )
        drawOval(
            color = SepiaInk,
            topLeft = Offset(cx - botW * 1.18f, cy + r * 0.78f),
            size = Size(botW * 2.36f, r * 0.16f),
            style = Stroke(width = 1.1f)
        )
        drawOval(
            color = BrassBright,
            topLeft = Offset(cx - topW * 1.18f, cy - r * 0.94f),
            size = Size(topW * 2.36f, r * 0.18f)
        )
        drawOval(
            color = SepiaInk,
            topLeft = Offset(cx - topW * 1.18f, cy - r * 0.94f),
            size = Size(topW * 2.36f, r * 0.18f),
            style = Stroke(width = 1.1f)
        )

        // Three sculpted double-ring gilded ceremonial ferrules (smooth shaft, no knots/leaves)
        for ((yFrac, wFrac) in listOf(-0.46f to 0.175f, 0f to 0.165f, 0.46f to 0.155f)) {
            val y = cy + r * yFrac
            val hw = r * wFrac * 1.12f
            drawLine(SepiaInk, Offset(cx - hw, y - 2.2f), Offset(cx + hw, y - 2.2f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(BrassBright, Offset(cx - hw, y - 2.2f), Offset(cx + hw, y - 2.2f), strokeWidth = 1.4f, cap = StrokeCap.Round)
            drawLine(SepiaInk, Offset(cx - hw, y + 2.2f), Offset(cx + hw, y + 2.2f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(BrassGold, Offset(cx - hw, y + 2.2f), Offset(cx + hw, y + 2.2f), strokeWidth = 1.4f, cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawCourtBanner(rank: CourtRank, cx: Float, cy: Float, w: Float, color: Color) {
    when (rank) {
        CourtRank.RE -> {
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
            drawPath(p, SepiaInk, style = Stroke(width = 1.4f, join = StrokeJoin.Round))
        }
        CourtRank.REGINA -> {
            val p = Path().apply {
                moveTo(cx - w * 0.85f, cy + w * 0.25f)
                lineTo(cx - w * 0.5f, cy - w * 0.35f)
                lineTo(cx, cy - w * 0.05f)
                lineTo(cx + w * 0.5f, cy - w * 0.35f)
                lineTo(cx + w * 0.85f, cy + w * 0.25f)
                close()
            }
            drawPath(p, color.copy(alpha = 0.85f))
            drawPath(p, SepiaInk, style = Stroke(width = 1.2f))
            drawCircle(BrassBright, radius = w * 0.18f, center = Offset(cx, cy - w * 0.18f))
        }
        CourtRank.CAVALLO -> {
            val p = Path().apply {
                moveTo(cx - w * 0.7f, cy + w * 0.15f)
                lineTo(cx, cy - w * 0.45f)
                lineTo(cx + w * 0.7f, cy + w * 0.15f)
            }
            drawPath(p, color, style = Stroke(width = 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawCircle(BrassGold, radius = w * 0.16f, center = Offset(cx, cy + w * 0.10f))
        }
        CourtRank.FANTE -> {
            drawLine(
                color = color,
                start = Offset(cx - w * 0.4f, cy + w * 0.2f),
                end = Offset(cx + w * 0.4f, cy - w * 0.25f),
                strokeWidth = 2.0f,
                cap = StrokeCap.Round
            )
            drawCircle(BrassGold, radius = w * 0.18f, center = Offset(cx + w * 0.4f, cy - w * 0.25f))
        }
        else -> Unit
    }
}

private fun DrawScope.drawTrionfoEmblem(
    kind: TrionfoKind,
    cx: Float,
    cy: Float,
    r: Float,
    cardStyle: CardStyle
) {
    val bgTint = when (kind) {
        TrionfoKind.ANGELO, TrionfoKind.SOLE -> BrassGold.copy(alpha = 0.30f)
        TrionfoKind.MONDO, TrionfoKind.STELLA, TrionfoKind.LUNA -> TrionfoIndigo.copy(alpha = 0.18f)
        TrionfoKind.MATTO -> BolognaCrimson.copy(alpha = 0.18f)
        TrionfoKind.BEGATO -> BrassGold.copy(alpha = 0.22f)
        TrionfoKind.MORO_1, TrionfoKind.MORO_2, TrionfoKind.MORO_3, TrionfoKind.MORO_4 -> WineVelvet.copy(alpha = 0.18f)
        else -> if (cardStyle == CardStyle.FRENCH_PLUS) Color(0xFF4B6352).copy(alpha = 0.16f) else TrionfoPurple.copy(alpha = 0.16f)
    }
    if (cardStyle == CardStyle.FRENCH_PLUS) {
        // Bold clean French-Tarot arched cartouche
        drawRoundRect(
            color = bgTint,
            topLeft = Offset(cx - r * 0.90f, cy - r * 1.15f),
            size = Size(r * 1.80f, r * 2.30f),
            cornerRadius = CornerRadius(r * 0.50f, r * 0.50f)
        )
        drawRoundRect(
            color = TrionfoIndigo.copy(alpha = 0.55f),
            topLeft = Offset(cx - r * 0.90f, cy - r * 1.15f),
            size = Size(r * 1.80f, r * 2.30f),
            cornerRadius = CornerRadius(r * 0.50f, r * 0.50f),
            style = Stroke(width = 1.2f)
        )
    } else {
        drawOval(bgTint, topLeft = Offset(cx - r * 0.92f, cy - r * 1.15f), size = Size(r * 1.84f, r * 2.30f))
        drawOval(
            BrassDark.copy(alpha = 0.65f),
            topLeft = Offset(cx - r * 0.92f, cy - r * 1.15f),
            size = Size(r * 1.84f, r * 2.30f),
            style = Stroke(width = 1.2f)
        )
    }

    when (kind) {
        TrionfoKind.ANGELO -> {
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
            drawLine(SepiaInk, Offset(cx, cy - r * 0.15f), Offset(cx, cy + r * 0.75f), strokeWidth = 2.8f)
            drawLine(BrassBright, Offset(cx - r * 0.4f, cy + r * 0.15f), Offset(cx + r * 0.55f, cy - r * 0.25f), strokeWidth = 2.4f)
        }
        TrionfoKind.MONDO -> {
            drawCircle(TrionfoIndigo, radius = r * 0.55f, center = Offset(cx, cy))
            drawCircle(BrassGold, radius = r * 0.72f, center = Offset(cx, cy), style = Stroke(width = 2.4f))
            drawLine(IvoryStock, Offset(cx - r * 0.52f, cy), Offset(cx + r * 0.52f, cy), strokeWidth = 1.4f)
            drawLine(IvoryStock, Offset(cx, cy - r * 0.52f), Offset(cx, cy + r * 0.52f), strokeWidth = 1.4f)
            drawOval(IvoryStock, topLeft = Offset(cx - r * 0.28f, cy - r * 0.52f), size = Size(r * 0.56f, r * 1.04f), style = Stroke(width = 1.2f))
        }
        TrionfoKind.SOLE -> {
            for (i in 0 until 12) {
                val a = i * Math.PI / 6.0
                drawLine(
                    BrassGold,
                    Offset(cx + (cos(a) * r * 0.46f).toFloat(), cy + (sin(a) * r * 0.46f).toFloat()),
                    Offset(cx + (cos(a) * r * 0.86f).toFloat(), cy + (sin(a) * r * 0.86f).toFloat()),
                    strokeWidth = if (i % 2 == 0) 2.6f else 1.6f,
                    cap = StrokeCap.Round
                )
            }
            drawCircle(BrassBright, radius = r * 0.44f, center = Offset(cx, cy))
            drawCircle(SepiaInk, radius = r * 0.44f, center = Offset(cx, cy), style = Stroke(width = 1.3f))
            drawCircle(SepiaInk, radius = r * 0.06f, center = Offset(cx - r * 0.14f, cy - r * 0.08f))
            drawCircle(SepiaInk, radius = r * 0.06f, center = Offset(cx + r * 0.14f, cy - r * 0.08f))
        }
        TrionfoKind.LUNA -> {
            drawCircle(BrassGold, radius = r * 0.62f, center = Offset(cx, cy))
            drawCircle(IvoryAged, radius = r * 0.50f, center = Offset(cx + r * 0.24f, cy - r * 0.14f))
            drawCircle(TrionfoIndigo, radius = r * 0.10f, center = Offset(cx + r * 0.34f, cy - r * 0.30f))
            drawCircle(TrionfoIndigo, radius = r * 0.08f, center = Offset(cx + r * 0.48f, cy + r * 0.08f))
        }
        TrionfoKind.STELLA -> {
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
            drawRect(SteelSword, topLeft = Offset(cx - r * 0.34f, cy - r * 0.45f), size = Size(r * 0.68f, r * 1.15f))
            drawRect(SepiaInk, topLeft = Offset(cx - r * 0.34f, cy - r * 0.45f), size = Size(r * 0.68f, r * 1.15f), style = Stroke(width = 1.3f))
            val bolt = Path().apply {
                moveTo(cx + r * 0.46f, cy - r * 0.85f)
                lineTo(cx, cy - r * 0.15f)
                lineTo(cx + r * 0.25f, cy - r * 0.05f)
                lineTo(cx - r * 0.28f, cy + r * 0.58f)
            }
            drawPath(bolt, BrassBright, style = Stroke(width = 3.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(bolt, BolognaCrimson, style = Stroke(width = 1.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        TrionfoKind.MATTO -> {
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
            drawLine(OliveBaton, Offset(cx - r * 0.58f, cy + r * 0.55f), Offset(cx + r * 0.58f, cy - r * 0.55f), strokeWidth = 3.8f, cap = StrokeCap.Round)
            drawCircle(BrassBright, radius = r * 0.18f, center = Offset(cx + r * 0.58f, cy - r * 0.55f))
            drawCircle(SepiaInk, radius = r * 0.18f, center = Offset(cx + r * 0.58f, cy - r * 0.55f), style = Stroke(width = 1.2f))
            drawRect(SepiaMuted, topLeft = Offset(cx - r * 0.62f, cy + r * 0.22f), size = Size(r * 1.24f, r * 0.22f))
            drawCircle(BolognaCrimson, radius = r * 0.15f, center = Offset(cx - r * 0.32f, cy + r * 0.08f))
            drawCircle(BrassGold, radius = r * 0.15f, center = Offset(cx + r * 0.16f, cy + r * 0.08f))
        }
        TrionfoKind.MORO_1, TrionfoKind.MORO_2, TrionfoKind.MORO_3, TrionfoKind.MORO_4 -> {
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
                style = Stroke(width = 2.2f)
            )
        }
        TrionfoKind.RUOTA -> {
            drawCircle(BrassGold, radius = r * 0.62f, center = Offset(cx, cy), style = Stroke(width = 2.8f))
            drawCircle(SepiaInk, radius = r * 0.62f, center = Offset(cx, cy), style = Stroke(width = 1.2f))
            for (i in 0 until 6) {
                val a = i * Math.PI / 3.0
                drawLine(SepiaInk, Offset(cx, cy), Offset(cx + (cos(a) * r * 0.60f).toFloat(), cy + (sin(a) * r * 0.60f).toFloat()), strokeWidth = 1.5f)
            }
            drawCircle(BolognaCrimson, radius = r * 0.16f, center = Offset(cx, cy))
        }
        TrionfoKind.GIUSTIZIA -> {
            drawLine(SepiaInk, Offset(cx, cy - r * 0.62f), Offset(cx, cy + r * 0.68f), strokeWidth = 2.4f)
            drawLine(BrassGold, Offset(cx - r * 0.64f, cy - r * 0.38f), Offset(cx + r * 0.64f, cy - r * 0.38f), strokeWidth = 2.8f)
            drawLine(SepiaInk, Offset(cx - r * 0.64f, cy - r * 0.38f), Offset(cx - r * 0.64f, cy + r * 0.16f), strokeWidth = 1.4f)
            drawLine(SepiaInk, Offset(cx + r * 0.64f, cy - r * 0.38f), Offset(cx + r * 0.64f, cy + r * 0.16f), strokeWidth = 1.4f)
            drawCircle(BrassGold, radius = r * 0.22f, center = Offset(cx - r * 0.64f, cy + r * 0.20f))
            drawCircle(BrassGold, radius = r * 0.22f, center = Offset(cx + r * 0.64f, cy + r * 0.20f))
        }
        TrionfoKind.VECCHIO -> {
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
            drawPath(top, SepiaInk, style = Stroke(width = 1.4f))
            drawPath(bot, SepiaInk, style = Stroke(width = 1.4f))
        }
        TrionfoKind.AMORE -> {
            drawFrenchHeart(cx, cy, r * 0.68f, BolognaCrimson)
            drawLine(BrassBright, Offset(cx - r * 0.72f, cy - r * 0.50f), Offset(cx + r * 0.72f, cy + r * 0.44f), strokeWidth = 2.4f, cap = StrokeCap.Round)
        }
        TrionfoKind.MORTE -> {
            drawLine(SepiaInk, Offset(cx - r * 0.48f, cy + r * 0.70f), Offset(cx + r * 0.36f, cy - r * 0.60f), strokeWidth = 2.8f, cap = StrokeCap.Round)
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
            drawLine(BolognaCrimson, Offset(cx, cy - r * 0.66f), Offset(cx, cy + r * 0.72f), strokeWidth = 2.8f)
            val fork = Path().apply {
                moveTo(cx - r * 0.44f, cy - r * 0.62f)
                quadraticTo(cx - r * 0.44f, cy - r * 0.08f, cx, cy - r * 0.08f)
                quadraticTo(cx + r * 0.44f, cy - r * 0.08f, cx + r * 0.44f, cy - r * 0.62f)
            }
            drawPath(fork, BolognaCrimson, style = Stroke(width = 2.8f, cap = StrokeCap.Round))
        }
        else -> {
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
