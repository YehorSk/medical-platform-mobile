package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultEmptyState
import dev.nucleusframework.pdfium.PdfReader
import dev.nucleusframework.pdfium.rememberPdfReaderState
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.attachment_open_failed
import org.jetbrains.compose.resources.stringResource

@Composable
fun PdfContent(
    bytes: ByteArray,
    modifier: Modifier = Modifier
) {
    val reader = rememberPdfReaderState()
    LaunchedEffect(bytes) { reader.open(bytes) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            reader.error != null -> DefaultEmptyState(stringResource(UiRes.string.attachment_open_failed))
            reader.isLoading -> CircularProgressIndicator()
            else -> PdfReader(
                state = reader,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                pageSpacing = 12.dp
            )
        }
    }
}
