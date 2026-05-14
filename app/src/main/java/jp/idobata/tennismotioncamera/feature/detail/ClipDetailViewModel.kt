package jp.idobata.tennismotioncamera.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jp.idobata.tennismotioncamera.domain.model.Clip
import jp.idobata.tennismotioncamera.domain.model.Memo
import jp.idobata.tennismotioncamera.domain.repository.ClipRepository
import jp.idobata.tennismotioncamera.domain.repository.MemoRepository
import jp.idobata.tennismotioncamera.domain.usecase.DeleteMemoUseCase
import jp.idobata.tennismotioncamera.domain.usecase.SaveMemoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ClipDetailUiState(
    val clip: Clip? = null,
    val memos: List<Memo> = emptyList(),
    val playbackSpeed: Float = 1.0f,
    val isLoading: Boolean = true,
    val error: String? = null
)

// FR-104: クリップ詳細・単体再生
@HiltViewModel
class ClipDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val clipRepository: ClipRepository,
    private val memoRepository: MemoRepository,
    private val saveMemoUseCase: SaveMemoUseCase,
    private val deleteMemoUseCase: DeleteMemoUseCase
) : ViewModel() {

    private val clipId: String = checkNotNull(savedStateHandle["clipId"])

    private val _uiState = MutableStateFlow(ClipDetailUiState())
    val uiState: StateFlow<ClipDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            clipRepository.observeById(clipId).collect { clip ->
                _uiState.update { it.copy(clip = clip, isLoading = false) }
            }
        }
        viewModelScope.launch {
            memoRepository.observeByClipId(clipId).collect { memos ->
                _uiState.update { it.copy(memos = memos) }
            }
        }
    }

    // FR-105: 再生速度切替
    fun setPlaybackSpeed(speed: Float) {
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    // FR-112: メモ保存
    fun saveMemo(text: String, timestampMs: Long) {
        viewModelScope.launch {
            saveMemoUseCase(clipId = clipId, text = text, timestampMs = timestampMs)
        }
    }

    fun deleteMemo(memoId: String) {
        viewModelScope.launch {
            deleteMemoUseCase(memoId)
        }
    }
}
