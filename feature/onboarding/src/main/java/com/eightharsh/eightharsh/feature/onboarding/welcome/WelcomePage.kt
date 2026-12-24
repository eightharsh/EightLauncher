package com.eightharsh.eightharsh.feature.onboarding.welcome

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.eightharsh.eightharsh.core.theme.EscapeThemePreview
import com.eightharsh.eightharsh.core.ui.R
import com.eightharsh.eightharsh.feature.onboarding.OnboardingPage

@Composable
fun WelcomePage(modifier: Modifier = Modifier) {
    OnboardingPage(
        title = "eight",
        description = stringResource(R.string.eight_launcher_replaces_your_homescreen),
        modifier = modifier
    )
}

@Preview
@Composable
private fun PrevWelcomePage() {
    EscapeThemePreview { WelcomePage() }
}
