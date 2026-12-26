package com.yehorsk.medical_platform_mobile.core.ui.components.textfields

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.AnnotatedString
import com.yehorsk.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DefaultOtpFieldTest {

    private var value by mutableStateOf("")

    @Test
    fun pastedCodeKeepsOnlyTheFirstSixDigits() = withField(isMasked = false) { field ->
        enter(field(), "Code: 482 913-77")
        assertEquals("482913", value)
        enter(field(), "5")
        assertEquals("482913", value)
    }

    @Test
    fun maskedDigitsAreHiddenFromScreenReaders() = withField(isMasked = true) { field ->
        enter(field(), "729416")
        assertEquals("729416", value)
        assertTrue(field().config.contains(SemanticsProperties.Password))
        val spoken = field().config.getOrNull(SemanticsProperties.EditableText)?.text.orEmpty()
        assertFalse(spoken.any(Char::isDigit))
    }

    private fun enter(field: SemanticsNode, text: String) {
        field.config[SemanticsActions.InsertTextAtCursor].action!!(AnnotatedString(text))
    }

    private fun withField(isMasked: Boolean, test: (() -> SemanticsNode) -> Unit) = runBlocking {
        withContext(Dispatchers.Main) {
            val scene = ImageComposeScene(400, 200, coroutineContext = Dispatchers.Main)
            scene.setContent {
                AppTheme {
                    DefaultOtpField(value = value, header = "PIN", onValueChange = { value = it }, isMasked = isMasked)
                }
            }
            var time = 0L
            test {
                repeat(3) { scene.render(time.also { time += 16_000_000L }) }
                scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = true) }
                    .single { SemanticsActions.SetText in it.config }
            }
            scene.close()
        }
    }
}
