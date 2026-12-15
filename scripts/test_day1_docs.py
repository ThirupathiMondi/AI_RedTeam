"""Regression tests for Day 1 documentation only. No matrix files are changed."""
from contextlib import redirect_stdout
from hashlib import sha256
from io import StringIO
from pathlib import Path
import runpy
import subprocess
import unittest
from unittest.mock import patch

ROOT = Path(__file__).resolve().parents[1]
CHECKER = ROOT / "scripts" / "check_day1_docs.py"


class DocumentationChecks(unittest.TestCase):
    def run_checker(self, edits=(), artifact=None):
        """Substitute only specific inputs, including a synthetic evidence file."""
        overrides = {}
        for name, before, after in edits:
            path = ROOT / "docs" / name
            text = overrides.get(path, path.read_text(encoding="utf-8"))
            self.assertIn(before, text)
            overrides[path] = text.replace(before, after, 1)

        read_text, read_bytes, is_file = Path.read_text, Path.read_bytes, Path.is_file

        def read(path, *args, **kwargs):
            if path in overrides:
                return overrides[path]
            return read_text(path, *args, **kwargs)

        def binary(path):
            return artifact[1] if artifact and path == artifact[0] else read_bytes(path)

        def exists(path):
            return True if artifact and path == artifact[0] else is_file(path)

        with patch.object(Path, "read_text", read), patch.object(Path, "read_bytes", binary), \
                patch.object(Path, "is_file", exists), redirect_stdout(StringIO()):
            runpy.run_path(str(CHECKER))

    def reject(self, name, old, new, reason):
        with self.assertRaisesRegex(SystemExit, reason):
            self.run_checker([(name, old, new)])

    def test_current_baseline(self):
        self.run_checker()

    def test_daily_hours(self):
        self.reject("PLAN.md", "| D15 | 5 |", "| D15 | 6 |", "Daily hours differ")

    def test_missing_case(self):
        self.reject("test-matrix.md", "| AT-24 |", "| AT-25 |", "Acceptance cases")

    def test_duplicate_requirement(self):
        self.reject("traceability.md", "| FR-01 |", "| FR-02 |", "duplicate FR-02")

    def test_unknown_threat_case(self):
        self.reject("threat-model.md", "AT-20 N-07", "AT-99 N-07", "missing negative case")

    def test_broken_link(self):
        self.reject("PLAN.md", "(known-limitations.md)", "(missing.md)", "broken missing.md")

    def test_unsupported_pass(self):
        self.reject("test-matrix.md", "| NOT_RUN |", "| PASS |", "AT-01: PASS requires")

    def test_unsupported_supplemental_failure(self):
        self.reject("test-matrix.md", "sign-off | NOT_RUN |", "sign-off | FAIL |",
                    "N-08: FAIL requires")

    def test_missing_requirement_specific_links(self):
        self.reject("traceability.md", "| AT-13 AT-14 AT-24 |", "| AT-24 |",
                    "FR-01: missing required references.*AT-13.*AT-14")

    def test_unknown_supplemental_reference(self):
        self.reject("traceability.md", "AT-21 AT-22 AT-24 plus release reconciliation",
                    "AT-99 plus release reconciliation", "N-08: invalid references.*AT-99")

    def test_extra_unknown_supplemental_reference(self):
        self.reject("traceability.md", "plus release reconciliation",
                    "AT-99 plus release reconciliation", "N-08: invalid references.*AT-99")

    def test_missing_release_key(self):
        self.reject("traceability.md", "RN-19 RN-20", "RN-19", "N-08: missing.*RN-20")

    def test_missing_final_gate(self):
        self.reject("PLAN.md", "N-01–08 passed", "N-01–07 passed", "D15: release")

    def test_evidence_provenance(self):
        revision = subprocess.check_output(
            ["git", "rev-parse", "HEAD"], cwd=ROOT, text=True).strip()
        content = b"synthetic documentation test only\n"
        path = ROOT / "docs" / "reports" / "results" / "AT-01" / (revision + ".txt")
        digest = sha256(content).hexdigest()
        row = f"| E-AT-01 | PASS | {revision} | example | synthetic | reviewer | {digest} |"
        heading = "## Report and demonstration review"

        def edits(record):
            return [("test-matrix.md", "| NOT_RUN |", "| PASS |"),
                    ("test-matrix.md", heading, record + "\n\n" + heading)]

        self.run_checker(edits(row), (path, content))
        with self.assertRaisesRegex(SystemExit, "missing or unsafe evidence"):
            self.run_checker(edits(row))
        with self.assertRaisesRegex(SystemExit, "SHA-256 mismatch"):
            self.run_checker(edits(row), (path, content + b"changed"))
        with self.assertRaisesRegex(SystemExit, "evidence verdict mismatch"):
            self.run_checker(edits(row.replace("PASS", "FAIL")), (path, content))
        with self.assertRaisesRegex(SystemExit, "revision absent"):
            self.run_checker(edits(row.replace(revision, "0" * 40)))
        with self.assertRaisesRegex(SystemExit, "Unexpected evidence"):
            self.run_checker(edits(row.replace("E-AT-01", "E-AT-02")))


if __name__ == "__main__":
    unittest.main()
