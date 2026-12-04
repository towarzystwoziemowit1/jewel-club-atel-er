package com.Fawwose5.Hovwep.domain.usecase

import com.Fawwose5.Hovwep.core.config.GameConfig
import com.Fawwose5.Hovwep.domain.model.BenchCell

class RevealSealsUseCase {

    operator fun invoke(cells: MutableList<BenchCell>, index: Int): List<Int> {
        val cols = GameConfig.BOARD_COLS
        val rows = GameConfig.BOARD_ROWS
        val row = index / cols
        val col = index % cols
        val neighbours = ArrayList<Int>(4)
        if (row > 0) neighbours.add(index - cols)
        if (row < rows - 1) neighbours.add(index + cols)
        if (col > 0) neighbours.add(index - 1)
        if (col < cols - 1) neighbours.add(index + 1)

        val revealed = ArrayList<Int>(4)
        neighbours.forEach { position ->
            val cell = cells[position]
            if (cell.isSealed) {
                cells[position] = cell.copy(isSealed = false)
                revealed.add(position)
            }
        }
        return revealed
    }
}
