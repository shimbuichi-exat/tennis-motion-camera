package jp.idobata.tennismotioncamera.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import jp.idobata.tennismotioncamera.data.local.entity.MemoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoDao {

    @Query("SELECT * FROM memos WHERE clipId = :clipId ORDER BY timestampMs ASC")
    fun observeByClipId(clipId: String): Flow<List<MemoEntity>>

    @Query("SELECT * FROM memos WHERE id = :memoId")
    suspend fun getById(memoId: String): MemoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(memo: MemoEntity)

    @Update
    suspend fun update(memo: MemoEntity)

    @Query("DELETE FROM memos WHERE id = :memoId")
    suspend fun deleteById(memoId: String)

    @Query("DELETE FROM memos WHERE clipId = :clipId")
    suspend fun deleteByClipId(clipId: String)
}
