package com.yehorsk.medical_platform_mobile.core.ui.components.other

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.likiatra_logo
import org.jetbrains.compose.resources.painterResource

@Composable
fun DefaultAppLogo(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp
) {
    Image(
        painter = painterResource(UiRes.drawable.likiatra_logo),
        contentDescription = null,
        modifier = modifier.size(size)
    )
}

@Preview
@Composable
private fun DefaultAppLogoPreview() {
    AppTheme {
        DefaultAppLogo()
    }
}
