package com.kirti.batterytwin.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "samples")
data class BatterySample(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val level: Int,
    val currentMa: Float,
    val charging: Boolean,
    val screenOn: Boolean,
    val tempC: Float
)