package jp.idobata.tennismotioncamera.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jp.idobata.tennismotioncamera.domain.model.Clip
import jp.idobata.tennismotioncamera.domain.model.ShotType
import jp.idobata.tennismotioncamera.domain.repository.ClipRepository
import jp.idobata.tennismotioncamera.domain.usecase.DeleteClipUseCase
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

sealed interface LibraryEvent {
    data class ClipDeleted(val title: String) : LibraryEvent
    data class Error(val message: String) : LibraryEvent
}

// FR-102: 動画ライブラリ
@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val clipRepository: ClipRepository,
    private val deleteClipUseCase: DeleteClipUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LibraryEvent>()
    val events: SharedFlow<LibraryEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            clipRepository.observeAll().collect { clips ->
                _uiState.update { state ->
                    state.copy(
                        clips = clips,
                        filteredClips = applyFilter(clips, state.selectedShotTypeFilter, state.sortOrder),
                        isLoading = false
                    )
                }
            }
        }
    }

    fun setShotTypeFilter(shotType: ShotType?) {
        _uiState.update { state ->
            state.copy(
                selectedShotTypeFilter = shotType,
                filteredClips = applyFilter(state.clips, shotType, state.sortOrder)
            )
        }
    }

    fun setSortOrder(sortOrder: SortOrder) {
        _uiState.update { state ->
            state.copy(
                sortOrder = sortOrder,
                filteredClips = applyFilter(state.clips, state.selectedShotTypeFilter, sortOrder)
            )
        }
    }

    // FR-113: 削除確認ダイアログ表示
    fun requestDelete(clip: Clip) {
        _uiState.update { it.copy(clipToDelete = clip) }
    }

    fun cancelDelete() {
        _uiState.update { it.copy(clipToDelete = null) }
    }

    fun confirmDelete() {
        val clip = _uiState.value.clipToDelete ?: return
        _uiState.update { it.copy(clipToDelete = null) }

        viewModelScope.launch {
            deleteClipUseCase(clip.id)
                .onSuccess {
                    _events.emit(LibraryEvent.ClipDeleted(clip.title))
                }
                .onFailure { e ->
                    Timber.e(e, "Delete failed")
                    _events.emit(LibraryEvent.Error(e.message ?: "Delete failed"))
                }
        }
    }

    private fun applyFilter(
        clips: List<Clip>,
        shotType: ShotType?,
        sortOrder: SortOrder
    ): List<Clip> {
        val filtered = if (shotType != null) {
            clips.filter { it.shotType == shotType }
        } else {
            clips
        }
        return when (sortOrder) {
            SortOrder.CREATED_DESC -> filtered.sortedByDescending { it.createdAt }
            SortOrder.CAPTURED_DESC -> filtered.sortedByDescending { it.capturedAt ?: it.createdAt }
        }
    }
}
