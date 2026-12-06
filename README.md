<img width="717" height="1600" alt="image" src="https://github.com/user-attachments/assets/ac477cca-6dea-44a6-9bf2-082cfc3d1598" /><img width="717" height="1600" alt="image" src="https://github.com/user-attachments/assets/2cf8cae8-7ee8-4cda-99fa-97dc58f061b8" />


<div align="center">

# 🔋 BatteryTwin

### Your phone should know if it'll survive your day *before* it dies.

**Predictive battery intelligence for Android**

## The problem

Your phone tells you "Battery is low" when the battery is already low. That's too late.

What you actually want to know is:

> *"I'm about to use navigation, camera and video for the next 90 minutes. Will my phone make it?"*

Nothing on a normal phone answers that. BatteryTwin does.

## What BatteryTwin does

You tell it what you're about to do. It simulates the future and tells you honestly whether you'll make it. If you won't, it builds a plan to get you there.

1. **Pick your plan.** Choose tasks like navigation, camera, video recording or gaming, plus how long you'll do them.
2. **Get the verdict.** For example: *"Normal phone hits 3% at 62 min, 28 min short."*
3. **Get a rescue plan.** It suggests dimming the screen, recording at 1080p instead of 4K, balanced GPS, pausing background sync, and more.
4. **See the difference.** A chart compares three futures: a normal phone, plain battery saver, and BatteryTwin.

### Example from the demo

| Scenario | Nav + Camera + Video, 90 min, starting at 45% |
|---|---|
| Normal phone | Dies at 62 min, **28 min short** |
| Plain battery saver | Better, but still short |
| **BatteryTwin** | **Makes it with 5% left** |
| Completion chance | **2% → 60%** |
| Minutes gained | **+32 min** (+25 min vs. plain battery saver) |

## Features

- 📈 **Live battery monitor:** level, real current draw (mA), temperature, and a history chart
- 🧠 **A twin that learns your phone:** estimates your real battery capacity and how your phone drains compared with an average phone
- 🔮 **Forecast engine:** simulates the drain of your planned tasks minute by minute
- 🎯 **Completion probability:** a chance of finishing, with an uncertainty band that tightens as it learns
- 🔌 **Charging-aware:** tell it you can plug in at a certain time and it plans around that
- ⚡ **Adaptive plan:** 9 optimizations, applied only where they matter for your tasks
- 🎬 **Demo fast-forward:** watch the three battery curves play out in seconds instead of hours
- 🔒 **Fully on-device:** no account, no server, and your data never leaves the phone

## How it works

```
Android system APIs (BatteryManager, PowerManager)
            │
            ▼
   Monitor Service  ──►  Room database (battery samples)
            │
            ▼
   Learning: battery capacity + "your phone vs. average" factor
            │
            ▼
   Forecaster (the digital twin simulation)
            │
            ▼
   Adaptive plan  ──►  Apply: dim screen, open battery saver
            │
            ▼
   Compose UI: Monitor tab + Planner tab
```

**The forecast, in plain words:**
Each task has a typical power draw (video recording is heavy, music is light). Overlapping tasks share the screen and radios, so extra tasks count at 75%. The total is scaled by a factor learned from your phone's own measured drain. The app then works out when the battery would reach a 3% reserve, and how likely you are to finish given the uncertainty.

## Tech stack

| Layer | Tech |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM + Repository |
| Dependency injection | Hilt |
| Local storage | Room (SQLite) |
| Async | Coroutines, Flow / StateFlow |
| Background | Foreground Service |
| Android APIs | BatteryManager, PowerManager, Settings.System |

## Project structure

```
app/src/main/java/com/kirti/batterytwin/
├── data/        battery reader, repository, Room database
├── di/          Hilt module
├── domain/      models + Forecaster (the twin)
├── policy/      applies the plan to the device
├── service/     foreground monitoring service
└── ui/          screens, view model, theme, components

