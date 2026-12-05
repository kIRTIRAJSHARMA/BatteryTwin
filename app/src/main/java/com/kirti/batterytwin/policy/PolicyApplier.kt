package com.kirti.batterytwin.policy

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/**
 * Applies the parts of the plan Android actually lets a normal app control.
 * (Android blocks apps from toggling battery saver or other apps' settings, so we guide the user there.)
 */
object PolicyApplier {
    private const val PREFS = "policy"

    fun canWrite(ctx: Context) = Settings.System.canWrite(ctx)

    fun requestWrite(ctx: Context) {
        ctx.startActivity(
            Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${ctx.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    fun openBatterySaver(ctx: Context) {
        ctx.startActivity(
            Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    /** Returns false if the user hasn't granted "Modify system settings" yet. */
    fun dimBrightness(ctx: Context, percent: Int): Boolean {
        if (!canWrite(ctx)) return false
        val r = ctx.contentResolver
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.contains("prev")) {
            prefs.edit()
                .putInt("prev", Settings.System.getInt(r, Settings.System.SCREEN_BRIGHTNESS, 128))
                .putInt(
                    "prev_mode",
                    Settings.System.getInt(
                        r, Settings.System.SCREEN_BRIGHTNESS_MODE,
                        Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                    )
                )
                .apply()
        }
        Settings.System.putInt(
            r, Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
        )
        Settings.System.putInt(r, Settings.System.SCREEN_BRIGHTNESS, (255 * percent / 100).coerceIn(10, 255))
        return true
    }

    fun restoreBrightness(ctx: Context): Boolean {
        if (!canWrite(ctx)) return false
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.contains("prev")) return true
        val r = ctx.contentResolver
        Settings.System.putInt(r, Settings.System.SCREEN_BRIGHTNESS_MODE, prefs.getInt("prev_mode", 0))
        Settings.System.putInt(r, Settings.System.SCREEN_BRIGHTNESS, prefs.getInt("prev", 128))
        prefs.edit().clear().apply()
        return true
    }
}