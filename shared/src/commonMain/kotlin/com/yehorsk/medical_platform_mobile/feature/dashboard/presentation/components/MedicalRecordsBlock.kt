package com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordSummary
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.MedicalRecordCard
import com.yehorsk.medical_platform_mobile.util.UiText
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.latest_medical_records
import medicalplatformmobile.shared.generated.resources.medical_records_empty
import org.jetbrains.compose.resources.stringResource

@Composable
fun MedicalRecordsBlock(
    records: List<MedicalRecordSummary>,
    isLoading: Boolean,
    error: UiText?,
    onSeeAllClick: () -> Unit,
    onRecordClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    ContentBlock(
        modifier = modifier,
        title = stringResource(UiRes.string.latest_medical_records),
        seeAllButtonClicked = onSeeAllClick,
        content = {
            when {
                records.isNotEmpty() -> {
                    Column(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        records.forEach { record ->
                            MedicalRecordCard(
                                record = record,
                                onClick = { onRecordClick(record.id) }
                            )
                        }
                    }
                }
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                }
                else -> {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        textAlign = TextAlign.Center,
                        text = error?.asString() ?: stringResource(UiRes.string.medical_records_empty),
                        fontSize = 14.sp
                    )
                }
            }
        }
    )
}
