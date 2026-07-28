# AuditEngine — Technical Reference

## Overview

`AuditEngine` is the core analysis component of Nexus. It encapsulates all device interrogation logic, executing a four-sector vulnerability audit as a reactive `Flow<ScanUpdate>` stream. This enables real-time progressive UI updates without polling or callback hell.

**File:** `app/src/main/java/com/example/security/AuditEngine.kt`  
**Package:** `com.example.security`

---

## Public API

### `performFullSecurityAudit(): Flow<ScanUpdate>`

Executes the complete 4-sector audit pipeline. Emissions occur progressively throughout the scan, allowing the UI to display live progress and results.

**Returns:** A cold `Flow<ScanUpdate>` that runs on `Dispatchers.IO`

**Emission order:**
1. `ScanUpdate.Progress` — percentage progress + status text
2. `ScanUpdate.Log` — timestamped console log entries
3. `ScanUpdate.SystemAudit` — system vulnerability results (after Sector 1)
4. `ScanUpdate.AppsAudit` — incremental app scan updates (during Sector 2)
5. `ScanUpdate.PortsAudit` — port scan results (after Sector 3)
6. `ScanUpdate.FileAudit` — file exposure results (after Sector 4)
7. `ScanUpdate.Completed` — terminal emission

**Usage:**
```kotlin
auditEngine.performFullSecurityAudit().collect { update ->
    when (update) {
        is ScanUpdate.Progress -> updateProgress(update.percentage, update.currentAction)
        is ScanUpdate.SystemAudit -> updateSystemVulns(update.items)
        is ScanUpdate.AppsAudit -> updateApps(update.apps)
        is ScanUpdate.PortsAudit -> updatePorts(update.ports)
        is ScanUpdate.FileAudit -> updateFiles(update.files)
        is ScanUpdate.Log -> appendLog(update.log)
        is ScanUpdate.Completed -> finalize()
    }
}
```

---

### `remediateFileExposures(): Int`

Deletes all files with sensitive extensions from the application's private cache and files directories.

**Returns:** Count of files successfully deleted  
**Runs on:** `Dispatchers.IO` (suspend function)

**Target directories:**
- `context.cacheDir` — App-private cache directory
- `context.filesDir` — App-private files directory

**Flagged extensions:** `.db`, `.conf`, `.config`, `.json`, `.key`, `.log`, `.credential`, `.xml`

---

### `createHarmlessCacheLeakers()`

Pre-populates the app's cache with harmless test configuration files before the directory scan. This ensures the file exposure sector always has something to detect and demonstrate remediation on a clean device. Files are deleted if they already exist (idempotent).

**Created files:**
- `cacheDir/nexus_sandbox_debug.json`
- `cacheDir/app_endpoint_config.conf`
- `filesDir/remediation_test_trace.log`

> This is a deliberate design choice to guarantee the file hardening demonstration is always functional, regardless of the device's actual cache state.

---

## Sector 1: System Integrity Audit

**Progress range:** 0% → 25%

Four sequential checks are performed using Android system APIs:

### Root / Superuser Detection

**Method:** Binary path existence check + `Runtime.exec("which su")`

```kotlin
val rootPaths = arrayOf(
    "/system/bin/su", "/system/xbin/su", "/sbin/su",
    "/system/sd/xbin/su", "/system/bin/failsafe/su",
    "/data/local/xbin/su", "/data/local/bin/su", "/data/local/su",
    "/system/app/Superuser.apk", "/system/app/superuser.apk",
    "/system/app/Kinguser.apk", "/system/app/kinguser.apk"
)
```

| Result | Severity | Score Impact |
|--------|----------|-------------|
| Root binary found | `CRITICAL` | 75 pts |
| `which su` returns 0 | `CRITICAL` | 75 pts |
| No indicators | `SAFE` | 0 pts |

### Developer Options Detection

**Method:** `Settings.Global.getInt(contentResolver, "development_settings_enabled", 0)`

| Result | Severity | Score Impact |
|--------|----------|-------------|
| Value = 1 (active) | `LOW` | 10 pts |
| Value = 0 (inactive) | `SAFE` | 0 pts |

### ADB USB Debugging Detection

**Method:** `Settings.Global.getInt(contentResolver, Settings.Global.ADB_ENABLED, 0)`

| Result | Severity | Score Impact |
|--------|----------|-------------|
| Value = 1 (enabled) | `HIGH` | 50 pts |
| Value = 0 (disabled) | `SAFE` | 0 pts |

### Lock Screen Security Check

**Method:** `KeyguardManager.isDeviceSecure`

| Result | Severity | Score Impact |
|--------|----------|-------------|
| Not secure (no PIN/pattern/biometric) | `HIGH` | 50 pts |
| Secure lock configured | `SAFE` | 0 pts |

---

## Sector 2: Application Permissions Audit

**Progress range:** 25% → 60%

Iterates all installed applications (up to 40 user-space apps) via `PackageManager`.

### Risk Scoring Algorithm

```
baseRiskScore = when (highRiskPermissionCount) {
    >= 4  -> 90
    == 3  -> 70
    == 2  -> 45
    == 1  -> 25
    else  -> 10
} + if (targetSdk < 30) 10 else 0    // Penalize outdated SDK targets

finalRiskScore = if (isVerifiedSource) 0 else baseRiskScore.coerceIn(0, 100)
```

### Verified Installer Trust Policy

An app is considered a **verified source** if:
- `(appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0` (OEM system app), OR
- Installer package = `com.android.vending` (Google Play Store), OR
- Package name starts with `com.google.android`, OR
- Package name starts with `com.android.`, OR
- Package name = `com.android.chrome`

Verified apps are assigned `riskScore = 0` and `Severity.SAFE` regardless of permissions.

### High-Risk Permission Database

| Permission | Category |
|-----------|---------|
| `READ_SMS` / `RECEIVE_SMS` / `SEND_SMS` | Communication interception |
| `CAMERA` | Visual surveillance |
| `RECORD_AUDIO` | Audio surveillance |
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | Location tracking |
| `SYSTEM_ALERT_WINDOW` | UI overlay attacks |
| `RECEIVE_BOOT_COMPLETED` | Persistence / autostart |
| `QUERY_ALL_PACKAGES` | App enumeration |
| `REQUEST_INSTALL_PACKAGES` | Dropper capability |

### Risk Level Thresholds

| Score Range | Severity | Description |
|-------------|---------|-------------|
| 0 | `SAFE` | Verified source or no high-risk permissions |
| 1–19 | `SAFE` | Minimal risk |
| 20–44 | `LOW` | Minor permission concerns |
| 45–74 | `MEDIUM` | Notable permission holdings |
| 75–100 | `HIGH` | Multiple high-risk permissions or critical combinations |

---

## Sector 3: Network Port Audit

**Progress range:** 60% → 80%

Probes 9 loopback ports using Java TCP socket connections with a 45ms timeout.

### Probe Implementation

```kotlin
testSocket = Socket()
testSocket.connect(InetSocketAddress("127.0.0.1", port), 45)
```

A successful connection indicates an active listener on that port. Connection refusal or timeout indicates no listener (secure posture).

### Audited Ports

| Port | Service | Risk Level if Open |
|------|---------|-------------------|
| 21 | FTP | HIGH |
| 22 | SSH | MEDIUM |
| 23 | Telnet | HIGH |
| 80 | HTTP | MEDIUM |
| 443 | HTTPS | MEDIUM |
| 1080 | SOCKS Proxy | MEDIUM |
| 3306 | MySQL | MEDIUM |
| 5555 | ADB Network | HIGH |
| 8080 | HTTP Alternate | MEDIUM |

---

## Sector 4: File & Directory Exposure

**Progress range:** 80% → 100%

Scans four target directories for files with sensitive extensions.

### Target Directories

| Directory | Description |
|----------|-------------|
| `/sdcard/Download` | User download directory |
| `/sdcard/Documents` | User documents directory |
| `context.cacheDir` | App-private cache |
| `context.filesDir` | App-private files |

### SHA-256 Integrity Computation

For each flagged file, the engine computes a SHA-256 hash using Java `MessageDigest`:

```kotlin
val digest = MessageDigest.getInstance("SHA-256")
// Reads file in 8192-byte chunks
val hashBytes = digest.digest()
hashBytes.joinToString("") { "%02x".format(it) }
```

The first 12 characters of the hash are recorded in the audit log as a file integrity signature.

### Exposure Risk Thresholds

| Exposed File Count | Severity | Score Impact |
|-------------------|---------|-------------|
| 0 | `SAFE` | 0 pts |
| 1–4 | `MEDIUM` | 25 pts |
| 5+ | `HIGH` | 50 pts |

---

## ScanUpdate Sealed Class

All emissions from `performFullSecurityAudit()` are typed subclasses of `ScanUpdate`:

```kotlin
sealed class ScanUpdate {
    data class Progress(val percentage: Float, val currentAction: String) : ScanUpdate()
    data class SystemAudit(val items: List<VulnerabilityPoint>) : ScanUpdate()
    data class AppsAudit(val apps: List<ScannedApp>) : ScanUpdate()
    data class PortsAudit(val ports: List<PortAuditResult>) : ScanUpdate()
    data class FileAudit(val files: List<VulnerabilityPoint>) : ScanUpdate()
    data class Log(val log: LogEntry) : ScanUpdate()
    object Completed : ScanUpdate()
}
```

---

## Log Level Semantics

| Level | Meaning |
|-------|---------|
| `INFO` | Normal audit progress information |
| `WARN` | Potential issue detected or user action required |
| `ALERT` | Active vulnerability confirmed |
| `SUCCESS` | Check passed or remediation completed |
