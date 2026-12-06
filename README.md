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
```

## Getting started

**You'll need:** Android Studio (recent version), JDK 17, and an Android device or emulator on Android 8.0+ (API 26+).

```bash
git clone https://github.com/kIRTIRAJSHARMA/BatteryTwin.git
```

1. Open the folder in Android Studio and let Gradle sync.
2. Run the `app` configuration on a device or emulator.

**Tips:**
- Use a **real phone** if you can. Emulators report fake battery values.
- On the Monitor tab, tap **Load demo data** so the twin has something to learn from straight away.
- To try the main demo, open the **Planner** tab and tap **Demo fast-forward**.
- For **Apply Plan** to dim the screen, allow *Modify system settings* for BatteryTwin when asked.

## Honest limitations

I'd rather be upfront than overclaim:

- **The per-task power numbers are estimates** for a mid-range phone. The app personalizes them with the learning factor, but they are not lab-measured on every device.
- **The forecast is a lightweight simulation**, not a deep learning model. It's fast, explainable and reliable.
- **Android doesn't let apps flip battery saver or change other apps' settings.** So BatteryTwin dims the screen itself and guides you to the rest.
- Real drain data only means something on a real device.

## What's next

- Learn separate drain costs per task from real usage, instead of one overall factor
- Pull the charging opportunity from your calendar or routine
- Home-screen widget with a one-tap "Will I make it?" check
- Estimate battery health over time

## Built for

**SNH: Build. Break. Innovate.** · App Development track · Problem **SNH-AD-03: BatteryTwin![Uploading image.png…]()
, Predictive Battery Intelligence**

## Author

**Kirti Raj Sharma**
B.Tech CSE (Data Science), C.V. Raman Global University, Bhubaneswar

[GitHub](https://github.com/kIRTIRAJSHARMA) · [Portfolio](https://portfoliodaily.netlify.app)

---

<div align="center">

*If BatteryTwin helped you or made you curious, a ⭐ would mean a lot.*

</div>
