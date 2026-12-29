package com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyHitRegion

val femaleFrontBodyRegions by lazy { frontBodyRegions.withOutlinesOf(FemaleFrontAnatomy) }

val femaleBackBodyRegions by lazy { backBodyRegions.withOutlinesOf(FemaleBackAnatomy) }

private fun List<BodyHitRegion>.withOutlinesOf(body: ImageVector): List<BodyHitRegion> {
    val outlines = body.root.filterIsInstance<VectorPath>().associateBy { it.name }
    return map { region ->
        outlines[region.name]?.let { region.copy(path = it.pathData.toPath()) } ?: region
    }
}
