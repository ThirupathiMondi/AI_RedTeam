# Day 1 observations and open gates

**15 December 2026 · D01 design review pending · no runtime evidence**

The [risk register](risks.md) assigns ownership and closure evidence. The [stack ADR](adr/ADR-002.md) distinguishes published versions from local tools.

## Repository and environment

| Command or check | Actual result |
|---|---|
| `Get-ChildItem -Force -Recurse` and `Get-Content -Raw -Encoding UTF8` on both supplied files | Initial tree contained only docs/AGENTS.md and docs/SPEC.md. Both read completely before changes. No original build, tests, plan or root instructions |
| `git status --short --branch` before initialization | Failed because Git discovered an unrelated drive-root repository with dubious ownership. No global trust exception added |
| `git init --initial-branch=main .` and `git switch -c codex/day-01-architecture` | Sandbox initially denied Git metadata writes. Approved retries created the local repository and branch. Later inspection showed a separate first README commit and branch changes during the session. No history rewrite or remote operation performed by this task |
| `Get-CimInstance Win32_ComputerSystem` and `Get-CimInstance Win32_OperatingSystem` | Sandbox CIM access initially denied, approved retry returned Windows 11 Home Single Language, 12 logical processors, 7,908,102,144 bytes usable physical RAM (7.36 GiB), about 1.39 GiB free at measurement |
| `[System.IO.DriveInfo]::new('C').AvailableFreeSpace` | 20,822,441,984 bytes, about 19.4 GiB free at measurement. Image and model fit unverified |
| `git --version`, `java --version`, `javac --version`, `node --version`, `npm.cmd --version`, `python --version` | Git 2.41.0.windows.1, Oracle Java and javac 21.0.12, Node 26.13.1, npm 9.8.1, Python 3.9.10. Java distribution and npm differ from proposed pins |
| `wsl --status` and `Get-Command docker,mvn,ollama,lms,podman` | WSL reports it is not installed. No listed executable on PATH. Docker Desktop absent at standard path. No project wrapper, approved provider, model budget or confirmed local inference capability. No inference calls made |
| `Invoke-RestMethod` against public Maven Central POMs, npm manifests and Adoptium release metadata | Sandbox DNS initially failed. Approved read-only queries returned the BOM and package constraints in ADR-002. Official release and license pages reviewed. No dependency installation, executable downloads or project data transfer to registries |

## Validation

The documentation checker reads the specification and planning tables. It does not build, exercise or certify the product. Release evidence and actual test status belong in the [acceptance matrix](test-matrix.md).

| Day 1 check | Observed result |
|---|---|
| `python scripts/check_day1_docs.py` | PASS for structural consistency. 20 FR, 24 AT, 8 supplemental gates, 6 families, 12 threats and 42 local links. 15 days, 100 hours, sprint totals 34/27/21/18. All 32 product checks recorded NOT_RUN |
| In-memory negative checks via Python `runpy` and `unittest.mock` | PASS for five rejected document changes. Wrong daily hours, missing AT, duplicate FR, unknown threat-test reference and broken local link. No files modified by these checks |
| `Get-FileHash AGENTS.md,docs/AGENTS.md,docs/SPEC.md` | PASS. Root copy matches supplied instructions. Original SHA-256 values unchanged. Instructions `DF41ED72292BD7E3729F69514E4B3301C994252B5CC8E48F50CB325479A1C3E5` and specification `658062721A0047D571BA95C233CDF336D5F566357F191B01FC43F669A34E0C7C` |
| Markdown table column count and local document review | No inconsistent table widths. Source-to-ticket review identified the JUnit and reviewer-role decisions in R03 and R06. Metadata review ruled out TypeScript 7 for the selected linter |
| `git status --short --branch -uall` and `git diff --check` | Branch changed to `thiru` with README commit `d6b2a96`. Tracked diff check returned no errors and excludes untracked files. Other Day 1 files and both supplied documents remain untracked at inspection. Clean reviewed baseline gate OPEN |
| Application build, AT-01–24, N-01–08, scans and runtime compatibility | NOT_RUN. No application or build manifests yet. The documentation checks above do not satisfy these gates |

## Before Day 2

1. Developer reviews D01, confirms the original local-only scope, resolves the working branch and baseline with the human reviewer, and explicitly initiates D02.
2. Environment owner confirms a suitable local host, resources, WSL2/virtualization, Docker entitlement, approved source and registry rules and private network capability. Verify host requirements before any installation.
3. Agree on the JUnit split or independent harness, Java and npm alignment, license review and checksum strategy. D02 owns the wrapper, dependency locking, startup proof, initial migration, baseline tests and setup instructions.
4. Keep active execution disabled until the D04 isolation gate. Obtain reviewed fixture inventory by D03 and role decisions by D04. Provider choice, budget and data sharing remain pending for D11. The default is disabled with zero spend.

No application features, OpenAPI implementation, deployable fixture, migrations, lockfiles, real security findings, model integration, benchmark, SBOM, recovery exercise or submission artifacts exist from Day 1. All application builds, security checks, licenses for the complete resolved graph and runtime tests remain unverified. No release approval.
