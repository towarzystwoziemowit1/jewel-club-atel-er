package com.Fawwose5.Hovwep.data.repository

import com.Fawwose5.Hovwep.core.config.GameConfig
import com.Fawwose5.Hovwep.data.local.AppPreferences
import com.Fawwose5.Hovwep.domain.model.ProgressState
import com.Fawwose5.Hovwep.domain.model.RoundOutcome
import com.Fawwose5.Hovwep.domain.model.RoundSummary
import com.Fawwose5.Hovwep.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProgressRepositoryImpl(private val preferences: AppPreferences) : ProgressRepository {

    private val state = MutableStateFlow(
        ProgressState(
            bestCraft = preferences.bestCraft(),
            highestLevel = preferences.highestLevel(),
            stars = preferences.stars(),
            renovationPoints = preferences.renovationPoints(),
            roomStages = preferences.roomStages()
        )
    )

    override val progress: StateFlow<ProgressState> = state.asStateFlow()

    override fun recordRound(summary: RoundSummary) {
        val current = state.value
        val bestCraft = maxOf(current.bestCraft, summary.craft)
        val stars = current.stars.toMutableList()
        while (stars.size < GameConfig.LEVEL_COUNT) {
            stars.add(0)
        }
        val slot = summary.level - 1
        if (slot in stars.indices && summary.stars > stars[slot]) {
            stars[slot] = summary.stars
        }
        val unlocked = if (summary.outcome == RoundOutcome.WIN) {
            maxOf(current.highestLevel, (summary.level + 1).coerceAtMost(GameConfig.LEVEL_COUNT))
        } else {
            current.highestLevel
        }
        val points = current.renovationPoints + summary.renovationEarned

        preferences.saveBestCraft(bestCraft)
        preferences.saveStars(stars)
        preferences.saveHighestLevel(unlocked)
        preferences.saveRenovationPoints(points)

        state.value = current.copy(
            bestCraft = bestCraft,
            highestLevel = unlocked,
            stars = stars,
            renovationPoints = points
        )
    }

    override fun applyRenovation(roomIndex: Int, cost: Int) {
        val current = state.value
        if (cost <= 0 || current.renovationPoints < cost) {
            return
        }
        val stages = current.roomStages.toMutableList()
        while (stages.size < GameConfig.ROOM_COUNT) {
            stages.add(0)
        }
        if (roomIndex !in stages.indices || stages[roomIndex] >= GameConfig.ROOM_STAGES) {
            return
        }
        stages[roomIndex] = stages[roomIndex] + 1
        val points = current.renovationPoints - cost

        preferences.saveRoomStages(stages)
        preferences.saveRenovationPoints(points)

        state.value = current.copy(roomStages = stages, renovationPoints = points)
    }
}
