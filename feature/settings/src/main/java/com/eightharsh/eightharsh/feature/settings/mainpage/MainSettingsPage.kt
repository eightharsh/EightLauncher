package com.eightharsh.eightharsh.feature.settings.mainpage

import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.saveable.rememberSaveable
import com.eightharsh.eightharsh.core.theme.EightMotion
import com.eightharsh.eightharsh.core.ui.composables.SettingsCategoryItem
import com.eightharsh.eightharsh.core.ui.composables.SettingsGroupDivider
import com.eightharsh.eightharsh.core.ui.utils.nameRes
import com.eightharsh.eightharsh.core.theme.ThemeViewModel
import com.eightharsh.eightharsh.core.common.DefaultSettings
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Search
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.eightharsh.eightharsh.core.common.configureStatusBar
import com.eightharsh.eightharsh.core.navigation.AppNavKey
import com.eightharsh.eightharsh.core.ui.R
import com.eightharsh.eightharsh.core.ui.composables.EscapeHeader
import com.eightharsh.eightharsh.core.ui.composables.EscapeSubhead
import com.eightharsh.eightharsh.core.ui.composables.FooterBox
import com.eightharsh.eightharsh.core.ui.composables.NotDefaultLauncher
import com.eightharsh.eightharsh.core.ui.composables.SettingsNavigationItem
import com.eightharsh.eightharsh.core.ui.composables.SettingsSingleChoiceSegmentedButtons
import com.eightharsh.eightharsh.core.ui.composables.SettingsSmallSpacer
import com.eightharsh.eightharsh.core.ui.composables.SettingsSpacer
import com.eightharsh.eightharsh.core.ui.composables.SettingsSwitch

/**
 * Fist page of settings, contains navigation to all the other pages
 *
 * @param goBack When back button is pressed
 * @param onNavigate Callback to navigate to a settings sub-page
 *
 * @see Settings
 */
@Composable
fun MainSettingsPage(
    goBack: () -> Unit,
    onNavigate: (AppNavKey) -> Unit,
    mainSettingsPageViewModel: MainSettingsPageViewModel = hiltViewModel(),
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val view = LocalView.current

    val uiState by mainSettingsPageViewModel.uiState.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                mainSettingsPageViewModel.updateLauncherStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // To show the default launcher prompt, the activity must be started for a result so this is required instead of Context.startActivity
    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        mainSettingsPageViewModel.updateLauncherStatus()
    }

    val isDefaultLauncher by mainSettingsPageViewModel.isDefaultLauncher.collectAsState()
    val currentTheme by themeViewModel.theme.collectAsState()
    val currentFont by themeViewModel.font.collectAsState(initial = DefaultSettings.FONT)

    var section by rememberSaveable { mutableStateOf<SettingsSection?>(null) }
    BackHandler(enabled = section != null) { section = null }
    val mainListState = rememberLazyListState()

    AnimatedContent(
        targetState = section,
        transitionSpec = {
            // Into a category slides left, back out slides right; short and settled, like the system
            val forward = targetState != null
            val enter = slideInHorizontally(tween(EightMotion.PAGE, easing = EightMotion.Emphasized)) { if (forward) it / 5 else -it / 5 } +
                fadeIn(tween(EightMotion.STANDARD))
            val exit = slideOutHorizontally(tween(EightMotion.PAGE, easing = EightMotion.Emphasized)) { if (forward) -it / 5 else it / 5 } +
                fadeOut(tween(EightMotion.QUICK))
            enter togetherWith exit
        },
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        label = "settings"
    ) { current ->
        LazyColumn(
            state = if (current == null) mainListState else rememberLazyListState(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            item(key = "header") {
                EscapeHeader(
                    goBack = { if (current == null) goBack() else section = null },
                    title = current?.title ?: stringResource(R.string.settings)
                )
            }

            when (current) {
                null -> {
                    item(key = "not_default_launcher") {
                                    AnimatedVisibility(!isDefaultLauncher, enter = fadeIn(), exit = fadeOut()) {
                                        NotDefaultLauncher {
                                            val intent = mainSettingsPageViewModel.getPromptDefaultLauncherIntent()
                                            roleLauncher.launch(intent)
                                        }
                                    }
                                }

                    item(key = "categories_top") { SettingsSmallSpacer() }
                    SettingsSection.entries.forEachIndexed { index, category ->
                        // A line between groups of related categories, like the phone's own Settings
                        if (index > 0 && SettingsSection.entries[index - 1].group != category.group) {
                            item(key = "divider_${category.name}") { SettingsGroupDivider() }
                        }
                        item(key = category.name) {
                            SettingsCategoryItem(
                                title = category.title,
                                summary = category.summary,
                                icon = category.icon,
                                onClick = { section = category }
                            )
                        }
                    }

                    item(key = "spacer1") { SettingsSpacer() }

                    item(key = "footer") {
                                    FooterBox(
                                        text = "eightharsh",
                                        secondText = "eightharsh.com",
                                        onBackgroundClick = {
                                            onNavigate(AppNavKey.Settings.DevOptions)
                                        })
                                }
                }

                SettingsSection.LOOK -> {
                    item(key = "theme") {
                                    SettingsNavigationItem(
                                        label = stringResource(id = R.string.theme),
                                        diagonalArrow = false,
                                        summary = stringResource(currentTheme.nameRes()),
                                        isTopOfGroup = true,
                                        onClick = { onNavigate(AppNavKey.Settings.Theme) })
                                }

                    item(key = "font") {
                                    SettingsNavigationItem(
                                        label = stringResource(id = R.string.choose_font),
                                        diagonalArrow = false,
                                        summary = currentFont,
                                        onClick = { onNavigate(AppNavKey.Settings.ChooseFont) })
                                }

                    item(key = "show_status_bar") {
                                    SettingsSwitch(
                                        label = stringResource(id = R.string.show_status_bar),
                                        checked = uiState.showStatusBar,
                                        onCheckedChange = {
                                            mainSettingsPageViewModel.setShowStatusBar(it)
                                            activity?.window?.configureStatusBar(hide = !it)
                                        })
                                }

                    item(key = "haptic") {
                                    SettingsSwitch(
                                        label = stringResource(id = R.string.haptic_feedback),
                                        isBottomOfGroup = true,
                                        checked = uiState.hapticFeedBackEnabled,
                                        onCheckedChange = {
                                            mainSettingsPageViewModel.setHapticFeedback(it)
                                            view.isHapticFeedbackEnabled = it
                                        })
                                }
                }

                SettingsSection.HOME -> {
                    item(key = "clock_subhead") { EscapeSubhead("Clock") }
                    item(key = "show_clock") {
                                    SettingsSwitch(
                                        label = stringResource(id = R.string.show_clock),
                                        checked = uiState.showClock,
                                        onCheckedChange = {
                                            mainSettingsPageViewModel.setShowClock(it)
                                        },
                                        isTopOfGroup = true
                                    )
                                }

                    item(key = "12h_clock") {
                                    SettingsSwitch(
                                        label = stringResource(id = R.string.twelve_hour_clock_setting),
                                        checked = uiState.twelveHourClock,
                                        onCheckedChange = {
                                            mainSettingsPageViewModel.setTwelveHourClock(it)
                                        })
                                }

                    item(key = "big_clock") {
                                    SettingsSwitch(
                                        label = stringResource(id = R.string.big_clock),
                                        checked = uiState.bigClock,
                                        isBottomOfGroup = true,
                                        onCheckedChange = {
                                            mainSettingsPageViewModel.setBigClock(it)
                                        })
                                }

                    item(key = "show_date") {
                                    SettingsSwitch(
                                        label = stringResource(id = R.string.date),
                                        checked = uiState.showDate,
                                        isTopOfGroup = true,
                                        isBottomOfGroup = true,
                                        onCheckedChange = {
                                            mainSettingsPageViewModel.setShowDate(it)
                                        })
                                }

                    item(key = "on_home_subhead") { EscapeSubhead("On Home") }
                    item(key = "home_extras") { HomeExtrasSetting() }

                    item(key = "widget") {
                                    SettingsNavigationItem(
                                        label = stringResource(id = R.string.widget),
                                        false,
                                        isTopOfGroup = true,
                                        isBottomOfGroup = true,
                                        onClick = { onNavigate(AppNavKey.Settings.Widget) })
                                }

                    item(key = "layout_subhead") { EscapeSubhead("Position") }
                    item(key = "home_alignment") {
                                    val homeHorizontalOptions = listOf(
                                        stringResource(R.string.left),
                                        stringResource(R.string.center),
                                        stringResource(R.string.right)
                                    )

                                    SettingsSingleChoiceSegmentedButtons(
                                        label = "",
                                        options = homeHorizontalOptions,
                                        selectedIndex = uiState.homeAlignment,
                                        onSelectedIndexChange = { newIndex ->
                                            mainSettingsPageViewModel.setHomeAlignment(newIndex)
                                        },
                                        isTopOfGroup = true
                                    )
                                }

                    item(key = "home_v_alignment") {
                                    val homeVerticalOptions = listOf(
                                        stringResource(R.string.top),
                                        stringResource(R.string.center),
                                        stringResource(R.string.bottom)
                                    )

                                    SettingsSingleChoiceSegmentedButtons(
                                        label = "",
                                        options = homeVerticalOptions,
                                        selectedIndex = uiState.homeVAlignment,
                                        onSelectedIndexChange = { newIndex ->
                                            mainSettingsPageViewModel.setHomeVAlignment(newIndex)
                                        },
                                        isBottomOfGroup = true
                                    )
                                }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        item(key = "gestures_subhead") { EscapeSubhead("Gestures") }
                        item(key = "double_tap_to_lock") {
                                            SettingsSwitch(
                                                label = stringResource(id = R.string.double_tap_to_lock),
                                                checked = uiState.doubleTapToLock,
                                                onCheckedChange = {
                                                    mainSettingsPageViewModel.setDoubleTapToLock(it)
                                                },
                                                isTopOfGroup = true,
                                                isBottomOfGroup = uiState.isAccessibilityServiceEnabled
                                            )
                                        }

                        if (!uiState.isAccessibilityServiceEnabled) {
                            item(key = "enable_accessibility") {
                                                    SettingsNavigationItem(
                                                        label = stringResource(R.string.enable_accessibility),
                                                        isBottomOfGroup = true,
                                                        diagonalArrow = true,
                                                        onClick = {
                                                            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                                                            intent.addFlags(FLAG_ACTIVITY_NEW_TASK)
                                                            context.startActivity(intent)
                                                        })
                                                }
                        }
                    }
                }

                SettingsSection.APPS -> {
                    item(key = "manage_fav_apps") {
                                    SettingsNavigationItem(
                                        stringResource(R.string.manage_favourite_apps),
                                        diagonalArrow = false,
                                        isTopOfGroup = true,
                                        onClick = {
                                            onNavigate(AppNavKey.Settings.BulkFavouriteApps)
                                        })
                                }

                    item(key = "manage_hidden_apps") {
                                    SettingsNavigationItem(
                                        label = stringResource(id = R.string.manage_hidden_apps),
                                        false,
                                        onClick = { onNavigate(AppNavKey.Settings.HiddenApps) })
                                }

                    item(key = "app_groups") { AppGroupsSetting(isBottomOfGroup = true) }

                    item(key = "apps_layout_subhead") { EscapeSubhead("Position") }
                    item(key = "apps_alignment") {
                                    val appsAlignmentOptions = listOf(
                                        stringResource(R.string.left),
                                        stringResource(R.string.center),
                                        stringResource(R.string.right)
                                    )

                                    SettingsSingleChoiceSegmentedButtons(
                                        label = "",
                                        options = appsAlignmentOptions,
                                        selectedIndex = uiState.appsAlignment,
                                        onSelectedIndexChange = { newIndex ->
                                            mainSettingsPageViewModel.setAppsAlignment(newIndex)
                                        },
                                        isTopOfGroup = true,
                                        isBottomOfGroup = true
                                    )
                                }
                }

                SettingsSection.SEARCH -> {
                    item(key = "show_search_box") {
                                    SettingsSwitch(
                                        label = stringResource(id = R.string.search_box),
                                        checked = uiState.showSearchBox,
                                        isTopOfGroup = true,
                                        onCheckedChange = {
                                            mainSettingsPageViewModel.setShowSearchBox(it)
                                        })
                                }

                    item(key = "auto_open_search") {
                                    SettingsSwitch(
                                        label = stringResource(id = R.string.auto_open),
                                        checked = uiState.automaticallyOpenAppsInSearch,
                                        isBottomOfGroup = false,
                                        onCheckedChange = {
                                            mainSettingsPageViewModel.setAutomaticallyOpenAppsInSearch(it)
                                        })
                                }

                    item(key = "search_hidden_items") {
                                    SettingsSwitch(
                                        label = stringResource(R.string.show_hidden_apps_in_search),
                                        checked = uiState.showHiddenAppsInSearch,
                                        onCheckedChange = {
                                            mainSettingsPageViewModel.setShowHiddenAppsInSearch(it)
                                        }
                                    )
                                }

                    item(key = "apps_list_auto_search") {
                                    SettingsSwitch(
                                        label = stringResource(id = R.string.apps_list_auto_search),
                                        checked = uiState.searchAutoOpen,
                                        isBottomOfGroup = true,
                                        onCheckedChange = {
                                            mainSettingsPageViewModel.setSearchAutoOpen(it)
                                        })
                                }
                }

                SettingsSection.GOALS -> {
                    item(key = "goals") { GoalsSettings() }
                }

                SettingsSection.FOCUS -> {
                    item(key = "manage_open_challenges") {
                                    SettingsNavigationItem(
                                        label = stringResource(id = R.string.manage_open_challenges),
                                        false,
                                        isTopOfGroup = true,
                                        onClick = { onNavigate(AppNavKey.Settings.OpenChallenges) })
                                }

                    item(key = "focus_settings") { FocusSettings() }
                }

                SettingsSection.SCREEN_TIME -> {
                    item(key = "screen_time_page") {
                                    SettingsSwitch(
                                        label = stringResource(id = R.string.screen_time_page),
                                        checked = !uiState.hideScreenTimePage,
                                        isTopOfGroup = true,
                                        onCheckedChange = { show ->
                                            mainSettingsPageViewModel.setHideScreenTimePage(!show)
                                        })
                                }

                    item(key = "screen_time_home") {
                                    SettingsSwitch(
                                        label = stringResource(id = R.string.screen_time_on_home_screen),
                                        checked = uiState.showScreenTimeHome,
                                        onCheckedChange = {
                                            mainSettingsPageViewModel.setShowScreenTimeHome(it)
                                        })
                                }

                    item(key = "screen_time_app") {
                                    SettingsSwitch(
                                        label = stringResource(id = R.string.screen_time_on_app),
                                        checked = uiState.showScreenTimeApp,
                                        isBottomOfGroup = true,
                                        onCheckedChange = {
                                            mainSettingsPageViewModel.setShowScreenTimeApp(it)
                                        })
                                }
                }

                SettingsSection.BACKUP -> {
                    item(key = "backup_settings") { BackupSettings() }
                }

                SettingsSection.ABOUT -> {
                    item(key = "make_default_launcher") {
                                    SettingsNavigationItem(
                                        label = stringResource(id = R.string.make_default_launcher),
                                        true,
                                        isTopOfGroup = true,
                                        onClick = {
                                            val intent = mainSettingsPageViewModel.getPromptDefaultLauncherIntent()
                                            roleLauncher.launch(intent)
                                        })
                                }

                    item(key = "font_licences") {
                                    SettingsNavigationItem(
                                        label = stringResource(R.string.font_licences),
                                        diagonalArrow = false,
                                        isBottomOfGroup = false,
                                        onClick = { onNavigate(AppNavKey.Settings.FontLicences) })
                                }

                    item(key = "privacy_policy") {
                                    SettingsNavigationItem(
                                        label = stringResource(id = R.string.read_privacy_policy),
                                        diagonalArrow = false,
                                        isBottomOfGroup = true,
                                        onClick = { onNavigate(AppNavKey.Settings.PrivacyPolicy) })
                                }

                    item(key = "spacer1") { SettingsSpacer() }

                    item(key = "footer") {
                                    FooterBox(
                                        text = "eightharsh",
                                        secondText = "eightharsh.com",
                                        onBackgroundClick = {
                                            onNavigate(AppNavKey.Settings.DevOptions)
                                        })
                                }
                }
            }

            item(key = "spacer_bottom") { SettingsSpacer() }
            item(key = "spacer_bottom2") { SettingsSpacer() }
        }
    }
}

/** The main Settings page lists these; each opens its own short page. */
enum class SettingsSection(val title: String, val summary: String, val icon: ImageVector, val group: Int) {
    LOOK("Look", "Theme, font, status bar, vibration", Icons.Outlined.Palette, 0),
    HOME("Home", "Clock, date, calendar, widget, position", Icons.Outlined.Home, 0),
    APPS("Apps", "Favourites, hidden apps, groups", Icons.Outlined.Apps, 0),
    SEARCH("Search", "Search box and how it opens", Icons.Outlined.Search, 0),
    GOALS("Goals", "Exam countdown, life clock", Icons.Outlined.Flag, 1),
    FOCUS("Focus", "Pause before apps, focus mode", Icons.Outlined.HourglassEmpty, 1),
    SCREEN_TIME("Screen time", "Screen time page and totals", Icons.Outlined.BarChart, 1),
    BACKUP("Backup", "Weekly backup, export, restore", Icons.Outlined.Backup, 2),
    ABOUT("About", "Default home app, licences, privacy", Icons.Outlined.Info, 2)
}
