package com.gghez.game2048.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Hanko (seal stamp) style card: vermillion frame when highlighted. */
@Composable
fun ScoreCard(
    label: String,
    value: Int,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
    emoji: String = "",
) {
    val shape = RoundedCornerShape(10.dp)
    val accent = MaterialTheme.colorScheme.primary
    val ink = MaterialTheme.colorScheme.onBackground
    val background = if (highlighted) accent.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surface
    val frame = if (highlighted) accent.copy(alpha = 0.7f) else ink.copy(alpha = 0.25f)
    Column(
        modifier = modifier
            .clip(shape)
            .background(background)
            .border(2.dp, frame, shape)
            .padding(vertical = 8.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            if (emoji.isEmpty()) label else "$emoji $label",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = ink.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            value.toString(),
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (highlighted) accent else ink,
            maxLines = 1,
        )
    }
}