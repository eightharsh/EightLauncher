package com.eightharsh.eightharsh.feature.appslist

import com.eightharsh.eightharsh.core.domain.search.SettingsShortcut
import com.eightharsh.eightharsh.core.domain.search.Calculator
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.eightharsh.eightharsh.core.theme.EightAlpha
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.alpha
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.eightharsh.eightharsh.core.common.DefaultSettings
import com.eightharsh.eightharsh.core.model.InstalledApp
import com.eightharsh.eightharsh.core.ui.DefaultSettingsUi
import com.eightharsh.eightharsh.core.ui.composables.HomeScreenItem

/**
 * Main App List composable - focuses purely on the list of apps
 */
@Composable
fun AppsList(
    modifier: Modifier = Modifier,
    scrollState: LazyListState,
    padding: PaddingValues = PaddingValues(),
    onAppOpened: (app: InstalledApp) -> Unit = {},
    onAppLongClick: (app: InstalledApp) -> Unit = {},
    appsListViewModel: AppsListViewModel = hiltViewModel(),
) {
    val showScreenTimeApp by appsListViewModel.showScreenTimeApp.collectAsState(initial = DefaultSettings.SHOW_SCREEN_TIME_APP)
    val appsListAlignment by appsListViewModel.appsAlignment.collectAsState(initial = DefaultSettingsUi.APPS_ALIGNMENT)
    val showWallpaper by appsListViewModel.showWallpaper.collectAsState(initial = false)
    val sections by appsListViewModel.appSections.collectAsState()
    val selectedTab by appsListViewModel.selectedTab.collectAsState()
    val query by appsListViewModel.searchText.collectAsState()
    val context = LocalContext.current
    // Search extras, worked out only when the text changes
    val answer = remember(query) { Calculator.evaluate(query)?.let(Calculator::format) }
    val shortcuts = remember(query) { SettingsShortcut.match(query) }
    val searching = query.isNotBlank()
    val mutedColor = if (showWallpaper) MaterialTheme.colorScheme.secondaryFixed else MaterialTheme.colorScheme.primary
    val mutedAlpha = if (showWallpaper) 1f else 0.5f
    val itemColor = if (showWallpaper) MaterialTheme.colorScheme.primaryFixed else MaterialTheme.colorScheme.primary

    // One untitled section while searching or without groups; otherwise "All", the groups and Other, as tabs.
    val showTabs = sections.size > 1
    val current = sections.firstOrNull { it.id == selectedTab } ?: sections.firstOrNull()
    val visibleApps = current?.items.orEmpty()

    // Switching tabs starts at the top of the list
    LaunchedEffect(current?.id) { scrollState.scrollToItem(0) }

    Box(
        modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // The main column with all the items in
        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 30.dp),
            horizontalAlignment = appsListAlignment,
            verticalArrangement = Arrangement.Top
        ) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
            }

            // A sum typed into search is answered right away; tap to copy
            if (answer != null) {
                item(key = "search-answer") {
                    HomeScreenItem(
                        modifier = Modifier.animateItem(),
                        appName = "= $answer",
                        screenTime = "copy",
                        onAppClick = { copyResult(context, answer) },
                        onAppLongClick = {},
                        showScreenTime = true,
                        alignment = appsListAlignment,
                        shadow = showWallpaper,
                        color = itemColor,
                        screenTimeColor = mutedColor,
                        screenTimeAlpha = mutedAlpha
                    )
                }
            }

            if (showTabs) {
                item(key = "group-tabs") {
                    AppGroupTabs(
                        tabs = sections.map { it.id to it.name },
                        selectedId = current?.id.orEmpty(),
                        onSelect = appsListViewModel::selectTab,
                        color = itemColor,
                        shadow = showWallpaper,
                    )
                }
                if (visibleApps.isEmpty()) {
                    item(key = "group-empty") {
                        Text(
                            text = "Nothing here yet. Long-press any app and choose Move to group.",
                            color = itemColor,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.animateItem().padding(top = 12.dp).alpha(EightAlpha.SECONDARY)
                        )
                    }
                }
            }

            items(visibleApps, key = { item -> item.app.packageName }) { item ->
                HomeScreenItem(
                    modifier = Modifier.animateItem(),
                    appName = item.app.displayName,
                    screenTime = item.formattedTime,
                    onAppClick = { onAppOpened(item.app) },
                    onAppLongClick = { onAppLongClick(item.app) },
                    showScreenTime = showScreenTimeApp,
                    alignment = appsListAlignment,
                    shadow = showWallpaper,
                    color = if (showWallpaper) MaterialTheme.colorScheme.primaryFixed else MaterialTheme.colorScheme.primary,
                    screenTimeColor = if (showWallpaper) MaterialTheme.colorScheme.secondaryFixed else MaterialTheme.colorScheme.primary,
                    screenTimeAlpha = if (showWallpaper) 1f else 0.5f
                )
            }

            // After the apps: matching Android settings, then the web
            if (searching) {
                items(shortcuts, key = { "search-setting-${it.name}" }) { shortcut ->
                    HomeScreenItem(
                        modifier = Modifier.animateItem(),
                        appName = shortcut.label,
                        screenTime = "settings",
                        onAppClick = {
                            appsListViewModel.onSearchExpandedChanged(false)
                            openSettingsShortcut(context, shortcut)
                        },
                        onAppLongClick = {},
                        showScreenTime = true,
                        alignment = appsListAlignment,
                        shadow = showWallpaper,
                        color = itemColor,
                        screenTimeColor = mutedColor,
                        screenTimeAlpha = mutedAlpha
                    )
                }
                item(key = "search-web") {
                    HomeScreenItem(
                        modifier = Modifier.animateItem(),
                        appName = "“${query.trim()}”",
                        screenTime = "search web",
                        onAppClick = {
                            val text = query
                            appsListViewModel.onSearchExpandedChanged(false)
                            launchWebSearch(context, text)
                        },
                        onAppLongClick = {},
                        showScreenTime = true,
                        alignment = appsListAlignment,
                        shadow = showWallpaper,
                        color = itemColor,
                        screenTimeColor = mutedColor,
                        screenTimeAlpha = mutedAlpha
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(padding.calculateBottomPadding()))
            }
        }
    }
}
