package jp.idobata.tennismotioncamera.core.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jp.idobata.tennismotioncamera.data.local.AppDatabase
import jp.idobata.tennismotioncamera.data.local.dao.AnnotationDao
import jp.idobata.tennismotioncamera.data.local.dao.ClipDao
import jp.idobata.tennismotioncamera.data.local.dao.ComparisonSessionDao
import jp.idobata.tennismotioncamera.data.local.dao.MemoDao
import jp.idobata.tennismotioncamera.data.local.dao.PoseFrameDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "tennis_form_compare.db"
        )
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()
    }

    @Provides
    fun provideClipDao(database: AppDatabase): ClipDao = database.clipDao()

    @Provides
    fun provideMemoDao(database: AppDatabase): MemoDao = database.memoDao()

    @Provides
    fun provideAnnotationDao(database: AppDatabase): AnnotationDao = database.annotationDao()

    @Provides
    fun provideComparisonSessionDao(database: AppDatabase): ComparisonSessionDao =
        database.comparisonSessionDao()

    @Provides
    fun providePoseFrameDao(database: AppDatabase): PoseFrameDao = database.poseFrameDao()
}
