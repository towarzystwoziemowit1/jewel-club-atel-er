package com.Fawwose5.Hovwep.domain.model

data class LevelConfig(
    val level: Int,
    val moveBudget: Int,
    val demandPerTray: Int,
    val sealCount: Int,
    val demands: List<Stone>
)
