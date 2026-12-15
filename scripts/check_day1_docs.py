"""Cross-check planning documents only. Run with python scripts/check_day1_docs.py."""
from collections import Counter
from hashlib import sha256
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
DOCS = ROOT / "docs"
errors = []

# Minimum links from the Day 1 review, independent of the editable matrix.
# Additions are allowed. Removing a link requires reviewing this contract too.
REQUIRED_CASES = {
    "FR-01": "AT-13 AT-14 AT-24",
    "FR-02": "AT-01 AT-02 AT-03 AT-04 AT-05 AT-23",
    "FR-03": "AT-05 AT-17 N-03",
    "FR-04": "AT-20 AT-23 N-07",
    "FR-05": "AT-01 AT-03 AT-07 AT-08 AT-09 AT-10 AT-11 AT-12",
    "FR-06": "AT-15 AT-19 AT-22 N-06",
    "FR-07": "AT-03 AT-04 AT-11 AT-23",
    "FR-08": "AT-18 N-02",
    "FR-09": "AT-16 AT-21 N-04",
    "FR-10": "AT-06 AT-12 AT-23 N-04",
    "FR-11": "AT-06 AT-12 AT-24",
    "FR-12": "AT-17 AT-20 AT-24 N-07",
    "FR-13": "AT-22 N-01 N-06",
    "FR-14": "AT-17 AT-24 N-03",
    "FR-15": "AT-13 AT-14 AT-15 N-03",
    "FR-16": "AT-18 AT-21 N-01 N-04",
    "FR-17": "AT-15 AT-16 AT-19 N-06",
    "FR-18": "N-05 N-06",
    "FR-19": "N-08",
    "FR-20": "AT-20 AT-21 AT-22 AT-24 N-08",
}
SUPPLEMENTAL_LINKS = {
    "N-01": "RN-16",
    "N-02": "AT-18 RN-08",
    "N-03": "AT-05 AT-13 AT-14 AT-17 RN-15",
    "N-04": "AT-16 AT-18 AT-21 RN-09",
    "N-05": "RN-18",
    "N-06": "AT-15 AT-16 AT-19 AT-22 RN-17",
    "N-07": "AT-20 AT-23 AT-24 RN-12",
    "N-08": "AT-21 AT-22 AT-24 RN-19 RN-20",
}


def check(condition, message):
    if not condition:
        errors.append(message)


def rows(name, key):
    result = {}
    for line in (DOCS / name).read_text(encoding="utf-8").splitlines():
        if not line.startswith("|"):
            continue
        cells = [cell.strip() for cell in line.strip("|").split("|")]
        if re.fullmatch(key, cells[0]):
            check(cells[0] not in result, f"{name}: duplicate {cells[0]}")
            result[cells[0]] = cells[1:]
    return result


def same_keys(actual, expected, label):
    diff = set(actual) ^ set(expected)
    check(not diff, f"{label}: missing or extra IDs {sorted(diff)}")


def check_links(key, actual, allowed, required):
    missing = set(required.split()) - actual
    unknown = actual - allowed
    check(not missing, f"{key}: missing required references {sorted(missing)}")
    check(not unknown, f"{key}: invalid references {sorted(unknown)}")


def check_evidence(key, status, record):
    """Verify provenance and integrity. A human must still assess the observation."""
    if len(record) != 6 or not all(record):
        errors.append(f"{key}: {status} requires a complete evidence row")
        return
    verdict, revision, procedure, observed, reviewer, digest = record
    check(verdict == status, f"{key}: evidence verdict mismatch")
    if not re.fullmatch(r"[0-9a-f]{40}", revision):
        errors.append(f"{key}: expected a full Git revision")
        return
    result = subprocess.run(["git", "merge-base", "--is-ancestor", revision, "HEAD"],
                            cwd=ROOT, capture_output=True)
    check(result.returncode == 0, f"{key}: revision absent from current history")
    artifact = DOCS / "reports" / "results" / key / f"{revision}.txt"
    if not artifact.resolve().is_relative_to(DOCS.resolve()) or not artifact.is_file():
        errors.append(f"{key}: missing or unsafe evidence artifact")
        return
    content = artifact.read_bytes()
    check(bool(content.strip()) and sha256(content).hexdigest() == digest,
          f"{key}: empty artifact or SHA-256 mismatch")


check((ROOT / "AGENTS.md").read_bytes() == (DOCS / "AGENTS.md").read_bytes(),
      "Root and supplied instructions differ")
spec_fr = rows("SPEC.md", r"FR-\d+")
spec_at = set()
for key in rows("SPEC.md", r"AT-\d+(?:–\d+)?"):
    first, _, last = key[3:].partition("–")
    spec_at.update(f"AT-{i:02d}" for i in range(int(first), int(last or first) + 1))
schedule = {f"D{int(k):02d}": int(v[0]) for k, v in rows("SPEC.md", r"\d+").items()}
backlog = rows("PLAN.md", r"D\d+")
plan = {k: int(v[0]) for k, v in backlog.items()}
check(plan == schedule and len(plan) == 15 and sum(plan.values()) == 100,
      "Daily hours differ from the 15-day, 100-hour schedule")
sprints = [sum(plan.get(f"D{i:02d}", 0) for i in range(a, b + 1))
           for a, b in [(1, 5), (6, 9), (10, 12), (13, 15)]]
check(sprints == [34, 27, 21, 18], "Sprint hours differ")
check("AT-01–24 and N-01–08 passed" in backlog.get("D15", [""])[-1],
      "D15: release must include AT-01–24 and N-01–08")

fr = rows("traceability.md", r"FR-\d+")
nfr = rows("traceability.md", r"N-\d+")
at = rows("test-matrix.md", r"AT-\d+")
gates = rows("test-matrix.md", r"N-\d+")
same_keys(fr, spec_fr, "Requirements")
same_keys(fr, REQUIRED_CASES, "Requirement contract")
same_keys(nfr, SUPPLEMENTAL_LINKS, "Supplemental contract")
same_keys(at, spec_at, "Acceptance cases")
same_keys(gates, nfr, "Supplemental gates")
check((len(fr), len(at), len(gates)) == (20, 24, 8), "Review changed baseline counts")
tests = set(at) | set(gates)
covered = set()
for key, fields in fr.items():
    check(len(fields) == 4 and all(fields), f"{key}: incomplete trace")
    if len(fields) != 4:
        continue
    days = set(fields[1].split())
    cases = set(fields[2].split())
    check(bool(days) and days <= plan.keys(), f"{key}: invalid ticket references")
    check_links(key, cases, tests, REQUIRED_CASES.get(key, ""))
    check(fields[3].endswith("RN-" + key[3:]), f"{key}: missing release key")
    covered.update(cases)
for key, fields in nfr.items():
    check(len(fields) == 3 and all(fields) and set(fields[1].split()) <= plan.keys(),
          f"{key}: missing trace or invalid ticket")
    if len(fields) == 3:
        refs = set(re.findall(r"\b(?:AT|N|RN)-[\w-]+", fields[2]))
        releases = {"RN-" + fid[3:] for fid in spec_fr}
        check_links(key, refs, set(at) | releases, SUPPLEMENTAL_LINKS.get(key, ""))
        covered.update(refs & set(at))
        if refs & releases:
            covered.add(key)
same_keys(covered, tests, "Tests mapped to release entries")
evidence = rows("test-matrix.md", r"E-.+")
for key, fields in {**at, **gates}.items():
    check(len(fields) == (4 if key in at else 2) and all(fields), f"{key}: incomplete case")
    if not fields:
        continue
    check(fields[-1] in {"PASS", "FAIL", "BLOCKED", "NOT_RUN"}, f"{key}: invalid status")
    if fields[-1] in {"PASS", "FAIL"}:
        check_evidence(key, fields[-1], evidence.pop("E-" + key, []))
    if key in at:
        check(fields[0] in plan, f"{key}: invalid gate day")
check(not evidence, f"Unexpected evidence rows {sorted(evidence)}")

families = {k.split()[0] for k in rows("fixture-contracts.md", r"M\d+ · .+")}
same_keys(families, rows("SPEC.md", r"M\d+"), "Fixture families")
threats = rows("threat-model.md", r"T\d+ .+")
check(len(threats) >= 10, "Threat register incomplete")
for key, fields in threats.items():
    refs = set(re.findall(r"(?:AT|N)-\d+", fields[-1]))
    check(len(fields) == 3 and bool(refs) and refs <= tests, f"{key}: missing negative case")

links = 0
for path in [*ROOT.glob("*.md"), *DOCS.rglob("*.md")]:
    for target in re.findall(r"\]\(([^)]+)\)", path.read_text(encoding="utf-8")):
        if target.startswith(("https://", "http://", "#")):
            continue
        links += 1
        check((path.parent / target.split("#")[0]).is_file(), f"{path.name}: broken {target}")
if errors:
    sys.exit("\n".join(errors))
print(f"Planning only: {len(fr)} FR, {len(at)} AT, {len(gates)} supplemental gates, "
      f"{len(families)} families, {len(threats)} threats, {links} local links")
print(f"{len(plan)} days, {sum(plan.values())} hours, sprints {sprints}")
print("Recorded test statuses:", dict(Counter(v[-1] for v in [*at.values(), *gates.values()])))
