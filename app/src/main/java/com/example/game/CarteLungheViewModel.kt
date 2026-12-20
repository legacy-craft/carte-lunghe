package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.OsteriaAudioEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.SecureRandom

data class GameUiState(
    val gameMode: GameMode = GameMode.QUATTRO_SCARTATE,
    val difficulty: BotDifficulty = BotDifficulty.MIXED,
    val gameSpeed: GameSpeed = GameSpeed.CALM,
    val deckFingerprint: String = "",
    val seatDifficulties: Map<PlayerSeat, BotDifficulty> = mapOf(
        PlayerSeat.NORTH to BotDifficulty.HARD,
        PlayerSeat.EAST to BotDifficulty.MEDIUM,
        PlayerSeat.WEST to BotDifficulty.EASY
    ),
    val showModePicker: Boolean = true,
    val showExitConfirm: Boolean = false,
    val showEasterEggModal: Boolean = false,
    val language: GameLanguage = GameLanguage.EN,
    val tavernFlavorOn: Boolean = true,
    val isMuted: Boolean = false,
    val accusiEnabled: Boolean = true,
    val showInfoModal: Boolean = false,
    val showLastTrickModal: Boolean = false,
    val showDebugDrawer: Boolean = false,
    val inspectedCard: TarocchinoCard? = null,
    val autoPlayAll: Boolean = false,
    val fastAutoPlay: Boolean = false,
    val dealNumber: Int = 1,
    val trickNumber: Int = 1,
    val dealer: PlayerSeat = PlayerSeat.SOUTH,
    val cutter: PlayerSeat = PlayerSeat.WEST,
    val cutPosition: Int = 31,
    val cutAnimating: Boolean = false,
    val dealingCount: Int = 0,
    val dealingTargetSeat: PlayerSeat? = null,
    val currentTurn: PlayerSeat = PlayerSeat.EAST,
    val phase: GamePhase = GamePhase.CUTTING,
    val hands: Map<PlayerSeat, List<TarocchinoCard>> = emptyMap(),
    val selectedDiscards: List<TarocchinoCard> = emptyList(),
    val currentTrick: List<TrickPlay> = emptyList(),
    val lastTrickOutcome: TrickOutcome? = null,
    val trickResolvingBanner: TrickOutcome? = null,
    val noiPile: List<TarocchinoCard> = emptyList(),
    val loroPile: List<TarocchinoCard> = emptyList(),
    val noiTricksWon: Int = 0,
    val loroTricksWon: Int = 0,
    val dealAccusi: List<AccusoDeclaration> = emptyList(),
    val noiMatchPoints: Int = 0,
    val loroMatchPoints: Int = 0,
    val dealHistory: List<DealScoreBreakdown> = emptyList(),
    val latestDealBreakdown: DealScoreBreakdown? = null,
    val speechBubble: SpeechBubble? = null,
    val playLog: List<PlayLogEntry> = emptyList(),
    val seenCardIds: Set<String> = emptySet(),
    val voidSuits: Map<PlayerSeat, Set<Suit>> = PlayerSeat.entries.associateWith { emptySet() },
    val deckInvariantSum: Int = TarocchinoDeck.EXPECTED_DECK_POINTS,
    val aiThinking: Boolean = false
) {
    val legalSouthMoves: Set<String>
        get() {
            val southHand = hands[PlayerSeat.SOUTH].orEmpty()
            return when (phase) {
                GamePhase.DISCARDING -> {
                    if (dealer == PlayerSeat.SOUTH && selectedDiscards.size < 2 && !autoPlayAll) {
                        TarocchinoRules.getLegalDiscards(southHand, selectedDiscards).map { it.id }.toSet() +
                            selectedDiscards.map { it.id }.toSet()
                    } else if (dealer == PlayerSeat.SOUTH && !autoPlayAll) {
                        selectedDiscards.map { it.id }.toSet()
                    } else emptySet()
                }
                GamePhase.PLAYING -> {
                    if (currentTurn == PlayerSeat.SOUTH && !autoPlayAll) {
                        TarocchinoRules.getLegalMoves(southHand, currentTrick).map { it.id }.toSet()
                    } else emptySet()
                }
                else -> emptySet()
            }
        }

    val currentLedSuit: Suit?
        get() = TarocchinoRules.getLedSuit(currentTrick)

    val liveNoiPilePts: Int
        get() = noiPile.sumOf { it.pointValue }

    val liveLoroPilePts: Int
        get() = loroPile.sumOf { it.pointValue }

    val noiDealAccusi: Int
        get() = if (accusiEnabled) dealAccusi.filter { it.team == Team.NOI }.sumOf { it.bonusPoints } else 0

    val loroDealAccusi: Int
        get() = if (accusiEnabled) dealAccusi.filter { it.team == Team.LORO }.sumOf { it.bonusPoints } else 0

    fun botDifficultyFor(seat: PlayerSeat): BotDifficulty =
        if (difficulty == BotDifficulty.MIXED) {
            seatDifficulties[seat] ?: BotDifficulty.MEDIUM
        } else {
            difficulty
        }
}

class CarteLungheViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val rng = SecureRandom()
    private val audio = OsteriaAudioEngine()
    private var logCounter = 0
    private var aiLoopJob: Job? = null
    private var bubbleJob: Job? = null
    private var pendingDeck: List<TarocchinoCard> = emptyList()
    private var easterTapCount = 0
    private var lastEasterTapMs = 0L

    init {
        prepareNewMatch(mode = GameMode.QUATTRO_SCARTATE, difficulty = BotDifficulty.MIXED, showPicker = true)
    }

    /**
     * Generates a fresh randomized non-fixed assignment for MIXED mode so every bot
     * (North, East, West) plays at a different level.
     */
    private fun assignSeatDifficulties(difficulty: BotDifficulty): Map<PlayerSeat, BotDifficulty> {
        val aiSeats = listOf(PlayerSeat.NORTH, PlayerSeat.EAST, PlayerSeat.WEST)
        if (difficulty != BotDifficulty.MIXED) {
            return aiSeats.associateWith { difficulty }
        }
        val pool = listOf(BotDifficulty.EASY, BotDifficulty.MEDIUM, BotDifficulty.HARD).shuffled(rng)
        return aiSeats.mapIndexed { idx, seat -> seat to pool[idx] }.toMap()
    }

    fun setDifficulty(difficulty: BotDifficulty) {
        _uiState.update {
            it.copy(
                difficulty = difficulty,
                seatDifficulties = assignSeatDifficulties(difficulty)
            )
        }
    }

    fun setLanguage(lang: GameLanguage) {
        _uiState.update { it.copy(language = lang) }
    }

    fun setGameSpeed(speed: GameSpeed) {
        _uiState.update { it.copy(gameSpeed = speed) }
    }

    fun toggleTavernFlavor() {
        _uiState.update { state ->
            val next = !state.tavernFlavorOn
            state.copy(
                tavernFlavorOn = next,
                speechBubble = if (!next) null else state.speechBubble
            )
        }
    }

    fun toggleMute() {
        _uiState.update { state ->
            val next = !state.isMuted
            audio.isMuted = next
            state.copy(isMuted = next)
        }
    }

    fun toggleAccusi() {
        _uiState.update { it.copy(accusiEnabled = !it.accusiEnabled) }
    }

    fun setShowInfoModal(show: Boolean) {
        _uiState.update { it.copy(showInfoModal = show) }
    }

    fun setShowLastTrickModal(show: Boolean) {
        _uiState.update { it.copy(showLastTrickModal = show) }
    }

    fun setShowDebugDrawer(show: Boolean) {
        _uiState.update { it.copy(showDebugDrawer = show) }
    }

    fun setShowExitConfirm(show: Boolean) {
        _uiState.update { it.copy(showExitConfirm = show) }
    }

    fun setShowEasterEggModal(show: Boolean) {
        _uiState.update { it.copy(showEasterEggModal = show) }
    }

    /**
     * Easter egg: tapping the top-left card emblem 5 times opens a table peek modal
     * showing every player's current cards and every bot's actual difficulty level.
     */
    fun onTrumpDeckEmblemTapped() {
        val now = System.currentTimeMillis()
        if (now - lastEasterTapMs > 2500L) {
            easterTapCount = 1
        } else {
            easterTapCount++
        }
        lastEasterTapMs = now
        if (easterTapCount >= 5) {
            easterTapCount = 0
            _uiState.update { it.copy(showEasterEggModal = true) }
        }
    }

    fun inspectCard(card: TarocchinoCard?) {
        _uiState.update { it.copy(inspectedCard = card) }
    }

    fun setFastAutoPlay(fast: Boolean) {
        _uiState.update { it.copy(fastAutoPlay = fast) }
    }

    fun openModePicker() {
        aiLoopJob?.cancel()
        _uiState.update { it.copy(showModePicker = true, autoPlayAll = false, showDebugDrawer = false, aiThinking = false) }
    }

    fun closeModePicker() {
        _uiState.update { it.copy(showModePicker = false) }
        scheduleTurnPump()
    }

    fun toggleAutoPlayAll() {
        val next = !_uiState.value.autoPlayAll
        _uiState.update { it.copy(autoPlayAll = next) }
        if (next) scheduleTurnPump()
    }

    fun startNewMatch(
        mode: GameMode = _uiState.value.gameMode,
        difficulty: BotDifficulty = _uiState.value.difficulty,
        showPicker: Boolean = false
    ) {
        prepareNewMatch(mode = mode, difficulty = difficulty, showPicker = showPicker)
    }

    private fun prepareNewMatch(mode: GameMode, difficulty: BotDifficulty, showPicker: Boolean) {
        aiLoopJob?.cancel()
        logCounter = 0
        val seatDiffs = assignSeatDifficulties(difficulty)
        _uiState.update {
            it.copy(
                gameMode = mode,
                difficulty = difficulty,
                seatDifficulties = seatDiffs,
                showModePicker = showPicker,
                showEasterEggModal = false,
                dealNumber = 1,
                dealer = PlayerSeat.SOUTH,
                noiMatchPoints = 0,
                loroMatchPoints = 0,
                dealHistory = emptyList(),
                latestDealBreakdown = null,
                playLog = emptyList(),
                autoPlayAll = false,
                speechBubble = null,
                accusiEnabled = if (mode == GameMode.OTTOCENTO) true else it.accusiEnabled,
                aiThinking = false
            )
        }
        beginDealShuffleAndCut(dealNumber = 1, dealer = PlayerSeat.SOUTH)
    }

    private fun isMatchComplete(mode: GameMode, dealNumber: Int, noiTotal: Int, loroTotal: Int): Boolean {
        return when (mode) {
            GameMode.QUATTRO_SCARTATE -> dealNumber >= 4
            GameMode.OTTOCENTO -> {
                val target = mode.targetScore ?: 800
                (noiTotal >= target || loroTotal >= target) && noiTotal != loroTotal
            }
        }
    }

    fun startNextDeal() {
        val s = _uiState.value
        if (isMatchComplete(s.gameMode, s.dealNumber, s.noiMatchPoints, s.loroMatchPoints)) {
            _uiState.update { it.copy(phase = GamePhase.MATCH_END, autoPlayAll = false) }
            return
        }
        beginDealShuffleAndCut(dealNumber = s.dealNumber + 1, dealer = s.dealer.nextCounterClockwise())
    }

    /**
     * On-demand Auto-Move for South when unsure how to play:
     * uses Hard (Monte Carlo PIMC) to play the best move immediately.
     */
    fun triggerSouthAutoMove() {
        val s = _uiState.value
        if (s.autoPlayAll || s.aiThinking) return
        when (s.phase) {
            GamePhase.CUTTING -> {
                if (s.cutter == PlayerSeat.SOUTH && !s.cutAnimating) {
                    val idx = 16 + rng.nextInt(30)
                    performCutAndDeal(idx)
                }
            }
            GamePhase.DISCARDING -> {
                if (s.dealer == PlayerSeat.SOUTH) {
                    val hand = s.hands[PlayerSeat.SOUTH].orEmpty()
                    val chosen = TarocchinoAi.chooseDiscards(hand, BotDifficulty.HARD)
                    applyDealerDiscard(PlayerSeat.SOUTH, chosen)
                }
            }
            GamePhase.PLAYING -> {
                if (s.currentTurn == PlayerSeat.SOUTH) {
                    val hand = s.hands[PlayerSeat.SOUTH].orEmpty()
                    val legal = TarocchinoRules.getLegalMoves(hand, s.currentTrick)
                    val handCounts = s.hands.mapValues { it.value.size }
                    _uiState.update { it.copy(aiThinking = true) }
                    viewModelScope.launch {
                        val decision = withContext(Dispatchers.Default) {
                            TarocchinoAi.chooseCard(
                                seat = PlayerSeat.SOUTH,
                                hand = hand,
                                currentTrick = s.currentTrick,
                                trickNumber = s.trickNumber,
                                difficulty = BotDifficulty.HARD,
                                seenCardIds = s.seenCardIds,
                                remainingHandCounts = handCounts,
                                voidSuits = s.voidSuits,
                                monteCarloSamples = 64
                            )
                        }
                        playCardInternal(
                            seat = PlayerSeat.SOUTH,
                            card = decision.card,
                            legalMoves = legal,
                            note = "auto-move ${decision.note}",
                            phraseKey = decision.osteriaPhrase
                        )
                    }
                }
            }
            else -> Unit
        }
    }

    private fun beginDealShuffleAndCut(dealNumber: Int, dealer: PlayerSeat) {
        aiLoopJob?.cancel()
        val rawDeck = TarocchinoDeck.createDeck()
        pendingDeck = TarocchinoAi.shuffleRealistically(rawDeck)
        val deckSum = pendingDeck.sumOf { it.pointValue }
        val fingerprint = TarocchinoAi.auditFingerprint(pendingDeck)
        val cutter = dealer.previousClockwise()
        val defaultCut = 16 + rng.nextInt(31)

        _uiState.update {
            it.copy(
                dealNumber = dealNumber,
                trickNumber = 1,
                dealer = dealer,
                cutter = cutter,
                cutPosition = defaultCut,
                cutAnimating = false,
                dealingCount = 0,
                dealingTargetSeat = null,
                currentTurn = dealer.nextCounterClockwise(),
                phase = GamePhase.CUTTING,
                hands = PlayerSeat.entries.associateWith { emptyList() },
                selectedDiscards = emptyList(),
                currentTrick = emptyList(),
                lastTrickOutcome = null,
                trickResolvingBanner = null,
                noiPile = emptyList(),
                loroPile = emptyList(),
                noiTricksWon = 0,
                loroTricksWon = 0,
                dealAccusi = emptyList(),
                latestDealBreakdown = null,
                seenCardIds = emptySet(),
                voidSuits = PlayerSeat.entries.associateWith { emptySet() },
                deckInvariantSum = deckSum,
                deckFingerprint = fingerprint,
                aiThinking = false
            )
        }

        if (!_uiState.value.showModePicker) {
            if (cutter != PlayerSeat.SOUTH || _uiState.value.autoPlayAll) {
                scheduleTurnPump()
            }
        }
    }

    fun updateCutPosition(pos: Int) {
        val s = _uiState.value
        if (s.phase != GamePhase.CUTTING || s.cutAnimating) return
        _uiState.update { it.copy(cutPosition = pos.coerceIn(10, 52)) }
    }

    fun confirmCut() {
        val s = _uiState.value
        if (s.phase != GamePhase.CUTTING || s.cutAnimating) return
        performCutAndDeal(s.cutPosition)
    }

    private fun performCutAndDeal(cutIdx: Int) {
        aiLoopJob?.cancel()
        val s = _uiState.value
        val fast = s.autoPlayAll && s.fastAutoPlay
        val cutDeck = TarocchinoAi.cutDeck(pendingDeck, cutIdx)
        pendingDeck = cutDeck
        val cutFingerprint = TarocchinoAi.auditFingerprint(cutDeck)

        val cutLog = PlayLogEntry(
            id = ++logCounter,
            dealNumber = s.dealNumber,
            trickNumber = 0,
            seat = s.cutter,
            ledSuit = null,
            legalMoveIds = emptyList(),
            chosenCard = cutDeck.first(),
            note = "deck cut at #$cutIdx / 62 • sha256:$cutFingerprint"
        )

        _uiState.update {
            it.copy(
                cutPosition = cutIdx,
                cutAnimating = true,
                deckFingerprint = cutFingerprint,
                playLog = (listOf(cutLog) + it.playLog).take(160)
            )
        }

        if (!fast) audio.playDeckCut()

        aiLoopJob = viewModelScope.launch {
            delay(if (fast) 70L else 520L)
            runDealingAnimation(cutDeck, s.dealer, fast)
        }
    }

    fun skipDealingAnimation() {
        val s = _uiState.value
        if (s.phase != GamePhase.DEALING || pendingDeck.size != 62) return
        aiLoopJob?.cancel()
        audio.playTrickSweep()
        finishDealingFromDeck(pendingDeck, s.dealer)
    }

    private fun finishDealingFromDeck(deck: List<TarocchinoCard>, dealer: PlayerSeat) {
        val targetHands = PlayerSeat.entries.associateWith { mutableListOf<TarocchinoCard>() }.toMutableMap()
        val dealOrder = buildDealOrder(dealer)
        dealOrder.forEachIndexed { idx, seat -> targetHands[seat]!!.add(deck[idx]) }

        val finalSortedHands = targetHands.mapValues { (_, list) -> list.sortedBy { it.sortOrder } }
        val accusi = PlayerSeat.entries.flatMap { seat ->
            TarocchinoRules.computeAccusi(seat, finalSortedHands[seat].orEmpty())
        }
        val firstLeader = dealer.nextCounterClockwise()

        _uiState.update {
            it.copy(
                hands = finalSortedHands,
                dealingCount = 62,
                dealingTargetSeat = null,
                dealAccusi = accusi,
                currentTurn = firstLeader,
                phase = GamePhase.DISCARDING
            )
        }

        if (!_uiState.value.showModePicker && (dealer != PlayerSeat.SOUTH || _uiState.value.autoPlayAll)) {
            scheduleTurnPump()
        }
    }

    private fun buildDealOrder(dealer: PlayerSeat): List<PlayerSeat> = buildList {
        repeat(15) {
            var s = dealer.nextCounterClockwise()
            repeat(4) {
                add(s)
                s = s.nextCounterClockwise()
            }
        }
        add(dealer)
        add(dealer)
    }

    private suspend fun runDealingAnimation(deck: List<TarocchinoCard>, dealer: PlayerSeat, fast: Boolean) {
        val targetHands = PlayerSeat.entries.associateWith { mutableListOf<TarocchinoCard>() }.toMutableMap()
        val dealOrder = buildDealOrder(dealer)
        val dealStepDelay = _uiState.value.gameSpeed.dealStepMs

        _uiState.update {
            it.copy(
                phase = GamePhase.DEALING,
                cutAnimating = false,
                dealingCount = 0
            )
        }

        if (!fast) {
            dealOrder.forEachIndexed { idx, seat ->
                targetHands[seat]!!.add(deck[idx])
                if (idx % 2 == 1 || idx == dealOrder.lastIndex) {
                    val snapshot = targetHands.mapValues { (p, list) ->
                        if (p == PlayerSeat.SOUTH) list.sortedBy { it.sortOrder } else list.toList()
                    }
                    _uiState.update {
                        it.copy(
                            hands = snapshot,
                            dealingCount = idx + 1,
                            dealingTargetSeat = seat
                        )
                    }
                    if (idx % 6 == 1) audio.playDealTick()
                    delay(dealStepDelay)
                }
            }
        }

        finishDealingFromDeck(deck, dealer)
    }

    fun toggleDiscardSelection(card: TarocchinoCard) {
        val s = _uiState.value
        if (s.phase != GamePhase.DISCARDING || s.dealer != PlayerSeat.SOUTH) return

        val current = s.selectedDiscards.toMutableList()
        if (current.any { it.id == card.id }) {
            current.removeAll { it.id == card.id }
            _uiState.update { it.copy(selectedDiscards = current) }
            return
        }
        if (current.size >= 2) return
        val legal = TarocchinoRules.getLegalDiscards(s.hands[PlayerSeat.SOUTH].orEmpty(), current)
        if (legal.none { it.id == card.id }) return
        current += card
        _uiState.update { it.copy(selectedDiscards = current) }
    }

    fun autoSelectAndConfirmSouthDiscard() {
        val s = _uiState.value
        if (s.phase != GamePhase.DISCARDING || s.dealer != PlayerSeat.SOUTH) return
        val hand = s.hands[PlayerSeat.SOUTH].orEmpty()
        val chosen = TarocchinoAi.chooseDiscards(hand, BotDifficulty.HARD)
        applyDealerDiscard(PlayerSeat.SOUTH, chosen)
    }

    fun confirmSouthDiscard() {
        val s = _uiState.value
        if (s.phase != GamePhase.DISCARDING || s.dealer != PlayerSeat.SOUTH) return
        if (s.selectedDiscards.size != 2) return
        applyDealerDiscard(PlayerSeat.SOUTH, s.selectedDiscards)
    }

    private fun applyDealerDiscard(dealer: PlayerSeat, discards: List<TarocchinoCard>) {
        val s = _uiState.value
        val hand = s.hands[dealer].orEmpty().toMutableList()
        val discardIds = discards.map { it.id }.toSet()
        hand.removeAll { it.id in discardIds }
        val updatedHands = s.hands.toMutableMap().apply { put(dealer, hand.sortedBy { it.sortOrder }) }

        val noiPile = if (dealer.team == Team.NOI) s.noiPile + discards else s.noiPile
        val loroPile = if (dealer.team == Team.LORO) s.loroPile + discards else s.loroPile
        if (!(s.autoPlayAll && s.fastAutoPlay)) audio.playCardLay(isTrump = false)

        val entry = PlayLogEntry(
            id = ++logCounter,
            dealNumber = s.dealNumber,
            trickNumber = 0,
            seat = dealer,
            ledSuit = null,
            legalMoveIds = emptyList(),
            chosenCard = discards.first(),
            note = "scartata (2 cards -> ${dealer.team.name} pile)"
        )

        val firstLeader = dealer.nextCounterClockwise()
        _uiState.update {
            it.copy(
                hands = updatedHands,
                selectedDiscards = emptyList(),
                noiPile = noiPile,
                loroPile = loroPile,
                currentTurn = firstLeader,
                phase = GamePhase.PLAYING,
                playLog = (listOf(entry) + it.playLog).take(160)
            )
        }
        scheduleTurnPump()
    }

    fun onSouthCardTap(card: TarocchinoCard) {
        val s = _uiState.value
        when (s.phase) {
            GamePhase.DISCARDING -> {
                if (s.dealer == PlayerSeat.SOUTH) {
                    toggleDiscardSelection(card)
                }
            }
            GamePhase.PLAYING -> {
                if (s.currentTurn == PlayerSeat.SOUTH && !s.autoPlayAll) {
                    val hand = s.hands[PlayerSeat.SOUTH].orEmpty()
                    val legal = TarocchinoRules.getLegalMoves(hand, s.currentTrick)
                    if (legal.any { it.id == card.id }) {
                        val phrase = when {
                            card.isMatto -> OsteriaPhraseKey.COPRIRSI_MATTO
                            card.trionfoKind == TrionfoKind.BEGATO -> OsteriaPhraseKey.SALVARE_BEGATO
                            else -> null
                        }
                        playCardInternal(
                            seat = PlayerSeat.SOUTH,
                            card = card,
                            legalMoves = legal,
                            note = if (card.isMatto) "Matto kept by owner" else "player choice",
                            phraseKey = phrase
                        )
                    }
                }
            }
            else -> Unit
        }
    }

    private fun playCardInternal(
        seat: PlayerSeat,
        card: TarocchinoCard,
        legalMoves: List<TarocchinoCard>,
        note: String,
        phraseKey: OsteriaPhraseKey?
    ) {
        val s = _uiState.value
        val hand = s.hands[seat].orEmpty().filterNot { it.id == card.id }
        val updatedHands = s.hands.toMutableMap().apply { put(seat, hand) }
        val ledSuitBefore = TarocchinoRules.getLedSuit(s.currentTrick)
        val newPlay = TrickPlay(seat = seat, card = card, playOrder = s.currentTrick.size)
        val updatedTrick = s.currentTrick + newPlay
        val updatedSeen = s.seenCardIds + card.id
        // Track void suits whenever a non-Matto play fails to follow the led suit (matching Oh! Well)
        val updatedVoids = if (ledSuitBefore != null && !card.isMatto && card.suit != ledSuitBefore) {
            val prev = s.voidSuits[seat].orEmpty()
            s.voidSuits.toMutableMap().apply { put(seat, prev + ledSuitBefore) }
        } else {
            s.voidSuits
        }

        val logEntry = PlayLogEntry(
            id = ++logCounter,
            dealNumber = s.dealNumber,
            trickNumber = s.trickNumber,
            seat = seat,
            ledSuit = ledSuitBefore,
            legalMoveIds = legalMoves.map { it.shortCornerLabel + it.suit.name.take(1) },
            chosenCard = card,
            note = note
        )

        if (phraseKey != null && s.tavernFlavorOn) {
            emitBubble(seat, phraseKey)
        }
        if (!(s.autoPlayAll && s.fastAutoPlay)) {
            audio.playCardLay(isTrump = card.suit.isTrump)
        }

        if (updatedTrick.size < 4) {
            val nextTurn = seat.nextCounterClockwise()
            _uiState.update {
                it.copy(
                    hands = updatedHands,
                    currentTrick = updatedTrick,
                    currentTurn = nextTurn,
                    seenCardIds = updatedSeen,
                    voidSuits = updatedVoids,
                    aiThinking = false,
                    playLog = (listOf(logEntry) + it.playLog).take(160)
                )
            }
            scheduleTurnPump()
        } else {
            val outcome = TarocchinoRules.determineTrickWinner(updatedTrick, s.trickNumber)
            val resolvedLog = logEntry.copy(
                trickWinner = outcome.winner,
                winReason = outcome.reasonCode
            )
            _uiState.update {
                it.copy(
                    hands = updatedHands,
                    currentTrick = updatedTrick,
                    seenCardIds = updatedSeen,
                    voidSuits = updatedVoids,
                    phase = GamePhase.TRICK_RESOLVING,
                    trickResolvingBanner = outcome,
                    lastTrickOutcome = outcome,
                    aiThinking = false,
                    playLog = (listOf(resolvedLog) + it.playLog).take(160)
                )
            }
            scheduleTurnPump()
        }
    }

    private fun finalizeResolvedTrick() {
        val s = _uiState.value
        val outcome = s.trickResolvingBanner ?: return

        val noiNewCards = mutableListOf<TarocchinoCard>()
        val loroNewCards = mutableListOf<TarocchinoCard>()
        for (play in outcome.plays) {
            val recipientTeam = if (play.card.isMatto) play.seat.team else outcome.winner.team
            if (recipientTeam == Team.NOI) noiNewCards += play.card else loroNewCards += play.card
        }

        val updatedNoiPile = s.noiPile + noiNewCards
        val updatedLoroPile = s.loroPile + loroNewCards
        val noiWins = s.noiTricksWon + if (outcome.winner.team == Team.NOI) 1 else 0
        val loroWins = s.loroTricksWon + if (outcome.winner.team == Team.LORO) 1 else 0
        val playAudio = !(s.autoPlayAll && s.fastAutoPlay)

        if (s.trickNumber >= 15) {
            val breakdown = TarocchinoRules.computeDealScore(
                dealNumber = s.dealNumber,
                dealer = s.dealer,
                noiPile = updatedNoiPile,
                loroPile = updatedLoroPile,
                lastTrickWinner = outcome.winner.team,
                noiAccusiBonus = s.noiDealAccusi,
                loroAccusiBonus = s.loroDealAccusi
            )
            val nextHistory = s.dealHistory + breakdown
            val noiTotalMatch = s.noiMatchPoints + breakdown.noiGrandTotal
            val loroTotalMatch = s.loroMatchPoints + breakdown.loroGrandTotal

            val endPhase = if (isMatchComplete(s.gameMode, s.dealNumber, noiTotalMatch, loroTotalMatch)) {
                GamePhase.MATCH_END
            } else {
                GamePhase.DEAL_END
            }
            if (playAudio) {
                val noiWon = if (endPhase == GamePhase.MATCH_END) noiTotalMatch >= loroTotalMatch
                else breakdown.noiGrandTotal >= breakdown.loroGrandTotal
                if (noiWon) audio.playDealWonChord() else audio.playDealLostMotif()
            }
            _uiState.update {
                it.copy(
                    noiPile = updatedNoiPile,
                    loroPile = updatedLoroPile,
                    noiTricksWon = noiWins,
                    loroTricksWon = loroWins,
                    currentTrick = emptyList(),
                    trickResolvingBanner = null,
                    latestDealBreakdown = breakdown,
                    dealHistory = nextHistory,
                    noiMatchPoints = noiTotalMatch,
                    loroMatchPoints = loroTotalMatch,
                    phase = endPhase,
                    autoPlayAll = if (endPhase == GamePhase.MATCH_END) false else it.autoPlayAll
                )
            }
            if (endPhase == GamePhase.DEAL_END && _uiState.value.autoPlayAll) {
                scheduleTurnPump()
            }
        } else {
            if (playAudio) audio.playTrickSweep()
            _uiState.update {
                it.copy(
                    noiPile = updatedNoiPile,
                    loroPile = updatedLoroPile,
                    noiTricksWon = noiWins,
                    loroTricksWon = loroWins,
                    currentTrick = emptyList(),
                    trickResolvingBanner = null,
                    trickNumber = s.trickNumber + 1,
                    currentTurn = outcome.winner,
                    phase = GamePhase.PLAYING
                )
            }
            scheduleTurnPump()
        }
    }

    fun stepSingleAction() {
        aiLoopJob?.cancel()
        viewModelScope.launch { executeImmediateStep() }
    }

    fun stepFullTrick() {
        aiLoopJob?.cancel()
        viewModelScope.launch {
            var guard = 0
            while (guard < 10) {
                guard++
                val s = _uiState.value
                if (s.phase == GamePhase.DEAL_END || s.phase == GamePhase.MATCH_END) break
                val prevPhase = s.phase
                executeImmediateStep()
                if (prevPhase == GamePhase.TRICK_RESOLVING) break
            }
        }
    }

    private suspend fun executeImmediateStep() {
        val s = _uiState.value
        when (s.phase) {
            GamePhase.CUTTING -> {
                val autoCut = 14 + rng.nextInt(34)
                val cutDeck = TarocchinoAi.cutDeck(pendingDeck, autoCut)
                pendingDeck = cutDeck
                runDealingAnimation(cutDeck, s.dealer, fast = true)
            }
            GamePhase.DEALING -> Unit
            GamePhase.DISCARDING -> {
                val seatDiff = s.botDifficultyFor(s.dealer)
                val hand = s.hands[s.dealer].orEmpty()
                val chosen = TarocchinoAi.chooseDiscards(hand, seatDiff)
                applyDealerDiscard(s.dealer, chosen)
            }
            GamePhase.PLAYING -> {
                val seat = s.currentTurn
                val seatDiff = s.botDifficultyFor(seat)
                val hand = s.hands[seat].orEmpty()
                val legal = TarocchinoRules.getLegalMoves(hand, s.currentTrick)
                val handCounts = s.hands.mapValues { it.value.size }
                if (seatDiff == BotDifficulty.HARD) {
                    _uiState.update { it.copy(aiThinking = true) }
                }
                val decision = withContext(Dispatchers.Default) {
                    TarocchinoAi.chooseCard(
                        seat = seat,
                        hand = hand,
                        currentTrick = s.currentTrick,
                        trickNumber = s.trickNumber,
                        difficulty = seatDiff,
                        seenCardIds = s.seenCardIds,
                        remainingHandCounts = handCounts,
                        voidSuits = s.voidSuits,
                        monteCarloSamples = if (s.autoPlayAll && s.fastAutoPlay) 16 else 64
                    )
                }
                playCardInternal(
                    seat = seat,
                    card = decision.card,
                    legalMoves = legal,
                    note = "[${seatDiff.name.take(1)}] ${decision.note}",
                    phraseKey = decision.osteriaPhrase
                )
            }
            GamePhase.TRICK_RESOLVING -> {
                finalizeResolvedTrick()
            }
            GamePhase.DEAL_END -> {
                startNextDeal()
            }
            GamePhase.MATCH_END -> Unit
        }
    }

    private fun scheduleTurnPump() {
        aiLoopJob?.cancel()
        aiLoopJob = viewModelScope.launch {
            val s = _uiState.value
            if (s.showModePicker) return@launch
            val isFast = s.autoPlayAll && s.fastAutoPlay
            val stepDelay = if (isFast) 90L else s.gameSpeed.stepDelayMs
            val resolveDelay = if (isFast) 160L else s.gameSpeed.resolveDelayMs

            when (s.phase) {
                GamePhase.CUTTING -> {
                    if (s.cutter != PlayerSeat.SOUTH || s.autoPlayAll) {
                        delay(if (isFast) 70L else 780L)
                        val cutIdx = 14 + rng.nextInt(34)
                        performCutAndDeal(cutIdx)
                    }
                }
                GamePhase.DEALING -> Unit
                GamePhase.DISCARDING -> {
                    if (s.dealer != PlayerSeat.SOUTH || s.autoPlayAll) {
                        delay(stepDelay)
                        executeImmediateStep()
                    }
                }
                GamePhase.PLAYING -> {
                    if (s.currentTurn != PlayerSeat.SOUTH || s.autoPlayAll) {
                        delay(stepDelay)
                        executeImmediateStep()
                    }
                }
                GamePhase.TRICK_RESOLVING -> {
                    delay(resolveDelay)
                    finalizeResolvedTrick()
                }
                GamePhase.DEAL_END -> {
                    if (s.autoPlayAll) {
                        delay(if (isFast) 500L else 1800L)
                        startNextDeal()
                    }
                }
                GamePhase.MATCH_END -> Unit
            }
        }
    }

    private fun emitBubble(seat: PlayerSeat, key: OsteriaPhraseKey) {
        bubbleJob?.cancel()
        _uiState.update { it.copy(speechBubble = SpeechBubble(seat, key)) }
        bubbleJob = viewModelScope.launch {
            delay(2300L)
            _uiState.update { cur ->
                if (cur.speechBubble?.phraseKey == key && cur.speechBubble.seat == seat) {
                    cur.copy(speechBubble = null)
                } else cur
            }
        }
    }
}
