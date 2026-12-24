package com.eightharsh.eightharsh.feature.onboarding

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.ui.composables.SheetHeader

/**
 * Every setup step uses the same header as the launcher's settings sheets (big title, divider,
 * short explanation), so setup looks like the rest of eight instead of a separate app.
 */
@Composable
fun OnboardingPage(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Column(
        modifier
            .fillMaxSize()
            .widthIn(max = 520.dp)
            .padding(horizontal = 30.dp)
            .verticalScroll(rememberScrollState())
    ) {
        SheetHeader(title = title, description = description)
        Spacer(Modifier.height(8.dp))
        content()
        Spacer(Modifier.height(24.dp))
    }
}
