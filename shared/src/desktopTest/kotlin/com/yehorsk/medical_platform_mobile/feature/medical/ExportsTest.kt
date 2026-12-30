package com.yehorsk.medical_platform_mobile.feature.medical

import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.feature.medical.data.service.MedicalRecordServiceImpl
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportStatus
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.viewmodel.ExportsAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.viewmodel.ExportsViewModel
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.dataOrFail
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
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

    @Test
    fun nextPageSkipsNothingAfterAnExportIsDeleted() = runBlocking {
        val stored = (1..25).map { "$it" }.toMutableList()
        val service = MedicalRecordServiceImpl(
            fakeClient(InMemorySession(authDto("user", "access", "refresh"))) { request ->
                val page = request.url.queryParameter("page")!!.toInt()
                val content = stored.drop(page * 20).take(20).joinToString { id ->
                    """{"id":"$id","status":"READY","medicalRecordId":"m","createdAt":"2026-12-10T10:00:00Z"}"""
                }
                val hasNext = stored.size > (page + 1) * 20
                FakeResponse(200, """{"data":{"content":[$content],"page":$page,"size":20,"hasNext":$hasNext},"message":""}""")
            }
        )
        withContext(Dispatchers.Main) {
            val viewModel = ExportsViewModel(service, SilentLogger, ConnectivityObserver())
            val collecting = launch { viewModel.uiState.collect {} }
            withTimeout(10_000) { viewModel.uiState.first { it.exports.size == 20 && !it.isLoading } }

            stored.remove("1")
            viewModel.onAction(ExportsAction.OnExportDeleted("1"))
            withTimeout(10_000) {
                while (viewModel.uiState.value.hasNext) {
                    viewModel.onAction(ExportsAction.OnLoadMore)
                    delay(20)
                }
            }

            assertEquals(stored.toSet(), viewModel.uiState.value.exports.map { it.id }.toSet())
            assertEquals(stored.size, viewModel.uiState.value.exports.size)
            collecting.cancel()
        }
    }
}
