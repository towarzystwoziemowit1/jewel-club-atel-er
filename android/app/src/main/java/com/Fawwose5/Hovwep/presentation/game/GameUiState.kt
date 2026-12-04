package com.Fawwose5.Hovwep.presentation.game

import com.Fawwose5.Hovwep.core.config.GameConfig
import com.Fawwose5.Hovwep.domain.model.BenchCell
import com.Fawwose5.Hovwep.domain.model.Commission
import com.Fawwose5.Hovwep.domain.model.GameSettings

data class GameUiState(
    val loading: Boolean = true,
    val level: Int = 1,
    val cells: List<BenchCell> = emptyList(),
    val commissions: List<Commission> = emptyList(),
    val moves: Int = 0,
    val flaws: Int = 0,
    val craft: Int = 0,
    val chain: Int = 1,
    val chainMultiplier: Int = 1,
    val bestChain: Int = 1,
    val loupes: Int = 0,
    val loupeActive: Boolean = false,
    val hintCell: Int = -1,
    val hintUsed: Boolean = false,
    val flawCell: Int = -1,
    val paused: Boolean = false,
    val pauseDialog: Boolean = false,
    val settings: GameSettings = GameSettings()
) {
    val flawLimit: Int get() = GameConfig.FLAW_LIMIT

    val columns: Int get() = GameConfig.BOARD_COLS

    val rows: Int get() = GameConfig.BOARD_ROWS
}
