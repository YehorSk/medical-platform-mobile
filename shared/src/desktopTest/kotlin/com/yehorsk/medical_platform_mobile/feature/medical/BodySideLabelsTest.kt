package com.yehorsk.medical_platform_mobile.feature.medical

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import com.yehorsk.medical_platform_mobile.core.ui.locale.ProvideAppLanguage
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyRegion
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.AnatomyPane
import com.yehorsk.theme.AppTheme
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

@OptIn(InternalComposeUiApi::class)
class BodySideLabelsTest {

    private val defaultLocale = Locale.getDefault()

    @AfterTest
    fun tearDown() = Locale.setDefault(defaultLocale)

    @Test
    fun frontViewShowsTheRightSideFirst() =
        assertEquals(listOf("Right side", "Left side"), sideLabels(BodyRegion.FRONT))

    @Test
    fun backViewShowsTheLeftSideFirst() =
        assertEquals(listOf("Left side", "Right side"), sideLabels(BodyRegion.BACK))

    private fun sideLabels(region: BodyRegion): List<String> = runBlocking {
        withContext(Dispatchers.Main) {
            val scene = ImageComposeScene(420, 900, coroutineContext = Dispatchers.Main)
            scene.setContent {
                ProvideAppLanguage(AppLanguage.ENGLISH) {
                    AppTheme {
                        AnatomyPane(
                            gender = Gender.MALE,
                            selectedRegion = region,
                            selectedParts = emptyList(),
                            onBodyPartToggled = {},
                            onRegionToggled = {}
                        )
                    }
                }
            }
            repeat(5) {
                scene.render(it * 200_000_000L)
                delay(10)
            }
            val labels = scene.semanticsOwners
                .flatMap { it.getAllSemanticsNodes(mergingEnabled = true) }
                .sortedBy { it.boundsInRoot.left }
                .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }
                .map { it.text }
                .filter { it.endsWith(" side") }
            scene.close()
            labels
        }
    }
}
