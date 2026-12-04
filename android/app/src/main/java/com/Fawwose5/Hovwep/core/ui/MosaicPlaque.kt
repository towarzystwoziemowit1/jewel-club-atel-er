package com.Fawwose5.Hovwep.core.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Fawwose5.Hovwep.R
import com.Fawwose5.Hovwep.core.theme.BgDeep
import com.Fawwose5.Hovwep.core.theme.BgVelvet
import com.Fawwose5.Hovwep.core.theme.GoldHighlight
import com.Fawwose5.Hovwep.core.theme.GoldPrimary
import com.Fawwose5.Hovwep.core.theme.TextSecondary
import com.Fawwose5.Hovwep.domain.model.Commission

@Composable
fun MosaicPlaque(
    slots: List<Commission>,
    slotSize: Dp,
    modifier: Modifier = Modifier
) {
    BrassFrame(
        modifier = modifier.fillMaxWidth(),
        radius = 14,
        fill = BgVelvet.copy(alpha = 0.88f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.mosaic_title),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                lineHeight = 12.sp,
                letterSpacing = 3.sp,
                color = TextSecondary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                slots.forEach { slot ->
                    MosaicSlot(slot = slot, slotSize = slotSize)
                }
            }
        }
    }
}

@Composable
private fun MosaicSlot(slot: Commission, slotSize: Dp) {
    val fill by animateFloatAsState(
        targetValue = if (slot.isComplete) 1f else 0.22f,
        animationSpec = tween(420),
        label = "mosaicSlot"
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(slotSize)
                .background(BgDeep.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                .border(
                    width = if (slot.isComplete) 2.dp else 1.dp,
                    brush = if (slot.isComplete) {
                        Brush.linearGradient(listOf(GoldHighlight, GoldPrimary))
                    } else {
                        Brush.linearGradient(listOf(TextSecondary.copy(alpha = 0.35f), TextSecondary.copy(alpha = 0.18f)))
                    },
                    shape = RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(stoneArt(slot.stone.color)),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(slotSize - 14.dp)
                    .alpha(fill)
            )
            Icon(
                painter = painterResource(cutBadge(slot.stone.cut)),
                contentDescription = null,
                tint = GoldHighlight.copy(alpha = 0.75f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(2.dp)
                    .size(12.dp)
            )
        }
        Text(
            text = stringResource(R.string.fraction, slot.filled, slot.demand),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (slot.isComplete) GoldHighlight else TextSecondary,
            modifier = Modifier.padding(top = 3.dp)
        )
    }
}
