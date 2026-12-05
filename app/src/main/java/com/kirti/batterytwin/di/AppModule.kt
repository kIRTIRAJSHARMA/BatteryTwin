package com.kirti.batterytwin.di

import android.content.Context
import androidx.room.Room
import com.kirti.batterytwin.data.local.AppDatabase
import com.kirti.batterytwin.data.local.SampleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDb(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "batterytwin.db").build()

    @Provides
    fun provideDao(db: AppDatabase): SampleDao = db.sampleDao()
}