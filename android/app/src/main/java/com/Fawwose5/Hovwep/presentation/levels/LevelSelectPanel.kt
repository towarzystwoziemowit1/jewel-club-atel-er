package com.Fawwose5.Hovwep.presentation.levels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Fawwose5.Hovwep.R
import com.Fawwose5.Hovwep.core.di.AppViewModelFactory
import com.Fawwose5.Hovwep.core.theme.BgDeep
import com.Fawwose5.Hovwep.core.theme.BgRaised
import com.Fawwose5.Hovwep.core.theme.BgVelvet
import com.Fawwose5.Hovwep.core.theme.GoldHighlight
import com.Fawwose5.Hovwep.core.theme.GoldPrimary
import com.Fawwose5.Hovwep.core.theme.OutlineSoft
import com.Fawwose5.Hovwep.core.theme.TextMuted
import com.Fawwose5.Hovwep.core.ui.ScreenScaffold
import com.Fawwose5.Hovwep.core.ui.stoneAccent

@Composable
fun LevelSelectRoute(
    onPick: (Int) -> Unit,
    onBack: () -> Unit
) {
    val levelSelectViewModel: LevelSelectViewModel = viewModel(factory = AppViewModelFactory)
    val state by levelSelectViewModel.state.collectAsStateWithLifecycle()

    LevelSelectScreen(state = state, onPick = onPick, onBack = onBack)
}

@Composable
private fun LevelSelectScreen(
    state: LevelSelectUiState,
    onPick: (Int) -> Unit,
    onBack: () -> Unit
) {
    ScreenScaffold(
        overlay = Brush.verticalGradient(
            listOf(
                BgDeep.copy(alpha = 0.90f),
                BgVelvet.copy(alpha = 0.86f),
                BgDeep.copy(alpha = 0.96f)
            )
        ),
        title = stringResource(R.string.levels),
        caption = stringResource(R.string.levels_caption),
        backLabel = stringResource(R.string.back),
        onBack = onBack
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.plates.chunked(3).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { plate ->
                        LevelPlateCard(
                            plate = plate,
                            onPick = onPick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelPlateCard(
    plate: LevelPlate,
    onPick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val stateLabel = stringResource(R.string.level_state, plate.level, plate.stars)
    val lockedLabel = stringResource(R.string.cd_locked)
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(
                if (plate.unlocked) BgVelvet.copy(alpha = 0.92f) else BgRaised,
                RoundedCornerShape(14.dp)
            )
            .border(
                width = if (plate.unlocked) 1.5.dp else 1.dp,
                brush = if (plate.unlocked) {
                    Brush.linearGradient(listOf(GoldPrimary, GoldHighlight))
                } else {
                    Brush.linearGradient(listOf(OutlineSoft, OutlineSoft))
                },
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(enabled = plate.unlocked) { onPick(plate.level) }
            .semantics {
                stateDescription = stateLabel
                if (!plate.unlocked) {
                    contentDescription = lockedLabel
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (plate.unlocked) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = plate.level.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = GoldHighlight
                )
                Row(modifier = Modifier.padding(top = 4.dp)) {
                    plate.demands.forEach { stone ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .size(8.dp)
                                .background(stoneAccent(stone.color), CircleShape)
                        )
                    }
                }
                Row(modifier = Modifier.padding(top = 4.dp)) {
                    repeat(3) { index ->
                        Text(
                            text = stringResource(R.string.star_mark),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 12.sp,
                            color = GoldPrimary,
                            modifier = Modifier
                                .padding(horizontal = 1.dp)
                                .alpha(if (index < plate.stars) 1f else 0.22f)
                        )
                    }
                }
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    painter = painterResource(R.drawable.ic_lock),
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier
                        .size(20.dp)
                        .alpha(0.4f)
                )
                Text(
                    text = stringResource(R.string.locked),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
