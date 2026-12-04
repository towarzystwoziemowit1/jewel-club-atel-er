package com.Fawwose5.Hovwep.domain.usecase

import com.Fawwose5.Hovwep.core.config.GameConfig
import com.Fawwose5.Hovwep.domain.model.Bench
import com.Fawwose5.Hovwep.domain.model.BenchCell
import com.Fawwose5.Hovwep.domain.model.Commission
import com.Fawwose5.Hovwep.domain.model.LevelConfig
import com.Fawwose5.Hovwep.domain.model.RoomBonuses
import com.Fawwose5.Hovwep.domain.model.Stone
import com.Fawwose5.Hovwep.domain.model.StonePalette
import kotlin.random.Random

class GenerateBenchUseCase {

    operator fun invoke(config: LevelConfig, attempt: Int, bonuses: RoomBonuses): Bench {
        val seed = config.level * 7919 xor (attempt * 104729)
        val random = Random(seed)
        val demand = (config.demandPerTray - bonuses.demandReduction).coerceAtLeast(2)
        val commissions = config.demands.map { Commission(stone = it, demand = demand) }
        val total = GameConfig.BOARD_COLS * GameConfig.BOARD_ROWS

        val stones = ArrayList<Stone>(total)
        commissions.forEach { commission ->
            repeat(demand + 1) { stones.add(commission.stone) }
        }
        while (stones.size < total) {
            stones.add(StonePalette[random.nextInt(StonePalette.size)])
        }
        while (stones.size > total) {
            stones.removeAt(stones.size - 1)
        }
        stones.shuffle(random)

        val sealTargets = pickSeals(config.sealCount, total, random)
        val cells = stones.mapIndexed { index, stone ->
            BenchCell(
                id = index,
                stone = stone,
                isSealed = sealTargets.contains(index),
                isRare = sealTargets.contains(index) && random.nextInt(100) < 30
            )
        }

        val queue = ArrayList<Stone>(GameConfig.QUEUE_SIZE)
        repeat(GameConfig.QUEUE_SIZE) { slot ->
            val pick = if (slot % 2 == 0) {
                commissions[random.nextInt(commissions.size)].stone
            } else {
                StonePalette[random.nextInt(StonePalette.size)]
            }
            queue.add(pick)
        }

        return Bench(
            cells = cells,
            queue = queue,
            commissions = commissions,
            moves = config.moveBudget + bonuses.extraMoves,
            loupes = (1 + bonuses.extraLoupes).coerceAtMost(GameConfig.LOUPE_MAX),
            seed = seed,
            nextId = total
        )
    }

    private fun pickSeals(count: Int, total: Int, random: Random): Set<Int> {
        if (count <= 0) return emptySet()
        val picked = LinkedHashSet<Int>()
        var guard = 0
        while (picked.size < count && guard < 200) {
            guard++
            val candidate = GameConfig.BOARD_COLS + random.nextInt(total - GameConfig.BOARD_COLS)
            if (hasFreeNeighbour(candidate, picked)) {
                picked.add(candidate)
            }
        }
        return picked
    }

    private fun hasFreeNeighbour(index: Int, taken: Set<Int>): Boolean {
        val cols = GameConfig.BOARD_COLS
        val rows = GameConfig.BOARD_ROWS
        val row = index / cols
        val col = index % cols
        val neighbours = ArrayList<Int>(4)
        if (row > 0) neighbours.add(index - cols)
        if (row < rows - 1) neighbours.add(index + cols)
        if (col > 0) neighbours.add(index - 1)
        if (col < cols - 1) neighbours.add(index + 1)
        return neighbours.any { !taken.contains(it) }
    }
}
