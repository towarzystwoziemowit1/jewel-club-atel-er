package com.Fawwose5.Hovwep.domain.model

enum class RoomId { VELVET_SALON, GILDED_VAULT, MOSAIC_HALL, MOONSTONE_LOUNGE }

data class Room(
    val id: RoomId,
    val motifIndex: Int,
    val stageCosts: List<Int>
)

data class RoomProgress(
    val room: Room,
    val stage: Int
) {
    val isComplete: Boolean get() = stage >= room.stageCosts.size
    val nextCost: Int get() = room.stageCosts.getOrElse(stage) { 0 }
}

data class RoomBonuses(
    val extraMoves: Int = 0,
    val extraLoupes: Int = 0,
    val demandReduction: Int = 0,
    val chainThreshold: Int = 3
)
