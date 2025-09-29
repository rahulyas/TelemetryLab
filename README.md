# 📱 TelemetryLab

> An Android demo application showcasing **performance monitoring** using the [JankStats](https://developer.android.com/jetpack/androidx/releases/metrics#jankstats) library.  
> Built with **Clean Architecture**, **MVVM**, **Dagger Hilt**, and **Jetpack Compose**.

---

## 🚀 Features
- 📊 **Frame Rendering Telemetry** using `JankStats`
- 🧩 **Clean Architecture + MVVM**
- 🗄 **Dependency Injection** with Dagger & Hilt
- 🎨 **Jetpack Compose UI**
- 🧪 **Rolling Jank Percentage Calculation**
- 📖 Code structured for learning & scalability

---

## 🏗️ Tech Stack
- **Kotlin**
- **Jetpack Compose**
- **MVVM + Clean Architecture**
- **Dagger Hilt** (for DI)
- **AndroidX JankStats**
- **Coroutines + Flows**

---

## 📸 Screenshots

| Screen_1 | Screen_2 | Screen_3 |
|-----------|------------|------------------|
| <img src="https://github.com/user-attachments/assets/15f15ba6-af92-4931-835a-9109a7c58eda" width="250"/> | <img src="https://github.com/user-attachments/assets/ad4c0f01-39c6-48e7-8d94-4fc5b84cae51" width="250"/> | <img src="https://github.com/user-attachments/assets/ad1c2372-74cc-44c9-958a-30f972e4f114" width="250"/> |

---

## 📂 Project Structure
```
TelemetryLab/
│
├── data/                # Data sources, managers
│   └── monitoring/      # JankStats Manager
│
├── di/                  # Hilt modules
│
├── domain/              # Use cases, entities
│
├── presentation/        # UI layer (Compose Screens, ViewModels)
│   └── screen/
│
└── ui/theme/            # Theming for Compose
```

---

## ⚡ JankStats Integration
This app uses `JankStats` to monitor UI performance:

```kotlin
jankStats = JankStats.createAndTrack(window) { frameData ->
    jankMetrics.add(frameData)
    jankHistory.addLast(frameData.isJank)
}
```

And exposes a **rolling jank percentage**:

```kotlin
fun getJankPercentage(): Float {
    if (jankHistory.isEmpty()) return 0f
    val jankCount = jankHistory.count { it }
    return (jankCount.toFloat() / jankHistory.size) * 100f
}
```

---

## 🛠️ Setup
1. Clone the repository  
   ```bash
   git clone https://github.com/rahulyas/TelemetryLab.git
   ```
2. Open in **Android Studio Ladybug+**  
3. Sync Gradle & Run on a device/emulator  

---

## 🙌 Contributing
Pull requests are welcome! For major changes, open an issue first to discuss what you’d like to change.  

---

## 📄 License
This project is licensed under the MIT License.  
