package com.Fawwose5.Hovwep.core.di

import android.content.Context
import com.Fawwose5.Hovwep.data.local.AppPreferences
import com.Fawwose5.Hovwep.data.repository.ProgressRepositoryImpl
import com.Fawwose5.Hovwep.data.repository.SettingsRepositoryImpl
import com.Fawwose5.Hovwep.domain.repository.ProgressRepository
import com.Fawwose5.Hovwep.domain.repository.SettingsRepository
import com.Fawwose5.Hovwep.domain.usecase.GenerateBenchUseCase
import com.Fawwose5.Hovwep.domain.usecase.RenovateRoomUseCase
import com.Fawwose5.Hovwep.domain.usecase.ResolveTapUseCase
import com.Fawwose5.Hovwep.domain.usecase.RevealSealsUseCase
import com.Fawwose5.Hovwep.domain.usecase.ScoreRoundUseCase
import com.Fawwose5.Hovwep.domain.usecase.ValidateBenchUseCase

object ServiceLocator {

    private var progressRef: ProgressRepository? = null
    private var settingsRef: SettingsRepository? = null

    val generateBench = GenerateBenchUseCase()
    val validateBench = ValidateBenchUseCase()
    val revealSeals = RevealSealsUseCase()
    val resolveTap = ResolveTapUseCase(revealSeals)
    val scoreRound = ScoreRoundUseCase()
    val renovateRoom = RenovateRoomUseCase()

    fun init(context: Context) {
        if (progressRef != null) {
            return
        }
        val preferences = AppPreferences(context)
        progressRef = ProgressRepositoryImpl(preferences)
        settingsRef = SettingsRepositoryImpl(preferences)
    }

    val progress: ProgressRepository
        get() = checkNotNull(progressRef)

    val settings: SettingsRepository
        get() = checkNotNull(settingsRef)
}
