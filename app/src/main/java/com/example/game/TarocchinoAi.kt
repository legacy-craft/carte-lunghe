package com.example.game

import java.security.MessageDigest
import java.security.SecureRandom
import kotlin.random.Random

data class AiDecision(
    val card: TarocchinoCard,
    val note: String,
    val osteriaPhrase: OsteriaPhraseKey? = null
)

object TarocchinoAi {

    const val DEFAULT_SEARCH_SAMPLES = 72
    private val secureRandom = SecureRandom()

    /**
     * Realistic cryptographic shuffle (Fisher-Yates via SecureRandom) so every deal
     * is authentically unpredictable.
     */
    fun shuffleRealistically(deck: List<TarocchinoCard>): List<TarocchinoCard> {
        val list = deck.toMutableList()
        for (i in list.size - 1 downTo 1) {
            val j = secureRandom.nextInt(i + 1)
            val tmp = list[i]
            list[i] = list[j]
            list[j] = tmp
        }
        return list
    }

    /**
     * Short SHA-256 audit fingerprint of the shuffled/cut deck order.
     */
    fun auditFingerprint(deck: List<TarocchinoCard>): String {
        val raw = deck.joinToString(",") { it.id }
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return digest.take(6).joinToString("") { "%02X".format(it) }
    }

    /**
     * Cuts a deck cleanly at [cutIndex] (top part placed beneath bottom part).
     */
    fun cutDeck(deck: List<TarocchinoCard>, cutIndex: Int): List<TarocchinoCard> {
        if (deck.size < 2) return deck
        val safeCut = cutIndex.coerceIn(1, deck.size - 1)
        return deck.subList(safeCut, deck.size) + deck.subList(0, safeCut)
    }

    /**
     * Decides whether an AI player announces their pre-trick-1 hand combinations.
     */
    fun shouldDeclareHand(summary: CombinationSummary, difficulty: BotDifficulty, random: Random = Random.Default): Boolean {
        if (summary.totalPoints <= 0) return false
        return when (difficulty) {
            BotDifficulty.EASY -> random.nextFloat() < 0.72f
            BotDifficulty.MEDIUM, BotDifficulty.HARD, BotDifficulty.MIXED -> true
        }
    }

    /**
     * Chooses 2 legal cards to discard for the dealer's "monte" ("scartata").
     * Even though official rules only forbid discarding the 4 Re and 4 Tarocchi,
     * smart bots strongly avoid discarding Trionfi as well.
     */
    fun chooseDiscards(
        dealerHand: List<TarocchinoCard>,
        difficulty: BotDifficulty = BotDifficulty.MEDIUM
    ): List<TarocchinoCard> {
        val chosen = mutableListOf<TarocchinoCard>()
        val suitCounts = dealerHand.groupBy { it.suit }.mapValues { it.value.size }
        repeat(2) {
            val legal = TarocchinoRules.getLegalDiscards(dealerHand, chosen)
            val pick = if (difficulty == BotDifficulty.EASY && secureRandom.nextFloat() < 0.40f) {
                legal[secureRandom.nextInt(legal.size)]
            } else {
                legal.minWithOrNull(
                    compareBy<TarocchinoCard> { if (it.suit == Suit.TRIONFI) 1 else 0 }
                        .thenBy { it.honorValue }
                        .thenBy { if (it.courtRank != null && it.courtRank != CourtRank.NUM) 1 else 0 }
                        .thenBy { suitCounts[it.suit] ?: 10 }
                        .thenBy { it.trickRank }
                ) ?: legal.first()
            }
            chosen += pick
        }
        return chosen
    }

    /**
     * Entry point supporting Easy, Medium (heuristic), and Hard (lookahead sampling rollouts).
     */
    fun chooseCard(
        seat: PlayerSeat,
        hand: List<TarocchinoCard>,
        currentTrick: List<TrickPlay>,
        trickNumber: Int,
        random: Random = Random.Default,
        difficulty: BotDifficulty = BotDifficulty.MEDIUM,
        seenCardIds: Set<String> = emptySet(),
        remainingHandCounts: Map<PlayerSeat, Int> = emptyMap(),
        voidSuits: Map<PlayerSeat, Set<Suit>> = emptyMap(),
        searchSamples: Int = DEFAULT_SEARCH_SAMPLES
    ): AiDecision {
        val legal = TarocchinoRules.getLegalMoves(hand, currentTrick)
        if (legal.size == 1) {
            val only = legal.first()
            val phrase = if (only.isMatto) OsteriaPhraseKey.COPRIRSI_MATTO else null
            return AiDecision(only, "forced single legal move", phrase)
        }

        return when (difficulty) {
            BotDifficulty.EASY -> chooseEasy(seat, hand, legal, currentTrick, trickNumber, seenCardIds, random)
            BotDifficulty.MEDIUM, BotDifficulty.MIXED -> chooseHeuristic(seat, hand, legal, currentTrick, trickNumber, seenCardIds, random)
            BotDifficulty.HARD -> chooseHardLookahead(
                seat = seat,
                hand = hand,
                legal = legal,
                currentTrick = currentTrick,
                trickNumber = trickNumber,
                seenCardIds = seenCardIds,
                remainingHandCounts = remainingHandCounts,
                voidSuits = voidSuits,
                samples = searchSamples,
                random = random
            )
        }
    }

    private fun chooseEasy(
        seat: PlayerSeat,
        hand: List<TarocchinoCard>,
        legal: List<TarocchinoCard>,
        currentTrick: List<TrickPlay>,
        trickNumber: Int,
        seenCardIds: Set<String>,
        random: Random
    ): AiDecision {
        if (random.nextFloat() < 0.55f) {
            val pick = legal[random.nextInt(legal.size)]
            val phrase = when {
                pick.isMatto -> OsteriaPhraseKey.COPRIRSI_MATTO
                pick.trionfoKind == TrionfoKind.BEGATO -> OsteriaPhraseKey.SALVARE_BEGATO
                else -> null
            }
            return AiDecision(pick, "easy casual play", phrase)
        }
        return chooseHeuristic(seat, hand, legal, currentTrick, trickNumber, seenCardIds, random)
    }

    /**
     * Hard difficulty: lookahead sampling across determinized hands respecting known void suits
     * and evaluating expected team differential in authentic pair-counting half-points
     * (including Matto 1-cartaccia exchange).
     */
    private fun chooseHardLookahead(
        seat: PlayerSeat,
        hand: List<TarocchinoCard>,
        legal: List<TarocchinoCard>,
        currentTrick: List<TrickPlay>,
        trickNumber: Int,
        seenCardIds: Set<String>,
        remainingHandCounts: Map<PlayerSeat, Int>,
        voidSuits: Map<PlayerSeat, Set<Suit>>,
        samples: Int,
        random: Random
    ): AiDecision {
        val knownIds = buildSet {
            addAll(seenCardIds)
            hand.forEach { add(it.id) }
            currentTrick.forEach { add(it.card.id) }
        }
        val unseenPool = TarocchinoDeck.createDeck().filter { it.id !in knownIds }
        val otherSeats = PlayerSeat.entries.filter { it != seat }
        val targetCounts = otherSeats.associateWith { other ->
            (remainingHandCounts[other] ?: (hand.size - if (currentTrick.any { it.seat == other }) 1 else 0))
                .coerceAtLeast(0)
        }

        val candidates = if (legal.size > 12) {
            legal.sortedByDescending { c ->
                when {
                    c.isMatto -> 2
                    c.courtRank == CourtRank.RE -> 4
                    c.suit == Suit.TRIONFI && c.trickRank in 3..8 -> 3
                    !c.isSpecialHonor -> 3
                    else -> 1
                }
            }.take(12)
        } else legal

        val effectiveSamples = when {
            candidates.size > 8 -> (samples * 2 / 3).coerceAtLeast(24)
            else -> samples
        }
        val rolloutHorizon = (15 - trickNumber + 1).coerceAtMost(5)

        val worlds = ArrayList<Map<PlayerSeat, MutableList<TarocchinoCard>>>(effectiveSamples)
        repeat(effectiveSamples) {
            worlds.add(
                determinizeHands(
                    otherSeats = otherSeats,
                    targetCounts = targetCounts,
                    unseenPool = unseenPool,
                    voidSuits = voidSuits,
                    random = random
                )
            )
        }

        val scores = DoubleArray(candidates.size)
        for (world in worlds) {
            for (cIdx in candidates.indices) {
                val cand = candidates[cIdx]
                val branchHands = mutableMapOf<PlayerSeat, MutableList<TarocchinoCard>>()
                branchHands[seat] = hand.filterNot { it.id == cand.id }.toMutableList()
                otherSeats.forEach { o -> branchHands[o] = world[o]!!.toMutableList() }

                val netHalfPts = simulateRollout(
                    rootTeam = seat.team,
                    firstCardSeat = seat,
                    firstCard = cand,
                    currentTrick = currentTrick,
                    startTrickNumber = trickNumber,
                    hands = branchHands,
                    maxTricks = rolloutHorizon,
                    random = random
                )
                scores[cIdx] += netHalfPts
            }
        }

        var bestIdx = 0
        for (i in 1 until candidates.size) {
            if (scores[i] > scores[bestIdx]) bestIdx = i
        }
        val bestCard = candidates[bestIdx]
        val avgDeltaPts = (scores[bestIdx] / effectiveSamples.toDouble()) / 2.0
        val voidCount = otherSeats.sumOf { voidSuits[it]?.size ?: 0 }
        val myOtherTrumps = hand.count { it.suit == Suit.TRIONFI && !it.isMatto && it.id != bestCard.id }
        val phrase = when {
            bestCard.isMatto -> OsteriaPhraseKey.COPRIRSI_MATTO
            bestCard.trionfoKind == TrionfoKind.BEGATO -> OsteriaPhraseKey.SALVARE_BEGATO
            currentTrick.isNotEmpty() &&
                TarocchinoRules.getLedSuit(currentTrick) != Suit.TRIONFI &&
                bestCard.suit == Suit.TRIONFI && avgDeltaPts >= 3.0 -> OsteriaPhraseKey.SOCCIA
            avgDeltaPts >= 5.0 && random.nextFloat() < 0.45f -> OsteriaPhraseKey.POLLEG
            currentTrick.isEmpty() && bestCard.suit == Suit.TRIONFI && bestCard.trickRank in 3..6 &&
                myOtherTrumps >= 2 && random.nextFloat() < 0.50f ->
                OsteriaPhraseKey.STRISCIAR_TRIONFI
            else -> null
        }

        val voidTag = if (voidCount > 0) " v=$voidCount" else ""
        return AiDecision(
            card = bestCard,
            note = "H(${effectiveSamples}x$voidTag) EV=%+.1f".format(avgDeltaPts),
            osteriaPhrase = phrase
        )
    }

    /**
     * Unbiased random determinization respecting known void suits.
     */
    private fun determinizeHands(
        otherSeats: List<PlayerSeat>,
        targetCounts: Map<PlayerSeat, Int>,
        unseenPool: List<TarocchinoCard>,
        voidSuits: Map<PlayerSeat, Set<Suit>>,
        random: Random
    ): Map<PlayerSeat, MutableList<TarocchinoCard>> {
        val result = otherSeats.associateWith { mutableListOf<TarocchinoCard>() }
        val needed = targetCounts.toMutableMap()
        val deck = unseenPool.shuffled(random)
        val leftovers = mutableListOf<TarocchinoCard>()

        for (card in deck) {
            val validSeats = if (card.isMatto) {
                otherSeats.filter { (needed[it] ?: 0) > 0 }
            } else {
                otherSeats.filter { s ->
                    (needed[s] ?: 0) > 0 && card.suit !in (voidSuits[s] ?: emptySet())
                }
            }
            if (validSeats.isNotEmpty()) {
                val target = validSeats[random.nextInt(validSeats.size)]
                result[target]!!.add(card)
                needed[target] = needed[target]!! - 1
            } else {
                leftovers.add(card)
            }
        }
        for (card in leftovers) {
            val openSeats = otherSeats.filter { (needed[it] ?: 0) > 0 }
            if (openSeats.isEmpty()) break
            val target = openSeats[random.nextInt(openSeats.size)]
            result[target]!!.add(card)
            needed[target] = needed[target]!! - 1
        }
        return result
    }

    /**
     * Returns net differential in authentic half-points (2 * pts).
     * Models the official Matto 1-cartaccia exchange whenever Matto falls on an opponent's trick.
     */
    private fun simulateRollout(
        rootTeam: Team,
        firstCardSeat: PlayerSeat,
        firstCard: TarocchinoCard,
        currentTrick: List<TrickPlay>,
        startTrickNumber: Int,
        hands: MutableMap<PlayerSeat, MutableList<TarocchinoCard>>,
        maxTricks: Int,
        random: Random
    ): Double {
        var deltaHalf = 0.0
        var trick = currentTrick.toMutableList()
        trick += TrickPlay(firstCardSeat, firstCard, trick.size)
        var trickNum = startTrickNumber
        var nextSeat = firstCardSeat.nextCounterClockwise()
        var tricksSimulated = 0

        while (tricksSimulated < maxTricks && trickNum <= 15) {
            while (trick.size < 4) {
                val h = hands[nextSeat] ?: break
                if (h.isEmpty()) break
                val legal = TarocchinoRules.getLegalMoves(h, trick)
                val pick = fastRolloutPolicy(nextSeat, legal, trick, trickNum, random)
                h.removeAll { it.id == pick.id }
                trick += TrickPlay(nextSeat, pick, trick.size)
                nextSeat = nextSeat.nextCounterClockwise()
            }
            if (trick.isEmpty()) break
            val outcome = TarocchinoRules.determineTrickWinner(trick, trickNum)
            for (play in trick) {
                val ownerTeam = if (play.card.isMatto) play.seat.team else outcome.winner.team
                val w = play.card.halfPointWeight
                deltaHalf += if (ownerTeam == rootTeam) w else -w
                // Official Scambio del Matto: owner owes 1 cartaccia (1 half-pt) to opposing winner
                if (play.card.isMatto && play.seat.team != outcome.winner.team) {
                    deltaHalf += if (outcome.winner.team == rootTeam) 2.0 else -2.0
                }
            }
            if (trickNum == 15) {
                val bonusHalf = TarocchinoDeck.LAST_TRICK_BONUS * 2
                deltaHalf += if (outcome.winner.team == rootTeam) bonusHalf else -bonusHalf
            }
            nextSeat = outcome.winner
            trick = mutableListOf()
            trickNum++
            tricksSimulated++
        }
        return deltaHalf
    }

    private fun fastRolloutPolicy(
        seat: PlayerSeat,
        legal: List<TarocchinoCard>,
        trick: List<TrickPlay>,
        trickNum: Int,
        random: Random
    ): TarocchinoCard {
        if (legal.size == 1) return legal.first()
        val led = TarocchinoRules.getLedSuit(trick)
        val nonMatto = legal.filter { !it.isMatto }
        val pool = if (nonMatto.isNotEmpty()) nonMatto else legal
        if (led == null) {
            return pool.minWithOrNull(
                compareBy<TarocchinoCard> { if (it.suit == Suit.TRIONFI) 1 else 0 }
                    .thenBy { it.honorValue }
                    .thenBy { it.trickRank }
            ) ?: pool.first()
        }
        val curWinner = TarocchinoRules.determineTrickWinner(trick, trickNum).winner
        val matto = legal.firstOrNull { it.isMatto }
        val honorPts = trick.sumOf { it.card.honorValue }
        if (curWinner.team == seat.team) {
            val begato = pool.firstOrNull { it.trionfoKind == TrionfoKind.BEGATO }
            if (begato != null && trick.size >= 2) return begato
            return pool.minBy { it.honorValue * 2 + if (it.suit == Suit.TRIONFI) 5 else 0 }
        }
        if (matto != null && honorPts >= 4) return matto
        val winners = pool.filter { c ->
            TarocchinoRules.determineTrickWinner(trick + TrickPlay(seat, c, trick.size), trickNum).winner == seat
        }
        if (winners.isNotEmpty() && (honorPts >= 2 || random.nextFloat() < 0.45f)) {
            return winners.minBy { if (it.suit == Suit.TRIONFI) it.trickRank + 20 else it.trickRank }
        }
        return pool.minBy { it.honorValue * 3 + if (it.suit == Suit.TRIONFI) 10 else 0 }
    }

    /**
     * Medium difficulty: smart partner-aware Bolognese heuristic with remaining-trump counting.
     */
    private fun chooseHeuristic(
        seat: PlayerSeat,
        hand: List<TarocchinoCard>,
        legal: List<TarocchinoCard>,
        currentTrick: List<TrickPlay>,
        trickNumber: Int,
        seenCardIds: Set<String>,
        random: Random
    ): AiDecision {
        val ledSuit = TarocchinoRules.getLedSuit(currentTrick)
        val nonMattoLegal = legal.filter { !it.isMatto }
        val matto = legal.firstOrNull { it.isMatto }

        val myTrumps = hand.count { it.suit == Suit.TRIONFI && !it.isMatto }
        val seenTrumps = seenCardIds.count { it.startsWith("TR_") && it != "TR_MATTO" }
        val remainingOtherTrumps = (21 - myTrumps - seenTrumps).coerceAtLeast(0)

        if (ledSuit == null) {
            val candidates = if (nonMattoLegal.isNotEmpty()) nonMattoLegal else legal

            if (remainingOtherTrumps == 0) {
                val sideCourts = candidates.filter { it.suit != Suit.TRIONFI && it.courtRank == CourtRank.RE }
                if (sideCourts.isNotEmpty()) {
                    return AiDecision(sideCourts.first(), "cashing safe King")
                }
            }

            val kings = candidates.filter { it.courtRank == CourtRank.RE }
            if (kings.isNotEmpty() && trickNumber <= 6) {
                val k = kings.first()
                return AiDecision(k, "leading King to command suit")
            }

            val lowTrumps = candidates.filter {
                it.suit == Suit.TRIONFI && it.trickRank in 3..7 && !it.isSpecialHonor
            }
            if (lowTrumps.isNotEmpty() && myTrumps >= 3 && trickNumber in 2..9 && random.nextFloat() < 0.35f) {
                return AiDecision(
                    lowTrumps.minBy { it.trickRank },
                    "probing with low trump while holding trump length",
                    OsteriaPhraseKey.STRISCIAR_TRIONFI
                )
            }

            val safe = candidates.filter { it.trionfoKind != TrionfoKind.BEGATO }
            val pool = if (safe.isNotEmpty()) safe else candidates
            val pick = pool.minWithOrNull(
                compareBy<TarocchinoCard> { if (it.suit == Suit.TRIONFI) 1 else 0 }
                    .thenBy { it.honorValue }
                    .thenBy { it.trickRank }
            ) ?: pool.first()

            val remainingTrumpsAfterPlay = myTrumps - if (pick.suit == Suit.TRIONFI && !pick.isMatto) 1 else 0
            return AiDecision(
                pick,
                "safe lead",
                if (pick.suit == Suit.TRIONFI && pick.trickRank in 3..6 &&
                    remainingTrumpsAfterPlay >= 2 && random.nextFloat() < 0.45f
                ) {
                    OsteriaPhraseKey.STRISCIAR_TRIONFI
                } else null
            )
        }

        val currentOutcome = TarocchinoRules.determineTrickWinner(currentTrick, trickNumber)
        val partnerWinning = currentOutcome.winner.team == seat.team
        val trickHonorPoints = currentTrick.sumOf { it.card.honorValue }
        val trickContainsMoro = currentTrick.any { it.card.isMoro }

        if (matto != null && !partnerWinning && (trickHonorPoints >= 4 || currentTrick.size == 3 && trickNumber >= 10)) {
            return AiDecision(matto, "covering Matto safely", OsteriaPhraseKey.COPRIRSI_MATTO)
        }

        val begato = nonMattoLegal.firstOrNull { it.trionfoKind == TrionfoKind.BEGATO }
        if (begato != null && partnerWinning && currentTrick.size >= 2) {
            return AiDecision(begato, "saving Bégato on partner's win", OsteriaPhraseKey.SALVARE_BEGATO)
        }

        val candidates = if (nonMattoLegal.isNotEmpty()) nonMattoLegal else legal

        if (partnerWinning) {
            val dumpableHigh = candidates.filter {
                it.suit != Suit.TRIONFI && it.courtRank != CourtRank.RE && it.honorValue in 2..4
            }
            if (currentTrick.size == 3 && dumpableHigh.isNotEmpty()) {
                val pick = dumpableHigh.maxBy { it.honorValue }
                return AiDecision(
                    pick,
                    "feeding points to partner",
                    if (random.nextFloat() < 0.30f) OsteriaPhraseKey.VEZ else null
                )
            }
            val pick = candidates.minWithOrNull(
                compareBy<TarocchinoCard> { if (it.isTarocco) 2 else if (it.suit == Suit.TRIONFI) 1 else 0 }
                    .thenBy { it.honorValue }
                    .thenBy { it.trickRank }
            ) ?: candidates.first()
            return AiDecision(pick, "partner winning, ducking low")
        }

        val winningCards = candidates.filter { candidate ->
            val testTrick = currentTrick + TrickPlay(seat, candidate, currentTrick.size)
            TarocchinoRules.determineTrickWinner(testTrick, trickNumber).winner == seat
        }

        if (winningCards.isNotEmpty()) {
            val isTrumpCut = ledSuit != Suit.TRIONFI && winningCards.any { it.suit == Suit.TRIONFI }
            if (trickHonorPoints >= 2 || currentTrick.size == 3 || trickNumber >= 12 || random.nextFloat() < 0.55f) {
                val pick = winningCards.minWithOrNull(
                    compareBy<TarocchinoCard> { if (it.isTarocco && it.trionfoKind == TrionfoKind.BEGATO) 5 else 0 }
                        .thenBy { if (it.suit == Suit.TRIONFI) it.trickRank else it.trickRank - 20 }
                ) ?: winningCards.first()
                val phrase = when {
                    isTrumpCut && trickHonorPoints >= 3 -> OsteriaPhraseKey.SOCCIA
                    trickHonorPoints >= 5 && random.nextFloat() < 0.5f -> OsteriaPhraseKey.POLLEG
                    trickContainsMoro && pick.suit == Suit.TRIONFI && random.nextFloat() < 0.4f -> OsteriaPhraseKey.ROMPERE_CRICCONE
                    else -> null
                }
                return AiDecision(
                    pick,
                    if (isTrumpCut) "trumping to capture" else "overtaking winning card",
                    phrase
                )
            }
        }

        val safeDiscard = candidates.filter { it.trionfoKind != TrionfoKind.BEGATO && !it.isTarocco }
        val pool = if (safeDiscard.isNotEmpty()) safeDiscard else candidates
        val pick = pool.minWithOrNull(
            compareBy<TarocchinoCard> { it.honorValue }
                .thenBy { if (it.suit == Suit.TRIONFI) 1 else 0 }
                .thenBy { it.trickRank }
        ) ?: pool.first()

        if (matto != null && pick.honorValue >= 4) {
            return AiDecision(matto, "saving points via Matto", OsteriaPhraseKey.COPRIRSI_MATTO)
        }

        return AiDecision(pick, "unable to win profitably, playing low")
    }
}
