package com.kirti.batterytwin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirti.batterytwin.data.BatteryStatus
import com.kirti.batterytwin.data.EnergyRepository
import com.kirti.batterytwin.data.local.BatterySample
import com.kirti.batterytwin.domain.AppTask
import com.kirti.batterytwin.domain.DeviceProfile
import com.kirti.batterytwin.domain.Forecaster
import com.kirti.batterytwin.domain.PlanRequest
import com.kirti.batterytwin.domain.PlanResult
import com.kirti.batterytwin.domain.Preset
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlannerState(
    val tasks: Set<AppTask> = setOf(AppTask.NAVIGATION, AppTask.CAMERA, AppTask.VIDEO_REC),
    val durationMin: Int = 90,
    val chargeInMin: Int? = null,
    val useLive: Boolean = false,   // false = simulated level (best for demos)
    val simLevel: Int = 45
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repo: EnergyRepository
) : ViewModel() {

    private val whileSub = SharingStarted.WhileSubscribed(5000)

    val status: StateFlow<BatteryStatus?> =
        repo.liveStatus().stateIn(viewModelScope, whileSub, null)

    val history: StateFlow<List<BatterySample>> =
        repo.recent(120).stateIn(viewModelScope, whileSub, emptyList())

    val sampleCount: StateFlow<Int> =
        repo.sampleCount().stateIn(viewModelScope, whileSub, 0)

    val profile: StateFlow<DeviceProfile> = combine(
        status, repo.screenOnAvgMa(), repo.screenOnCount(), repo.sampleCount()
    ) { s, avg, onCount, total ->
        Forecaster.buildProfile(s?.capacityMah ?: 4000f, avg, onCount, total)
    }.stateIn(viewModelScope, whileSub, DeviceProfile(4000f, 1f, 0))

    private val _planner = MutableStateFlow(PlannerState())
    val planner: StateFlow<PlannerState> = _planner.asStateFlow()

    val result: StateFlow<PlanResult?> = combine(_planner, status, profile) { p, s, prof ->
        val level = if (p.useLive) s?.level else p.simLevel
        if (level == null || p.tasks.isEmpty()) null
        else Forecaster.plan(PlanRequest(p.tasks, p.durationMin, level, p.chargeInMin), prof)
    }.stateIn(viewModelScope, whileSub, null)

    // ---- planner actions ----
    fun toggleTask(t: AppTask) = _planner.update { s ->
        s.copy(tasks = if (t in s.tasks) s.tasks - t else s.tasks + t)
    }

    fun applyPreset(p: Preset) = _planner.update { it.copy(tasks = p.tasks, durationMin = p.minutes) }
    fun setDuration(min: Int) = _planner.update { it.copy(durationMin = min) }
    fun setChargeEnabled(on: Boolean) = _planner.update { it.copy(chargeInMin = if (on) 60 else null) }
    fun setChargeIn(min: Int) = _planner.update { it.copy(chargeInMin = min) }
    fun setUseLive(on: Boolean) = _planner.update { it.copy(useLive = on) }
    fun setSimLevel(level: Int) = _planner.update { it.copy(simLevel = level) }

    // ---- data actions ----
    fun seedDemo() = viewModelScope.launch { repo.seedDemo() }
    fun clearData() = viewModelScope.launch { repo.clear() }
}