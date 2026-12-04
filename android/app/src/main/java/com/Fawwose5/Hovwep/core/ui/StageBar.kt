package com.Fawwose5.Hovwep.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.Fawwose5.Hovwep.core.theme.GoldPrimary
import com.Fawwose5.Hovwep.core.theme.OutlineSoft

@Composable
fun StageBar(
    stage: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth()) {
        repeat(total) { index ->
            val color by animateColorAsState(
                targetValue = if (index < stage) GoldPrimary else OutlineSoft,
                animationSpec = tween(420),
                label = "stageSegment"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = if (index == total - 1) 0.dp else 4.dp)
                    .height(6.dp)
                    .background(color, RoundedCornerShape(3.dp))
            )
        }
    }
}
