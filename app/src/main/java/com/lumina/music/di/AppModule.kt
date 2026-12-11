package com.lumina.music.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import com.lumina.music.data.local.PlaylistDao
import com.lumina.music.data.local.LuminaDatabase
import com.lumina.music.data.local.TrackStatDao
import com.lumina.music.data.repository.MusicRepository
import com.lumina.music.data.repository.MusicRepositoryImpl
import com.lumina.music.data.repository.PlaylistRepository
import com.lumina.music.data.repository.PlaylistRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LuminaDatabase =
        Room.databaseBuilder(context, LuminaDatabase::class.java, LuminaDatabase.NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun providePlaylistDao(database: LuminaDatabase): PlaylistDao = database.playlistDao()

    @Provides
    fun provideTrackStatDao(database: LuminaDatabase): TrackStatDao = database.trackStatDao()

    @Provides
    @Singleton
    fun provideMusicRepository(impl: MusicRepositoryImpl): MusicRepository = impl

    @Provides
    @Singleton
    fun providePlaylistRepository(impl: PlaylistRepositoryImpl): PlaylistRepository = impl
}
