package com.example

import com.example.game.BotDifficulty
import com.example.game.CardStyle
import com.example.game.CombinationCategory
import com.example.game.CombinationSummary
import com.example.game.DealScoreBreakdown
import com.example.game.GameMode
import com.example.game.GameUiState
import com.example.game.PlayerHandDeclaration
import com.example.game.PlayerSeat
import com.example.game.Suit
import com.example.game.TarocchinoAi
import com.example.game.TarocchinoCard
import com.example.game.TarocchinoDeck
import com.example.game.TarocchinoRules
import com.example.game.Team
import com.example.game.TrickPlay
import com.example.game.TrionfoKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CarteLungheRulesTest {

    @Test
    fun deckHas62CardsAndOfficialHalfPointInvariant87() {
        val deck = TarocchinoDeck.createDeck()
        assertEquals(62, deck.size)
        assertEquals(40, deck.count { !it.suit.isTrump })
        assertEquals(22, deck.count { it.suit.isTrump })
        assertEquals(20, deck.count { it.isSpecialHonor })
        assertEquals(42, deck.count { !it.isSpecialHonor })
        assertEquals(TarocchinoDeck.EXPECTED_DECK_HALF_POINTS, deck.sumOf { it.halfPointWeight })
        assertEquals(87, deck.sumOf { it.halfPointWeight } / 2)
        assertEquals(93, 87 + TarocchinoDeck.LAST_TRICK_BONUS)
    }

    @Test
    fun onlyTrionfi5To16HavePrintedNumeralsAndMattoIsLeftOfBegato() {
        val deck = TarocchinoDeck.createDeck()
        val trionfi = deck.filter { it.suit == Suit.TRIONFI }
        val numbered = trionfi.filter { it.printedNumber != null }
        assertEquals((5..16).toList(), numbered.mapNotNull { it.printedNumber }.sorted())

        val unnumberedKinds = setOf(
            TrionfoKind.BEGATO, TrionfoKind.MORO_1, TrionfoKind.MORO_2,
            TrionfoKind.MORO_3, TrionfoKind.MORO_4, TrionfoKind.LUNA,
            TrionfoKind.SOLE, TrionfoKind.MONDO, TrionfoKind.ANGELO, TrionfoKind.MATTO
        )
        unnumberedKinds.forEach { kind ->
            val card = trionfi.first { it.trionfoKind == kind }
            assertNull("Expected $kind to be unnumbered", card.printedNumber)
        }
        val matto = trionfi.first { it.isMatto }
        val begato = trionfi.first { it.trionfoKind == TrionfoKind.BEGATO }
        assertTrue("Expected Matto sorted left of Bégato", matto.sortOrder < begato.sortOrder)
    }

    @Test
    fun roundingToNearest5MatchesOfficialRules() {
        assertEquals(0, TarocchinoRules.roundToNearest5(0))
        assertEquals(0, TarocchinoRules.roundToNearest5(2))
        assertEquals(5, TarocchinoRules.roundToNearest5(3))
        assertEquals(85, TarocchinoRules.roundToNearest5(87))
        assertEquals(90, TarocchinoRules.roundToNearest5(88))
        assertEquals(90, TarocchinoRules.roundToNearest5(92))
        assertEquals(95, TarocchinoRules.roundToNearest5(93))
    }

    @Test
    fun redAndBlackSuitOrderingIsExact() {
        val deck = TarocchinoDeck.createDeck().associateBy { it.id }
        assertTrue(deck["DENARI_ASSO"]!!.trickRank > deck["DENARI_6"]!!.trickRank)
        assertTrue(deck["DENARI_6"]!!.trickRank > deck["DENARI_10"]!!.trickRank)
        assertTrue(deck["DENARI_FANTE"]!!.trickRank > deck["DENARI_ASSO"]!!.trickRank)
        assertTrue(deck["SPADE_10"]!!.trickRank > deck["SPADE_6"]!!.trickRank)
        assertTrue(deck["SPADE_6"]!!.trickRank > deck["SPADE_ASSO"]!!.trickRank)
        assertTrue(deck["SPADE_FANTE"]!!.trickRank > deck["SPADE_10"]!!.trickRank)
    }

    @Test
    fun lastMoroPlayedWinsTie() {
        val deck = TarocchinoDeck.createDeck().associateBy { it.id }
        val trick = listOf(
            TrickPlay(PlayerSeat.SOUTH, deck["DENARI_10"]!!, 0),
            TrickPlay(PlayerSeat.EAST, deck["TR_MORO_3"]!!, 1),
            TrickPlay(PlayerSeat.NORTH, deck["TR_MORO_1"]!!, 2),
            TrickPlay(PlayerSeat.WEST, deck["TR_MORO_4"]!!, 3)
        )
        val outcome = TarocchinoRules.determineTrickWinner(trick, 4)
        assertEquals(PlayerSeat.WEST, outcome.winner)
        assertEquals("last_moro_tie", outcome.reasonCode)
    }

    @Test
    fun mattoNeverWinsAndSecondCardSetsLedSuit() {
        val deck = TarocchinoDeck.createDeck().associateBy { it.id }
        val trick = listOf(
            TrickPlay(PlayerSeat.SOUTH, deck["TR_MATTO"]!!, 0),
            TrickPlay(PlayerSeat.EAST, deck["COPPE_6"]!!, 1)
        )
        assertEquals(Suit.COPPE, TarocchinoRules.getLedSuit(trick))

        val full = trick + listOf(
            TrickPlay(PlayerSeat.NORTH, deck["COPPE_ASSO"]!!, 2),
            TrickPlay(PlayerSeat.WEST, deck["SPADE_RE"]!!, 3)
        )
        val outcome = TarocchinoRules.determineTrickWinner(full, 1)
        assertEquals(PlayerSeat.NORTH, outcome.winner)
        assertFalse(outcome.winningCard.isMatto)
    }

    @Test
    fun officialDiscardRuleProtectsKingsAndFourTarocchiOnly() {
        val deck = TarocchinoDeck.createDeck().associateBy { it.id }
        val hand = listOf(
            deck["DENARI_RE"]!!, deck["TR_ANGELO"]!!, deck["TR_MONDO"]!!,
            deck["TR_BEGATO"]!!, deck["TR_MATTO"]!!, deck["TR_10"]!!, deck["COPPE_7"]!!
        )
        val legal = TarocchinoRules.getLegalDiscards(hand, emptyList()).map { it.id }.toSet()
        assertFalse("DENARI_RE" in legal)
        assertFalse("TR_ANGELO" in legal)
        assertFalse("TR_MONDO" in legal)
        assertFalse("TR_BEGATO" in legal)
        assertFalse("TR_MATTO" in legal)
        assertTrue("TR_10" in legal)
        assertTrue("COPPE_7" in legal)
    }

    @Test
    fun criccheAndCricconeDoubleProperly() {
        val deck = TarocchinoDeck.createDeck().associateBy { it.id }
        val hand = listOf(
            // 4 Tarocchi (natural) = 36
            deck["TR_ANGELO"]!!, deck["TR_MONDO"]!!, deck["TR_BEGATO"]!!, deck["TR_MATTO"]!!,
            // 3 Re (natural) = 17 (Bégato & Matto do NOT upgrade court cricche!)
            deck["DENARI_RE"]!!, deck["COPPE_RE"]!!, deck["SPADE_RE"]!!,
            // 3 Regine (natural) = 14
            deck["DENARI_REGINA"]!!, deck["COPPE_REGINA"]!!, deck["SPADE_REGINA"]!!,
            // Only 2 Cavalli + 2 wildcards -> MUST NOT form a cricca
            deck["DENARI_CAVALLO"]!!, deck["COPPE_CAVALLO"]!!
        )
        val summary = TarocchinoRules.computeCombinations(hand)
        assertTrue("Expected Criccone (3+ cricche)", summary.hasCriccone)
        assertEquals(3, summary.criccaCount)
        assertEquals(36 + 17 + 14, summary.criccheRaw)
        assertEquals((36 + 17 + 14) * 2, summary.criccheTotal)
        assertFalse(summary.entries.any { it.kind == "CAVALLO" })
    }

    @Test
    fun sequenzeGrandeAndTripleSequenceDoubleProperly() {
        val deck = TarocchinoDeck.createDeck().associateBy { it.id }
        val hand = listOf(
            // Assi: 3 natural -> 10 pts
            deck["DENARI_ASSO"]!!, deck["COPPE_ASSO"]!!, deck["SPADE_ASSO"]!!,
            // Mori: 3 natural -> 10 pts
            deck["TR_MORO_1"]!!, deck["TR_MORO_2"]!!, deck["TR_MORO_3"]!!,
            // Grande: Angelo, Mondo, Sole, Luna, 16, 15 -> 6 cards = 25 pts
            deck["TR_ANGELO"]!!, deck["TR_MONDO"]!!, deck["TR_SOLE"]!!, deck["TR_LUNA"]!!,
            deck["TR_16"]!!, deck["TR_15"]!!
        )
        val summary = TarocchinoRules.computeCombinations(hand)
        val seqKinds = summary.entries.filter { it.category == CombinationCategory.SEQUENZA }.map { it.kind }.toSet()
        assertEquals(setOf("ASSI", "MORI", "GRANDE"), seqKinds)
        assertTrue("Expected triple sequence doubling", summary.hasTripleSequence)
        assertEquals(10 + 10 + 25, summary.sequenzeRaw)
        assertEquals((10 + 10 + 25) * 2, summary.sequenzeTotal)
    }

    @Test
    fun grandeWildcardModianoRuleWorks() {
        val deck = TarocchinoDeck.createDeck().associateBy { it.id }
        // Laghi p. 28 & p. 35: Angelo + Mondo + (missing Sole, Luna) + 16 + 15 + Bégato + Matto:
        // Cannot bridge BOTH missing unnumbered trumps to pull in 16..15, so coreReal (2) + 2 contatori = 4.
        val twoMissingCore = listOf(
            deck["TR_ANGELO"]!!, deck["TR_MONDO"]!!, deck["TR_16"]!!, deck["TR_15"]!!,
            deck["TR_BEGATO"]!!, deck["TR_MATTO"]!!
        )
        val s1 = TarocchinoRules.computeCombinations(twoMissingCore)
        val g1 = s1.entries.first { it.kind == "GRANDE" }
        assertEquals(4, g1.count)

        // Angelo + Mondo + Sole + (missing Luna) + 16 + 15 + Bégato (1 wc bridges Luna -> 5 real + 1 = 6 cards)
        val oneMissingCore = listOf(
            deck["TR_ANGELO"]!!, deck["TR_MONDO"]!!, deck["TR_SOLE"]!!, deck["TR_16"]!!,
            deck["TR_15"]!!, deck["TR_BEGATO"]!!
        )
        val s2 = TarocchinoRules.computeCombinations(oneMissingCore)
        val g2 = s2.entries.first { it.kind == "GRANDE" }
        assertEquals(6, g2.count)
    }

    private fun simulateDeal(
        dealNumber: Int,
        dealer: PlayerSeat,
        rng: Random,
        difficultyForSeat: (PlayerSeat) -> BotDifficulty = { BotDifficulty.MEDIUM },
        samples: Int = 12
    ) = run {
        val shuffled = TarocchinoDeck.createDeck().shuffled(rng)
        val hands = PlayerSeat.entries.associateWith { mutableListOf<TarocchinoCard>() }.toMutableMap()
        var idx = 0
        repeat(15) {
            PlayerSeat.entries.forEach { s -> hands[s]!!.add(shuffled[idx++]) }
        }
        hands[dealer]!!.add(shuffled[idx++])
        hands[dealer]!!.add(shuffled[idx++])

        val discards = TarocchinoAi.chooseDiscards(hands[dealer]!!, difficultyForSeat(dealer))
        assertEquals(2, discards.size)
        val discardIds = discards.map { it.id }.toSet()
        hands[dealer]!!.removeAll { it.id in discardIds }

        val noiPile = mutableListOf<TarocchinoCard>()
        val loroPile = mutableListOf<TarocchinoCard>()
        var mattoDebt: Team? = null
        var noiWins = 0
        var loroWins = 0
        val seen = mutableSetOf<String>()
        var leader = dealer.nextCounterClockwise()
        var lastWinner = Team.NOI

        fun settle() {
            mattoDebt = TarocchinoRules.settleMattoDebtInPlace(mattoDebt, noiPile, loroPile)
        }

        for (trickNum in 1..15) {
            val trick = mutableListOf<TrickPlay>()
            var seat = leader
            for (p in 0 until 4) {
                val hand = hands[seat]!!
                val legal = TarocchinoRules.getLegalMoves(hand, trick)
                val decision = TarocchinoAi.chooseCard(
                    seat = seat,
                    hand = hand,
                    currentTrick = trick,
                    trickNumber = trickNum,
                    random = rng,
                    difficulty = difficultyForSeat(seat),
                    seenCardIds = seen,
                    remainingHandCounts = hands.mapValues { it.value.size },
                    searchSamples = samples
                )
                assertTrue("Illegal move ${decision.card.id}", legal.any { it.id == decision.card.id })
                hand.removeAll { it.id == decision.card.id }
                trick += TrickPlay(seat, decision.card, p)
                seen += decision.card.id
                seat = seat.nextCounterClockwise()
            }
            val outcome = TarocchinoRules.determineTrickWinner(trick, trickNum)
            trick.forEach { play ->
                val team = if (play.card.isMatto) play.seat.team else outcome.winner.team
                if (team == Team.NOI) noiPile += play.card else loroPile += play.card
                if (play.card.isMatto && play.seat.team != outcome.winner.team) {
                    mattoDebt = play.seat.team
                }
            }
            settle()
            if (outcome.winner.team == Team.NOI) noiWins++ else loroWins++
            leader = outcome.winner
            lastWinner = outcome.winner.team
        }

        val transfer = TarocchinoRules.applyEndOfDealTransfers(
            dealer = dealer,
            dealerMonte = discards,
            noiTricksWon = noiWins,
            loroTricksWon = loroWins,
            noiPileIn = noiPile,
            loroPileIn = loroPile,
            pendingMattoDebtTeam = mattoDebt
        )

        TarocchinoRules.computeDealScore(
            dealNumber = dealNumber,
            dealer = dealer,
            dealerMadeTrick = transfer.dealerMadeTrick,
            noiPile = transfer.noiPile,
            loroPile = transfer.loroPile,
            lastTrickWinner = lastWinner,
            noiDeclaredSummary = CombinationSummary.EMPTY,
            loroDeclaredSummary = CombinationSummary.EMPTY,
            combinationsEnabled = true
        )
    }

    @Test
    fun quattroScartateFourDealsAlwaysKeepEvenCountsAndSumTo93() {
        val rng = Random(42)
        var dealer = PlayerSeat.SOUTH
        for (deal in 1..4) {
            val score = simulateDeal(deal, dealer, rng)
            assertEquals(62, score.noiCardCount + score.loroCardCount)
            assertEquals("NOI pile must stay even after Matto exchange", 0, score.noiCardCount % 2)
            assertEquals("LORO pile must stay even after Matto exchange", 0, score.loroCardCount % 2)
            assertEquals(93, score.invariantSum)
            assertTrue("Deal $deal failed 93-pt official invariant", score.invariantValid)
            assertEquals(0, score.noiRoundedTotal % 5)
            assertEquals(0, score.loroRoundedTotal % 5)
            dealer = dealer.nextCounterClockwise()
        }
    }

    @Test
    fun ottocentoReaches800WithOfficialRules() {
        val rng = Random(99)
        var dealer = PlayerSeat.SOUTH
        var noiTotal = 0
        var loroTotal = 0
        var dealCount = 0

        while ((noiTotal < 800 && loroTotal < 800) || noiTotal == loroTotal) {
            dealCount++
            val score = simulateDeal(dealCount, dealer, rng)
            assertEquals(93, score.invariantSum)
            assertTrue("Ottocento deal $dealCount failed invariant", score.invariantValid)
            noiTotal += score.noiRoundedTotal
            loroTotal += score.loroRoundedTotal
            dealer = dealer.nextCounterClockwise()
            assertTrue("Ottocento should finish in reasonable deals", dealCount <= 30)
        }
        assertTrue(noiTotal >= 800 || loroTotal >= 800)
        assertTrue(noiTotal != loroTotal)
    }

    @Test
    fun hardBotPlaysLegalMovesAndSumsTo93() {
        val score = simulateDeal(
            dealNumber = 1,
            dealer = PlayerSeat.SOUTH,
            rng = Random(7),
            difficultyForSeat = { seat ->
                when (seat) {
                    PlayerSeat.SOUTH, PlayerSeat.NORTH -> BotDifficulty.HARD
                    PlayerSeat.EAST -> BotDifficulty.MEDIUM
                    PlayerSeat.WEST -> BotDifficulty.EASY
                }
            },
            samples = 12
        )
        assertEquals(62, score.noiCardCount + score.loroCardCount)
        assertEquals(93, score.invariantSum)
        assertTrue(score.invariantValid)
    }

    @Test
    fun shuffleAndCutPreserveAll62UniqueCards() {
        val raw = TarocchinoDeck.createDeck()
        val shuffled = TarocchinoAi.shuffleRealistically(raw)
        val cut = TarocchinoAi.cutDeck(shuffled, 27)
        assertEquals(62, cut.size)
        assertEquals(raw.map { it.id }.toSet(), cut.map { it.id }.toSet())
        assertEquals(shuffled[27].id, cut.first().id)
        assertEquals(shuffled[26].id, cut.last().id)
    }

    @Test
    fun mixedDifficultyResolvesPerSeatBotLevel() {
        val state = GameUiState(
            difficulty = BotDifficulty.MIXED,
            seatDifficulties = mapOf(
                PlayerSeat.NORTH to BotDifficulty.HARD,
                PlayerSeat.EAST to BotDifficulty.EASY,
                PlayerSeat.WEST to BotDifficulty.MEDIUM
            )
        )
        val assigned = listOf(PlayerSeat.NORTH, PlayerSeat.EAST, PlayerSeat.WEST)
            .map { state.botDifficultyFor(it) }
            .toSet()
        assertEquals(setOf(BotDifficulty.EASY, BotDifficulty.MEDIUM, BotDifficulty.HARD), assigned)
    }

    @Test
    fun auditFingerprintIs12HexCharsAndChangesOnCut() {
        val deck = TarocchinoDeck.createDeck()
        val fp1 = TarocchinoAi.auditFingerprint(deck)
        val fp2 = TarocchinoAi.auditFingerprint(TarocchinoAi.cutDeck(deck, 17))
        assertEquals(12, fp1.length)
        assertTrue(fp1.all { it in '0'..'9' || it in 'A'..'F' })
        assertEquals(12, fp2.length)
        assertTrue("Expected fingerprint to change after cutting deck", fp1 != fp2)
    }

    @Test
    fun hardBotRespectsVoidSuitsAndTracksVoidCount() {
        val deck = TarocchinoDeck.createDeck().associateBy { it.id }
        val hand = listOf(
            deck["DENARI_RE"]!!, deck["DENARI_6"]!!, deck["COPPE_7"]!!,
            deck["TR_16"]!!, deck["SPADE_10"]!!
        )
        val trick = listOf(TrickPlay(PlayerSeat.EAST, deck["DENARI_ASSO"]!!, 0))
        val voids = mapOf(
            PlayerSeat.NORTH to setOf(Suit.DENARI),
            PlayerSeat.WEST to setOf(Suit.DENARI, Suit.COPPE)
        )
        val decision = TarocchinoAi.chooseCard(
            seat = PlayerSeat.SOUTH,
            hand = hand,
            currentTrick = trick,
            trickNumber = 11,
            difficulty = BotDifficulty.HARD,
            seenCardIds = emptySet(),
            remainingHandCounts = mapOf(
                PlayerSeat.SOUTH to 5, PlayerSeat.NORTH to 5,
                PlayerSeat.EAST to 4, PlayerSeat.WEST to 5
            ),
            voidSuits = voids,
            searchSamples = 32
        )
        assertEquals(Suit.DENARI, decision.card.suit)
        assertTrue("Expected void count tag in note: ${decision.note}", decision.note.contains("v=3"))
    }

    @Test
    fun bothModesDefaultToOfficialBologneseDeck() {
        val state = GameUiState(gameMode = GameMode.QUATTRO_SCARTATE)
        assertEquals(CardStyle.BOLOGNESE_MAMLUK, state.cardStyle)
    }

    @Test
    fun cappottoTransfersMattoAndMonteAndKeeps93Invariant() {
        val deck = TarocchinoDeck.createDeck()
        val matto = deck.first { it.isMatto }
        val monte = deck.filter { !it.isProtectedFromDiscard }.take(2)
        val monteIds = monte.map { it.id }.toSet()
        val remaining = deck.filter { it.id != matto.id && it.id !in monteIds }

        val transfer = TarocchinoRules.applyEndOfDealTransfers(
            dealer = PlayerSeat.SOUTH, // NOI team dealer suffered cappotto
            dealerMonte = monte,
            noiTricksWon = 0,
            loroTricksWon = 15,
            noiPileIn = listOf(matto),
            loroPileIn = remaining,
            pendingMattoDebtTeam = Team.NOI
        )

        assertEquals(0, transfer.noiPile.size)
        assertEquals(62, transfer.loroPile.size)
        assertFalse(transfer.dealerMadeTrick)
        assertNull(transfer.mattoDebtTeam)
        assertTrue(transfer.loroPile.any { it.isMatto })

        val score = TarocchinoRules.computeDealScore(
            dealNumber = 1,
            dealer = PlayerSeat.SOUTH,
            dealerMadeTrick = transfer.dealerMadeTrick,
            noiPile = transfer.noiPile,
            loroPile = transfer.loroPile,
            lastTrickWinner = Team.LORO,
            noiDeclaredSummary = CombinationSummary.EMPTY,
            loroDeclaredSummary = CombinationSummary.EMPTY,
            combinationsEnabled = true
        )
        assertEquals(0, score.noiCardPoints)
        assertEquals(87, score.loroCardPoints)
        assertEquals(93, score.invariantSum)
        assertTrue(score.invariantValid)
    }

    @Test
    fun grandeExtendsThroughMoriCalzettiniOnlyAfterReachingFive() {
        val deck = TarocchinoDeck.createDeck().associateBy { it.id }
        val fullToMori = listOf(
            deck["TR_ANGELO"]!!, deck["TR_MONDO"]!!, deck["TR_SOLE"]!!, deck["TR_LUNA"]!!,
            deck["TR_16"]!!, deck["TR_15"]!!, deck["TR_14"]!!, deck["TR_13"]!!,
            deck["TR_12"]!!, deck["TR_11"]!!, deck["TR_10"]!!, deck["TR_9"]!!,
            deck["TR_8"]!!, deck["TR_7"]!!, deck["TR_6"]!!, deck["TR_5"]!!,
            deck["TR_MORO_1"]!!, deck["TR_MORO_2"]!!, deck["TR_MORO_3"]!!
        )
        val grandeFull = TarocchinoRules.computeCombinations(fullToMori).entries.first { it.kind == "GRANDE" }
        assertEquals(19, grandeFull.count)

        val brokenBeforeFive = fullToMori.filterNot { it.id == "TR_5" }
        val grandeBroken = TarocchinoRules.computeCombinations(brokenBeforeFive).entries.first { it.kind == "GRANDE" }
        assertEquals(15, grandeBroken.count)
    }

    @Test
    fun laghiCappottoIsExactly939AndMinimumIs113() {
        val fullDeck = TarocchinoDeck.createDeck()
        val cappotto = TarocchinoRules.computeDealScore(
            dealNumber = 1,
            dealer = PlayerSeat.SOUTH,
            dealerMadeTrick = true,
            noiPile = fullDeck,
            loroPile = emptyList(),
            lastTrickWinner = Team.NOI,
            noiDeclaredSummary = CombinationSummary.EMPTY,
            loroDeclaredSummary = CombinationSummary.EMPTY,
            combinationsEnabled = true
        )
        // Laghi p. 44: Criccone 296 + Sequenza 550 + Scartini 87 + Ultima 6 = 939
        assertEquals(296, cappotto.noiCapturedSummary.criccheTotal)
        assertEquals(550, cappotto.noiCapturedSummary.sequenzeTotal)
        assertEquals(87, cappotto.noiCardPoints)
        assertEquals(6, cappotto.noiLastTrickBonus)
        assertEquals(939, cappotto.noiRawTotal)

        // Laghi p. 45: Minimum split across both teams = 20 + 87 + 6 = 113
        val byId = fullDeck.associateBy { it.id }
        val teamA = listOf(
            byId["TR_MATTO"]!!, byId["TR_BEGATO"]!!, byId["TR_SOLE"]!!, byId["TR_LUNA"]!!,
            byId["TR_MORO_1"]!!, byId["DENARI_ASSO"]!!,
            byId["BASTONI_RE"]!!, byId["COPPE_RE"]!!,
            byId["DENARI_REGINA"]!!, byId["DENARI_CAVALLO"]!!, byId["DENARI_FANTE"]!!,
            byId["SPADE_REGINA"]!!, byId["SPADE_CAVALLO"]!!, byId["SPADE_FANTE"]!!
        )
        val teamB = listOf(
            byId["TR_ANGELO"]!!, byId["TR_MONDO"]!!,
            byId["TR_MORO_2"]!!, byId["TR_MORO_3"]!!, byId["TR_MORO_4"]!!,
            byId["COPPE_ASSO"]!!, byId["SPADE_ASSO"]!!, byId["BASTONI_ASSO"]!!,
            byId["BASTONI_REGINA"]!!, byId["BASTONI_CAVALLO"]!!, byId["BASTONI_FANTE"]!!,
            byId["COPPE_REGINA"]!!, byId["COPPE_CAVALLO"]!!, byId["COPPE_FANTE"]!!,
            byId["DENARI_RE"]!!, byId["SPADE_RE"]!!
        )
        val sumA = TarocchinoRules.computeCombinations(teamA)
        val sumB = TarocchinoRules.computeCombinations(teamB)
        assertEquals(0, sumA.totalPoints)
        assertEquals(20, sumB.totalPoints)
    }

    @Test
    fun laghiPotenziamentoAndScavezzoRulesMatchBookExamples() {
        val deck = TarocchinoDeck.createDeck().associateBy { it.id }

        // Laghi p. 28: 4 Assi + 1 contatore = 5; + 2 contatori = 6
        val fourAces = listOf(
            deck["DENARI_ASSO"]!!, deck["COPPE_ASSO"]!!, deck["SPADE_ASSO"]!!, deck["BASTONI_ASSO"]!!
        )
        assertEquals(4, TarocchinoRules.computeCombinations(fourAces).entries.first { it.kind == "ASSI" }.count)
        assertEquals(5, TarocchinoRules.computeCombinations(fourAces + deck["TR_BEGATO"]!!).entries.first { it.kind == "ASSI" }.count)
        assertEquals(6, TarocchinoRules.computeCombinations(fourAces + listOf(deck["TR_BEGATO"]!!, deck["TR_MATTO"]!!)).entries.first { it.kind == "ASSI" }.count)

        // Laghi p. 28 & p. 36: full 5-card suit + 2 contatori = 7 (30 pts raw)
        val fullBastoni = listOf(
            deck["BASTONI_RE"]!!, deck["BASTONI_REGINA"]!!, deck["BASTONI_CAVALLO"]!!,
            deck["BASTONI_FANTE"]!!, deck["BASTONI_ASSO"]!!, deck["TR_BEGATO"]!!, deck["TR_MATTO"]!!
        )
        val bastoniEntry = TarocchinoRules.computeCombinations(fullBastoni).entries.first { it.kind == "BASTONI" }
        assertEquals(7, bastoniEntry.count)
        assertEquals(30, bastoniEntry.basePoints)

        // Laghi p. 28: Re + Fante + 2 contatori = 4
        val reFante2Wc = listOf(deck["DENARI_RE"]!!, deck["DENARI_FANTE"]!!, deck["TR_BEGATO"]!!, deck["TR_MATTO"]!!)
        assertEquals(4, TarocchinoRules.computeCombinations(reFante2Wc).entries.first { it.kind == "DENARI" }.count)

        // Laghi p. 29: Re + Cavallo + Asso WITHOUT contatore is NOT valid
        val reCavAssoNoWc = listOf(deck["COPPE_RE"]!!, deck["COPPE_CAVALLO"]!!, deck["COPPE_ASSO"]!!)
        assertFalse(TarocchinoRules.computeCombinations(reCavAssoNoWc).entries.any { it.kind == "COPPE" })

        // Laghi p. 33 ex. 2: Angelo + Mondo + Sole + Luna + [16 missing] + 15 + [14 missing] + 13 + 2 wc = 6 real + 2 = 8
        val nonConsecutiveGaps = listOf(
            deck["TR_ANGELO"]!!, deck["TR_MONDO"]!!, deck["TR_SOLE"]!!, deck["TR_LUNA"]!!,
            deck["TR_15"]!!, deck["TR_13"]!!, deck["TR_BEGATO"]!!, deck["TR_MATTO"]!!
        )
        assertEquals(8, TarocchinoRules.computeCombinations(nonConsecutiveGaps).entries.first { it.kind == "GRANDE" }.count)

        // Laghi p. 34: two consecutive missing numbered trumps (15 & 14) break the Grande even with 2 contatori
        val consecutiveGaps = listOf(
            deck["TR_ANGELO"]!!, deck["TR_MONDO"]!!, deck["TR_SOLE"]!!, deck["TR_LUNA"]!!,
            deck["TR_16"]!!, deck["TR_13"]!!, deck["TR_12"]!!, deck["TR_BEGATO"]!!, deck["TR_MATTO"]!!
        )
        assertEquals(7, TarocchinoRules.computeCombinations(consecutiveGaps).entries.first { it.kind == "GRANDE" }.count)

        // Laghi p. 33 ex. 3: adjacent contatori allowed when one fills core piece and one fills #16
        val coreAnd16Missing = listOf(
            deck["TR_ANGELO"]!!, deck["TR_MONDO"]!!, deck["TR_LUNA"]!!,
            deck["TR_15"]!!, deck["TR_14"]!!, deck["TR_BEGATO"]!!, deck["TR_MATTO"]!!
        )
        assertEquals(7, TarocchinoRules.computeCombinations(coreAnd16Missing).entries.first { it.kind == "GRANDE" }.count)
    }

    @Test
    fun accademia2018AppExampleMatches318Exactly() {
        val deck = TarocchinoDeck.createDeck().associateBy { it.id }
        val pile = listOf(
            deck["DENARI_RE"]!!, deck["COPPE_RE"]!!, deck["SPADE_RE"]!!, deck["BASTONI_RE"]!!,
            deck["DENARI_REGINA"]!!,
            deck["COPPE_CAVALLO"]!!, deck["BASTONI_CAVALLO"]!!,
            deck["DENARI_FANTE"]!!, deck["SPADE_FANTE"]!!,
            deck["DENARI_ASSO"]!!, deck["COPPE_ASSO"]!!, deck["BASTONI_ASSO"]!!,
            deck["TR_ANGELO"]!!, deck["TR_MONDO"]!!, deck["TR_LUNA"]!!,
            deck["TR_16"]!!, deck["TR_13"]!!, deck["TR_12"]!!,
            deck["TR_9"]!!, deck["TR_8"]!!, deck["TR_7"]!!, deck["TR_6"]!!, deck["TR_5"]!!,
            deck["TR_MORO_1"]!!, deck["TR_MORO_4"]!!, deck["TR_BEGATO"]!!
        )
        val summary = TarocchinoRules.computeCombinations(pile)
        val cardPts = TarocchinoRules.computeCardPointsHalf(pile) / 2
        assertEquals(50, cardPts)
        assertEquals(52, summary.criccheTotal)
        assertEquals(210, summary.sequenzeTotal)
        assertEquals(318, summary.totalPoints + cardPts + TarocchinoDeck.LAST_TRICK_BONUS)
    }

    @Test
    fun ottocentoDeclarationWinRespectsTurnOrderAndSkipsPlay() {
        val decl15 = CombinationSummary(
            entries = emptyList(),
            criccheRaw = 15,
            criccaCount = 1,
            hasCriccone = false,
            sequenzeRaw = 0,
            sequenzaCount = 0,
            hasTripleSequence = false
        )
        val decl16 = decl15.copy(criccheRaw = 16)

        // Dealer = SOUTH -> counter-clockwise order: EAST (1st), NORTH (2nd), WEST (3rd), SOUTH (4th)
        val eastAndNorthBothWin = mapOf(
            PlayerSeat.EAST to PlayerHandDeclaration(PlayerSeat.EAST, Team.LORO, decl16),
            PlayerSeat.NORTH to PlayerHandDeclaration(PlayerSeat.NORTH, Team.NOI, decl16)
        )
        assertEquals(
            PlayerSeat.EAST to Team.LORO,
            TarocchinoRules.findDeclarationWinner(
                dealer = PlayerSeat.SOUTH,
                noiMatchPoints = 785,
                loroMatchPoints = 785,
                targetScore = 800,
                declarations = eastAndNorthBothWin
            )
        )

        // Dealer = WEST -> counter-clockwise order: SOUTH (1st), EAST (2nd), NORTH (3rd), WEST (4th)
        val northAndEastBothWin = mapOf(
            PlayerSeat.NORTH to PlayerHandDeclaration(PlayerSeat.NORTH, Team.NOI, decl16),
            PlayerSeat.EAST to PlayerHandDeclaration(PlayerSeat.EAST, Team.LORO, decl16)
        )
        assertEquals(
            PlayerSeat.EAST to Team.LORO,
            TarocchinoRules.findDeclarationWinner(
                dealer = PlayerSeat.WEST,
                noiMatchPoints = 785,
                loroMatchPoints = 785,
                targetScore = 800,
                declarations = northAndEastBothWin
            )
        )

        // 785 + 16 = 801 >= 800, and rounded 15 gives 785 + 15 = 800 >= 800
        assertEquals(
            PlayerSeat.SOUTH to Team.NOI,
            TarocchinoRules.findDeclarationWinner(
                dealer = PlayerSeat.SOUTH,
                noiMatchPoints = 785,
                loroMatchPoints = 700,
                targetScore = 800,
                declarations = mapOf(PlayerSeat.SOUTH to PlayerHandDeclaration(PlayerSeat.SOUTH, Team.NOI, decl16))
            )
        )
        assertEquals(800, 785 + TarocchinoRules.roundToNearest5(decl16.totalPoints))

        // 780 + 15 = 795 < 800 -> no declaration winner
        assertNull(
            TarocchinoRules.findDeclarationWinner(
                dealer = PlayerSeat.SOUTH,
                noiMatchPoints = 780,
                loroMatchPoints = 700,
                targetScore = 800,
                declarations = mapOf(PlayerSeat.SOUTH to PlayerHandDeclaration(PlayerSeat.SOUTH, Team.NOI, decl15))
            )
        )

        // Breakdown with wonByDeclarationSeat skips play and keeps invariantValid == true
        val breakdown = DealScoreBreakdown(
            dealNumber = 5,
            dealer = PlayerSeat.SOUTH,
            dealerMadeTrick = true,
            noiCardPoints = 0,
            loroCardPoints = 0,
            lastTrickWinner = Team.NOI,
            noiLastTrickBonus = 0,
            loroLastTrickBonus = 0,
            noiDeclaredBonus = decl16.totalPoints,
            loroDeclaredBonus = 0,
            noiDeclaredSummary = decl16,
            loroDeclaredSummary = CombinationSummary.EMPTY,
            noiCapturedSummary = CombinationSummary.EMPTY,
            loroCapturedSummary = CombinationSummary.EMPTY,
            noiCardCount = 0,
            loroCardCount = 0,
            wonByDeclarationSeat = PlayerSeat.SOUTH
        )
        assertTrue(breakdown.invariantValid)
    }
}
