package com.Fawwose5.Hovwep.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.Fawwose5.Hovwep.presentation.app.AppViewModel
import com.Fawwose5.Hovwep.presentation.atelier.AtelierViewModel
import com.Fawwose5.Hovwep.presentation.game.GameViewModel
import com.Fawwose5.Hovwep.presentation.gameover.GameOverViewModel
import com.Fawwose5.Hovwep.presentation.levels.LevelSelectViewModel
import com.Fawwose5.Hovwep.presentation.menu.MenuViewModel
import com.Fawwose5.Hovwep.presentation.splash.SplashViewModel

object AppViewModelFactory : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) ->
                AppViewModel(ServiceLocator.settings)

            modelClass.isAssignableFrom(SplashViewModel::class.java) ->
                SplashViewModel(ServiceLocator.settings)

            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(ServiceLocator.progress, ServiceLocator.settings)

            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(
                    ServiceLocator.progress,
                    ServiceLocator.settings,
                    ServiceLocator.generateBench,
                    ServiceLocator.validateBench,
                    ServiceLocator.resolveTap,
                    ServiceLocator.scoreRound,
                    ServiceLocator.renovateRoom
                )

            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(ServiceLocator.progress)

            modelClass.isAssignableFrom(LevelSelectViewModel::class.java) ->
                LevelSelectViewModel(ServiceLocator.progress)

            modelClass.isAssignableFrom(AtelierViewModel::class.java) ->
                AtelierViewModel(ServiceLocator.progress, ServiceLocator.renovateRoom)

            else -> throw IllegalArgumentException(modelClass.name)
        }
        @Suppress("UNCHECKED_CAST")
        return created as T
    }
}
