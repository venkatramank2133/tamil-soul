# Tamil Soul OS — Android (Kotlin + Jetpack Compose)

**Manithanai Kaappom!** — An offline-first tactical emergency communication console rewritten natively for Android with Kotlin and Jetpack Compose.

## Features

1. **Walkie Talkie (PMR446)**: Channels 1–16 selector (`446.00625`–`446.19375 MHz`) with tap-to-talk and press-and-hold-to-talk gestures, live microphone RMS level metering via `AudioRecord`, and haptic feedback.
2. **GPS - Offline Location**: Retrieves device coordinates offline via Android `LocationManager` (`GPS_PROVIDER` / `NETWORK_PROVIDER`) with runtime location permission handling.
3. **Mesh Chain**: Inspects local Wi-Fi/connectivity interfaces and runs local DNS-SD peer discovery (`NsdManager`) for nearby Tamil Soul OS nodes.
4. **Robot Mode + Shield**: Toggles stealth offline Shield mode persisted via DataStore, updating the live status banner (`MANITHAN - SAFE` vs `ROBOT MODE ON - Invisible!`).
5. **SOS - Emergency**: Triggers an emergency beacon alert with haptic SOS pulse, attaches captured GPS coordinates and emergency notes, and supports system share dispatch.
6. **Emergency Message**: Save, view, attach to SOS, and delete offline emergency notes in Tamil or English, persisted locally with Jetpack DataStore.
