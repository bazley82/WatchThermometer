# Galaxy Watch Thermometer

<p align="center">
  <img src="docs/assets/icon.png" width="128" alt="Thermometer App Icon">
</p>

A premium, minimalist thermometer application for the Samsung Galaxy Watch 6. This app utilizes the watch's infrared temperature sensor to provide real-time readings of both **Surface** (Object) and **Ambient** (Environmental) temperatures.

## Features
- **Dual Mode Sensing**: Measure the temperature of objects/surfaces and the surrounding air simultaneously.
- **Wear OS Optimized**: Native UI designed specifically for circular watch faces using modern Jetpack Compose.
- **Premium Aesthetics**: Featuring a sleek "glow" design and a custom high-resolution round icon.
- **Fast Connection**: Advanced state management for quick and reliable sensor linking.

## 🛠 Prerequisites & Hardware
- **Device**: Samsung Galaxy Watch 6 or newer.
- **SDK**: requires `samsung-health-sensor-api-1.4.1.aar` and `samsung-health-data-api-1.0.0.aar` (provided in `app/libs`).

## 🚀 Getting Started

### 1. Enable Samsung Health Developer Mode (Mandatory)
The infrared sensor is a "privileged" sensor. By default, regular apps cannot access it. You must enable Developer Mode within the Samsung Health app on the watch:
1. Open the **Samsung Health** app on your watch.
2. Scroll to the bottom and tap **Settings**.
3. Tap **About Samsung Health**.
4. **Tap the Version number 10 times quickly** until you see a message saying "Developer mode is on."
5. Restart the Thermometer app.

### 2. Permissions
When you launch the app for the first time, it will request **Body Sensors** permission. This is required for the hardware to release its data stream to the app.

## 📦 Installation / Sideloading

### Using the APK
If you have the `.apk` file (located in `releases/`), you can sideload it using ADB:
1. Enable **Developer Options** and **Wireless Debugging** on your watch.
2. Connect your computer to the watch via ADB:
   ```bash
   adb connect <watch_ip_address>
   ```
3. Install the APK:
   ```bash
   adb install thermometer-app.apk
   ```

### Building from Source
1. Clone this repository.
2. Open the project in **Android Studio**.
3. Ensure the Samsung SDK AAR files are in the `app/libs/` folder.
4. Click **Sync Project with Gradle Files**.
5. Press the **Run** (Green Play) button.

## 💫 About "Vibe Coding"
This project was developed using **Vibe Coding**—a highly collaborative, iterative process between a human developer and an AI Agent. Instead of rigid upfront specifications, the app's features (such as the general thermometer mode, layout optimizations, and premium iconography) were "felt out" and refined through live feedback and rapid prototyping. It's a blend of human intuition and AI execution.

## ⚖️ License
Personal/Educational use. Please refer to Samsung's terms of service regarding the use of their Privileged Health SDKs for production releases.
