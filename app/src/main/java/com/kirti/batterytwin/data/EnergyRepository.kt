package com.kirti.batterytwin.data

import com.kirti.batterytwin.data.local.BatterySample
import com.kirti.batterytwin.data.local.SampleDao
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class EnergyRepository @Inject constructor(
    private val dao: SampleDao,
    private val reader: BatteryReader
) {
    fun recent(limit: Int): Flow<List<BatterySample>> = dao.recent(limit)
    fun sampleCount(): Flow<Int> = dao.count()
    fun screenOnAvgMa(): Flow<Float?> = dao.avgScreenOnMa()
    fun screenOnCount(): Flow<Int> = dao.screenOnCount()

    /** Live battery status, refreshed every 3s while someone collects it. */
    fun liveStatus(): Flow<BatteryStatus> = flow {
        while (true) {
            emit(reader.read())
            delay(3000)
        }
    }

    suspend fun logNow() {
        val s = reader.read()
        dao.insert(
            BatterySample(
                timestamp = System.currentTimeMillis(),
                level = s.level,
                currentMa = s.currentMa,
                charging = s.charging,
                screenOn = s.screenOn,
                tempC = s.tempC
            )
        )
    }

    /** Demo helper so the twin has something to learn from right away. */
    suspend fun seedDemo() {
        val now = System.currentTimeMillis()
        val list = (0 until 60).map { i ->
            BatterySample(
                timestamp = now - (60 - i) * 60_000L,
                level = (90 - i / 3).coerceAtLeast(5),
                currentMa = 330f + Random.nextFloat() * 120f,
                charging = false,
                screenOn = true,
                tempC = 31f + Random.nextFloat() * 3f
            )
        }
        dao.insertAll(list)
    }

    suspend fun clear() = dao.clear()
}