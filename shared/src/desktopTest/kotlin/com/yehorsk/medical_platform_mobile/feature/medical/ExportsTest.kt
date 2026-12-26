package com.yehorsk.medical_platform_mobile.feature.medical

import com.yehorsk.medical_platform_mobile.feature.medical.data.service.MedicalRecordServiceImpl
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportStatus
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.dataOrFail
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class ExportsTest {

    @Test
    fun listLoadsWithAnExpiredExport() = runBlocking {
        val export = """{"id":"1","status":"EXPIRED","medicalRecordId":"m","createdAt":"2026-12-10T10:00:00Z"}"""
        val service = MedicalRecordServiceImpl(
            fakeClient(InMemorySession(authDto("user", "access", "refresh"))) {
                FakeResponse(200, """{"data":{"content":[$export],"page":0,"size":20,"hasNext":false},"message":""}""")
            }
        )
        val page = service.getMyExports(page = 0, size = 20).dataOrFail()
        assertEquals(listOf(ExportStatus.EXPIRED), page.content.map { it.status })
    }
}
