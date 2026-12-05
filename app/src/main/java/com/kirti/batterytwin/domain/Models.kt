package com.kirti.batterytwin.domain

/** Things the user plans to do. baseMa = typical average draw of that task on a mid-range phone. */
enum class AppTask(val label: String, val emoji: String, val baseMa: Float) {
    NAVIGATION("Navigation", "🧭", 420f),
    CAMERA("Camera", "📷", 480f),
    VIDEO_REC("Video recording", "🎥", 720f),
    MUSIC("Music", "🎧", 140f),
    VIDEO_STREAM("Video streaming", "📺", 600f),
    GAMING("Gaming", "🎮", 1100f),
    HOTSPOT("Hotspot", "📡", 450f)
}

const val BACKGROUND_MA = 70f

data class Preset(val name: String, val tasks: Set<AppTask>, val minutes: Int)

val PRESETS = listOf(
    Preset("Trip: Nav + Cam + Video · 90m",
        setOf(AppTask.NAVIGATION, AppTask.CAMERA, AppTask.VIDEO_REC), 90),
    Preset("Commute: Nav + Music · 45m", setOf(AppTask.NAVIGATION, AppTask.MUSIC), 45),
    Preset("Movie night · 120m", setOf(AppTask.VIDEO_STREAM), 120),
    Preset("Gaming · 60m", setOf(AppTask.GAMING), 60)
)

data class Optimization(
    val id: String,
    val title: String,
    val detail: String,
    val savings: Float,                 // fraction of draw saved
    val appliesTo: Set<AppTask>,
    val appliesToBackground: Boolean = false
)

object Optimizations {
    private val screenHeavy = setOf(
        AppTask.NAVIGATION, AppTask.CAMERA, AppTask.VIDEO_REC, AppTask.VIDEO_STREAM, AppTask.GAMING
    )

    /** What a normal phone does: just the system battery saver. */
    val SAVER = Optimization(
        "saver", "Battery saver mode", "System battery saver (what phones do today)",
        0.10f, AppTask.values().toSet(), true
    )

    val all = listOf(
        Optimization("dim", "Dim screen to 40%", "Screen is the biggest drain", 0.12f, screenHeavy),
        Optimization("res", "Record 1080p@30 instead of 4K@60", "Cuts encoder + sensor load", 0.18f, setOf(AppTask.VIDEO_REC)),
        Optimization("gps", "Balanced GPS + offline maps", "Fewer fixes, no data fetches", 0.10f, setOf(AppTask.NAVIGATION)),
        Optimization("fps", "Cap game at 30 fps", "Halves GPU work", 0.25f, setOf(AppTask.GAMING)),
        Optimization("quality", "Stream at 480p", "Less decode + radio time", 0.30f, setOf(AppTask.VIDEO_STREAM)),
        Optimization("audio", "Use downloaded tracks", "Radio stays asleep", 0.10f, setOf(AppTask.MUSIC)),
        Optimization("hotspot", "Limit hotspot to 2.4 GHz", "Lower radio power", 0.15f, setOf(AppTask.HOTSPOT)),
        Optimization("sync", "Pause background sync", "Stops wakeups and refreshes", 0.35f, emptySet(), true),
        SAVER
    )

    fun relevant(tasks: Set<AppTask>): List<Optimization> =
        all.filter { it.appliesToBackground || it.appliesTo.any { t -> t in tasks } }
}

data class DeviceProfile(
    val capacityMah: Float,
    val factor: Float,      // learned multiplier: this phone vs. the nominal phone
    val samples: Int
) {
    val confidence: Float get() = (samples / 200f).coerceIn(0f, 1f)
}

data class PlanRequest(
    val tasks: Set<AppTask>,
    val durationMin: Int,
    val startLevel: Int,
    val chargeInMin: Int?
)

data class Forecast(
    val drawMa: Float,
    val minutesLeft: Float,     // minutes until the 3% reserve
    val finalLevel: Float,
    val probability: Float,
    val curve: List<Float>      // battery % per minute
)

data class PlanResult(
    val request: PlanRequest,
    val horizon: Int,
    val baseline: Forecast,
    val saver: Forecast,
    val twin: Forecast,
    val applied: List<Optimization>,
    val gainedVsNormal: Int,
    val gainedVsSaver: Int,
    val baselineVerdict: String,
    val twinVerdict: String
)