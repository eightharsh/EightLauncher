package com.eightharsh.eightharsh.core.domain.system

import com.eightharsh.eightharsh.core.domain.repository.android.SystemActionsRepository
import jakarta.inject.Inject

class SetWallpaperUseCase @Inject constructor(
    private val systemActionsRepository: SystemActionsRepository
) {
    suspend operator fun invoke(color: Int): Boolean = systemActionsRepository.setSolidColorWallpaper(color)
}
