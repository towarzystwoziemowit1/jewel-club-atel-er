package com.Fawwose5.Hovwep.presentation.gameover

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Fawwose5.Hovwep.R
import com.Fawwose5.Hovwep.core.di.AppViewModelFactory
import com.Fawwose5.Hovwep.core.theme.BgDeep
import com.Fawwose5.Hovwep.core.theme.BgVelvet
import com.Fawwose5.Hovwep.core.theme.GemEmerald
import com.Fawwose5.Hovwep.core.theme.GoldHighlight
import com.Fawwose5.Hovwep.core.theme.GoldPrimary
import com.Fawwose5.Hovwep.core.theme.TextMuted
import com.Fawwose5.Hovwep.core.theme.TextSecondary
import com.Fawwose5.Hovwep.core.ui.GlassCard
import com.Fawwose5.Hovwep.core.ui.MosaicPlaque
import com.Fawwose5.Hovwep.core.ui.PrimaryButton
import com.Fawwose5.Hovwep.core.ui.SecondaryButton
import com.Fawwose5.Hovwep.core.ui.StatCard
import com.Fawwose5.Hovwep.domain.model.RoundOutcome
import com.Fawwose5.Hovwep.domain.model.RoundSummary

@Composable
fun GameOverRoute(
    summary: RoundSummary,
    onPlayAgain: () -> Unit,
    onNextLevel: () -> Unit,
    onAtelier: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = AppViewModelFactory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    GameOverScreen(
        summary = summary,
        state = state,
        onPlayAgain = onPlayAgain,
        onNextLevel = onNextLevel,
        onAtelier = onAtelier,
        onMenu = onMenu
    )
}

@Composable
private fun GameOverScreen(
    summary: RoundSummary,
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onNextLevel: () -> Unit,
    onAtelier: () -> Unit,
    onMenu: () -> Unit
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(summary) { revealed = true }

    val title = when (summary.outcome) {
        RoundOutcome.WIN -> stringResource(R.string.result_win)
        RoundOutcome.OUT_OF_MOVES -> stringResource(R.string.result_moves)
        RoundOutcome.TOO_MANY_FLAWS -> stringResource(R.string.result_flaws)
    }
    val showNext = summary.outcome == RoundOutcome.WIN && summary.level < state.levelCount
    val visibleStats = listOf(
        summary.craft > 0,
        summary.bestChain > 1,
        summary.renovationEarned > 0
    ).count { it }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            BgVelvet.copy(alpha = 0.92f),
                            BgDeep.copy(alpha = 0.98f)
                        ),
                        radius = 1400f
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall.copy(
                    brush = Brush.horizontalGradient(
                        listOf(GoldPrimary, GoldHighlight, GoldPrimary)
                    )
                ),
                fontSize = 28.sp,
                lineHeight = 34.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )

            Spacer(modifier = Modifier.height(18.dp))

            AnimatedVisibility(
                visible = revealed,
                enter = scaleIn(
                    spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow)
                ) + fadeIn(tween(280))
            ) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MosaicPlaque(slots = summary.slots, slotSize = 64.dp)

                        Spacer(modifier = Modifier.height(14.dp))

                        if (visibleStats >= 2) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (summary.craft > 0) {
                                    StatCard(
                                        label = stringResource(R.string.stat_craft),
                                        value = summary.craft.toString(),
                                        accent = GoldHighlight,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (summary.bestChain > 1) {
                                    StatCard(
                                        label = stringResource(R.string.stat_chain),
                                        value = summary.bestChain.toString(),
                                        accent = GoldPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (summary.renovationEarned > 0) {
                                    StatCard(
                                        label = stringResource(R.string.stat_renovation),
                                        value = summary.renovationEarned.toString(),
                                        accent = GemEmerald,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.result_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (summary.stars > 0) {
                            Row(modifier = Modifier.padding(top = 12.dp)) {
                                repeat(summary.stars) {
                                    Text(
                                        text = stringResource(R.string.star_mark),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontSize = 20.sp,
                                        color = GoldHighlight,
                                        modifier = Modifier.padding(horizontal = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = onPlayAgain,
                modifier = Modifier.fillMaxWidth()
            )

            if (showNext) {
                Spacer(modifier = Modifier.height(12.dp))
                SecondaryButton(
                    text = stringResource(R.string.next_level),
                    onClick = onNextLevel,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = stringResource(R.string.atelier),
                onClick = onAtelier,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            TextButton(
                onClick = onMenu,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = stringResource(R.string.menu),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
            }

            Text(
                text = stringResource(R.string.menu_disclaimer),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
