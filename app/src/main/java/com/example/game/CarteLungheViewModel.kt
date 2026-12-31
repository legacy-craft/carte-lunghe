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
    val difficulty: BotDifficulty = BotDifficulty.MEDIUM,
    val cardStyle: CardStyle = CardStyle.BOLOGNESE_MAMLUK,
    val gameSpeed: GameSpeed = GameSpeed.NORMAL,
    val deckFingerprint: String = "",
    val seatDifficulties: Map<PlayerSeat, BotDifficulty> = mapOf(
        PlayerSeat.NORTH to BotDifficulty.MEDIUM,
        PlayerSeat.EAST to BotDifficulty.MEDIUM,
        PlayerSeat.WEST to BotDifficulty.MEDIUM
    ),
    val showModePicker: Boolean = true,
    val showExitConfirm: Boolean = false,
    val showEasterEggModal: Boolean = false,
    val language: GameLanguage = GameLanguage.fromSystemLocale(),
    val isMuted: Boolean = false,
    val showInfoModal: Boolean = false,
    val showLastTrickModal: Boolean = false,
    val inspectedCard: TarocchinoCard? = null,
    val hasStartedMatch: Boolean = false,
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
    val dealerMonte: List<TarocchinoCard> = emptyList(),
    val currentTrick: List<TrickPlay> = emptyList(),
    val lastTrickOutcome: TrickOutcome? = null,
    val trickResolvingBanner: TrickOutcome? = null,
    val noiPile: List<TarocchinoCard> = emptyList(),
    val loroPile: List<TarocchinoCard> = emptyList(),
    val mattoDebtTeam: Team? = null,
    val noiTricksWon: Int = 0,
    val loroTricksWon: Int = 0,
    val handDeclarations: Map<PlayerSeat, PlayerHandDeclaration> = emptyMap(),
    val pendingSouthDeclaration: CombinationSummary? = null,
    val southCombinationCardIds: Set<String> = emptySet(),
    val noiMatchPoints: Int = 0,
    val loroMatchPoints: Int = 0,
    val dealHistory: List<DealScoreBreakdown> = emptyList(),
    val latestDealBreakdown: DealScoreBreakdown? = null,
    val seenCardIds: Set<String> = emptySet(),
    val voidSuits: Map<PlayerSeat, Set<Suit>> = PlayerSeat.entries.associateWith { emptySet() },
    val aiThinking: Boolean = false
) {
    val legalSouthMoves: Set<String>
        get() {
            val southHand = hands[PlayerSeat.SOUTH].orEmpty()
            return when (phase) {
                GamePhase.DISCARDING -> {
                    if (dealer == PlayerSeat.SOUTH && selectedDiscards.size < 2) {
                        TarocchinoRules.getLegalDiscards(southHand, selectedDiscards).map { it.id }.toSet() +
                            selectedDiscards.map { it.id }.toSet()
                    } else if (dealer == PlayerSeat.SOUTH) {
                        selectedDiscards.map { it.id }.toSet()
                    } else emptySet()
                }
                GamePhase.PLAYING -> {
                    if (currentTurn == PlayerSeat.SOUTH) {
                        TarocchinoRules.getLegalMoves(southHand, currentTrick).map { it.id }.toSet()
                    } else emptySet()
                }
                else -> emptySet()
            }
        }

    val currentLedSuit: Suit?
        get() = TarocchinoRules.getLedSuit(currentTrick)

    val liveNoiPilePts: Int
        get() = if (phase == GamePhase.DEAL_END || phase == GamePhase.MATCH_END) 0
        else noiPile.sumOf { it.halfPointWeight } / 2

    val liveLoroPilePts: Int
        get() = if (phase == GamePhase.DEAL_END || phase == GamePhase.MATCH_END) 0
        else loroPile.sumOf { it.halfPointWeight } / 2

    val noiDeclaredBonus: Int
        get() = handDeclarations.values.filter { it.team == Team.NOI }.sumOf { it.summary.totalPoints }

    val loroDeclaredBonus: Int
        get() = handDeclarations.values.filter { it.team == Team.LORO }.sumOf { it.summary.totalPoints }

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
    private var aiLoopJob: Job? = null
    private var pendingDeck: List<TarocchinoCard> = emptyList()
    private var easterTapCount = 0
    private var lastEasterTapMs = 0L

    init {
        prepareNewMatch(mode = GameMode.QUATTRO_SCARTATE, difficulty = BotDifficulty.MEDIUM, showPicker = true)
    }

    private fun assignSeatDifficulties(difficulty: BotDifficulty): Map<PlayerSeat, BotDifficulty> {
        val aiSeats = listOf(PlayerSeat.NORTH, PlayerSeat.EAST, PlayerSeat.WEST)
        if (difficulty != BotDifficulty.MIXED) {
            return aiSeats.associateWith { difficulty }
        }
        val pool = listOf(BotDifficulty.EASY, BotDifficulty.MEDIUM, BotDifficulty.HARD).shuffled(rng)
        return aiSeats.mapIndexed { idx, seat -> seat to pool[idx] }.toMap()
    }

    fun setDifficulty(difficulty: BotDifficulty) {
        _uiState.update { state ->
            state.copy(
                difficulty = difficulty,
                seatDifficulties = assignSeatDifficulties(difficulty)
            )
        }
    }

    fun toggleCardStyle() {
        _uiState.update { state ->
            val next = if (state.cardStyle == CardStyle.BOLOGNESE_MAMLUK) {
                CardStyle.FRENCH_PLUS
            } else {
                CardStyle.BOLOGNESE_MAMLUK
            }
            state.copy(cardStyle = next)
        }
    }

    fun setLanguage(lang: GameLanguage) {
        _uiState.update { it.copy(language = lang) }
    }

    fun setGameSpeed(speed: GameSpeed) {
        _uiState.update { it.copy(gameSpeed = speed) }
    }

    fun toggleMute() {
        _uiState.update { state ->
            val next = !state.isMuted
            audio.isMuted = next
            state.copy(isMuted = next)
        }
    }

    fun setShowInfoModal(show: Boolean) {
        _uiState.update { it.copy(showInfoModal = show) }
    }

    fun setShowLastTrickModal(show: Boolean) {
        _uiState.update { it.copy(showLastTrickModal = show) }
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

    fun openModePicker() {
        aiLoopJob?.cancel()
        _uiState.update { it.copy(showModePicker = true, aiThinking = false) }
    }

    fun closeModePicker() {
        _uiState.update { it.copy(showModePicker = false) }
        scheduleTurnPump()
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
        val seatDiffs = assignSeatDifficulties(difficulty)
        _uiState.update { state ->
            state.copy(
                gameMode = mode,
                difficulty = difficulty,
                seatDifficulties = seatDiffs,
                showModePicker = showPicker,
                showEasterEggModal = false,
                hasStartedMatch = !showPicker,
                dealNumber = 1,
                dealer = PlayerSeat.SOUTH,
                noiMatchPoints = 0,
                loroMatchPoints = 0,
                dealHistory = emptyList(),
                latestDealBreakdown = null,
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
            _uiState.update { it.copy(phase = GamePhase.MATCH_END) }
            return
        }
        beginDealShuffleAndCut(dealNumber = s.dealNumber + 1, dealer = s.dealer.nextCounterClockwise())
    }

    /**
     * On-demand Auto-Move for South: cuts, discards, declares, or plays a strong legal move.
     */
    fun triggerSouthAutoMove() {
        val s = _uiState.value
        if (s.aiThinking) return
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
            GamePhase.DECLARING -> {
                confirmSouthDeclaration(declare = true)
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
                                searchSamples = 64
                            )
                        }
                        playCardInternal(
                            seat = PlayerSeat.SOUTH,
                            card = decision.card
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
                dealerMonte = emptyList(),
                currentTrick = emptyList(),
                lastTrickOutcome = null,
                trickResolvingBanner = null,
                noiPile = emptyList(),
                loroPile = emptyList(),
                mattoDebtTeam = null,
                noiTricksWon = 0,
                loroTricksWon = 0,
                handDeclarations = emptyMap(),
                pendingSouthDeclaration = null,
                southCombinationCardIds = emptySet(),
                latestDealBreakdown = null,
                seenCardIds = emptySet(),
                voidSuits = PlayerSeat.entries.associateWith { emptySet() },
                deckFingerprint = fingerprint,
                aiThinking = false
            )
        }

        if (!_uiState.value.showModePicker && cutter != PlayerSeat.SOUTH) {
            scheduleTurnPump()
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
        val cutDeck = TarocchinoAi.cutDeck(pendingDeck, cutIdx)
        pendingDeck = cutDeck
        val cutFingerprint = TarocchinoAi.auditFingerprint(cutDeck)

        _uiState.update {
            it.copy(
                cutPosition = cutIdx,
                cutAnimating = true,
                deckFingerprint = cutFingerprint,
                hasStartedMatch = true
            )
        }

        audio.playDeckCut()

        aiLoopJob = viewModelScope.launch {
            delay(520L)
            runDealingAnimation(cutDeck, s.dealer)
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
        val firstLeader = dealer.nextCounterClockwise()

        _uiState.update {
            it.copy(
                hands = finalSortedHands,
                dealingCount = 62,
                dealingTargetSeat = null,
                currentTurn = firstLeader,
                phase = GamePhase.DISCARDING
            )
        }

        if (!_uiState.value.showModePicker && dealer != PlayerSeat.SOUTH) {
            scheduleTurnPump()
        }
    }

    /**
     * Traditional Bolognese deal order: 3 counter-clockwise rounds of 5-card packets
     * starting to the dealer's right, plus the final 2 cards to the dealer (total 62).
     */
    private fun buildDealOrder(dealer: PlayerSeat): List<PlayerSeat> = buildList {
        repeat(3) {
            var s = dealer.nextCounterClockwise()
            repeat(4) {
                repeat(5) { add(s) }
                s = s.nextCounterClockwise()
            }
        }
        add(dealer)
        add(dealer)
    }

    private suspend fun runDealingAnimation(deck: List<TarocchinoCard>, dealer: PlayerSeat) {
        val targetHands = PlayerSeat.entries.associateWith { mutableListOf<TarocchinoCard>() }.toMutableMap()
        val dealOrder = buildDealOrder(dealer)
        val packetDelayMs = (_uiState.value.gameSpeed.dealStepMs * 3.8f).toLong().coerceAtLeast(85L)

        _uiState.update {
            it.copy(
                phase = GamePhase.DEALING,
                cutAnimating = false,
                dealingCount = 0
            )
        }

        var idx = 0
        while (idx < dealOrder.size) {
            val seat = dealOrder[idx]
            val packetEnd = (idx + if (idx < 60) 5 else 2).coerceAtMost(dealOrder.size)
            while (idx < packetEnd) {
                targetHands[dealOrder[idx]]!!.add(deck[idx])
                idx++
            }
            val snapshot = targetHands.mapValues { (p, list) ->
                if (p == PlayerSeat.SOUTH) list.sortedBy { it.sortOrder } else list.toList()
            }
            _uiState.update {
                it.copy(
                    hands = snapshot,
                    dealingCount = idx,
                    dealingTargetSeat = seat
                )
            }
            audio.playDealTick()
            delay(packetDelayMs)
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
        audio.playCardLay(isTrump = false)

        // Official rule: dealer's 2 discarded cards stay in dealerMonte until trick 15;
        // they belong to dealer's team ONLY if they win >= 1 trick, otherwise to opponents (cappotto).
        val firstLeader = dealer.nextCounterClockwise()

        // Compute pre-trick-1 hand declarations (official Cricche / Criccone / Sequenze).
        // In Ottocento (Laghi p. 80), declarations are evaluated strictly in counter-clockwise
        // turn order from the dealer's right, and the first team to reach 800+ wins immediately
        // without playing the deal ("chiusura sull'accuso").
        val southSummary = TarocchinoRules.computeCombinations(updatedHands[PlayerSeat.SOUTH].orEmpty())
        val southComboIds = if (southSummary.totalPoints > 0) {
            TarocchinoRules.identifyCombinationCardIds(updatedHands[PlayerSeat.SOUTH].orEmpty())
        } else {
            emptySet()
        }

        if (s.gameMode == GameMode.OTTOCENTO) {
            val target = s.gameMode.targetScore ?: 800
            val declarations = mutableMapOf<PlayerSeat, PlayerHandDeclaration>()
            var seat = firstLeader
            repeat(4) {
                if (seat == PlayerSeat.SOUTH) {
                    if (southSummary.totalPoints > 0) {
                        _uiState.update {
                            it.copy(
                                hands = updatedHands,
                                selectedDiscards = emptyList(),
                                dealerMonte = discards,
                                handDeclarations = declarations,
                                pendingSouthDeclaration = southSummary,
                                southCombinationCardIds = southComboIds,
                                currentTurn = firstLeader,
                                phase = GamePhase.DECLARING
                            )
                        }
                        return
                    }
                } else {
                    val summary = TarocchinoRules.computeCombinations(updatedHands[seat].orEmpty())
                    val teamSoFar = (if (seat.team == Team.NOI) s.noiMatchPoints else s.loroMatchPoints) +
                        declarations.values.filter { it.team == seat.team }.sumOf { it.summary.totalPoints }
                    val forceDeclare = summary.totalPoints > 0 && teamSoFar + summary.totalPoints >= target
                    if (forceDeclare || TarocchinoAi.shouldDeclareHand(summary, s.botDifficultyFor(seat))) {
                        declarations[seat] = PlayerHandDeclaration(seat, seat.team, summary)
                        val declWin = TarocchinoRules.findDeclarationWinner(
                            dealer = dealer,
                            noiMatchPoints = s.noiMatchPoints,
                            loroMatchPoints = s.loroMatchPoints,
                            targetScore = target,
                            declarations = declarations
                        )
                        if (declWin != null) {
                            finishDealByDeclaration(
                                state = s,
                                dealer = dealer,
                                updatedHands = updatedHands,
                                discards = discards,
                                firstLeader = firstLeader,
                                declarations = declarations,
                                winnerSeat = declWin.first,
                                winnerTeam = declWin.second
                            )
                            return
                        }
                    }
                }
                seat = seat.nextCounterClockwise()
            }

            _uiState.update {
                it.copy(
                    hands = updatedHands,
                    selectedDiscards = emptyList(),
                    dealerMonte = discards,
                    handDeclarations = declarations,
                    pendingSouthDeclaration = null,
                    southCombinationCardIds = emptySet(),
                    currentTurn = firstLeader,
                    phase = GamePhase.PLAYING
                )
            }
            scheduleTurnPump()
            return
        }

        val declarations = mutableMapOf<PlayerSeat, PlayerHandDeclaration>()
        for (seat in listOf(PlayerSeat.NORTH, PlayerSeat.EAST, PlayerSeat.WEST)) {
            val summary = TarocchinoRules.computeCombinations(updatedHands[seat].orEmpty())
            if (TarocchinoAi.shouldDeclareHand(summary, s.botDifficultyFor(seat))) {
                declarations[seat] = PlayerHandDeclaration(seat, seat.team, summary)
            }
        }
        if (southSummary.totalPoints > 0) {
            _uiState.update {
                it.copy(
                    hands = updatedHands,
                    selectedDiscards = emptyList(),
                    dealerMonte = discards,
                    handDeclarations = declarations,
                    pendingSouthDeclaration = southSummary,
                    southCombinationCardIds = southComboIds,
                    currentTurn = firstLeader,
                    phase = GamePhase.DECLARING
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    hands = updatedHands,
                    selectedDiscards = emptyList(),
                    dealerMonte = discards,
                    handDeclarations = declarations,
                    pendingSouthDeclaration = null,
                    southCombinationCardIds = emptySet(),
                    currentTurn = firstLeader,
                    phase = GamePhase.PLAYING
                )
            }
            scheduleTurnPump()
        }
    }

    fun confirmSouthDeclaration(declare: Boolean) {
        val s = _uiState.value
        if (s.phase != GamePhase.DECLARING) return
        val updated = s.handDeclarations.toMutableMap()
        val pending = s.pendingSouthDeclaration
        val keptComboIds = if (declare) s.southCombinationCardIds else emptySet()
        if (declare && pending != null && pending.totalPoints > 0) {
            updated[PlayerSeat.SOUTH] = PlayerHandDeclaration(PlayerSeat.SOUTH, Team.NOI, pending)
        }

        if (s.gameMode == GameMode.OTTOCENTO) {
            val target = s.gameMode.targetScore ?: 800
            val firstLeader = s.dealer.nextCounterClockwise()

            // First check if South's own declaration already wins immediately
            val southWin = TarocchinoRules.findDeclarationWinner(
                dealer = s.dealer,
                noiMatchPoints = s.noiMatchPoints,
                loroMatchPoints = s.loroMatchPoints,
                targetScore = target,
                declarations = updated
            )
            if (southWin != null) {
                finishDealByDeclaration(
                    state = s,
                    dealer = s.dealer,
                    updatedHands = s.hands,
                    discards = s.dealerMonte,
                    firstLeader = firstLeader,
                    declarations = updated,
                    winnerSeat = southWin.first,
                    winnerTeam = southWin.second,
                    southComboIds = keptComboIds
                )
                return
            }

            // Evaluate seats strictly after South in counter-clockwise turn order
            var seat = PlayerSeat.SOUTH.nextCounterClockwise()
            while (seat != firstLeader) {
                val summary = TarocchinoRules.computeCombinations(s.hands[seat].orEmpty())
                val teamSoFar = (if (seat.team == Team.NOI) s.noiMatchPoints else s.loroMatchPoints) +
                    updated.values.filter { it.team == seat.team }.sumOf { it.summary.totalPoints }
                val forceDeclare = summary.totalPoints > 0 && teamSoFar + summary.totalPoints >= target
                if (forceDeclare || TarocchinoAi.shouldDeclareHand(summary, s.botDifficultyFor(seat))) {
                    updated[seat] = PlayerHandDeclaration(seat, seat.team, summary)
                    val declWin = TarocchinoRules.findDeclarationWinner(
                        dealer = s.dealer,
                        noiMatchPoints = s.noiMatchPoints,
                        loroMatchPoints = s.loroMatchPoints,
                        targetScore = target,
                        declarations = updated
                    )
                    if (declWin != null) {
                        finishDealByDeclaration(
                            state = s,
                            dealer = s.dealer,
                            updatedHands = s.hands,
                            discards = s.dealerMonte,
                            firstLeader = firstLeader,
                            declarations = updated,
                            winnerSeat = declWin.first,
                            winnerTeam = declWin.second,
                            southComboIds = keptComboIds
                        )
                        return
                    }
                }
                seat = seat.nextCounterClockwise()
            }
        }

        _uiState.update {
            it.copy(
                handDeclarations = updated,
                pendingSouthDeclaration = null,
                southCombinationCardIds = keptComboIds,
                phase = GamePhase.PLAYING
            )
        }
        scheduleTurnPump()
    }

    private fun finishDealByDeclaration(
        state: GameUiState,
        dealer: PlayerSeat,
        updatedHands: Map<PlayerSeat, List<TarocchinoCard>>,
        discards: List<TarocchinoCard>,
        firstLeader: PlayerSeat,
        declarations: Map<PlayerSeat, PlayerHandDeclaration>,
        winnerSeat: PlayerSeat,
        winnerTeam: Team,
        southComboIds: Set<String> = emptySet()
    ) {
        val noiDecl = mergeDeclaredSummaries(declarations.values.filter { it.team == Team.NOI })
        val loroDecl = mergeDeclaredSummaries(declarations.values.filter { it.team == Team.LORO })
        val breakdown = DealScoreBreakdown(
            dealNumber = state.dealNumber,
            dealer = dealer,
            dealerMadeTrick = true,
            noiCardPoints = 0,
            loroCardPoints = 0,
            lastTrickWinner = winnerTeam,
            noiLastTrickBonus = 0,
            loroLastTrickBonus = 0,
            noiDeclaredBonus = noiDecl.totalPoints,
            loroDeclaredBonus = loroDecl.totalPoints,
            noiDeclaredSummary = noiDecl,
            loroDeclaredSummary = loroDecl,
            noiCapturedSummary = CombinationSummary.EMPTY,
            loroCapturedSummary = CombinationSummary.EMPTY,
            noiCardCount = 0,
            loroCardCount = 0,
            wonByDeclarationSeat = winnerSeat
        )
        if (winnerTeam == Team.NOI) audio.playDealWonChord() else audio.playDealLostMotif()
        _uiState.update {
            it.copy(
                hands = updatedHands,
                selectedDiscards = emptyList(),
                dealerMonte = discards,
                handDeclarations = declarations,
                pendingSouthDeclaration = null,
                southCombinationCardIds = southComboIds,
                currentTurn = firstLeader,
                latestDealBreakdown = breakdown,
                dealHistory = state.dealHistory + breakdown,
                noiMatchPoints = state.noiMatchPoints + breakdown.noiRoundedTotal,
                loroMatchPoints = state.loroMatchPoints + breakdown.loroRoundedTotal,
                phase = GamePhase.MATCH_END
            )
        }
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
                if (s.currentTurn == PlayerSeat.SOUTH && !s.aiThinking) {
                    val hand = s.hands[PlayerSeat.SOUTH].orEmpty()
                    val legal = TarocchinoRules.getLegalMoves(hand, s.currentTrick)
                    if (legal.any { it.id == card.id }) {
                        playCardInternal(
                            seat = PlayerSeat.SOUTH,
                            card = card
                        )
                    }
                }
            }
            else -> Unit
        }
    }

    private fun playCardInternal(
        seat: PlayerSeat,
        card: TarocchinoCard
    ) {
        val s = _uiState.value
        val hand = s.hands[seat].orEmpty().filterNot { it.id == card.id }
        val updatedHands = s.hands.toMutableMap().apply { put(seat, hand) }
        val ledSuitBefore = TarocchinoRules.getLedSuit(s.currentTrick)
        val newPlay = TrickPlay(seat = seat, card = card, playOrder = s.currentTrick.size)
        val updatedTrick = s.currentTrick + newPlay
        val updatedSeen = s.seenCardIds + card.id
        val updatedVoids = if (ledSuitBefore != null && !card.isMatto && card.suit != ledSuitBefore) {
            val prev = s.voidSuits[seat].orEmpty()
            s.voidSuits.toMutableMap().apply { put(seat, prev + ledSuitBefore) }
        } else {
            s.voidSuits
        }

        audio.playCardLay(isTrump = card.suit.isTrump)

        if (updatedTrick.size < 4) {
            val nextTurn = seat.nextCounterClockwise()
            _uiState.update {
                it.copy(
                    hands = updatedHands,
                    currentTrick = updatedTrick,
                    currentTurn = nextTurn,
                    seenCardIds = updatedSeen,
                    voidSuits = updatedVoids,
                    aiThinking = false
                )
            }
            scheduleTurnPump()
        } else {
            val outcome = TarocchinoRules.determineTrickWinner(updatedTrick, s.trickNumber)
            _uiState.update {
                it.copy(
                    hands = updatedHands,
                    currentTrick = updatedTrick,
                    seenCardIds = updatedSeen,
                    voidSuits = updatedVoids,
                    phase = GamePhase.TRICK_RESOLVING,
                    trickResolvingBanner = outcome,
                    lastTrickOutcome = outcome,
                    aiThinking = false
                )
            }
            scheduleTurnPump()
        }
    }

    /**
     * Resolves a completed trick, enforcing the official Scambio del Matto
     * (owner keeps Matto and owes 1 cartaccia to opposing winner), and at trick 15
     * awards the dealer's 2-card monte (or gives it to opponents on cappotto),
     * then scores using official pair-counting (87+6=93) + combinations + rounding to 5.
     */
    private fun finalizeResolvedTrick() {
        val s = _uiState.value
        val outcome = s.trickResolvingBanner ?: return

        val noiPile = s.noiPile.toMutableList()
        val loroPile = s.loroPile.toMutableList()
        var mattoDebtTeam: Team? = s.mattoDebtTeam

        for (play in outcome.plays) {
            val recipientTeam = if (play.card.isMatto) play.seat.team else outcome.winner.team
            if (recipientTeam == Team.NOI) noiPile += play.card else loroPile += play.card
            if (play.card.isMatto && play.seat.team != outcome.winner.team) {
                mattoDebtTeam = play.seat.team
            }
        }

        // Try settling any pending Matto 1-cartaccia debt immediately
        mattoDebtTeam = TarocchinoRules.settleMattoDebtInPlace(mattoDebtTeam, noiPile, loroPile)

        val noiWins = s.noiTricksWon + if (outcome.winner.team == Team.NOI) 1 else 0
        val loroWins = s.loroTricksWon + if (outcome.winner.team == Team.LORO) 1 else 0

        if (s.trickNumber >= 15) {
            val transfer = TarocchinoRules.applyEndOfDealTransfers(
                dealer = s.dealer,
                dealerMonte = s.dealerMonte,
                noiTricksWon = noiWins,
                loroTricksWon = loroWins,
                noiPileIn = noiPile,
                loroPileIn = loroPile,
                pendingMattoDebtTeam = mattoDebtTeam
            )
            val finalNoiPile = transfer.noiPile
            val finalLoroPile = transfer.loroPile
            val dealerMadeTrick = transfer.dealerMadeTrick
            mattoDebtTeam = transfer.mattoDebtTeam

            val noiDeclSummary = mergeDeclaredSummaries(s.handDeclarations.values.filter { it.team == Team.NOI })
            val loroDeclSummary = mergeDeclaredSummaries(s.handDeclarations.values.filter { it.team == Team.LORO })

            val breakdown = TarocchinoRules.computeDealScore(
                dealNumber = s.dealNumber,
                dealer = s.dealer,
                dealerMadeTrick = dealerMadeTrick,
                noiPile = finalNoiPile,
                loroPile = finalLoroPile,
                lastTrickWinner = outcome.winner.team,
                noiDeclaredSummary = noiDeclSummary,
                loroDeclaredSummary = loroDeclSummary,
                combinationsEnabled = true
            )
            val nextHistory = s.dealHistory + breakdown
            // Official Bolognese rule: match totals accumulate ROUNDED deal totals (nearest 5)
            val noiTotalMatch = s.noiMatchPoints + breakdown.noiRoundedTotal
            val loroTotalMatch = s.loroMatchPoints + breakdown.loroRoundedTotal

            val endPhase = if (isMatchComplete(s.gameMode, s.dealNumber, noiTotalMatch, loroTotalMatch)) {
                GamePhase.MATCH_END
            } else {
                GamePhase.DEAL_END
            }
            val noiWon = if (endPhase == GamePhase.MATCH_END) noiTotalMatch >= loroTotalMatch
            else breakdown.noiRoundedTotal >= breakdown.loroRoundedTotal
            if (noiWon) audio.playDealWonChord() else audio.playDealLostMotif()

            _uiState.update {
                it.copy(
                    noiPile = finalNoiPile,
                    loroPile = finalLoroPile,
                    dealerMonte = emptyList(),
                    mattoDebtTeam = mattoDebtTeam,
                    noiTricksWon = noiWins,
                    loroTricksWon = loroWins,
                    currentTrick = emptyList(),
                    trickResolvingBanner = null,
                    latestDealBreakdown = breakdown,
                    dealHistory = nextHistory,
                    noiMatchPoints = noiTotalMatch,
                    loroMatchPoints = loroTotalMatch,
                    phase = endPhase
                )
            }
        } else {
            audio.playTrickSweep()
            _uiState.update {
                it.copy(
                    noiPile = noiPile,
                    loroPile = loroPile,
                    mattoDebtTeam = mattoDebtTeam,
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

    /**
     * Merges individual hand declarations of partners while preserving each player's own
     * Criccone / triple-sequence doubling (official rule: hands are never pooled for declarations).
     */
    private fun mergeDeclaredSummaries(decls: List<PlayerHandDeclaration>): CombinationSummary {
        if (decls.isEmpty()) return CombinationSummary.EMPTY
        val allEntries = decls.flatMap { it.summary.entries }
        val criccheSum = decls.sumOf { it.summary.criccheTotal }
        val seqSum = decls.sumOf { it.summary.sequenzeTotal }
        return CombinationSummary(
            entries = allEntries,
            criccheRaw = criccheSum,
            criccaCount = allEntries.count { it.category == CombinationCategory.CRICCA },
            hasCriccone = false, // Already doubled inside each player's criccheTotal
            sequenzeRaw = seqSum,
            sequenzaCount = allEntries.count { it.category == CombinationCategory.SEQUENZA },
            hasTripleSequence = false // Already doubled inside each player's sequenzeTotal
        )
    }

    private suspend fun executeAiStep() {
        val s = _uiState.value
        when (s.phase) {
            GamePhase.CUTTING -> {
                val autoCut = 14 + rng.nextInt(34)
                performCutAndDeal(autoCut)
            }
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
                        searchSamples = 64
                    )
                }
                playCardInternal(
                    seat = seat,
                    card = decision.card
                )
            }
            GamePhase.TRICK_RESOLVING -> finalizeResolvedTrick()
            else -> Unit
        }
    }

    private fun scheduleTurnPump() {
        aiLoopJob?.cancel()
        aiLoopJob = viewModelScope.launch {
            val s = _uiState.value
            if (s.showModePicker) return@launch
            val stepDelay = s.gameSpeed.stepDelayMs
            val resolveDelay = s.gameSpeed.resolveDelayMs

            when (s.phase) {
                GamePhase.CUTTING -> {
                    if (s.cutter != PlayerSeat.SOUTH) {
                        delay(780L)
                        executeAiStep()
                    }
                }
                GamePhase.DISCARDING -> {
                    if (s.dealer != PlayerSeat.SOUTH) {
                        delay(stepDelay)
                        executeAiStep()
                    }
                }
                GamePhase.PLAYING -> {
                    if (s.currentTurn != PlayerSeat.SOUTH) {
                        delay(stepDelay)
                        executeAiStep()
                    }
                }
                GamePhase.TRICK_RESOLVING -> {
                    delay(resolveDelay)
                    finalizeResolvedTrick()
                }
                else -> Unit
            }
        }
    }
}
