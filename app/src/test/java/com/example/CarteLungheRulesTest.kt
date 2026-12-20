package com.example

import com.example.game.BotDifficulty
import com.example.game.PlayerSeat
import com.example.game.Suit
import com.example.game.TarocchinoAi
import com.example.game.TarocchinoDeck
import com.example.game.TarocchinoRules
import com.example.game.Team
import com.example.game.TrickPlay
import com.example.game.TrionfoKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CarteLungheRulesTest {

    @Test
    fun deckHas62CardsAndSumsTo93() {
        val deck = TarocchinoDeck.createDeck()
        assertEquals(62, deck.size)
        assertEquals(93, deck.sumOf { it.pointValue })
        assertEquals(40, deck.count { !it.suit.isTrump })
        assertEquals(22, deck.count { it.suit.isTrump })
    }

    @Test
    fun onlyTrionfi5To16HavePrintedNumerals() {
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
    }

    @Test
    fun redAndBlackSuitOrderingIsExact() {
        val deck = TarocchinoDeck.createDeck().associateBy { it.id }
        // Red suit (Denari): Asso beats 6, 6 beats 10
        assertTrue(deck["DENARI_ASSO"]!!.trickRank > deck["DENARI_6"]!!.trickRank)
        assertTrue(deck["DENARI_6"]!!.trickRank > deck["DENARI_10"]!!.trickRank)
        assertTrue(deck["DENARI_FANTE"]!!.trickRank > deck["DENARI_ASSO"]!!.trickRank)
        // Black suit (Spade): 10 beats 6, 6 beats Asso
        assertTrue(deck["SPADE_10"]!!.trickRank > deck["SPADE_6"]!!.trickRank)
        assertTrue(deck["SPADE_6"]!!.trickRank > deck["SPADE_ASSO"]!!.trickRank)
        assertTrue(deck["SPADE_FANTE"]!!.trickRank > deck["SPADE_10"]!!.trickRank)
    }

    @Test
    fun firstMoroPlayedWinsTie() {
        val deck = TarocchinoDeck.createDeck().associateBy { it.id }
        val trick = listOf(
            TrickPlay(PlayerSeat.SOUTH, deck["DENARI_10"]!!, 0),
            TrickPlay(PlayerSeat.EAST, deck["TR_MORO_3"]!!, 1),
            TrickPlay(PlayerSeat.NORTH, deck["TR_MORO_1"]!!, 2),
            TrickPlay(PlayerSeat.WEST, deck["TR_MORO_4"]!!, 3)
        )
        val outcome = TarocchinoRules.determineTrickWinner(trick, 4)
        assertEquals(PlayerSeat.EAST, outcome.winner)
        assertEquals("first_moro_tie", outcome.reasonCode)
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
    fun fourDealsSimulatedMatchAlwaysSumsTo99() {
        val rng = Random(42)
        var dealer = PlayerSeat.SOUTH
        for (deal in 1..4) {
            val shuffled = TarocchinoDeck.createDeck().shuffled(rng)
            val hands = PlayerSeat.entries.associateWith { mutableListOf<com.example.game.TarocchinoCard>() }.toMutableMap()
            var idx = 0
            repeat(15) {
                PlayerSeat.entries.forEach { s -> hands[s]!!.add(shuffled[idx++]) }
            }
            hands[dealer]!!.add(shuffled[idx++])
            hands[dealer]!!.add(shuffled[idx++])

            // Discard 2 legal cards
            val discards = TarocchinoAi.chooseDiscards(hands[dealer]!!)
            assertEquals(2, discards.size)
            val discardIds = discards.map { it.id }.toSet()
            hands[dealer]!!.removeAll { it.id in discardIds }

            val noiPile = mutableListOf<com.example.game.TarocchinoCard>()
            val loroPile = mutableListOf<com.example.game.TarocchinoCard>()
            if (dealer.team == Team.NOI) noiPile += discards else loroPile += discards

            var leader = dealer.nextCounterClockwise()
            var lastWinner = Team.NOI

            for (trickNum in 1..15) {
                val trick = mutableListOf<TrickPlay>()
                var seat = leader
                for (p in 0 until 4) {
                    val hand = hands[seat]!!
                    val decision = TarocchinoAi.chooseCard(seat, hand, trick, trickNum, rng)
                    hand.removeAll { it.id == decision.card.id }
                    trick += TrickPlay(seat, decision.card, p)
                    seat = seat.nextCounterClockwise()
                }
                val outcome = TarocchinoRules.determineTrickWinner(trick, trickNum)
                trick.forEach { play ->
                    val team = if (play.card.isMatto) play.seat.team else outcome.winner.team
                    if (team == Team.NOI) noiPile += play.card else loroPile += play.card
                }
                leader = outcome.winner
                lastWinner = outcome.winner.team
            }

            val score = TarocchinoRules.computeDealScore(deal, dealer, noiPile, loroPile, lastWinner, 0, 0)
            assertNotNull(score)
            assertEquals(62, score.noiCardCount + score.loroCardCount)
            assertEquals(99, score.invariantSum)
            assertTrue("Deal $deal failed 99-pt invariant", score.invariantValid)
            dealer = dealer.nextCounterClockwise()
        }
    }

    @Test
    fun ottocentoReaches800WithValidInvariant() {
        val rng = Random(99)
        var dealer = PlayerSeat.SOUTH
        var noiTotal = 0
        var loroTotal = 0
        var dealCount = 0

        while ((noiTotal < 800 && loroTotal < 800) || noiTotal == loroTotal) {
            dealCount++
            val shuffled = TarocchinoDeck.createDeck().shuffled(rng)
            val hands = PlayerSeat.entries.associateWith { mutableListOf<com.example.game.TarocchinoCard>() }.toMutableMap()
            var idx = 0
            repeat(15) {
                PlayerSeat.entries.forEach { s -> hands[s]!!.add(shuffled[idx++]) }
            }
            hands[dealer]!!.add(shuffled[idx++])
            hands[dealer]!!.add(shuffled[idx++])

            val noiAcc = PlayerSeat.entries.filter { it.team == Team.NOI }
                .flatMap { TarocchinoRules.computeAccusi(it, hands[it]!!) }
                .sumOf { it.bonusPoints }
            val loroAcc = PlayerSeat.entries.filter { it.team == Team.LORO }
                .flatMap { TarocchinoRules.computeAccusi(it, hands[it]!!) }
                .sumOf { it.bonusPoints }

            val discards = TarocchinoAi.chooseDiscards(hands[dealer]!!)
            val discardIds = discards.map { it.id }.toSet()
            hands[dealer]!!.removeAll { it.id in discardIds }

            val noiPile = mutableListOf<com.example.game.TarocchinoCard>()
            val loroPile = mutableListOf<com.example.game.TarocchinoCard>()
            if (dealer.team == Team.NOI) noiPile += discards else loroPile += discards

            var leader = dealer.nextCounterClockwise()
            var lastWinner = Team.NOI
            for (trickNum in 1..15) {
                val trick = mutableListOf<TrickPlay>()
                var seat = leader
                for (p in 0 until 4) {
                    val hand = hands[seat]!!
                    val decision = TarocchinoAi.chooseCard(seat, hand, trick, trickNum, rng)
                    hand.removeAll { it.id == decision.card.id }
                    trick += TrickPlay(seat, decision.card, p)
                    seat = seat.nextCounterClockwise()
                }
                val outcome = TarocchinoRules.determineTrickWinner(trick, trickNum)
                trick.forEach { play ->
                    val team = if (play.card.isMatto) play.seat.team else outcome.winner.team
                    if (team == Team.NOI) noiPile += play.card else loroPile += play.card
                }
                leader = outcome.winner
                lastWinner = outcome.winner.team
            }

            val score = TarocchinoRules.computeDealScore(dealCount, dealer, noiPile, loroPile, lastWinner, noiAcc, loroAcc)
            assertEquals(99, score.invariantSum)
            assertTrue("Ottocento deal $dealCount failed invariant", score.invariantValid)
            noiTotal += score.noiGrandTotal
            loroTotal += score.loroGrandTotal
            dealer = dealer.nextCounterClockwise()
            assertTrue("Ottocento should finish in reasonable deals", dealCount <= 25)
        }
        assertTrue(noiTotal >= 800 || loroTotal >= 800)
        assertTrue(noiTotal != loroTotal)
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
    fun monteCarloHardBotPlaysLegalMovesAndSumsTo99() {
        val deck = TarocchinoAi.cutDeck(TarocchinoAi.shuffleRealistically(TarocchinoDeck.createDeck()), 23)
        val hands = PlayerSeat.entries.associateWith { mutableListOf<com.example.game.TarocchinoCard>() }.toMutableMap()
        var idx = 0
        repeat(15) {
            PlayerSeat.entries.forEach { s -> hands[s]!!.add(deck[idx++]) }
        }
        val dealer = PlayerSeat.SOUTH
        hands[dealer]!!.add(deck[idx++])
        hands[dealer]!!.add(deck[idx++])

        val discards = TarocchinoAi.chooseDiscards(hands[dealer]!!, BotDifficulty.HARD)
        hands[dealer]!!.removeAll { c -> discards.any { it.id == c.id } }

        val noiPile = mutableListOf<com.example.game.TarocchinoCard>()
        val loroPile = mutableListOf<com.example.game.TarocchinoCard>()
        noiPile += discards
        val seen = mutableSetOf<String>()

        var leader = dealer.nextCounterClockwise()
        var lastWinner = Team.NOI
        for (trickNum in 1..15) {
            val trick = mutableListOf<TrickPlay>()
            var seat = leader
            for (p in 0 until 4) {
                val hand = hands[seat]!!
                val legal = TarocchinoRules.getLegalMoves(hand, trick)
                val diff = when (seat) {
                    PlayerSeat.SOUTH, PlayerSeat.NORTH -> BotDifficulty.HARD
                    PlayerSeat.EAST -> BotDifficulty.MEDIUM
                    PlayerSeat.WEST -> BotDifficulty.EASY
                }
                val decision = TarocchinoAi.chooseCard(
                    seat = seat,
                    hand = hand,
                    currentTrick = trick,
                    trickNumber = trickNum,
                    difficulty = diff,
                    seenCardIds = seen,
                    remainingHandCounts = hands.mapValues { it.value.size },
                    monteCarloSamples = 12
                )
                assertTrue("Bot chose illegal move ${decision.card.id}", legal.any { it.id == decision.card.id })
                hand.removeAll { it.id == decision.card.id }
                trick += TrickPlay(seat, decision.card, p)
                seen += decision.card.id
                seat = seat.nextCounterClockwise()
            }
            val outcome = TarocchinoRules.determineTrickWinner(trick, trickNum)
            trick.forEach { play ->
                val team = if (play.card.isMatto) play.seat.team else outcome.winner.team
                if (team == Team.NOI) noiPile += play.card else loroPile += play.card
            }
            leader = outcome.winner
            lastWinner = outcome.winner.team
        }

        val score = TarocchinoRules.computeDealScore(1, dealer, noiPile, loroPile, lastWinner, 0, 0)
        assertEquals(62, score.noiCardCount + score.loroCardCount)
        assertEquals(99, score.invariantSum)
        assertTrue(score.invariantValid)
    }

    @Test
    fun mixedDifficultyResolvesPerSeatBotLevel() {
        val state = com.example.game.GameUiState(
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
    fun hardBotRespectsVoidSuitsAndLogsVoidCount() {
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
            monteCarloSamples = 32
        )
        assertEquals(Suit.DENARI, decision.card.suit)
        assertTrue("Expected void count tag in MC note: ${decision.note}", decision.note.contains("v=3"))
    }
}
