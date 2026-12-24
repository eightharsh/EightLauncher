package com.eightharsh.eightharsh.feature.onboarding

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.eightharsh.eightharsh.core.common.DefaultSettings
import com.eightharsh.eightharsh.core.domain.onboarding.OnboardingScreen
import com.eightharsh.eightharsh.core.theme.EightMotion
import com.eightharsh.eightharsh.core.ui.utils.doHapticFeedBack
import com.eightharsh.eightharsh.feature.onboarding.accessibility.AccessibilityPage
import com.eightharsh.eightharsh.feature.onboarding.favorites.FavoritesPage
import com.eightharsh.eightharsh.feature.onboarding.finished.FinishedPage
import com.eightharsh.eightharsh.feature.onboarding.launcher.DefaultLauncherPage
import com.eightharsh.eightharsh.feature.onboarding.welcome.WelcomePage
import kotlinx.coroutines.launch

@Composable
fun Onboarding(
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val coroutineScope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val hapticFeedbackEnabled by viewModel.hapticFeedBackEnabled.collectAsState(initial = DefaultSettings.HAPTIC_FEEDBACK)
    val screens = viewModel.screens
    val currentPageIndex by viewModel.currentPageIndex.collectAsState()

    val pagerState = rememberPagerState(
        pageCount = { screens.size },
        initialPage = currentPageIndex
    )

    // Set StartFromLauncherPage
    LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
        if (!pagerState.isScrollInProgress) {
            viewModel.onPageSettled(pagerState.currentPage)
        }
    }

    val pageSpec = tween<Float>(EightMotion.PAGE, easing = EightMotion.Emphasized)

    val onNext: () -> Unit = {
        if (pagerState.currentPage < screens.lastIndex) {
            doHapticFeedBack(haptics, hapticFeedbackEnabled)
            coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1, animationSpec = pageSpec) }
        } else {
            viewModel.completeOnboarding()
        }
    }

    val onPrev: () -> Unit = {
        if (pagerState.currentPage > 0) {
            doHapticFeedBack(haptics, hapticFeedbackEnabled)
            coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1, animationSpec = pageSpec) }
        }
    }

    // Same surface, header and motion as the rest of eight: a thin progress line, the page, then Back / Continue
    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Spacer(Modifier.height(24.dp))
        OnboardingProgressBar(currentPage = pagerState.currentPage, totalPages = screens.size)
        Spacer(Modifier.height(28.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            beyondViewportPageCount = 1
        ) { page ->
            when (screens[page]) {
                OnboardingScreen.WELCOME -> WelcomePage()
                OnboardingScreen.FAVORITES -> FavoritesPage()
                OnboardingScreen.DEFAULT_LAUNCHER -> DefaultLauncherPage()
                OnboardingScreen.ACCESSIBILITY -> AccessibilityPage()
                OnboardingScreen.FINISHED -> FinishedPage()
            }
        }

        OnboardingBottomPanel(
            showPrevButton = pagerState.currentPage > 0,
            nextLabel = when (pagerState.currentPage) {
                0 -> "Get started"
                screens.lastIndex -> "Done"
                else -> "Continue"
            },
            onPrevButtonClick = onPrev,
            onNextButtonClick = onNext
        )
    }
}
