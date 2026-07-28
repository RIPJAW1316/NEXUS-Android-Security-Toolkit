<div align="center">

<br/>

<img src="app/src/main/res/drawable/ic_nexus_logo.jpg" alt="Nexus Logo" width="120" height="120" style="border-radius: 20px;"/>

<br/><br/>

# NEXUS // Android Security Toolkit

### *Zero-Trust Device Auditing & Hardening Suite*

<br/>

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![API Level](https://img.shields.io/badge/API-24%2B-blue?style=for-the-badge)](https://developer.android.com/studio/releases/platforms)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-1.x-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![License](https://img.shields.io/badge/License-MIT-00C7B7?style=for-the-badge)](LICENSE)
[![Release](https://img.shields.io/badge/Release-v1.0.0-FF4455?style=for-the-badge)](https://github.com/yourusername/nexus-android-security-toolkit/releases)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM-FF6B35?style=for-the-badge)](docs/Architecture.md)
[![Offline](https://img.shields.io/badge/Network-100%25%20Offline-success?style=for-the-badge&logo=shield&logoColor=white)](#security-model)

<br/>

> **Nexus** is an enterprise-grade Android security auditing and device hardening toolkit.  
> It performs a recursive 4-sector vulnerability analysis — System Integrity, App Permissions,  
> Network Sockets, and File Exposure — delivering a unified **Secure Hardening Index** with  
> one-tap remediation. Entirely offline. No accounts. No telemetry. No data leaves your device.

<br/>

[**View Demo**](#demo) · [**Read Docs**](docs/) · [**Report Bug**](https://github.com/yourusername/nexus-android-security-toolkit/issues) · [**Request Feature**](https://github.com/yourusername/nexus-android-security-toolkit/issues)

<br/>

</div>

---

## Demo

<div align="center">

> *Demo recording coming soon. Screenshots available below.*

<!-- Replace the placeholder below with your demo GIF once recorded -->
<!-- <img src="assets/demo/demo.gif" alt="Nexus Demo" width="320"/> -->

</div>

---

## Table of Contents

- [Overview](#overview)
- [Why Nexus](#why-nexus)
- [Key Features](#key-features)
- [Security Capabilities](#security-capabilities)
- [Audit Workflow](#audit-workflow)
- [Architecture](#architecture)
- [Screenshots](#screenshots)
- [Technology Stack](#technology-stack)
- [Getting Started](#getting-started)
- [Project Structure](#project-structure)
- [Security Model](#security-model)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [License](#license)
- [Security Policy](#security-policy)
- [Disclaimer](#disclaimer)
- [Author](#author)

---

## Overview

Modern smartphones are the most sensitive attack surface in any organisation's security perimeter — containing credentials, financial data, private communications, and corporate secrets. Yet most device-level hardening tools are either deeply technical CLI utilities or expensive enterprise MDM platforms inaccessible to individual users and small teams.

**Nexus** closes this gap. It is a fully offline, privacy-first Android security toolkit that translates complex vulnerability analysis into actionable intelligence — with a single tap. Written in Kotlin with Jetpack Compose, it audits four critical attack sectors in real time and produces a unified **Secure Hardening Index** that communicates device posture at a glance.

---

## Why Nexus

| Challenge | Nexus Solution |
|-----------|----------------|
| Security tools require technical expertise | Visual dashboard with plain-English explanations |
| Enterprise tools are expensive and require accounts | Completely free, open-source, and account-free |
| Most tools only report, not remediate | One-tap guided remediation for every detected vector |
| Cloud-based scanners expose private device data | 100% offline architecture — no data ever transmitted |
| False positives on trusted apps cause confusion | Verified Installer Trust Policy auto-classifies Play Store apps as `0% RISK` |
| Debug states persist unnoticed | Real-time Developer Options and ADB monitoring |

---

## Key Features

- **Recursive 4-Sector Audit Engine** — Simultaneously analyzes System Integrity, App Permissions, Network Sockets, and File Exposure vectors in a single scan pass
- **Unified Hardening Score** — Computes a dynamic 0–100% Secure Hardening Index weighted by vulnerability severity
- **One-Tap Remediation** — Every detected vulnerability includes a guided remediation action or direct Settings deep-link
- **Batch Harden Mode** — Single-button sweep that resolves all active vectors simultaneously
- **Real-Time Live Console** — Timestamped audit log stream with `INFO`, `WARN`, `ALERT`, and `SUCCESS` severity levels
- **AV Shields Panel** — Toggle-able Real-Time File Shield and Web Exploit Safeguard modules
- **Quarantine Vault** — Isolate flagged applications from the risk score computation
- **Heuristic Engine Dial** — Three scanning depth levels: Standard, Aggressive, and Deep Heuristic AI
- **App Provenance Analysis** — Tracks installer origin (Google Play, OEM Firmware, Sideload) per application
- **SHA-256 File Integrity** — Computes cryptographic hashes for detected exposed configuration files
- **Zero Network Architecture** — No internet calls, no analytics, no accounts — scan data never leaves the device
- **Signature Database Feed** — Simulated AV signature update feed with 1.2M+ definition index

---

## Security Capabilities

<details open>
<summary><strong>Sector 01 — System & Kernel Integrity</strong></summary>

| Check | Method | Risk Weight |
|-------|--------|-------------|
| Superuser / Root Detection | Binary path scan + `which su` execution test | CRITICAL (75pts) |
| Developer Options Active | `Settings.Global.development_settings_enabled` | LOW (10pts) |
| ADB USB Debugging Active | `Settings.Global.ADB_ENABLED` | HIGH (50pts) |
| Insecure Lock Screen | `KeyguardManager.isDeviceSecure` | HIGH (50pts) |

</details>

<details>
<summary><strong>Sector 02 — Application Permissions (AV)</strong></summary>

| Check | Method | Risk Weight |
|-------|--------|-------------|
| High-Risk Permission Holdings | `PackageManager.GET_PERMISSIONS` enumeration | Variable (10–90pts) |
| Installer Provenance Tracking | `getInstallSourceInfo()` / `getInstallerPackageName()` | Modifies risk score |
| Sideload Detection | Non-Play Store installer origin flagging | Increases risk score |
| Target SDK Penalty | Apps targeting SDK < 30 receive +10pt penalty | Additive |

**High-Risk Permission Database:** `READ_SMS`, `RECEIVE_SMS`, `SEND_SMS`, `CAMERA`, `RECORD_AUDIO`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `SYSTEM_ALERT_WINDOW`, `RECEIVE_BOOT_COMPLETED`, `QUERY_ALL_PACKAGES`, `REQUEST_INSTALL_PACKAGES`

</details>

<details>
<summary><strong>Sector 03 — Network Socket Audit</strong></summary>

| Port | Service | Risk if Open |
|------|---------|-------------|
| 21 | FTP — File Transfer Protocol | HIGH |
| 22 | SSH — Secure Shell | MEDIUM |
| 23 | Telnet — Unencrypted Shell | HIGH |
| 80 | HTTP Web Server | MEDIUM |
| 443 | HTTPS Service | MEDIUM |
| 1080 | SOCKS Proxy | MEDIUM |
| 3306 | MySQL Database | MEDIUM |
| 5555 | ADB Network Console | HIGH |
| 8080 | HTTP Alternate/Admin | MEDIUM |

All probes use 45ms TCP connect attempts to `127.0.0.1` (loopback interface only).

</details>

<details>
<summary><strong>Sector 04 — File & Directory Exposure</strong></summary>

| Check | Target Directories | Risk Weight |
|-------|-------------------|-------------|
| Sensitive file extension scan | `/sdcard/Download`, `/sdcard/Documents`, `cacheDir`, `filesDir` | MEDIUM–HIGH (25–50pts) |
| SHA-256 integrity computation | All flagged files | Informational |
| One-tap sanitization | Deletes flagged files from cache and files directories | Remediation |

**Flagged extensions:** `.db`, `.conf`, `.config`, `.json`, `.key`, `.log`, `.credential`, `.xml`

</details>

---

## Audit Workflow

```
┌─────────────────────────────────────────────────────────────────┐
│                    NEXUS AUDIT PIPELINE                         │
│                                                                 │
│   [TAP SCAN]                                                    │
│       │                                                         │
│       ▼                                                         │
│   AuditEngine.performFullSecurityAudit()                        │
│       │                                                         │
│       ├──► SECTOR 1: System Integrity                           │
│       │        Root check → Dev Options → ADB → Lock Screen     │
│       │                                                         │
│       ├──► SECTOR 2: App Permissions                            │
│       │        PackageManager crawl → Provenance → Risk Score   │
│       │                                                         │
│       ├──► SECTOR 3: Network Ports                              │
│       │        Loopback socket probe (ports 21–8080)            │
│       │                                                         │
│       └──► SECTOR 4: File Exposure                              │
│                Directory scan → SHA-256 hash → Flag             │
│                                                                 │
│   [RESULTS] ──► NexusViewModel ──► Hardening Score             │
│                                                                 │
│   [REMEDIATE] ──► Per-vector guided actions or batch harden     │
└─────────────────────────────────────────────────────────────────┘
```

---

## Architecture

Nexus follows a clean **MVVM** architecture with unidirectional data flow using Kotlin Coroutines and StateFlow.

```mermaid
graph TD
    A[MainActivity] --> B[NexusMainScreen\nJetpack Compose UI]
    B --> C[NexusViewModel\nAndroidX ViewModel + StateFlow]
    C --> D[AuditEngine\nBusiness Logic Layer]
    D --> E[Kotlin Coroutines\nDispatchers.IO]

    E --> F1[System Integrity\nSettings Provider API]
    E --> F2[App Permissions\nPackageManager API]
    E --> F3[Network Ports\nJava Socket API]
    E --> F4[File Exposure\nJava File I/O + SHA-256]

    F1 --> G[ScanUpdate sealed class\nFlow emissions]
    F2 --> G
    F3 --> G
    F4 --> G

    G --> C
    C --> H[NexusUiState\nimmutable data class]
    H --> B

    style A fill:#1a1a2e,stroke:#00CFCF,color:#fff
    style B fill:#16213e,stroke:#00CFCF,color:#fff
    style C fill:#0f3460,stroke:#00CFCF,color:#fff
    style D fill:#533483,stroke:#FF4455,color:#fff
    style E fill:#1a1a2e,stroke:#7F52FF,color:#fff
    style G fill:#1a1a2e,stroke:#FF6B35,color:#fff
    style H fill:#16213e,stroke:#00CFCF,color:#fff
```

**Key architectural decisions:**

- `AuditEngine` emits a `Flow<ScanUpdate>` — a sealed class stream — enabling real-time progressive UI updates during scanning without blocking the main thread
- `NexusViewModel` collects the flow and updates a single `NexusUiState` data class via `MutableStateFlow`, making all state changes observable and testable
- `NexusMainScreen` is a single stateless composable tree observing `uiState` — pure reactive rendering
- All IO operations run on `Dispatchers.IO`; UI updates on the main thread via `viewModelScope`

---

## Screenshots

<div align="center">

| Dashboard — Idle | Dashboard — Sanitized | Overview — Results |
|:---:|:---:|:---:|
| <img src="docs/screenshots/01_dashboard_idle.jpeg" width="200"/> | <img src="docs/screenshots/02_dashboard_sanitized.jpeg" width="200"/> | <img src="docs/screenshots/03_overview_results.jpeg" width="200"/> |

| Overview — Vulnerabilities | System Integrity | App Permissions (AV) |
|:---:|:---:|:---:|
| <img src="docs/screenshots/04_overview_vulnerabilities.jpeg" width="200"/> | <img src="docs/screenshots/05_system_integrity.jpeg" width="200"/> | <img src="docs/screenshots/06_apps_permissions.jpeg" width="200"/> |

| Network Sockets | Exposed Files | Scan Complete |
|:---:|:---:|:---:|
| <img src="docs/screenshots/07_network_sockets.jpeg" width="200"/> | <img src="docs/screenshots/08_exposed_files.jpeg" width="200"/> | <img src="docs/screenshots/09_scan_complete.jpeg" width="200"/> |

| Vulnerability Detail — Root | Vulnerability Detail — Files | AV Shields |
|:---:|:---:|:---:|
| <img src="docs/screenshots/10_vuln_detail_root.jpeg" width="200"/> | <img src="docs/screenshots/11_vuln_detail_files.jpeg" width="200"/> | <img src="docs/screenshots/12_av_shields.jpeg" width="200"/> |

</div>

---

## Technology Stack

| Layer | Technology | Purpose |
|-------|-----------|---------|
| **Language** | Kotlin 2.0 | Primary development language |
| **UI Framework** | Jetpack Compose + Material 3 | Declarative UI rendering |
| **Architecture** | MVVM + StateFlow | Unidirectional data flow |
| **Async** | Kotlin Coroutines + Flow | Non-blocking background operations |
| **State Management** | AndroidX ViewModel + MutableStateFlow | Lifecycle-aware UI state |
| **Security APIs** | Android Settings Provider, PackageManager, KeyguardManager | Device audit data sources |
| **File Integrity** | Java `MessageDigest` (SHA-256) | Cryptographic file hashing |
| **Network Probing** | Java Socket API | Loopback port scanning |
| **Networking** | OkHttp + Retrofit + Moshi | HTTP client infrastructure (for future API features) |
| **Database** | Room (AndroidX) | Local persistence layer (for future features) |
| **Testing** | Robolectric + Roborazzi | Unit and screenshot testing |
| **Build** | Gradle KTS + Version Catalog | Build automation |
| **Secrets** | Secrets Gradle Plugin | API key injection from `.env` |

---

## Getting Started

### Prerequisites

| Requirement | Minimum Version |
|-------------|----------------|
| Android Studio | Hedgehog (2023.1.1) or later |
| JDK | 11+ |
| Android SDK | API 24 (Android 7.0 Nougat) |
| Target Device/Emulator | API 24+ |

### Installation

**1. Clone the repository**

```bash
git clone https://github.com/yourusername/nexus-android-security-toolkit.git
cd nexus-android-security-toolkit
```

**2. Open in Android Studio**

```
File → Open → select the cloned directory
```

Allow Android Studio to complete Gradle sync automatically.

**3. Configure environment (optional — only needed if using Gemini AI features)**

```bash
cp .env.example .env
# Edit .env and replace MY_GEMINI_API_KEY with your actual Gemini API key
```

**4. Run on device or emulator**

```bash
# Via Android Studio: Run → Run 'app'

# Or via Gradle CLI:
./gradlew installDebug
```

> **Note:** For the most accurate security audit results, run on a physical Android device. Emulator environments may not reflect realistic configurations for Developer Options, ADB state, or lock screen status.

### Build Release APK

```bash
# Set environment variables for signing:
export KEYSTORE_PATH=/path/to/your/release.jks
export STORE_PASSWORD=your_store_password
export KEY_PASSWORD=your_key_password

./gradlew assembleRelease
```

---

## Project Structure

```
nexus-android-security-toolkit/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/
│   │   │   │   ├── MainActivity.kt          # Entry point, ViewModel factory
│   │   │   │   ├── security/
│   │   │   │   │   ├── AuditEngine.kt       # Core 4-sector audit logic + Flow emissions
│   │   │   │   │   ├── AuditModels.kt       # Data models: VulnerabilityPoint, ScannedApp, etc.
│   │   │   │   │   └── NexusViewModel.kt    # State management + remediation logic
│   │   │   │   └── ui/
│   │   │   │       ├── NexusMainScreen.kt   # Full Compose UI implementation
│   │   │   │       └── theme/
│   │   │   │           ├── Color.kt         # Color tokens
│   │   │   │           ├── Theme.kt         # MaterialTheme configuration
│   │   │   │           └── Type.kt          # Typography system
│   │   │   ├── res/                         # App resources, icons, strings
│   │   │   └── AndroidManifest.xml          # Permissions declaration
│   │   ├── test/                            # Unit tests (Robolectric)
│   │   └── androidTest/                     # Instrumentation tests
│   ├── build.gradle.kts                     # App-level build config
│   └── proguard-rules.pro                   # ProGuard rules
│
├── gradle/
│   └── libs.versions.toml                   # Centralized dependency version catalog
│
├── docs/
│   ├── screenshots/                         # App screenshots (12 screens)
│   ├── Architecture.md                      # Detailed architecture documentation
│   ├── AuditEngine.md                       # Audit engine deep-dive
│   ├── SecurityModel.md                     # Security model and threat analysis
│   ├── Whitepaper.md                        # Executive whitepaper
│   └── ReleaseNotes.md                      # Version history
│
├── assets/
│   ├── banner/                              # GitHub banner image
│   ├── demo/                               # Demo GIF and video
│   ├── logo/                               # App logo assets
│   └── social/                             # Social preview image
│
├── CONTRIBUTING.md                          # Contribution guidelines
├── CODE_OF_CONDUCT.md                       # Community standards
├── SECURITY.md                              # Vulnerability disclosure policy
├── LICENSE                                  # MIT License
├── .env.example                             # Environment variable template
├── .gitignore                               # Comprehensive ignore rules
├── build.gradle.kts                         # Root build configuration
├── settings.gradle.kts                      # Project settings
└── gradle.properties                        # Gradle JVM configuration
```

---

## Security Model

Nexus is designed from the ground up around a **zero-trust, zero-network** architecture.

### Hardening Score Formula

The **Secure Hardening Index** ($S_h$) is calculated as:

$$S_h = \max\left(5\%,\; 100\% - \sum V_{sys} - \sum V_{port} - \sum V_{file} - \sum V_{app}\right)$$

| Vector | Symbol | Weight | Trigger |
|--------|--------|--------|---------|
| Root/Superuser | $V_{sys}$ | 75 pts | `su` binary or exec found |
| ADB Debugging Active | $V_{sys}$ | 50 pts | `ADB_ENABLED = 1` |
| No Lock Screen | $V_{sys}$ | 50 pts | `KeyguardManager.isDeviceSecure = false` |
| Developer Options | $V_{sys}$ | 10 pts | `development_settings_enabled = 1` |
| Open Network Port | $V_{port}$ | 25 pts | TCP connect succeeds on loopback |
| ADB Port 5555 / Telnet 23 / FTP 21 | $V_{port}$ | 50 pts | Higher risk services |
| Exposed Config Files | $V_{file}$ | 25 pts | Sensitive extensions in shared dirs |
| High-Risk App (75%+ score) | $V_{app}$ | 15 pts | Per qualifying app |
| Medium-Risk App (45%+ score) | $V_{app}$ | 8 pts | Per qualifying app |

### Privacy Architecture

- No internet permissions used for data transmission
- No analytics SDKs integrated
- No crash reporting services
- No device identifiers collected or transmitted
- All audit data remains local to the device process
- File sanitization deletes data from device storage on request

---

## Roadmap

<details>
<summary>View planned features for v1.x – v2.x</summary>

### v1.1 — Enhanced Detection
- [ ] Certificate transparency monitoring for installed CA certificates
- [ ] Bluetooth & NFC attack surface analysis
- [ ] Backup rules audit (`android:allowBackup` detection per app)
- [ ] Exported component detection (Activities, Services, Receivers with `exported=true`)

### v1.2 — Reporting
- [ ] Export audit reports as PDF
- [ ] Shareable hardening score card image
- [ ] Historical scan comparison (delta hardening analysis)
- [ ] Room DB persistence for scan history

### v2.0 — Advanced Analysis
- [ ] eBPF-based system call monitoring (rooted devices)
- [ ] Dynamic analysis hooks for permission grant interception
- [ ] CVE database integration for installed package version checks
- [ ] Network traffic analysis (localhost proxy)
- [ ] CI/CD pipeline integration for automated device fleet auditing

</details>

---

## Contributing

Contributions are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines on:

- Reporting bugs and security issues
- Suggesting features
- Setting up the development environment
- Pull request standards and code review process
- Coding conventions

For security vulnerabilities, please follow the [Security Policy](SECURITY.md) rather than opening a public issue.

---

## License

Distributed under the MIT License. See [LICENSE](LICENSE) for full terms.

---

## Security Policy

If you discover a security vulnerability in Nexus itself, please follow responsible disclosure — see [SECURITY.md](SECURITY.md) for the reporting process.

---

## Disclaimer

> Nexus is designed for **personal device security auditing and educational purposes only**.
>
> - This tool audits the device it runs on — it does not scan or attack external systems.
> - Use only on devices you own or have explicit written authorization to audit.
> - The developers assume no liability for misuse of this software.
> - Nexus is not a replacement for professional penetration testing or enterprise MDM solutions.
> - All security scores are informational and do not constitute a formal security certification.

---

## Author

<div align="center">

Built with precision by **Aryan**

[![GitHub](https://img.shields.io/badge/GitHub-Follow-181717?style=for-the-badge&logo=github)](https://github.com/yourusername)

*If Nexus helped you, consider giving it a ⭐ — it helps others discover the project.*

</div>

---

<div align="center">

**NEXUS // ZERO-TRUST CYBER SECURITY HARDENING ENGINE**

*Secure. Silent. Complete Offline Hardening.*

`Nexus Security Labs, 2026`

</div>
