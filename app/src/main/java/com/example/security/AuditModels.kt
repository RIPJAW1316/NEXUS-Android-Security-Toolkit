package com.example.security

import android.graphics.drawable.Drawable

enum class AuditCategory(val label: String) {
    SYSTEM("System & Kernel"),
    APPS("App Permissions"),
    NETWORK("Logical Sockets"),
    FILES("Exposure & Directories")
}

enum class Severity(val label: String, val scoreImpact: Int) {
    SAFE("SECURE", 0),
    LOW("LOW RISK", 10),
    MEDIUM("WARNING", 25),
    HIGH("HIGH RISK", 50),
    CRITICAL("CRITICAL", 75)
}

data class VulnerabilityPoint(
    val id: String,
    val title: String,
    val category: AuditCategory,
    val severity: Severity,
    val isVulnerable: Boolean,
    val valueDetected: String,
    val description: String,
    val attackScenario: String,
    val remediation: String
)

data class ScannedApp(
    val label: String,
    val packageName: String,
    val riskScore: Int, // 0 to 100
    val riskLevel: Severity,
    val highRiskPermissions: List<String>,
    val targetSdk: Int,
    val isSystemApp: Boolean,
    val installSource: String = "Sideload/Unknown"
)

data class PortAuditResult(
    val port: Int,
    val service: String,
    val isOpen: Boolean,
    val riskLevel: Severity,
    val description: String
)

enum class ScanState {
    IDLE,
    SCANNING,
    COMPLETED
}

enum class HeuristicsLevel(val label: String, val sensitivity: String) {
    STANDARD("Standard Scanner", "Signatures & Permissions mapping"),
    AGGRESSIVE("Aggressive Shield", "Dynamic permission cascades and sideload detection"),
    DEEP_ANALYSIS("Deep Heuristic AI", "Recursive entropy checking, code obfuscation mapping")
}

data class LogEntry(
    val timestamp: String,
    val level: String, // "INFO", "WARN", "ALERT", "SUCCESS"
    val message: String
)
