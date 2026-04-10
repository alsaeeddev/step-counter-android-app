# 🚶‍♂️ Step Counter App (Jetpack Compose)

A modern, beautifully designed **Step Counter (Pedometer) Android app** built using **Kotlin** and **Jetpack Compose**.
This app tracks daily steps, calculates distance & calories, and presents data with a **premium, Dribbble-inspired UI**.

---

## ✨ Features

* 📊 Real-time step tracking using device sensors
* 🎯 Daily step goal with progress indicator
* 🔥 Calories burned estimation
* 📍 Distance walked calculation
* 🔄 Reset step counter
* 💾 Persistent data storage
* ⚡ Smooth animations & micro-interactions

---

## 📸 Demo

<p align="center">
  <img src="demo.gif" alt="App Demo" width="300"/>
</p>


---

## 🛠️ Tech Stack

* **Language:** Kotlin
* **UI:** Jetpack Compose (Material 3)
* **Architecture:** MVVM
* **State Management:** ViewModel + State
* **Sensors:** Step Detector / Accelerometer
* **Storage:** DataStore

---


## 🔐 Permissions

Make sure the following permission is added in `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.ACTIVITY_RECOGNITION"/>
```

---


## 🚀 Future Improvements

* 📅 Step history & analytics
* 🏆 Achievements / badges system
* ☁️ Cloud sync
* 📊 Charts & insights

