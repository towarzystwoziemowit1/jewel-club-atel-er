package com.Fawwose5.Hovwep.presentation.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Fawwose5.Hovwep.R
import com.Fawwose5.Hovwep.core.config.GameConfig
import com.Fawwose5.Hovwep.core.di.AppViewModelFactory
import com.Fawwose5.Hovwep.core.theme.BgDeep
import com.Fawwose5.Hovwep.core.theme.BgSurface
import com.Fawwose5.Hovwep.core.theme.BgVelvet
import com.Fawwose5.Hovwep.core.theme.GemRuby
import com.Fawwose5.Hovwep.core.theme.GoldHighlight
import com.Fawwose5.Hovwep.core.theme.GoldPrimary
import com.Fawwose5.Hovwep.core.theme.OutlineSoft
import com.Fawwose5.Hovwep.core.theme.TextSecondary
import com.Fawwose5.Hovwep.core.ui.BrassFrame
import com.Fawwose5.Hovwep.core.ui.CommissionTray
import com.Fawwose5.Hovwep.core.ui.GemCell
import com.Fawwose5.Hovwep.core.ui.MosaicPlaque
import com.Fawwose5.Hovwep.core.ui.SecondaryButton
import com.Fawwose5.Hovwep.domain.model.RoundSummary
import com.Fawwose5.Hovwep.presentation.dialog.PauseDialog

@Composable
fun GameRoute(
    level: Int,
    onGameOver: (RoundSummary) -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = AppViewModelFactory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(level) { gameViewModel.start(level) }

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { summary -> onGameOver(summary) }
    }

    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    GameScreen(
        state = state,
        onTap = gameViewModel::tap,
        onLoupe = gameViewModel::useLoupe,
        onHint = gameViewModel::useHint,
        onPause = gameViewModel::openPause,
        onResume = gameViewModel::resume,
        onMenu = onMenu
    )
}

@Composable
private fun GameScreen(
    state: GameUiState,
    onTap: (Int) -> Unit,
    onLoupe: () -> Unit,
    onHint: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    val shake by animateFloatAsState(
        targetValue = if (state.flawCell >= 0) 6f else 0f,
        animationSpec = tween(90),
        label = "flawShake"
    )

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
                    Brush.verticalGradient(
                        listOf(
                            BgDeep.copy(alpha = 0.88f),
                            BgVelvet.copy(alpha = 0.82f),
                            BgDeep.copy(alpha = 0.94f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(state = state, onPause = onPause)

            MosaicPlaque(
                slots = state.commissions,
                slotSize = 44.dp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (state.loading || state.cells.isEmpty()) {
                    Text(
                        text = stringResource(R.string.preparing),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    BenchBoard(state = state, shake = shake, onTap = onTap)
                }
            }

            ControlsPanel(state = state, onLoupe = onLoupe, onHint = onHint)
        }

        if (state.pauseDialog) {
            PauseDialog(onResume = onResume, onMenu = onMenu)
        }
    }
}

@Composable
private fun GameHeader(state: GameUiState, onPause: () -> Unit) {
    val movesState = stringResource(R.string.moves_state, state.moves)
    val flawsState = stringResource(R.string.flaws_state, state.flaws, state.flawLimit)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = BgDeep.copy(alpha = 0.55f)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onPause, modifier = Modifier.size(48.dp)) {
                    Image(
                        painter = painterResource(R.drawable.icon_pause),
                        contentDescription = stringResource(R.string.cd_pause),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.level_label, state.level),
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .width(28.dp)
                            .height(2.dp)
                            .background(GoldPrimary, RoundedCornerShape(1.dp))
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = state.moves.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = GoldHighlight,
                        modifier = Modifier.semantics {
                            liveRegion = LiveRegionMode.Polite
                            stateDescription = movesState
                        }
                    )
                    Row(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .semantics { stateDescription = flawsState }
                    ) {
                        repeat(state.flawLimit) { index ->
                            Box(
                                modifier = Modifier
                                    .padding(start = if (index == 0) 0.dp else 5.dp)
                                    .size(8.dp)
                                    .background(
                                        if (index < state.flaws) GemRuby else OutlineSoft,
                                        CircleShape
                                    )
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(GoldPrimary.copy(alpha = 0.22f))
            )
        }
    }
}

@Composable
private fun BenchBoard(
    state: GameUiState,
    shake: Float,
    onTap: (Int) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        val frame = 8.dp
        val widthCap = minOf(maxWidth, 380.dp)
        val tileByWidth = (widthCap - frame * 2) / state.columns
        val tileByHeight = (maxHeight - frame * 2) / state.rows
        val tile = minOf(tileByWidth, tileByHeight)
        val boardWidth = tile * state.columns + frame * 2

        BrassFrame(
            modifier = Modifier.width(boardWidth),
            radius = 16,
            fill = BgVelvet
        ) {
            Column(modifier = Modifier.padding(frame)) {
                repeat(state.rows) { row ->
                    Row {
                        repeat(state.columns) { column ->
                            val index = row * state.columns + column
                            val cell = state.cells.getOrNull(index)
                            if (cell != null) {
                                val wanted = state.commissions.any {
                                    !it.isComplete && it.stone == cell.stone
                                }
                                val rimmed = index == state.hintCell ||
                                    (wanted && cell.isTappable &&
                                        (state.settings.highlightMatches || state.loupeActive))
                                GemCell(
                                    cell = cell,
                                    tile = tile,
                                    rimmed = rimmed,
                                    ghost = state.loupeActive,
                                    showCutLabel = state.settings.cutLabels,
                                    animate = !state.settings.reducedMotion,
                                    shake = if (index == state.flawCell) shake else 0f,
                                    onTap = { onTap(index) }
                                )
                            } else {
                                Box(modifier = Modifier.size(tile))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlsPanel(
    state: GameUiState,
    onLoupe: () -> Unit,
    onHint: () -> Unit
) {
    val chainFill by animateFloatAsState(
        targetValue = (state.chain.toFloat() / GameConfig.CHAIN_X3).coerceIn(0.06f, 1f),
        animationSpec = tween(220),
        label = "chainFill"
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = BgSurface.copy(alpha = 0.97f),
        tonalElevation = 12.dp,
        shadowElevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.commissions.forEach { commission ->
                    CommissionTray(
                        commission = commission,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(OutlineSoft, RoundedCornerShape(3.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(chainFill)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(listOf(GoldPrimary, GoldHighlight)),
                            RoundedCornerShape(3.dp)
                        )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.game_hint),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = TextSecondary
                )
                if (state.chainMultiplier > 1) {
                    Text(
                        text = stringResource(R.string.chain_label, state.chainMultiplier),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldHighlight
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.loupe, state.loupes),
                    onClick = onLoupe,
                    enabled = state.loupes > 0 && !state.loupeActive,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.hint),
                    onClick = onHint,
                    enabled = !state.hintUsed,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
