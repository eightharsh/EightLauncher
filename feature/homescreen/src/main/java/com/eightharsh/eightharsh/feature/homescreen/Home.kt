package com.eightharsh.eightharsh.feature.homescreen

import com.eightharsh.eightharsh.core.theme.EightAlpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import android.annotation.SuppressLint
import android.content.Intent
import android.provider.AlarmClock
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.eightharsh.eightharsh.core.common.DefaultSettings
import com.eightharsh.eightharsh.core.common.formatScreenTime
import com.eightharsh.eightharsh.core.model.InstalledApp
import com.eightharsh.eightharsh.core.ui.DefaultSettingsUi
import com.eightharsh.eightharsh.core.ui.R
import com.eightharsh.eightharsh.core.ui.composables.Clock
import com.eightharsh.eightharsh.core.ui.composables.GlanceWidget
import com.eightharsh.eightharsh.core.ui.composables.HomeScreenItem
import com.eightharsh.eightharsh.core.ui.utils.doHapticFeedBack

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    glanceWidgets: @Composable (FlowRowScope.() -> Unit) = {},
    widget: @Composable () -> Unit = {},
    onAppClick: (app: InstalledApp) -> Unit = {},
    onAppLongClick: (app: InstalledApp) -> Unit = {},
    onHomeLongClick: () -> Unit = {},
    /** Swipe up on Home (past the end of the apps): open search */
    onSwipeUp: () -> Unit = {},
    homeViewModel: NewHomeScreenViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    val twelveHourClock by homeViewModel.twelveHourClock.collectAsState(initial = DefaultSettings.TWELVE_HOUR_CLOCK)
    val showClock by homeViewModel.showClock.collectAsState(initial = DefaultSettings.SHOW_CLOCK)
    val bigClock by homeViewModel.bigClock.collectAsState(initial = DefaultSettings.BIG_CLOCK)
    val dayClock by homeViewModel.dayClock.collectAsState(initial = DefaultSettings.DAY_CLOCK)
    val timeParts by homeViewModel.timeParts.collectAsState()
    val showDate by homeViewModel.showDate.collectAsState(initial = DefaultSettings.SHOW_DATE)
    val showScreenTimeHome by homeViewModel.showScreenTimeHome.collectAsState(initial = DefaultSettings.SHOW_SCREEN_TIME_HOME)
    val showScreenTimeApp by homeViewModel.showScreenTimeApp.collectAsState(initial = DefaultSettings.SHOW_SCREEN_TIME_APP)
    val homeAlignment by homeViewModel.homeAlignment.collectAsState(initial = DefaultSettingsUi.HOME_ALIGNMENT)
    val homeVAlignment by homeViewModel.homeVAlignment.collectAsState(initial = DefaultSettingsUi.HOME_V_ALIGNMENT)
    val hapticFeedbackEnabled by homeViewModel.hapticFeedBackEnabled.collectAsState(initial = DefaultSettings.HAPTIC_FEEDBACK)
    val appUsageList by homeViewModel.appUsageUiList.collectAsState()
    val favoriteApps by homeViewModel.favoriteApps.collectAsState()
    val showWallpaper by homeViewModel.showWallpaper.collectAsState(initial = false)
    val totalUsage by homeViewModel.totalUsage.collectAsState()
    val countdown by homeViewModel.countdown.collectAsState()
    val lifeProfile by homeViewModel.lifeProfile.collectAsState()

    val (hour, minute, isPm) = timeParts

    LaunchedEffect(twelveHourClock) {
        homeViewModel.startClockTicker(twelveHourClock)
    }

    val scrollState = rememberLazyListState()

    val currentOnSwipeUp by rememberUpdatedState(onSwipeUp)
    // Swipe down past the top: notifications. Swipe up past the end: search.
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            var totalDrag = 0f
            var upDrag = 0f
            // Once per swipe: set when search opens, cleared when the finger lifts
            var upFired = false

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                upDrag = 0f
                upFired = false
                return Velocity.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.y > 0) {
                    totalDrag += available.y

                    if (totalDrag > 150f) {
                        try {
                            @SuppressLint("WrongConstant") val service =
                                context.getSystemService("statusbar")

                            val statusBarManager = Class.forName("android.app.StatusBarManager")
                            val expand = statusBarManager.getMethod("expandNotificationsPanel")
                            expand.invoke(service)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        totalDrag = 0f
                        return available
                    }
                } else if (source == NestedScrollSource.UserInput && available.y < 0) {
                    totalDrag = 0f
                    upDrag -= available.y
                    if (upDrag > 150f && !upFired) {
                        upFired = true
                        currentOnSwipeUp()
                    }
                    if (upFired) return available
                } else {
                    totalDrag = 0f
                }
                if (available.y >= 0) upDrag = 0f
                return Offset.Zero
            }
        }
    }

    val openClock: () -> Unit = {
        try {
            context.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK })
        } catch (e: Exception) {
            Log.e("Error", e.message.orEmpty())
        }
    }
        val showCalendar by homeViewModel.showCalendar.collectAsState()
    val density = LocalDensity.current
    // Height of the top-right corner (countdown, life clock), including the status bar; 0 when hidden
    var measuredCorner by remember { mutableIntStateOf(0) }
    val cornerHeight = if (countdown == null && lifeProfile == null) 0 else measuredCorner
    val today by homeViewModel.today.collectAsState()
    val markedDay by homeViewModel.markedDay.collectAsState()

    // Everything on Home starts below the countdown/life clock corner, whatever the alignment
    val topClearance = if (cornerHeight > 0) maxOf(90.dp, with(density) { cornerHeight.toDp() } + 16.dp) else 90.dp

    // The calendar's centre sits a third of the way down the screen (where the eye rests first),
    // but never closer than a clear gap to the corner, so the two read as separate things.
    var homeHeight by remember { mutableIntStateOf(0) }
    var calendarHeight by remember { mutableIntStateOf(0) }
    val calendarTop = if (homeHeight == 0 || calendarHeight == 0) topClearance + 32.dp else with(density) {
        val corner = if (cornerHeight > 0) cornerHeight.toDp() + 48.dp else 90.dp
        maxOf(corner, (homeHeight * 0.34f - calendarHeight / 2f).toDp())
    }

    Box(modifier.fillMaxSize().onSizeChanged { homeHeight = it.height }) {
      Column(Modifier.fillMaxSize()) {
        // Day style: the day is the anchor at the top, like a page heading; the apps fill the space below
        if (showClock && dayClock) {
            Spacer(Modifier.height(maxOf(topClearance, 72.dp)))
            Box(
                Modifier.fillMaxWidth().padding(horizontal = 30.dp),
                contentAlignment = when (homeAlignment) {
                    Alignment.End -> Alignment.TopEnd
                    Alignment.CenterHorizontally -> Alignment.TopCenter
                    else -> Alignment.TopStart
                }
            ) {
                val day = today
            HomeDay(
                today = day,
                hour = hour,
                minute = minute,
                isPm = isPm,
                twelveHour = twelveHourClock,
                showDate = showDate,
                // Only once there is something to say: "0s" first thing in the morning reads as noise
                screenTime = if (showScreenTimeHome && totalUsage >= 60_000L) formatScreenTime(totalUsage) else null,
                alignment = homeAlignment,
                color = if (showWallpaper) MaterialTheme.colorScheme.primaryFixed else MaterialTheme.colorScheme.primary,
                onDayClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_APP_CALENDAR)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        })
                    } catch (e: Exception) {
                        homeViewModel.logException(e)
                    }
                },
                onTimeClick = openClock
            )
            }
        }
        // The calendar has its own fixed place: centred near the top, apart from the apps.
        // Adding apps or changing the Home alignment never moves it; the apps fill the space below.
        if (showCalendar) {
            Spacer(Modifier.height(if (showClock && dayClock) 32.dp else calendarTop))
            HomeCalendar(
                today = today,
                markedDay = markedDay,
                onClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_APP_CALENDAR)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        })
                    } catch (e: Exception) {
                        homeViewModel.logException(e)
                    }
                },
                onLongClick = onHomeLongClick,
                alignment = Alignment.CenterHorizontally,
                color = if (showWallpaper) MaterialTheme.colorScheme.primaryFixed else MaterialTheme.colorScheme.primary,
                shadow = showWallpaper,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .onSizeChanged { calendarHeight = it.height }
            )
        }
        LazyColumn(
            state = scrollState,
            verticalArrangement = homeVAlignment,
            horizontalAlignment = homeAlignment,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                // Apps scrolling up slide under the calendar's edge, never over it
                .clipToBounds()
                .padding(30.dp, 0.dp)
                .nestedScroll(nestedScrollConnection)
        ) {
            //Top padding: clear of the corner, or a small gap under the calendar
            item {
                Spacer(Modifier.height(if (showCalendar || (showClock && dayClock)) 24.dp else topClearance))
            }

            //Clock
            item {
                if (showClock && !dayClock) {
                    Clock(
                        hour = hour,
                        minute = minute,
                        bigClock = bigClock,
                        homeAlignment = homeAlignment,
                        onClockClick = {
                            try {
                                val intent = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                }
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Log.e("Error", e.message.orEmpty())
                            }
                        },
                        color = if (showWallpaper) MaterialTheme.colorScheme.primaryFixed else MaterialTheme.colorScheme.primary,
                        shadow = showWallpaper
                    )
                }
            }

            //Glance widgets
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // In the Day style the date is already in the line under the day
                    if (showDate && !(showClock && dayClock)) {
                        val dateText by homeViewModel.dateText.collectAsState()

                        GlanceWidget(
                            text = dateText,
                            icon = null,
                            iconContentDescription = "",
                            homeAlignment = homeAlignment,
                            small = true,
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_MAIN).apply {
                                        addCategory(Intent.CATEGORY_APP_CALENDAR)
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    }
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    homeViewModel.logException(e)
                                }
                            },
                            shadow = showWallpaper,
                            color = if (showWallpaper) MaterialTheme.colorScheme.primaryFixed else MaterialTheme.colorScheme.primary
                        )
                    }

                    // In the Day style screen time is at the end of the line under the day
                    if (showScreenTimeHome && !(showClock && dayClock)) {
                        GlanceWidget(
                            text = formatScreenTime(totalUsage),
                            icon = Icons.Default.Timer,
                            iconContentDescription = "Screen Time",
                            homeAlignment = homeAlignment,
                            small = true,
                            onClick = {},
                            shadow = showWallpaper,
                            color = if (showWallpaper) MaterialTheme.colorScheme.primaryFixed else MaterialTheme.colorScheme.primary
                        )
                    }

                    glanceWidgets()
                }
            }

            item {
                Spacer(Modifier.height(10.dp))
            }

            //Widgets
            item {
                widget()
            }

            item(key = "quick-notes") { QuickNotes(alignment = homeAlignment) }

            //Apps
            items(favoriteApps, key = { app -> app.packageName }) { app ->
                val screenTime = remember(appUsageList) {
                    homeViewModel.getScreenTime(app.packageName)
                }

                HomeScreenItem(
                    appName = app.displayName,
                    screenTime = formatScreenTime(screenTime),
                    onAppClick = {
                        onAppClick(app)
                        doHapticFeedBack(haptics, hapticFeedbackEnabled)
                    },
                    onAppLongClick = {
                        onAppLongClick(app)
                        doHapticFeedBack(hapticFeedback = haptics, enabled = hapticFeedbackEnabled)
                    },
                    showScreenTime = showScreenTimeApp,
                    // A little more air between names in the Day style, like the reference layout
                    modifier = if (showClock && dayClock) Modifier.padding(vertical = 5.dp) else Modifier,
                    alignment = homeAlignment,
                    shadow = showWallpaper,
                    color = if (showWallpaper) MaterialTheme.colorScheme.primaryFixed else MaterialTheme.colorScheme.primary,
                    screenTimeColor = if (showWallpaper) MaterialTheme.colorScheme.secondaryFixed else MaterialTheme.colorScheme.primary,
                    screenTimeAlpha = if (showWallpaper) 1f else EightAlpha.SECONDARY
                )
            }

            item {
                Spacer(Modifier.height(90.dp))
            }
        }

      }

        // Pinned to the top-right corner, just below the status bar, like system indicators
        if (countdown != null || lifeProfile != null) {
            val cornerColor = if (showWallpaper) MaterialTheme.colorScheme.primaryFixed else MaterialTheme.colorScheme.primary
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .onSizeChanged { measuredCorner = it.height }
                    .statusBarsPadding()
                    .padding(top = 12.dp, end = 30.dp)
                    .widthIn(max = 240.dp)
            ) {
                countdown?.let { HomeCountdown(countdown = it, color = cornerColor, shadow = showWallpaper) }
                lifeProfile?.let { HomeLifeClock(profile = it, color = cornerColor, shadow = showWallpaper) }
            }
        }
    }
}