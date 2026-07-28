# Security Model

## Design Philosophy

Nexus is built on three foundational security principles:

1. **Zero Network Architecture** — No data ever leaves the device during an audit. There are no API calls to external servers, no analytics beacons, no cloud sync, and no telemetry. The app's internet permission (`INTERNET`) is declared solely to support future optional features; the core audit engine never initiates outbound connections.

2. **Minimal Permission Surface** — Nexus declares only the permissions required for auditing:
   - `QUERY_ALL_PACKAGES` — enumerates installed applications for permission analysis
   - `INTERNET` — reserved for future features
   - `ACCESS_NETWORK_STATE` — network state awareness
   - `READ_EXTERNAL_STORAGE` (API ≤ 32) — reads Download/Documents directories for file exposure checks

3. **Verified Installer Trust Policy** — To eliminate false positives on Google Play apps and OEM system apps, Nexus applies a provenance-based trust classification before assigning risk scores.

---

## Threat Model

Nexus addresses the following threat categories on Android devices:

### TH-01: Privilege Escalation (Root Exploitation)
**Threat:** A device with superuser access allows malicious applications to bypass the Android application sandbox, accessing other apps' private data, injecting code, and escalating permissions.  
**Detection:** Binary path scan across 12 known su locations + `Runtime.exec("which su")` fallback.  
**Severity:** CRITICAL

### TH-02: Debug Interface Exposure (ADB Attack Surface)
**Threat:** Active ADB debugging allows any connected USB host (malicious charging stations, Juice Jacking attacks, compromised laptops) to execute arbitrary shell commands, sideload malware, extract databases, and exfiltrate photos — without device authentication.  
**Detection:** `Settings.Global.ADB_ENABLED` system setting check.  
**Severity:** HIGH

### TH-03: Developer Mode Attack Surface
**Threat:** Developer Options enables additional debug APIs, mock location capabilities, and hardware attestation bypass surfaces. While not immediately exploitable, it broadens the attack surface for sophisticated local attacks.  
**Detection:** `Settings.Global.development_settings_enabled` check.  
**Severity:** LOW

### TH-04: Physical Access Without Authentication
**Threat:** A device without a secure lock screen (PIN, pattern, password, or biometric) allows any physical possessor to access all data, install applications, wipe the device, or enroll attacker-controlled biometrics.  
**Detection:** `KeyguardManager.isDeviceSecure` hardware keyguard check.  
**Severity:** HIGH

### TH-05: Malicious Application Permissions
**Threat:** Applications installed from unofficial sources (sideloaded APKs) holding high-risk permissions (camera, microphone, SMS, location) represent potential surveillance or data exfiltration vectors.  
**Detection:** `PackageManager.GET_PERMISSIONS` enumeration with installer provenance tracking.  
**Severity:** LOW to HIGH (variable by permission count and source)

### TH-06: Rogue Background Services (Loopback Sockets)
**Threat:** Malware or poorly secured applications that bind to loopback network ports create IPC channels accessible by any application without explicit permissions, potentially enabling data theft or command injection.  
**Detection:** TCP connect probing on loopback interface (127.0.0.1) across 9 known-sensitive ports.  
**Severity:** MEDIUM to HIGH (variable by port)

### TH-07: Credential and Configuration File Exposure
**Threat:** Applications that write unencrypted configuration files, database dumps, authentication tokens, or API keys to shared storage directories (Download, Documents) expose this data to any app with storage permission.  
**Detection:** Extension-based file scan of shared and private directories with SHA-256 integrity recording.  
**Severity:** MEDIUM to HIGH (variable by file count)

---

## Hardening Score Formula

The **Secure Hardening Index** ($S_h$) is a normalized composite metric:

$$S_h = \max\left(5\%, \; 100\% - \sum_{i} V_{sys,i} - \sum_{j} V_{port,j} - \sum_{k} V_{file,k} - \sum_{l} V_{app,l}\right)$$

**Floor of 5%** ensures the score is never 0 — even a maximally compromised device shows a floor value, communicating that partial mitigation is possible.

### Weight Table

| Vulnerability | Vector | Deduction |
|--------------|--------|-----------|
| Root detected | $V_{sys}$ | 75 pts |
| ADB active | $V_{sys}$ | 50 pts |
| No lock screen | $V_{sys}$ | 50 pts |
| Developer options active | $V_{sys}$ | 10 pts |
| Open port (ADB/Telnet/FTP) | $V_{port}$ | 50 pts |
| Open port (other services) | $V_{port}$ | 25 pts |
| File exposures (1–4 files) | $V_{file}$ | 25 pts |
| File exposures (5+ files) | $V_{file}$ | 50 pts |
| High-risk app (75%+ score, not quarantined) | $V_{app}$ | 15 pts per app |
| Medium-risk app (45%+ score, not quarantined) | $V_{app}$ | 8 pts per app |

### Status Thresholds

| Score Range | Status Label | Interpretation |
|------------|-------------|----------------|
| 85–100% | `CYBER SANITIZED` | Device is well-hardened; minimal attack surface |
| 60–84% | `EXPOSURES IDENTIFIED` | Notable vulnerabilities present; remediation recommended |
| 5–59% | `ACTION REQUIRED` | Significant risk exposure; immediate hardening needed |

---

## Verified Installer Trust Policy

Standard security tools generate excessive false positives by flagging trusted Google apps (Chrome, Maps, YouTube) for holding dangerous permissions (camera, location). This erodes user trust and causes alert fatigue.

Nexus applies a **Verified Installer Trust Policy**: if an app's installer origin matches a trusted source, it is automatically assigned a risk score of 0 and severity `SAFE`, regardless of its permission set.

**Trusted Sources:**

| Classification | Detection Method | Risk Score |
|---------------|-----------------|-----------|
| OEM/System App | `FLAG_SYSTEM` flag in `ApplicationInfo` | 0% (SAFE) |
| Google Play Store | `installingPackageName == "com.android.vending"` | 0% (SAFE) |
| Google System Package | `packageName.startsWith("com.google.android")` | 0% (SAFE) |
| Android System Package | `packageName.startsWith("com.android.")` | 0% (SAFE) |
| Chrome Browser | `packageName == "com.android.chrome"` | 0% (SAFE) |
| Other Known Installer | `installingPackageName != null` | Normal scoring |
| Unknown / Sideloaded | `installingPackageName == null` | Normal scoring + sideload flag |

---

## Privacy Guarantees

| Data Category | Handling |
|--------------|---------|
| Device build info | Logged to in-app console only; never transmitted |
| Installed app list | Analyzed in-memory; never persisted or transmitted |
| Permission data | Analyzed in-memory; never persisted or transmitted |
| File names and hashes | Displayed in audit report; never transmitted |
| Network probe results | In-memory only; never transmitted |
| Security score | In-memory only; never transmitted |

---

## Responsible Use

Nexus is designed exclusively for auditing devices that you own or have explicit authorization to examine. The tool:

- Does not intercept network traffic from other applications
- Does not access other applications' private data directories
- Does not perform remote scanning of any external hosts
- Does not escalate privileges beyond what is available to a standard user-space app
- Does not modify system settings (only deep-links to Settings UI for user action)

Any use of this tool to audit devices without proper authorization may violate applicable laws including the Computer Fraud and Abuse Act (CFAA), the Computer Misuse Act (CMA), and equivalent legislation in other jurisdictions.
