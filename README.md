# LightONAlpha v0.1.0-alpha1 "XCADEY"

**LightONAlpha** is a manual and intelligent bike light controller for the **XCADEY Alpha 800** GPS cycling computer. Ported directly from the proven codebase of [LightONKaroo](https://github.com/JaJaJim/LightONKaroo), its primary purpose is to provide a customizable ride data field to toggle your configured ANT+ and Bluetooth (BLE) lights ON and OFF during your ride.

This project is created by **Peter Weber** using the **Google Gemini AI Agent**, incorporating BLE smart light protocol implementations for **iGPSPORT** and **Magicshine** lights and direct radio access via the `xcadey-sdk`.

## 🚀 Features
- **XCADEY Alpha 800 Extension Integration**: Built on the official `xcadey-sdk`, utilizing `BIND_XCADEY_EXTENSION` permissions and `FieldValue.graphic(remoteViews)` custom data field rendering.
- **Direct Hardware Radio Access**: Uses `requestRadio(ExtensionRadio.ANT)` and `requestRadio(ExtensionRadio.BLUETOOTH)` for direct hardware radio control.
- **Real-Time Data Field Status Indicators**:
  - **G-Brake Light Indicator**: Displays real-time **`G-BRAKE`** text in XCADEY Red while decelerating above configured G-sensitivity threshold.
  - **Speed-Adaptive Mode Indicator**: Displays **`SECONDARY`** when exceeding target GPS speed and automatically reverts to **`PRIMARY`** when speed drops below threshold.
- **iGPSPORT & Magicshine Smart Light Integration**: Dedicated Bluetooth BLE stacks for iGPSPORT VS-series and Magicshine smart lights.
- **In-Card Direct Light Configuration**: Jetpack Compose Settings UI for Primary ON, Secondary ON, OFF state, Display Name, and Threat Warning Mode.

## 🛠 Build & Install
1. **Clone & Open**: Open `LightONAlpha` in **Android Studio** (Ladybug 2024.2.1+ recommended).
2. **Build Debug APK**: `./gradlew assembleDebug`
3. **Install on XCADEY Alpha 800**: `adb install app/build/outputs/apk/debug/app-debug.apk`

## 📜 License & Credits
- Licensed under the **MIT License**.
- **XCADEY Studio** ([XCADEY-Studio](https://github.com/XCADEY-Studio)): Authors of [xcadey-sdk](https://github.com/XCADEY-Studio/xcadey-sdk).
- **Tiago Fontes Dias** ([tiagodias00](https://github.com/tiagodias00)): Author of [igpsport-karoo](https://github.com/tiagodias00/igpsport-karoo) (MIT License).
- **Dennis Straßer** ([derstrassi](https://github.com/derstrassi)): Author of [KarooFireFly](https://github.com/derstrassi/karoofirefly) (MIT License).
- **Peter Weber** ([JaJaJim](https://github.com/JaJaJim)): Project maintainer of LightONAlpha & LightONKaroo.
