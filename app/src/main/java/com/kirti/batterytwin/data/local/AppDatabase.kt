package com.kirti.batterytwin.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [BatterySample::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sampleDao(): SampleDao
}