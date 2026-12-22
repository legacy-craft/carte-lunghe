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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.CardStyle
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
import com.example.ui.components.EasterEggPeekModal
import com.example.ui.components.ExitAppConfirmDialog
import com.example.ui.components.InfoHistoryModal
import com.example.ui.components.LastTrickModal
import com.example.ui.components.ModePickerOverlay
import com.example.ui.components.OsteriaIcons
import com.example.ui.components.OsteriaTableSurface
import com.example.ui.components.ScoreSummaryModal
import com.example.ui.theme.BolognaCrimson
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGold
import com.example.ui.theme.DisplaySerif
import com.example.ui.theme.IvoryAged
import com.example.ui.theme.IvoryStock
import com.example.ui.theme.LogMono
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
            state.showModePicker && state.hasStartedMatch -> viewModel.closeModePicker()
            state.showModePicker -> viewModel.setShowExitConfirm(true)
            else -> viewModel.openModePicker()
        }
    }

    OsteriaTableSurface {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            val lang = state.language
            val isSouthDiscard = state.phase == GamePhase.DISCARDING &&
                state.dealer == PlayerSeat.SOUTH
            val isSouthDeclare = state.phase == GamePhase.DECLARING &&
                state.pendingSouthDeclaration != null
            val isSouthTurn = state.phase == GamePhase.PLAYING &&
                state.currentTurn == PlayerSeat.SOUTH
            val isSouthCut = state.phase == GamePhase.CUTTING &&
                state.cutter == PlayerSeat.SOUTH

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // BAND 1: TOP BAR (Mode/Score | North Plaque | Toolbar)
                Box(modifier = Modifier.fillMaxWidth()) {
                    ModeAndScorePlaque(
                        state = state,
                        onEmblemTap = viewModel::onTrumpDeckEmblemTapped,
                        modifier = Modifier.align(Alignment.CenterStart)
                    )
                    SeatPlaque(
                        shortLabel = "N",
                        isDealer = state.dealer == PlayerSeat.NORTH,
                        isActive = state.currentTurn == PlayerSeat.NORTH && state.phase == GamePhase.PLAYING,
                        primaryStat = "${state.hands[PlayerSeat.NORTH]?.size ?: 0}c",
                        secondaryStat = Localization.teamLabel(Team.NOI, lang),
                        subLabel = Localization.seatName(PlayerSeat.NORTH, lang),
                        modifier = Modifier.align(Alignment.Center)
                    )
                    OsteriaActionPill(
                        state = state,
                        onToggleCardStyle = viewModel::toggleCardStyle,
                        onToggleMute = viewModel::toggleMute,
                        onOpenInfo = { viewModel.setShowInfoModal(true) },
                        onOpenHome = viewModel::openModePicker,
                        onRequestExit = { viewModel.setShowExitConfirm(true) },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }

                // BAND 2: MIDDLE PLAY ARENA (flexible height — never collides with top or bottom bars)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                ) {
                    SeatPlaque(
                        shortLabel = "W",
                        isDealer = state.dealer == PlayerSeat.WEST,
                        isActive = (state.currentTurn == PlayerSeat.WEST && state.phase == GamePhase.PLAYING) ||
                            (state.phase == GamePhase.DEALING && state.dealingTargetSeat == PlayerSeat.WEST),
                        primaryStat = "${state.hands[PlayerSeat.WEST]?.size ?: 0}c",
                        secondaryStat = Localization.teamLabel(Team.LORO, lang),
                        subLabel = Localization.seatName(PlayerSeat.WEST, lang),
                        modifier = Modifier.align(Alignment.CenterStart)
                    )

                    SeatPlaque(
                        shortLabel = "E",
                        isDealer = state.dealer == PlayerSeat.EAST,
                        isActive = (state.currentTurn == PlayerSeat.EAST && state.phase == GamePhase.PLAYING) ||
                            (state.phase == GamePhase.DEALING && state.dealingTargetSeat == PlayerSeat.EAST),
                        primaryStat = "${state.hands[PlayerSeat.EAST]?.size ?: 0}c",
                        secondaryStat = Localization.teamLabel(Team.LORO, lang),
                        subLabel = Localization.seatName(PlayerSeat.EAST, lang),
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 88.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when (state.phase) {
                            GamePhase.CUTTING -> DeckCutArena(
                                state = state,
                                isHumanCut = isSouthCut
                            )
                            GamePhase.DEALING -> DealingAnimationArena(
                                state = state
                            )
                            else -> CenterTrickArena(
                                state = state,
                                cardW = 50.dp,
                                cardH = 100.dp,
                                onInspectCard = viewModel::inspectCard
                            )
                        }
                    }
                }

                // BAND 3: Optional slim status strip (Matto debt OR announced combinations, tricks 1–2)
                val mattoDebt = state.mattoDebtTeam
                if (mattoDebt != null && state.phase == GamePhase.PLAYING) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .background(BolognaCrimson.copy(alpha = 0.88f), RoundedCornerShape(6.dp))
                                .border(0.8.dp, BrassGold, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                .testTag("matto_debt_chip")
                        ) {
                            Text(
                                text = Localization.mattoExchangeNote(mattoDebt, lang),
                                color = IvoryStock,
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else if (state.handDeclarations.isNotEmpty() && state.trickNumber <= 2 &&
                    state.phase != GamePhase.CUTTING && state.phase != GamePhase.DEALING
                ) {
                    val summary = state.handDeclarations.values.joinToString(" • ") { d ->
                        val items = d.summary.entries.joinToString(", ") { Localization.combinationName(it, lang) }
                        "${Localization.seatName(d.seat, lang)}: $items (+${d.summary.totalPoints})"
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .background(WalnutDark.copy(alpha = 0.84f), RoundedCornerShape(6.dp))
                                .border(0.8.dp, BrassDark.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 9.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = summary,
                                color = BrassGold,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // BAND 4: Dedicated non-overlapping South Action Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SeatPlaque(
                        shortLabel = "S",
                        isDealer = state.dealer == PlayerSeat.SOUTH,
                        isActive = isSouthTurn || isSouthDiscard || isSouthCut || isSouthDeclare,
                        primaryStat = "${state.noiTricksWon}/${state.loroTricksWon}",
                        secondaryStat = "${state.noiMatchPoints + state.liveNoiPilePts} pts",
                        subLabel = Localization.tricksLabelShort(lang)
                    )

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when {
                            isSouthCut && !state.cutAnimating -> {
                                Slider(
                                    value = state.cutPosition.toFloat(),
                                    onValueChange = { viewModel.updateCutPosition(it.toInt()) },
                                    valueRange = 10f..52f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = BrassGold,
                                        activeTrackColor = BrassGold,
                                        inactiveTrackColor = IvoryAged.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 4.dp)
                                        .testTag("deck_cut_slider")
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Button(
                                    onClick = viewModel::confirmCut,
                                    colors = ButtonDefaults.buttonColors(containerColor = BolognaCrimson, contentColor = IvoryStock),
                                    modifier = Modifier.testTag("confirm_cut_button")
                                ) {
                                    Icon(OsteriaIcons.Cut, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(Localization.cutDeckBtn(lang), fontSize = 11.sp, maxLines = 1)
                                }
                            }
                            isSouthCut -> {
                                Text(
                                    text = Localization.cutDeckPrompt(state.cutter, true, lang),
                                    color = BrassGold,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            state.phase == GamePhase.DEALING -> {
                                Text(
                                    text = Localization.dealingPrompt(state.dealingCount, lang),
                                    color = IvoryAged,
                                    fontSize = 11.sp,
                                    fontStyle = FontStyle.Italic,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = viewModel::skipDealingAnimation,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("skip_dealing_button")
                                ) {
                                    Text(
                                        text = Localization.skipLabel(lang),
                                        color = IvoryStock,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                            isSouthDiscard -> {
                                Text(
                                    text = Localization.discardPrompt(2 - state.selectedDiscards.size, lang),
                                    color = BrassGold,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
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
                                    Text(Localization.confirmDiscardBtn(lang), fontSize = 10.5.sp, maxLines = 1)
                                }
                            }
                            isSouthDeclare -> {
                                val pendingPts = state.pendingSouthDeclaration?.totalPoints ?: 0
                                Text(
                                    text = Localization.declarePrompt(pendingPts, lang),
                                    color = BrassGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = { viewModel.confirmSouthDeclaration(declare = false) },
                                    modifier = Modifier.testTag("keep_secret_button")
                                ) {
                                    Text(Localization.keepSecretBtn(lang), color = IvoryStock, fontSize = 10.5.sp, maxLines = 1)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Button(
                                    onClick = { viewModel.confirmSouthDeclaration(declare = true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BolognaCrimson, contentColor = IvoryStock),
                                    modifier = Modifier.testTag("declare_combos_button")
                                ) {
                                    Text(Localization.declareCombosBtn(lang), fontSize = 10.5.sp, maxLines = 1)
                                }
                            }
                            isSouthTurn -> {
                                Text(
                                    text = Localization.tapLitCardHint(lang),
                                    color = BrassGold.copy(alpha = 0.92f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                AutoMoveChip(
                                    label = Localization.autoMoveBtn(lang),
                                    enabled = !state.aiThinking,
                                    onClick = viewModel::triggerSouthAutoMove
                                )
                            }
                            state.aiThinking -> {
                                Text(
                                    text = "${Localization.seatName(state.currentTurn, lang)}...",
                                    color = BrassGold,
                                    fontSize = 11.sp,
                                    fontStyle = FontStyle.Italic,
                                    maxLines = 1
                                )
                            }
                            else -> {
                                Text(
                                    text = "${Localization.seatName(state.currentTurn, lang)}...",
                                    color = IvoryAged.copy(alpha = 0.72f),
                                    fontSize = 11.sp,
                                    fontStyle = FontStyle.Italic,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    if (state.lastTrickOutcome != null && state.phase != GamePhase.CUTTING && state.phase != GamePhase.DEALING) {
                        OutlinedButton(
                            onClick = { viewModel.setShowLastTrickModal(true) },
                            modifier = Modifier.testTag("last_trick_button")
                        ) {
                            Icon(OsteriaIcons.History, contentDescription = null, tint = BrassGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(Localization.lastTrickLabel(lang), fontSize = 10.sp, color = IvoryStock, maxLines = 1)
                        }
                    }
                }

                // BAND 5: Single-row 2:1 Hand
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
                    cardStyle = state.cardStyle,
                    onDismiss = { viewModel.setShowInfoModal(false) }
                )
            }

            state.inspectedCard?.let { card ->
                CardGlossModal(
                    card = card,
                    lang = lang,
                    cardStyle = state.cardStyle,
                    onDismiss = { viewModel.inspectCard(null) }
                )
            }

            if (state.showLastTrickModal && state.lastTrickOutcome != null) {
                LastTrickModal(
                    outcome = state.lastTrickOutcome!!,
                    lang = lang,
                    cardStyle = state.cardStyle,
                    onDismiss = { viewModel.setShowLastTrickModal(false) }
                )
            }

            // Hide dialog while Mode Picker is open so the Home button at deal end actually reveals Home
            if ((state.phase == GamePhase.DEAL_END || state.phase == GamePhase.MATCH_END) && !state.showModePicker) {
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

private fun Localization.tricksLabelShort(lang: com.example.game.GameLanguage): String = when (lang) {
    com.example.game.GameLanguage.EN -> "TRICKS"
    com.example.game.GameLanguage.FR -> "LEVÉES"
    com.example.game.GameLanguage.IT -> "PRESE"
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
            imageVector = OsteriaIcons.AutoWand,
            contentDescription = null,
            tint = if (enabled) BrassGold else IvoryAged.copy(alpha = 0.4f),
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, color = if (enabled) BrassGold else IvoryAged.copy(alpha = 0.4f), fontSize = 10.5.sp)
    }
}

@Composable
private fun DeckCutArena(
    state: GameUiState,
    isHumanCut: Boolean
) {
    val lang = state.language
    val splitOffset by animateDpAsState(
        targetValue = if (state.cutAnimating) 40.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "cut_split"
    )
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val deckH = (maxHeight - 34.dp).coerceIn(58.dp, 92.dp)
        val deckW = deckH / 2f
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(WalnutDark.copy(alpha = 0.78f), RoundedCornerShape(16.dp))
                    .border(1.dp, BrassGold.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 13.dp, vertical = 3.dp)
            ) {
                Text(
                    text = Localization.cutDeckPrompt(state.cutter, isHumanCut, lang),
                    color = BrassGold,
                    fontFamily = DisplaySerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier.height(deckH + 6.dp).width(210.dp),
                contentAlignment = Alignment.Center
            ) {
                CartaLungaBack(
                    width = deckW,
                    height = deckH,
                    modifier = Modifier.offset(x = (-16).dp - splitOffset, y = 3.dp)
                )
                CartaLungaBack(
                    width = deckW,
                    height = deckH,
                    modifier = Modifier.offset(x = (-10).dp - splitOffset * 0.5f, y = 0.dp)
                )
                CartaLungaBack(
                    width = deckW,
                    height = deckH,
                    modifier = Modifier.offset(x = 12.dp + splitOffset, y = (-3).dp)
                )
                if (!state.cutAnimating) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .background(WalnutDark.copy(alpha = 0.90f), RoundedCornerShape(6.dp))
                            .border(0.8.dp, BrassDark, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 1.5.dp)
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
        }
    }
}

@Composable
private fun DealingAnimationArena(
    state: GameUiState
) {
    val target = state.dealingTargetSeat
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val deckH = (maxHeight * 0.72f).coerceIn(54.dp, 88.dp)
        val deckW = deckH / 2f
        val flyX by animateDpAsState(
            targetValue = when (target) {
                PlayerSeat.WEST -> -(maxWidth * 0.34f).coerceAtMost(125.dp)
                PlayerSeat.EAST -> (maxWidth * 0.34f).coerceAtMost(125.dp)
                else -> 0.dp
            },
            animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
            label = "deal_x"
        )
        val flyY by animateDpAsState(
            targetValue = when (target) {
                PlayerSeat.NORTH -> -(maxHeight * 0.28f).coerceAtMost(60.dp)
                PlayerSeat.SOUTH -> (maxHeight * 0.28f).coerceAtMost(60.dp)
                else -> 0.dp
            },
            animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
            label = "deal_y"
        )

        CartaLungaBack(width = deckW, height = deckH, modifier = Modifier.offset(x = 3.dp, y = 3.dp))
        CartaLungaBack(width = deckW, height = deckH)
        if (target != null) {
            CartaLungaBack(
                width = deckW * 0.8f,
                height = deckH * 0.8f,
                modifier = Modifier.offset(x = flyX, y = flyY)
            )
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
            .padding(horizontal = 11.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 30.dp, height = 44.dp)
                .clickable(onClick = onEmblemTap)
                .testTag("trump_emblem_easter_egg"),
            contentAlignment = Alignment.Center
        ) {
            CartaLungaBack(width = 21.dp, height = 42.dp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "${Localization.modeName(state.gameMode, lang).uppercase()} • ${Localization.difficultyLabel(state.difficulty, lang).uppercase()}",
                color = BrassGold,
                fontFamily = LogMono,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                letterSpacing = 0.2.sp,
                maxLines = 1
            )
            Text(
                text = "${Localization.teamLabel(Team.NOI, lang)} ${state.noiMatchPoints + state.liveNoiPilePts} – ${state.loroMatchPoints + state.liveLoroPilePts} ${Localization.teamLabel(Team.LORO, lang)}",
                color = IvoryStock,
                fontFamily = DisplaySerif,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                lineHeight = 17.sp
            )
            Text(
                text = "${Localization.dealBadgeForMode(state.dealNumber, state.gameMode, lang)} • T${state.trickNumber}/15",
                color = IvoryAged.copy(alpha = 0.75f),
                fontSize = 9.sp
            )
        }
    }
}

/**
 * Clean top-right smartphone action pill with clearly labeled actions
 * and a walnut dropdown menu for secondary toggles (Audio, Accusi, Exit).
 */
@Composable
private fun OsteriaActionPill(
    state: GameUiState,
    onToggleCardStyle: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenInfo: () -> Unit,
    onOpenHome: () -> Unit,
    onRequestExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val shape = RoundedCornerShape(12.dp)
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .shadow(4.dp, shape)
            .background(WalnutDark.copy(alpha = 0.78f), shape)
            .border(1.dp, BrassDark.copy(alpha = 0.65f), shape)
            .padding(horizontal = 4.dp, vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ToolbarLabeledButton(
            icon = OsteriaIcons.Style,
            label = Localization.toolbarDeckShort(state.cardStyle, lang),
            tint = if (state.cardStyle == CardStyle.FRENCH_PLUS) StatusOkLight else BrassGold,
            contentDescription = Localization.cardStyleLabel(state.cardStyle, lang),
            testTag = "card_style_toggle",
            onClick = onToggleCardStyle
        )
        ToolbarLabeledButton(
            icon = OsteriaIcons.MenuBook,
            label = Localization.toolbarRulesShort(lang),
            tint = BrassGold,
            contentDescription = Localization.infoTitle(lang),
            testTag = "info_button",
            onClick = onOpenInfo
        )
        ToolbarLabeledButton(
            icon = Icons.Default.Home,
            label = Localization.homeLabel(lang),
            tint = IvoryStock,
            contentDescription = Localization.homeLabel(lang),
            testTag = "home_modes_button",
            onClick = onOpenHome
        )
        Box {
            ToolbarLabeledButton(
                icon = Icons.Default.MoreVert,
                label = Localization.toolbarMoreShort(lang),
                tint = BrassGold,
                contentDescription = Localization.toolbarMoreShort(lang),
                testTag = "toolbar_menu_button",
                onClick = { menuExpanded = true }
            )
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = WalnutDark,
                modifier = Modifier.border(1.dp, BrassDark, RoundedCornerShape(10.dp))
            ) {
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = Localization.toolbarAudioShort(lang),
                                color = IvoryStock,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = Localization.onOffLabel(!state.isMuted, lang),
                                color = if (state.isMuted) IvoryAged.copy(alpha = 0.5f) else StatusOkLight,
                                fontFamily = LogMono,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (state.isMuted) OsteriaIcons.VolumeOff else OsteriaIcons.VolumeUp,
                            contentDescription = null,
                            tint = if (state.isMuted) IvoryAged.copy(alpha = 0.5f) else BrassGold,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    onClick = {
                        onToggleMute()
                        menuExpanded = false
                    },
                    modifier = Modifier.testTag("audio_mute_toggle")
                )
                HorizontalDivider(color = BrassDark.copy(alpha = 0.4f))
                DropdownMenuItem(
                    text = {
                        Text(
                            text = Localization.exitAppLabel(lang),
                            color = IvoryAged,
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = OsteriaIcons.Power,
                            contentDescription = null,
                            tint = IvoryAged.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onRequestExit()
                    },
                    modifier = Modifier.testTag("exit_app_button")
                )
            }
        }
    }
}

@Composable
private fun ToolbarLabeledButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: androidx.compose.ui.graphics.Color,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .defaultMinSize(minWidth = 50.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 5.dp, vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = IvoryStock.copy(alpha = 0.92f),
            fontSize = 8.5.sp,
            lineHeight = 9.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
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
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = shortLabel,
                    color = IvoryStock,
                    fontFamily = DisplaySerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    lineHeight = 15.sp
                )
                if (isDealer) {
                    BrassDealerToken(label = "M", modifier = Modifier.size(16.dp))
                }
            }
            Text(
                text = secondaryStat,
                color = IvoryAged.copy(alpha = 0.78f),
                fontSize = 9.sp,
                lineHeight = 10.sp
            )
        }
        VerticalDivider(
            color = BrassDark.copy(alpha = 0.45f),
            modifier = Modifier.height(22.dp),
            thickness = 1.dp
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = primaryStat,
                color = BrassGold,
                fontFamily = LogMono,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                lineHeight = 13.5.sp
            )
            Text(
                text = subLabel.uppercase(),
                color = IvoryAged.copy(alpha = 0.65f),
                fontSize = 7.sp,
                letterSpacing = 0.4.sp,
                maxLines = 1
            )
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
    val isSouthTurn = state.phase == GamePhase.PLAYING && state.currentTurn == PlayerSeat.SOUTH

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
                    fontSize = 12.5.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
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
                    .padding(horizontal = 12.dp, vertical = 3.dp)
            ) {
                Text(
                    text = pillText,
                    color = if (isSouthTurn) BrassGold else IvoryAged,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            val effH = (maxHeight * 0.78f).coerceIn(58.dp, cardH)
            val effW = effH / 2f
            val vertOffset = effH * 0.14f
            val horizOffset = effW * 1.32f

            playBySeat[PlayerSeat.NORTH]?.let { play ->
                CartaLungaView(
                    card = play.card,
                    width = effW,
                    height = effH,
                    highlighted = banner?.winner == PlayerSeat.NORTH,
                    compact = true,
                    cardStyle = state.cardStyle,
                    modifier = Modifier
                        .offset(y = -vertOffset)
                        .clickable { onInspectCard(play.card) }
                )
            }
            playBySeat[PlayerSeat.WEST]?.let { play ->
                CartaLungaView(
                    card = play.card,
                    width = effW,
                    height = effH,
                    highlighted = banner?.winner == PlayerSeat.WEST,
                    compact = true,
                    cardStyle = state.cardStyle,
                    modifier = Modifier
                        .offset(x = -horizOffset, y = 2.dp)
                        .clickable { onInspectCard(play.card) }
                )
            }
            playBySeat[PlayerSeat.EAST]?.let { play ->
                CartaLungaView(
                    card = play.card,
                    width = effW,
                    height = effH,
                    highlighted = banner?.winner == PlayerSeat.EAST,
                    compact = true,
                    cardStyle = state.cardStyle,
                    modifier = Modifier
                        .offset(x = horizOffset, y = 2.dp)
                        .clickable { onInspectCard(play.card) }
                )
            }
            playBySeat[PlayerSeat.SOUTH]?.let { play ->
                CartaLungaView(
                    card = play.card,
                    width = effW,
                    height = effH,
                    highlighted = banner?.winner == PlayerSeat.SOUTH,
                    compact = true,
                    cardStyle = state.cardStyle,
                    modifier = Modifier
                        .offset(y = vertOffset)
                        .clickable { onInspectCard(play.card) }
                )
            }
        }
    }
}

/**
 * Smartphone-first 2:1 single-row hand layout (50×100 dp cards):
 * - Separates each suit group AND visually separates Matto (left of Bégato) so it
 *   never looks stronger than Angelo.
 * - Dynamically sizes overlap so all 15–17 cards fit simultaneously in landscape with
 *   every left-stacked corner index & mini suit clearly legible.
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
        state.dealer == PlayerSeat.SOUTH
    val isSouthTurn = state.phase == GamePhase.PLAYING &&
        state.currentTurn == PlayerSeat.SOUTH

    val cardW = 50.dp
    val cardH = 100.dp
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
        val gapChanges = hand.zipWithNext().count { (a, b) ->
            a.suit != b.suit || a.isMatto != b.isMatto
        }
        val groupGap = if (gapChanges > 0) 10.dp else 0.dp
        val maxSpan = (maxWidth - 12.dp).coerceAtLeast(cardW)
        val totalCards = hand.size
        // Keep cards consistently overlapped around ~45–50% even when few cards remain
        val maxHalfOverlapStep = cardW * 0.56f
        val stepX = if (totalCards <= 1) {
            0.dp
        } else {
            val ideal = (maxSpan - cardW - groupGap * gapChanges) / (totalCards - 1)
            ideal.coerceIn(22.dp, maxHalfOverlapStep)
        }
        val effectiveGap = if (totalCards <= 1) {
            0.dp
        } else {
            val leftover = maxSpan - cardW - stepX * (totalCards - 1)
            if (gapChanges > 0) (leftover / gapChanges).coerceIn(0.dp, groupGap) else 0.dp
        }
        val rowWidth = cardW + stepX * (totalCards - 1) + effectiveGap * gapChanges

        Box(
            modifier = Modifier
                .width(rowWidth)
                .height(containerH)
        ) {
            var cursorX = 0.dp
            hand.forEachIndexed { idx, card ->
                if (idx > 0) {
                    val prev = hand[idx - 1]
                    cursorX += stepX
                    if (prev.suit != card.suit || prev.isMatto != card.isMatto) {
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
                    cardStyle = state.cardStyle,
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
