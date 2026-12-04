package com.Fawwose5.Hovwep.data.sample

import com.Fawwose5.Hovwep.core.config.GameConfig
import com.Fawwose5.Hovwep.domain.model.Cut
import com.Fawwose5.Hovwep.domain.model.LevelConfig
import com.Fawwose5.Hovwep.domain.model.Room
import com.Fawwose5.Hovwep.domain.model.RoomId
import com.Fawwose5.Hovwep.domain.model.Stone
import com.Fawwose5.Hovwep.domain.model.StoneColor

object SampleData {

    val clubRooms: List<Room> = listOf(
        Room(id = RoomId.VELVET_SALON, motifIndex = 0, stageCosts = listOf(40, 90, 160)),
        Room(id = RoomId.GILDED_VAULT, motifIndex = 1, stageCosts = listOf(40, 90, 160)),
        Room(id = RoomId.MOSAIC_HALL, motifIndex = 2, stageCosts = listOf(40, 90, 160)),
        Room(id = RoomId.MOONSTONE_LOUNGE, motifIndex = 3, stageCosts = listOf(40, 90, 160))
    )

    private val commissionBook: List<List<Stone>> = listOf(
        listOf(ruby(Cut.ROUND), emerald(Cut.PEAR), sapphire(Cut.STEP)),
        listOf(topaz(Cut.ROUND), ruby(Cut.STEP), emerald(Cut.ROUND)),
        listOf(sapphire(Cut.PEAR), topaz(Cut.STEP), ruby(Cut.PEAR)),
        listOf(emerald(Cut.STEP), sapphire(Cut.ROUND), topaz(Cut.PEAR)),
        listOf(ruby(Cut.ROUND), sapphire(Cut.STEP), topaz(Cut.ROUND)),
        listOf(emerald(Cut.PEAR), ruby(Cut.STEP), sapphire(Cut.PEAR)),
        listOf(topaz(Cut.STEP), emerald(Cut.ROUND), ruby(Cut.PEAR)),
        listOf(sapphire(Cut.ROUND), topaz(Cut.PEAR), emerald(Cut.STEP)),
        listOf(ruby(Cut.STEP), sapphire(Cut.PEAR), topaz(Cut.ROUND)),
        listOf(emerald(Cut.ROUND), ruby(Cut.ROUND), sapphire(Cut.STEP)),
        listOf(topaz(Cut.PEAR), emerald(Cut.STEP), ruby(Cut.ROUND)),
        listOf(sapphire(Cut.STEP), topaz(Cut.ROUND), emerald(Cut.PEAR))
    )

    val levels: List<LevelConfig> = commissionBook.mapIndexed { index, demands ->
        val level = index + 1
        LevelConfig(
            level = level,
            moveBudget = 18 + 2 * ((level - 1) / 3),
            demandPerTray = when {
                level <= 4 -> 3
                level <= 8 -> 4
                else -> 5
            },
            sealCount = (4 + (level - 1) / 3).coerceAtMost(7),
            demands = demands
        )
    }

    fun levelOf(level: Int): LevelConfig = levels.getOrElse(level - 1) { levels.first() }

    val fallbackBench: List<Stone> = buildList {
        val rota = listOf(
            ruby(Cut.ROUND), emerald(Cut.PEAR), sapphire(Cut.STEP), topaz(Cut.ROUND),
            ruby(Cut.PEAR), emerald(Cut.STEP), sapphire(Cut.ROUND), topaz(Cut.PEAR),
            ruby(Cut.STEP), emerald(Cut.ROUND), sapphire(Cut.PEAR), topaz(Cut.STEP)
        )
        repeat(GameConfig.BOARD_COLS * GameConfig.BOARD_ROWS) { add(rota[it % rota.size]) }
    }

    private fun ruby(cut: Cut) = Stone(StoneColor.RUBY, cut)

    private fun emerald(cut: Cut) = Stone(StoneColor.EMERALD, cut)

    private fun sapphire(cut: Cut) = Stone(StoneColor.SAPPHIRE, cut)

    private fun topaz(cut: Cut) = Stone(StoneColor.TOPAZ, cut)
}
