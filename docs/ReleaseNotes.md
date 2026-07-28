# Release Notes

## v1.0.0 — Initial Public Release

**Release Date:** July 2026  
**Minimum SDK:** Android 7.0 (API 24)  
**Target SDK:** Android 16 (API 36)

---

### What's New

This is the first public release of Nexus — Android Security Toolkit.

#### Core Audit Engine
- **Sector 1 — System Integrity:** Detects root/superuser binaries, active Developer Options, USB debugging (ADB), and missing lock screen authentication
- **Sector 2 — App Permissions (AV):** Enumerates installed applications, scores high-risk permission combinations, and classifies by installer provenance
- **Sector 3 — Network Socket Audit:** Probes 9 loopback ports (21, 22, 23, 80, 443, 1080, 3306, 5555, 8080) for active listeners
- **Sector 4 — File Exposure:** Scans Download, Documents, and app-private directories for sensitive file extensions with SHA-256 integrity hashing

#### Unified Hardening Score
- Dynamic 0–100% Secure Hardening Index
- Severity-weighted deductions per vulnerability
- Three status labels: `CYBER SANITIZED`, `EXPOSURES IDENTIFIED`, `ACTION REQUIRED`

#### Remediation Engine
- Per-vulnerability guided remediation actions
- One-tap Settings deep-links for system fixes
- Automated file sanitization for exposed configuration files
- Batch Harden mode — resolves all active vectors in a single action

#### Antivirus Shields Panel
- Real-Time File Shield toggle
- Web Exploit Safeguard toggle
- Heuristic Engine Dial (Standard / Aggressive / Deep Heuristic AI)
- Quarantine Vault — isolates flagged applications from the risk score

#### User Interface
- Material 3 dark cybersecurity theme
- Live console with timestamped log stream
- 8-tab navigation: Overview, System Integrity, Apps (AV), Suite Sockets, Exposed Files, Live Console, Security Hub, AV Shields
- Full vulnerability detail view with attack scenario and remediation plan
- App detail view with permission breakdown and quarantine controls

#### Privacy & Architecture
- 100% offline operation — no data transmitted
- No accounts, analytics, or telemetry
- Kotlin Coroutines + Flow for non-blocking background scanning
- MVVM architecture with AndroidX ViewModel + StateFlow

---

### Known Limitations

- App permissions scan limited to 40 apps per scan cycle to prevent UI freeze on large device installations
- Port probing uses a 45ms TCP timeout — very fast services may not respond in time on heavily loaded systems
- File exposure detection in `/sdcard/Download` and `/sdcard/Documents` requires storage permission on API ≤ 32; on API 33+ these directories are scanned via shared storage if accessible
- Root detection relies on known binary path heuristics and `which su` — custom root implementations that hide these paths will not be detected
- The AV Shields panel (Real-Time File Shield, Web Exploit Safeguard) represents monitoring state — actual background monitoring requires additional implementation in a future release

---

### Dependencies

| Library | Version | Purpose |
|---------|---------|---------|
| Jetpack Compose BOM | Latest | UI framework |
| AndroidX Activity Compose | Latest | Compose activity integration |
| Material 3 | Latest | Design system |
| AndroidX Lifecycle (ViewModel, Runtime) | Latest | MVVM architecture |
| Room | Latest | Local database (reserved for future use) |
| OkHttp + Retrofit + Moshi | Latest | HTTP client (reserved for future features) |
| Kotlin Coroutines | Latest | Async/Flow |
| Robolectric + Roborazzi | Latest | Testing |

---

## Upcoming

See [Roadmap](../README.md#roadmap) for planned features in v1.1 and v2.0.
