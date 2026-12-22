package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.BotDifficulty
import com.example.game.CardStyle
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
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WalnutDeep
import com.example.ui.theme.WalnutMid

/**
 * Clean smartphone-landscape Home / Mode Picker overlay styled in the Osteria walnut & brass theme.
 * Both Quattro Scartate (4 deals) and Ottocento (race to 800) follow official Bolognese rules.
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
                .fillMaxWidth(0.92f)
                .widthIn(max = 720.dp)
                .shadow(20.dp, RoundedCornerShape(14.dp))
                .border(1.5.dp, BrassGold.copy(alpha = 0.85f), RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            color = WalnutDeep
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                            fontSize = 26.sp,
                            lineHeight = 28.sp
                        )
                        Text(
                            text = Localization.chooseModePrompt(lang),
                            color = IvoryAged.copy(alpha = 0.8f),
                            fontSize = 11.sp
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenInfo,
                            modifier = Modifier.testTag("picker_info_button")
                        ) {
                            Icon(OsteriaIcons.MenuBook, contentDescription = Localization.infoTitle(lang), tint = BrassGold)
                        }
                        IconButton(
                            onClick = onRequestExitApp,
                            modifier = Modifier.testTag("picker_exit_button")
                        ) {
                            Icon(OsteriaIcons.Power, contentDescription = Localization.exitAppLabel(lang), tint = IvoryAged)
                        }
                        if (state.hasStartedMatch) {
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

                // Bottom controls: Bot Level chips + Table Pace selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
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
                                        fontSize = 8.sp,
                                        lineHeight = 9.5.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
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
                    fontSize = 9.5.sp
                )
            }
        }
    }
}

/**
 * Secret Easter-egg modal unlocked by tapping the top-left card emblem 5 times.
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
                            fontSize = 20.sp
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
                                        width = 42.dp,
                                        height = 84.dp,
                                        compact = true,
                                        cardStyle = state.cardStyle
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
                .widthIn(max = 340.dp)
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
                    fontSize = 20.sp
                )
                Text(
                    text = Localization.exitConfirmBody(lang),
                    color = SepiaMuted,
                    fontSize = 12.sp,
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
            .padding(horizontal = 13.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(5.dp)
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
                fontSize = 20.sp,
                lineHeight = 22.sp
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
            fontSize = 11.sp,
            lineHeight = 14.sp,
            minLines = 2
        )
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(containerColor = WalnutMid, contentColor = IvoryStock),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(cta, fontFamily = DisplaySerif, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
        }
    }
}

/**
 * Historical & Official Rules Info Modal with 2 tabs: Rules & History | Card Atlas (62).
 */
@Composable
fun InfoHistoryModal(
    lang: GameLanguage,
    cardStyle: CardStyle,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var inspectedAtlasCard by remember { mutableStateOf<TarocchinoCard?>(null) }
    val uriHandler = LocalUriHandler.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 720.dp)
                .fillMaxHeight(0.88f)
                .shadow(16.dp, RoundedCornerShape(10.dp))
                .border(1.5.dp, BrassGold, RoundedCornerShape(10.dp)),
            shape = RoundedCornerShape(10.dp),
            color = IvoryStock
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = OsteriaIcons.MenuBook,
                                contentDescription = null,
                                tint = BolognaCrimson,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = Localization.infoTitle(lang),
                                color = SepiaInk,
                                fontFamily = DisplaySerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp
                            )
                        }
                        Row(
                            modifier = Modifier
                                .background(IvoryAged, RoundedCornerShape(8.dp))
                                .border(1.dp, BrassDark.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                .padding(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            listOf(
                                0 to Localization.infoTabHistoryLabel(lang),
                                1 to Localization.infoTabDeckAtlasLabel(lang)
                            ).forEach { (tabIdx, label) ->
                                val active = selectedTab == tabIdx
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (active) WalnutMid else Color.Transparent)
                                        .clickable { selectedTab = tabIdx }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                        .testTag("info_tab_$tabIdx"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (active) BrassGold else SepiaInk,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("info_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = Localization.closeLabel(lang), tint = SepiaInk)
                    }
                }
                HorizontalDivider(color = BrassDark.copy(alpha = 0.45f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(6.dp))

                if (selectedTab == 0) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Localization.infoBody(lang).forEach { (heading, body) ->
                            Column {
                                Text(
                                    text = heading,
                                    color = BolognaCrimson,
                                    fontFamily = DisplaySerif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                                Text(
                                    text = body,
                                    color = SepiaInk,
                                    fontSize = 11.5.sp,
                                    lineHeight = 15.5.sp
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
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Red (Denari, Coppe): Re > Regina > Cavallo > Fante > Asso > 6 > 7 > 8 > 9 > 10",
                                    color = BolognaCrimson,
                                    fontFamily = LogMono,
                                    fontSize = 9.sp
                                )
                                Text(
                                    text = "Black (Spade, Bastoni): Re > Regina > Cavallo > Fante > 10 > 9 > 8 > 7 > 6 > Asso",
                                    color = SepiaInk,
                                    fontFamily = LogMono,
                                    fontSize = 9.sp
                                )
                                Text(
                                    text = "Trionfi: Angelo > Mondo > Sole > Luna > 16..5 > 4 Mori (1st wins tie) > Bégato | Matto",
                                    color = SepiaMuted,
                                    fontFamily = LogMono,
                                    fontSize = 9.sp
                                )
                                Text(
                                    text = "Scoring: 87 card pts (pair counting) + 6 last trick = 93 + Cricche & Sequenze → rounded to 5",
                                    color = BolognaCrimson,
                                    fontFamily = LogMono,
                                    fontSize = 9.sp
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, BrassGold.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                                .clickable {
                                    runCatching { uriHandler.openUri(Localization.ACADEMY_URL) }
                                }
                                .testTag("academy_link_card"),
                            shape = RoundedCornerShape(8.dp),
                            color = BrassGold.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = Localization.academyLinkTitle(lang),
                                        color = BolognaCrimson,
                                        fontFamily = DisplaySerif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    )
                                    Text(
                                        text = Localization.academyLinkBody(lang),
                                        color = SepiaInk,
                                        fontSize = 11.sp,
                                        lineHeight = 14.5.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = WalnutMid
                                ) {
                                    Text(
                                        text = Localization.academyLinkBtn(lang),
                                        color = BrassGold,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    DeckAtlasContent(
                        lang = lang,
                        cardStyle = cardStyle,
                        onCardTap = { inspectedAtlasCard = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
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

    inspectedAtlasCard?.let { card ->
        CardGlossModal(
            card = card,
            lang = lang,
            cardStyle = cardStyle,
            onDismiss = { inspectedAtlasCard = null }
        )
    }
}

@Composable
private fun DeckAtlasContent(
    lang: GameLanguage,
    cardStyle: CardStyle,
    onCardTap: (TarocchinoCard) -> Unit,
    modifier: Modifier = Modifier
) {
    val suitSections = remember {
        val all = TarocchinoDeck.createDeck()
        val trionfiOrdered = all.filter { it.isMatto } + all
            .filter { it.suit == Suit.TRIONFI && !it.isMatto }
            .sortedWith(compareByDescending<TarocchinoCard> { it.trickRank }.thenBy { it.sortOrder })
        val suitOrder = listOf(Suit.TRIONFI, Suit.DENARI, Suit.COPPE, Suit.SPADE, Suit.BASTONI)
        suitOrder.map { suit ->
            val cards = if (suit == Suit.TRIONFI) {
                trionfiOrdered
            } else {
                all.filter { it.suit == suit }.sortedByDescending { it.trickRank }
            }
            suit to cards
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = Localization.atlasHintLabel(lang),
                color = SepiaMuted,
                fontSize = 11.sp,
                fontStyle = FontStyle.Italic
            )
        }
        items(suitSections) { (suit, cards) ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(IvoryAged.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
                    .border(1.dp, BrassDark.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${Localization.suitName(suit, lang)} (${cards.size})",
                        color = suitAccentColor(suit, cardStyle),
                        fontFamily = DisplaySerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    )
                    if (suit != Suit.TRIONFI) {
                        Text(
                            text = if (suit.isRed) "Asso > 6 > ... > 10" else "10 > ... > 6 > Asso",
                            color = SepiaMuted,
                            fontFamily = LogMono,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    cards.forEach { card ->
                        Column(
                            modifier = Modifier
                                .width(56.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onCardTap(card) }
                                .padding(bottom = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            CartaLungaView(
                                card = card,
                                width = 48.dp,
                                height = 96.dp,
                                compact = true,
                                cardStyle = cardStyle
                            )
                            Text(
                                text = card.traditionalName.substringBefore(" di "),
                                color = SepiaInk,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (card.isMatto) Localization.mattoSpecialAtlasTag(lang)
                                else if (card.isSpecialHonor) "${card.honorValue} pt"
                                else "½ pt",
                                color = if (card.honorValue >= 4) BolognaCrimson else SepiaMuted,
                                fontFamily = LogMono,
                                fontSize = 7.8.sp,
                                maxLines = 1
                            )
                        }
                    }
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
    cardStyle: CardStyle,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .widthIn(max = 350.dp)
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
                    width = 64.dp,
                    height = 128.dp,
                    highlighted = true,
                    cardStyle = cardStyle
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = card.traditionalName,
                        color = SepiaInk,
                        fontFamily = DisplaySerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                    Text(
                        text = Localization.cardGloss(card, lang),
                        color = BolognaCrimson,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.5.sp
                    )
                    Text(
                        text = "${Localization.suitName(card.suit, lang)} • ${Localization.cardPairValueLabel(card, lang)}",
                        color = SepiaMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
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
    cardStyle: CardStyle,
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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${Localization.lastTrickLabel(lang)} (#${outcome.trickNumber})",
                    color = BrassGold,
                    fontFamily = DisplaySerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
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
                                width = 50.dp,
                                height = 100.dp,
                                highlighted = isWinner,
                                compact = true,
                                cardStyle = cardStyle
                            )
                            Spacer(modifier = Modifier.height(3.dp))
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
                    fontSize = 11.5.sp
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
 * Compact 2-column smartphone-landscape Score Summary Modal designed to fit cleanly
 * within 320–380 dp vertical height with ZERO scrolling and NO internal invariant pills.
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
                .fillMaxWidth(0.74f)
                .widthIn(max = 500.dp)
                .shadow(16.dp, RoundedCornerShape(12.dp))
                .border(1.8.dp, BrassGold, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            color = IvoryStock
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = if (isMatchEnd) Localization.matchEndTitle(noiWon, draw, lang)
                    else "${Localization.modeName(state.gameMode, lang)} — ${Localization.dealEndTitle(breakdown.dealNumber, lang)}",
                    color = SepiaInk,
                    fontFamily = DisplaySerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // LEFT COLUMN: Official Deal Breakdown
                    Column(
                        modifier = Modifier.weight(1.3f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ScoreBreakdownTable(breakdown, lang)
                        if (!breakdown.dealerMadeTrick) {
                            Text(
                                text = Localization.dealerMonteCappottoNote(lang),
                                color = BolognaCrimson,
                                fontSize = 9.sp,
                                fontStyle = FontStyle.Italic,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // RIGHT COLUMN: Match Totals, Progress Bar, Actions
                    Column(
                        modifier = Modifier.weight(0.92f),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (target != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(IvoryAged, RoundedCornerShape(8.dp))
                                    .border(1.dp, SepiaMuted.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "${Localization.teamLabel(Team.NOI, lang)}: ${state.noiMatchPoints} / $target",
                                    color = BolognaCrimson,
                                    fontFamily = LogMono,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                LinearProgressIndicator(
                                    progress = { (state.noiMatchPoints.toFloat() / target).coerceIn(0f, 1f) },
                                    color = BolognaCrimson,
                                    trackColor = IvoryStock,
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${Localization.teamLabel(Team.LORO, lang)}: ${state.loroMatchPoints} / $target",
                                    color = SepiaInk,
                                    fontFamily = LogMono,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                LinearProgressIndicator(
                                    progress = { (state.loroMatchPoints.toFloat() / target).coerceIn(0f, 1f) },
                                    color = WalnutMid,
                                    trackColor = IvoryStock,
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(WalnutDeep, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = Localization.teamLabel(Team.NOI, lang),
                                        color = IvoryAged,
                                        fontFamily = DisplaySerif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "${state.noiMatchPoints}",
                                        color = BrassGold,
                                        fontFamily = DisplaySerif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp
                                    )
                                }
                                HorizontalDivider(color = BrassDark.copy(alpha = 0.4f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = Localization.teamLabel(Team.LORO, lang),
                                        color = IvoryAged,
                                        fontFamily = DisplaySerif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    )
                                    Text(
                                        text = "${state.loroMatchPoints}",
                                        color = IvoryStock,
                                        fontFamily = DisplaySerif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp
                                    )
                                }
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
                            }
                            if (isMatchEnd) {
                                Button(
                                    onClick = onNewMatch,
                                    colors = ButtonDefaults.buttonColors(containerColor = WalnutMid, contentColor = IvoryStock),
                                    modifier = Modifier.weight(1f).testTag("new_match_button")
                                ) {
                                    Text(
                                        Localization.newMatchForModeBtn(state.gameMode, lang),
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Button(
                                    onClick = onNextDeal,
                                    colors = ButtonDefaults.buttonColors(containerColor = WalnutMid, contentColor = IvoryStock),
                                    modifier = Modifier.weight(1f).testTag("next_deal_button")
                                ) {
                                    Text(Localization.nextDealBtn(lang), fontSize = 12.sp, maxLines = 1)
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
private fun ScoreBreakdownTable(b: DealScoreBreakdown, lang: GameLanguage) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(IvoryAged, RoundedCornerShape(8.dp))
            .border(1.dp, SepiaMuted.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("", modifier = Modifier.weight(1.4f))
            Text(
                Localization.teamLabel(Team.NOI, lang),
                color = BolognaCrimson,
                fontFamily = DisplaySerif,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                modifier = Modifier.weight(0.62f),
                textAlign = TextAlign.End
            )
            Text(
                Localization.teamLabel(Team.LORO, lang),
                color = SepiaInk,
                fontFamily = DisplaySerif,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                modifier = Modifier.weight(0.62f),
                textAlign = TextAlign.End
            )
        }
        ScoreRow(Localization.cardPointsLabel(lang), b.noiCardPoints.toString(), b.loroCardPoints.toString())
        ScoreRow(Localization.lastTrickBonusLabel(lang), "+${b.noiLastTrickBonus}", "+${b.loroLastTrickBonus}")
        if (b.noiDeclaredBonus > 0 || b.loroDeclaredBonus > 0) {
            ScoreRow(Localization.declaredTitle(lang), "+${b.noiDeclaredBonus}", "+${b.loroDeclaredBonus}")
        }
        if (b.noiCapturedCombos > 0 || b.loroCapturedCombos > 0) {
            ScoreRow(Localization.capturedCombosLabel(lang), "+${b.noiCapturedCombos}", "+${b.loroCapturedCombos}")
        }
        ScoreRow(Localization.cardsCountLabel(lang), b.noiCardCount.toString(), b.loroCardCount.toString(), muted = true)
        HorizontalDivider(color = SepiaMuted.copy(alpha = 0.4f))
        ScoreRow(Localization.rawTotalLabel(lang), b.noiRawTotal.toString(), b.loroRawTotal.toString(), muted = true)
        ScoreRow(Localization.roundedLabel(lang), b.noiRoundedTotal.toString(), b.loroRoundedTotal.toString(), bold = true)
    }
}

@Composable
private fun ScoreRow(label: String, noi: String, loro: String, bold: Boolean = false, muted: Boolean = false) {
    val c = if (muted) SepiaMuted else SepiaInk
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            color = c,
            fontSize = if (bold) 11.5.sp else 10.5.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1.4f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = noi,
            color = if (bold) BolognaCrimson else c,
            fontFamily = LogMono,
            fontSize = if (bold) 11.5.sp else 10.5.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(0.62f),
            textAlign = TextAlign.End
        )
        Text(
            text = loro,
            color = c,
            fontFamily = LogMono,
            fontSize = if (bold) 11.5.sp else 10.5.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(0.62f),
            textAlign = TextAlign.End
        )
    }
}
