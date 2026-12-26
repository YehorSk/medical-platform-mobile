package com.yehorsk.medical_platform_mobile.feature.settings.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.arrow_forward_ios_24px
import org.jetbrains.compose.resources.painterResource

@Composable
fun SettingsListItem(
    modifier: Modifier = Modifier,
    text: String,
    icon: Painter,
    isDestructive: Boolean = false,
    onClick: () -> Unit
){
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ){
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isDestructive) colors.errorContainer else colors.surfaceContainerHighest),
            contentAlignment = Alignment.Center
        ){
            Icon(
                painter = icon,
                contentDescription = null,
                tint = if (isDestructive) colors.onErrorContainer else colors.primary,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            modifier = Modifier.weight(1f),
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = if (isDestructive) colors.error else colors.onSurface
        )
        if (!isDestructive) {
            Icon(
                painter = painterResource(UiRes.drawable.arrow_forward_ios_24px),
                contentDescription = null,
                tint = colors.outline,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
