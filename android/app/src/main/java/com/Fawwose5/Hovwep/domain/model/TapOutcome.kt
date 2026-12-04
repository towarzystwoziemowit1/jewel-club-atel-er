package com.Fawwose5.Hovwep.domain.model

sealed interface TapOutcome {

    data class Blocked(val bench: Bench) : TapOutcome

    data class Placed(
        val bench: Bench,
        val trayIndex: Int,
        val gained: Int,
        val chain: Int,
        val multiplier: Int,
        val revealed: List<Int>,
        val cut: Cut
    ) : TapOutcome

    data class Flaw(
        val bench: Bench,
        val index: Int
    ) : TapOutcome
}
