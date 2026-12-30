package com.yehorsk.medical_platform_mobile.core.ui.components.textfields

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yehorsk.theme.AppTheme

private const val OTP_LENGTH = 6

private val HiddenSelectionColors = TextSelectionColors(
    handleColor = Color.Transparent,
    backgroundColor = Color.Transparent
)

@Composable
fun DefaultOtpField(
    modifier: Modifier = Modifier,
    value: String,
    header: String,
    onValueChange: (String) -> Unit,
    isMasked: Boolean = false,
    error: String = "",
    onDone: () -> Unit = {},
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Column(modifier = modifier) {
        Text(header, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))

        CompositionLocalProvider(LocalTextSelectionColors provides HiddenSelectionColors) {
            BasicTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { if (error.isNotBlank()) error(error) },
                value = TextFieldValue(text = value, selection = TextRange(value.length)),
                onValueChange = { input ->
                    val digits = input.text.filter { it in '0'..'9' }.take(OTP_LENGTH)
                    if (digits != value) onValueChange(digits)
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (isMasked) KeyboardType.NumberPassword else KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onDone() }),
                visualTransformation = if (isMasked) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                singleLine = true,
                interactionSource = interactionSource,
                cursorBrush = SolidColor(Color.Transparent),
                decorationBox = { innerTextField ->
                    Box {
                        Box(modifier = Modifier.matchParentSize().alpha(0f)) {
                            innerTextField()
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clearAndSetSemantics {},
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val activeIndex = value.length.coerceAtMost(OTP_LENGTH - 1)
                            repeat(OTP_LENGTH) { index ->
                                OtpBlock(
                                    modifier = Modifier.weight(1f),
                                    digit = value.getOrNull(index),
                                    isMasked = isMasked,
                                    isActive = isFocused && index == activeIndex,
                                    isError = error.isNotBlank()
                                )
                            }
                        }
                    }
                }
            )
        }

        if (error.isNotBlank()) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun OtpBlock(
    modifier: Modifier = Modifier,
    digit: Char?,
    isMasked: Boolean,
    isActive: Boolean,
    isError: Boolean
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .height(56.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, shape)
            .border(
                width = 2.dp,
                color = when {
                    isActive -> MaterialTheme.colorScheme.primary
                    isError -> MaterialTheme.colorScheme.error
                    else -> Color.Transparent
                },
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (digit != null) {
            Text(
                text = if (isMasked) "•" else digit.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Preview
@Composable
private fun DefaultOtpFieldPreview() {
    AppTheme {
        DefaultOtpField(
            value = "1234",
            header = "Enter 6-digit verification code",
            onValueChange = {}
        )
    }
}

@Preview
@Composable
private fun DefaultOtpFieldMaskedErrorPreview() {
    AppTheme {
        DefaultOtpField(
            value = "123",
            header = "PIN",
            onValueChange = {},
            isMasked = true,
            error = "Incorrect PIN"
        )
    }
}
