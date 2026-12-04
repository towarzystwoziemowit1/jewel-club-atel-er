package com.Fawwose5.Hovwep.presentation.app

import androidx.lifecycle.ViewModel
import com.Fawwose5.Hovwep.core.navigation.Screen
import com.Fawwose5.Hovwep.domain.model.GameSettings
import com.Fawwose5.Hovwep.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel(settingsRepository: SettingsRepository) : ViewModel() {

    private val backStack = ArrayDeque<Screen>()

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _backEnabled = MutableStateFlow(false)
    val backEnabled: StateFlow<Boolean> = _backEnabled.asStateFlow()

    val settings: StateFlow<GameSettings> = settingsRepository.settings

    fun navigate(target: Screen) {
        val current = _screen.value
        if (current != Screen.Splash) {
            backStack.addLast(current)
        }
        _screen.value = target
        syncBack()
    }

    fun replace(target: Screen) {
        _screen.value = target
        syncBack()
    }

    fun home() {
        backStack.clear()
        _screen.value = Screen.Menu
        syncBack()
    }

    fun back() {
        val previous = backStack.removeLastOrNull() ?: return
        _screen.value = previous
        syncBack()
    }

    private fun syncBack() {
        _backEnabled.value = backStack.isNotEmpty()
    }
}
