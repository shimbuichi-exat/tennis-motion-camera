package jp.idobata.tennismotioncamera.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import jp.idobata.tennismotioncamera.data.local.entity.PoseFrameEntity
import kotlinx.coroutines.flow.Flow

// FR-207: ポーズフレームキャッシュ DAO
@Dao
interface PoseFrameDao {

    @Query("SELECT * FROM pose_frames WHERE clipId = :clipId ORDER BY timestampMs ASC")
    suspend fun getByClipId(clipId: String): List<PoseFrameEntity>

    @Query("SELECT * FROM pose_frames WHERE clipId = :clipId ORDER BY timestampMs ASC")
    fun observeByClipId(clipId: String): Flow<List<PoseFrameEntity>>

    @Query("SELECT * FROM pose_frames WHERE clipId = :clipId AND timestampMs = :timestampMs LIMIT 1")
    suspend fun getByClipAndTimestamp(clipId: String, timestampMs: Long): PoseFrameEntity?

    @Query(
        "SELECT * FROM pose_frames WHERE clipId = :clipId " +
            "AND timestampMs BETWEEN :timestampMs - :maxDistanceMs AND :timestampMs + :maxDistanceMs " +
            "ORDER BY ABS(timestampMs - :timestampMs) ASC LIMIT 1"
    )
    suspend fun getNearestFrame(clipId: String, timestampMs: Long, maxDistanceMs: Long = 150L): PoseFrameEntity?

    @Query("SELECT COUNT(*) FROM pose_frames WHERE clipId = :clipId")
    suspend fun getFrameCount(clipId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(frames: List<PoseFrameEntity>)

    @Query("DELETE FROM pose_frames WHERE clipId = :clipId")
    suspend fun deleteByClipId(clipId: String)
}
