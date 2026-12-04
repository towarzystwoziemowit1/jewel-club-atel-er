package com.Fawwose5.Hovwep.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.Fawwose5.Hovwep.core.theme.BgSurface
import com.Fawwose5.Hovwep.core.theme.GoldPrimary

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    radius: Int = 24,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(radius.dp),
        color = BgSurface.copy(alpha = 0.94f),
        tonalElevation = 8.dp,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.38f))
    ) {
        Column(content = content)
    }
}
