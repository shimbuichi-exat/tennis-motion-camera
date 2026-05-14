package jp.idobata.tennismotioncamera.feature.library

import jp.idobata.tennismotioncamera.domain.model.Clip
import jp.idobata.tennismotioncamera.domain.model.ShotType

data class LibraryUiState(
    val clips: List<Clip> = emptyList(),
    val filteredClips: List<Clip> = emptyList(),
    val selectedShotTypeFilter: ShotType? = null,
    val sortOrder: SortOrder = SortOrder.CREATED_DESC,
    val isLoading: Boolean = true,
    val clipToDelete: Clip? = null,
    val error: String? = null
)

enum class SortOrder {
    CREATED_DESC,
    CAPTURED_DESC
}
