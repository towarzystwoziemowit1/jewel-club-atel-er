package com.Fawwose5.Hovwep.presentation.menu

import com.Fawwose5.Hovwep.domain.model.GameSettings

enum class MenuDialog { NONE, RULES, SETTINGS }

data class MenuUiState(
    val bestCraft: Int = 0,
    val highestLevel: Int = 1,
    val completedRooms: Int = 0,
    val totalRooms: Int = 4,
    val settings: GameSettings = GameSettings(),
    val dialog: MenuDialog = MenuDialog.NONE
)
