package com.eightharsh.eightharsh.core.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eightharsh.eightharsh.core.domain.repository.settings.AppearanceRepository
import com.eightharsh.eightharsh.core.theme.colours.AppColourScheme
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val appearanceRepository: AppearanceRepository
): ViewModel() {
    val theme: StateFlow<AppColourScheme> =
        appearanceRepository.theme
            .map { id -> AppColourScheme.fromId(id) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = AppColourScheme.EIGHT
            )

    fun setTheme(scheme: AppColourScheme) {
        viewModelScope.launch {
            appearanceRepository.setTheme(scheme.id)
        }
    }

    val matchWallpaper = appearanceRepository.matchWallpaper

    fun setMatchWallpaper(enabled: Boolean) {
        viewModelScope.launch { appearanceRepository.setMatchWallpaper(enabled) }
    }

    val showWallpaper = appearanceRepository.showWallpaper

    val font = appearanceRepository.font

    fun setFont(value: String) {
        viewModelScope.launch {
            appearanceRepository.setFont(value)
        }
    }

    val blackBackground = appearanceRepository.blackBackground

    fun setBackgroundMode(showWallpaper: Boolean, blackBackground: Boolean) {
        viewModelScope.launch {
            appearanceRepository.setBackgroundMode(showWallpaper, blackBackground)
        }
    }

    val nightMode = appearanceRepository.nightMode

    fun setNightMode(nightMode: Int) {
        viewModelScope.launch {
            appearanceRepository.setNightMode(nightMode = nightMode)
        }
    }
}