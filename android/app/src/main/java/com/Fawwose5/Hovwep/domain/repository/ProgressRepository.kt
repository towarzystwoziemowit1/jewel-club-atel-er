package com.Fawwose5.Hovwep.domain.repository

import com.Fawwose5.Hovwep.domain.model.ProgressState
import com.Fawwose5.Hovwep.domain.model.RoundSummary
import kotlinx.coroutines.flow.StateFlow

interface ProgressRepository {

    val progress: StateFlow<ProgressState>

    fun recordRound(summary: RoundSummary)

    fun applyRenovation(roomIndex: Int, cost: Int)
}
