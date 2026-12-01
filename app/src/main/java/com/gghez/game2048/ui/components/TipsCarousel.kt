package com.gghez.game2048.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gghez.game2048.R
import kotlinx.coroutines.delay

private const val TIP_ROTATION_MS = 5_000L

// Kitsune (fox spirit) from Japanese folklore — public domain theme, drawn by the system emoji font.
private const val MASCOT = "🦊"

/**
 * The kitsune mascot "speaks" one gameplay tip at a time in a speech bubble and
 * rotates to the next every few seconds. The rotation index is local presentation
 * state. Tips come from the localized `game_tips` string array.
 */
@Composable
fun TipsCarousel(fastAnimations: Boolean, modifier: Modifier = Modifier) {
    val tips = stringArrayResource(R.array.game_tips)
    if (tips.isEmpty()) return

    var index by remember { mutableIntStateOf(0) }
    LaunchedEffectRotation(tipCount = tips.size) { index = (index + 1) % tips.size }

    val tipLabel = stringResource(R.string.cd_tip)
    // Bubble with a squared top-start corner pointing at the mascot.
    val bubble = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp)
    val fadeMs = if (fastAnimations) 150 else 400

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            MASCOT,
            fontSize = 38.sp,
            modifier = Modifier.semantics { contentDescription = tipLabel },
        )
        Crossfade(
            targetState = index,
            animationSpec = tween(fadeMs),
            label = "tip",
            modifier = Modifier
                .weight(1f)
                .clip(bubble)
                .background(MaterialTheme.colorScheme.surface)
                .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), bubble),
        ) { i ->
            Text(
                tips[i],
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f),
                // Constant two-line height so the bubble never resizes as tips rotate.
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Advances the tip on a fixed interval; a single tip never rotates. */
@Composable
private fun LaunchedEffectRotation(tipCount: Int, advance: () -> Unit) {
    LaunchedEffect(tipCount) {
        if (tipCount <= 1) return@LaunchedEffect
        while (true) {
            delay(TIP_ROTATION_MS)
            advance()
        }
    }
}