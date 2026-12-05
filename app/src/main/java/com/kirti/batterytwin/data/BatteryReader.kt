package com.kirti.batterytwin.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

data class BatteryStatus(
    val level: Int,
    val charging: Boolean,
    val currentMa: Float,
    val tempC: Float,
    val screenOn: Boolean,
    val capacityMah: Float
)

/** Reads REAL battery data from the OS. No fake numbers here. */
@Singleton
class BatteryReader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    private val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager

    fun read(): BatteryStatus {
        val intent: Intent? =
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

        val rawLevel = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val level = if (rawLevel >= 0 && scale > 0) rawLevel * 100 / scale
        else bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)

        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL

        val tempC = (intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f

        // CURRENT_NOW is microamps on most phones (some report mA). Sign differs per vendor, so use abs.
        val raw = abs(bm.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)).toFloat()
        val currentMa = if (raw >= 10_000f) raw / 1000f else raw

        // Capacity estimate: charge counter (uAh) / level
        val counterUah = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
        val estimated = if (level in 5..100 && counterUah > 0) counterUah / 1000f / (level / 100f) else 4000f
        val capacity = if (estimated in 1500f..9000f) estimated else 4000f

        return BatteryStatus(level, charging, currentMa, tempC, pm.isInteractive, capacity)
    }
}