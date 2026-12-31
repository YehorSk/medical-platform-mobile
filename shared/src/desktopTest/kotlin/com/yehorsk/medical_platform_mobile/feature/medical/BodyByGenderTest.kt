package com.yehorsk.medical_platform_mobile.feature.medical

import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.SavedStateHandle
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.feature.medical.data.service.MedicalRecordServiceImpl
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyHitRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyPart
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.FemaleBackAnatomy
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.FemaleFrontAnatomy
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.backBodyRegions
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.femaleBackBodyRegions
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.femaleFrontBodyRegions
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.frontBodyRegions
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel.MedicalRecordDetailsViewModel
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BodyByGenderTest {

    private fun genderShown(openedWith: String?, sentByServer: String?): Gender = runBlocking {
        val gender = sentByServer?.let { "\"$it\"" }
        val session = InMemorySession(authDto("user", "access", "refresh"))
        val client = fakeClient(session) {
            FakeResponse(
                200,
                """{"id":"m","title":"t","type":"VISIT","doctorId":"d","doctorName":"n","patientGender":$gender,"createdAt":"2026-12-10T10:00:00Z"}"""
            )
        }
        withContext(Dispatchers.Main) {
            val viewModel = MedicalRecordDetailsViewModel(
                medicalRecordService = MedicalRecordServiceImpl(client),
                mainLogger = SilentLogger,
                connectivityObserver = ConnectivityObserver(),
                sessionStorage = session,
                savedStateHandle = SavedStateHandle(mapOf("recordId" to "m", "patientGender" to openedWith))
            )
            withTimeout(5_000) { viewModel.uiState.first { it.record != null } }.patientGender
        }
    }

    private fun assertOwnOutlines(male: List<BodyHitRegion>, female: List<BodyHitRegion>, body: ImageVector) {
        val outlines = body.root.filterIsInstance<VectorPath>().map { it.name }
        assertTrue(outlines.containsAll(male.map { it.name }))
        assertEquals(male.map { it.part to it.region }, female.map { it.part to it.region })
        assertTrue(male.zip(female).none { (old, new) -> old.path === new.path })
    }

    @Test
    fun femaleBodyHasItsOwnOutlineForEveryPart() {
        assertOwnOutlines(frontBodyRegions, femaleFrontBodyRegions, FemaleFrontAnatomy)
        assertOwnOutlines(backBodyRegions, femaleBackBodyRegions, FemaleBackAnatomy)
    }

    private fun List<BodyHitRegion>.centerOf(part: BodyPart) = single { it.part == part }.path.getBounds().center.x

    private fun List<BodyHitRegion>.pairedParts(): List<Pair<BodyPart, BodyPart>> =
        map { it.part }
            .filter { it.name.startsWith("LEFT_") }
            .map { left -> left to BodyPart.valueOf(left.name.replace("LEFT_", "RIGHT_")) }

    @Test
    fun leftPartsAreOnTheRightOfTheFrontView() {
        for (regions in listOf(frontBodyRegions, femaleFrontBodyRegions)) {
            assertEquals(11, regions.pairedParts().size)
            regions.pairedParts().forEach { (left, right) ->
                assertTrue(regions.centerOf(left) > regions.centerOf(right), "$left")
            }
        }
    }

    @Test
    fun leftPartsAreOnTheLeftOfTheBackView() {
        for (regions in listOf(backBodyRegions, femaleBackBodyRegions)) {
            assertEquals(12, regions.pairedParts().size)
            regions.pairedParts().forEach { (left, right) ->
                assertTrue(regions.centerOf(left) < regions.centerOf(right), "$left")
            }
        }
    }

    @Test
    fun samePartIsRecognisedOnBothBodies() {
        assertTrue(frontBodyRegions.zip(femaleFrontBodyRegions).all { (male, female) -> male.isSamePartAs(female) })
        assertTrue(frontBodyRegions.none { front -> backBodyRegions.any { it.isSamePartAs(front) } })
    }

    @Test
    fun genderFromTheAppointmentIsUsedWhenTheServerSendsNone() {
        assertEquals(Gender.FEMALE, genderShown(openedWith = "FEMALE", sentByServer = null))
    }

    @Test
    fun genderFromTheServerIsUsedFirst() {
        assertEquals(Gender.FEMALE, genderShown(openedWith = null, sentByServer = "FEMALE"))
        assertEquals(Gender.MALE, genderShown(openedWith = "FEMALE", sentByServer = "MALE"))
    }

    @Test
    fun missingGenderIsUnknown() {
        assertEquals(Gender.UNKNOWN, genderShown(openedWith = null, sentByServer = null))
    }
}
