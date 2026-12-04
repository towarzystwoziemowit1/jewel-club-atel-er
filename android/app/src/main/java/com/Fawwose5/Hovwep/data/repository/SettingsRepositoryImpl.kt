package com.Fawwose5.Hovwep.data.repository

import com.Fawwose5.Hovwep.data.local.AppPreferences
import com.Fawwose5.Hovwep.domain.model.GameSettings
import com.Fawwose5.Hovwep.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepositoryImpl(private val preferences: AppPreferences) : SettingsRepository {

    private val state = MutableStateFlow(
        GameSettings(
            cutLabels = preferences.cutLabels(),
            highlightMatches = preferences.highlightMatches(),
            reducedMotion = preferences.reducedMotion()
        )
    )

    override val settings: StateFlow<GameSettings> = state.asStateFlow()

    override fun update(value: GameSettings) {
        preferences.saveSettings(value.cutLabels, value.highlightMatches, value.reducedMotion)
        state.value = value
    }
}
