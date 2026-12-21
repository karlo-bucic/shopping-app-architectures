"""Measures the architecture modules and prints one table to compare them.

Usage (from the project root):

    python scripts/metrics.py            # every architecture module that exists
    python scripts/metrics.py mvvm mvi   # only these modules
    python scripts/metrics.py --no-build # read the reports that are already there

The numbers come from detekt (size and complexity), the JUnit results (number
of tests) and Kover (coverage). The table is also written to
build/reports/metrics.md and build/reports/metrics.json.
"""

import argparse
import json
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ElementTree
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ARCHITECTURES = ["mvp", "mvvm", "mvi", "clean"]

# Labels from the detekt markdown report, mapped to our names.
DETEKT_VALUES = {
    "source lines of code (sloc)": "sloc",
    "logical lines of code (lloc)": "lloc",
    "comment lines of code (cloc)": "comment_lines",
    "cyclomatic complexity (mcc)": "cyclomatic",
    "cognitive complexity": "cognitive",
    "number of total code smells": "code_smells",
    "number of properties": "properties",
    "number of functions": "functions",
    "number of classes": "classes",
    "number of packages": "packages",
    "number of kt files": "files",
}


def run_reports(modules):
    gradlew = ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")
    tasks = [f":{module}:metricsReports" for module in modules]
    subprocess.run([str(gradlew), *tasks, "--console=plain", "-q"], cwd=ROOT, check=True)


def read_detekt(report):
    values = {}
    for line in report.read_text(encoding="utf-8").splitlines():
        match = re.match(r"\* ([\d,]+) (.+)$", line.strip())
        if match and match.group(2) in DETEKT_VALUES:
            values[DETEKT_VALUES[match.group(2)]] = int(match.group(1).replace(",", ""))
    return values


def read_tests(results):
    total = failed = 0
    for report in results.glob("*.xml"):
        suite = ElementTree.parse(report).getroot()
        total += int(suite.get("tests"))
        failed += int(suite.get("failures")) + int(suite.get("errors"))
    return total, failed


def read_coverage(report):
    counters = {c.get("type"): c for c in ElementTree.parse(report).getroot().findall("counter")}

    def percent(kind):
        counter = counters[kind]
        covered, missed = int(counter.get("covered")), int(counter.get("missed"))
        return round(100 * covered / (covered + missed), 1)

    return percent("LINE"), percent("BRANCH")


def measure(module):
    build = ROOT / module / "build"
    main = read_detekt(build / "reports/detekt/detekt.md")
    test = read_detekt(build / "reports/detekt/test.md")
    tests, failed = read_tests(build / "test-results/testDebugUnitTest")
    line_coverage, branch_coverage = read_coverage(build / "reports/kover/reportDebug.xml")
    return {
        "module": module,
        "files": main["files"],
        "classes": main["classes"],
        "functions": main["functions"],
        "packages": main["packages"],
        "sloc": main["sloc"],
        "lloc": main["lloc"],
        "cyclomatic": main["cyclomatic"],
        "cyclomatic_per_function": round(main["cyclomatic"] / max(main["functions"], 1), 2),
        "cognitive": main["cognitive"],
        "code_smells": main["code_smells"],
        "tests": tests,
        "failed_tests": failed,
        "test_sloc": test["sloc"],
        "test_to_production": round(test["sloc"] / max(main["sloc"], 1), 2),
        "line_coverage": line_coverage,
        "branch_coverage": branch_coverage,
    }


ROWS = [
    ("Kotlin files", "files"),
    ("Classes and interfaces (no objects)", "classes"),
    ("Functions", "functions"),
    ("Packages", "packages"),
    ("Source lines (sloc)", "sloc"),
    ("Logical lines (lloc)", "lloc"),
    ("Cyclomatic complexity", "cyclomatic"),
    ("Cyclomatic per function", "cyclomatic_per_function"),
    ("Cognitive complexity", "cognitive"),
    ("detekt findings", "code_smells"),
    ("Unit tests", "tests"),
    ("Test source lines", "test_sloc"),
    ("Test to production lines", "test_to_production"),
    ("Line coverage (%)", "line_coverage"),
    ("Branch coverage (%)", "branch_coverage"),
]


def to_markdown(results):
    header = "| Metric | " + " | ".join(r["module"] for r in results) + " |"
    divider = "|---|" + "---:|" * len(results)
    rows = [f"| {label} | " + " | ".join(str(r[key]) for r in results) + " |" for label, key in ROWS]
    return "\n".join([header, divider, *rows])


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("modules", nargs="*", help="modules to measure, by default every architecture module")
    parser.add_argument("--no-build", action="store_true", help="only read the existing reports")
    args = parser.parse_args()

    modules = args.modules or [m for m in ARCHITECTURES if (ROOT / m / "build.gradle.kts").exists()]
    if not modules:
        print("No architecture module to measure.")
        return
    if not args.no_build:
        run_reports(modules)

    results = [measure(module) for module in modules]
    table = to_markdown(results)
    out = ROOT / "build/reports"
    out.mkdir(parents=True, exist_ok=True)
    (out / "metrics.md").write_text(table + "\n", encoding="utf-8")
    (out / "metrics.json").write_text(json.dumps(results, indent=2) + "\n", encoding="utf-8")
    print(table)
    if any(r["failed_tests"] for r in results):
        sys.exit("Some unit tests failed, so the numbers are not reliable.")


if __name__ == "__main__":
    main()
