package com.Fawwose5.Hovwep.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Fawwose5.Hovwep.core.config.GameConfig
import com.Fawwose5.Hovwep.domain.repository.ProgressRepository
import com.Fawwose5.Hovwep.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class MenuViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val dialog = MutableStateFlow(MenuDialog.NONE)

    val state: StateFlow<MenuUiState> = combine(
        progressRepository.progress,
        settingsRepository.settings,
        dialog
    ) { progress, settings, openDialog ->
        MenuUiState(
            bestCraft = progress.bestCraft,
            highestLevel = progress.highestLevel,
            completedRooms = progress.completedRooms,
            totalRooms = GameConfig.ROOM_COUNT,
            settings = settings,
            dialog = openDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = MenuUiState()
    )

    fun startLevel(): Int = progressRepository.progress.value.highestLevel

    fun openRules() {
        dialog.update { MenuDialog.RULES }
    }

    fun openSettings() {
        dialog.update { MenuDialog.SETTINGS }
    }

    fun dismissDialog() {
        dialog.update { MenuDialog.NONE }
    }

    fun setCutLabels(value: Boolean) {
        settingsRepository.update(settingsRepository.settings.value.copy(cutLabels = value))
    }

    fun setHighlightMatches(value: Boolean) {
        settingsRepository.update(settingsRepository.settings.value.copy(highlightMatches = value))
    }

    fun setReducedMotion(value: Boolean) {
        settingsRepository.update(settingsRepository.settings.value.copy(reducedMotion = value))
    }
}
