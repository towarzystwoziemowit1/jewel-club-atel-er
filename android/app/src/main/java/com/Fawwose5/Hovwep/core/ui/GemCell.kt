package com.Fawwose5.Hovwep.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Fawwose5.Hovwep.R
import com.Fawwose5.Hovwep.core.theme.BgDeep
import com.Fawwose5.Hovwep.core.theme.GemRuby
import com.Fawwose5.Hovwep.core.theme.GoldHighlight
import com.Fawwose5.Hovwep.core.theme.GoldPrimary
import com.Fawwose5.Hovwep.core.theme.TextSecondary
import com.Fawwose5.Hovwep.domain.model.BenchCell

@Composable
fun GemCell(
    cell: BenchCell,
    tile: Dp,
    rimmed: Boolean,
    ghost: Boolean,
    showCutLabel: Boolean,
    animate: Boolean,
    shake: Float,
    onTap: () -> Unit
) {
    val pop = remember(cell.id) { Animatable(if (animate) 0.62f else 1f) }
    LaunchedEffect(cell.id) {
        pop.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessLow))
    }
    val cracked = cell.crackedFor > 0
    val badgeSize = if (tile > 56.dp) 14.dp else 11.dp
    val stoneLabel = stoneName(cell.stone.color)
    val cutLabel = cutName(cell.stone.cut)
    val description = if (cell.isSealed && !ghost) {
        stringResource(R.string.cd_seal)
    } else {
        stringResource(R.string.cd_stone, stoneLabel, cutLabel)
    }
    val rimColor = when {
        cracked -> GemRuby
        cell.isRare -> GoldHighlight
        rimmed -> GoldPrimary
        else -> Color.Transparent
    }

    Box(
        modifier = Modifier
            .size(tile)
            .offset(x = shake.dp)
            .graphicsLayer {
                scaleX = pop.value
                scaleY = pop.value
            }
            .padding(2.dp)
            .background(BgDeep.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
            .border(
                width = if (rimColor == Color.Transparent) 0.dp else 1.5.dp,
                color = rimColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(enabled = cell.isTappable, onClick = onTap)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        if (cell.isSealed) {
            Image(
                painter = painterResource(stoneArt(cell.stone.color)),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(tile - 22.dp)
                    .alpha(if (ghost) 0.45f else 0f)
            )
            Image(
                painter = painterResource(R.drawable.sprite_5),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(tile - 12.dp)
                    .alpha(if (ghost) 0.55f else 1f)
            )
        } else {
            Image(
                painter = painterResource(stoneArt(cell.stone.color)),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(tile - 18.dp)
                    .alpha(if (cracked) 0.35f else 1f)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(3.dp)
                    .size(badgeSize + 4.dp)
                    .background(BgDeep.copy(alpha = 0.72f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(cutBadge(cell.stone.cut)),
                    contentDescription = null,
                    tint = GoldHighlight,
                    modifier = Modifier.size(badgeSize)
                )
            }
            if (showCutLabel) {
                Text(
                    text = cutLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 7.sp,
                    lineHeight = 9.sp,
                    letterSpacing = 0.4.sp,
                    color = TextSecondary,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 3.dp, bottom = 3.dp)
                )
            }
        }
    }
}
