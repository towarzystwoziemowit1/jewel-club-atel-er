package com.Fawwose5.Hovwep.domain.repository

import com.Fawwose5.Hovwep.domain.model.GameSettings
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {

    val settings: StateFlow<GameSettings>

    fun update(value: GameSettings)
}
