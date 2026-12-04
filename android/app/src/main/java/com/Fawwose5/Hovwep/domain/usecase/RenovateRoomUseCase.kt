package com.Fawwose5.Hovwep.domain.usecase

import com.Fawwose5.Hovwep.domain.model.ProgressState
import com.Fawwose5.Hovwep.domain.model.Room
import com.Fawwose5.Hovwep.domain.model.RoomBonuses
import com.Fawwose5.Hovwep.domain.model.RoomId

class RenovateRoomUseCase {

    fun canRenovate(state: ProgressState, room: Room, index: Int): Boolean {
        val stage = state.stageFor(index)
        if (stage >= room.stageCosts.size) return false
        return state.renovationPoints >= room.stageCosts[stage]
    }

    fun costOf(state: ProgressState, room: Room, index: Int): Int {
        val stage = state.stageFor(index)
        return room.stageCosts.getOrElse(stage) { 0 }
    }

    fun bonusesOf(state: ProgressState, rooms: List<Room>): RoomBonuses {
        var bonuses = RoomBonuses()
        rooms.forEachIndexed { index, room ->
            if (state.stageFor(index) < room.stageCosts.size) return@forEachIndexed
            bonuses = when (room.id) {
                RoomId.VELVET_SALON -> bonuses.copy(extraMoves = bonuses.extraMoves + 3)
                RoomId.GILDED_VAULT -> bonuses.copy(extraLoupes = bonuses.extraLoupes + 1)
                RoomId.MOSAIC_HALL -> bonuses.copy(demandReduction = bonuses.demandReduction + 1)
                RoomId.MOONSTONE_LOUNGE -> bonuses.copy(chainThreshold = 2)
            }
        }
        return bonuses
    }
}
