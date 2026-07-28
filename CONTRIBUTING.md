# Contributing to Nexus

Thank you for considering contributing to Nexus — Android Security Toolkit. This document outlines the process for contributing and the standards we expect.

---

## Table of Contents

- [Code of Conduct](#code-of-conduct)
- [How to Report Bugs](#how-to-report-bugs)
- [How to Report Security Vulnerabilities](#how-to-report-security-vulnerabilities)
- [How to Suggest Features](#how-to-suggest-features)
- [Development Setup](#development-setup)
- [Pull Request Process](#pull-request-process)
- [Coding Standards](#coding-standards)
- [Commit Message Format](#commit-message-format)

---

## Code of Conduct

This project adheres to the [Contributor Covenant Code of Conduct](CODE_OF_CONDUCT.md). By participating, you agree to abide by its terms. Please report unacceptable behavior to the project maintainers.

---

## How to Report Bugs

1. **Search existing issues** first to avoid duplicates.
2. Open a [new issue](https://github.com/yourusername/nexus-android-security-toolkit/issues/new) using the Bug Report template.
3. Include:
   - Android version and device model (or emulator specification)
   - Steps to reproduce the issue
   - Expected vs actual behavior
   - Relevant log output from the Live Console (if applicable)
   - Screenshots if relevant

---

## How to Report Security Vulnerabilities

**Do not open a public GitHub issue for security vulnerabilities.**

Please follow the responsible disclosure process described in [SECURITY.md](SECURITY.md).

---

## How to Suggest Features

1. **Search existing issues and discussions** to avoid duplicates.
2. Open a [new issue](https://github.com/yourusername/nexus-android-security-toolkit/issues/new) using the Feature Request template.
3. Describe:
   - The problem the feature solves
   - Your proposed solution
   - Alternatives you've considered
   - Any relevant reference implementations or documentation

---

## Development Setup

### Prerequisites

| Tool | Version |
|------|---------|
| Android Studio | Hedgehog (2023.1.1) or later |
| JDK | 11+ |
| Android SDK | API 24–36 |
| Kotlin | 2.0 |

### Steps

1. Fork the repository on GitHub
2. Clone your fork:
   ```bash
   git clone https://github.com/YOUR_USERNAME/nexus-android-security-toolkit.git
   cd nexus-android-security-toolkit
   ```
3. Open in Android Studio and wait for Gradle sync
4. Create a feature branch:
   ```bash
   git checkout -b feature/your-feature-name
   ```
5. Make your changes (see [Coding Standards](#coding-standards) below)
6. Run tests:
   ```bash
   ./gradlew test
   ```
7. Push and open a Pull Request

---

## Pull Request Process

1. Ensure all existing tests pass: `./gradlew test`
2. Add tests for any new functionality where applicable
3. Update documentation if you're changing public-facing behavior or adding features
4. Keep PRs focused — one feature or fix per PR
5. Write a clear PR description explaining:
   - What the change does
   - Why it's needed
   - How it was tested
6. Link related issues using `Closes #issue-number` in the PR description
7. Maintainers will review within 3–5 business days

**Do not modify:**
- Application package name (`com.example`)
- Core Gradle configuration without prior discussion
- The audit engine's core scoring algorithm without an issue and design discussion first

---

## Coding Standards

### Kotlin Style
- Follow the [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Use `kotlin.code.style=official` (already configured in `gradle.properties`)
- Maximum line length: 120 characters
- Use `const val` for compile-time constants
- Prefer expression bodies for single-expression functions

### Jetpack Compose
- All `@Composable` functions must be stateless — accept state as parameters, emit events via lambdas
- Use `remember { }` and `derivedStateOf { }` appropriately to avoid unnecessary recompositions
- Follow the naming convention: `NounVerb` for composables (e.g., `VulnerabilityCard`, `ScanProgressBar`)

### Architecture
- Business logic belongs in `AuditEngine` or `NexusViewModel` — never in composables
- All IO operations must run on `Dispatchers.IO`
- Use sealed classes for exhaustive event types
- Prefer immutable data classes with `copy()` for state updates

### Documentation
- All public functions must have KDoc comments
- New audit checks must be documented in `docs/AuditEngine.md`
- Architecture changes must be reflected in `docs/Architecture.md`

---

## Commit Message Format

Follow the [Conventional Commits](https://www.conventionalcommits.org/) specification:

```
<type>(<scope>): <short description>

[optional body]

[optional footer]
```

**Types:**

| Type | When to use |
|------|------------|
| `feat` | New feature or audit check |
| `fix` | Bug fix |
| `docs` | Documentation only changes |
| `style` | Code formatting, no logic change |
| `refactor` | Code restructuring, no behavior change |
| `test` | Adding or updating tests |
| `chore` | Build config, dependency updates |
| `security` | Security-related changes |

**Examples:**
```
feat(audit): add Bluetooth attack surface detection to Sector 1
fix(ports): increase TCP probe timeout for slower emulators
docs(architecture): update MVVM diagram with Room persistence layer
security(permissions): restrict QUERY_ALL_PACKAGES usage scope
```
