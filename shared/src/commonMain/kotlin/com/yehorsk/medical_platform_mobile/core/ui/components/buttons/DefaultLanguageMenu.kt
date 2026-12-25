package com.yehorsk.medical_platform_mobile.core.ui.components.buttons

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import com.yehorsk.medical_platform_mobile.util.label
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.check_24px
import medicalplatformmobile.shared.generated.resources.language
import medicalplatformmobile.shared.generated.resources.language_24px
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DefaultLanguageMenu(
    modifier: Modifier = Modifier,
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    contentColor: Color = Color.White
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        TextButton(
            onClick = { expanded = true },
            colors = ButtonDefaults.textButtonColors(contentColor = contentColor)
        ) {
            Icon(
                painter = painterResource(UiRes.drawable.language_24px),
                contentDescription = stringResource(UiRes.string.language),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(selectedLanguage.label()))
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            AppLanguage.entries.forEach { language ->
                DropdownMenuItem(
                    text = { Text(text = stringResource(language.label())) },
                    onClick = {
                        expanded = false
                        onLanguageSelected(language)
                    },
                    trailingIcon = if (language == selectedLanguage) {
                        {
                            Icon(
                                painter = painterResource(UiRes.drawable.check_24px),
                                contentDescription = null
                            )
                        }
                    } else {
                        null
                    }
                )
            }
        }
    }
}

@Preview
@Composable
private fun DefaultLanguageMenuPreview() {
    AppTheme {
        DefaultLanguageMenu(
            selectedLanguage = AppLanguage.ENGLISH,
            onLanguageSelected = {},
            contentColor = Color.Black
        )
    }
}
