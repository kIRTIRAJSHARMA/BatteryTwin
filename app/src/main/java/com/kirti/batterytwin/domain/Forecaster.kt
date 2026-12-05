package com.kirti.batterytwin.domain

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** The "digital twin": simulates future energy use of a planned workload. */
object Forecaster {
    const val RESERVE = 3f
    private const val NOMINAL_SCREEN_ON_MA = 350f

    /** Personalises the model using this phone's own measured screen-on draw. */
    fun buildProfile(
        capacityMah: Float,
        avgScreenOnMa: Float?,
        screenOnSamples: Int,
        totalSamples: Int
    ): DeviceProfile {
        val factor = if (avgScreenOnMa != null && screenOnSamples >= 5)
            (avgScreenOnMa / NOMINAL_SCREEN_ON_MA).coerceIn(0.6f, 1.6f) else 1f
        return DeviceProfile(capacityMah, factor, totalSamples)
    }

    /** Total draw in mA. Overlapping tasks share screen/radios, so extras count at 75%. */
    fun drawMa(tasks: Set<AppTask>, opts: List<Optimization>, p: DeviceProfile): Float {
        val costs = tasks.map { t ->
            val saved = opts.filter { t in it.appliesTo }
                .fold(0f) { a, o -> a + o.savings }.coerceAtMost(0.5f)
            t.baseMa * (1f - saved)
        }.sortedDescending()
        val active = if (costs.isEmpty()) 0f else costs.first() + 0.75f * costs.drop(1).sum()
        val bgSaved = opts.filter { it.appliesToBackground }
            .fold(0f) { a, o -> a + o.savings }.coerceAtMost(0.6f)
        val bg = BACKGROUND_MA * (1f - bgSaved)
        return (active + bg) * p.factor
    }

    private fun forecast(req: PlanRequest, opts: List<Optimization>, p: DeviceProfile): Forecast {
        val draw = drawMa(req.tasks, opts, p)
        val horizon = min(req.durationMin, req.chargeInMin ?: Int.MAX_VALUE)

        val curve = (0..horizon).map { t ->
            (req.startLevel - draw * t / 60f / p.capacityMah * 100f).coerceAtLeast(0f)
        }
        val usablePct = max(0f, req.startLevel - RESERVE)
        val available = usablePct / 100f * p.capacityMah
        val needed = draw * horizon / 60f
        val minutesLeft = available / draw * 60f

        // More learned data = tighter uncertainty band
        val sigma = when {
            p.samples < 20 -> 0.25f
            p.samples < 200 -> 0.15f
            else -> 0.10f
        }
        val prob = if (needed <= 0f) 1f else phi((available / needed - 1f) / sigma)

        return Forecast(draw, minutesLeft, curve.last(), prob, curve)
    }

    fun plan(req: PlanRequest, p: DeviceProfile): PlanResult {
        val horizon = min(req.durationMin, req.chargeInMin ?: Int.MAX_VALUE)
        val base = forecast(req, emptyList(), p)
        val saver = forecast(req, listOf(Optimizations.SAVER), p)
        val applied = Optimizations.relevant(req.tasks)
        val twin = forecast(req, applied, p)

        return PlanResult(
            request = req,
            horizon = horizon,
            baseline = base,
            saver = saver,
            twin = twin,
            applied = applied,
            gainedVsNormal = (twin.minutesLeft - base.minutesLeft).roundToInt(),
            gainedVsSaver = (twin.minutesLeft - saver.minutesLeft).roundToInt(),
            baselineVerdict = verdict(base, horizon),
            twinVerdict = verdict(twin, horizon)
        )
    }

    private fun verdict(f: Forecast, horizon: Int): String =
        if (f.minutesLeft >= horizon)
            "Makes it with ${f.finalLevel.roundToInt()}% left"
        else
            "Hits ${RESERVE.toInt()}% at ${f.minutesLeft.roundToInt()} min, " +
                    "${(horizon - f.minutesLeft).roundToInt()} min short"

    /** Standard normal CDF (Abramowitz-Stegun erf approximation). */
    private fun phi(z: Float): Float {
        val x = z / 1.4142135f
        val t = 1f / (1f + 0.3275911f * abs(x))
        val y = 1f - (((((1.061405429f * t - 1.453152027f) * t) + 1.421413741f) * t -
                0.284496736f) * t + 0.254829592f) * t * exp(-x * x)
        val erf = if (x >= 0f) y else -y
        return 0.5f * (1f + erf)
    }
}