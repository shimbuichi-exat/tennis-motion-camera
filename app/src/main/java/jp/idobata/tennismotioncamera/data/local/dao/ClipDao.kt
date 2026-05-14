package jp.idobata.tennismotioncamera.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import jp.idobata.tennismotioncamera.data.local.entity.ClipEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClipDao {

    @Query("SELECT * FROM clips ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ClipEntity>>

    @Query("SELECT * FROM clips WHERE id = :clipId")
    suspend fun getById(clipId: String): ClipEntity?

    @Query("SELECT * FROM clips WHERE id = :clipId")
    fun observeById(clipId: String): Flow<ClipEntity?>

    @Query("SELECT * FROM clips WHERE shotType = :shotType ORDER BY createdAt DESC")
    fun observeByShotType(shotType: String): Flow<List<ClipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(clip: ClipEntity)

    @Update
    suspend fun update(clip: ClipEntity)

    @Delete
    suspend fun delete(clip: ClipEntity)

    @Query("DELETE FROM clips WHERE id = :clipId")
    suspend fun deleteById(clipId: String)
}
