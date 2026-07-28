# Architecture

## Overview

Nexus follows a clean **MVVM (Model–View–ViewModel)** architecture with unidirectional data flow, implemented using Kotlin Coroutines, StateFlow, and Jetpack Compose. The design prioritises testability, separation of concerns, and reactive UI updates during long-running background audit operations.

---

## Layer Diagram

```
┌──────────────────────────────────────────────────────────────────────────────┐
│                              PRESENTATION LAYER                              │
│                                                                              │
│   MainActivity.kt                  NexusMainScreen.kt                       │
│   ┌─────────────────┐              ┌──────────────────────────────────────┐  │
│   │  ComponentActivity│            │       @Composable Functions           │  │
│   │  ViewModelFactory │  ───────►  │  NexusMainScreen()                   │  │
│   │  enableEdgeToEdge │            │  ├── DashboardTab (Overview)          │  │
│   └─────────────────┘             │  ├── SystemIntegrityTab               │  │
│                                   │  ├── AppPermissionsTab (AV)            │  │
│                                   │  ├── NetworkSocketsTab                 │  │
│                                   │  ├── ExposedFilesTab                   │  │
│                                   │  ├── LiveConsoleTab                    │  │
│                                   │  ├── SecurityHubTab                    │  │
│                                   │  └── AVShieldsTab                      │  │
│                                   └──────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────────────────────┘
                                        │ observes NexusUiState (StateFlow)
                                        │ calls ViewModel functions
                                        ▼
┌──────────────────────────────────────────────────────────────────────────────┐
│                           VIEWMODEL LAYER                                    │
│                                                                              │
│   NexusViewModel.kt                                                          │
│   ┌────────────────────────────────────────────────────────────────────────┐ │
│   │  NexusUiState (immutable data class)                                  │ │
│   │  ├── scanState: ScanState (IDLE / SCANNING / COMPLETED)               │ │
│   │  ├── systemVulnerabilities: List<VulnerabilityPoint>                  │ │
│   │  ├── scannedApps: List<ScannedApp>                                    │ │
│   │  ├── portResults: List<PortAuditResult>                               │ │
│   │  ├── fileVulnerabilities: List<VulnerabilityPoint>                    │ │
│   │  ├── consoleLogs: List<LogEntry>                                      │ │
│   │  ├── hardeningScore: Int (computed property, 5–100)                   │ │
│   │  ├── securityStatusLabel: String (computed)                           │ │
│   │  └── AV Shield state (realTimeFileShield, webExploitShield, etc.)     │ │
│   │                                                                        │ │
│   │  Functions:                                                            │ │
│   │  ├── startSecurityAudit()      — launches audit coroutine             │ │
│   │  ├── applyRemediation()        — per-vector guided remediation        │ │
│   │  ├── applyBatchHardening()     — sweeps all active vectors            │ │
│   │  ├── quarantineApp()           — isolates app from scoring            │ │
│   │  ├── restoreAppFromQuarantine()                                        │ │
│   │  ├── toggleRealTimeFileShield()                                        │ │
│   │  ├── toggleWebExploitShield()                                          │ │
│   │  ├── setHeuristicsEngineLevel()                                        │ │
│   │  └── checkSignatureUpdates()                                           │ │
│   └────────────────────────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────────────────────────┘
                                        │ calls
                                        ▼
┌──────────────────────────────────────────────────────────────────────────────┐
│                              DOMAIN LAYER                                    │
│                                                                              │
│   AuditEngine.kt                  AuditModels.kt                            │
│   ┌─────────────────────────────┐  ┌──────────────────────────────────────┐  │
│   │  performFullSecurityAudit() │  │  Data Models:                        │  │
│   │  Flow<ScanUpdate>           │  │  ├── VulnerabilityPoint              │  │
│   │  ├── Sector 1: System       │  │  ├── ScannedApp                      │  │
│   │  ├── Sector 2: Apps         │  │  ├── PortAuditResult                 │  │
│   │  ├── Sector 3: Ports        │  │  ├── LogEntry                        │  │
│   │  └── Sector 4: Files        │  │  ├── ScanState (enum)                │  │
│   │                             │  │  ├── AuditCategory (enum)            │  │
│   │  remediateFileExposures()   │  │  ├── Severity (enum)                 │  │
│   │  calculateSHA256()          │  │  └── HeuristicsLevel (enum)          │  │
│   │  createHarmlessCacheLeakers │  └──────────────────────────────────────┘  │
│   └─────────────────────────────┘                                            │
└──────────────────────────────────────────────────────────────────────────────┘
                                        │ uses
                                        ▼
┌──────────────────────────────────────────────────────────────────────────────┐
│                             ANDROID SYSTEM LAYER                             │
│                                                                              │
│   Settings.Global Provider    │ PackageManager API  │ KeyguardManager       │
│   InetSocket / Java IO        │ MessageDigest       │ File System APIs      │
└──────────────────────────────────────────────────────────────────────────────┘
```

---

## Data Flow: Audit Scan

The scan uses a `Flow<ScanUpdate>` to stream progressive updates from `AuditEngine` to the ViewModel, which accumulates them into the immutable `NexusUiState`.

```mermaid
sequenceDiagram
    participant UI as NexusMainScreen
    participant VM as NexusViewModel
    participant AE as AuditEngine
    participant IO as Dispatchers.IO

    UI->>VM: startSecurityAudit()
    VM->>AE: performFullSecurityAudit()
    AE->>IO: flowOn(Dispatchers.IO)

    loop For each audit sector
        AE-->>VM: emit(ScanUpdate.Progress)
        AE-->>VM: emit(ScanUpdate.Log)
        AE-->>VM: emit(ScanUpdate.SystemAudit / AppsAudit / PortsAudit / FileAudit)
        VM->>VM: _uiState.update { ... }
        VM-->>UI: NexusUiState (recompose)
    end

    AE-->>VM: emit(ScanUpdate.Completed)
    VM->>VM: scanState = COMPLETED
    VM-->>UI: Final NexusUiState
```

---

## Key Design Decisions

### 1. Sealed Class Flow Events
`ScanUpdate` is a sealed class with typed subclasses (`Progress`, `Log`, `SystemAudit`, `AppsAudit`, `PortsAudit`, `FileAudit`, `Completed`). This provides exhaustive when-expression handling in the ViewModel, making it impossible to silently drop event types.

### 2. Immutable UI State
`NexusUiState` is a data class — all updates use `copy()` via `_uiState.update {}`. This guarantees atomicity and enables trivial state snapshotting for testing.

### 3. Computed Properties in State
`hardeningScore` and `securityStatusLabel` are computed properties on `NexusUiState`, not stored fields. This ensures they always reflect the current state of vulnerabilities without synchronization issues.

### 4. IO Dispatcher Isolation
`AuditEngine.performFullSecurityAudit()` runs entirely on `Dispatchers.IO` via `flowOn()`. Socket connections, file system reads, and PackageManager calls never block the main thread.

### 5. Context Application Context
`AuditEngine` receives `context.applicationContext` — not the Activity context — avoiding Activity lifecycle memory leaks across ViewModel lifetime.

---

## Module Dependencies

```
app/
└── src/main/java/com/example/
    ├── MainActivity.kt          [depends on: security.NexusViewModel, ui.NexusMainScreen]
    ├── security/
    │   ├── AuditEngine.kt       [depends on: AuditModels.kt, Android SDK]
    │   ├── AuditModels.kt       [no internal dependencies]
    │   └── NexusViewModel.kt    [depends on: AuditEngine.kt, AuditModels.kt]
    └── ui/
        ├── NexusMainScreen.kt   [depends on: security.NexusViewModel, security.AuditModels]
        └── theme/               [no internal dependencies]
```

---

## Threading Model

| Operation | Thread | Mechanism |
|-----------|--------|-----------|
| UI Recomposition | Main | StateFlow observation |
| Audit scan execution | IO | `flowOn(Dispatchers.IO)` |
| Socket probing | IO | `withContext(Dispatchers.IO)` |
| File I/O + SHA-256 | IO | `withContext(Dispatchers.IO)` |
| PackageManager crawl | IO | `flowOn(Dispatchers.IO)` |
| Intent launching | Main | `onLaunchIntent` callback into Activity |
| ViewModel scope | Main (default) | `viewModelScope` |
