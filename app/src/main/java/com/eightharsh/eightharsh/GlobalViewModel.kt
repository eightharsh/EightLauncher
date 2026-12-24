package com.eightharsh.eightharsh

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eightharsh.eightharsh.core.domain.repository.settings.AppearanceRepository
import com.eightharsh.eightharsh.core.domain.repository.settings.LauncherBehaviorRepository
import com.eightharsh.eightharsh.core.domain.repository.settings.OnboardingRepository
import com.eightharsh.eightharsh.core.domain.startup.GetAppInitializationStateUseCase
import com.eightharsh.eightharsh.core.model.AppInitializationState
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import com.eightharsh.eightharsh.core.domain.system.SetWallpaperUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class GlobalViewModel @Inject constructor(
    launcherBehaviorRepository: LauncherBehaviorRepository,
    onboardingRepository: OnboardingRepository,
    private val appearanceRepository: AppearanceRepository,
    getAppInitializationStateUseCase: GetAppInitializationStateUseCase,
    private val setWallpaperUseCase: SetWallpaperUseCase
) : ViewModel() {
    val firstTime = onboardingRepository.firstTime
    val showStatusBar = appearanceRepository.showStatusBar
    val showWallpaper = appearanceRepository.showWallpaper
    val matchWallpaper = appearanceRepository.matchWallpaper

    /**
     * Paints the phone's wallpaper in eight's background colour, unless it already is that colour.
     * Called whenever the colour eight draws changes (theme, Black, light/dark) while "Match phone wallpaper" is on.
     */
    fun matchWallpaperTo(color: Int) {
        viewModelScope.launch {
            if (appearanceRepository.matchedWallpaperColor.first() == color) return@launch
            if (setWallpaperUseCase(color)) appearanceRepository.setMatchedWallpaperColor(color)
        }
    }

    /**
     * The initialization state for the splash screen.
     * Combines multiple data loading signals to determine when the app is ready for interaction.
     */
    val initializationState = getAppInitializationStateUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = AppInitializationState()
        )
}
