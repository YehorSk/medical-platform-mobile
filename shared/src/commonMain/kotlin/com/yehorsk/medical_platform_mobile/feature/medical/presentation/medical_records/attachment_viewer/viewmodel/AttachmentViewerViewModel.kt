package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalRecordService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.time.Duration.Companion.seconds

@OptIn(FlowPreview::class)
class AttachmentViewerViewModel(
    private val medicalRecordService: MedicalRecordService,
    private val mainLogger: MainLogger,
    private val connectivityObserver: ConnectivityObserver,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val recordId = savedStateHandle.requireArg("recordId")
    private val attachmentId = savedStateHandle.requireArg("attachmentId")
    private val fileName = savedStateHandle.get<String>("fileName").orEmpty()
    private val kind = fileKindOf(savedStateHandle.get<String>("contentType").orEmpty())

    private var hasLoadedInitialData = false
    private var loadJob: Job? = null

    private val _uiState = MutableStateFlow(AttachmentViewerState(fileName = fileName))
    val uiState = _uiState
        .onStart {
            if (!hasLoadedInitialData) {
                load()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = AttachmentViewerState(fileName = fileName)
        )

    init {
        observeConnectivity()
    }

    fun onAction(action: AttachmentViewerAction) {
        when (action) {
            AttachmentViewerAction.OnGoBackClicked -> {}
        }
    }

    private fun observeConnectivity() {
        connectivityObserver.isConnected
            .debounce(1.seconds)
            .distinctUntilChanged()
            .drop(1)
            .onEach { connected ->
                _uiState.update { it.copy(isConnected = connected) }
                val content = _uiState.value.content
                if (connected && (content == null || content == AttachmentContent.Failed)) load()
            }
            .launchIn(viewModelScope)
    }

    private fun load() {
        if (kind == FileKind.UNSUPPORTED) {
            _uiState.update { it.copy(isLoading = false, content = AttachmentContent.Unsupported) }
            return
        }
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            medicalRecordService
                .downloadAttachment(recordId, attachmentId)
                .onSuccess { bytes ->
                    val content = toContent(bytes)
                    _uiState.update { it.copy(isLoading = false, content = content) }
                }
                .onFailure { error ->
                    mainLogger.debug("Attachment download error: $error")
                    _uiState.update { it.copy(isLoading = false, content = AttachmentContent.Failed) }
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }

    private suspend fun toContent(bytes: ByteArray): AttachmentContent = withContext(Dispatchers.Default) {
        try {
            when (kind) {
                FileKind.PDF -> AttachmentContent.Pdf(bytes)
                FileKind.IMAGE -> AttachmentContent.Image(bytes.decodeToImageBitmap())
                FileKind.TEXT -> AttachmentContent.Text(bytes.decodeToString())
                FileKind.UNSUPPORTED -> AttachmentContent.Unsupported
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            mainLogger.debug("Attachment decode error: $e")
            AttachmentContent.Failed
        }
    }

    private fun SavedStateHandle.requireArg(key: String): String =
        get<String>(key)?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Attachment viewer argument $key is missing")

    private enum class FileKind { PDF, IMAGE, TEXT, UNSUPPORTED }

    private fun fileKindOf(contentType: String): FileKind =
        when (contentType.substringBefore(';').trim().lowercase()) {
            "application/pdf" -> FileKind.PDF
            "image/jpeg", "image/png", "image/webp" -> FileKind.IMAGE
            "text/plain" -> FileKind.TEXT
            else -> FileKind.UNSUPPORTED
        }
}
