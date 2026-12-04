package com.Fawwose5.Hovwep.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.Fawwose5.Hovwep.core.theme.GoldDeep
import com.Fawwose5.Hovwep.core.theme.GoldHighlight
import com.Fawwose5.Hovwep.core.theme.GoldPrimary

@Composable
fun BrassFrame(
    modifier: Modifier = Modifier,
    radius: Int = 16,
    fill: Color = Color.Transparent,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius.dp)
    Box(
        modifier = modifier
            .background(fill, shape)
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(listOf(GoldPrimary, GoldDeep, GoldHighlight)),
                shape = shape
            ),
        content = content
    )
}
