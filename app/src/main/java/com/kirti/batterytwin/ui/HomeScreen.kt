package com.kirti.batterytwin.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kirti.batterytwin.service.MonitorService
import com.kirti.batterytwin.ui.components.AxisLineChart
import com.kirti.batterytwin.ui.components.BatteryRing
import com.kirti.batterytwin.ui.components.ChartSeries
import com.kirti.batterytwin.ui.components.PillButton
import com.kirti.batterytwin.ui.components.SectionCard
import com.kirti.batterytwin.ui.components.StatCard
import com.kirti.batterytwin.ui.theme.Palette
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HomeScreen(vm: MainViewModel) {
    val ctx = LocalContext.current
    val status by vm.status.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val count by vm.sampleCount.collectAsStateWithLifecycle()
    val running by MonitorService.running.collectAsStateWithLifecycle()

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        // start regardless: the service still works if notifications are denied
        MonitorService.start(ctx)
    }

    fun toggleMonitoring() {
        if (running) {
            MonitorService.stop(ctx)
            return
        }
        val needsPerm = Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        if (needsPerm) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        else MonitorService.start(ctx)
    }

    val levels = remember(history) { history.reversed().map { it.level.toFloat() } }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ---------- header ----------
        Column {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Palette.Ink)) { append("Battery") }
                    withStyle(SpanStyle(color = Palette.Teal)) { append("Twin") }
                },
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Battery Monitor & Usage Planner",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ---------- ring card ----------
        SectionCard {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                BatteryRing(
                    level = status?.level,
                    charging = status?.charging == true,
                    modifier = Modifier.size(148.dp)
                )
                VerticalDivider(Modifier.height(110.dp), color = MaterialTheme.colorScheme.outlineVariant)
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    InfoBlock(Icons.Filled.Timeline, "Monitoring", if (running) "Active" else "Off")
                    InfoBlock(Icons.Filled.Layers, "Confidence", "${(profile.confidence * 100).roundToInt()}%")
                }
            }
        }

        // ---------- live stats ----------
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                label = "Live draw",
                value = "${status?.currentMa?.roundToInt() ?: "--"} mA",
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Bolt
            )
            StatCard(
                label = "Temperature",
                value = String.format(Locale.US, "%.1f °C", status?.tempC ?: 0f),
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Thermostat,
                container = Palette.OrangeTint,
                accent = Palette.Orange
            )
        }

        // ---------- learned ----------
        SectionCard("What the twin has learned", icon = Icons.Filled.Layers) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LearnedItem(
                    label = "Capacity (mAh)",
                    value = "≈ ${profile.capacityMah.roundToInt()}",
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(Modifier.fillMaxHeight(), color = MaterialTheme.colorScheme.outlineVariant)
                LearnedItem(
                    label = "Your phone vs. nominal",
                    value = String.format(Locale.US, "×%.2f", profile.factor),
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(Modifier.fillMaxHeight(), color = MaterialTheme.colorScheme.outlineVariant)
                LearnedItem(
                    label = "Samples logged",
                    value = "$count",
                    sub = "Confidence: ${(profile.confidence * 100).roundToInt()}%",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // ---------- history ----------
        SectionCard("Battery history", icon = Icons.Filled.BarChart) {
            if (levels.size < 2) {
                Text(
                    "Start monitoring (or load demo data) to see your real drain curve.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                AxisLineChart(
                    series = listOf(ChartSeries("Level", levels, Palette.Teal, fill = true)),
                    height = 160.dp
                )
            }
        }

        // ---------- actions ----------
        PillButton(
            text = if (running) "Stop monitoring" else "Start monitoring",
            onClick = { toggleMonitoring() },
            modifier = Modifier.fillMaxWidth(),
            icon = if (running) Icons.Filled.Stop else Icons.Filled.PlayArrow
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PillButton("Load demo data", { vm.seedDemo() }, Modifier.weight(1f), filled = false)
            PillButton("Clear data", { vm.clearData() }, Modifier.weight(1f), filled = false)
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun InfoBlock(icon: ImageVector, label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LearnedItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    sub: String? = null
) {
    Column(modifier.padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        if (sub != null) {
            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}