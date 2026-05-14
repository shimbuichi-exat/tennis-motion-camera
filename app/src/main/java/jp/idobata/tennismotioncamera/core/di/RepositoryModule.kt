package jp.idobata.tennismotioncamera.core.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jp.idobata.tennismotioncamera.data.repository.AnnotationRepositoryImpl
import jp.idobata.tennismotioncamera.data.repository.ClipRepositoryImpl
import jp.idobata.tennismotioncamera.data.repository.ComparisonSessionRepositoryImpl
import jp.idobata.tennismotioncamera.data.repository.MemoRepositoryImpl
import jp.idobata.tennismotioncamera.data.repository.PoseRepositoryImpl
import jp.idobata.tennismotioncamera.domain.repository.AnnotationRepository
import jp.idobata.tennismotioncamera.domain.repository.ClipRepository
import jp.idobata.tennismotioncamera.domain.repository.ComparisonSessionRepository
import jp.idobata.tennismotioncamera.domain.repository.MemoRepository
import jp.idobata.tennismotioncamera.domain.repository.PoseRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindClipRepository(impl: ClipRepositoryImpl): ClipRepository

    @Binds
    @Singleton
    abstract fun bindMemoRepository(impl: MemoRepositoryImpl): MemoRepository

    @Binds
    @Singleton
    abstract fun bindAnnotationRepository(impl: AnnotationRepositoryImpl): AnnotationRepository

    @Binds
    @Singleton
    abstract fun bindComparisonSessionRepository(
        impl: ComparisonSessionRepositoryImpl
    ): ComparisonSessionRepository

    @Binds
    @Singleton
    abstract fun bindPoseRepository(impl: PoseRepositoryImpl): PoseRepository
}
