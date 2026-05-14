package jp.idobata.tennismotioncamera.feature.import_clip

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jp.idobata.tennismotioncamera.domain.model.Clip
import jp.idobata.tennismotioncamera.domain.model.ShotType
import jp.idobata.tennismotioncamera.domain.repository.ClipRepository
import jp.idobata.tennismotioncamera.domain.usecase.ImportClipUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class ImportUiState(
    val isImporting: Boolean = false,
    val importedClip: Clip? = null,
    val showMetadataSheet: Boolean = false,
    val title: String = "",
    val selectedShotType: ShotType? = null,
    val error: String? = null
)

sealed interface ImportEvent {
    data object ImportSuccess : ImportEvent
    data class ImportError(val message: String) : ImportEvent
}

@HiltViewModel
class ImportViewModel @Inject constructor(
    private val importClipUseCase: ImportClipUseCase,
    private val clipRepository: ClipRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImportUiState())
    val uiState: StateFlow<ImportUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ImportEvent>()
    val events: SharedFlow<ImportEvent> = _events.asSharedFlow()

    // FR-101: 動画インポート
    fun importVideo(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isImporting = true, error = null) }

            importClipUseCase(uri)
                .onSuccess { clip ->
                    _uiState.update {
                        it.copy(
                            isImporting = false,
                            importedClip = clip,
                            showMetadataSheet = true,
                            title = clip.title
                        )
                    }
                }
                .onFailure { e ->
                    Timber.e(e, "Import failed")
                    _uiState.update {
                        it.copy(isImporting = false, error = e.message)
                    }
                    _events.emit(ImportEvent.ImportError(e.message ?: "Import failed"))
                }
        }
    }

    // FR-103: メタデータ編集
    fun updateTitle(title: String) {
        _uiState.update { it.copy(title = title) }
    }

    fun updateShotType(shotType: ShotType?) {
        _uiState.update { it.copy(selectedShotType = shotType) }
    }

    fun saveMetadata() {
        val clip = _uiState.value.importedClip ?: return
        viewModelScope.launch {
            val updated = clip.copy(
                title = _uiState.value.title.ifBlank { clip.title },
                shotType = _uiState.value.selectedShotType
            )
            clipRepository.update(updated)
            _uiState.update { it.copy(showMetadataSheet = false) }
            _events.emit(ImportEvent.ImportSuccess)
        }
    }

    fun dismissMetadataSheet() {
        viewModelScope.launch {
            _uiState.update { it.copy(showMetadataSheet = false) }
            _events.emit(ImportEvent.ImportSuccess)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
