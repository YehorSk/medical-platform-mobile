package com.yehorsk.medical_platform_mobile.feature.medical.presentation.common

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyHitRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyPartSelection
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyRegion
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.backBodyRegions
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.frontBodyRegions

fun List<BodyPartSelection>.toHitRegions(): List<BodyHitRegion> = toSet().let { selected ->
    (frontBodyRegions + backBodyRegions).filter { it.toBodyPartSelection() in selected }
}

fun List<BodyPartSelection>.initialRegion(): BodyRegion =
    if (isNotEmpty() && all { it.region == BodyRegion.BACK }) BodyRegion.BACK else BodyRegion.FRONT

fun BodyHitRegion.toBodyPartSelection() = BodyPartSelection(part = part, region = region)

fun List<BodyHitRegion>.toggled(part: BodyHitRegion): List<BodyHitRegion> {
    val others = filterNot { it.isSamePartAs(part) }
    return if (others.size < size) others else this + part
}
