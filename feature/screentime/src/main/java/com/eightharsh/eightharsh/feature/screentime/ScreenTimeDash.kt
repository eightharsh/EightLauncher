package com.eightharsh.eightharsh.feature.screentime

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.eightharsh.eightharsh.core.common.formatScreenTime
import com.eightharsh.eightharsh.core.model.AppUsageUiModel
import com.eightharsh.eightharsh.core.theme.EightAlpha
import com.eightharsh.eightharsh.core.ui.R

/**
 * Today's screen time as plain text, in the same type, colours and spacing as Home: the total, yesterday's
 * total for context, then each app with a thin line showing its share. No cards, no red and green, no
 * targets to beat — just what happened.
 */
@Composable
fun ScreenTimeDashboard(
    screenTimeViewModel: ScreenTimeViewModel = hiltViewModel(LocalActivity.current as ComponentActivity)
) {
    val todayUsage by screenTimeViewModel.totalUsage.collectAsState()
    val yesterdayUsage by screenTimeViewModel.yesterdayTotalUsage.collectAsState()
    val apps by screenTimeViewModel.appUsageUiList.collectAsState()
    val color = MaterialTheme.colorScheme.primary

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 30.dp)
            .widthIn(max = 520.dp)
    ) {
        Spacer(Modifier.height(90.dp))

        Label("Today")
        Text(
            text = formatScreenTime(todayUsage),
            color = color,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 48.sp, lineHeight = 52.sp),
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 2.dp)
        )
        if (yesterdayUsage > 0) {
            Text(
                text = "Yesterday ${formatScreenTime(yesterdayUsage)}",
                color = color,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .alpha(EightAlpha.SECONDARY)
            )
        }

        Spacer(Modifier.height(40.dp))
        Label("Apps")
        Spacer(Modifier.height(4.dp))

        if (apps.isEmpty()) {
            Text(
                text = stringResource(R.string.no_apps_used),
                color = color,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .alpha(EightAlpha.SECONDARY)
            )
        } else {
            val longest = apps.maxOf { it.totalTime }.coerceAtLeast(1L)
            apps.forEach { app -> AppUsageRow(app, share = app.totalTime.toFloat() / longest) }
        }

        Spacer(Modifier.height(90.dp))
    }
}

@Composable
private fun Label(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier
            .alpha(EightAlpha.SECONDARY)
            .semantics { heading() }
    )
}

/** Name and time on one line, with a 2 dp line under it (the same line as the life clock) for its share. */
@Composable
private fun AppUsageRow(app: AppUsageUiModel, share: Float) {
    val color = MaterialTheme.colorScheme.primary
    val time = if (app.totalTime >= 60_000) formatScreenTime(app.totalTime) else "<1m"
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .clearAndSetSemantics { contentDescription = "${app.appName}, $time" }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = app.appName,
                color = color,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = time,
                color = color,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .padding(start = 16.dp)
                    .alpha(EightAlpha.SECONDARY)
            )
        }
        Box(
            Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
                .height(2.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(color.copy(alpha = EightAlpha.TRACK))
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(share.coerceIn(0.02f, 1f))
                    .background(color.copy(alpha = EightAlpha.SOFT))
            )
        }
    }
}
