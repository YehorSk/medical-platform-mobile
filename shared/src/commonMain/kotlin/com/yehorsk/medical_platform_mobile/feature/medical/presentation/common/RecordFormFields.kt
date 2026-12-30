package com.yehorsk.medical_platform_mobile.feature.medical.presentation.common

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultMultilineTextField
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultTextField
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordLimits
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.util.UiText
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.record_description
import medicalplatformmobile.shared.generated.resources.record_description_placeholder
import medicalplatformmobile.shared.generated.resources.record_diagnosis
import medicalplatformmobile.shared.generated.resources.record_diagnosis_placeholder
import medicalplatformmobile.shared.generated.resources.record_recommendations
import medicalplatformmobile.shared.generated.resources.record_recommendations_placeholder
import medicalplatformmobile.shared.generated.resources.record_title
import medicalplatformmobile.shared.generated.resources.record_title_placeholder
import medicalplatformmobile.shared.generated.resources.record_type
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun RecordFormFields(
    type: MedicalRecordType,
    title: String,
    diagnosis: String,
    description: String,
    recommendations: String,
    onTypeSelected: (MedicalRecordType) -> Unit,
    onTitleChanged: (String) -> Unit,
    onDiagnosisChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onRecommendationsChanged: (String) -> Unit,
    lastImeAction: ImeAction = ImeAction.Next
) {
    RecordFormSection(
        modifier = Modifier.padding(top = 12.dp),
        title = UiText.Resource(UiRes.string.record_type),
        content = { ChooseMedicalRecordType(selectedType = type, onSelectRecord = onTypeSelected) }
    )
    RecordFormSection(
        modifier = Modifier.padding(top = 12.dp),
        title = UiText.Resource(UiRes.string.record_title),
        content = {
            DefaultTextField(
                value = title,
                placeholder = stringResource(UiRes.string.record_title_placeholder),
                error = tooLongError(title, MedicalRecordLimits.TITLE),
                onValueChange = onTitleChanged,
                imeAction = ImeAction.Next
            )
        }
    )
    RecordTextFormField(
        label = UiRes.string.record_diagnosis,
        placeholder = UiRes.string.record_diagnosis_placeholder,
        value = diagnosis,
        limit = MedicalRecordLimits.DIAGNOSIS,
        onValueChange = onDiagnosisChanged
    )
    RecordTextFormField(
        label = UiRes.string.record_description,
        placeholder = UiRes.string.record_description_placeholder,
        value = description,
        limit = MedicalRecordLimits.DESCRIPTION,
        onValueChange = onDescriptionChanged
    )
    RecordTextFormField(
        label = UiRes.string.record_recommendations,
        placeholder = UiRes.string.record_recommendations_placeholder,
        value = recommendations,
        limit = MedicalRecordLimits.RECOMMENDATIONS,
        onValueChange = onRecommendationsChanged,
        imeAction = lastImeAction
    )
}

@Composable
fun RecordTextFormField(
    label: StringResource,
    placeholder: StringResource,
    value: String,
    limit: Int,
    onValueChange: (String) -> Unit,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null
) {
    RecordFormSection(
        modifier = Modifier.padding(top = 12.dp),
        title = UiText.Resource(label),
        content = {
            DefaultMultilineTextField(
                value = value,
                minLines = 3,
                placeholder = stringResource(placeholder),
                error = tooLongError(value, limit),
                onValueChange = onValueChange,
                imeAction = imeAction,
                onImeAction = onImeAction
            )
        }
    )
}
