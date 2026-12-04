package com.Fawwose5.Hovwep.domain.model

enum class RoundOutcome { WIN, OUT_OF_MOVES, TOO_MANY_FLAWS }

data class RoundSummary(
    val level: Int,
    val outcome: RoundOutcome,
    val craft: Int,
    val bestChain: Int,
    val stars: Int,
    val renovationEarned: Int,
    val seed: Int,
    val slots: List<Commission>
)
