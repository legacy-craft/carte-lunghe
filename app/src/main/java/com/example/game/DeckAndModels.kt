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

enum class GameLanguage(val code: String, val label: String) {
    EN("EN", "EN"),
    FR("FR", "FR"),
    IT("IT", "IT")
}

enum class GameMode(val targetScore: Int?) {
    QUATTRO_SCARTATE(targetScore = null), // Exactly 4 deals
    OTTOCENTO(targetScore = 800)           // First team to 800 pts
}

enum class BotDifficulty {
    EASY,
    MEDIUM,
    HARD, // Monte Carlo (PIMC) rollouts
    MIXED // Each bot gets a randomized different difficulty
}

enum class GameSpeed(val stepDelayMs: Long, val resolveDelayMs: Long, val dealStepMs: Long) {
    CALM(stepDelayMs = 1150L, resolveDelayMs = 1900L, dealStepMs = 52L),
    OSTERIA(stepDelayMs = 760L, resolveDelayMs = 1400L, dealStepMs = 36L),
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
    val printedNumber: Int? = null, // ONLY Trionfi 5..16 (and suit pip labels for 6..10)
    val courtRank: CourtRank? = null,
    val suitPip: Int? = null,       // 1 for Asso, 6..10 for pip cards
    val trionfoKind: TrionfoKind? = null,
    val trickRank: Int,             // Comparable within suit (higher wins)
    val pointValue: Int,
    val isMatto: Boolean = false,
    val isMoro: Boolean = false,
    val isTarocco: Boolean = false, // Angelo, Mondo, Bégato, Matto (5 pts each)
    val sortOrder: Int              // Display sorting order inside player's hand
) {
    val isProtectedFromDiscard: Boolean
        get() = suit == Suit.TRIONFI || courtRank == CourtRank.RE

    val shortCornerLabel: String
        get() = when {
            suit == Suit.TRIONFI -> when {
                isMatto -> "★"
                printedNumber != null -> printedNumber.toString()
                trionfoKind == TrionfoKind.ANGELO -> "A"
                trionfoKind == TrionfoKind.MONDO -> "M"
                trionfoKind == TrionfoKind.SOLE -> "S"
                trionfoKind == TrionfoKind.LUNA -> "L"
                trionfoKind == TrionfoKind.BEGATO -> "B"
                isMoro -> "Mo"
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
 * Exact 62-card Bolognese Tarocchino deck factory.
 * Base point invariant: sum(all 62 cards.pointValue) === 93 strictly.
 *
 * Distribution:
 * - Angelo (5), Mondo (5), Bégato (5), Matto (5) = 20 pts (4 cards)
 * - 4 Re (5 each) = 20 pts (4 cards)
 * - 4 Regina (4 each) = 16 pts (4 cards)
 * - 4 Cavallo (3 each) = 12 pts (4 cards)
 * - 4 Fante (2 each) = 8 pts (4 cards)
 * - Remaining 42 cards = 17 pts:
 *     - 4 Mori = 4 pts (1 each)
 *     - Sole = 1 pt, Luna = 1 pt (2 pts)
 *     - Trionfi 10..16 (Ruota, Vecchio, Traditore, Morte, Diavolo, Saetta, Stella) = 7 pts (1 each)
 *     - 4 Asso (Denari, Coppe, Spade, Bastoni) = 4 pts (1 each)
 *     - Other 25 cards (Trionfi 5..9 + suit pips 6..10 in 4 suits) = 0 pts
 * Total: 20 + 20 + 16 + 12 + 8 + 4 + 2 + 7 + 4 = 93 pts.
 * Plus Last Trick bonus (+6) = 99 pts ALWAYS.
 */
object TarocchinoDeck {
    const val EXPECTED_DECK_POINTS = 93
    const val LAST_TRICK_BONUS = 6
    const val EXPECTED_DEAL_TOTAL = 99

    fun createDeck(): List<TarocchinoCard> {
        val cards = mutableListOf<TarocchinoCard>()

        // 4 standard Italian suits x 10 cards = 40 cards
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
            // Courts (same order in all suits: Re > Regina > Cavallo > Fante)
            cards += TarocchinoCard(
                id = "${suit.name}_RE",
                suit = suit,
                traditionalName = "Re di $suitName",
                courtRank = CourtRank.RE,
                trickRank = 10,
                pointValue = 5,
                sortOrder = suitBase + 10
            )
            cards += TarocchinoCard(
                id = "${suit.name}_REGINA",
                suit = suit,
                traditionalName = "Regina di $suitName",
                courtRank = CourtRank.REGINA,
                trickRank = 9,
                pointValue = 4,
                sortOrder = suitBase + 9
            )
            cards += TarocchinoCard(
                id = "${suit.name}_CAVALLO",
                suit = suit,
                traditionalName = "Cavallo di $suitName",
                courtRank = CourtRank.CAVALLO,
                trickRank = 8,
                pointValue = 3,
                sortOrder = suitBase + 8
            )
            cards += TarocchinoCard(
                id = "${suit.name}_FANTE",
                suit = suit,
                traditionalName = "Fante di $suitName",
                courtRank = CourtRank.FANTE,
                trickRank = 7,
                pointValue = 2,
                sortOrder = suitBase + 7
            )

            // Red suits (Denari, Coppe): Asso > 6 > 7 > 8 > 9 > 10
            // Black suits (Spade, Bastoni): 10 > 9 > 8 > 7 > 6 > Asso
            if (suit.isRed) {
                cards += TarocchinoCard(
                    id = "${suit.name}_ASSO",
                    suit = suit,
                    traditionalName = "Asso di $suitName",
                    courtRank = CourtRank.ASSO,
                    suitPip = 1,
                    trickRank = 6,
                    pointValue = 1,
                    sortOrder = suitBase + 6
                )
                listOf(6 to 5, 7 to 4, 8 to 3, 9 to 2, 10 to 1).forEach { (pip, rank) ->
                    cards += TarocchinoCard(
                        id = "${suit.name}_$pip",
                        suit = suit,
                        traditionalName = "$pip di $suitName",
                        printedNumber = pip,
                        courtRank = CourtRank.NUM,
                        suitPip = pip,
                        trickRank = rank,
                        pointValue = 0,
                        sortOrder = suitBase + rank
                    )
                }
            } else {
                listOf(10 to 6, 9 to 5, 8 to 4, 7 to 3, 6 to 2).forEach { (pip, rank) ->
                    cards += TarocchinoCard(
                        id = "${suit.name}_$pip",
                        suit = suit,
                        traditionalName = "$pip di $suitName",
                        printedNumber = pip,
                        courtRank = CourtRank.NUM,
                        suitPip = pip,
                        trickRank = rank,
                        pointValue = 0,
                        sortOrder = suitBase + rank
                    )
                }
                cards += TarocchinoCard(
                    id = "${suit.name}_ASSO",
                    suit = suit,
                    traditionalName = "Asso di $suitName",
                    courtRank = CourtRank.ASSO,
                    suitPip = 1,
                    trickRank = 1,
                    pointValue = 1,
                    sortOrder = suitBase + 1
                )
            }
        }

        // 22 Trionfi (21 trumps + Matto)
        // Bégato, 4 Mori, Luna, Sole, Mondo, Angelo, Matto are UNNUMBERED (printedNumber = null).
        // ONLY Trionfi 5..16 carry printed numerals.
        cards += TarocchinoCard("TR_BEGATO", Suit.TRIONFI, "Bégato", null, trionfoKind = TrionfoKind.BEGATO, trickRank = 1, pointValue = 5, isTarocco = true, sortOrder = 501)

        // Four Mori (all EQUAL trickRank = 2; first played in trick wins among them)
        cards += TarocchinoCard("TR_MORO_1", Suit.TRIONFI, "Moro", null, trionfoKind = TrionfoKind.MORO_1, trickRank = 2, pointValue = 1, isMoro = true, sortOrder = 502)
        cards += TarocchinoCard("TR_MORO_2", Suit.TRIONFI, "Moro", null, trionfoKind = TrionfoKind.MORO_2, trickRank = 2, pointValue = 1, isMoro = true, sortOrder = 503)
        cards += TarocchinoCard("TR_MORO_3", Suit.TRIONFI, "Moro", null, trionfoKind = TrionfoKind.MORO_3, trickRank = 2, pointValue = 1, isMoro = true, sortOrder = 504)
        cards += TarocchinoCard("TR_MORO_4", Suit.TRIONFI, "Moro", null, trionfoKind = TrionfoKind.MORO_4, trickRank = 2, pointValue = 1, isMoro = true, sortOrder = 505)

        // Numbered Trionfi 5..16 in exact Bolognese order
        cards += TarocchinoCard("TR_5", Suit.TRIONFI, "Amore", 5, trionfoKind = TrionfoKind.AMORE, trickRank = 3, pointValue = 0, sortOrder = 506)
        cards += TarocchinoCard("TR_6", Suit.TRIONFI, "Carro", 6, trionfoKind = TrionfoKind.CARRO, trickRank = 4, pointValue = 0, sortOrder = 507)
        cards += TarocchinoCard("TR_7", Suit.TRIONFI, "Temperanza", 7, trionfoKind = TrionfoKind.TEMPERANZA, trickRank = 5, pointValue = 0, sortOrder = 508)
        cards += TarocchinoCard("TR_8", Suit.TRIONFI, "Giustizia", 8, trionfoKind = TrionfoKind.GIUSTIZIA, trickRank = 6, pointValue = 0, sortOrder = 509)
        cards += TarocchinoCard("TR_9", Suit.TRIONFI, "Fortezza", 9, trionfoKind = TrionfoKind.FORTEZZA, trickRank = 7, pointValue = 0, sortOrder = 510)
        cards += TarocchinoCard("TR_10", Suit.TRIONFI, "Ruota", 10, trionfoKind = TrionfoKind.RUOTA, trickRank = 8, pointValue = 1, sortOrder = 511)
        cards += TarocchinoCard("TR_11", Suit.TRIONFI, "Vecchio", 11, trionfoKind = TrionfoKind.VECCHIO, trickRank = 9, pointValue = 1, sortOrder = 512)
        cards += TarocchinoCard("TR_12", Suit.TRIONFI, "Traditore", 12, trionfoKind = TrionfoKind.TRADITORE, trickRank = 10, pointValue = 1, sortOrder = 513)
        cards += TarocchinoCard("TR_13", Suit.TRIONFI, "Morte", 13, trionfoKind = TrionfoKind.MORTE, trickRank = 11, pointValue = 1, sortOrder = 514)
        cards += TarocchinoCard("TR_14", Suit.TRIONFI, "Diavolo", 14, trionfoKind = TrionfoKind.DIAVOLO, trickRank = 12, pointValue = 1, sortOrder = 515)
        cards += TarocchinoCard("TR_15", Suit.TRIONFI, "Saetta", 15, trionfoKind = TrionfoKind.SAETTA, trickRank = 13, pointValue = 1, sortOrder = 516)
        cards += TarocchinoCard("TR_16", Suit.TRIONFI, "Stella", 16, trionfoKind = TrionfoKind.STELLA, trickRank = 14, pointValue = 1, sortOrder = 517)

        // Top 4 unnumbered trumps
        cards += TarocchinoCard("TR_LUNA", Suit.TRIONFI, "Luna", null, trionfoKind = TrionfoKind.LUNA, trickRank = 15, pointValue = 1, sortOrder = 518)
        cards += TarocchinoCard("TR_SOLE", Suit.TRIONFI, "Sole", null, trionfoKind = TrionfoKind.SOLE, trickRank = 16, pointValue = 1, sortOrder = 519)
        cards += TarocchinoCard("TR_MONDO", Suit.TRIONFI, "Mondo", null, trionfoKind = TrionfoKind.MONDO, trickRank = 17, pointValue = 5, isTarocco = true, sortOrder = 520)
        cards += TarocchinoCard("TR_ANGELO", Suit.TRIONFI, "Angelo", null, trionfoKind = TrionfoKind.ANGELO, trickRank = 18, pointValue = 5, isTarocco = true, sortOrder = 521)

        // Special card: Matto (Fool, unnumbered, never wins/captured)
        cards += TarocchinoCard("TR_MATTO", Suit.TRIONFI, "Matto", null, trionfoKind = TrionfoKind.MATTO, trickRank = 0, pointValue = 5, isMatto = true, isTarocco = true, sortOrder = 522)

        require(cards.size == 62) { "Deck must contain exactly 62 cards, got ${cards.size}" }
        val totalPts = cards.sumOf { it.pointValue }
        require(totalPts == EXPECTED_DECK_POINTS) { "Deck points must sum to 93, got $totalPts" }
        return cards
    }
}

enum class OsteriaPhraseKey {
    SOCCIA,
    VEZ,
    POLLEG,
    COPRIRSI_MATTO,
    SALVARE_BEGATO,
    STRISCIAR_TRIONFI,
    ROMPERE_CRICCONE
}

data class SpeechBubble(
    val seat: PlayerSeat,
    val phraseKey: OsteriaPhraseKey,
    val timestampMs: Long = System.currentTimeMillis()
)

data class TrickPlay(
    val seat: PlayerSeat,
    val card: TarocchinoCard,
    val playOrder: Int
)

data class TrickOutcome(
    val winner: PlayerSeat,
    val winningCard: TarocchinoCard,
    val reasonCode: String, // "led_suit", "trumped", "first_moro_tie", "only_non_matto"
    val trickNumber: Int,
    val plays: List<TrickPlay>
)

data class PlayLogEntry(
    val id: Int,
    val dealNumber: Int,
    val trickNumber: Int,
    val seat: PlayerSeat,
    val ledSuit: Suit?,
    val legalMoveIds: List<String>,
    val chosenCard: TarocchinoCard,
    val note: String,
    val trickWinner: PlayerSeat? = null,
    val winReason: String? = null
)

data class AccusoDeclaration(
    val seat: PlayerSeat,
    val team: Team,
    val kind: String, // "RE", "REGINA", "CAVALLO", "FANTE", "ASSO", "MORO"
    val count: Int,   // 3 or 4
    val wildcardsUsed: List<String>,
    val bonusPoints: Int
)

data class DealScoreBreakdown(
    val dealNumber: Int,
    val dealer: PlayerSeat,
    val noiCardPoints: Int,
    val loroCardPoints: Int,
    val lastTrickWinner: Team,
    val noiLastTrickBonus: Int,
    val loroLastTrickBonus: Int,
    val noiAccusiBonus: Int,
    val loroAccusiBonus: Int,
    val noiCardCount: Int,
    val loroCardCount: Int
) {
    val noiBaseTotal: Int get() = noiCardPoints + noiLastTrickBonus
    val loroBaseTotal: Int get() = loroCardPoints + loroLastTrickBonus
    val invariantSum: Int get() = noiCardPoints + loroCardPoints + noiLastTrickBonus + loroLastTrickBonus
    val invariantValid: Boolean get() = invariantSum == TarocchinoDeck.EXPECTED_DEAL_TOTAL && (noiCardCount + loroCardCount == 62)
    val noiGrandTotal: Int get() = noiBaseTotal + noiAccusiBonus
    val loroGrandTotal: Int get() = loroBaseTotal + loroAccusiBonus
}

enum class GamePhase {
    CUTTING,
    DEALING,
    DISCARDING,
    PLAYING,
    TRICK_RESOLVING,
    DEAL_END,
    MATCH_END
}
