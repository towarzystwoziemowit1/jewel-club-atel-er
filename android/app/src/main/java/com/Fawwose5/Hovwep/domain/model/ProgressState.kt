package com.Fawwose5.Hovwep.domain.model

data class ProgressState(
    val bestCraft: Int = 0,
    val highestLevel: Int = 1,
    val stars: List<Int> = emptyList(),
    val renovationPoints: Int = 0,
    val roomStages: List<Int> = emptyList()
) {
    fun starsFor(level: Int): Int = stars.getOrElse(level - 1) { 0 }

    fun stageFor(index: Int): Int = roomStages.getOrElse(index) { 0 }

    val completedRooms: Int get() = roomStages.count { it >= 3 }
}
