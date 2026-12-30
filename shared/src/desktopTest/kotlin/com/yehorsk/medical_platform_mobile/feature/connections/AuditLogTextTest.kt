package com.yehorsk.medical_platform_mobile.feature.connections

import androidx.compose.ui.ImageComposeScene
import com.yehorsk.medical_platform_mobile.core.domain.model.AuditLogOutcome
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.AuditLog
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.AuditLogAction
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.AuditLogActor
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.AuditLogActorRole
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.AuditLogSubject
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.data_access.common.actionLabel
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.data_access.common.title
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AuditLogTextTest {

    private val defaultLocale = Locale.getDefault()

    @BeforeTest
    fun setUp() = Locale.setDefault(Locale.ENGLISH)

    @AfterTest
    fun tearDown() = Locale.setDefault(defaultLocale)

    private fun texts(
        action: AuditLogAction,
        outcome: AuditLogOutcome = AuditLogOutcome.SUCCESS,
        subject: AuditLogSubject = AuditLogSubject.MEDICAL_RECORD
    ): Pair<String, String> = runBlocking {
        withContext(Dispatchers.Main) {
            val log = AuditLog("1", action, subject, outcome, null, AuditLogActor("d", "d", "Anna", AuditLogActorRole.DOCTOR))
            var texts = "" to ""
            val scene = ImageComposeScene(100, 100, coroutineContext = Dispatchers.Main) {
                texts = log.title() to log.actionLabel()
            }
            scene.render()
            scene.close()
            texts
        }
    }

    @Test
    fun recordChangesAreNotCalledViewing() {
        assertEquals("Anna viewed your medical records" to "Viewing", texts(AuditLogAction.READ))
        assertEquals("Anna created a medical record for you" to "Creating", texts(AuditLogAction.CREATE))
        assertEquals("Anna corrected your medical record" to "Changing", texts(AuditLogAction.UPDATE))
        assertEquals(
            "Anna marked your medical record as entered in error" to "Marking as entered in error",
            texts(AuditLogAction.DELETE)
        )
    }

    @Test
    fun refusedAndFailedRecordChangesAreNamed() {
        listOf(AuditLogOutcome.DENIED, AuditLogOutcome.FAILED).forEach { outcome ->
            assertEquals("Anna tried to view your medical records", texts(AuditLogAction.READ, outcome).first)
            assertEquals("Anna tried to create a medical record for you", texts(AuditLogAction.CREATE, outcome).first)
            assertEquals("Anna tried to correct your medical record", texts(AuditLogAction.UPDATE, outcome).first)
            assertEquals(
                "Anna tried to mark your medical record as entered in error",
                texts(AuditLogAction.DELETE, outcome).first
            )
        }
    }

    @Test
    fun deletedPdfIsStillCalledDeleting() {
        assertEquals(
            "Anna deleted a PDF of your medical record" to "Deleting",
            texts(AuditLogAction.DELETE, subject = AuditLogSubject.PDF_EXPORT)
        )
    }
}
