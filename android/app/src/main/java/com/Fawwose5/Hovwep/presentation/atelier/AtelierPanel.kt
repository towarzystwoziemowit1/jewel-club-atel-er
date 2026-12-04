package com.Fawwose5.Hovwep.presentation.atelier

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Fawwose5.Hovwep.R
import com.Fawwose5.Hovwep.core.di.AppViewModelFactory
import com.Fawwose5.Hovwep.core.theme.BgDeep
import com.Fawwose5.Hovwep.core.theme.BgRaised
import com.Fawwose5.Hovwep.core.theme.BgSurface
import com.Fawwose5.Hovwep.core.theme.BgVelvet
import com.Fawwose5.Hovwep.core.theme.GoldHighlight
import com.Fawwose5.Hovwep.core.theme.GoldPrimary
import com.Fawwose5.Hovwep.core.theme.TextMuted
import com.Fawwose5.Hovwep.core.theme.TextSecondary
import com.Fawwose5.Hovwep.core.ui.ScreenScaffold
import com.Fawwose5.Hovwep.core.ui.SecondaryButton
import com.Fawwose5.Hovwep.core.ui.StageBar
import com.Fawwose5.Hovwep.core.ui.motifArt
import com.Fawwose5.Hovwep.domain.model.RoomId

@Composable
fun AtelierRoute(onBack: () -> Unit) {
    val atelierViewModel: AtelierViewModel = viewModel(factory = AppViewModelFactory)
    val state by atelierViewModel.state.collectAsStateWithLifecycle()

    AtelierScreen(
        state = state,
        onRenovate = atelierViewModel::renovate,
        onBack = onBack
    )
}

@Composable
private fun AtelierScreen(
    state: AtelierUiState,
    onRenovate: (Int) -> Unit,
    onBack: () -> Unit
) {
    ScreenScaffold(
        overlay = Brush.verticalGradient(
            listOf(
                BgDeep.copy(alpha = 0.90f),
                BgVelvet.copy(alpha = 0.88f),
                BgDeep.copy(alpha = 0.96f)
            )
        ),
        title = stringResource(R.string.atelier),
        backLabel = stringResource(R.string.back),
        onBack = onBack
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = BgRaised.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.icon_home),
                        contentDescription = stringResource(R.string.cd_craft_mark),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = state.points.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 15.sp,
                        color = GoldHighlight,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
            Text(
                text = stringResource(R.string.stat_renovation),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = TextSecondary
            )
        }

        if (!state.anythingAffordable && state.points == 0) {
            Text(
                text = stringResource(R.string.atelier_empty),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            state.rooms.forEach { room ->
                RoomCardView(
                    room = room,
                    onRenovate = onRenovate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RoomCardView(
    room: RoomCard,
    onRenovate: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val motifAlpha by animateFloatAsState(
        targetValue = if (room.stage > 0) 0.55f + room.stage * 0.15f else 0.45f,
        animationSpec = tween(420),
        label = "motifAlpha"
    )
    val stateLabel = stringResource(R.string.stage_state, room.stage, room.totalStages)
    Surface(
        modifier = modifier.semantics { stateDescription = stateLabel },
        shape = RoundedCornerShape(18.dp),
        color = BgSurface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.34f)),
        tonalElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(motifArt(room.motifIndex)),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(46.dp)
                    .alpha(motifAlpha)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = roomName(room.id),
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldHighlight
                )
                Text(
                    text = roomBonus(room.id),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
                StageBar(
                    stage = room.stage,
                    total = room.totalStages,
                    modifier = Modifier.padding(top = 8.dp)
                )
                if (!room.complete) {
                    Text(
                        text = stringResource(R.string.cost_label, room.nextCost),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
            Box(
                modifier = Modifier.width(112.dp),
                contentAlignment = Alignment.Center
            ) {
                if (room.complete) {
                    Text(
                        text = stringResource(R.string.room_done),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary,
                        textAlign = TextAlign.Center
                    )
                } else {
                    SecondaryButton(
                        text = stringResource(R.string.renovate),
                        onClick = { onRenovate(room.index) },
                        enabled = room.affordable,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun roomName(id: RoomId): String = when (id) {
    RoomId.VELVET_SALON -> stringResource(R.string.room_velvet)
    RoomId.GILDED_VAULT -> stringResource(R.string.room_vault)
    RoomId.MOSAIC_HALL -> stringResource(R.string.room_mosaic)
    RoomId.MOONSTONE_LOUNGE -> stringResource(R.string.room_lounge)
}

@Composable
private fun roomBonus(id: RoomId): String = when (id) {
    RoomId.VELVET_SALON -> stringResource(R.string.bonus_velvet)
    RoomId.GILDED_VAULT -> stringResource(R.string.bonus_vault)
    RoomId.MOSAIC_HALL -> stringResource(R.string.bonus_mosaic)
    RoomId.MOONSTONE_LOUNGE -> stringResource(R.string.bonus_lounge)
}
