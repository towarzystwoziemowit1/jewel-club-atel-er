package com.Fawwose5.Hovwep.core.navigation

import com.Fawwose5.Hovwep.domain.model.RoundSummary

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data class Game(val level: Int) : Screen

    data class GameOver(val summary: RoundSummary) : Screen

    data object Levels : Screen

    data object Atelier : Screen
}
