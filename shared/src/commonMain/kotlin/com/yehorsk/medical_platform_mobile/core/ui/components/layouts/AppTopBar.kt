package com.yehorsk.medical_platform_mobile.core.ui.components.layouts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.arrow_back_24px
import medicalplatformmobile.shared.generated.resources.chat
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

val AppTopBarMinHeight = 58.dp

@Composable
fun AppTopBar(
    modifier: Modifier = Modifier,
    title: String,
    onGoBackClicked: () -> Unit,
    showGoBackButton: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {}
){
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AppTopBarMinHeight)
            .background(MaterialTheme.colorScheme.primary)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showGoBackButton) {
            Icon(
                painter = painterResource(UiRes.drawable.arrow_back_24px),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .size(30.dp)
                    .padding(start = 10.dp)
                    .clickable { onGoBackClicked() }
            )
        }

        Text(
            modifier = Modifier
                .weight(1f)
                .padding(start = 10.dp),
            text = title,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge
        )

        CompositionLocalProvider(LocalContentColor provides Color.White) {
            actions()
        }
    }
}

@Preview
@Composable
fun AppTopBarPreview(){
    AppTheme {
        AppTopBar(
            title = stringResource(UiRes.string.chat),
            onGoBackClicked = {},
            showGoBackButton = true
        ) {
            Text(text = "Action")
        }
    }
}