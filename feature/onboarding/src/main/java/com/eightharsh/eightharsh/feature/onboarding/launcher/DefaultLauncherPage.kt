package com.eightharsh.eightharsh.feature.onboarding.launcher

import com.eightharsh.eightharsh.feature.onboarding.OnboardingPage
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.eightharsh.eightharsh.core.theme.EscapeThemePreview
import com.eightharsh.eightharsh.core.ui.R
import com.eightharsh.eightharsh.core.ui.composables.SettingsNavigationItem
import com.eightharsh.eightharsh.feature.onboarding.OnboardingViewModel

@Composable
fun DefaultLauncherPage(
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val isDefaultLauncher by viewModel.isDefaultLauncher.collectAsState()

    // To show the default launcher prompt, the activity must be started for a result so this is required instead of Context.startActivity
    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ -> viewModel.updateLauncherStatus() } // show the tick as soon as you come back from the prompt

    OnboardingPage(
        title = stringResource(R.string.set_escape),
        description = stringResource(R.string.stop_going_back),
        modifier = modifier
    ) {
            if (!isDefaultLauncher) {
                SettingsNavigationItem(
                    label = stringResource(R.string.set_launcher),
                    onClick = {
                        val intent = viewModel.getPromptDefaultLauncherIntent()
                        roleLauncher.launch(intent)
                    },
                    diagonalArrow = true,
                    isTopOfGroup = true,
                    isBottomOfGroup = true
                )
            } else {
                SettingsNavigationItem(
                    label = stringResource(R.string.already_default),
                    onClick = {
                        val intent = viewModel.getPromptDefaultLauncherIntent()
                        roleLauncher.launch(intent)
                    },
                    diagonalArrow = true,
                    replaceIconWhichCheck = true,
                    isTopOfGroup = true,
                    isBottomOfGroup = true
                )
            }
    }
}

@Preview
@Composable
fun PrevDefaultLauncherPage() {
    EscapeThemePreview {
        Box(Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
        ) {
            DefaultLauncherPage()
        }
    }
}
