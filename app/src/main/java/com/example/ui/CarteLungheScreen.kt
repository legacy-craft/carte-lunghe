package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.CarteLungheViewModel
import com.example.game.GamePhase
import com.example.game.GameUiState
import com.example.game.Localization
import com.example.game.PlayerSeat
import com.example.game.TarocchinoCard
import com.example.game.Team
import com.example.ui.components.BrassDealerToken
import com.example.ui.components.CardGlossModal
import com.example.ui.components.CartaLungaBack
import com.example.ui.components.CartaLungaView
import com.example.ui.components.DebugAutoPlayDrawer
import com.example.ui.components.EasterEggPeekModal
import com.example.ui.components.ExitAppConfirmDialog
import com.example.ui.components.InfoHistoryModal
import com.example.ui.components.LastTrickModal
import com.example.ui.components.ModePickerOverlay
import com.example.ui.components.OsteriaSpeechBubble
import com.example.ui.components.OsteriaTableSurface
import com.example.ui.components.ScoreSummaryModal
import com.example.ui.theme.BolognaCrimson
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGold
import com.example.ui.theme.DisplaySerif
import com.example.ui.theme.IvoryAged
import com.example.ui.theme.IvoryStock
import com.example.ui.theme.LogMono
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.StatusOkLight
import com.example.ui.theme.WalnutDark

@Composable
fun CarteLungheScreen(
    viewModel: CarteLungheViewModel,
    onExitApp: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = true) {
        when {
            state.showExitConfirm -> viewModel.setShowExitConfirm(false)
            state.showEasterEggModal -> viewModel.setShowEasterEggModal(false)
            state.inspectedCard != null -> viewModel.inspectCard(null)
            state.showLastTrickModal -> viewModel.setShowLastTrickModal(false)
            state.showInfoModal -> viewModel.setShowInfoModal(false)
            state.showDebugDrawer -> viewModel.setShowDebugDrawer(false)
            state.showModePicker && state.playLog.isNotEmpty() -> viewModel.closeModePicker()
            state.showModePicker -> viewModel.setShowExitConfirm(true)
            else -> viewModel.openModePicker()
        }
    }

    OsteriaTableSurface {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            val lang = state.language
            val isSouthDiscard = state.phase == GamePhase.DISCARDING &&
                state.dealer == PlayerSeat.SOUTH && !state.autoPlayAll
            val isSouthTurn = state.phase == GamePhase.PLAYING &&
                state.currentTurn == PlayerSeat.SOUTH && !state.autoPlayAll
            val isSouthCut = state.phase == GamePhase.CUTTING &&
                state.cutter == PlayerSeat.SOUTH && !state.autoPlayAll

            // 1. TOP-LEFT: Mode / Difficulty / Deal / Score Plaque (tap card emblem 5x for Easter egg!)
            ModeAndScorePlaque(
                state = state,
                onEmblemTap = viewModel::onTrumpDeckEmblemTapped,
                modifier = Modifier.align(Alignment.TopStart)
            )

            // 2. TOP-CENTER: North Partner Plaque
            Column(
                modifier = Modifier.align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SeatPlaque(
                    shortLabel = "N",
                    isDealer = state.dealer == PlayerSeat.NORTH,
                    isActive = state.currentTurn == PlayerSeat.NORTH && state.phase == GamePhase.PLAYING,
                    primaryStat = "${state.hands[PlayerSeat.NORTH]?.size ?: 0}c",
                    secondaryStat = Localization.teamLabel(Team.NOI, lang),
                    subLabel = Localization.seatName(PlayerSeat.NORTH, lang)
                )
                SeatBubbleOverlay(state, PlayerSeat.NORTH, Modifier.padding(top = 4.dp))
            }

            // 3. TOP-RIGHT: Clean icon pill (language & difficulty are chosen on the first screen)
            OsteriaActionPill(
                state = state,
                onToggleMute = viewModel::toggleMute,
                onToggleTavern = viewModel::toggleTavernFlavor,
                onToggleAccusi = viewModel::toggleAccusi,
                onOpenInfo = { viewModel.setShowInfoModal(true) },
                onOpenDebug = { viewModel.setShowDebugDrawer(true) },
                onOpenHome = viewModel::openModePicker,
                onRequestExit = { viewModel.setShowExitConfirm(true) },
                modifier = Modifier.align(Alignment.TopEnd)
            )

            // 4. LEFT-CENTER: West Opponent Plaque
            Column(
                modifier = Modifier.align(Alignment.CenterStart).offset(y = (-24).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SeatPlaque(
                    shortLabel = "W",
                    isDealer = state.dealer == PlayerSeat.WEST,
                    isActive = (state.currentTurn == PlayerSeat.WEST && state.phase == GamePhase.PLAYING) ||
                        (state.phase == GamePhase.DEALING && state.dealingTargetSeat == PlayerSeat.WEST),
                    primaryStat = "${state.hands[PlayerSeat.WEST]?.size ?: 0}c",
                    secondaryStat = Localization.teamLabel(Team.LORO, lang),
                    subLabel = Localization.seatName(PlayerSeat.WEST, lang)
                )
                SeatBubbleOverlay(state, PlayerSeat.WEST, Modifier.padding(top = 4.dp))
            }

            // 5. RIGHT-CENTER: East Opponent Plaque
            Column(
                modifier = Modifier.align(Alignment.CenterEnd).offset(y = (-24).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SeatPlaque(
                    shortLabel = "E",
                    isDealer = state.dealer == PlayerSeat.EAST,
                    isActive = (state.currentTurn == PlayerSeat.EAST && state.phase == GamePhase.PLAYING) ||
                        (state.phase == GamePhase.DEALING && state.dealingTargetSeat == PlayerSeat.EAST),
                    primaryStat = "${state.hands[PlayerSeat.EAST]?.size ?: 0}c",
                    secondaryStat = Localization.teamLabel(Team.LORO, lang),
                    subLabel = Localization.seatName(PlayerSeat.EAST, lang)
                )
                SeatBubbleOverlay(state, PlayerSeat.EAST, Modifier.padding(top = 4.dp))
            }

            // 6. CENTER: Deck Cut / Dealing Simulation / Trick Arena
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-26).dp)
                    .width(440.dp)
                    .height(215.dp),
                contentAlignment = Alignment.Center
            ) {
                when (state.phase) {
                    GamePhase.CUTTING -> DeckCutArena(
                        state = state,
                        isHumanCut = isSouthCut,
                        onCutChange = viewModel::updateCutPosition,
                        onConfirmCut = viewModel::confirmCut
                    )
                    GamePhase.DEALING -> DealingAnimationArena(
                        state = state,
                        onSkipDealing = viewModel::skipDealingAnimation
                    )
                    else -> CenterTrickArena(
                        state = state,
                        cardW = 54.dp,
                        cardH = 96.dp,
                        onInspectCard = viewModel::inspectCard
                    )
                }
            }

            // Optional Last Trick button
            if (state.lastTrickOutcome != null && state.phase != GamePhase.CUTTING && state.phase != GamePhase.DEALING) {
                OutlinedButton(
                    onClick = { viewModel.setShowLastTrickModal(true) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 112.dp, end = 4.dp)
                        .testTag("last_trick_button")
                ) {
                    Icon(Icons.Default.History, contentDescription = null, tint = BrassGold, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(Localization.lastTrickLabel(lang), fontSize = 10.5.sp, color = IvoryStock)
                }
            }

            // Optional Accusi chip
            if (state.accusiEnabled && state.dealAccusi.isNotEmpty() && state.trickNumber <= 2 &&
                state.phase != GamePhase.CUTTING && state.phase != GamePhase.DEALING
            ) {
                val summary = state.dealAccusi.joinToString(" • ") { a ->
                    "${Localization.seatName(a.seat, lang)}: ${Localization.accusoName(a.kind, a.count, lang)} +${a.bonusPoints}"
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 118.dp, start = 4.dp)
                        .background(WalnutDark.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                        .border(0.8.dp, BrassDark.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = summary,
                        color = BrassGold,
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 7. BOTTOM: South Plaque + inline prompt + on-demand Auto Move button + Fanned Hand
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SeatPlaque(
                        shortLabel = "S",
                        isDealer = state.dealer == PlayerSeat.SOUTH,
                        isActive = isSouthTurn || isSouthDiscard || isSouthCut,
                        primaryStat = "${state.noiTricksWon}/${state.loroTricksWon}",
                        secondaryStat = "${state.noiMatchPoints + state.liveNoiPilePts} pts",
                        subLabel = "TRICKS"
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    when {
                        isSouthCut -> {
                            Text(
                                text = Localization.cutDeckPrompt(state.cutter, true, lang),
                                color = BrassGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            AutoMoveChip(
                                label = Localization.autoMoveBtn(lang),
                                enabled = !state.cutAnimating,
                                onClick = viewModel::triggerSouthAutoMove
                            )
                        }
                        state.phase == GamePhase.DEALING -> {
                            Text(
                                text = Localization.dealingPrompt(state.dealingCount, lang),
                                color = IvoryAged,
                                fontSize = 11.5.sp,
                                fontStyle = FontStyle.Italic
                            )
                        }
                        isSouthDiscard -> {
                            Text(
                                text = Localization.discardPrompt(2 - state.selectedDiscards.size, lang),
                                color = BrassGold,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            AutoMoveChip(
                                label = Localization.autoMoveBtn(lang),
                                enabled = !state.aiThinking,
                                onClick = viewModel::triggerSouthAutoMove
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = viewModel::confirmSouthDiscard,
                                enabled = state.selectedDiscards.size == 2,
                                colors = ButtonDefaults.buttonColors(containerColor = BolognaCrimson, contentColor = IvoryStock),
                                modifier = Modifier.testTag("confirm_discard_button")
                            ) {
                                Text(Localization.confirmDiscardBtn(lang), fontSize = 11.sp)
                            }
                        }
                        isSouthTurn -> {
                            Text(
                                text = Localization.tapLitCardHint(lang),
                                color = BrassGold.copy(alpha = 0.92f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            AutoMoveChip(
                                label = Localization.autoMoveBtn(lang),
                                enabled = !state.aiThinking,
                                onClick = viewModel::triggerSouthAutoMove
                            )
                        }
                        state.aiThinking -> {
                            Text(
                                text = "${Localization.seatName(state.currentTurn, lang)} (MC)...",
                                color = BrassGold,
                                fontSize = 11.5.sp,
                                fontStyle = FontStyle.Italic
                            )
                        }
                        state.autoPlayAll -> {
                            Text(
                                text = "AI Auto-Play active",
                                color = BrassGold,
                                fontSize = 11.5.sp
                            )
                        }
                        else -> {
                            Text(
                                text = "${Localization.seatName(state.currentTurn, lang)}...",
                                color = IvoryAged.copy(alpha = 0.72f),
                                fontSize = 11.5.sp,
                                fontStyle = FontStyle.Italic
                            )
                        }
                    }

                    SeatBubbleOverlay(state, PlayerSeat.SOUTH, Modifier.padding(start = 10.dp))
                }

                SouthHandSingleRow(
                    state = state,
                    onCardTap = viewModel::onSouthCardTap,
                    onCardLongPress = viewModel::inspectCard
                )
            }

            // Overlays & Modals
            if (state.showModePicker) {
                ModePickerOverlay(
                    state = state,
                    onSelectMode = { mode -> viewModel.startNewMatch(mode = mode, showPicker = false) },
                    onSelectDifficulty = viewModel::setDifficulty,
                    onSelectSpeed = viewModel::setGameSpeed,
                    onSelectLang = viewModel::setLanguage,
                    onOpenInfo = { viewModel.setShowInfoModal(true) },
                    onRequestExitApp = { viewModel.setShowExitConfirm(true) },
                    onDismissToCurrent = viewModel::closeModePicker
                )
            }

            if (state.showEasterEggModal) {
                EasterEggPeekModal(
                    state = state,
                    onDismiss = { viewModel.setShowEasterEggModal(false) }
                )
            }

            if (state.showInfoModal) {
                InfoHistoryModal(
                    lang = lang,
                    onDismiss = { viewModel.setShowInfoModal(false) }
                )
            }

            state.inspectedCard?.let { card ->
                CardGlossModal(
                    card = card,
                    lang = lang,
                    onDismiss = { viewModel.inspectCard(null) }
                )
            }

            if (state.showLastTrickModal && state.lastTrickOutcome != null) {
                LastTrickModal(
                    outcome = state.lastTrickOutcome!!,
                    lang = lang,
                    onDismiss = { viewModel.setShowLastTrickModal(false) }
                )
            }

            if (state.showDebugDrawer) {
                DebugAutoPlayDrawer(
                    state = state,
                    onDismiss = { viewModel.setShowDebugDrawer(false) },
                    onToggleAutoPlay = viewModel::toggleAutoPlayAll,
                    onToggleFastSpeed = viewModel::setFastAutoPlay,
                    onStepCard = viewModel::stepSingleAction,
                    onStepTrick = viewModel::stepFullTrick,
                    onNewMatch = { viewModel.startNewMatch(mode = state.gameMode, showPicker = false) }
                )
            }

            if (state.phase == GamePhase.DEAL_END || state.phase == GamePhase.MATCH_END) {
                ScoreSummaryModal(
                    state = state,
                    isMatchEnd = state.phase == GamePhase.MATCH_END,
                    onNextDeal = viewModel::startNextDeal,
                    onNewMatch = { viewModel.startNewMatch(mode = state.gameMode, showPicker = false) },
                    onOpenModes = viewModel::openModePicker
                )
            }

            if (state.showExitConfirm) {
                ExitAppConfirmDialog(
                    lang = lang,
                    onConfirm = onExitApp,
                    onDismiss = { viewModel.setShowExitConfirm(false) }
                )
            }
        }
    }
}

@Composable
private fun AutoMoveChip(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.testTag("auto_move_button")
    ) {
        Icon(
            imageVector = Icons.Default.AutoFixHigh,
            contentDescription = null,
            tint = if (enabled) BrassGold else IvoryAged.copy(alpha = 0.4f),
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, color = if (enabled) BrassGold else IvoryAged.copy(alpha = 0.4f), fontSize = 11.sp)
    }
}

@Composable
private fun DeckCutArena(
    state: GameUiState,
    isHumanCut: Boolean,
    onCutChange: (Int) -> Unit,
    onConfirmCut: () -> Unit
) {
    val lang = state.language
    val splitOffset by animateDpAsState(
        targetValue = if (state.cutAnimating) 44.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "cut_split"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .background(WalnutDark.copy(alpha = 0.78f), RoundedCornerShape(16.dp))
                .border(1.dp, BrassGold.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            Text(
                text = Localization.cutDeckPrompt(state.cutter, isHumanCut, lang),
                color = BrassGold,
                fontFamily = DisplaySerif,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        Box(
            modifier = Modifier.height(100.dp).width(220.dp),
            contentAlignment = Alignment.Center
        ) {
            CartaLungaBack(
                width = 50.dp,
                height = 86.dp,
                modifier = Modifier.offset(x = (-18).dp - splitOffset, y = 4.dp)
            )
            CartaLungaBack(
                width = 50.dp,
                height = 86.dp,
                modifier = Modifier.offset(x = (-12).dp - splitOffset * 0.5f, y = 0.dp)
            )
            CartaLungaBack(
                width = 50.dp,
                height = 86.dp,
                modifier = Modifier.offset(x = 12.dp + splitOffset, y = (-4).dp)
            )
            if (!state.cutAnimating) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .background(WalnutDark.copy(alpha = 0.88f), RoundedCornerShape(6.dp))
                        .border(0.8.dp, BrassDark, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${state.cutPosition} / 62",
                        color = IvoryStock,
                        fontFamily = LogMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (isHumanCut && !state.cutAnimating) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.width(340.dp)
            ) {
                Slider(
                    value = state.cutPosition.toFloat(),
                    onValueChange = { onCutChange(it.toInt()) },
                    valueRange = 10f..52f,
                    colors = SliderDefaults.colors(
                        thumbColor = BrassGold,
                        activeTrackColor = BrassGold,
                        inactiveTrackColor = IvoryAged.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.weight(1f).testTag("deck_cut_slider")
                )
                Button(
                    onClick = onConfirmCut,
                    colors = ButtonDefaults.buttonColors(containerColor = BolognaCrimson, contentColor = IvoryStock),
                    modifier = Modifier.testTag("confirm_cut_button")
                ) {
                    Icon(Icons.Default.ContentCut, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(Localization.cutDeckBtn(lang), fontSize = 11.5.sp)
                }
            }
        }
    }
}

@Composable
private fun DealingAnimationArena(
    state: GameUiState,
    onSkipDealing: () -> Unit
) {
    val target = state.dealingTargetSeat
    val flyX by animateDpAsState(
        targetValue = when (target) {
            PlayerSeat.WEST -> (-125).dp
            PlayerSeat.EAST -> 125.dp
            else -> 0.dp
        },
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
        label = "deal_x"
    )
    val flyY by animateDpAsState(
        targetValue = when (target) {
            PlayerSeat.NORTH -> (-72).dp
            PlayerSeat.SOUTH -> 72.dp
            else -> 0.dp
        },
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
        label = "deal_y"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CartaLungaBack(width = 50.dp, height = 86.dp, modifier = Modifier.offset(x = 3.dp, y = 3.dp))
        CartaLungaBack(width = 50.dp, height = 86.dp)
        if (target != null) {
            CartaLungaBack(
                width = 40.dp,
                height = 68.dp,
                modifier = Modifier.offset(x = flyX, y = flyY)
            )
        }
        Row(
            modifier = Modifier.align(Alignment.BottomCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(WalnutDark.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                    .border(1.dp, BrassDark, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = Localization.dealingPrompt(state.dealingCount, state.language),
                    color = BrassGold,
                    fontFamily = LogMono,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            OutlinedButton(
                onClick = onSkipDealing,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("skip_dealing_button")
            ) {
                Text(
                    text = Localization.skipLabel(state.language),
                    color = IvoryStock,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Top-left Osteria plaque; tapping the card emblem 5 times unlocks the Easter egg peek modal.
 */
@Composable
private fun ModeAndScorePlaque(
    state: GameUiState,
    onEmblemTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .shadow(4.dp, shape)
            .background(WalnutDark.copy(alpha = 0.72f), shape)
            .border(1.dp, BrassDark.copy(alpha = 0.65f), shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 36.dp, height = 48.dp)
                .clickable(onClick = onEmblemTap)
                .testTag("trump_emblem_easter_egg"),
            contentAlignment = Alignment.Center
        ) {
            CartaLungaBack(width = 24.dp, height = 40.dp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "${Localization.modeName(state.gameMode, lang).uppercase()} • ${Localization.difficultyLabel(state.difficulty, lang).uppercase()}",
                color = BrassGold,
                fontFamily = LogMono,
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp,
                letterSpacing = 0.4.sp
            )
            Text(
                text = "${Localization.teamLabel(Team.NOI, lang)} ${state.noiMatchPoints + state.liveNoiPilePts} – ${state.loroMatchPoints + state.liveLoroPilePts} ${Localization.teamLabel(Team.LORO, lang)}",
                color = IvoryStock,
                fontFamily = DisplaySerif,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 18.sp
            )
            Text(
                text = "${Localization.dealBadgeForMode(state.dealNumber, state.gameMode, lang)} • T${state.trickNumber}/15",
                color = IvoryAged.copy(alpha = 0.75f),
                fontSize = 9.5.sp
            )
        }
    }
}

/**
 * Clean top-right pill toolbar (no inline language switcher — chosen on the first screen).
 */
@Composable
private fun OsteriaActionPill(
    state: GameUiState,
    onToggleMute: () -> Unit,
    onToggleTavern: () -> Unit,
    onToggleAccusi: () -> Unit,
    onOpenInfo: () -> Unit,
    onOpenDebug: () -> Unit,
    onOpenHome: () -> Unit,
    onRequestExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .shadow(4.dp, shape)
            .background(WalnutDark.copy(alpha = 0.72f), shape)
            .border(1.dp, BrassDark.copy(alpha = 0.65f), shape)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggleMute, modifier = Modifier.testTag("audio_mute_toggle")) {
            Icon(
                imageVector = if (state.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = Localization.soundLabel(state.isMuted, lang),
                tint = if (state.isMuted) IvoryStock.copy(alpha = 0.35f) else BrassGold,
                modifier = Modifier.size(19.dp)
            )
        }
        IconButton(onClick = onToggleTavern, modifier = Modifier.testTag("tavern_flavor_toggle")) {
            Icon(
                imageVector = Icons.Default.LocalBar,
                contentDescription = Localization.tavernFlavorLabel(lang),
                tint = if (state.tavernFlavorOn) BrassGold else IvoryStock.copy(alpha = 0.35f),
                modifier = Modifier.size(19.dp)
            )
        }
        IconButton(onClick = onToggleAccusi, modifier = Modifier.testTag("accusi_toggle")) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = Localization.accusiToggleLabel(lang),
                tint = if (state.accusiEnabled) StatusOkLight else IvoryStock.copy(alpha = 0.35f),
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(onClick = onOpenInfo, modifier = Modifier.testTag("info_button")) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = Localization.infoTitle(lang),
                tint = BrassGold,
                modifier = Modifier.size(19.dp)
            )
        }
        IconButton(onClick = onOpenDebug, modifier = Modifier.testTag("debug_drawer_button")) {
            Icon(
                imageVector = Icons.Default.BugReport,
                contentDescription = Localization.debugTitle(lang),
                tint = if (state.autoPlayAll) BrassGold else IvoryStock,
                modifier = Modifier.size(19.dp)
            )
        }
        IconButton(onClick = onOpenHome, modifier = Modifier.testTag("home_modes_button")) {
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = Localization.homeLabel(lang),
                tint = IvoryStock,
                modifier = Modifier.size(19.dp)
            )
        }
        IconButton(onClick = onRequestExit, modifier = Modifier.testTag("exit_app_button")) {
            Icon(
                imageVector = Icons.Default.PowerSettingsNew,
                contentDescription = Localization.exitAppLabel(lang),
                tint = IvoryAged.copy(alpha = 0.85f),
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun SeatPlaque(
    shortLabel: String,
    isDealer: Boolean,
    isActive: Boolean,
    primaryStat: String,
    secondaryStat: String,
    subLabel: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .shadow(if (isActive) 6.dp else 2.dp, shape)
            .background(WalnutDark.copy(alpha = 0.72f), shape)
            .border(
                width = if (isActive) 1.6.dp else 1.dp,
                color = if (isActive) BrassGold else BrassDark.copy(alpha = 0.50f),
                shape = shape
            )
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = shortLabel,
                    color = IvoryStock,
                    fontFamily = DisplaySerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 16.sp
                )
                if (isDealer) {
                    BrassDealerToken(label = "M", modifier = Modifier.size(17.dp))
                }
            }
            Text(
                text = secondaryStat,
                color = IvoryAged.copy(alpha = 0.78f),
                fontSize = 9.5.sp,
                lineHeight = 11.sp
            )
        }
        VerticalDivider(
            color = BrassDark.copy(alpha = 0.45f),
            modifier = Modifier.height(24.dp),
            thickness = 1.dp
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = primaryStat,
                color = BrassGold,
                fontFamily = LogMono,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                lineHeight = 14.sp
            )
            Text(
                text = subLabel.uppercase(),
                color = IvoryAged.copy(alpha = 0.65f),
                fontSize = 7.5.sp,
                letterSpacing = 0.4.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SeatBubbleOverlay(state: GameUiState, seat: PlayerSeat, modifier: Modifier) {
    val bubble = state.speechBubble
    AnimatedVisibility(
        visible = state.tavernFlavorOn && bubble != null && bubble.seat == seat,
        enter = fadeIn() + scaleIn(initialScale = 0.8f),
        exit = fadeOut(),
        modifier = modifier
    ) {
        if (bubble != null) {
            OsteriaSpeechBubble(Localization.osteriaPhrase(bubble.phraseKey, state.language))
        }
    }
}

@Composable
private fun CenterTrickArena(
    state: GameUiState,
    cardW: Dp,
    cardH: Dp,
    onInspectCard: (TarocchinoCard) -> Unit
) {
    val lang = state.language
    val playBySeat = state.currentTrick.associateBy { it.seat }
    val banner = state.trickResolvingBanner
    val isSouthTurn = state.phase == GamePhase.PLAYING && state.currentTurn == PlayerSeat.SOUTH && !state.autoPlayAll

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (banner != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = WalnutDark.copy(alpha = 0.90f),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .border(1.2.dp, BrassGold, RoundedCornerShape(16.dp))
            ) {
                Text(
                    text = "${Localization.seatName(banner.winner, lang)} • ${Localization.trickReasonText(banner.reasonCode, lang)}",
                    color = BrassGold,
                    fontFamily = DisplaySerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        } else if (state.phase == GamePhase.PLAYING) {
            val led = state.currentLedSuit
            val pillText = if (isSouthTurn) {
                Localization.yourTurnPrompt(led, lang)
            } else {
                if (led != null) "${Localization.suitName(led, lang)} • ${Localization.seatName(state.currentTurn, lang)}"
                else "${Localization.seatName(state.currentTurn, lang)}..."
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .background(WalnutDark.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
                    .border(1.dp, if (isSouthTurn) BrassGold.copy(alpha = 0.85f) else BrassDark.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Text(
                    text = pillText,
                    color = if (isSouthTurn) BrassGold else IvoryAged,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            playBySeat[PlayerSeat.NORTH]?.let { play ->
                CartaLungaView(
                    card = play.card,
                    width = cardW,
                    height = cardH,
                    highlighted = banner?.winner == PlayerSeat.NORTH,
                    compact = true,
                    modifier = Modifier
                        .offset(y = (-cardH * 0.24f))
                        .clickable { onInspectCard(play.card) }
                )
            }
            playBySeat[PlayerSeat.WEST]?.let { play ->
                CartaLungaView(
                    card = play.card,
                    width = cardW,
                    height = cardH,
                    highlighted = banner?.winner == PlayerSeat.WEST,
                    compact = true,
                    modifier = Modifier
                        .offset(x = (-cardW * 1.18f), y = 6.dp)
                        .clickable { onInspectCard(play.card) }
                )
            }
            playBySeat[PlayerSeat.EAST]?.let { play ->
                CartaLungaView(
                    card = play.card,
                    width = cardW,
                    height = cardH,
                    highlighted = banner?.winner == PlayerSeat.EAST,
                    compact = true,
                    modifier = Modifier
                        .offset(x = (cardW * 1.18f), y = 6.dp)
                        .clickable { onInspectCard(play.card) }
                )
            }
            playBySeat[PlayerSeat.SOUTH]?.let { play ->
                CartaLungaView(
                    card = play.card,
                    width = cardW,
                    height = cardH,
                    highlighted = banner?.winner == PlayerSeat.SOUTH,
                    compact = true,
                    modifier = Modifier
                        .offset(y = (cardH * 0.30f))
                        .clickable { onInspectCard(play.card) }
                )
            }
        }
    }
}

/**
 * Oh! Well-inspired suit-grouped single-row hand layout:
 * dynamically sizes card overlap so all 15-17 cards fit simultaneously across
 * the landscape width with clean gaps separating each suit group.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SouthHandSingleRow(
    state: GameUiState,
    onCardTap: (TarocchinoCard) -> Unit,
    onCardLongPress: (TarocchinoCard) -> Unit
) {
    val hand = state.hands[PlayerSeat.SOUTH].orEmpty()
    val legalIds = state.legalSouthMoves
    val selectedIds = state.selectedDiscards.map { it.id }.toSet()
    val isSouthDiscard = state.phase == GamePhase.DISCARDING &&
        state.dealer == PlayerSeat.SOUTH && !state.autoPlayAll
    val isSouthTurn = state.phase == GamePhase.PLAYING &&
        state.currentTurn == PlayerSeat.SOUTH && !state.autoPlayAll

    val cardW = 54.dp
    val cardH = 96.dp
    val containerH = cardH + 14.dp

    if (hand.isEmpty()) {
        Spacer(modifier = Modifier.fillMaxWidth().height(containerH))
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(containerH)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        val suitChanges = hand.zipWithNext().count { (a, b) -> a.suit != b.suit }
        val suitGap = if (suitChanges > 0) 9.dp else 0.dp
        val maxSpan = (maxWidth - 16.dp).coerceAtLeast(cardW)
        val totalCards = hand.size
        val stepX = if (totalCards <= 1) {
            0.dp
        } else {
            val ideal = (maxSpan - cardW - suitGap * suitChanges) / (totalCards - 1)
            ideal.coerceIn(22.dp, cardW + 4.dp)
        }
        val effectiveGap = if (totalCards <= 1) {
            0.dp
        } else {
            val leftover = maxSpan - cardW - stepX * (totalCards - 1)
            if (suitChanges > 0) (leftover / suitChanges).coerceIn(0.dp, suitGap) else 0.dp
        }
        val rowWidth = cardW + stepX * (totalCards - 1) + effectiveGap * suitChanges

        Box(
            modifier = Modifier
                .width(rowWidth)
                .height(containerH)
        ) {
            var cursorX = 0.dp
            hand.forEachIndexed { idx, card ->
                if (idx > 0) {
                    cursorX += stepX
                    if (hand[idx - 1].suit != card.suit) {
                        cursorX += effectiveGap
                    }
                }
                val isLegal = card.id in legalIds
                val isSelected = card.id in selectedIds
                val liftY by animateDpAsState(
                    targetValue = when {
                        isSelected -> (-10).dp
                        isLegal && (isSouthTurn || isSouthDiscard) -> (-5).dp
                        else -> 0.dp
                    },
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
                    label = "card_lift_${card.id}"
                )
                CartaLungaView(
                    card = card,
                    width = cardW,
                    height = cardH,
                    highlighted = isLegal && (isSouthTurn || isSouthDiscard),
                    selected = isSelected,
                    dimmed = (isSouthTurn || isSouthDiscard) && !isLegal,
                    compact = true,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = cursorX, y = liftY)
                        .combinedClickable(
                            onClick = { onCardTap(card) },
                            onLongClick = { onCardLongPress(card) }
                        )
                        .testTag("hand_card_${card.id}")
                )
            }
        }
    }
}
