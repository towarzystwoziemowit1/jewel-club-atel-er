package com.Fawwose5.Hovwep.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Fawwose5.Hovwep.core.config.GameConfig
import com.Fawwose5.Hovwep.core.di.AppViewModelFactory
import com.Fawwose5.Hovwep.core.navigation.Screen
import com.Fawwose5.Hovwep.core.theme.BgDeep
import com.Fawwose5.Hovwep.presentation.atelier.AtelierRoute
import com.Fawwose5.Hovwep.presentation.game.GameRoute
import com.Fawwose5.Hovwep.presentation.gameover.GameOverRoute
import com.Fawwose5.Hovwep.presentation.levels.LevelSelectRoute
import com.Fawwose5.Hovwep.presentation.menu.MenuRoute
import com.Fawwose5.Hovwep.presentation.splash.SplashRoute

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val backEnabled by appViewModel.backEnabled.collectAsStateWithLifecycle()
    val settings by appViewModel.settings.collectAsStateWithLifecycle()

    val duration = if (settings.reducedMotion) {
        GameConfig.REDUCED_TRANSITION_MS
    } else {
        GameConfig.TRANSITION_MS
    }

    BackHandler(enabled = backEnabled) { appViewModel.back() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                val enter = if (settings.reducedMotion) {
                    fadeIn(tween(duration))
                } else {
                    fadeIn(tween(duration)) + slideInVertically { it / 14 } + scaleIn(initialScale = 0.97f)
                }
                enter togetherWith fadeOut(tween(duration - 40))
            },
            label = "screenHost"
        ) { current ->
            when (current) {
                Screen.Splash -> SplashRoute(onFinished = { appViewModel.home() })

                Screen.Menu -> MenuRoute(
                    onPlay = { level -> appViewModel.navigate(Screen.Game(level)) },
                    onLevels = { appViewModel.navigate(Screen.Levels) },
                    onAtelier = { appViewModel.navigate(Screen.Atelier) }
                )

                is Screen.Game -> GameRoute(
                    level = current.level,
                    onGameOver = { summary -> appViewModel.replace(Screen.GameOver(summary)) },
                    onMenu = { appViewModel.home() }
                )

                is Screen.GameOver -> GameOverRoute(
                    summary = current.summary,
                    onPlayAgain = { appViewModel.replace(Screen.Game(current.summary.level)) },
                    onNextLevel = { appViewModel.replace(Screen.Game(current.summary.level + 1)) },
                    onAtelier = { appViewModel.navigate(Screen.Atelier) },
                    onMenu = { appViewModel.home() }
                )

                Screen.Levels -> LevelSelectRoute(
                    onPick = { level -> appViewModel.navigate(Screen.Game(level)) },
                    onBack = { appViewModel.back() }
                )

                Screen.Atelier -> AtelierRoute(onBack = { appViewModel.back() })
            }
        }
    }
}
