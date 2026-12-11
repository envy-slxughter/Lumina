package dev.freecode.sonora.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.freecode.sonora.data.local.PlaylistDao
import dev.freecode.sonora.data.local.SonoraDatabase
import dev.freecode.sonora.data.local.TrackStatDao
import dev.freecode.sonora.data.repository.MusicRepository
import dev.freecode.sonora.data.repository.MusicRepositoryImpl
import dev.freecode.sonora.data.repository.PlaylistRepository
import dev.freecode.sonora.data.repository.PlaylistRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SonoraDatabase =
        Room.databaseBuilder(context, SonoraDatabase::class.java, SonoraDatabase.NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun providePlaylistDao(database: SonoraDatabase): PlaylistDao = database.playlistDao()

    @Provides
    fun provideTrackStatDao(database: SonoraDatabase): TrackStatDao = database.trackStatDao()

    @Provides
    @Singleton
    fun provideMusicRepository(impl: MusicRepositoryImpl): MusicRepository = impl

    @Provides
    @Singleton
    fun providePlaylistRepository(impl: PlaylistRepositoryImpl): PlaylistRepository = impl
}
