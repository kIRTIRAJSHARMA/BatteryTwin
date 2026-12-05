@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.kirti.batterytwin.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kirti.batterytwin.domain.AppTask
import com.kirti.batterytwin.domain.PRESETS
import com.kirti.batterytwin.policy.PolicyApplier
import com.kirti.batterytwin.ui.components.AxisLineChart
import com.kirti.batterytwin.ui.components.ChartSeries
import com.kirti.batterytwin.ui.components.PillButton
import com.kirti.batterytwin.ui.components.SectionCard
import com.kirti.batterytwin.ui.components.StatCard
import com.kirti.batterytwin.ui.components.TagPill
import com.kirti.batterytwin.ui.theme.Palette
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun PlannerScreen(vm: MainViewModel) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val state by vm.planner.collectAsStateWithLifecycle()
    val result by vm.result.collectAsStateWithLifecycle()
    val status by vm.status.collectAsStateWithLifecycle()

    val progress = remember { Animatable(0f) }
    var applied by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text(
                "Will I make it?",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Pick your plan. BatteryTwin forecasts the drain, then rewrites device behaviour to get you through.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PRESETS) { p ->
                AssistChip(
                    onClick = { vm.applyPreset(p) },
                    label = { Text(p.name) },
                    shape = RoundedCornerShape(50),
                    border = null,
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = Palette.TealTint,
                        labelColor = Palette.TealDeep
                    )
                )
            }
        }

        SectionCard("What will you do?", icon = Icons.Filled.Layers) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppTask.values().forEach { t ->
                    FilterChip(
                        selected = t in state.tasks,
                        onClick = { vm.toggleTask(t) },
                        label = { Text("${t.emoji} ${t.label}") },
                        shape = RoundedCornerShape(50)
                    )
                }
            }
        }

        SectionCard("For how long: ${state.durationMin} min") {
            Slider(
                value = state.durationMin.toFloat(),
                onValueChange = { vm.setDuration(((it / 5f).roundToInt() * 5).coerceIn(15, 240)) },
                valueRange = 15f..240f
            )
        }

        SectionCard("Charging opportunity") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = state.chargeInMin != null, onCheckedChange = { vm.setChargeEnabled(it) })
                Text(
                    if (state.chargeInMin != null) "I can charge in ${state.chargeInMin} min"
                    else "No charger in sight",
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
            state.chargeInMin?.let { c ->
                Slider(
                    value = c.toFloat(),
                    onValueChange = { vm.setChargeIn(((it / 5f).roundToInt() * 5).coerceIn(15, 360)) },
                    valueRange = 15f..360f
                )
            }
        }

        SectionCard("Starting battery") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = state.useLive, onCheckedChange = { vm.setUseLive(it) })
                Text(
                    if (state.useLive) "Using live battery (${status?.level ?: "--"}%)"
                    else "Simulated: ${state.simLevel}%",
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
            if (!state.useLive) {
                Slider(
                    value = state.simLevel.toFloat(),
                    onValueChange = { vm.setSimLevel(it.roundToInt().coerceIn(5, 100)) },
                    valueRange = 5f..100f
                )
            }
        }

        val r = result
        if (r == null) {
            Text("Pick at least one activity.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            SectionCard("Verdict · ${r.horizon} min plan", icon = Icons.Filled.Timeline) {
                VerdictRow(
                    "Normal phone", r.baselineVerdict,
                    if (r.baseline.minutesLeft >= r.horizon) Palette.Twin else Palette.Normal
                )
                VerdictRow(
                    "With BatteryTwin", r.twinVerdict,
                    if (r.twin.minutesLeft >= r.horizon) Palette.Twin else Palette.Saver
                )
            }

            SectionCard("Forecast", icon = Icons.Filled.BarChart) {
                AxisLineChart(
                    series = listOf(
                        ChartSeries("Normal", r.baseline.curve, Palette.Normal),
                        ChartSeries("Battery saver", r.saver.curve, Palette.Saver),
                        ChartSeries("BatteryTwin", r.twin.curve, Palette.Twin, fill = true)
                    ),
                    height = 200.dp,
                    marker = if (progress.value > 0f) progress.value else null
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Legend("Normal", Palette.Normal)
                    Legend("Battery saver", Palette.Saver)
                    Legend("BatteryTwin", Palette.Twin)
                }
                if (progress.value > 0f) {
                    val idx = (progress.value * (r.twin.curve.size - 1)).roundToInt()
                        .coerceIn(0, r.twin.curve.size - 1)
                    Text(
                        "t = $idx min  ·  Normal ${r.baseline.curve[idx].roundToInt()}%  ·  " +
                                "Twin ${r.twin.curve[idx].roundToInt()}%",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PillButton(
                    text = "Demo fast-forward",
                    onClick = {
                        scope.launch {
                            progress.snapTo(0.001f)
                            progress.animateTo(1f, tween(8000, easing = LinearEasing))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    filled = false,
                    icon = Icons.Filled.PlayArrow
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    label = "Completion chance",
                    value = "${(r.baseline.probability * 100).roundToInt()}% → ${(r.twin.probability * 100).roundToInt()}%",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Minutes gained",
                    value = "+${r.gainedVsNormal}",
                    modifier = Modifier.weight(1f),
                    container = Palette.OrangeTint
                )
            }
            Text(
                "+${r.gainedVsSaver} min vs. plain battery saver",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SectionCard("Adaptive plan", icon = Icons.Filled.Layers) {
                r.applied.forEach { o ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TagPill("−${(o.savings * 100).roundToInt()}%")
                        Column(Modifier.weight(1f)) {
                            Text(o.title, fontWeight = FontWeight.SemiBold)
                            Text(
                                o.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            PillButton(
                text = if (applied) "Plan applied ✓" else "Apply plan",
                onClick = {
                    applied = true
                    message = if (PolicyApplier.dimBrightness(ctx, 40)) {
                        "Plan active. Screen dimmed to 40%. Turn on battery saver below for the rest."
                    } else {
                        PolicyApplier.requestWrite(ctx)
                        "Allow 'Modify system settings' for BatteryTwin, come back and tap Apply again."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PillButton(
                    "Battery saver", { PolicyApplier.openBatterySaver(ctx) },
                    Modifier.weight(1f), filled = false
                )
                PillButton(
                    "Restore",
                    {
                        applied = false
                        message = if (PolicyApplier.restoreBrightness(ctx)) "Brightness restored."
                        else "Permission needed to restore brightness."
                    },
                    Modifier.weight(1f), filled = false
                )
            }

            message?.let {
                Text(it, color = Palette.TealDeep, fontWeight = FontWeight.Medium)
            }
            Text(
                "Android doesn't let apps flip battery saver or change other apps' settings, so " +
                        "BatteryTwin applies brightness itself and guides you on the rest.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun VerdictRow(label: String, text: String, color: Color) {
    val textColor = if (color == Palette.Twin) Palette.TealDeep else color
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.10f)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text, fontWeight = FontWeight.Bold, color = textColor)
        }
    }
}

@Composable
private fun Legend(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(10.dp)) { drawCircle(color) }
        Text(
            label,
            modifier = Modifier.padding(start = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}