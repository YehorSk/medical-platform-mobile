package com.yehorsk.medical_platform_mobile.feature.medical.presentation.common

import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.FemaleBackAnatomy
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.FemaleFrontAnatomy
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.femaleBackBodyRegions
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.femaleFrontBodyRegions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyHitRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyRegion
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.BackAnatomy
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.BodyMap
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.FrontAnatomy
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.backBodyRegions
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.frontBodyRegions
import kotlin.collections.forEach
import medicalplatformmobile.shared.generated.resources.anatomy_left_side
import medicalplatformmobile.shared.generated.resources.anatomy_right_side
import medicalplatformmobile.shared.generated.resources.body_region_front_short
import medicalplatformmobile.shared.generated.resources.body_region_back_short
import medicalplatformmobile.shared.generated.resources.UiRes
import org.jetbrains.compose.resources.stringResource

private const val SIDE_LABEL_WIDTH = 0.4f

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnatomyPane(
    gender: Gender,
    selectedRegion: BodyRegion,
    selectedParts: List<BodyHitRegion>,
    onBodyPartToggled: (BodyHitRegion) -> Unit,
    onRegionToggled: (BodyRegion) -> Unit,
    modifier: Modifier = Modifier,
) {
    val windowInfo = LocalWindowInfo.current
    val density = LocalDensity.current
    val diagramHeight = remember(windowInfo.containerSize, density) {
        with(density) { (windowInfo.containerSize.height * 0.7f).toDp() }
    }.coerceAtMost(600.dp)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ViewAnatomyTabs(
            modifier = Modifier.padding(bottom = 8.dp),
            selectedRegion = selectedRegion,
            onRegionSelected = { onRegionToggled(it) }
        )

        val isFemale = gender == Gender.FEMALE
        val (regions, bodyVector) = when (selectedRegion) {
            BodyRegion.FRONT ->
                if (isFemale) Pair(femaleFrontBodyRegions, FemaleFrontAnatomy)
                else Pair(frontBodyRegions, FrontAnatomy)
            BodyRegion.BACK ->
                if (isFemale) Pair(femaleBackBodyRegions, FemaleBackAnatomy)
                else Pair(backBodyRegions, BackAnatomy)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(diagramHeight)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            BodyMap(
                regions = regions,
                bodyVector = bodyVector,
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(
                        bodyVector.viewportWidth / bodyVector.viewportHeight,
                        matchHeightConstraintsFirst = true
                    ),
                selected = selectedParts,
                onPartSelected = { region ->
                    val hit = region ?: return@BodyMap
                    onBodyPartToggled(hit)
                }
            )
            val rightSide = stringResource(UiRes.string.anatomy_right_side)
            val leftSide = stringResource(UiRes.string.anatomy_left_side)
            val isFront = selectedRegion == BodyRegion.FRONT
            SideLabel(
                text = if (isFront) rightSide else leftSide,
                textAlign = TextAlign.End,
                modifier = Modifier.align(Alignment.TopStart)
            )
            SideLabel(
                text = if (isFront) leftSide else rightSide,
                textAlign = TextAlign.Start,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            selectedParts.forEach { part ->
                AssistChip(
                    onClick = { onBodyPartToggled(part) },
                    modifier = Modifier.height(28.dp),
                    colors = AssistChipDefaults.assistChipColors(),
                    border = AssistChipDefaults.assistChipBorder(enabled = true),
                    label = {
                        Text(
                            text = part.part.text.asString(),
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    leadingIcon = {
                        val regionLetter = when (part.region) {
                            BodyRegion.FRONT -> stringResource(UiRes.string.body_region_front_short)
                            BodyRegion.BACK -> stringResource(UiRes.string.body_region_back_short)
                        }
                        Text(
                            text = regionLetter,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun SideLabel(
    text: String,
    textAlign: TextAlign,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier.fillMaxWidth(SIDE_LABEL_WIDTH),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = textAlign
    )
}
