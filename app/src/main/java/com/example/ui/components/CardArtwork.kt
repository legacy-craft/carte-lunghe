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
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.widthIn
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
    else IvoryAged to SepiaInk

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
                // 1. TRUE CENTER single large emblem with clean margin below corner index and above banner
                CardEmblemCanvas(
                    card = card,
                    cardStyle = cardStyle,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = if (compact) 7.dp else 9.dp, bottom = if (compact) 5.dp else 7.dp)
                        .fillMaxWidth(0.88f)
                        .fillMaxHeight(0.68f)
                )

                // 2. Top-left stacked corner index + mini suit icon (ALWAYS visible when half-overlapped!)
                val cornerLabel = card.shortCornerLabel
                val isWordCorner = cornerLabel.length >= 4
                val isTwoDigitCorner = cornerLabel.length in 2..3
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = if (compact) 3.dp else 3.5.dp, top = if (compact) 2.5.dp else 3.dp)
                        .then(
                            if (isWordCorner) Modifier
                            else Modifier.widthIn(min = if (compact) 11.dp else 13.dp)
                        ),
                    horizontalAlignment = if (isWordCorner) Alignment.Start else Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (compact) 1.dp else 1.5.dp)
                ) {
                    if (cornerLabel.isNotEmpty()) {
                        val cornerFontSize = when {
                            cornerLabel.length >= 6 -> if (compact) 5.4.sp else 6.2.sp
                            cornerLabel.length >= 5 -> if (compact) 5.9.sp else 6.8.sp
                            isWordCorner -> if (compact) 6.3.sp else 7.2.sp
                            isTwoDigitCorner -> if (compact) 7.8.sp else 9.4.sp
                            compact -> 10.sp
                            else -> 11.5.sp
                        }
                        Text(
                            text = cornerLabel,
                            color = if (isTrionfo) bannerBg else accent,
                            style = TextStyle(
                                fontFamily = DisplaySerif,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = cornerFontSize,
                                lineHeight = cornerFontSize,
                                letterSpacing = when {
                                    isWordCorner -> (-0.15).sp
                                    isTwoDigitCorner -> (-0.35).sp
                                    else -> 0.sp
                                },
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    if (!isTrionfo) {
                        Canvas(modifier = Modifier.size(if (compact) 7.dp else 8.5.dp)) {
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
                                .padding(start = if (isWordCorner) 1.dp else 0.dp)
                                .size(if (compact) 4.8.dp else 5.8.dp)
                                .clip(CircleShape)
                                .background(if (card.isMatto) Color(0xFF8F2424) else BrassBright)
                                .border(0.6.dp, SepiaInk, CircleShape)
                        )
                    }
                }

                // 3. Prominent bottom banner strip (anchored cleanly at bottom, full words without abbreviations)
                val bottomName = when {
                    card.isMoro -> "MORO"
                    isTrionfo -> card.traditionalName.uppercase()
                    card.courtRank == CourtRank.RE -> "RE"
                    card.courtRank == CourtRank.REGINA -> "REGINA"
                    card.courtRank == CourtRank.CAVALLO -> "CAVALIERE"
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
                        bottomName.length >= 10 -> 4.5.sp
                        bottomName.length >= 9 -> 4.8.sp
                        bottomName.length >= 8 -> 5.2.sp
                        bottomName.length >= 7 -> 5.6.sp
                        else -> 6.3.sp
                    }
                } else {
                    when {
                        bottomName.length >= 10 -> 5.8.sp
                        bottomName.length >= 9 -> 6.2.sp
                        bottomName.length >= 8 -> 6.8.sp
                        else -> 7.6.sp
                    }
                }
                val bannerLetterSpacing = if (compact && bottomName.length >= 8) (-0.25).sp else if (compact && bottomName.length >= 7) (-0.12).sp else 0.10.sp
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
                if (dimmed) {
                    // Subtle solid-card dimming scrim so wood grain never bleeds through
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF2B1C12).copy(alpha = 0.24f))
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
            val scale = 0.80f
            val oy = if (isCourt) cy + size.height * 0.04f else cy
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
                    Suit.COPPE -> drawMamlukCoppa(cx, oy, tallR * 0.88f * scale, detailed = true)
                    Suit.SPADE -> drawMamlukScimitar(cx, oy, tallR * 0.96f * scale, detailed = true)
                    Suit.BASTONI -> drawSmoothPoloBaton(cx, oy, tallR * 0.96f * scale, detailed = true)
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
                drawCircle(Color(0xFF2E5470), radius = r * 0.68f, center = Offset(cx, cy), style = Stroke(width = 1.0f))
                drawCircle(BolognaCrimson, radius = r * 0.44f, center = Offset(cx, cy))
            }
            Suit.COPPE -> drawMamlukCoppa(cx, cy, r * 1.02f, detailed = false)
            Suit.SPADE -> drawMamlukScimitar(cx, cy, r * 1.12f, detailed = false)
            Suit.BASTONI -> drawSmoothPoloBaton(cx, cy, r * 1.12f, detailed = false)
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

// --- AUTHENTIC BOLOGNESE TAROCCHINO SUITS (ORIGINAL VECTOR STYLIZATION) ---
// Palette inspired by historical Bolognese woodblock decks: crimson, slate-blue, antique gold & olive green.

private val BoloBlue = Color(0xFF2E5470)
private val BoloBlueLight = Color(0xFF5D8AA8)
private val BoloGreen = Color(0xFF3E6B42)

private fun DrawScope.drawMamlukDenaro(cx: Float, cy: Float, r: Float) {
    // Authentic Bolognese coin: antique gold disk, slate-blue & crimson concentric rings, 8-point sunburst rosette
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(BrassBright, BrassGold, Color(0xFF9F6B14)),
            center = Offset(cx - r * 0.18f, cy - r * 0.22f),
            radius = r * 1.25f
        ),
        radius = r,
        center = Offset(cx, cy)
    )
    drawCircle(SepiaInk, radius = r, center = Offset(cx, cy), style = Stroke(width = 1.6f))
    // Outer slate-blue beaded ring (echoing Bolognese coins on court cards)
    drawCircle(BoloBlue, radius = r * 0.84f, center = Offset(cx, cy), style = Stroke(width = (r * 0.14f).coerceAtLeast(1.4f)))
    val beadCount = 12
    for (i in 0 until beadCount) {
        val a = i * (2.0 * Math.PI / beadCount)
        val bx = cx + (cos(a) * r * 0.84f).toFloat()
        val by = cy + (sin(a) * r * 0.84f).toFloat()
        drawCircle(IvoryStock, radius = (r * 0.048f).coerceAtLeast(0.7f), center = Offset(bx, by))
    }
    // Inner ivory field + crimson ring
    drawCircle(IvoryStock, radius = r * 0.68f, center = Offset(cx, cy))
    drawCircle(BolognaCrimson, radius = r * 0.68f, center = Offset(cx, cy), style = Stroke(width = (r * 0.10f).coerceAtLeast(1.2f)))
    // 8-point Bolognese crimson & gold compass star (Stella-inspired)
    val star = Path()
    for (i in 0 until 16) {
        val a = i * Math.PI / 8.0 - Math.PI / 2.0
        val rad = if (i % 2 == 0) r * 0.60f else r * 0.26f
        val x = cx + (cos(a) * rad).toFloat()
        val y = cy + (sin(a) * rad).toFloat()
        if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
    }
    star.close()
    drawPath(star, BolognaCrimson)
    drawPath(star, SepiaInk, style = Stroke(width = 0.9f, join = StrokeJoin.Round))
    // Central gilded rosette boss
    drawCircle(BrassBright, radius = r * 0.28f, center = Offset(cx, cy))
    drawCircle(SepiaInk, radius = r * 0.28f, center = Offset(cx, cy), style = Stroke(width = 1.0f))
    drawCircle(BoloBlue, radius = r * 0.12f, center = Offset(cx, cy))
}

private fun DrawScope.drawMamlukCoppa(cx: Float, cy: Float, r: Float, detailed: Boolean = true) {
    // Authentic Bolognese crimson-and-gold Renaissance chalice flanked by subtle olive-green sprigs
    val bowlW = r * 0.56f
    val bowlTop = cy - r * 0.72f
    val bowlMid = cy - r * 0.08f
    val neckY = cy + r * 0.16f
    val baseY = cy + r * 0.86f

    if (detailed) {
        // Subtle green Bolognese laurel sprigs framing the pedestal
        for (dir in listOf(-1f, 1f)) {
            val sprig = Path().apply {
                moveTo(cx + dir * r * 0.18f, cy + r * 0.42f)
                quadraticTo(cx + dir * r * 0.62f, cy + r * 0.24f, cx + dir * r * 0.70f, cy - r * 0.12f)
            }
            drawPath(sprig, BoloGreen, style = Stroke(width = (r * 0.06f).coerceAtLeast(1.1f), cap = StrokeCap.Round))
            // Two tiny paired leaves on each side
            drawOval(
                color = BoloGreen,
                topLeft = Offset(cx + dir * r * 0.50f - r * 0.09f, cy + r * 0.10f),
                size = Size(r * 0.18f, r * 0.10f)
            )
            drawOval(
                color = BoloGreen,
                topLeft = Offset(cx + dir * r * 0.60f - r * 0.08f, cy - r * 0.14f),
                size = Size(r * 0.16f, r * 0.09f)
            )
        }
        // Ornate gilded crown/crest hovering slightly above the rim (like the historic Ace of Cups)
        val crestY = bowlTop - r * 0.12f
        val crest = Path().apply {
            moveTo(cx - bowlW * 0.84f, crestY + r * 0.10f)
            lineTo(cx - bowlW * 0.72f, crestY - r * 0.10f)
            lineTo(cx - bowlW * 0.32f, crestY + r * 0.02f)
            lineTo(cx, crestY - r * 0.16f)
            lineTo(cx + bowlW * 0.32f, crestY + r * 0.02f)
            lineTo(cx + bowlW * 0.72f, crestY - r * 0.10f)
            lineTo(cx + bowlW * 0.84f, crestY + r * 0.10f)
            close()
        }
        drawPath(crest, BrassBright)
        drawPath(crest, SepiaInk, style = Stroke(width = 1.0f, join = StrokeJoin.Round))
    }

    // Main crimson & gold chalice body
    val cup = Path().apply {
        moveTo(cx - bowlW, bowlTop)
        lineTo(cx + bowlW, bowlTop)
        cubicTo(cx + bowlW * 0.96f, bowlMid + r * 0.04f, cx + r * 0.22f, neckY - r * 0.05f, cx + r * 0.13f, neckY)
        lineTo(cx + r * 0.13f, cy + r * 0.56f)
        cubicTo(cx + r * 0.30f, cy + r * 0.65f, cx + bowlW * 0.88f, cy + r * 0.72f, cx + bowlW * 0.88f, baseY)
        lineTo(cx - bowlW * 0.88f, baseY)
        cubicTo(cx - bowlW * 0.88f, cy + r * 0.72f, cx - r * 0.30f, cy + r * 0.65f, cx - r * 0.13f, cy + r * 0.56f)
        lineTo(cx - r * 0.13f, neckY)
        cubicTo(cx - r * 0.22f, neckY - r * 0.05f, cx - bowlW * 0.96f, bowlMid + r * 0.04f, cx - bowlW, bowlTop)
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
    drawPath(cup, SepiaInk, style = Stroke(width = if (detailed) 1.5f else 0.9f, join = StrokeJoin.Round))

    // Flared gilded rim
    drawRoundRect(
        color = BrassBright,
        topLeft = Offset(cx - bowlW * 1.04f, bowlTop - r * 0.04f),
        size = Size(bowlW * 2.08f, r * 0.12f),
        cornerRadius = CornerRadius(r * 0.05f, r * 0.05f)
    )
    drawRoundRect(
        color = SepiaInk,
        topLeft = Offset(cx - bowlW * 1.04f, bowlTop - r * 0.04f),
        size = Size(bowlW * 2.08f, r * 0.12f),
        cornerRadius = CornerRadius(r * 0.05f, r * 0.05f),
        style = Stroke(width = if (detailed) 1.0f else 0.6f)
    )
    if (detailed) {
        // Slate-blue & gold heraldic collar across the bowl
        drawRect(
            color = BoloBlue,
            topLeft = Offset(cx - bowlW * 0.86f, bowlTop + r * 0.22f),
            size = Size(bowlW * 1.72f, r * 0.12f)
        )
        drawLine(BrassBright, Offset(cx - bowlW * 0.86f, bowlTop + r * 0.22f), Offset(cx + bowlW * 0.86f, bowlTop + r * 0.22f), strokeWidth = 1.4f)
        drawLine(BrassBright, Offset(cx - bowlW * 0.86f, bowlTop + r * 0.34f), Offset(cx + bowlW * 0.86f, bowlTop + r * 0.34f), strokeWidth = 1.4f)
        // Golden baluster knop on the stem
        drawOval(
            color = BrassGold,
            topLeft = Offset(cx - r * 0.24f, cy + r * 0.28f),
            size = Size(r * 0.48f, r * 0.22f)
        )
        drawOval(
            color = SepiaInk,
            topLeft = Offset(cx - r * 0.24f, cy + r * 0.28f),
            size = Size(r * 0.48f, r * 0.22f),
            style = Stroke(width = 1.0f)
        )
        // Domed base trim
        drawLine(BrassBright, Offset(cx - bowlW * 0.80f, baseY - r * 0.07f), Offset(cx + bowlW * 0.80f, baseY - r * 0.07f), strokeWidth = 1.8f)
    }
}

private fun DrawScope.drawMamlukScimitar(cx: Float, cy: Float, r: Float, detailed: Boolean = true) {
    if (!detailed) {
        // Crisp mini sword icon for corner index readability
        rotate(degrees = 14f, pivot = Offset(cx, cy)) {
            val b = Path().apply {
                moveTo(cx, cy - r * 0.92f)
                lineTo(cx + r * 0.16f, cy + r * 0.22f)
                lineTo(cx - r * 0.16f, cy + r * 0.22f)
                close()
            }
            drawPath(b, BoloBlue)
            drawLine(BolognaCrimson, Offset(cx - r * 0.42f, cy + r * 0.26f), Offset(cx + r * 0.42f, cy + r * 0.26f), strokeWidth = 1.6f, cap = StrokeCap.Round)
            drawLine(SepiaInk, Offset(cx, cy + r * 0.26f), Offset(cx, cy + r * 0.82f), strokeWidth = 1.6f, cap = StrokeCap.Round)
        }
        return
    }

    // Authentic Bolognese Spade motif: symmetrical blue-and-crimson curved double arches
    // crowned by an ornate central collar & a crisp double-pointed vertical blade for instant clarity.
    val arcR = r * 0.34f
    val topCenterY = cy - r * 0.56f
    val botCenterY = cy + r * 0.56f
    val ringStroke = (r * 0.15f).coerceAtLeast(3.0f)

    for (yc in listOf(topCenterY, botCenterY)) {
        drawCircle(SepiaInk, radius = arcR, center = Offset(cx, yc), style = Stroke(width = ringStroke + 1.8f))
        drawCircle(BoloBlue, radius = arcR, center = Offset(cx, yc), style = Stroke(width = ringStroke))
        // Characteristic crimson heraldic bands on left, right, and outer crown of each ring
        drawArc(
            color = BolognaCrimson,
            startAngle = -20f,
            sweepAngle = 40f,
            useCenter = false,
            topLeft = Offset(cx - arcR, yc - arcR),
            size = Size(arcR * 2f, arcR * 2f),
            style = Stroke(width = ringStroke * 0.92f)
        )
        drawArc(
            color = BolognaCrimson,
            startAngle = 160f,
            sweepAngle = 40f,
            useCenter = false,
            topLeft = Offset(cx - arcR, yc - arcR),
            size = Size(arcR * 2f, arcR * 2f),
            style = Stroke(width = ringStroke * 0.92f)
        )
    }

    // Crisp central vertical steel-blue double-pointed Bolognese sword spine
    val blade = Path().apply {
        moveTo(cx, cy - r * 0.96f)
        lineTo(cx + r * 0.15f, cy - r * 0.62f)
        lineTo(cx + r * 0.15f, cy + r * 0.62f)
        lineTo(cx, cy + r * 0.96f)
        lineTo(cx - r * 0.15f, cy + r * 0.62f)
        lineTo(cx - r * 0.15f, cy - r * 0.62f)
        close()
    }
    drawPath(
        blade,
        brush = Brush.horizontalGradient(
            colors = listOf(BoloBlue, BoloBlueLight, IvoryStock, BoloBlueLight, BoloBlue),
            startX = cx - r * 0.15f,
            endX = cx + r * 0.15f
        )
    )
    drawPath(blade, SepiaInk, style = Stroke(width = 1.2f, join = StrokeJoin.Round))

    // Small olive-green laurel sprigs flanking the central collar
    for (dir in listOf(-1f, 1f)) {
        drawOval(
            color = BoloGreen,
            topLeft = Offset(cx + dir * r * 0.34f - r * 0.12f, cy - r * 0.24f),
            size = Size(r * 0.24f, r * 0.10f)
        )
        drawOval(
            color = BoloGreen,
            topLeft = Offset(cx + dir * r * 0.34f - r * 0.12f, cy + r * 0.14f),
            size = Size(r * 0.24f, r * 0.10f)
        )
    }

    // Central ornate Bolognese crown-collar band (gold, crimson & green)
    val bandW = r * 0.72f
    val bandH = r * 0.28f
    drawRoundRect(
        color = BrassGold,
        topLeft = Offset(cx - bandW / 2f, cy - bandH / 2f),
        size = Size(bandW, bandH),
        cornerRadius = CornerRadius(r * 0.06f, r * 0.06f)
    )
    drawRect(
        color = BolognaCrimson,
        topLeft = Offset(cx - bandW * 0.44f, cy - bandH * 0.32f),
        size = Size(bandW * 0.88f, bandH * 0.64f)
    )
    drawRect(
        color = BoloGreen,
        topLeft = Offset(cx - bandW * 0.40f, cy - bandH * 0.12f),
        size = Size(bandW * 0.80f, bandH * 0.24f)
    )
    drawRoundRect(
        color = SepiaInk,
        topLeft = Offset(cx - bandW / 2f, cy - bandH / 2f),
        size = Size(bandW, bandH),
        cornerRadius = CornerRadius(r * 0.06f, r * 0.06f),
        style = Stroke(width = 1.2f)
    )
}

private fun DrawScope.drawSmoothPoloBaton(cx: Float, cy: Float, r: Float, detailed: Boolean = true) {
    // Authentic Bolognese "Bastone": straight ceremonial heraldic staff banded in crimson, slate-blue & gold
    // with rounded golden finials at BOTH ends and a central green-gold collar (ZERO brown knots!).
    rotate(degrees = if (detailed) -10f else -14f, pivot = Offset(cx, cy)) {
        val halfW = r * 0.135f
        val topY = cy - r * 0.82f
        val botY = cy + r * 0.82f

        // Smooth cylindrical shaft
        drawRect(
            color = BolognaCrimson,
            topLeft = Offset(cx - halfW, topY),
            size = Size(halfW * 2f, botY - topY)
        )
        // Alternating slate-blue & antique gold heraldic bands (iconic Bolognese baton look)
        val bands = listOf(
            -0.62f to BoloBlue,
            -0.38f to BrassGold,
            0.38f to BrassGold,
            0.62f to BoloBlue
        )
        for ((yf, col) in bands) {
            drawRect(
                color = col,
                topLeft = Offset(cx - halfW, cy + r * yf - r * 0.09f),
                size = Size(halfW * 2f, r * 0.18f)
            )
        }
        drawRect(
            color = SepiaInk,
            topLeft = Offset(cx - halfW, topY),
            size = Size(halfW * 2f, botY - topY),
            style = Stroke(width = if (detailed) 1.3f else 0.8f)
        )

        // Rounded golden bulbous finials at both ends (signature Bolognese numeral baton feature)
        for (endY in listOf(topY, botY)) {
            drawOval(
                color = BrassBright,
                topLeft = Offset(cx - halfW * 1.52f, endY - r * 0.10f),
                size = Size(halfW * 3.04f, r * 0.20f)
            )
            drawOval(
                color = SepiaInk,
                topLeft = Offset(cx - halfW * 1.52f, endY - r * 0.10f),
                size = Size(halfW * 3.04f, r * 0.20f),
                style = Stroke(width = if (detailed) 1.2f else 0.7f)
            )
        }

        if (detailed) {
            // Subtle green laurel leaf sprigs flanking the central band (inspired by historic Ace of Batons)
            for (dir in listOf(-1f, 1f)) {
                drawOval(
                    color = BoloGreen,
                    topLeft = Offset(cx + dir * r * 0.28f - r * 0.11f, cy - r * 0.24f),
                    size = Size(r * 0.22f, r * 0.10f)
                )
                drawOval(
                    color = BoloGreen,
                    topLeft = Offset(cx + dir * r * 0.28f - r * 0.11f, cy + r * 0.14f),
                    size = Size(r * 0.22f, r * 0.10f)
                )
            }
            // Ornate central Bolognese collar band (gold rim, deep blue & green waist)
            val collarW = r * 0.56f
            val collarH = r * 0.24f
            drawRoundRect(
                color = BrassGold,
                topLeft = Offset(cx - collarW / 2f, cy - collarH / 2f),
                size = Size(collarW, collarH),
                cornerRadius = CornerRadius(r * 0.05f, r * 0.05f)
            )
            drawRect(
                color = BoloGreen,
                topLeft = Offset(cx - collarW * 0.42f, cy - collarH * 0.26f),
                size = Size(collarW * 0.84f, collarH * 0.52f)
            )
            drawRoundRect(
                color = SepiaInk,
                topLeft = Offset(cx - collarW / 2f, cy - collarH / 2f),
                size = Size(collarW, collarH),
                cornerRadius = CornerRadius(r * 0.05f, r * 0.05f),
                style = Stroke(width = 1.2f)
            )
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
