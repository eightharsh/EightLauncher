package com.eightharsh.eightharsh

import androidx.core.content.ContextCompat
import android.content.IntentFilter
import android.content.Intent
import android.content.BroadcastReceiver
import android.app.Application
import android.content.Context
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.eightharsh.eightharsh.core.common.isMainUserApp
import com.eightharsh.eightharsh.core.domain.apps.AppActionType
import com.eightharsh.eightharsh.core.domain.apps.GetAppActionsUseCase
import com.eightharsh.eightharsh.core.domain.apps.GetAppShortcutsUseCase
import com.eightharsh.eightharsh.core.domain.apps.LaunchAppUseCase
import com.eightharsh.eightharsh.core.domain.apps.OpenAppDetailsUseCase
import com.eightharsh.eightharsh.core.domain.apps.StartShortcutUseCase
import com.eightharsh.eightharsh.core.domain.apps.TryOpenAppResult
import com.eightharsh.eightharsh.core.domain.apps.TryOpenAppUseCase
import com.eightharsh.eightharsh.core.domain.apps.UninstallAppUseCase
import com.eightharsh.eightharsh.core.domain.launcher.GetIsDefaultLauncherUseCase
import com.eightharsh.eightharsh.core.domain.managedprofiles.IsManagedProfileSupportedUseCase
import com.eightharsh.eightharsh.core.domain.managedprofiles.ManagedProfileExistsUseCase
import com.eightharsh.eightharsh.core.domain.managedprofiles.ManagedProfileType
import com.eightharsh.eightharsh.core.domain.repository.db.ModifiedAppsRepository
import com.eightharsh.eightharsh.core.domain.repository.settings.AppearanceRepository
import com.eightharsh.eightharsh.core.domain.repository.settings.LauncherBehaviorRepository
import com.eightharsh.eightharsh.core.domain.repository.settings.OnboardingRepository
import com.eightharsh.eightharsh.core.domain.repository.settings.ScreenTimeSettingsRepository
import com.eightharsh.eightharsh.core.domain.repository.settings.WidgetSettingsRepository
import com.eightharsh.eightharsh.core.domain.system.LockScreenUseCase
import com.eightharsh.eightharsh.core.model.AppAction
import com.eightharsh.eightharsh.core.model.InstalledApp
import com.eightharsh.eightharsh.core.navigation.AppNavKey
import com.eightharsh.eightharsh.core.navigation.NavRouter
import com.eightharsh.eightharsh.core.ui.R
import com.eightharsh.eightharsh.feature.newwidgets.WidgetHostManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import com.eightharsh.eightharsh.core.domain.personal.PersonalRepository
import com.eightharsh.eightharsh.core.domain.personal.attemptText
import com.eightharsh.eightharsh.core.domain.personal.formatDaysLeft
import com.eightharsh.eightharsh.core.domain.personal.formatRemaining
import com.eightharsh.eightharsh.core.domain.personal.pauseSeconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import android.os.SystemClock
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class MainPagerScreenViewModel @Inject constructor(
    @ApplicationContext context: Context,
    private val onboardingRepository: OnboardingRepository,
    private val screenTimeSettingsRepository: ScreenTimeSettingsRepository,
    launcherBehaviorRepository: LauncherBehaviorRepository,
    widgetSettingsRepository: WidgetSettingsRepository,
    appearanceRepository: AppearanceRepository,
    val widgetHostManager: WidgetHostManager,
    private val tryOpenAppUseCase: TryOpenAppUseCase,
    private val launchAppUseCase: LaunchAppUseCase,
    private val managedProfileExistsUseCase: ManagedProfileExistsUseCase,
    private val isManagedProfileSupportedUseCase: IsManagedProfileSupportedUseCase,
    private val getIsDefaultLauncherUseCase: GetIsDefaultLauncherUseCase,
    private val lockScreenUseCase: LockScreenUseCase,
    private val modifiedAppsRepository: ModifiedAppsRepository,
    private val getAppActionsUseCase: GetAppActionsUseCase,
    private val getAppShortcutsUseCase: GetAppShortcutsUseCase,
    private val startShortcutUseCase: StartShortcutUseCase,
    private val uninstallAppUseCase: UninstallAppUseCase,
    private val openAppDetailsUseCase: OpenAppDetailsUseCase,
    val navRouter: NavRouter,
    private val personalRepository: PersonalRepository,
) : AndroidViewModel(context as Application) {

    val showWallpaper = appearanceRepository.showWallpaper

    fun openSettings() {
        navRouter.navigateTo(AppNavKey.Settings.MainSettingsPage)
    }

    fun managedProfileExists(type: ManagedProfileType): Boolean = managedProfileExistsUseCase(type)
    fun isManagedProfileSupported(type: ManagedProfileType): Boolean = isManagedProfileSupportedUseCase(type)
    fun setFirstTimeHelp(value: Boolean) {
        viewModelScope.launch {
            onboardingRepository.setFirstTimeHelp(value)
        }
    }

    val hideScreenTimePage = screenTimeSettingsRepository.hideScreenTimePage.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = false
    )
    val doubleTapToLock = launcherBehaviorRepository.doubleTapToLock
    val hapticFeedBackEnabled = launcherBehaviorRepository.hapticFeedBackEnabled

    private val _isDefaultLauncher = MutableStateFlow(false)
    val isDefaultLauncher: StateFlow<Boolean> = _isDefaultLauncher.asStateFlow()

    fun updateLauncherStatus() {
        _isDefaultLauncher.value = getIsDefaultLauncherUseCase()
    }

    fun lockScreen() {
        lockScreenUseCase()
    }

    var currentSelectedApp = mutableStateOf(InstalledApp("", "", android.content.ComponentName("", "")))

    var showOpenChallenge = mutableStateOf(false)

    /** What the pause screen shows for the app currently being opened. */
    data class PauseInfo(val appName: String, val attemptText: String, val seconds: Int, val goals: List<String>)

    var pauseInfo = mutableStateOf(PauseInfo("", attemptText(1), pauseSeconds(1), emptyList()))

    /** The user's own countdowns, only those they have chosen to show on Home. */
    private suspend fun currentGoals(): List<String> = runCatching {
        buildList {
            if (personalRepository.showCountdown.first()) {
                personalRepository.countdown.first()?.let { c ->
                    formatRemaining(c.targetAt - System.currentTimeMillis())?.let { add("${c.label.ifBlank { "Countdown" }} in $it") }
                }
            }
            if (personalRepository.showLifeClock.first()) {
                personalRepository.lifeProfile.first()?.let { p ->
                    formatDaysLeft(p.daysLeft(java.time.LocalDate.now().toEpochDay()))?.let { add(it.replace(" left", " of life left")) }
                }
            }
        }
    }.getOrDefault(emptyList())

    val interactionSource = MutableInteractionSource()

    val pagerState = PagerState(
        currentPage = if (hideScreenTimePage.value) 0 else 1,
        currentPageOffsetFraction = 0f
    ) {
        if (hideScreenTimePage.value) 2 else 3
    }

    private fun getMainPageIndex(): Int {
        return if (hideScreenTimePage.value) 0 else 1
    }

    suspend fun goToMainPage() {
        pagerState.scrollToPage(getMainPageIndex())
    }

    suspend fun animatedGoToMainPage() {
        val targetPage = getMainPageIndex()

        if (pagerState.currentPage == targetPage && pagerState.currentPageOffsetFraction == 0f) {
            return
        }

        pagerState.animateScrollToPage(
            targetPage,
            animationSpec = tween(durationMillis = com.eightharsh.eightharsh.core.theme.EightMotion.PAGE, easing = com.eightharsh.eightharsh.core.theme.EightMotion.Emphasized)
        )
    }

    private val _animatedScrollToMainPage = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val animatedScrollToMainPage: SharedFlow<Unit> = _animatedScrollToMainPage.asSharedFlow()

    fun requestAnimatedGoToMainPage() {
        _animatedScrollToMainPage.tryEmit(Unit)
    }

    fun snapToMainPage() {
        pagerState.requestScrollToPage(getMainPageIndex())
    }

    init {
        updateLauncherStatus()

        viewModelScope.launch {
            screenTimeSettingsRepository.hideScreenTimePage
                .distinctUntilChanged()
                .collect { hide -> pagerState.scrollToPage(if (hide) 0 else 1) }
        }
    }

    fun updateSelectedApp(app: InstalledApp) {
        currentSelectedApp.value = app
    }

    /**
     * Logic to handle what happens when an app is launched
     */
    fun onAppLaunched(app: InstalledApp) {
        updateSelectedApp(app)
        viewModelScope.launch {
            delay(500.milliseconds)
            goToMainPage()
        }
    }

    /**
     * High-level function to open an app, handling challenge checks asynchronously
     */
    fun openApp(
        app: InstalledApp,
        overrideChallenge: Boolean = false,
        onAppOpened: ((String) -> Unit)? = null
    ) {
        viewModelScope.launch {
            // Apps in hidden groups ask for the screen lock first
            val hidden = runCatching { personalRepository.appGroups.first().hiddenPackages }.getOrDefault(emptySet())
            if (app.packageName in hidden && SystemClock.elapsedRealtime() >= unlockedUntil) {
                _unlockRequest.value = UnlockRequest(app, overrideChallenge, onAppOpened)
                return@launch
            }
            when (tryOpenAppUseCase(app.packageName, overrideChallenge)) {
                TryOpenAppResult.ShowChallenge -> {
                    val attempt = runCatching { personalRepository.recordPauseAttempt(app.packageName) }.getOrDefault(1)
                    pauseInfo.value = PauseInfo(
                        appName = app.displayName,
                        attemptText = attemptText(attempt),
                        seconds = pauseSeconds(attempt),
                        goals = currentGoals()
                    )
                    updateSelectedApp(app)
                    showOpenChallenge.value = true
                }
                TryOpenAppResult.Launch -> {
                    if (launchAppUseCase(app, onAppOpened)) {
                        onAppLaunched(app)

                        if (overrideChallenge) {
                            showOpenChallenge.value = false
                        }
                    }
                }
            }
        }
    }

    val widgetOffset = widgetSettingsRepository.widgetOffset
    val widgetHeight = widgetSettingsRepository.widgetHeight
    val widgetWidth = widgetSettingsRepository.widgetWidth
    val widgetId = widgetSettingsRepository.widgetId

    val homeAlignment = appearanceRepository.homeAlignment.map { alignment ->
        when (alignment) {
            "Left" -> Alignment.Start
            "Center" -> Alignment.CenterHorizontally
            else -> Alignment.End
        }
    }

    // Bottom Sheet State
    private val _showBottomSheet = MutableStateFlow(false)
    val showBottomSheet: StateFlow<Boolean> = _showBottomSheet.asStateFlow()
    fun setBottomSheetVisible(visibility: Boolean) {
        _showBottomSheet.value = visibility
    }

    // Hidden groups: one fingerprint or PIN check covers a minute, so a pause screen or a quick switch doesn't ask twice.
    // Turning the screen off ends it at once, so a phone that was locked or handed over always asks again.
    data class UnlockRequest(val app: InstalledApp, val overrideChallenge: Boolean, val onAppOpened: ((String) -> Unit)?)
    private val _unlockRequest = MutableStateFlow<UnlockRequest?>(null)
    val unlockRequest: StateFlow<UnlockRequest?> = _unlockRequest.asStateFlow()
    private var unlockedUntil = 0L
    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) { unlockedUntil = 0L }
    }

    init {
        ContextCompat.registerReceiver(
            context, screenOffReceiver, IntentFilter(Intent.ACTION_SCREEN_OFF), ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onCleared() {
        runCatching { getApplication<Application>().unregisterReceiver(screenOffReceiver) }
        super.onCleared()
    }

    fun onUnlockResult(success: Boolean) {
        val request = _unlockRequest.value ?: return
        _unlockRequest.value = null
        if (success) {
            unlockedUntil = SystemClock.elapsedRealtime() + 60_000L
            openApp(request.app, request.overrideChallenge, request.onAppOpened)
        }
    }

    // App groups: the long-press "Move to group" picker
    val appGroups = personalRepository.appGroups
    private val _groupPickerApp = MutableStateFlow<InstalledApp?>(null)
    val groupPickerApp: StateFlow<InstalledApp?> = _groupPickerApp.asStateFlow()
    fun dismissGroupPicker() { _groupPickerApp.value = null }

    fun moveToGroup(packageName: String, groupId: String?) {
        viewModelScope.launch {
            runCatching { personalRepository.updateAppGroups { it.assign(packageName, groupId) } }
            _groupPickerApp.value = null
        }
    }

    fun createGroupAndMove(name: String, packageName: String) {
        viewModelScope.launch {
            val id = java.util.UUID.randomUUID().toString()
            runCatching { personalRepository.updateAppGroups { it.add(id, name).assign(packageName, id) } }
            _groupPickerApp.value = null
        }
    }

    private val _bottomSheetApp = MutableStateFlow<InstalledApp?>(null)
    val bottomSheetApp: StateFlow<InstalledApp?> = _bottomSheetApp.asStateFlow()
    fun setBottomSheetApp(app: InstalledApp?) {
        _bottomSheetApp.value = app
    }

    // Bottom Sheet Actions
    val bottomSheetActions: StateFlow<List<AppAction>> = _bottomSheetApp.flatMapLatest { app ->
        if (app == null) flowOf(emptyList())
        else getAppActionsUseCase(app.packageName).map { actionTypes ->
            actionTypes.map { type ->
                when (type) {
                    AppActionType.Uninstall -> AppAction(
                        labelRes = R.string.uninstall,
                        onClick = { clickedApp ->
                            uninstallAppUseCase(clickedApp)
                            _showBottomSheet.value = false
                        }
                    )
                    is AppActionType.ToggleFavorite -> AppAction(
                        labelRes = if (type.isFavorite) R.string.rem_from_fav else R.string.add_to_fav,
                        isVisible = { it.isMainUserApp() },
                        onClick = { clickedApp ->
                            viewModelScope.launch {
                                if (type.isFavorite) {
                                    modifiedAppsRepository.removeFavourite(clickedApp.packageName)
                                } else {
                                    modifiedAppsRepository.addFavourite(clickedApp.packageName)
                                    navRouter.navigateTo(AppNavKey.Home, true)
                                }
                                _showBottomSheet.value = false
                            }
                        }
                    )
                    AppActionType.Hide -> AppAction(
                        labelRes = R.string.hide,
                        isVisible = { it.isMainUserApp() },
                        onClick = { clickedApp ->
                            viewModelScope.launch {
                                modifiedAppsRepository.setHidden(clickedApp.packageName, true)
                                _showBottomSheet.value = false
                            }
                        }
                    )
                    AppActionType.AppInfo -> AppAction(
                        labelRes = R.string.app_info,
                        onClick = { clickedApp ->
                            openAppDetailsUseCase(clickedApp)
                            _showBottomSheet.value = false
                        }
                    )
                    AppActionType.MoveToGroup -> AppAction(
                        label = "Move to group…",
                        isVisible = { it.isMainUserApp() },
                        onClick = { clickedApp ->
                            _groupPickerApp.value = clickedApp
                            _showBottomSheet.value = false
                        }
                    )
                    AppActionType.AddChallenge -> AppAction(
                        labelRes = R.string.add_open_challenge,
                        isVisible = { it.isMainUserApp() },
                        onClick = { clickedApp ->
                            viewModelScope.launch {
                                modifiedAppsRepository.setChallenge(clickedApp.packageName, true)
                                _showBottomSheet.value = false
                            }
                        }
                    )
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val shortcutActions: StateFlow<List<AppAction>> = _bottomSheetApp.map { app ->
        if (app == null || !app.isMainUserApp()) return@map emptyList()

        getAppShortcutsUseCase(app.packageName).map { shortcut ->
            AppAction(
                label = shortcut.label,
                onClick = { clickedApp ->
                    startShortcutUseCase(clickedApp.packageName, shortcut.id)
                    _showBottomSheet.value = false
                    viewModelScope.launch {
                        navRouter.navigateTo(AppNavKey.Home, true)
                    }
                }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
}
