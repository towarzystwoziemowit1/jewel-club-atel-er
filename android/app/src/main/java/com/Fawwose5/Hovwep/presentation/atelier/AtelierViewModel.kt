package com.Fawwose5.Hovwep.presentation.atelier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Fawwose5.Hovwep.core.config.GameConfig
import com.Fawwose5.Hovwep.data.sample.SampleData
import com.Fawwose5.Hovwep.domain.model.RoomId
import com.Fawwose5.Hovwep.domain.repository.ProgressRepository
import com.Fawwose5.Hovwep.domain.usecase.RenovateRoomUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class RoomCard(
    val index: Int,
    val id: RoomId,
    val motifIndex: Int,
    val stage: Int,
    val totalStages: Int,
    val nextCost: Int,
    val affordable: Boolean,
    val complete: Boolean
)

data class AtelierUiState(
    val points: Int = 0,
    val rooms: List<RoomCard> = emptyList(),
    val anythingAffordable: Boolean = false
)

class AtelierViewModel(
    private val progressRepository: ProgressRepository,
    private val renovateRoom: RenovateRoomUseCase
) : ViewModel() {

    val state: StateFlow<AtelierUiState> = progressRepository.progress
        .map { progress ->
            val cards = SampleData.clubRooms.mapIndexed { index, room ->
                val stage = progress.stageFor(index)
                RoomCard(
                    index = index,
                    id = room.id,
                    motifIndex = room.motifIndex,
                    stage = stage,
                    totalStages = GameConfig.ROOM_STAGES,
                    nextCost = renovateRoom.costOf(progress, room, index),
                    affordable = renovateRoom.canRenovate(progress, room, index),
                    complete = stage >= GameConfig.ROOM_STAGES
                )
            }
            AtelierUiState(
                points = progress.renovationPoints,
                rooms = cards,
                anythingAffordable = cards.any { it.affordable }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = AtelierUiState()
        )

    fun renovate(index: Int) {
        val progress = progressRepository.progress.value
        val room = SampleData.clubRooms.getOrNull(index) ?: return
        if (!renovateRoom.canRenovate(progress, room, index)) return
        progressRepository.applyRenovation(index, renovateRoom.costOf(progress, room, index))
    }
}
