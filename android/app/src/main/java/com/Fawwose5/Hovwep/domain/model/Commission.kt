package com.Fawwose5.Hovwep.domain.model

data class Commission(
    val stone: Stone,
    val demand: Int,
    val filled: Int = 0
) {
    val isComplete: Boolean get() = filled >= demand
}
