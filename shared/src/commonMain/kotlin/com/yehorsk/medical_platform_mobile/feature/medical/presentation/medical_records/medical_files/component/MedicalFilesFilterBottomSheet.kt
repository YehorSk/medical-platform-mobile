package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.medical_files.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.core.domain.model.SortDirection
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultButton
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultFilterChipRow
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultClearableDatePicker
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentKind
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentStatus
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentsFilter
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.toLabel
import com.yehorsk.medical_platform_mobile.util.toDisplayName
import com.yehorsk.theme.AppTheme
import kotlinx.datetime.LocalDate
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.apply_filters
import medicalplatformmobile.shared.generated.resources.clear_filters
import medicalplatformmobile.shared.generated.resources.date_from
import medicalplatformmobile.shared.generated.resources.date_range
import medicalplatformmobile.shared.generated.resources.date_range_invalid
import medicalplatformmobile.shared.generated.resources.date_to
import medicalplatformmobile.shared.generated.resources.file_status
import medicalplatformmobile.shared.generated.resources.file_type
import medicalplatformmobile.shared.generated.resources.filter_files
import medicalplatformmobile.shared.generated.resources.record_type
import medicalplatformmobile.shared.generated.resources.sort_newest_first
import medicalplatformmobile.shared.generated.resources.sort_oldest_first
import medicalplatformmobile.shared.generated.resources.sort_order
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalFilesFilterBottomSheet(
    modifier: Modifier = Modifier,
    filter: AttachmentsFilter,
    onDismiss: () -> Unit,
    onRecordTypeClicked: (MedicalRecordType) -> Unit,
    onKindClicked: (AttachmentKind) -> Unit,
    onStatusClicked: (AttachmentStatus) -> Unit,
    onFromDateChanged: (LocalDate?) -> Unit,
    onToDateChanged: (LocalDate?) -> Unit,
    onSortDirectionChanged: (SortDirection) -> Unit,
    onClearClicked: () -> Unit,
    onApplyClicked: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        modifier = modifier,
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
    ) {
        MedicalFilesFilterBottomSheetContent(
            filter = filter,
            onRecordTypeClicked = onRecordTypeClicked,
            onKindClicked = onKindClicked,
            onStatusClicked = onStatusClicked,
            onFromDateChanged = onFromDateChanged,
            onToDateChanged = onToDateChanged,
            onSortDirectionChanged = onSortDirectionChanged,
            onClearClicked = onClearClicked,
            onApplyClicked = onApplyClicked
        )
    }
}

@Composable
fun MedicalFilesFilterBottomSheetContent(
    modifier: Modifier = Modifier,
    filter: AttachmentsFilter,
    onRecordTypeClicked: (MedicalRecordType) -> Unit,
    onKindClicked: (AttachmentKind) -> Unit,
    onStatusClicked: (AttachmentStatus) -> Unit,
    onFromDateChanged: (LocalDate?) -> Unit,
    onToDateChanged: (LocalDate?) -> Unit,
    onSortDirectionChanged: (SortDirection) -> Unit,
    onClearClicked: () -> Unit,
    onApplyClicked: () -> Unit,
) {
    BoxWithConstraints {
        val widthModifier = if (this.maxWidth < 400.dp) {
            Modifier.fillMaxWidth()
        } else {
            Modifier.width(640.dp)
        }
        Column(
            modifier = modifier
                .then(widthModifier)
                .verticalScroll(rememberScrollState())
                .background(MaterialTheme.colorScheme.background)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = stringResource(UiRes.string.filter_files),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                TextButton(onClick = onClearClicked) {
                    Text(stringResource(UiRes.string.clear_filters))
                }
            }
            Column(
                modifier = Modifier.padding(top = 8.dp, start = 32.dp, end = 32.dp),
            ) {
                SectionTitle(stringResource(UiRes.string.record_type))
                DefaultFilterChipRow(
                    items = MedicalRecordType.entries,
                    isSelected = { it in filter.recordTypes },
                    label = { it.toDisplayName().asString() },
                    onItemClick = onRecordTypeClicked
                )

                Spacer(modifier = Modifier.height(16.dp))
                SectionTitle(stringResource(UiRes.string.file_type))
                DefaultFilterChipRow(
                    items = AttachmentKind.filterable,
                    isSelected = { it in filter.kinds },
                    label = { stringResource(it.toLabel()) },
                    onItemClick = onKindClicked
                )

                Spacer(modifier = Modifier.height(16.dp))
                SectionTitle(stringResource(UiRes.string.file_status))
                DefaultFilterChipRow(
                    items = AttachmentStatus.entries - AttachmentStatus.UNKNOWN,
                    isSelected = { it in filter.statuses },
                    label = { stringResource(it.toLabel()) },
                    onItemClick = onStatusClicked
                )

                Spacer(modifier = Modifier.height(16.dp))
                SectionTitle(stringResource(UiRes.string.date_range))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DefaultClearableDatePicker(
                        modifier = Modifier.weight(1f),
                        value = filter.from,
                        placeholder = stringResource(UiRes.string.date_from),
                        maxDate = filter.to,
                        onValueChange = onFromDateChanged
                    )
                    DefaultClearableDatePicker(
                        modifier = Modifier.weight(1f),
                        value = filter.to,
                        placeholder = stringResource(UiRes.string.date_to),
                        minDate = filter.from,
                        onValueChange = onToDateChanged
                    )
                }
                if (filter.hasInvalidRange) {
                    Text(
                        text = stringResource(UiRes.string.date_range_invalid),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                SectionTitle(stringResource(UiRes.string.sort_order))
                DefaultFilterChipRow(
                    items = SortDirection.entries,
                    isSelected = { it == filter.sortDirection },
                    label = {
                        stringResource(
                            when (it) {
                                SortDirection.ASC -> UiRes.string.sort_oldest_first
                                SortDirection.DESC -> UiRes.string.sort_newest_first
                            }
                        )
                    },
                    onItemClick = onSortDirectionChanged
                )

                Spacer(modifier = Modifier.height(24.dp))
                DefaultButton(
                    onClick = onApplyClicked,
                    enabled = !filter.hasInvalidRange,
                    text = stringResource(UiRes.string.apply_filters)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        text = text
    )
    Spacer(modifier = Modifier.height(8.dp))
}

@Preview
@Composable
private fun MedicalFilesFilterBottomSheetContentPreview() {
    AppTheme {
        MedicalFilesFilterBottomSheetContent(
            filter = AttachmentsFilter(
                kinds = setOf(AttachmentKind.PDF),
                statuses = setOf(AttachmentStatus.AVAILABLE)
            ),
            onRecordTypeClicked = {},
            onKindClicked = {},
            onStatusClicked = {},
            onFromDateChanged = {},
            onToDateChanged = {},
            onSortDirectionChanged = {},
            onClearClicked = {},
            onApplyClicked = {}
        )
    }
}
