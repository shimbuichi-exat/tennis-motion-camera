package jp.idobata.tennismotioncamera.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import jp.idobata.tennismotioncamera.data.local.entity.AnnotationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnnotationDao {

    @Query("SELECT * FROM annotations WHERE clipId = :clipId ORDER BY createdAt DESC")
    fun observeByClipId(clipId: String): Flow<List<AnnotationEntity>>

    @Query(
        "SELECT * FROM annotations WHERE clipId = :clipId AND " +
                "(timestampMs = :timestampMs OR timestampMs IS NULL) " +
                "ORDER BY createdAt DESC"
    )
    fun observeByClipAndTimestamp(
        clipId: String,
        timestampMs: Long
    ): Flow<List<AnnotationEntity>>

    @Query("SELECT * FROM annotations WHERE id = :annotationId")
    suspend fun getById(annotationId: String): AnnotationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(annotation: AnnotationEntity)

    @Query("DELETE FROM annotations WHERE id = :annotationId")
    suspend fun deleteById(annotationId: String)

    @Query("DELETE FROM annotations WHERE clipId = :clipId")
    suspend fun deleteByClipId(clipId: String)
}
