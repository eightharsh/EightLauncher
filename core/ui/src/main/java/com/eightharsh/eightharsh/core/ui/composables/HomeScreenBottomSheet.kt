package com.eightharsh.eightharsh.core.ui.composables

import com.eightharsh.eightharsh.core.ui.utils.pressDim
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eightharsh.eightharsh.core.model.InstalledApp
import com.eightharsh.eightharsh.core.model.AppAction

/**
 * Bottom Sheet home screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenBottomSheet(
    modifier: Modifier = Modifier,
    app: InstalledApp,
    actions: List<AppAction>,
    onDismissRequest: () -> Unit,
    sheetState: SheetState? = null,
    shortcutActions: List<AppAction> = listOf()
) {
    val screenHeight = LocalWindowInfo.current.containerDpSize.height

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        // Opens straight to its full (content) height, so one Back always closes it. With a half-height
        // stop in between, Back on a scrolled-up menu only shrank it and needed a second press.
        sheetState = sheetState ?: rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier
                .heightIn(max = screenHeight * 0.8f)
                .fillMaxWidth()
                .padding(25.dp, 25.dp, 25.dp, 0.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header: the app's name only, like everywhere else in eight (no icon)
            Text(
                app.displayName,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 32.sp,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() }
            )
            HorizontalDivider(Modifier.padding(vertical = 15.dp))

            // Actions
            // eight's own actions first (what this menu is for), then the app's shortcuts
            Column(Modifier.padding(bottom = 50.dp)) {
                actions.filter { it.isVisible(app) }.forEach { action ->
                    AppActionItem(action, app)
                }

                val shortcuts = shortcutActions.filter { it.isVisible(app) }
                if (shortcuts.isNotEmpty()) {
                    HorizontalDivider(Modifier.padding(vertical = 15.dp))
                    shortcuts.forEach { action ->
                        AppActionItem(action, app)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppActionItem(action: AppAction, app: InstalledApp) {
    val label = action.label ?: action.labelRes?.let { stringResource(it) } ?: ""
    BottomSheetAction(label) { action.onClick(app) }
}

@Composable
fun BottomSheetAction(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        modifier = Modifier
            .padding(vertical = 10.dp)
            .pressDim(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick),
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.bodyMedium
    )
}