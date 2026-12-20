package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.BotDifficulty
import com.example.game.DealScoreBreakdown
import com.example.game.GameLanguage
import com.example.game.GameMode
import com.example.game.GameSpeed
import com.example.game.GameUiState
import com.example.game.Localization
import com.example.game.PlayerSeat
import com.example.game.Suit
import com.example.game.TarocchinoCard
import com.example.game.TarocchinoDeck
import com.example.game.Team
import com.example.game.TrickOutcome
import com.example.ui.theme.BolognaCrimson
import com.example.ui.theme.BrassDark
import com.example.ui.theme.BrassGold
import com.example.ui.theme.DisplaySerif
import com.example.ui.theme.IvoryAged
import com.example.ui.theme.IvoryStock
import com.example.ui.theme.LogMono
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.SlateLabel
import com.example.ui.theme.SlateLabelBorder
import com.example.ui.theme.StatusErrRed
import com.example.ui.theme.StatusOkGreen
import com.example.ui.theme.StatusOkLight
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WalnutDeep
import com.example.ui.theme.WalnutMid

/**
 * Clean landscape Home / Mode Picker overlay styled in the Osteria walnut & brass theme.
 * Lets the player choose between "Quattro Scartate" (4 deals) and "Ottocento" (race to 800 points).
 */
@Composable
fun ModePickerOverlay(
    state: GameUiState,
    onSelectMode: (GameMode) -> Unit,
    onSelectDifficulty: (BotDifficulty) -> Unit,
    onSelectSpeed: (GameSpeed) -> Unit,
    onSelectLang: (GameLanguage) -> Unit,
    onOpenInfo: () -> Unit,
    onRequestExitApp: () -> Unit,
    onDismissToCurrent: () -> Unit
) {
    val lang = state.language
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF140B06).copy(alpha = 0.72f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 720.dp)
                .shadow(20.dp, RoundedCornerShape(14.dp))
                .border(1.5.dp, BrassGold.copy(alpha = 0.85f), RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            color = WalnutDeep
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Language selector in top-left of modal
                    Row(
                        modifier = Modifier
                            .background(SlateLabel.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                            .border(1.dp, SlateLabelBorder, RoundedCornerShape(8.dp))
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GameLanguage.entries.forEach { l ->
                            val active = l == lang
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) BrassGold else Color.Transparent)
                                    .clickable { onSelectLang(l) }
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                    .testTag("picker_lang_${l.code.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = l.label,
                                    color = if (active) SepiaInk else IvoryStock.copy(alpha = 0.85f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Carte Lunghe",
                            color = BrassGold,
                            fontFamily = DisplaySerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            lineHeight = 30.sp
                        )
                        Text(
                            text = Localization.chooseModePrompt(lang),
                            color = IvoryAged.copy(alpha = 0.8f),
                            fontSize = 11.5.sp
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenInfo,
                            modifier = Modifier.testTag("picker_info_button")
                        ) {
                            Icon(Icons.Outlined.HistoryEdu, contentDescription = Localization.infoTitle(lang), tint = BrassGold)
                        }
                        IconButton(
                            onClick = onRequestExitApp,
                            modifier = Modifier.testTag("picker_exit_button")
                        ) {
                            Icon(Icons.Default.PowerSettingsNew, contentDescription = Localization.exitAppLabel(lang), tint = IvoryAged)
                        }
                        if (state.playLog.isNotEmpty()) {
                            IconButton(
                                onClick = onDismissToCurrent,
                                modifier = Modifier.testTag("picker_close_button")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = Localization.closeLabel(lang), tint = IvoryStock)
                            }
                        }
                    }
                }

                // Side-by-side landscape mode cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModeChoiceCard(
                        title = Localization.modeName(GameMode.QUATTRO_SCARTATE, lang),
                        badge = "4 / 4",
                        subtitle = Localization.modeSubtitle(GameMode.QUATTRO_SCARTATE, lang),
                        cta = Localization.playBtn(lang),
                        isCurrent = state.gameMode == GameMode.QUATTRO_SCARTATE,
                        onClick = { onSelectMode(GameMode.QUATTRO_SCARTATE) },
                        testTag = "mode_quattro_scartate",
                        modifier = Modifier.weight(1f)
                    )
                    ModeChoiceCard(
                        title = Localization.modeName(GameMode.OTTOCENTO, lang),
                        badge = "800 PTS",
                        subtitle = Localization.modeSubtitle(GameMode.OTTOCENTO, lang),
                        cta = Localization.playBtn(lang),
                        isCurrent = state.gameMode == GameMode.OTTOCENTO,
                        onClick = { onSelectMode(GameMode.OTTOCENTO) },
                        testTag = "mode_ottocento",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Bottom controls: two-line Bot Level chips + Table Pace selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = Localization.botLevelHeader(lang).uppercase(),
                            color = IvoryAged.copy(alpha = 0.78f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        )
                        Row(
                            modifier = Modifier
                                .background(SlateLabel, RoundedCornerShape(8.dp))
                                .border(1.dp, SlateLabelBorder, RoundedCornerShape(8.dp))
                                .padding(2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            BotDifficulty.entries.forEach { diff ->
                                val active = state.difficulty == diff
                                Column(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (active) BrassGold else Color.Transparent)
                                        .clickable { onSelectDifficulty(diff) }
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                        .testTag("diff_${diff.name.lowercase()}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = Localization.difficultyLabel(diff, lang),
                                        color = if (active) SepiaInk else IvoryStock,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 12.sp,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = Localization.difficultyShortHint(diff, lang),
                                        color = if (active) SepiaInk.copy(alpha = 0.78f) else IvoryAged.copy(alpha = 0.65f),
                                        fontSize = 8.5.sp,
                                        lineHeight = 10.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = Localization.tablePaceHeader(lang).uppercase(),
                            color = IvoryAged.copy(alpha = 0.78f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        )
                        Row(
                            modifier = Modifier
                                .background(SlateLabel, RoundedCornerShape(8.dp))
                                .border(1.dp, SlateLabelBorder, RoundedCornerShape(8.dp))
                                .padding(2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            GameSpeed.entries.forEach { sp ->
                                val active = state.gameSpeed == sp
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (active) BrassGold else Color.Transparent)
                                        .clickable { onSelectSpeed(sp) }
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                        .testTag("speed_${sp.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = Localization.speedLabel(sp, lang),
                                        color = if (active) SepiaInk else IvoryStock,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
                Text(
                    text = Localization.easterEggHintNote(lang),
                    color = IvoryAged.copy(alpha = 0.65f),
                    fontSize = 10.sp
                )
            }
        }
    }
}

/**
 * Secret Easter-egg modal unlocked by tapping the top-left card emblem 5 times.
 * Displays every seat's current cards and every bot's actual assigned difficulty level.
 */
@Composable
fun EasterEggPeekModal(
    state: GameUiState,
    onDismiss: () -> Unit
) {
    val lang = state.language
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 760.dp)
                .fillMaxHeight(0.86f)
                .shadow(18.dp, RoundedCornerShape(12.dp))
                .border(1.8.dp, BrassGold, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            color = WalnutDeep
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = Localization.easterEggTitle(lang),
                            color = BrassGold,
                            fontFamily = DisplaySerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp
                        )
                        if (state.deckFingerprint.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .background(SlateLabel, RoundedCornerShape(5.dp))
                                    .border(0.8.dp, BrassDark.copy(alpha = 0.7f), RoundedCornerShape(5.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                                    .testTag("deck_sha256_badge")
                            ) {
                                Text(
                                    text = "SHA-256: ${state.deckFingerprint}",
                                    color = IvoryAged,
                                    fontFamily = LogMono,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 9.5.sp
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("easter_egg_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = Localization.closeLabel(lang), tint = IvoryStock)
                    }
                }
                HorizontalDivider(color = BrassDark.copy(alpha = 0.5f))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(PlayerSeat.entries) { seat ->
                        val hand = state.hands[seat].orEmpty()
                        val levelBadge = if (seat == PlayerSeat.SOUTH) {
                            Localization.humanLabel(lang)
                        } else {
                            Localization.difficultyLabel(state.botDifficultyFor(seat), lang)
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(WalnutDark.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
                                .border(1.dp, SlateLabelBorder, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${Localization.seatName(seat, lang)} (${hand.size})",
                                    color = IvoryStock,
                                    fontFamily = DisplaySerif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (seat == PlayerSeat.SOUTH) BolognaCrimson else SlateLabel,
                                            RoundedCornerShape(4.dp)
                                        )
                                        .border(0.8.dp, BrassDark, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = levelBadge,
                                        color = BrassGold,
                                        fontFamily = LogMono,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                hand.forEach { card ->
                                    CartaLungaView(
                                        card = card,
                                        width = 44.dp,
                                        height = 76.dp,
                                        compact = true
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExitAppConfirmDialog(
    lang: GameLanguage,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .border(1.5.dp, BrassGold, RoundedCornerShape(10.dp)),
            shape = RoundedCornerShape(10.dp),
            color = IvoryStock
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = Localization.exitConfirmTitle(lang),
                    color = SepiaInk,
                    fontFamily = DisplaySerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp
                )
                Text(
                    text = Localization.exitConfirmBody(lang),
                    color = SepiaMuted,
                    fontSize = 12.5.sp,
                    textAlign = TextAlign.Center
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("exit_cancel_button")
                    ) {
                        Text(Localization.cancelLabel(lang), color = SepiaInk)
                    }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = BolognaCrimson, contentColor = IvoryStock),
                        modifier = Modifier.testTag("exit_confirm_button")
                    ) {
                        Text(Localization.exitAppLabel(lang))
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeChoiceCard(
    title: String,
    badge: String,
    subtitle: String,
    cta: String,
    isCurrent: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(IvoryStock)
            .border(if (isCurrent) 2.2.dp else 1.2.dp, if (isCurrent) BrassGold else BrassDark, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = SepiaInk,
                fontFamily = DisplaySerif,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                lineHeight = 23.sp
            )
            Box(
                modifier = Modifier
                    .background(BolognaCrimson, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badge,
                    color = IvoryStock,
                    fontFamily = LogMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
        }
        Text(
            text = subtitle,
            color = SepiaMuted,
            fontSize = 11.5.sp,
            lineHeight = 15.sp,
            minLines = 2
        )
        Spacer(modifier = Modifier.height(2.dp))
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(containerColor = WalnutMid, contentColor = IvoryStock),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(cta, fontFamily = DisplaySerif, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

/**
 * Compact Historical & Rules Info Modal explaining Bologna's 62-card Tarocchino,
 * Francesco Guccini's inspiration, the 1725 Mori reform, late 18th c. numerals 5-16,
 * and the five traditional games.
 */
@Composable
fun InfoHistoryModal(
    lang: GameLanguage,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .widthIn(max = 620.dp)
                .shadow(16.dp, RoundedCornerShape(10.dp))
                .border(1.5.dp, BrassGold, RoundedCornerShape(10.dp)),
            shape = RoundedCornerShape(10.dp),
            color = IvoryStock
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.HistoryEdu,
                            contentDescription = null,
                            tint = BolognaCrimson,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = Localization.infoTitle(lang),
                            color = SepiaInk,
                            fontFamily = DisplaySerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("info_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = Localization.closeLabel(lang), tint = SepiaInk)
                    }
                }
                HorizontalDivider(color = BrassDark.copy(alpha = 0.45f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Localization.infoBody(lang).forEach { (heading, body) ->
                        Column {
                            Text(
                                text = heading,
                                color = BolognaCrimson,
                                fontFamily = DisplaySerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = body,
                                color = SepiaInk,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(IvoryAged, RoundedCornerShape(6.dp))
                            .border(1.dp, SepiaMuted.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Red (Denari, Coppe): Re > Regina > Cavallo > Fante > Asso > 6 > 7 > 8 > 9 > 10",
                                color = BolognaCrimson,
                                fontFamily = LogMono,
                                fontSize = 9.5.sp
                            )
                            Text(
                                text = "Black (Spade, Bastoni): Re > Regina > Cavallo > Fante > 10 > 9 > 8 > 7 > 6 > Asso",
                                color = SepiaInk,
                                fontFamily = LogMono,
                                fontSize = 9.5.sp
                            )
                            Text(
                                text = "Trionfi: Angelo > Mondo > Sole > Luna > 16..5 > 4 Mori (1st wins tie) > Bégato | Matto (special)",
                                color = SepiaMuted,
                                fontFamily = LogMono,
                                fontSize = 9.5.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = WalnutMid, contentColor = IvoryStock),
                    modifier = Modifier.align(Alignment.End).testTag("info_ok_button")
                ) {
                    Text(Localization.closeLabel(lang))
                }
            }
        }
    }
}

/**
 * Card Gloss inspection tooltip triggered by long-pressing any card in hand or tapping a played card.
 */
@Composable
fun CardGlossModal(
    card: TarocchinoCard,
    lang: GameLanguage,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .widthIn(max = 340.dp)
                .border(1.5.dp, BrassGold, RoundedCornerShape(10.dp)),
            shape = RoundedCornerShape(10.dp),
            color = IvoryStock
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CartaLungaView(
                    card = card,
                    width = 72.dp,
                    height = 128.dp,
                    highlighted = true
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = card.traditionalName,
                        color = SepiaInk,
                        fontFamily = DisplaySerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = Localization.cardGloss(card, lang),
                        color = BolognaCrimson,
                        fontStyle = FontStyle.Italic,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "${Localization.suitName(card.suit, lang)} • ${card.pointValue} pt${if (card.pointValue == 1) "" else "s"}",
                        color = SepiaMuted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (card.suit == Suit.TRIONFI && card.printedNumber == null) {
                        Text(
                            text = if (card.isMatto) "Special unnumbered card — always returns to owner's pile."
                            else "Historically unnumbered Bolognese trump.",
                            color = SepiaMuted,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.End).testTag("gloss_close_button")
                    ) {
                        Text(Localization.closeLabel(lang), color = SepiaInk)
                    }
                }
            }
        }
    }
}

/**
 * Compact preview dialog for the previous trick.
 */
@Composable
fun LastTrickModal(
    outcome: TrickOutcome,
    lang: GameLanguage,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .widthIn(max = 390.dp)
                .border(1.5.dp, BrassGold, RoundedCornerShape(10.dp)),
            shape = RoundedCornerShape(10.dp),
            color = WalnutDeep
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${Localization.lastTrickLabel(lang)} (#${outcome.trickNumber})",
                    color = BrassGold,
                    fontFamily = DisplaySerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    outcome.plays.forEach { play ->
                        val isWinner = play.seat == outcome.winner
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CartaLungaView(
                                card = play.card,
                                width = 56.dp,
                                height = 100.dp,
                                highlighted = isWinner,
                                compact = true
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = Localization.seatName(play.seat, lang),
                                color = if (isWinner) BrassGold else IvoryStock.copy(alpha = 0.8f),
                                fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
                Text(
                    text = "${Localization.seatName(outcome.winner, lang)} — ${Localization.trickReasonText(outcome.reasonCode, lang)}",
                    color = IvoryStock,
                    fontSize = 12.sp
                )
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = SepiaInk),
                    modifier = Modifier.testTag("last_trick_close_button")
                ) {
                    Text(Localization.closeLabel(lang))
                }
            }
        }
    }
}

/**
 * Toggleable Debug & Auto-Play drawer.
 */
@Composable
fun DebugAutoPlayDrawer(
    state: GameUiState,
    onDismiss: () -> Unit,
    onToggleAutoPlay: () -> Unit,
    onToggleFastSpeed: (Boolean) -> Unit,
    onStepCard: () -> Unit,
    onStepTrick: () -> Unit,
    onNewMatch: () -> Unit
) {
    val lang = state.language
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.50f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.CenterEnd
    ) {
        Surface(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(min = 310.dp, max = 380.dp)
                .fillMaxWidth(0.55f)
                .clickable(enabled = false) {}
                .border(1.5.dp, BrassDark, RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)),
            shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp),
            color = WalnutDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = Localization.debugTitle(lang),
                            color = BrassGold,
                            fontFamily = DisplaySerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "${Localization.modeName(state.gameMode, lang)} • ${Localization.difficultyLabel(state.difficulty, lang)}",
                            color = IvoryAged.copy(alpha = 0.72f),
                            fontSize = 10.sp
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("debug_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = Localization.closeLabel(lang), tint = IvoryStock)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onToggleAutoPlay,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.autoPlayAll) BolognaCrimson else BrassGold,
                            contentColor = if (state.autoPlayAll) IvoryStock else SepiaInk
                        ),
                        modifier = Modifier.weight(1f).testTag("debug_autoplay_button")
                    ) {
                        Icon(
                            imageVector = if (state.autoPlayAll) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (state.autoPlayAll) "Stop AI" else "Auto-Play", fontSize = 11.sp, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onNewMatch,
                        modifier = Modifier.testTag("debug_reset_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = BrassGold, modifier = Modifier.size(16.dp))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onStepCard,
                        modifier = Modifier.weight(1f).testTag("debug_step_card_button")
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = null, tint = IvoryStock, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("1 Card", fontSize = 10.5.sp, color = IvoryStock, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onStepTrick,
                        modifier = Modifier.weight(1f).testTag("debug_step_trick_button")
                    ) {
                        Icon(Icons.Default.FastForward, contentDescription = null, tint = IvoryStock, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("1 Trick", fontSize = 10.5.sp, color = IvoryStock, maxLines = 1)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateLabel, RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Fast AI speed", color = IvoryStock, fontSize = 11.sp)
                    Switch(
                        checked = state.fastAutoPlay,
                        onCheckedChange = onToggleFastSpeed,
                        colors = SwitchDefaults.colors(checkedThumbColor = SepiaInk, checkedTrackColor = BrassGold),
                        modifier = Modifier.testTag("debug_fast_switch")
                    )
                }

                InvariantVerificationCard(state)

                Text(
                    text = "Live Play Log (${state.playLog.size})",
                    color = BrassGold,
                    fontFamily = LogMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp
                )

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color(0xFF150C07), RoundedCornerShape(6.dp))
                        .border(1.dp, SlateLabelBorder, RoundedCornerShape(6.dp))
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(state.playLog, key = { it.id }) { entry ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(WalnutDeep.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "D${entry.dealNumber}·T${entry.trickNumber} ${entry.seat.name} → ${entry.chosenCard.traditionalName} (${entry.chosenCard.pointValue}pt)",
                                color = IvoryStock,
                                fontFamily = LogMono,
                                fontSize = 9.2.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "led=${entry.ledSuit?.name ?: "-"} | legal=${entry.legalMoveIds.size} | ${entry.note}",
                                color = IvoryAged.copy(alpha = 0.75f),
                                fontFamily = LogMono,
                                fontSize = 8.2.sp,
                                lineHeight = 10.5.sp
                            )
                            if (entry.trickWinner != null) {
                                Text(
                                    text = "★ WIN ${entry.trickWinner.name} (${Localization.trickReasonText(entry.winReason ?: "", lang)})",
                                    color = BrassGold,
                                    fontFamily = LogMono,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InvariantVerificationCard(state: GameUiState) {
    val deckOk = state.deckInvariantSum == TarocchinoDeck.EXPECTED_DECK_POINTS
    val latest = state.dealHistory.lastOrNull()
    val allDealsOk = state.dealHistory.all { it.invariantValid }
    val liveSum = state.liveNoiPilePts + state.liveLoroPilePts
    val liveCards = state.noiPile.size + state.loroPile.size
    val isOk = deckOk && allDealsOk

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isOk) StatusOkGreen.copy(alpha = 0.28f) else StatusErrRed.copy(alpha = 0.35f),
                RoundedCornerShape(6.dp)
            )
            .border(1.dp, if (isOk) StatusOkLight else StatusErrRed, RoundedCornerShape(6.dp))
            .padding(7.dp)
            .testTag("invariant_badge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (isOk) Icons.Default.CheckCircle else Icons.Default.Error,
            contentDescription = if (isOk) "Invariant OK" else "Invariant Error",
            tint = if (isOk) StatusOkLight else Color(0xFFFF8A80),
            modifier = Modifier.size(18.dp)
        )
        Column {
            Text(
                text = "Deck=${state.deckInvariantSum}/93 | Live=$liveSum ($liveCards/62)",
                color = IvoryStock,
                fontFamily = LogMono,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
            if (latest != null) {
                val statusTxt = if (latest.invariantValid) "OK" else "FAIL"
                Text(
                    text = "D${latest.dealNumber}: ${latest.noiCardPoints}+${latest.loroCardPoints}+6=${latest.invariantSum} [$statusTxt]",
                    color = if (latest.invariantValid) StatusOkLight else Color(0xFFFF8A80),
                    fontFamily = LogMono,
                    fontSize = 8.6.sp
                )
            } else {
                Text(
                    text = "Pending trick 15 check (target = 99)",
                    color = IvoryAged.copy(alpha = 0.78f),
                    fontFamily = LogMono,
                    fontSize = 8.4.sp
                )
            }
        }
    }
}

/**
 * Deal End / Match End summary overlay supporting both Quattro Scartate (4 deals)
 * and Ottocento (race to 800 points with progress indicators).
 */
@Composable
fun ScoreSummaryModal(
    state: GameUiState,
    isMatchEnd: Boolean,
    onNextDeal: () -> Unit,
    onNewMatch: () -> Unit,
    onOpenModes: () -> Unit
) {
    val lang = state.language
    val breakdown = state.latestDealBreakdown ?: return
    val noiWon = state.noiMatchPoints > state.loroMatchPoints
    val draw = state.noiMatchPoints == state.loroMatchPoints
    val target = state.gameMode.targetScore

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false, usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .widthIn(max = 520.dp)
                .shadow(16.dp, RoundedCornerShape(12.dp))
                .border(1.8.dp, BrassGold, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            color = IvoryStock
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isMatchEnd) Localization.matchEndTitle(noiWon, draw, lang)
                    else "${Localization.modeName(state.gameMode, lang)} — ${Localization.dealEndTitle(breakdown.dealNumber, lang)}",
                    color = SepiaInk,
                    fontFamily = DisplaySerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center
                )

                ScoreBreakdownTable(breakdown, lang)

                // Invariant check pill
                Row(
                    modifier = Modifier
                        .background(
                            if (breakdown.invariantValid) StatusOkGreen.copy(alpha = 0.16f) else StatusErrRed.copy(alpha = 0.18f),
                            RoundedCornerShape(6.dp)
                        )
                        .border(
                            1.dp,
                            if (breakdown.invariantValid) StatusOkGreen else StatusErrRed,
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (breakdown.invariantValid) Icons.Default.CheckCircle else Icons.Default.Error,
                        contentDescription = null,
                        tint = if (breakdown.invariantValid) StatusOkGreen else StatusErrRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${breakdown.noiCardPoints} + ${breakdown.loroCardPoints} + 6 = ${breakdown.invariantSum} / 99 (${if (breakdown.invariantValid) "OK" else "ERR"})",
                        color = if (breakdown.invariantValid) StatusOkGreen else StatusErrRed,
                        fontFamily = LogMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Ottocento target 800 progress bar
                if (target != null) {
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${Localization.teamLabel(Team.NOI, lang)}: ${state.noiMatchPoints} / $target",
                            color = BolognaCrimson,
                            fontFamily = LogMono,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        LinearProgressIndicator(
                            progress = { (state.noiMatchPoints.toFloat() / target).coerceIn(0f, 1f) },
                            color = BolognaCrimson,
                            trackColor = IvoryAged,
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = "${Localization.teamLabel(Team.LORO, lang)}: ${state.loroMatchPoints} / $target",
                            color = SepiaInk,
                            fontFamily = LogMono,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        LinearProgressIndicator(
                            progress = { (state.loroMatchPoints.toFloat() / target).coerceIn(0f, 1f) },
                            color = WalnutMid,
                            trackColor = IvoryAged,
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(WalnutDeep, RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${Localization.teamLabel(Team.NOI, lang)}: ${state.noiMatchPoints}",
                            color = BrassGold,
                            fontFamily = DisplaySerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "${Localization.teamLabel(Team.LORO, lang)}: ${state.loroMatchPoints}",
                            color = IvoryStock,
                            fontFamily = DisplaySerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenModes,
                        modifier = Modifier.testTag("summary_modes_button")
                    ) {
                        Icon(Icons.Default.Home, contentDescription = Localization.homeLabel(lang), tint = SepiaInk, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(Localization.homeLabel(lang), color = SepiaInk, fontSize = 12.sp)
                    }
                    if (isMatchEnd) {
                        Button(
                            onClick = onNewMatch,
                            colors = ButtonDefaults.buttonColors(containerColor = WalnutMid, contentColor = IvoryStock),
                            modifier = Modifier.weight(1f).testTag("new_match_button")
                        ) {
                            Text(Localization.newMatchForModeBtn(state.gameMode, lang), fontSize = 12.5.sp)
                        }
                    } else {
                        Button(
                            onClick = onNextDeal,
                            colors = ButtonDefaults.buttonColors(containerColor = WalnutMid, contentColor = IvoryStock),
                            modifier = Modifier.weight(1f).testTag("next_deal_button")
                        ) {
                            Text(Localization.nextDealBtn(lang), fontSize = 12.5.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreBreakdownTable(b: DealScoreBreakdown, lang: GameLanguage) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(IvoryAged, RoundedCornerShape(6.dp))
            .border(1.dp, SepiaMuted.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("", modifier = Modifier.weight(1.4f))
            Text(
                Localization.teamLabel(Team.NOI, lang),
                color = BolognaCrimson,
                fontFamily = DisplaySerif,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
            Text(
                Localization.teamLabel(Team.LORO, lang),
                color = SepiaInk,
                fontFamily = DisplaySerif,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
        }
        ScoreRow(Localization.cardPointsLabel(lang), b.noiCardPoints.toString(), b.loroCardPoints.toString())
        ScoreRow(Localization.lastTrickBonusLabel(lang), "+${b.noiLastTrickBonus}", "+${b.loroLastTrickBonus}")
        ScoreRow(Localization.cardsCountLabel(62, lang), b.noiCardCount.toString(), b.loroCardCount.toString(), muted = true)
        if (b.noiAccusiBonus > 0 || b.loroAccusiBonus > 0) {
            ScoreRow(Localization.accusiToggleLabel(lang), "+${b.noiAccusiBonus}", "+${b.loroAccusiBonus}")
        }
        HorizontalDivider(color = SepiaMuted.copy(alpha = 0.4f))
        ScoreRow(Localization.dealTotalLabel(lang), b.noiGrandTotal.toString(), b.loroGrandTotal.toString(), bold = true)
    }
}

@Composable
private fun ScoreRow(label: String, noi: String, loro: String, bold: Boolean = false, muted: Boolean = false) {
    val c = if (muted) SepiaMuted else SepiaInk
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            color = c,
            fontSize = if (bold) 12.5.sp else 11.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1.4f)
        )
        Text(
            text = noi,
            color = c,
            fontFamily = LogMono,
            fontSize = if (bold) 12.5.sp else 11.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
        Text(
            text = loro,
            color = c,
            fontFamily = LogMono,
            fontSize = if (bold) 12.5.sp else 11.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}
