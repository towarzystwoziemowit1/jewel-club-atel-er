package com.Fawwose5.Hovwep.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.Fawwose5.Hovwep.R
import com.Fawwose5.Hovwep.core.theme.GemEmerald
import com.Fawwose5.Hovwep.core.theme.GemRuby
import com.Fawwose5.Hovwep.core.theme.GemSapphire
import com.Fawwose5.Hovwep.core.theme.GemTopaz
import com.Fawwose5.Hovwep.domain.model.Cut
import com.Fawwose5.Hovwep.domain.model.StoneColor

fun stoneArt(color: StoneColor): Int = when (color) {
    StoneColor.RUBY -> R.drawable.sprite_1
    StoneColor.EMERALD -> R.drawable.sprite_2
    StoneColor.SAPPHIRE -> R.drawable.sprite_3
    StoneColor.TOPAZ -> R.drawable.sprite_4
}

fun motifArt(index: Int): Int = when (index) {
    0 -> R.drawable.sprite_1
    1 -> R.drawable.sprite_2
    2 -> R.drawable.sprite_3
    else -> R.drawable.sprite_4
}

fun stoneAccent(color: StoneColor): Color = when (color) {
    StoneColor.RUBY -> GemRuby
    StoneColor.EMERALD -> GemEmerald
    StoneColor.SAPPHIRE -> GemSapphire
    StoneColor.TOPAZ -> GemTopaz
}

fun cutBadge(cut: Cut): Int = when (cut) {
    Cut.ROUND -> R.drawable.ic_cut_round
    Cut.PEAR -> R.drawable.ic_cut_pear
    Cut.STEP -> R.drawable.ic_cut_step
}

@Composable
fun stoneName(color: StoneColor): String = when (color) {
    StoneColor.RUBY -> stringResource(R.string.stone_ruby)
    StoneColor.EMERALD -> stringResource(R.string.stone_emerald)
    StoneColor.SAPPHIRE -> stringResource(R.string.stone_sapphire)
    StoneColor.TOPAZ -> stringResource(R.string.stone_topaz)
}

@Composable
fun cutName(cut: Cut): String = when (cut) {
    Cut.ROUND -> stringResource(R.string.cut_round)
    Cut.PEAR -> stringResource(R.string.cut_pear)
    Cut.STEP -> stringResource(R.string.cut_step)
}
