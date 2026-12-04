package com.Fawwose5.Hovwep.domain.model

enum class Cut { ROUND, PEAR, STEP }

enum class StoneColor { RUBY, EMERALD, SAPPHIRE, TOPAZ }

data class Stone(val color: StoneColor, val cut: Cut)

val StonePalette: List<Stone> = StoneColor.entries.flatMap { color ->
    Cut.entries.map { cut -> Stone(color, cut) }
}
