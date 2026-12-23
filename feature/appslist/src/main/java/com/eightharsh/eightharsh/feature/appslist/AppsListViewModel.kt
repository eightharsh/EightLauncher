package com.eightharsh.eightharsh.feature.appslist

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.ui.Alignment
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eightharsh.eightharsh.core.common.formatScreenTime
import com.eightharsh.eightharsh.core.domain.repository.db.ScreenTimeRepository
import com.eightharsh.eightharsh.core.domain.repository.settings.*
import com.eightharsh.eightharsh.core.domain.search.AppSearchResult
import com.eightharsh.eightharsh.core.domain.search.SearchAppsUseCase
import com.eightharsh.eightharsh.core.model.InstalledApp
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import com.eightharsh.eightharsh.core.domain.personal.AppSection
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppListItem(
    val app: InstalledApp,
    val formattedTime: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AppsListViewModel @Inject constructor(
    appearanceRepository: AppearanceRepository,
    searchSettingsRepository: SearchSettingsRepository,
    screenTimeSettingsRepository: ScreenTimeSettingsRepository,
    searchAppsUseCase: SearchAppsUseCase,
    screenTimeRepository: ScreenTimeRepository,
    private val personalRepository: com.eightharsh.eightharsh.core.domain.personal.PersonalRepository,
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: Context
) : ViewModel() {
    // Settings
    val showScreenTimeApp = screenTimeSettingsRepository.showScreenTimeApp
    val appsAlignment = appearanceRepository.appsAlignment.map { alignment ->
        when (alignment) {
            "Left" -> Alignment.Start
            "Center" -> Alignment.CenterHorizontally
            else -> Alignment.End
        }
    }
    val showSearchBox = searchSettingsRepository.showSearchBox
    val searchAutoOpen = searchSettingsRepository.searchAutoOpen
    val automaticallyOpenAppsInSearch = searchSettingsRepository.automaticallyOpenAppsInSearch
    val hiddenAppsInSearch = searchSettingsRepository.showHiddenAppsInSearch
    val showWallpaper = appearanceRepository.showWallpaper

    // Search
    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()
    private val _searchExpanded = MutableStateFlow(false)
    val searchExpanded: StateFlow<Boolean> = _searchExpanded.asStateFlow()
    fun onSearchTextChanged(query: String) {
        if (_searchExpanded.value) {
            _searchText.value = query
        }
    }
    fun onSearchExpandedChanged(expanded: Boolean) {
        _searchExpanded.value = expanded
        if (!_searchExpanded.value) {
            _searchText.value = ""
        }
    }

    // Apps
    val searchResults: StateFlow<AppSearchResult> = combine(
        searchAppsUseCase(_searchText, hiddenAppsInSearch),
        personalRepository.focusSession,
        personalRepository.appGroups
    ) { results, focus, groups ->
        // Hidden-group apps only turn up once the search is a few letters long
        val hidden = groups.hiddenFromSearch(results.query)
        results.copy(apps = results.apps.filterNot { it.packageName in focus?.packages.orEmpty() || it.packageName in hidden })
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSearchResult("", emptyList())
        )

    private fun getToday(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // Follow the system clock instead of sleeping until midnight, so manual time and time-zone changes are caught too
    private val todayFlow: Flow<String> = callbackFlow {
        trySend(getToday())
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                trySend(getToday())
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        awaitClose { context.unregisterReceiver(receiver) }
    }.distinctUntilChanged()

    private val todayUsageMap: Flow<Map<String, Long>> = todayFlow.flatMapLatest { today ->
        screenTimeRepository.getScreenTimeListSortedFlow(today).map { list ->
            list.associate { it.packageName to it.totalTime }
        }
    }

    // Combined UI Model list to avoid LazyColumn recomposition explosion
    val appListItems: StateFlow<List<AppListItem>> = combine(
        searchResults,
        showScreenTimeApp,
        todayUsageMap
    ) { result, showScreenTime, usageMap ->
        result.apps.map { app ->
            val formattedTime = if (showScreenTime) {
                val time = usageMap[app.packageName] ?: 0L
                formatScreenTime(time)
            } else {
                null
            }
            AppListItem(
                app = app,
                formattedTime = formattedTime
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    /**
     * The list split into the user's groups, with Other last. While searching, or before any group exists,
     * it is one untitled section so the list behaves exactly as before.
     * With groups, these are the tabs (see [AppGroups.tabs]); [selectedTab] is the open one, falling back to the first.
     */
    val appSections: StateFlow<List<AppSection<AppListItem>>> = combine(
        appListItems,
        personalRepository.appGroups,
        _searchText
    ) { items, groups, query ->
        if (query.isNotBlank()) listOf(AppSection("", "", false, items))
        else groups.tabs(items) { it.app.packageName }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Kept while the launcher runs, so a short tab like "Study" stays the list you come back to
    private val _selectedTab = MutableStateFlow("")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()
    fun selectTab(id: String) { _selectedTab.value = id }
}
