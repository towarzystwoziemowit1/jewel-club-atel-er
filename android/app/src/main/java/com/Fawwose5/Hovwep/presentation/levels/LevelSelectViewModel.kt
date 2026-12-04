package com.Fawwose5.Hovwep.presentation.levels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Fawwose5.Hovwep.core.config.GameConfig
import com.Fawwose5.Hovwep.data.sample.SampleData
import com.Fawwose5.Hovwep.domain.model.Stone
import com.Fawwose5.Hovwep.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class LevelPlate(
    val level: Int,
    val unlocked: Boolean,
    val stars: Int,
    val demands: List<Stone>
)

data class LevelSelectUiState(
    val plates: List<LevelPlate> = emptyList()
)

class LevelSelectViewModel(progressRepository: ProgressRepository) : ViewModel() {

    val state: StateFlow<LevelSelectUiState> = progressRepository.progress
        .map { progress ->
            LevelSelectUiState(
                plates = (1..GameConfig.LEVEL_COUNT).map { level ->
                    LevelPlate(
                        level = level,
                        unlocked = level <= progress.highestLevel,
                        stars = progress.starsFor(level),
                        demands = SampleData.levelOf(level).demands
                    )
                }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = LevelSelectUiState()
        )
}
