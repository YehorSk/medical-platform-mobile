package com.yehorsk.medical_platform_mobile.feature.auth

import com.yehorsk.medical_platform_mobile.feature.auth.data.AuthServiceImpl
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.terms.viewmodel.TermsAction
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.terms.viewmodel.TermsViewModel
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.unused
import com.yehorsk.medical_platform_mobile.testing.userJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals

class TermsViewModelTest {

    @Test
    fun acceptingSavesItInTheSession() = runBlocking {
        val session = InMemorySession(authDto("user", "access", "refresh"))
        val acceptedUser = userJson("user").replaceFirst("{", """{"termsAccepted":true,""")
        val client = fakeClient(session) { FakeResponse(200, """{"data":$acceptedUser,"message":""}""") }
        withContext(Dispatchers.Main) {
            TermsViewModel(AuthServiceImpl(client, unused(), unused()), session)
                .onAction(TermsAction.OnAcceptClicked)
            val saved = withTimeout(5_000) {
                session.observeAuthData().first { it?.user?.termsAccepted == true }
            }
            assertEquals("refresh", saved?.refreshToken)
        }
    }
}
