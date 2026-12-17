# AI RedTeam

Day 1 administrative review closed on 17 December 2026. Day 2 is in progress. The Java build and standalone JUnit 5 baseline are available.

AI RedTeam is a planned local security assurance MVP for a synthetic order and approval application. The demonstration will compare deterministic checks with AI-assisted review and follow one finding through a human-reviewed fix and an independently verified rerun.

**There is no runnable application yet.** The build compiles and runs the baseline tests without starting services or producing an application JAR.

| Start here | Use |
|---|---|
| [Master specification](docs/SPEC.md) · [Repository instructions](AGENTS.md) · [Security boundaries](SECURITY.md) | Authority, workflow and limits |
| [15-day plan](docs/PLAN.md) · [Traceability](docs/traceability.md) | Tickets, gates and expected evidence |
| [Architecture](docs/adr/ADR-001.md) · [Stack](docs/adr/ADR-002.md) · [Execution](docs/adr/ADR-003.md) · [Evidence and AI](docs/adr/ADR-004.md) | Decisions and trade-offs |
| [Threat model](docs/threat-model.md) · [Fixture contracts](docs/fixture-contracts.md) · [Test matrix](docs/test-matrix.md) | Controls, independent oracles and verification |
| [Risk register](docs/risks.md) · [Day 1 observations](docs/known-limitations.md) | Owner decisions, environment and actual validation |

The root instructions mirror the supplied [docs copy](docs/AGENTS.md). Keep them synchronized. No review or release approval is implied by the presence of these documents.

## Day 2 workstation readiness

- **Previously verified tools.** The [16–17 December 2026 workstation notes](docs/known-limitations.md) record Temurin JDK 21.0.13.1+2, Node.js 26.13.1, npm 11.20.0, WSL 3.0.5.0, Docker Server 29.10.2 and Compose 5.8.1. The Docker check confirmed connectivity only.
- **Capacity.** The owner approved the existing 8 GB workstation. Runtime headroom remains unmeasured.
- **Test framework.** [ADR-002](docs/adr/ADR-002.md) retains JUnit 5. The standalone suite uses Jupiter 5.14.4. Integration compatibility remains unverified.
- **Product checks.** All 32 [application checks](docs/test-matrix.md) remain `NOT_RUN` (AT-01–24 and N-01–08).

### Verify the Java build

Use a Java 21 JDK from the repository root. The verified JDK is Temurin 21.0.13.1+2. The first build downloads Maven 3.9.16 through Wrapper 3.3.4 and resolves the pinned build plugins and test dependencies from Maven Central. No global Maven installation is required.

```powershell
.\mvnw.cmd -B -ntp -C clean verify
.\mvnw.cmd -o -B -ntp -C clean verify
```

The second command repeats the build offline using the populated cache. Expect three passing tests for the Java runtime, compiled bytecode and standalone Jupiter classpath. Surefire reports are under `backend/target/surefire-reports/`. Zero discovered tests fail the build. See the [measured results](docs/known-limitations.md#day-2-java-build-baseline).

### Verify documentation only

From the repository root in a full Git checkout, use Python 3.9 or later. No third-party packages are needed.

```powershell
git rev-parse HEAD
git status --short --branch
python -B scripts/check_day1_docs.py
python -B -m unittest discover -s scripts -p "test_day1_docs.py" -v
```

The Git commands identify the checkout. The Python commands check the [Day 1 documentation baseline](docs/reports/day-1-implementation-status.md) and run its 14 regression tests.
