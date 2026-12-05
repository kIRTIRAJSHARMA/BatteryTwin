package com.kirti.batterytwin.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SampleDao {
    @Insert
    suspend fun insert(sample: BatterySample)

    @Insert
    suspend fun insertAll(samples: List<BatterySample>)

    @Query("SELECT * FROM samples ORDER BY timestamp DESC LIMIT :limit")
    fun recent(limit: Int): Flow<List<BatterySample>>

    @Query("SELECT COUNT(*) FROM samples")
    fun count(): Flow<Int>

    // Learning signal: real measured draw while the screen is on and we're discharging
    @Query("SELECT AVG(currentMa) FROM samples WHERE charging = 0 AND screenOn = 1 AND currentMa > 0")
    fun avgScreenOnMa(): Flow<Float?>

    @Query("SELECT COUNT(*) FROM samples WHERE charging = 0 AND screenOn = 1 AND currentMa > 0")
    fun screenOnCount(): Flow<Int>

    @Query("DELETE FROM samples")
    suspend fun clear()
}