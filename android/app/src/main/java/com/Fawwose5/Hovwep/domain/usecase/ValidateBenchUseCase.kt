package com.Fawwose5.Hovwep.domain.usecase

import com.Fawwose5.Hovwep.core.config.GameConfig
import com.Fawwose5.Hovwep.domain.model.Bench

class ValidateBenchUseCase {

    operator fun invoke(bench: Bench): Boolean {
        val totalDemand = bench.commissions.sumOf { it.demand }
        if (totalDemand > bench.moves - 4) return false

        val supply = bench.cells.map { it.stone } + bench.queue
        val enough = bench.commissions.all { commission ->
            supply.count { it == commission.stone } >= commission.demand + 2
        }
        if (!enough) return false

        val sealedIndices = bench.cells.withIndex().filter { it.value.isSealed }.map { it.index }.toSet()
        val reachable = sealedIndices.all { index -> hasOpenNeighbour(index, sealedIndices) }
        if (!reachable) return false

        val openMatches = bench.cells.withIndex().count { entry ->
            entry.value.isTappable && bench.commissions.any { it.stone == entry.value.stone }
        }
        return openMatches >= GameConfig.FLAW_LIMIT
    }

    private fun hasOpenNeighbour(index: Int, sealedIndices: Set<Int>): Boolean {
        val cols = GameConfig.BOARD_COLS
        val rows = GameConfig.BOARD_ROWS
        val row = index / cols
        val col = index % cols
        val neighbours = ArrayList<Int>(4)
        if (row > 0) neighbours.add(index - cols)
        if (row < rows - 1) neighbours.add(index + cols)
        if (col > 0) neighbours.add(index - 1)
        if (col < cols - 1) neighbours.add(index + 1)
        return neighbours.any { !sealedIndices.contains(it) }
    }
}
