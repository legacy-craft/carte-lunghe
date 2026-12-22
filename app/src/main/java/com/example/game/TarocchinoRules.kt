package com.example.game

object TarocchinoRules {

    /**
     * Rounds a raw deal total to the nearest multiple of 5 (official Bolognese rule).
     * e.g., 92 -> 90, 93 -> 95, 87 -> 85, 88 -> 90.
     */
    fun roundToNearest5(value: Int): Int {
        if (value <= 0) return 0
        return ((value + 2) / 5) * 5
    }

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
     * Official dealer discard rules ("scartata", Modiano / Disciplinare DE.CO. / Pagat.com):
     * Dealer receives 17 cards and sets 2 aside as the dealer's "monte".
     * May NOT discard any of the 4 Re or the 4 Tarocchi (Angelo, Mondo, Bégato, Matto),
     * unless forced with no other cards remaining.
     */
    fun getLegalDiscards(dealerHand: List<TarocchinoCard>, alreadySelected: List<TarocchinoCard>): List<TarocchinoCard> {
        val remaining = dealerHand.filter { card -> alreadySelected.none { it.id == card.id } }
        val allowed = remaining.filter { !it.isProtectedFromDiscard }
        if (allowed.isNotEmpty()) {
            return allowed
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
     * Authentic Bolognese pair-counting card points in HALF-POINTS:
     * - Special honor of value v: (2 * v - 1) half-points (= v - 0.5 pts)
     * - Cartaccia: 1 half-point (= 0.5 pts)
     * Across all 62 cards: sum = 174 half-points = 87 points.
     */
    fun computeCardPointsHalf(pile: List<TarocchinoCard>): Int =
        pile.sumOf { it.halfPointWeight }

    /**
     * Computes official Bolognese Tarocchino combinations (Cricche, Criccone, and Sequenze)
     * applicable to both pre-trick-1 hand declarations ("accusi") and captured trick piles
     * (combining both partners' piles at deal end) for BOTH Quattro Scartate and Ottocento.
     *
     * Rules:
     * - Wildcards ("contatori"): Bégato and Matto. A card or wildcard may be reused across
     *   different combinations.
     * - Cricche (3+ distinct cricche = Criccone, doubling total cricche score):
     *     TAROCCHI (Angelo, Mondo, Bégato, Matto): 3 = 18, 4 = 36
     *     RE: 3 = 17, 4 = 34
     *     REGINA: 3 = 14, 4 = 28
     *     CAVALLO: 3 = 13, 4 = 26
     *     FANTE: 3 = 12, 4 = 24
     * - Sequenze (10 pts for 3 cards, +5 per extra card; 3+ distinct sequences doubles score):
     *     ASSI, MORI, GRANDE (Angelo + >=1 real of Mondo/Sole/Luna, continuing down 16..5),
     *     and 4 Suit Sequences (real Re + >=1 real of Regina/Cavallo/Fante, continuing to Asso).
     */
    fun computeCombinations(cards: List<TarocchinoCard>): CombinationSummary {
        if (cards.isEmpty()) return CombinationSummary.EMPTY

        val wildcards = cards.filter { it.trionfoKind == TrionfoKind.BEGATO || it.isMatto }
        val wcNames = wildcards.map { it.traditionalName }
        val wcCount = wildcards.size

        val entries = mutableListOf<CombinationEntry>()

        // 1. CRICCHE (Tarocchi, Re, Regine, Cavalli, Fanti)
        val tarocchiReal = cards.count { it.isTarocco }
        if (tarocchiReal >= 3) {
            val count = tarocchiReal.coerceAtMost(4)
            entries += CombinationEntry(
                category = CombinationCategory.CRICCA,
                kind = "TAROCCHI",
                count = count,
                wildcardsUsed = emptyList(),
                basePoints = if (count == 4) 36 else 18
            )
        }

        data class CourtCriccaSpec(val kind: String, val rank: CourtRank, val pts3: Int, val pts4: Int)
        val courtSpecs = listOf(
            CourtCriccaSpec("RE", CourtRank.RE, 17, 34),
            CourtCriccaSpec("REGINA", CourtRank.REGINA, 14, 28),
            CourtCriccaSpec("CAVALLO", CourtRank.CAVALLO, 13, 26),
            CourtCriccaSpec("FANTE", CourtRank.FANTE, 12, 24)
        )
        for (spec in courtSpecs) {
            val real = cards.count { it.courtRank == spec.rank }
            if (real >= 2) {
                val maxTotal = (real + wcCount).coerceAtMost(4)
                if (maxTotal >= 3) {
                    val used = (maxTotal - real).coerceAtLeast(0)
                    entries += CombinationEntry(
                        category = CombinationCategory.CRICCA,
                        kind = spec.kind,
                        count = maxTotal,
                        wildcardsUsed = wcNames.take(used),
                        basePoints = if (maxTotal == 4) spec.pts4 else spec.pts3
                    )
                }
            }
        }

        // 2. SEQUENZE (Assi, Mori, Grande, 4 Suit Sequences)
        val acesReal = cards.count { it.courtRank == CourtRank.ASSO }
        if (acesReal >= 2) {
            val maxTotal = (acesReal + wcCount).coerceAtMost(4)
            if (maxTotal >= 3) {
                val used = (maxTotal - acesReal).coerceAtLeast(0)
                entries += CombinationEntry(
                    category = CombinationCategory.SEQUENZA,
                    kind = "ASSI",
                    count = maxTotal,
                    wildcardsUsed = wcNames.take(used),
                    basePoints = 10 + (maxTotal - 3) * 5
                )
            }
        }

        val moriReal = cards.count { it.isMoro }
        if (moriReal >= 2) {
            val maxTotal = (moriReal + wcCount).coerceAtMost(4)
            if (maxTotal >= 3) {
                val used = (maxTotal - moriReal).coerceAtLeast(0)
                entries += CombinationEntry(
                    category = CombinationCategory.SEQUENZA,
                    kind = "MORI",
                    count = maxTotal,
                    wildcardsUsed = wcNames.take(used),
                    basePoints = 10 + (maxTotal - 3) * 5
                )
            }
        }

        // GRANDE (Trump sequence: real Angelo + >=1 real of {Mondo, Sole, Luna}, down through 16..5)
        computeGrandeSequence(cards, wcNames)?.let { entries += it }

        // 4 Suit Sequences: real Re + >=2 of {Regina, Cavallo, Fante} (>=1 real), optionally extending to Asso
        for (suit in listOf(Suit.DENARI, Suit.COPPE, Suit.SPADE, Suit.BASTONI)) {
            computeSuitSequence(suit, cards, wcNames)?.let { entries += it }
        }

        val cricche = entries.filter { it.category == CombinationCategory.CRICCA }
        val sequenze = entries.filter { it.category == CombinationCategory.SEQUENZA }
        val criccheRaw = cricche.sumOf { it.basePoints }
        val sequenzeRaw = sequenze.sumOf { it.basePoints }

        return CombinationSummary(
            entries = entries,
            criccheRaw = criccheRaw,
            criccaCount = cricche.size,
            hasCriccone = cricche.size >= 3,
            sequenzeRaw = sequenzeRaw,
            sequenzaCount = sequenze.size,
            hasTripleSequence = sequenze.size >= 3
        )
    }

    /**
     * Returns the set of card IDs that form part of the player's valid hand combinations
     * (Cricche, Sequenze, Grande, Suit Sequences, and wildcards used).
     */
    fun identifyCombinationCardIds(cards: List<TarocchinoCard>): Set<String> {
        val summary = computeCombinations(cards)
        if (summary.entries.isEmpty()) return emptySet()

        val cardIds = mutableSetOf<String>()
        val wildcards = cards.filter { it.trionfoKind == TrionfoKind.BEGATO || it.isMatto }
        var wildcardsUsedCount = 0

        for (entry in summary.entries) {
            wildcardsUsedCount = maxOf(wildcardsUsedCount, entry.wildcardsUsed.size)
            when (entry.kind) {
                "TAROCCHI" -> cardIds += cards.filter { it.isTarocco }.map { it.id }
                "RE" -> cardIds += cards.filter { it.courtRank == CourtRank.RE }.map { it.id }
                "REGINA" -> cardIds += cards.filter { it.courtRank == CourtRank.REGINA }.map { it.id }
                "CAVALLO" -> cardIds += cards.filter { it.courtRank == CourtRank.CAVALLO }.map { it.id }
                "FANTE" -> cardIds += cards.filter { it.courtRank == CourtRank.FANTE }.map { it.id }
                "ASSI" -> cardIds += cards.filter { it.courtRank == CourtRank.ASSO }.map { it.id }
                "MORI" -> cardIds += cards.filter { it.isMoro }.map { it.id }
                "GRANDE" -> {
                    cardIds += cards.filter {
                        it.suit == Suit.TRIONFI && (
                            it.trionfoKind in listOf(TrionfoKind.ANGELO, TrionfoKind.MONDO, TrionfoKind.SOLE, TrionfoKind.LUNA) ||
                            (it.printedNumber != null && it.printedNumber in 5..16)
                        )
                    }.map { it.id }
                }
                "DENARI" -> cardIds += cards.filter { it.suit == Suit.DENARI && it.courtRank != CourtRank.NUM }.map { it.id }
                "COPPE" -> cardIds += cards.filter { it.suit == Suit.COPPE && it.courtRank != CourtRank.NUM }.map { it.id }
                "SPADE" -> cardIds += cards.filter { it.suit == Suit.SPADE && it.courtRank != CourtRank.NUM }.map { it.id }
                "BASTONI" -> cardIds += cards.filter { it.suit == Suit.BASTONI && it.courtRank != CourtRank.NUM }.map { it.id }
            }
        }
        if (wildcardsUsedCount > 0) {
            cardIds += wildcards.take(wildcardsUsedCount).map { it.id }
        }
        return cardIds
    }

    private fun computeGrandeSequence(
        cards: List<TarocchinoCard>,
        wcNames: List<String>
    ): CombinationEntry? {
        val hasAngelo = cards.any { it.trionfoKind == TrionfoKind.ANGELO }
        if (!hasAngelo) return null

        val hasMondo = cards.any { it.trionfoKind == TrionfoKind.MONDO }
        val hasSole = cards.any { it.trionfoKind == TrionfoKind.SOLE }
        val hasLuna = cards.any { it.trionfoKind == TrionfoKind.LUNA }
        val coreReal = listOf(hasMondo, hasSole, hasLuna).count { it }
        if (coreReal == 0) return null

        val wcCount = wcNames.size
        val numberedSet = cards.mapNotNull {
            if (it.suit == Suit.TRIONFI) it.printedNumber else null
        }.toSet()

        // Option A: stop inside unnumbered core (Angelo + up to 2 of {Mondo, Sole, Luna} with at most 1 wildcard).
        // Modiano rule: a 2nd wildcard may NOT also replace an unnumbered trump (it may only replace a numbered trump).
        var bestLen = 0
        var bestWcUsed = 0
        val coreWcCap = wcCount.coerceAtMost(1)
        if (coreReal + coreWcCap >= 2) {
            val unnumberedCount = (coreReal + coreWcCap).coerceAtMost(3)
            val wcUsed = (unnumberedCount - coreReal).coerceAtLeast(0)
            bestLen = 1 + unnumberedCount
            bestWcUsed = wcUsed
        }

        // Option B: full unnumbered top (Angelo + Mondo + Sole + Luna), continuing down 16..5
        // and, once Trump 5 is reached, extending into the four Mori ("fino ai calzettini").
        // Official Modiano rule: at most 1 wildcard may replace a missing unnumbered trump (Mondo/Sole/Luna)
        // when continuing into numbered trumps (a 2nd wildcard may only replace a numbered trump).
        val missingCore = 3 - coreReal
        val moriReal = cards.count { it.isMoro }
        if (missingCore <= 1 && missingCore <= wcCount) {
            var len = 4
            var remWc = wcCount - missingCore
            var totalWc = missingCore
            var reachedFive = true
            for (n in 16 downTo 5) {
                if (n in numberedSet) {
                    len++
                } else if (remWc > 0) {
                    remWc--
                    totalWc++
                    len++
                } else {
                    reachedFive = false
                    break
                }
            }
            if (reachedFive && moriReal >= 1) {
                val moriCovered = (moriReal + remWc).coerceAtMost(4)
                val moriWcUsed = (moriCovered - moriReal).coerceAtLeast(0)
                len += moriCovered
                totalWc += moriWcUsed
            }
            if (len > bestLen) {
                bestLen = len
                bestWcUsed = totalWc
            }
        }

        if (bestLen < 3) return null
        return CombinationEntry(
            category = CombinationCategory.SEQUENZA,
            kind = "GRANDE",
            count = bestLen,
            wildcardsUsed = wcNames.take(bestWcUsed),
            basePoints = 10 + (bestLen - 3) * 5
        )
    }

    private fun computeSuitSequence(
        suit: Suit,
        cards: List<TarocchinoCard>,
        wcNames: List<String>
    ): CombinationEntry? {
        val suitCards = cards.filter { it.suit == suit }
        val hasRe = suitCards.any { it.courtRank == CourtRank.RE }
        if (!hasRe) return null

        val hasRegina = suitCards.any { it.courtRank == CourtRank.REGINA }
        val hasCavallo = suitCards.any { it.courtRank == CourtRank.CAVALLO }
        val hasFante = suitCards.any { it.courtRank == CourtRank.FANTE }
        val hasAsso = suitCards.any { it.courtRank == CourtRank.ASSO }

        val courtReal = listOf(hasRegina, hasCavallo, hasFante).count { it }
        if (courtReal == 0) return null

        val wcCount = wcNames.size
        var bestLen = 0
        var bestWcUsed = 0

        if (courtReal + wcCount >= 2) {
            val coveredCourts = (courtReal + wcCount).coerceAtMost(3)
            bestWcUsed = (coveredCourts - courtReal).coerceAtLeast(0)
            bestLen = 1 + coveredCourts
        }

        // If all 3 courts (Regina, Cavallo, Fante) are covered, extend to Asso
        val missingCourts = 3 - courtReal
        if (missingCourts <= wcCount) {
            val remWc = wcCount - missingCourts
            var len = 4
            var used = missingCourts
            if (hasAsso) {
                len = 5
            } else if (remWc > 0) {
                len = 5
                used++
            }
            if (len > bestLen) {
                bestLen = len
                bestWcUsed = used
            }
        }

        if (bestLen < 3) return null
        return CombinationEntry(
            category = CombinationCategory.SEQUENZA,
            kind = suit.name,
            count = bestLen,
            wildcardsUsed = wcNames.take(bestWcUsed),
            basePoints = 10 + (bestLen - 3) * 5
        )
    }

    /**
     * Scores a completed deal using authentic Bolognese pair-counting rules (87 + 6 = 93)
     * plus declared & captured Cricche/Criccone/Sequenze, identical for BOTH
     * Quattro Scartate and Ottocento.
     */
    fun computeDealScore(
        dealNumber: Int,
        dealer: PlayerSeat,
        dealerMadeTrick: Boolean,
        noiPile: List<TarocchinoCard>,
        loroPile: List<TarocchinoCard>,
        lastTrickWinner: Team,
        noiDeclaredSummary: CombinationSummary,
        loroDeclaredSummary: CombinationSummary,
        combinationsEnabled: Boolean = true
    ): DealScoreBreakdown {
        val noiHalf = computeCardPointsHalf(noiPile)
        val loroHalf = computeCardPointsHalf(loroPile)
        // Integer pair-counting: when both piles are even (always true after Matto exchange + monte),
        // noiHalf and loroHalf are both even and noiPts + loroPts == 87 strictly.
        val noiPts = noiHalf / 2
        val loroPts = loroHalf / 2

        val noiLast = if (lastTrickWinner == Team.NOI) TarocchinoDeck.LAST_TRICK_BONUS else 0
        val loroLast = if (lastTrickWinner == Team.LORO) TarocchinoDeck.LAST_TRICK_BONUS else 0

        val noiCaptured = if (combinationsEnabled) computeCombinations(noiPile) else CombinationSummary.EMPTY
        val loroCaptured = if (combinationsEnabled) computeCombinations(loroPile) else CombinationSummary.EMPTY
        val noiDecl = if (combinationsEnabled) noiDeclaredSummary else CombinationSummary.EMPTY
        val loroDecl = if (combinationsEnabled) loroDeclaredSummary else CombinationSummary.EMPTY

        return DealScoreBreakdown(
            dealNumber = dealNumber,
            dealer = dealer,
            dealerMadeTrick = dealerMadeTrick,
            noiCardPoints = noiPts,
            loroCardPoints = loroPts,
            lastTrickWinner = lastTrickWinner,
            noiLastTrickBonus = noiLast,
            loroLastTrickBonus = loroLast,
            noiDeclaredBonus = noiDecl.totalPoints,
            loroDeclaredBonus = loroDecl.totalPoints,
            noiDeclaredSummary = noiDecl,
            loroDeclaredSummary = loroDecl,
            noiCapturedSummary = noiCaptured,
            loroCapturedSummary = loroCaptured,
            noiCardCount = noiPile.size,
            loroCardCount = loroPile.size
        )
    }

    data class EndOfDealTransferResult(
        val noiPile: List<TarocchinoCard>,
        val loroPile: List<TarocchinoCard>,
        val dealerMadeTrick: Boolean,
        val mattoDebtTeam: Team?
    )

    /**
     * Applies official end-of-deal pile transfers at trick 15:
     * - Cappotto (0 tricks won): the 0-trick team forfeits BOTH the dealer's 2-card monte
     *   (if dealer) AND any isolated Matto kept in its pile, preserving even piles (0 vs 62)
     *   and the exact 87 + 6 = 93 invariant.
     * - Otherwise: the dealer's team takes the monte, and any pending Matto 1-cartaccia debt
     *   is settled from the debtor's pile.
     */
    fun applyEndOfDealTransfers(
        dealer: PlayerSeat,
        dealerMonte: List<TarocchinoCard>,
        noiTricksWon: Int,
        loroTricksWon: Int,
        noiPileIn: List<TarocchinoCard>,
        loroPileIn: List<TarocchinoCard>,
        pendingMattoDebtTeam: Team?
    ): EndOfDealTransferResult {
        val noiPile = noiPileIn.toMutableList()
        val loroPile = loroPileIn.toMutableList()
        val dealerTeam = dealer.team
        val dealerMadeTrick = if (dealerTeam == Team.NOI) noiTricksWon > 0 else loroTricksWon > 0

        if (noiTricksWon == 0) {
            loroPile += noiPile
            noiPile.clear()
            loroPile += dealerMonte
            return EndOfDealTransferResult(
                noiPile = noiPile,
                loroPile = loroPile,
                dealerMadeTrick = dealerMadeTrick,
                mattoDebtTeam = null
            )
        }
        if (loroTricksWon == 0) {
            noiPile += loroPile
            loroPile.clear()
            noiPile += dealerMonte
            return EndOfDealTransferResult(
                noiPile = noiPile,
                loroPile = loroPile,
                dealerMadeTrick = dealerMadeTrick,
                mattoDebtTeam = null
            )
        }

        if (dealerTeam == Team.NOI) noiPile += dealerMonte else loroPile += dealerMonte
        val remainingDebt = settleMattoDebtInPlace(pendingMattoDebtTeam, noiPile, loroPile)
        return EndOfDealTransferResult(
            noiPile = noiPile,
            loroPile = loroPile,
            dealerMadeTrick = dealerMadeTrick,
            mattoDebtTeam = remainingDebt
        )
    }

    /**
     * Settles a pending Scambio del Matto debt by moving 1 cartaccia from debtor to creditor.
     * Returns null when settled, or the debtor team if no cartaccia is available yet.
     */
    fun settleMattoDebtInPlace(
        debtTeam: Team?,
        noiPile: MutableList<TarocchinoCard>,
        loroPile: MutableList<TarocchinoCard>
    ): Team? {
        if (debtTeam == null) return null
        val debtor = if (debtTeam == Team.NOI) noiPile else loroPile
        val creditor = if (debtTeam == Team.NOI) loroPile else noiPile
        val idx = debtor.indexOfFirst { !it.isSpecialHonor }
        return if (idx >= 0) {
            creditor += debtor.removeAt(idx)
            null
        } else {
            debtTeam
        }
    }
}
