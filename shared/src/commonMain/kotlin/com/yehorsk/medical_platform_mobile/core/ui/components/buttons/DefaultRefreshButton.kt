package com.yehorsk.medical_platform_mobile.core.ui.components.buttons

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.refresh
import org.jetbrains.compose.resources.stringResource

@Composable
fun DefaultRefreshButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isRefreshing: Boolean = false
) {
    if (isRefreshing) {
        CircularProgressIndicator(
            modifier = modifier
                .padding(12.dp)
                .size(24.dp),
            strokeWidth = 2.dp
        )
    } else {
        IconButton(
            modifier = modifier,
            enabled = enabled,
            onClick = onClick
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = stringResource(UiRes.string.refresh)
            )
        }
    }
}

@Preview
@Composable
private fun DefaultRefreshButtonPreview() {
    AppTheme {
        Row {
            DefaultRefreshButton(onClick = {})
            DefaultRefreshButton(onClick = {}, isRefreshing = true)
        }
    }
}
