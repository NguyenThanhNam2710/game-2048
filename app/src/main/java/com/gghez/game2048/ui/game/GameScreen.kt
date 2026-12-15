package com.gghez.game2048.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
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
import com.gghez.game2048.ui.components.TipsCarousel
import com.gghez.game2048.ui.theme.Carbon
import com.gghez.game2048.ui.theme.Chrome
import com.gghez.game2048.ui.theme.Ice
import com.gghez.game2048.ui.theme.NeonAmber
import com.gghez.game2048.ui.theme.RacingRed
import com.gghez.game2048.ui.theme.Silver
import com.gghez.game2048.ui.theme.Steel

/**
 * "Garage" layout:
 *
 *   header (wordmark)
 *   instrument cluster (score, best, RPM bar toward 2048, time, moves)
 *   ---- flexible space ----
 *   full-width square board
 *   tips card ("radio")
 *   ---- flexible space ----
 *   dock (premium · history · UNDO · new game · settings)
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
    val maxTile = ui.state.board.values().maxOrNull() ?: 0
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 20.dp),
        ) {
            AppTitle()
            Spacer(Modifier.height(16.dp))

            InstrumentCluster(
                score = ui.state.score,
                best = ui.bestScore,
                elapsedSeconds = ui.elapsedSeconds,
                moves = ui.state.moves,
                maxTile = maxTile,
            )

            Spacer(Modifier.weight(1f))

            Box(Modifier.fillMaxWidth()) {
                GameGrid(
                    board = ui.state.board,
                    dark = dark,
                    fastAnimations = ui.settings.fastAnimations,
                    onSwipe = onSwipe,
                    modifier = Modifier.fillMaxWidth(),
                )
                when (ui.state.status) {
                    GameStatus.WON -> Overlay("🏆 ${stringResource(R.string.you_win)} 🏁") {
                        TextButton(onClick = onContinue) { Text("▶️ " + stringResource(R.string.continue_playing)) }
                        TextButton(onClick = onConfirmNewGame) { Text("🔄 " + stringResource(R.string.start)) }
                    }
                    GameStatus.LOST -> Overlay("💥 ${stringResource(R.string.game_over)}") {
                        TextButton(onClick = onConfirmNewGame) { Text("🔄 " + stringResource(R.string.start)) }
                    }
                    GameStatus.PLAYING -> {}
                }
            }

            Spacer(Modifier.height(20.dp))
            TipsCarousel(fastAnimations = ui.settings.fastAnimations)

            Spacer(Modifier.weight(1f))

            BottomDock(
                canUndo = ui.canUndo,
                onHistory = onOpenHistory,
                onOpenPremiumScreen = onOpenPremiumScreen,
                onUndo = onUndo,
                onNewGame = onNewGame,
                onSettings = onOpenSettings,
            )
        }
    }
    if (ui.showNewGameDialog) NewGameDialog(onConfirm = onConfirmNewGame, onDismiss = onDismissDialog)
}

/** Always-dark "dashboard" card: score + best on top, RPM bar toward 2048, time and moves below. */
@Composable
private fun InstrumentCluster(score: Int, best: Int, elapsedSeconds: Long, moves: Int, maxTile: Int) {
    val shape = RoundedCornerShape(20.dp)
    // Board values are powers of two, so trailing zeros == log2. 2048 -> 11/11 = full bar.
    val progress = if (maxTile < 2) 0f else (Integer.numberOfTrailingZeros(maxTile) / 11f).coerceIn(0f, 1f)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Steel, Carbon)))
            .border(2.dp, Silver.copy(alpha = 0.35f), shape)
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text(
                    "🏎️ ${stringResource(R.string.score)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Silver,
                    maxLines = 1,
                )
                Text(
                    score.toString(),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    color = Chrome,
                    maxLines = 1,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "🏆 ${stringResource(R.string.best_score)}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonAmber,
                    maxLines = 1,
                )
                Text(
                    best.toString(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    color = Chrome,
                    maxLines = 1,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        // RPM bar: cool -> amber -> red as the best tile approaches 2048.
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black.copy(alpha = 0.45f)),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progress)
                    .height(8.dp)
                    .background(Brush.horizontalGradient(listOf(Ice, NeonAmber, RacingRed))),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "⏱ ${formatTime(elapsedSeconds)}   🛞 $moves ${stringResource(R.string.moves_suffix)}",
                modifier = Modifier.weight(1f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                color = Chrome,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "🔥 $maxTile/2048",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = NeonAmber,
                maxLines = 1,
            )
        }
    }
}

/** Rounded-rectangle dock; Undo is the big red "start button" in the middle. */
@Composable
private fun BottomDock(
    canUndo: Boolean,
    onHistory: () -> Unit,
    onOpenPremiumScreen: () -> Unit,
    onUndo: () -> Unit,
    onNewGame: () -> Unit,
    onSettings: () -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(2.dp, RacingRed.copy(alpha = 0.45f), shape)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onOpenPremiumScreen) {
            Icon(
                painter = painterResource(R.drawable.ic_crown),
                contentDescription = stringResource(R.string.premium_title),
                tint = Color.Unspecified,
            )
        }
        DockButton(Icons.Default.History, stringResource(R.string.history_title), onHistory)
        FilledIconButton(
            onClick = onUndo,
            enabled = canUndo,
            modifier = Modifier.size(52.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = RacingRed,
                contentColor = Color.White,
                disabledContainerColor = Steel.copy(alpha = 0.5f),
                disabledContentColor = Silver,
            ),
        ) {
            Icon(Icons.AutoMirrored.Filled.Undo, stringResource(R.string.undo))
        }
        DockButton(Icons.Default.Refresh, stringResource(R.string.cd_restart), onNewGame)
        DockButton(Icons.Default.Settings, stringResource(R.string.cd_settings), onSettings)
    }
}

@Composable
private fun DockButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
        Icon(icon, description, tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun BoxScope.Overlay(title: String, actions: @Composable () -> Unit) {
    Box(
        Modifier
            .matchParentSize()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.9f))
            // Swallow pointer events so the board behind never receives swipes.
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

@Composable
private fun AppTitle(modifier: Modifier = Modifier) {
    Text(
        text = "🏁 ${stringResource(R.string.app_name)}",
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private fun formatTime(seconds: Long): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}
