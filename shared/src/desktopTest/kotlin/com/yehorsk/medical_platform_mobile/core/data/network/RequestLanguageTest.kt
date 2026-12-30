package com.yehorsk.medical_platform_mobile.core.data.network

import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import com.yehorsk.medical_platform_mobile.core.ui.locale.toLocale
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.authJson
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.testing.token
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import java.util.Collections
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RequestLanguageTest {

    private val language = MutableStateFlow(AppLanguage.UKRAINIAN)
    private val sent = Collections.synchronizedList(mutableListOf<Pair<String, List<String>>>())

    private val client = fakeClient(
        session = InMemorySession(authDto("user", "expired", "refresh")),
        language = language
    ) { request ->
        sent += request.path to request.headers("Accept-Language")
        when {
            request.path == "/auth/refresh" -> FakeResponse(200, authJson("user", "access", "refresh2"))
            request.token == "access" -> FakeResponse(200)
            else -> FakeResponse(401)
        }
    }

    @Test
    fun chosenLanguageIsSentAlsoWithRefreshAndRetry() = runBlocking {
        client.get("http://localhost/api/test")
        assertEquals(
            listOf("/test" to listOf("uk"), "/auth/refresh" to listOf("uk"), "/test" to listOf("uk")),
            sent.toList()
        )
    }

    @Test
    fun switchedLanguageIsUsedByTheNextRequest() = runBlocking {
        client.get("http://localhost/api/test")
        language.value = AppLanguage.SLOVAK
        client.get("http://localhost/api/test")
        assertEquals("/test" to listOf("sk"), sent.last())
    }

    @Test
    fun fileUploadSendsTheLanguage() = runBlocking {
        client.post("http://localhost/api/files") {
            setBody(MultiPartFormDataContent(formData { append("data", "text") }))
        }
        assertEquals("/files" to listOf("uk"), sent.last())
    }

    @Test
    fun chatConnectionSendsTheLanguage(): Unit = runBlocking {
        assertFailsWith<SocketAuthException.Rejected> { client.openChatSocket("expired") }
        assertEquals(setOf("/ws/chat" to listOf("uk")), sent.toSet())
    }

    @Test
    fun systemLanguageIsSentWhenNothingIsChosen() = runBlocking {
        language.value = AppLanguage.SYSTEM
        client.get("http://localhost/api/test")
        assertEquals("/test" to listOf(AppLanguage.SYSTEM.toLocale().language), sent.last())
    }
}
