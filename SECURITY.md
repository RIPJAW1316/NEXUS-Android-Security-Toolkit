# Security Policy

## Supported Versions

| Version | Supported |
|---------|-----------|
| 1.0.x | Yes |

---

## Scope

This security policy applies to vulnerabilities found **in the Nexus application source code itself** — not vulnerabilities detected on a user's device by the audit engine (which is its intended purpose).

**In scope:**
- Security vulnerabilities in `AuditEngine.kt`, `NexusViewModel.kt`, `NexusMainScreen.kt`, or any supporting source file
- Data exposure bugs in how Nexus handles or stores audit results
- Permission escalation issues within the Nexus application
- Cryptographic weaknesses in the SHA-256 implementation or any future cryptography use

**Out of scope:**
- Vulnerabilities in third-party dependencies (report these to the respective maintainers)
- Issues in Android OS itself (report to Google via the Android Security Rewards Program)
- Vulnerabilities detected by the audit engine on a user's device (that's expected behavior)

---

## Reporting a Vulnerability

**Please do not report security vulnerabilities through public GitHub issues.**

To report a vulnerability:

1. **Email:** Send a detailed report to the project maintainer (contact via GitHub profile)
2. **Subject line:** `[SECURITY] Nexus - <brief description>`
3. **Include:**
   - A description of the vulnerability and its potential impact
   - Steps to reproduce
   - Affected version(s)
   - Any proof-of-concept code (please do not publish this publicly)
   - Suggested remediation if available

### What to Expect

| Timeline | Action |
|----------|--------|
| Within 48 hours | Acknowledgement of your report |
| Within 7 days | Initial assessment and severity classification |
| Within 30 days | Target remediation timeline communicated |
| After patch release | Credit in release notes (unless anonymity requested) |

---

## Disclosure Policy

- We follow **coordinated disclosure** — we ask that you give us reasonable time to investigate and remediate before public disclosure
- We will work with you to understand the issue and validate the fix
- We will publicly credit you for the discovery (unless you request anonymity) in the release notes
- We will not take legal action against security researchers who act in good faith under this policy

---

## Bug Bounty

This is an open-source project maintained on a voluntary basis. We do not currently offer monetary bounties, but we gratefully credit all security researchers who responsibly disclose valid findings.
