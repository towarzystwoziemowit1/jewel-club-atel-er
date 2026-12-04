package com.Fawwose5.Hovwep.presentation.dialog

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Fawwose5.Hovwep.R
import com.Fawwose5.Hovwep.core.theme.BgSurface
import com.Fawwose5.Hovwep.core.theme.GoldHighlight
import com.Fawwose5.Hovwep.core.theme.GoldPrimary
import com.Fawwose5.Hovwep.core.theme.TextSecondary

@Composable
fun PauseDialog(
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onResume,
        containerColor = BgSurface,
        titleContentColor = GoldHighlight,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = stringResource(R.string.pause_title),
                style = MaterialTheme.typography.titleMedium,
                fontSize = 17.sp,
                letterSpacing = 1.4.sp
            )
        },
        text = {
            Text(
                text = stringResource(R.string.game_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onResume) {
                Text(
                    text = stringResource(R.string.resume),
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldPrimary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onMenu) {
                Text(
                    text = stringResource(R.string.menu),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
            }
        }
    )
}
