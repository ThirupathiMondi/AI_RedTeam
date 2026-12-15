"""Cross-check planning documents only. Run with python scripts/check_day1_docs.py."""
from collections import Counter
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
DOCS = ROOT / "docs"
errors = []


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


check((ROOT / "AGENTS.md").read_bytes() == (DOCS / "AGENTS.md").read_bytes(),
      "Root and supplied instructions differ")
spec_fr = rows("SPEC.md", r"FR-\d+")
spec_at = set()
for key in rows("SPEC.md", r"AT-\d+(?:–\d+)?"):
    first, _, last = key[3:].partition("–")
    spec_at.update(f"AT-{i:02d}" for i in range(int(first), int(last or first) + 1))
schedule = {f"D{int(k):02d}": int(v[0]) for k, v in rows("SPEC.md", r"\d+").items()}
plan = {k: int(v[0]) for k, v in rows("PLAN.md", r"D\d+").items()}
check(plan == schedule and len(plan) == 15 and sum(plan.values()) == 100,
      "Daily hours differ from the 15-day, 100-hour schedule")
sprints = [sum(plan.get(f"D{i:02d}", 0) for i in range(a, b + 1))
           for a, b in [(1, 5), (6, 9), (10, 12), (13, 15)]]
check(sprints == [34, 27, 21, 18], "Sprint hours differ")

fr = rows("traceability.md", r"FR-\d+")
nfr = rows("traceability.md", r"N-\d+")
at = rows("test-matrix.md", r"AT-\d+")
gates = rows("test-matrix.md", r"N-\d+")
same_keys(fr, spec_fr, "Requirements")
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
    check(bool(cases) and cases <= tests, f"{key}: invalid test references")
    check(fields[3].endswith("RN-" + key[3:]), f"{key}: missing release key")
    covered.update(cases)
for key, fields in nfr.items():
    check(len(fields) == 3 and all(fields) and set(fields[1].split()) <= plan.keys(),
          f"{key}: missing trace or invalid ticket")
    if len(fields) == 3 and "RN-" in fields[2]:
        covered.add(key)
same_keys(covered, tests, "Tests mapped to release entries")
for key, fields in {**at, **gates}.items():
    check(len(fields) == (4 if key in at else 2) and all(fields), f"{key}: incomplete case")
    check(fields[-1] in {"PASS", "FAIL", "BLOCKED", "NOT_RUN"}, f"{key}: invalid status")
    if key in at:
        check(fields[0] in plan, f"{key}: invalid gate day")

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
