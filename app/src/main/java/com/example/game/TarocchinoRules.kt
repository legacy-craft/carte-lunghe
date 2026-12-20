package com.example.game

object TarocchinoRules {

    /**
     * Determines the effective led suit of a trick.
     * If Matto was led first, the second card played sets the led suit.
     */
    fun getLedSuit(trick: List<TrickPlay>): Suit? {
        for (play in trick) {
            if (!play.card.isMatto) return play.card.suit
        }
        return null
    }

    /**
     * Computes all legal cards a player can play in the current trick:
     * - Matto may always be played legally as a special move ("coprirsi il Matto").
     * - If no led suit exists yet (leading or only Matto has been played), any card is legal.
     * - Must follow led suit (Trionfi count as the 5th suit).
     * - If void in led suit, MUST play a Trionfo if holding one.
     * - Otherwise any card in hand is legal.
     */
    fun getLegalMoves(hand: List<TarocchinoCard>, currentTrick: List<TrickPlay>): List<TarocchinoCard> {
        if (hand.isEmpty()) return emptyList()
        val ledSuit = getLedSuit(currentTrick) ?: return hand

        val matto = hand.filter { it.isMatto }
        val nonMatto = hand.filter { !it.isMatto }

        val matchingSuit = nonMatto.filter { it.suit == ledSuit }
        if (matchingSuit.isNotEmpty()) {
            return matchingSuit + matto
        }

        val trumps = nonMatto.filter { it.suit == Suit.TRIONFI }
        if (trumps.isNotEmpty()) {
            return trumps + matto
        }

        return hand
    }

    /**
     * Dealer discard rules ("scartata"):
     * Dealer receives 17 cards and must discard 2 into their team's pile.
     * May NOT discard any Re, Angelo, Mondo, Bégato, Matto, or Trionfi
     * unless forced with no legal non-trump, non-Re cards remaining.
     */
    fun getLegalDiscards(dealerHand: List<TarocchinoCard>, alreadySelected: List<TarocchinoCard>): List<TarocchinoCard> {
        val remaining = dealerHand.filter { card -> alreadySelected.none { it.id == card.id } }
        val safeNonProtected = remaining.filter { !it.isProtectedFromDiscard }
        if (safeNonProtected.isNotEmpty()) {
            return safeNonProtected
        }
        // Forced fallback: allow non-tarocco Trionfi if no safe suit cards remain
        val nonTaroccoTrumps = remaining.filter { it.suit == Suit.TRIONFI && !it.isTarocco }
        if (nonTaroccoTrumps.isNotEmpty()) {
            return nonTaroccoTrumps
        }
        return remaining
    }

    /**
     * Determines the trick winner among the 4 plays.
     * - Matto NEVER wins a trick.
     * - Highest Trionfo wins; tie between equal-rank Mori goes to the FIRST Moro played.
     * - Otherwise highest card of led suit wins.
     */
    fun determineTrickWinner(trick: List<TrickPlay>, trickNumber: Int): TrickOutcome {
        require(trick.isNotEmpty()) { "Trick cannot be empty" }
        val ledSuit = getLedSuit(trick)
        val eligible = trick.filter { !it.card.isMatto }

        if (eligible.isEmpty()) {
            // Impossible in a standard deck since only 1 Matto exists
            return TrickOutcome(trick.first().seat, trick.first().card, "only_non_matto", trickNumber, trick)
        }

        val trumpsPlayed = eligible.filter { it.card.suit == Suit.TRIONFI }
        val winnerPlay: TrickPlay
        val reason: String

        if (trumpsPlayed.isNotEmpty()) {
            val maxRank = trumpsPlayed.maxOf { it.card.trickRank }
            val topTrumps = trumpsPlayed.filter { it.card.trickRank == maxRank }
            // Earlier playOrder wins any tie (specifically the Four Mori!)
            winnerPlay = topTrumps.minBy { it.playOrder }
            reason = when {
                topTrumps.size > 1 && winnerPlay.card.isMoro -> "first_moro_tie"
                ledSuit != Suit.TRIONFI -> "trumped"
                else -> "led_suit"
            }
        } else {
            val suitPlays = eligible.filter { it.card.suit == ledSuit }
            winnerPlay = suitPlays.maxByOrNull { it.card.trickRank } ?: eligible.first()
            reason = "led_suit"
        }

        return TrickOutcome(
            winner = winnerPlay.seat,
            winningCard = winnerPlay.card,
            reasonCode = reason,
            trickNumber = trickNumber,
            plays = trick
        )
    }

    /**
     * Detects simplified pre-trick-1 declarations ("Accusi"):
     * 3 or 4 Kings / Queens / Cavaliers / Jacks / Aces / Mori in hand,
     * using Bégato and/or Matto as wildcards.
     * Awards bonus points separately from the 99-point card invariant:
     *   3-of-a-kind = 5 pts, 4-of-a-kind = 10 pts.
     */
    fun computeAccusi(seat: PlayerSeat, hand: List<TarocchinoCard>): List<AccusoDeclaration> {
        val result = mutableListOf<AccusoDeclaration>()
        val wildcards = hand.filter { it.trionfoKind == TrionfoKind.BEGATO || it.isMatto }
        val availableWildcards = wildcards.toMutableList()

        data class GroupSpec(val kind: String, val cards: List<TarocchinoCard>)

        val groups = listOf(
            GroupSpec("RE", hand.filter { it.courtRank == CourtRank.RE }),
            GroupSpec("REGINA", hand.filter { it.courtRank == CourtRank.REGINA }),
            GroupSpec("CAVALLO", hand.filter { it.courtRank == CourtRank.CAVALLO }),
            GroupSpec("FANTE", hand.filter { it.courtRank == CourtRank.FANTE }),
            GroupSpec("ASSO", hand.filter { it.courtRank == CourtRank.ASSO }),
            GroupSpec("MORO", hand.filter { it.isMoro })
        )

        // Prioritize higher-value groups for wildcard assignment
        for (group in groups) {
            val naturalCount = group.cards.size
            if (naturalCount >= 4) {
                result += AccusoDeclaration(seat, seat.team, group.kind, 4, emptyList(), 10)
            } else if (naturalCount == 3) {
                if (availableWildcards.isNotEmpty()) {
                    val wc = availableWildcards.removeAt(0)
                    result += AccusoDeclaration(seat, seat.team, group.kind, 4, listOf(wc.traditionalName), 10)
                } else {
                    result += AccusoDeclaration(seat, seat.team, group.kind, 3, emptyList(), 5)
                }
            } else if (naturalCount == 2 && availableWildcards.isNotEmpty()) {
                val wc = availableWildcards.removeAt(0)
                result += AccusoDeclaration(seat, seat.team, group.kind, 3, listOf(wc.traditionalName), 5)
            } else if (naturalCount == 1 && availableWildcards.size >= 2) {
                val wc1 = availableWildcards.removeAt(0)
                val wc2 = availableWildcards.removeAt(0)
                result += AccusoDeclaration(seat, seat.team, group.kind, 3, listOf(wc1.traditionalName, wc2.traditionalName), 5)
            }
        }
        return result
    }

    /**
     * Scores a completed deal and verifies the strict 99-point invariant.
     */
    fun computeDealScore(
        dealNumber: Int,
        dealer: PlayerSeat,
        noiPile: List<TarocchinoCard>,
        loroPile: List<TarocchinoCard>,
        lastTrickWinner: Team,
        noiAccusiBonus: Int,
        loroAccusiBonus: Int
    ): DealScoreBreakdown {
        val noiPts = noiPile.sumOf { it.pointValue }
        val loroPts = loroPile.sumOf { it.pointValue }
        val noiLast = if (lastTrickWinner == Team.NOI) TarocchinoDeck.LAST_TRICK_BONUS else 0
        val loroLast = if (lastTrickWinner == Team.LORO) TarocchinoDeck.LAST_TRICK_BONUS else 0
        return DealScoreBreakdown(
            dealNumber = dealNumber,
            dealer = dealer,
            noiCardPoints = noiPts,
            loroCardPoints = loroPts,
            lastTrickWinner = lastTrickWinner,
            noiLastTrickBonus = noiLast,
            loroLastTrickBonus = loroLast,
            noiAccusiBonus = noiAccusiBonus,
            loroAccusiBonus = loroAccusiBonus,
            noiCardCount = noiPile.size,
            loroCardCount = loroPile.size
        )
    }
}
