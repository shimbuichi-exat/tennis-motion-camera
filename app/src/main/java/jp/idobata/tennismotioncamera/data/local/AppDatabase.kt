package jp.idobata.tennismotioncamera.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import jp.idobata.tennismotioncamera.data.local.converter.Converters
import jp.idobata.tennismotioncamera.data.local.dao.AnnotationDao
import jp.idobata.tennismotioncamera.data.local.dao.ClipDao
import jp.idobata.tennismotioncamera.data.local.dao.ComparisonSessionDao
import jp.idobata.tennismotioncamera.data.local.dao.MemoDao
import jp.idobata.tennismotioncamera.data.local.dao.PoseFrameDao
import jp.idobata.tennismotioncamera.data.local.entity.AnnotationEntity
import jp.idobata.tennismotioncamera.data.local.entity.ClipEntity
import jp.idobata.tennismotioncamera.data.local.entity.ComparisonSessionEntity
import jp.idobata.tennismotioncamera.data.local.entity.MemoEntity
import jp.idobata.tennismotioncamera.data.local.entity.PoseFrameEntity

@Database(
    entities = [
        ClipEntity::class,
        MemoEntity::class,
        AnnotationEntity::class,
        ComparisonSessionEntity::class,
        PoseFrameEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun clipDao(): ClipDao
    abstract fun memoDao(): MemoDao
    abstract fun annotationDao(): AnnotationDao
    abstract fun comparisonSessionDao(): ComparisonSessionDao
    abstract fun poseFrameDao(): PoseFrameDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `pose_frames` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `clipId` TEXT NOT NULL,
                        `timestampMs` INTEGER NOT NULL,
                        `keypointsJson` TEXT NOT NULL
                    )"""
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_pose_frames_clipId_timestampMs` ON `pose_frames` (`clipId`, `timestampMs`)"
                )
            }
        }
    }
}
