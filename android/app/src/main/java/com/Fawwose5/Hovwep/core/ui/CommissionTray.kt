package com.Fawwose5.Hovwep.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import com.Fawwose5.Hovwep.R
import com.Fawwose5.Hovwep.core.theme.BgDeep
import com.Fawwose5.Hovwep.core.theme.BgVelvet
import com.Fawwose5.Hovwep.core.theme.GoldHighlight
import com.Fawwose5.Hovwep.core.theme.GoldPrimary
import com.Fawwose5.Hovwep.core.theme.TextSecondary
import com.Fawwose5.Hovwep.domain.model.Commission

@Composable
fun CommissionTray(
    commission: Commission,
    modifier: Modifier = Modifier
) {
    val accent = stoneAccent(commission.stone.color)
    val colorName = stoneName(commission.stone.color)
    val cutLabel = cutName(commission.stone.cut)
    val border by animateColorAsState(
        targetValue = if (commission.isComplete) GoldHighlight else accent.copy(alpha = 0.45f),
        animationSpec = tween(260),
        label = "trayBorder"
    )
    val pulse by animateFloatAsState(
        targetValue = if (commission.isComplete) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow),
        label = "trayPulse"
    )
    val stateLabel = stringResource(
        R.string.tray_state,
        colorName,
        cutLabel,
        commission.filled,
        commission.demand
    )

    Surface(
        modifier = modifier
            .height(92.dp)
            .graphicsLayer {
                scaleX = pulse
                scaleY = pulse
            }
            .semantics { stateDescription = stateLabel },
        shape = RoundedCornerShape(14.dp),
        color = if (commission.isComplete) BgVelvet else BgVelvet.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, border),
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(stoneArt(commission.stone.color)),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(28.dp)
                )
                Box(
                    modifier = Modifier
                        .padding(start = 2.dp)
                        .size(18.dp)
                        .background(BgDeep.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(cutBadge(commission.stone.cut)),
                        contentDescription = null,
                        tint = GoldHighlight,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Text(
                text = stringResource(R.string.pair_label, cutLabel, colorName),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 8.sp,
                lineHeight = 11.sp,
                letterSpacing = 0.6.sp,
                color = TextSecondary,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.fraction, commission.filled, commission.demand),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 20.sp,
                    color = if (commission.isComplete) GoldHighlight else GoldPrimary
                )
                if (commission.isComplete) {
                    Text(
                        text = stringResource(R.string.mark_complete),
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        color = GoldHighlight,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        }
    }
}
