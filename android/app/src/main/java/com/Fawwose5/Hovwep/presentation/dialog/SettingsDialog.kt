package com.Fawwose5.Hovwep.presentation.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Fawwose5.Hovwep.R
import com.Fawwose5.Hovwep.core.theme.BgRaised
import com.Fawwose5.Hovwep.core.theme.BgSurface
import com.Fawwose5.Hovwep.core.theme.GoldHighlight
import com.Fawwose5.Hovwep.core.theme.GoldPrimary
import com.Fawwose5.Hovwep.core.theme.OutlineSoft
import com.Fawwose5.Hovwep.core.theme.TextPrimary
import com.Fawwose5.Hovwep.domain.model.GameSettings

@Composable
fun SettingsDialog(
    settings: GameSettings,
    onCutLabels: (Boolean) -> Unit,
    onHighlightMatches: (Boolean) -> Unit,
    onReducedMotion: (Boolean) -> Unit,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = BgSurface,
        titleContentColor = GoldHighlight,
        textContentColor = TextPrimary,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.titleMedium,
                fontSize = 17.sp,
                letterSpacing = 1.4.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SettingRow(
                    label = stringResource(R.string.set_cut_labels),
                    checked = settings.cutLabels,
                    onChange = onCutLabels
                )
                SettingRow(
                    label = stringResource(R.string.set_highlight),
                    checked = settings.highlightMatches,
                    onChange = onHighlightMatches
                )
                SettingRow(
                    label = stringResource(R.string.set_motion),
                    checked = settings.reducedMotion,
                    onChange = onReducedMotion
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text(
                    text = stringResource(R.string.close),
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldPrimary
                )
            }
        }
    )
}

@Composable
private fun SettingRow(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    val state = if (checked) {
        stringResource(R.string.switch_on)
    } else {
        stringResource(R.string.switch_off)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics { stateDescription = state },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = GoldHighlight,
                checkedTrackColor = GoldPrimary.copy(alpha = 0.45f),
                uncheckedThumbColor = BgRaised,
                uncheckedTrackColor = OutlineSoft
            )
        )
    }
}
