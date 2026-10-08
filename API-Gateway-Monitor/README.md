# NT14 API Rate Limiter & Optimizer Platform

A complete, end-to-end API rate limiting and security monitoring platform comprising:
1. **Kotlin/Ktor Gateway Backend (`:gateway_server`)**: Production-grade rate limiter implementing Token Bucket + Sliding Window algorithms with real-time WebSocket telemetry and control-plane REST APIs.
2. **Android Jetpack Compose Client (`:app`)**: Optimizer dashboard, dynamic rate-limit management, abuse detection, and live threat alerting.

---

## Repository Structure

```
├── app/                  # Android Jetpack Compose Application (com.cutm.nt14)
│   ├── src/main/java/com/cutm/nt14/
│   │   ├── data/local/   # Room DB (Entities, DAOs: RequestLog, RateLimit, AbuseEvent)
│   │   ├── data/remote/  # GatewayWebSocketClient, Google Sheets Sync
│   │   ├── domain/       # AbuseDetector, RateLimitOptimizer
│   │   └── ui/           # Compose Dashboard, Endpoints, RateLimits, Security Incidents
├── gateway_server/       # Kotlin/Ktor Rate Limiter Backend Service
│   ├── src/main/kotlin/
│   │   ├── algorithms/   # Thread-safe TokenBucket & SlidingWindow
│   │   ├── core/         # RateLimiter (Decision 4a AND logic), WebSocketManager
│   │   ├── models/       # Shared @Serializable Models & GatewayEvent
│   │   ├── routes/       # DemoRoutes, RuleRoutes, SimulateRoutes, EventsWebSocket
│   │   └── tools/        # SimulateTraffic CLI test runner
│   └── src/test/kotlin/  # Unit tests
└── settings.gradle.kts   # Root multi-project build orchestrating :app and :gateway_server
```

---

## Quick Start

### 1. Launch Gateway Backend
```powershell
.\gradlew.bat :gateway_server:run
```
Server starts on `http://0.0.0.0:8000`.

### 2. Verify with CLI Simulator
```powershell
.\gradlew.bat :gateway_server:runSimulate
```

### 3. Run Android Application

#### Option A: On Android Emulator
Open the project in Android Studio and run `:app` on an Android Emulator. The app connects to the gateway via loopback address `10.0.2.2:8000` by default.

#### Option B: On Physical Android Phone

**Method 1: USB Connection (Recommended)**
1. Enable **USB Debugging** on your phone (*Settings -> Developer Options -> USB Debugging*).
2. Connect your phone to your PC via USB cable.
3. Run the following command in PowerShell/Terminal to forward port 8000:
   ```powershell
   adb reverse tcp:8000 tcp:8000
   ```
4. Run `:app` from Android Studio targeting your physical phone.
5. In the app top bar, tap **Host**, choose the **ADB (127.0.0.1)** preset (`127.0.0.1:8000`), and tap **Connect**.

**Method 2: Wi-Fi Connection**
1. Ensure both your phone and PC are connected to the same Wi-Fi network.
2. Find your PC's local IPv4 address (run `ipconfig` in PowerShell, e.g. `192.168.1.50`).
3. Make sure the Ktor server is running (`.\gradlew.bat :gateway_server:run`).
4. Run `:app` on your phone, tap **Host** in the top bar, enter your PC's IP (`<YOUR_PC_IP>:8000`), and tap **Connect**.
   *(If connection times out, ensure Windows Firewall allows incoming connections on port 8000).*

---

## Detailed Documentation
See [`gateway_server/README.md`](gateway_server/README.md) for full endpoint specifications, algorithm semantics, and header contracts.
