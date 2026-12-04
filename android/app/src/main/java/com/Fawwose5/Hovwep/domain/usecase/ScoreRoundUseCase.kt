package com.Fawwose5.Hovwep.domain.usecase

import com.Fawwose5.Hovwep.domain.model.Commission
import com.Fawwose5.Hovwep.domain.model.RoundOutcome
import com.Fawwose5.Hovwep.domain.model.RoundSummary

class ScoreRoundUseCase {

    operator fun invoke(
        level: Int,
        outcome: RoundOutcome,
        craft: Int,
        bestChain: Int,
        movesLeft: Int,
        seed: Int,
        slots: List<Commission>
    ): RoundSummary {
        val stars = if (outcome != RoundOutcome.WIN) {
            0
        } else {
            when {
                movesLeft >= 6 -> 3
                movesLeft >= 3 -> 2
                else -> 1
            }
        }
        val renovation = if (outcome == RoundOutcome.WIN) 20 + 10 * stars else 0
        return RoundSummary(
            level = level,
            outcome = outcome,
            craft = craft,
            bestChain = bestChain,
            stars = stars,
            renovationEarned = renovation,
            seed = seed,
            slots = slots
        )
    }
}
