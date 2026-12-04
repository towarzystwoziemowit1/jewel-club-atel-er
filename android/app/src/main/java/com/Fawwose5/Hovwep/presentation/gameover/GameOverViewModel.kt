package com.Fawwose5.Hovwep.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Fawwose5.Hovwep.core.config.GameConfig
import com.Fawwose5.Hovwep.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class GameOverUiState(
    val bestCraft: Int = 0,
    val renovationPoints: Int = 0,
    val highestLevel: Int = 1,
    val levelCount: Int = GameConfig.LEVEL_COUNT
)

class GameOverViewModel(progressRepository: ProgressRepository) : ViewModel() {

    val state: StateFlow<GameOverUiState> = progressRepository.progress
        .map { progress ->
            GameOverUiState(
                bestCraft = progress.bestCraft,
                renovationPoints = progress.renovationPoints,
                highestLevel = progress.highestLevel
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = GameOverUiState()
        )
}
