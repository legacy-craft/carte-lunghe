package com.example.game

enum class Suit(val isRed: Boolean, val isTrump: Boolean) {
    DENARI(isRed = true, isTrump = false),
    COPPE(isRed = true, isTrump = false),
    SPADE(isRed = false, isTrump = false),
    BASTONI(isRed = false, isTrump = false),
    TRIONFI(isRed = false, isTrump = true)
}

enum class CourtRank {
    RE, REGINA, CAVALLO, FANTE, ASSO, NUM
}

enum class TrionfoKind {
    BEGATO,
    MORO_1, MORO_2, MORO_3, MORO_4,
    AMORE, CARRO, TEMPERANZA, GIUSTIZIA, FORTEZZA, RUOTA,
    VECCHIO, TRADITORE, MORTE, DIAVOLO, SAETTA, STELLA,
    LUNA, SOLE, MONDO, ANGELO,
    MATTO
}

enum class CardStyle {
    BOLOGNESE_MAMLUK, // Traditional Bolognese emblems with smooth straight batons
    FRENCH_PLUS       // Classic French suits (♥♦♠♣) + bold Tarot-style Trionfi
}

enum class GameLanguage(val code: String, val label: String) {
    EN("EN", "EN"),
    FR("FR", "FR"),
    IT("IT", "IT");

    companion object {
        fun fromSystemLocale(): GameLanguage = when (java.util.Locale.getDefault().language.lowercase()) {
            "it" -> IT
            "fr" -> FR
            else -> EN
        }
    }
}

enum class GameMode(val targetScore: Int?) {
    QUATTRO_SCARTATE(targetScore = null), // Classic 4 deals (one per dealer)
    OTTOCENTO(targetScore = 800)           // First team to 800 points
}

enum class BotDifficulty {
    EASY,
    MEDIUM,
    HARD,  // Strong lookahead simulation AI (no algorithm jargon shown in UI)
    MIXED  // Randomized distinct difficulty per AI seat
}

enum class GameSpeed(val stepDelayMs: Long, val resolveDelayMs: Long, val dealStepMs: Long) {
    CALM(stepDelayMs = 1150L, resolveDelayMs = 1900L, dealStepMs = 52L),
    NORMAL(stepDelayMs = 760L, resolveDelayMs = 1400L, dealStepMs = 36L),
    FAST(stepDelayMs = 340L, resolveDelayMs = 720L, dealStepMs = 16L)
}

enum class Team(val index: Int) {
    NOI(0),   // South + North (Human + Partner)
    LORO(1)   // East + West (Opponents)
}

/**
 * Counter-clockwise Bolognese seating & turn order:
 * SOUTH (0) -> EAST (1) -> NORTH (2) -> WEST (3) -> SOUTH (0)
 */
enum class PlayerSeat(val index: Int, val team: Team) {
    SOUTH(0, Team.NOI),
    EAST(1, Team.LORO),
    NORTH(2, Team.NOI),
    WEST(3, Team.LORO);

    fun nextCounterClockwise(): PlayerSeat = entries[(index + 1) % 4]
    fun previousClockwise(): PlayerSeat = entries[(index + 3) % 4]

    companion object {
        fun fromIndex(index: Int): PlayerSeat = entries[((index % 4) + 4) % 4]
    }
}

data class TarocchinoCard(
    val id: String,
    val suit: Suit,
    val traditionalName: String,
    val printedNumber: Int? = null, // Historically ONLY Trionfi 5..16 (and suit pip labels for 6..10)
    val courtRank: CourtRank? = null,
    val suitPip: Int? = null,       // 1 for Asso, 6..10 for pip cards
    val trionfoKind: TrionfoKind? = null,
    val trickRank: Int,             // Comparable within suit (higher wins)
    val honorValue: Int,            // 5 (Tarocchi/Re), 4 (Regina), 3 (Cavallo), 2 (Fante), 0 (cartaccia)
    val isMatto: Boolean = false,
    val isMoro: Boolean = false,
    val isTarocco: Boolean = false, // Angelo, Mondo, Bégato, Matto (5 pts each, special honors)
    val sortOrder: Int              // Hand display order (Matto separated on the left of Trionfi!)
) {
    val isSpecialHonor: Boolean get() = honorValue > 0

    /**
     * Authentic Bolognese pair-counting weight in HALF-POINTS:
     * - Special honor of value v: (2 * v - 1) half-points (= v - 0.5 pts)
     * - Cartaccia (42 remaining cards): 1 half-point (= 0.5 pts)
     * Total across all 62 cards = 174 half-points = exactly 87 points!
     */
    val halfPointWeight: Int get() = if (isSpecialHonor) honorValue * 2 - 1 else 1

    /** Legacy integer estimate (honorValue or 1 for cartaccia) used by simple display/gloss. */
    val pointValue: Int get() = if (isSpecialHonor) honorValue else 0

    /** Official Modiano/Pagat discard restriction: dealer may NOT discard Re or the 4 Tarocchi. */
    val isProtectedFromDiscard: Boolean
        get() = isTarocco || courtRank == CourtRank.RE

    /** Clear, unambiguous top-left corner index designed for smartphone landscape overlap. */
    val shortCornerLabel: String
        get() = when {
            suit == Suit.TRIONFI -> when {
                isMatto -> "Matto"
                printedNumber != null -> printedNumber.toString()
                trionfoKind == TrionfoKind.ANGELO -> "Angelo"
                trionfoKind == TrionfoKind.MONDO -> "Mondo"
                trionfoKind == TrionfoKind.SOLE -> "Sole"
                trionfoKind == TrionfoKind.LUNA -> "Luna"
                trionfoKind == TrionfoKind.BEGATO -> "Bégato"
                isMoro -> "Moro"
                else -> ""
            }
            else -> when (courtRank) {
                CourtRank.RE -> "R"
                CourtRank.REGINA -> "D"
                CourtRank.CAVALLO -> "C"
                CourtRank.FANTE -> "F"
                CourtRank.ASSO -> "A"
                CourtRank.NUM -> (suitPip ?: 0).toString()
                null -> ""
            }
        }
}

/**
 * Exact 62-card Bolognese Tarocchino deck factory (Disciplinare DE.CO. + Modiano + Pagat.com).
 *
 * Authentic pair-counting invariant:
 * - 20 special honors (Angelo/Mondo/Bégato/Matto/4 Re = 5, 4 Regine = 4, 4 Cavalli = 3, 4 Fanti = 2) -> sum = 76
 * - 42 cartacce (4 Mori, Sole, Luna, Trionfi 5..16, 4 Assi, suit pips 6..10) -> paired = +11 pts
 * - Every honor pairs with 1 cartaccia (v), remaining 22 cartacce pair as 11 pts -> 87 card pts ALWAYS
 * - Plus Last Trick bonus (+6) = 93 points ALWAYS per deal.
 */
object TarocchinoDeck {
    const val EXPECTED_DECK_HALF_POINTS = 174 // 87 * 2
    const val EXPECTED_DECK_POINTS = 87
    const val LAST_TRICK_BONUS = 6
    const val EXPECTED_DEAL_TOTAL = 93

    fun createDeck(): List<TarocchinoCard> {
        val cards = mutableListOf<TarocchinoCard>()

        val suitOrder = listOf(Suit.DENARI, Suit.COPPE, Suit.SPADE, Suit.BASTONI)
        suitOrder.forEachIndexed { suitIdx, suit ->
            val suitBase = (suitIdx + 1) * 100
            val suitName = when (suit) {
                Suit.DENARI -> "Denari"
                Suit.COPPE -> "Coppe"
                Suit.SPADE -> "Spade"
                Suit.BASTONI -> "Bastoni"
                Suit.TRIONFI -> "Trionfi"
            }
            cards += TarocchinoCard("${suit.name}_RE", suit, "Re di $suitName", courtRank = CourtRank.RE, trickRank = 10, honorValue = 5, sortOrder = suitBase + 10)
            cards += TarocchinoCard("${suit.name}_REGINA", suit, "Regina di $suitName", courtRank = CourtRank.REGINA, trickRank = 9, honorValue = 4, sortOrder = suitBase + 9)
            cards += TarocchinoCard("${suit.name}_CAVALLO", suit, "Cavallo di $suitName", courtRank = CourtRank.CAVALLO, trickRank = 8, honorValue = 3, sortOrder = suitBase + 8)
            cards += TarocchinoCard("${suit.name}_FANTE", suit, "Fante di $suitName", courtRank = CourtRank.FANTE, trickRank = 7, honorValue = 2, sortOrder = suitBase + 7)

            if (suit.isRed) {
                // Red suits (Denari, Coppe): Re > Regina > Cavallo > Fante > Asso > 6 > 7 > 8 > 9 > 10
                cards += TarocchinoCard("${suit.name}_ASSO", suit, "Asso di $suitName", courtRank = CourtRank.ASSO, suitPip = 1, trickRank = 6, honorValue = 0, sortOrder = suitBase + 6)
                listOf(6 to 5, 7 to 4, 8 to 3, 9 to 2, 10 to 1).forEach { (pip, rank) ->
                    cards += TarocchinoCard("${suit.name}_$pip", suit, "$pip di $suitName", printedNumber = pip, courtRank = CourtRank.NUM, suitPip = pip, trickRank = rank, honorValue = 0, sortOrder = suitBase + rank)
                }
            } else {
                // Black suits (Spade, Bastoni): Re > Regina > Cavallo > Fante > 10 > 9 > 8 > 7 > 6 > Asso
                listOf(10 to 6, 9 to 5, 8 to 4, 7 to 3, 6 to 2).forEach { (pip, rank) ->
                    cards += TarocchinoCard("${suit.name}_$pip", suit, "$pip di $suitName", printedNumber = pip, courtRank = CourtRank.NUM, suitPip = pip, trickRank = rank, honorValue = 0, sortOrder = suitBase + rank)
                }
                cards += TarocchinoCard("${suit.name}_ASSO", suit, "Asso di $suitName", courtRank = CourtRank.ASSO, suitPip = 1, trickRank = 1, honorValue = 0, sortOrder = suitBase + 1)
            }
        }

        // Special card Matto placed at sortOrder = 499 (left of Bégato, never looking higher than Angelo!)
        cards += TarocchinoCard("TR_MATTO", Suit.TRIONFI, "Matto", null, trionfoKind = TrionfoKind.MATTO, trickRank = 0, honorValue = 5, isMatto = true, isTarocco = true, sortOrder = 499)

        // 21 trump cards (Bégato, 4 Mori, 5..16, Luna, Sole, Mondo, Angelo)
        // Historically printedNumber is non-null ONLY for 5..16.
        cards += TarocchinoCard("TR_BEGATO", Suit.TRIONFI, "Bégato", null, trionfoKind = TrionfoKind.BEGATO, trickRank = 1, honorValue = 5, isTarocco = true, sortOrder = 501)

        cards += TarocchinoCard("TR_MORO_1", Suit.TRIONFI, "Moro", null, trionfoKind = TrionfoKind.MORO_1, trickRank = 2, honorValue = 0, isMoro = true, sortOrder = 502)
        cards += TarocchinoCard("TR_MORO_2", Suit.TRIONFI, "Moro", null, trionfoKind = TrionfoKind.MORO_2, trickRank = 2, honorValue = 0, isMoro = true, sortOrder = 503)
        cards += TarocchinoCard("TR_MORO_3", Suit.TRIONFI, "Moro", null, trionfoKind = TrionfoKind.MORO_3, trickRank = 2, honorValue = 0, isMoro = true, sortOrder = 504)
        cards += TarocchinoCard("TR_MORO_4", Suit.TRIONFI, "Moro", null, trionfoKind = TrionfoKind.MORO_4, trickRank = 2, honorValue = 0, isMoro = true, sortOrder = 505)

        cards += TarocchinoCard("TR_5", Suit.TRIONFI, "Amore", 5, trionfoKind = TrionfoKind.AMORE, trickRank = 3, honorValue = 0, sortOrder = 506)
        cards += TarocchinoCard("TR_6", Suit.TRIONFI, "Carro", 6, trionfoKind = TrionfoKind.CARRO, trickRank = 4, honorValue = 0, sortOrder = 507)
        cards += TarocchinoCard("TR_7", Suit.TRIONFI, "Temperanza", 7, trionfoKind = TrionfoKind.TEMPERANZA, trickRank = 5, honorValue = 0, sortOrder = 508)
        cards += TarocchinoCard("TR_8", Suit.TRIONFI, "Giustizia", 8, trionfoKind = TrionfoKind.GIUSTIZIA, trickRank = 6, honorValue = 0, sortOrder = 509)
        cards += TarocchinoCard("TR_9", Suit.TRIONFI, "Fortezza", 9, trionfoKind = TrionfoKind.FORTEZZA, trickRank = 7, honorValue = 0, sortOrder = 510)
        cards += TarocchinoCard("TR_10", Suit.TRIONFI, "Ruota", 10, trionfoKind = TrionfoKind.RUOTA, trickRank = 8, honorValue = 0, sortOrder = 511)
        cards += TarocchinoCard("TR_11", Suit.TRIONFI, "Vecchio", 11, trionfoKind = TrionfoKind.VECCHIO, trickRank = 9, honorValue = 0, sortOrder = 512)
        cards += TarocchinoCard("TR_12", Suit.TRIONFI, "Traditore", 12, trionfoKind = TrionfoKind.TRADITORE, trickRank = 10, honorValue = 0, sortOrder = 513)
        cards += TarocchinoCard("TR_13", Suit.TRIONFI, "Morte", 13, trionfoKind = TrionfoKind.MORTE, trickRank = 11, honorValue = 0, sortOrder = 514)
        cards += TarocchinoCard("TR_14", Suit.TRIONFI, "Diavolo", 14, trionfoKind = TrionfoKind.DIAVOLO, trickRank = 12, honorValue = 0, sortOrder = 515)
        cards += TarocchinoCard("TR_15", Suit.TRIONFI, "Saetta", 15, trionfoKind = TrionfoKind.SAETTA, trickRank = 13, honorValue = 0, sortOrder = 516)
        cards += TarocchinoCard("TR_16", Suit.TRIONFI, "Stella", 16, trionfoKind = TrionfoKind.STELLA, trickRank = 14, honorValue = 0, sortOrder = 517)

        cards += TarocchinoCard("TR_LUNA", Suit.TRIONFI, "Luna", null, trionfoKind = TrionfoKind.LUNA, trickRank = 15, honorValue = 0, sortOrder = 518)
        cards += TarocchinoCard("TR_SOLE", Suit.TRIONFI, "Sole", null, trionfoKind = TrionfoKind.SOLE, trickRank = 16, honorValue = 0, sortOrder = 519)
        cards += TarocchinoCard("TR_MONDO", Suit.TRIONFI, "Mondo", null, trionfoKind = TrionfoKind.MONDO, trickRank = 17, honorValue = 5, isTarocco = true, sortOrder = 520)
        cards += TarocchinoCard("TR_ANGELO", Suit.TRIONFI, "Angelo", null, trionfoKind = TrionfoKind.ANGELO, trickRank = 18, honorValue = 5, isTarocco = true, sortOrder = 521)

        require(cards.size == 62) { "Deck must contain exactly 62 cards, got ${cards.size}" }
        val totalHalf = cards.sumOf { it.halfPointWeight }
        require(totalHalf == EXPECTED_DECK_HALF_POINTS) { "Deck half-points must sum to 174 (87 pts), got $totalHalf" }
        return cards
    }
}

data class TrickPlay(
    val seat: PlayerSeat,
    val card: TarocchinoCard,
    val playOrder: Int
)

data class TrickOutcome(
    val winner: PlayerSeat,
    val winningCard: TarocchinoCard,
    val reasonCode: String, // "led_suit", "trumped", "last_moro_tie", "only_non_matto"
    val trickNumber: Int,
    val plays: List<TrickPlay>
)

enum class CombinationCategory {
    CRICCA,
    SEQUENZA
}

data class CombinationEntry(
    val category: CombinationCategory,
    val kind: String,       // "TAROCCHI","RE","REGINA","CAVALLO","FANTE" or "ASSI","MORI","GRANDE","DENARI","COPPE","SPADE","BASTONI"
    val count: Int,
    val wildcardsUsed: List<String>,
    val basePoints: Int
)

data class CombinationSummary(
    val entries: List<CombinationEntry>,
    val criccheRaw: Int,
    val criccaCount: Int,
    val hasCriccone: Boolean, // >= 3 cricche doubles cricche score
    val sequenzeRaw: Int,
    val sequenzaCount: Int,
    val hasTripleSequence: Boolean // >= 3 sequences doubles sequences score
) {
    val criccheTotal: Int get() = if (hasCriccone) criccheRaw * 2 else criccheRaw
    val sequenzeTotal: Int get() = if (hasTripleSequence) sequenzeRaw * 2 else sequenzeRaw
    val totalPoints: Int get() = criccheTotal + sequenzeTotal

    companion object {
        val EMPTY = CombinationSummary(emptyList(), 0, 0, false, 0, 0, false)
    }
}

data class PlayerHandDeclaration(
    val seat: PlayerSeat,
    val team: Team,
    val summary: CombinationSummary
)

data class DealScoreBreakdown(
    val dealNumber: Int,
    val dealer: PlayerSeat,
    val dealerMadeTrick: Boolean,
    val noiCardPoints: Int,
    val loroCardPoints: Int,
    val lastTrickWinner: Team,
    val noiLastTrickBonus: Int,
    val loroLastTrickBonus: Int,
    val noiDeclaredBonus: Int,
    val loroDeclaredBonus: Int,
    val noiDeclaredSummary: CombinationSummary,
    val loroDeclaredSummary: CombinationSummary,
    val noiCapturedSummary: CombinationSummary,
    val loroCapturedSummary: CombinationSummary,
    val noiCardCount: Int,
    val loroCardCount: Int,
    val wonByDeclarationSeat: PlayerSeat? = null
) {
    val noiCapturedCombos: Int get() = noiCapturedSummary.totalPoints
    val loroCapturedCombos: Int get() = loroCapturedSummary.totalPoints
    val noiRawTotal: Int get() = noiCardPoints + noiLastTrickBonus + noiDeclaredBonus + noiCapturedCombos
    val loroRawTotal: Int get() = loroCardPoints + loroLastTrickBonus + loroDeclaredBonus + loroCapturedCombos
    val noiRoundedTotal: Int get() = TarocchinoRules.roundToNearest5(noiRawTotal)
    val loroRoundedTotal: Int get() = TarocchinoRules.roundToNearest5(loroRawTotal)
    val invariantSum: Int get() = noiCardPoints + loroCardPoints + noiLastTrickBonus + loroLastTrickBonus
    val invariantValid: Boolean
        get() = wonByDeclarationSeat != null ||
            (invariantSum == TarocchinoDeck.EXPECTED_DEAL_TOTAL && (noiCardCount + loroCardCount == 62))
}

enum class GamePhase {
    CUTTING,
    DEALING,
    DISCARDING,
    DECLARING,
    PLAYING,
    TRICK_RESOLVING,
    DEAL_END,
    MATCH_END
}
