package jp.idobata.tennismotioncamera.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import jp.idobata.tennismotioncamera.data.local.entity.ComparisonSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ComparisonSessionDao {

    @Query("SELECT * FROM comparison_sessions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ComparisonSessionEntity>>

    @Query("SELECT * FROM comparison_sessions WHERE id = :sessionId")
    suspend fun getById(sessionId: String): ComparisonSessionEntity?

    // FR-115: クリップA/Bのペアで既存セッションを検索
    @Query("""
        SELECT * FROM comparison_sessions 
        WHERE (clipAId = :clipAId AND clipBId = :clipBId) 
           OR (clipAId = :clipBId AND clipBId = :clipAId)
        ORDER BY createdAt DESC LIMIT 1
    """)
    suspend fun getByClipPair(clipAId: String, clipBId: String): ComparisonSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: ComparisonSessionEntity)

    @Update
    suspend fun update(session: ComparisonSessionEntity)

    @Query("DELETE FROM comparison_sessions WHERE id = :sessionId")
    suspend fun deleteById(sessionId: String)
}
