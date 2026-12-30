package com.yehorsk.medical_platform_mobile.feature.medical

import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.feature.medical.data.service.MedicalRecordServiceImpl
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyPart
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyPartSelection
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordCorrection
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordStatus
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordsFilter
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.bodyText
import com.yehorsk.medical_platform_mobile.testing.dataOrFail
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class MedicalRecordCorrectionTest {

    private var response = FakeResponse(200)
    private var request = ""
    private var body = ""

    private val service = MedicalRecordServiceImpl(
        fakeClient(InMemorySession(authDto("d", "access", "refresh"))) {
            request = "${it.method} ${it.path}"
            body = it.bodyText
            response
        }
    )

    private val correction = MedicalRecordCorrection(
        title = " Knee ",
        type = MedicalRecordType.DIAGNOSIS,
        diagnosis = "Sprain",
        description = "",
        recommendations = "",
        bodyParts = setOf(BodyPartSelection(BodyPart.LEFT_KNEE, BodyRegion.FRONT)),
        reason = " Wrong knee ",
        expectedVersion = 3
    )

    private val stateJson =
        """{"data":{"id":"m","version":4,"status":"ACTIVE","correctedAt":"2026-12-30T10:00:00Z"},"message":"done"}"""

    @Test
    fun correctionSendsEveryFieldEvenWhenEmpty() = runBlocking {
        response = FakeResponse(200, stateJson)
        assertEquals("done", service.correctMedicalRecord("m", correction).dataOrFail())
        assertEquals("PUT /medical-records/m", request)
        assertEquals(
            Json.parseToJsonElement(
                """{"title":"Knee","type":"DIAGNOSIS","diagnosis":"Sprain","description":"","recommendations":"",
                "bodyParts":[{"bodyPart":"LEFT_KNEE","bodyRegion":"FRONT"}],"reason":"Wrong knee","expectedVersion":3}"""
            ),
            Json.parseToJsonElement(body)
        )
    }

    @Test
    fun errorMarkSendsReasonAndVersion() = runBlocking {
        response = FakeResponse(200, stateJson)
        assertEquals("done", service.markEnteredInError("m", " Wrong patient ", 2).dataOrFail())
        assertEquals("POST /medical-records/m/entered-in-error", request)
        assertEquals(
            Json.parseToJsonElement("""{"reason":"Wrong patient","expectedVersion":2}"""),
            Json.parseToJsonElement(body)
        )
    }

    @Test
    fun detailsShowCorrectionAndErrorMark() = runBlocking {
        response = FakeResponse(
            200,
            """{"id":"m","title":"t","type":"VISIT","doctorId":"d","doctorName":"n","createdAt":"2026-12-10T10:00:00Z",
            "updatedAt":"2026-12-10T10:00:00Z","version":2,"status":"ENTERED_IN_ERROR","correctedAt":"2026-12-11T10:00:00Z",
            "correctionReason":"typo","enteredInErrorAt":"2026-12-12T10:00:00Z","errorReason":"wrong patient"}"""
        )
        val record = service.getMedicalRecord("m").dataOrFail()
        assertEquals(2, record.version)
        assertEquals(MedicalRecordStatus.ENTERED_IN_ERROR, record.status)
        assertEquals(Instant.parse("2026-12-11T10:00:00Z"), record.correctedAt)
        assertEquals("typo", record.correctionReason)
        assertEquals(Instant.parse("2026-12-12T10:00:00Z"), record.enteredInErrorAt)
        assertEquals("wrong patient", record.errorReason)
    }

    @Test
    fun listAsksForWithdrawnRecordsOnlyWhenChosen() = runBlocking {
        response = FakeResponse(
            200,
            """{"content":[
            {"id":"1","title":"t","type":"VISIT","doctorId":"d","doctorName":"n","createdAt":"2026-12-10T10:00:00Z","status":"ENTERED_IN_ERROR","correctedAt":null},
            {"id":"2","title":"t","type":"VISIT","doctorId":"d","doctorName":"n","createdAt":"2026-12-10T10:00:00Z","status":"SOMETHING_NEW","correctedAt":"2026-12-11T10:00:00Z"}
            ],"page":0,"size":20,"hasNext":false,"totalElements":2,"totalPages":1}"""
        )
        val filter = MedicalRecordsFilter(includeEnteredInError = true)
        val records = service.searchMedicalRecords(filter, null, 0, 20).dataOrFail().content
        assertTrue(filter.isActive)
        assertTrue("\"includeEnteredInError\":true" in body)
        assertEquals(
            listOf(MedicalRecordStatus.ENTERED_IN_ERROR, MedicalRecordStatus.UNKNOWN),
            records.map { it.status }
        )
        assertNull(records.first().correctedAt)
        service.searchMedicalRecords(MedicalRecordsFilter(), null, 0, 20)
        assertTrue("\"includeEnteredInError\":false" in body)
    }

    @Test
    fun historyAndOldVersionAreRead() = runBlocking {
        val first = """{"number":1,"current":false,"createdAt":"2026-12-10T10:00:00Z","doctorId":"d","doctorName":"n","reason":null}"""
        val second = """{"number":2,"current":true,"createdAt":"2026-12-11T10:00:00Z","doctorId":"d","doctorName":"n","reason":"typo"}"""
        response = FakeResponse(200, """{"data":[$second,$first],"message":""}""")
        val versions = service.getMedicalRecordVersions("m").dataOrFail()
        assertEquals("GET /medical-records/m/versions", request)
        assertEquals(listOf(2 to "typo", 1 to null), versions.map { it.number to it.reason })
        assertTrue(versions.first().isCurrent)

        response = FakeResponse(
            200,
            """{"data":{"version":$first,"title":"old","type":"VISIT","diagnosis":"x","description":"","recommendations":"",
            "bodyParts":[{"bodyPart":"LEFT_KNEE","bodyRegion":"FRONT"}]},"message":""}"""
        )
        val old = service.getMedicalRecordVersion("m", 1).dataOrFail()
        assertEquals("GET /medical-records/m/versions/1", request)
        assertEquals("old", old.title)
        assertFalse(old.version.isCurrent)
        assertEquals(listOf(BodyPartSelection(BodyPart.LEFT_KNEE, BodyRegion.FRONT)), old.bodyParts)
    }

    @Test
    fun serverErrorsHaveTheirOwnMessages() = runBlocking {
        val expected = mapOf(
            FakeResponse(409, """{"errorCode":"MEDICAL_RECORD_VERSION_CONFLICT","message":""}""") to
                    DataError.Remote.Status.MEDICAL_RECORD_VERSION_CONFLICT,
            FakeResponse(409, """{"errorCode":"MEDICAL_RECORD_ENTERED_IN_ERROR","message":""}""") to
                    DataError.Remote.Status.MEDICAL_RECORD_ENTERED_IN_ERROR,
            FakeResponse(400, """{"errorCode":"MEDICAL_RECORD_NOT_CHANGED","message":""}""") to
                    DataError.Remote.Status.MEDICAL_RECORD_NOT_CHANGED,
            FakeResponse(409, """{"errorCode":"MEDICAL_RECORD_ALREADY_EXISTS","message":""}""") to
                    DataError.Remote.Status.CONFLICT
        )
        expected.forEach { (fake, error) ->
            response = fake
            assertEquals(Result.Failure(error), service.correctMedicalRecord("m", correction))
        }
    }
}
