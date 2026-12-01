package com.gghez.game2048.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gghez.game2048.R
import com.gghez.game2048.data.settings.ThemeMode
import com.gghez.game2048.domain.Direction
import com.gghez.game2048.domain.GameStatus
import com.gghez.game2048.ui.components.GameGrid
import com.gghez.game2048.ui.components.NewGameDialog
import com.gghez.game2048.ui.components.ScoreCard
import com.gghez.game2048.ui.components.TipsCarousel

/**
 * "Yokai Matsuri" portrait layout — actions on top, mascot at the bottom:
 *
 *   header (torii title + premium crown)
 *   two hanko cards (score · best)
 *   stats strip (time · moves)
 *   row of wooden plaques (history · [leaderboard] · UNDO · new game · settings)
 *   ---- flexible space ----
 *   full-width square board
 *   ---- flexible space ----
 *   kitsune speech bubble (tips)
 *
 * The board is ALWAYS full width and never shrinks; the flexible spaces collapse first.
 */
@Composable
fun GameScreen(
    ui: GameUiState,
    onSwipe: (Direction) -> Unit,
    onNewGame: () -> Unit,
    onConfirmNewGame: () -> Unit,
    onDismissDialog: () -> Unit,
    onUndo: () -> Unit,
    onContinue: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenPremiumScreen: () -> Unit,
) {
    val dark = ui.settings.theme == ThemeMode.DARK
    Box(Modifier.fillMaxSize()) {
        Petals()
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Header(onOpenPremiumScreen)
            Spacer(Modifier.height(8.dp))

            // Hanko cards.
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ScoreCard(
                    label = stringResource(R.string.score),
                    value = ui.state.score,
                    highlighted = true,
                    modifier = Modifier.weight(1f),
                    emoji = "🌸",
                )
                ScoreCard(
                    label = stringResource(R.string.best_score),
                    value = ui.bestScore,
                    highlighted = false,
                    modifier = Modifier.weight(1f),
                    emoji = "🏯",
                )
            }
            Spacer(Modifier.height(8.dp))

            StatsStrip(elapsedSeconds = ui.elapsedSeconds, moves = ui.state.moves)
            Spacer(Modifier.height(10.dp))

            // Wooden plaques. Undo is always rendered (disabled when nothing to undo)
            // so the row keeps a constant height.
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Plaque(Icons.Default.History, stringResource(R.string.history_title), onOpenHistory, Modifier.weight(1f))
                if (ui.leaderboardAvailable) {
                    Plaque(Icons.Default.EmojiEvents, stringResource(R.string.cd_leaderboard), onOpenLeaderboard, Modifier.weight(1f))
                }
                Plaque(
                    icon = Icons.AutoMirrored.Filled.Undo,
                    description = stringResource(R.string.undo),
                    onClick = onUndo,
                    modifier = Modifier.weight(1.4f),
                    enabled = ui.canUndo,
                    filled = true,
                )
                Plaque(Icons.Default.Refresh, stringResource(R.string.cd_restart), onNewGame, Modifier.weight(1f))
                Plaque(Icons.Default.Settings, stringResource(R.string.cd_settings), onOpenSettings, Modifier.weight(1f))
            }

            Spacer(Modifier.weight(1f))

            // Board — ALWAYS full width (square), never shrinks.
            Box(Modifier.fillMaxWidth()) {
                GameGrid(
                    board = ui.state.board,
                    dark = dark,
                    fastAnimations = ui.settings.fastAnimations,
                    onSwipe = onSwipe,
                    modifier = Modifier.fillMaxWidth(),
                )
                when (ui.state.status) {
                    GameStatus.WON -> Overlay("🎊 ${stringResource(R.string.you_win)} 🎊") {
                        TextButton(onClick = onContinue) { Text("🌸 " + stringResource(R.string.continue_playing)) }
                        TextButton(onClick = onConfirmNewGame) { Text("🏮 " + stringResource(R.string.start)) }
                    }
                    GameStatus.LOST -> Overlay("🏮 ${stringResource(R.string.game_over)}") {
                        TextButton(onClick = onConfirmNewGame) { Text("🌸 " + stringResource(R.string.start)) }
                    }
                    GameStatus.PLAYING -> {}
                }
            }

            Spacer(Modifier.weight(1f))

            // Kitsune speech bubble (fixed height — never reflows the layout).
            TipsCarousel(fastAnimations = ui.settings.fastAnimations)
        }
    }
    if (ui.showNewGameDialog) NewGameDialog(onConfirm = onConfirmNewGame, onDismiss = onDismissDialog)
}

/** Torii + app name on the left, premium crown on the right. */
@Composable
private fun Header(onOpenPremiumScreen: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "⛩️ ${stringResource(R.string.app_name)}",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        IconButton(onClick = onOpenPremiumScreen) {
            Icon(
                painter = painterResource(R.drawable.ic_crown),
                contentDescription = stringResource(R.string.premium_title),
                tint = Color.Unspecified, // keep the gold of the crown vector
            )
        }
    }
}

/** One thin line: time · moves. */
@Composable
private fun StatsStrip(elapsedSeconds: Long, moves: Int) {
    val ink = MaterialTheme.colorScheme.onBackground
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "⏰ ${formatTime(elapsedSeconds)}",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = ink,
            maxLines = 1,
        )
        Text("  ・  ", fontSize = 13.sp, color = ink.copy(alpha = 0.5f))
        Text(
            "👣 $moves ${stringResource(R.string.moves_suffix)}",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = ink.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Square-ish wooden plaque (ema) button; [filled] makes it the vermillion primary action. */
@Composable
private fun Plaque(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    filled: Boolean = false,
) {
    val shape = RoundedCornerShape(12.dp)
    val accent = MaterialTheme.colorScheme.primary
    Box(
        modifier
            .height(48.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(shape)
            .background(if (filled) accent else MaterialTheme.colorScheme.surface)
            .border(2.dp, accent.copy(alpha = 0.45f), shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            description,
            tint = if (filled) MaterialTheme.colorScheme.onPrimary else accent,
        )
    }
}

/** Two faint sakura petals peeking in the corners. Never intercepts touches. */
@Composable
private fun BoxScope.Petals() {
    Text(
        "🌸",
        fontSize = 26.sp,
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(top = 150.dp, end = 4.dp)
            .alpha(0.25f),
    )
    Text(
        "🌸",
        fontSize = 20.sp,
        modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(bottom = 110.dp, start = 4.dp)
            .alpha(0.25f),
    )
}

@Composable
private fun BoxScope.Overlay(title: String, actions: @Composable () -> Unit) {
    Box(
        Modifier
            .matchParentSize()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.9f))
            // Swallow every pointer event so taps and drags never reach the board behind.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent().changes.forEach { it.consume() }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            actions()
        }
    }
}

private fun formatTime(seconds: Long): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}