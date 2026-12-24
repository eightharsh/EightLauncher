package com.eightharsh.eightharsh.core.domain.repository.settings

import kotlinx.coroutines.flow.Flow

interface OnboardingRepository {
    val firstTime: Flow<Boolean>
    suspend fun setFirstTime(enabled: Boolean)
}
