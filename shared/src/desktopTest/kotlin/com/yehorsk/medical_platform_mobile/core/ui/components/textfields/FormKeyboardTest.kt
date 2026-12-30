package com.yehorsk.medical_platform_mobile.core.ui.components.textfields

import androidx.compose.runtime.Composable
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import com.yehorsk.medical_platform_mobile.core.domain.model.Specialization
import com.yehorsk.medical_platform_mobile.core.domain.model.User
import com.yehorsk.medical_platform_mobile.core.util.WindowLayout
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.LocalAuthScreenRoot
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthAction
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthState
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthType
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.register.RegisterScreenRoot
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.register.viewmodel.RegisterAction
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.register.viewmodel.RegisterState
import com.yehorsk.medical_platform_mobile.feature.chat.presentation.chat_detail.components.MessageBox
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.CorrectMedicalRecordScreenRoot
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectRecordAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectRecordForm
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectRecordState
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.create_medical_record.component.DetailsPane
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.create_medical_record.viewmodel.CreateRecordAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.create_medical_record.viewmodel.CreateRecordForm
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.create_medical_record.viewmodel.CreateRecordScreenState
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.ProfileScreenRoot
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.ProfileForm
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsState
import com.yehorsk.theme.AppTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

@OptIn(InternalComposeUiApi::class)
class FormKeyboardTest {

    private val actions = mutableListOf<Any>()

    @Test
    fun registrationGoesThroughEveryFieldAndSubmits() = withForm(
        width = 420,
        content = { Register(RegisterState(isEntryValid = true)) }
    ) {
        focusField(0)
        assertEquals(listOf(0, 1, 2, 3, 4, 5), walk(6))
        assertTrue(actions.isEmpty())
        press()
        assertEquals(listOf<Any>(RegisterAction.OnRegisterClicked), actions)
    }

    @Test
    fun disabledButtonIsNotPressedFromTheLastField() = withForm(
        width = 420,
        content = { Register(RegisterState(isEntryValid = false)) }
    ) {
        focusField(5)
        press()
        assertTrue(actions.isEmpty())
    }

    @Test
    fun loadingFormIsNotSubmittedAgain() = withForm(
        width = 420,
        content = { Register(RegisterState(isEntryValid = true, isLoading = true)) }
    ) {
        focusField(5)
        press()
        assertTrue(actions.isEmpty())
    }

    @Test
    fun pinIsCheckedWithEnter() = withForm(
        width = 420,
        content = {
            LocalAuthScreenRoot(
                state = LocalAuthState(
                    localAuthType = LocalAuthType.ENTER_PIN,
                    pinCode = "729416",
                    isFormValid = true
                ),
                onAction = { actions += it },
                windowLayout = WindowLayout.MOBILE_PORTRAIT
            )
        }
    ) {
        focusField(0)
        press()
        assertEquals(listOf<Any>(LocalAuthAction.OnCheckPinClicked), actions)
        assertEquals(0, focusedField())
    }

    @Test
    fun doctorProfileSkipsSpecializationAndCrossesColumns() = withForm(
        width = 1400,
        content = {
            ProfileScreenRoot(
                state = SettingsState(
                    user = User(id = "1", email = "e", firstName = "f", lastName = "l", role = "DOCTOR"),
                    form = ProfileForm(
                        firstName = "Anna",
                        lastName = "Novak",
                        title = "MUDr.",
                        phone = "111",
                        address = "Main street",
                        emergencyContactName = "Peter",
                        emergencyContactPhone = "222"
                    ),
                    specializations = listOf(Specialization("1", "Cardiology"))
                ),
                onAction = { actions += it }
            )
        }
    ) {
        focusField(0)
        val visited = List(7) { focusedText().also { if (it != "222") press() } }
        assertEquals(listOf("Anna", "Novak", "MUDr.", "111", "Main street", "Peter", "222"), visited)
        assertTrue(actions.isEmpty())
        press()
        assertEquals(listOf<Any>(SettingsAction.OnSaveDataClicked), actions)
    }

    @Test
    fun recordCorrectionGoesThroughMultilineFieldsAndSaves() = withForm(
        width = 1400,
        content = { CorrectRecord() }
    ) {
        focusField(0)
        assertEquals(listOf(0, 1, 2, 3, 4), walk(5))
        assertTrue(actions.isEmpty())
        press()
        assertEquals(listOf<Any>(CorrectRecordAction.OnSaveClicked), actions)
    }

    @Test
    fun shiftEnterAddsANewLine() = withForm(
        width = 1400,
        content = { CorrectRecord() }
    ) {
        focusField(1)
        press(shift = true)
        assertEquals(1, focusedField())
        val change = actions.single() as CorrectRecordAction.OnDiagnosisChanged
        assertTrue('\n' in change.toString())
    }

    @Test
    fun newRecordStopsAtAttachmentsInsteadOfSaving() = withForm(
        width = 700,
        content = {
            DetailsPane(
                state = CreateRecordScreenState(form = CreateRecordForm(appointmentId = "a1")),
                onAction = { actions += it }
            )
        }
    ) {
        focusField(0)
        assertEquals(listOf(0, 1, 2, 3), walk(4))
        press()
        assertEquals(-1, focusedField())
        assertTrue(nodes().any { it.config.getOrNull(SemanticsProperties.Focused) == true })
        assertFalse(CreateRecordAction.OnCreateMedicalRecordClicked in actions)
    }

    @Test
    fun chatStillSendsWithEnter() = withForm(
        width = 420,
        content = {
            MessageBox(
                message = "Hello",
                onMessageChange = { actions += it },
                isSendButtonEnabled = true,
                onSendClick = { actions += "sent" }
            )
        }
    ) {
        focusField(0)
        press()
        assertEquals(listOf<Any>("sent"), actions)
        assertEquals(0, focusedField())
        press(shift = true)
        assertTrue('\n' in actions.last().toString())
    }

    @Composable
    private fun Register(state: RegisterState) {
        RegisterScreenRoot(
            state = state,
            onAction = { actions += it },
            windowLayout = WindowLayout.MOBILE_PORTRAIT
        )
    }

    @Composable
    private fun CorrectRecord() {
        CorrectMedicalRecordScreenRoot(
            state = CorrectRecordState(
                isLoading = false,
                form = CorrectRecordForm(
                    version = 1,
                    type = MedicalRecordType.DIAGNOSIS,
                    title = "Knee pain",
                    diagnosis = "Sprain",
                    description = "Pain after running",
                    recommendations = "Rest",
                    bodyParts = emptyList()
                ),
                reason = "Wrong knee"
            ),
            onAction = { actions += it }
        )
    }

    private class Form(private val scene: ImageComposeScene) {
        private var time = 0L

        suspend fun settle() = repeat(5) {
            time += 200_000_000L
            scene.render(time)
            delay(10)
        }

        fun nodes(): List<SemanticsNode> =
            scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = true) }

        private fun fields() = nodes().filter { SemanticsActions.SetText in it.config }

        fun focusedField() = fields().indexOfFirst { it.config.getOrNull(SemanticsProperties.Focused) == true }

        fun focusedText() = fields().getOrNull(focusedField())?.config?.getOrNull(SemanticsProperties.EditableText)?.text

        suspend fun focusField(index: Int) {
            fields()[index].config[SemanticsActions.RequestFocus].action!!()
            settle()
            assertEquals(index, focusedField())
        }

        suspend fun press(shift: Boolean = false) {
            scene.sendKeyEvent(KeyEvent(Key.Enter, KeyEventType.KeyDown, isShiftPressed = shift))
            scene.sendKeyEvent(KeyEvent(Key.Enter, KeyEventType.KeyUp, isShiftPressed = shift))
            settle()
        }

        suspend fun walk(count: Int) = List(count) { step ->
            focusedField().also { if (step < count - 1) press() }
        }
    }

    private fun withForm(
        width: Int,
        content: @Composable () -> Unit,
        block: suspend Form.() -> Unit
    ) = runBlocking {
        withContext(Dispatchers.Main) {
            val scene = ImageComposeScene(width, 1800, coroutineContext = Dispatchers.Main)
            scene.setContent { AppTheme { content() } }
            val form = Form(scene)
            form.settle()
            form.block()
            scene.close()
        }
    }
}
