package com.eightharsh.eightharsh.feature.onboarding.finished

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.eightharsh.eightharsh.core.theme.EscapeThemePreview
import com.eightharsh.eightharsh.core.ui.R
import com.eightharsh.eightharsh.feature.onboarding.OnboardingPage

/** Ends on the two gestures you need, instead of an animation. */
@Composable
fun FinishedPage(modifier: Modifier = Modifier) {
    OnboardingPage(
        title = stringResource(R.string.all_setup),
        description = "Swipe left for all your apps. Hold anywhere on Home for settings.",
        modifier = modifier
    )
}

@Preview
@Composable
private fun PrevFinishedPage() {
    EscapeThemePreview { FinishedPage() }
}
