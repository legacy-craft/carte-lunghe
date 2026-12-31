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
     * - Highest Trionfo wins; tie between equal-rank Mori goes to the LAST Moro played ("Moro mangia Moro", Laghi p. 51).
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
            // Later playOrder wins any tie ("Moro mangia Moro", specifically the Four Mori!)
            winnerPlay = topTrumps.maxBy { it.playOrder }
            reason = when {
                topTrumps.size > 1 && winnerPlay.card.isMoro -> "last_moro_tie"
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
     * - Wildcards ("contatori"): Bégato and Matto, valid for SEQUENZE only (in the TAROCCHI
     *   cricca they count naturally as two of the four Tarocchi, never as substitutes for
     *   Re, Regine, Cavalli, or Fanti). A card or wildcard may be reused across different
     *   sequential combinations.
     * - Cricche (3+ distinct cricche = Criccone, doubling total cricche score):
     *     TAROCCHI (Angelo, Mondo, Bégato, Matto): 3 = 18, 4 = 36
     *     RE: 3 = 17, 4 = 34
     *     REGINA: 3 = 14, 4 = 28
     *     CAVALLO: 3 = 13, 4 = 26
     *     FANTE: 3 = 12, 4 = 24
     * - Sequenze (10 pts for 3 cards, +5 per extra card; 3+ distinct sequences doubles score):
     *     Both Bégato and Matto ("contatori") dynamically substitute AND boost ("potenziamento")
     *     EVERY valid sequence, even beyond its maximum natural length (e.g., 4 Assi + 2 = 6;
     *     5 suit cards + 2 = 7; full 20-card Grande + 2 = 22).
     *     ASSI & MORI: 3+ natural, or 2+ natural with 1+ contatore.
     *     GRANDE: Angelo + 2 of {Mondo, Sole, Luna} (or 1 with 1+ contatore), continuing
     *       down 16..5 (no two consecutive missing numbered trumps) and Mori after 5.
     *     4 Suit Sequences: Re + 2 of {Regina, Cavallo, Fante} (or 1 with 1+ contatore),
     *       plus Asso when present, plus all contatori.
     */
    fun computeCombinations(cards: List<TarocchinoCard>): CombinationSummary {
        if (cards.isEmpty()) return CombinationSummary.EMPTY

        val wildcards = cards.filter { it.trionfoKind == TrionfoKind.BEGATO || it.isMatto }
        val wcNames = wildcards.map { it.traditionalName }
        val wcCount = wildcards.size

        val entries = mutableListOf<CombinationEntry>()

        // 1. CRICCHE (Tarocchi, Re, Regine, Cavalli, Fanti) — natural cards only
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
            if (real >= 3) {
                val count = real.coerceAtMost(4)
                entries += CombinationEntry(
                    category = CombinationCategory.CRICCA,
                    kind = spec.kind,
                    count = count,
                    wildcardsUsed = emptyList(),
                    basePoints = if (count == 4) spec.pts4 else spec.pts3
                )
            }
        }

        // 2. SEQUENZE (Assi, Mori, Grande, 4 Suit Sequences)
        // Official Laghi rule (pp. 27-28, 30, 35, 39, 44): contatori dynamically intervene in
        // EVERY valid sequence, both substituting missing cards and boosting past 4 (up to 6).
        val acesReal = cards.count { it.courtRank == CourtRank.ASSO }
        if (acesReal >= 3 || (wcCount >= 1 && acesReal >= 2)) {
            val totalLen = acesReal + wcCount
            entries += CombinationEntry(
                category = CombinationCategory.SEQUENZA,
                kind = "ASSI",
                count = totalLen,
                wildcardsUsed = wcNames,
                basePoints = 10 + (totalLen - 3) * 5
            )
        }

        val moriReal = cards.count { it.isMoro }
        if (moriReal >= 3 || (wcCount >= 1 && moriReal >= 2)) {
            val totalLen = moriReal + wcCount
            entries += CombinationEntry(
                category = CombinationCategory.SEQUENZA,
                kind = "MORI",
                count = totalLen,
                wildcardsUsed = wcNames,
                basePoints = 10 + (totalLen - 3) * 5
            )
        }

        // GRANDE (Trump sequence: real Angelo + 2 of {Mondo, Sole, Luna}, or 1 with contatore,
        // continuing down 16..5 and Mori after 5, boosted by any remaining contatori).
        computeGrandeSequence(cards, wcNames)?.let { entries += it }

        // 4 Suit Sequences: real Re + 2 of {Regina, Cavallo, Fante} (or 1 with contatore),
        // plus Asso if present, plus all contatori (substitution + boosting).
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
        val wcCount = wcNames.size

        // Laghi p. 29 & p. 31: without contatore needs Angelo + 2 of {Mondo, Sole, Luna};
        // with 1 or 2 contatori needs Angelo + 1 of {Mondo, Sole, Luna}.
        val isValid = coreReal >= 2 || (wcCount >= 1 && coreReal >= 1)
        if (!isValid) return null

        val numberedSet = cards.mapNotNull {
            if (it.suit == Suit.TRIONFI) it.printedNumber else null
        }.toSet()
        val missingCore = 3 - coreReal
        val moriReal = cards.count { it.isMoro }

        // Connected real cards reachable without violating Laghi's scavezzo rules (pp. 32-35):
        // - If coreReal == 1 (missing 2 unnumbered pieces): stop at core (1 + 1 real).
        // - If coreReal >= 2 and missingCore <= wcCount: may continue down 16..5 using leftover
        //   contatori to bridge gaps, EXCEPT two contatori cannot replace two consecutive
        //   numbered trumps (only 1 core piece + trump 16 may be adjacent, p. 33).
        // - Once trump 5 is reached, any Mori held attach ("fino ai calzettini", p. 35).
        // - Per Laghi's boosting rule ("potenziamento", pp. 27-28, 39, 44), final count is
        //   ALWAYS connectedReal + wcCount (e.g., 20 real + 2 contatori = 22 on Cappotto).
        var connectedReal = 1 + coreReal

        if (missingCore <= 1 && missingCore <= wcCount) {
            var remWc = wcCount - missingCore
            var prevNumWasWc = false
            var reachedFive = true
            for (n in 16 downTo 5) {
                if (n in numberedSet) {
                    connectedReal++
                    prevNumWasWc = false
                } else if (remWc > 0 && !prevNumWasWc) {
                    remWc--
                    prevNumWasWc = true
                } else {
                    reachedFive = false
                    break
                }
            }
            if (reachedFive && moriReal >= 1) {
                connectedReal += moriReal
            }
        }

        val totalLen = connectedReal + wcCount
        if (totalLen < 3) return null
        return CombinationEntry(
            category = CombinationCategory.SEQUENZA,
            kind = "GRANDE",
            count = totalLen,
            wildcardsUsed = wcNames,
            basePoints = 10 + (totalLen - 3) * 5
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
        val wcCount = wcNames.size

        // Laghi pp. 28-31: without contatore needs Re + 2 of {Regina, Cavallo, Fante};
        // with 1 or 2 contatori needs Re + 1 of {Regina, Cavallo, Fante}.
        // Once the suit family is formed, the Asso attaches ("propaggine della famiglia")
        // and EVERY contatore substitutes or boosts (e.g., 5 real + 2 contatori = 7).
        val isValid = courtReal >= 2 || (wcCount >= 1 && courtReal >= 1)
        if (!isValid) return null

        val realLen = 1 + courtReal + (if (hasAsso) 1 else 0)
        val totalLen = realLen + wcCount
        if (totalLen < 3) return null
        return CombinationEntry(
            category = CombinationCategory.SEQUENZA,
            kind = suit.name,
            count = totalLen,
            wildcardsUsed = wcNames,
            basePoints = 10 + (totalLen - 3) * 5
        )
    }

    /**
     * Official Ottocento immediate win on initial declaration ("chiusura sull'accuso", Laghi p. 80).
     * Checks players in counter-clockwise turn order starting from the dealer's right.
     * Returns the first seat whose team reaches >= targetScore using its declaration, or null.
     */
    fun findDeclarationWinner(
        dealer: PlayerSeat,
        noiMatchPoints: Int,
        loroMatchPoints: Int,
        targetScore: Int,
        declarations: Map<PlayerSeat, PlayerHandDeclaration>
    ): Pair<PlayerSeat, Team>? {
        var noiRunning = noiMatchPoints
        var loroRunning = loroMatchPoints
        var seat = dealer.nextCounterClockwise()
        repeat(4) {
            val decl = declarations[seat]
            if (decl != null && decl.summary.totalPoints > 0) {
                if (decl.team == Team.NOI) {
                    noiRunning += decl.summary.totalPoints
                    if (noiRunning >= targetScore) return seat to Team.NOI
                } else {
                    loroRunning += decl.summary.totalPoints
                    if (loroRunning >= targetScore) return seat to Team.LORO
                }
            }
            seat = seat.nextCounterClockwise()
        }
        return null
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
