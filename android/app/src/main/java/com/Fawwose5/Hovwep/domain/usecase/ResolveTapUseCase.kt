package com.Fawwose5.Hovwep.domain.usecase

import com.Fawwose5.Hovwep.core.config.GameConfig
import com.Fawwose5.Hovwep.domain.model.Bench
import com.Fawwose5.Hovwep.domain.model.BenchCell
import com.Fawwose5.Hovwep.domain.model.Cut
import com.Fawwose5.Hovwep.domain.model.TapOutcome

class ResolveTapUseCase(private val revealSeals: RevealSealsUseCase) {

    operator fun invoke(
        bench: Bench,
        index: Int,
        chain: Int,
        chainCut: Cut?,
        chainThreshold: Int
    ): TapOutcome {
        val target = bench.cells.getOrNull(index) ?: return TapOutcome.Blocked(bench)

        val aged = bench.cells.map { cell ->
            if (cell.crackedFor > 0) cell.copy(crackedFor = cell.crackedFor - 1) else cell
        }.toMutableList()

        if (!target.isTappable) return TapOutcome.Blocked(bench.copy(cells = aged))

        val trayIndex = bench.commissions.indexOfFirst { !it.isComplete && it.stone == target.stone }
        if (trayIndex < 0) {
            aged[index] = aged[index].copy(crackedFor = GameConfig.CRACK_MOVES)
            return TapOutcome.Flaw(
                bench = bench.copy(cells = aged, moves = bench.moves - 1),
                index = index
            )
        }

        val revealed = revealSeals(aged, index)

        val cols = GameConfig.BOARD_COLS
        val col = index % cols
        var row = index / cols
        while (row > 0) {
            aged[row * cols + col] = aged[(row - 1) * cols + col]
            row--
        }
        val queue = bench.queue.toMutableList()
        val incoming = if (queue.isNotEmpty()) queue.removeAt(0) else target.stone
        aged[col] = BenchCell(id = bench.nextId, stone = incoming)

        val nextChain = if (chainCut == target.stone.cut) chain + 1 else 1
        val multiplier = when {
            nextChain >= GameConfig.CHAIN_X3 -> 3
            nextChain >= chainThreshold -> 2
            else -> 1
        }
        val base = if (target.isRare) GameConfig.RARE_POINTS else GameConfig.BASE_POINTS
        val gained = base * multiplier

        val commissions = bench.commissions.mapIndexed { position, commission ->
            if (position == trayIndex) commission.copy(filled = commission.filled + 1) else commission
        }
        val trayJustDone = commissions[trayIndex].isComplete && !bench.commissions[trayIndex].isComplete
        val loupes = if (trayJustDone) {
            (bench.loupes + 1).coerceAtMost(GameConfig.LOUPE_MAX)
        } else {
            bench.loupes
        }

        return TapOutcome.Placed(
            bench = bench.copy(
                cells = aged,
                queue = queue,
                commissions = commissions,
                moves = bench.moves - 1,
                loupes = loupes,
                nextId = bench.nextId + 1
            ),
            trayIndex = trayIndex,
            gained = gained,
            chain = nextChain,
            multiplier = multiplier,
            revealed = revealed,
            cut = target.stone.cut
        )
    }
}
