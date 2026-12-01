#!/usr/bin/env python3
"""
Builds a Markdown test-execution log from Maven Surefire XML reports.

Usage:
    python3 generate_execution_log.py <surefire-reports-dir> <output.md> \
        --cycle "Cycle 1" --build "v1.0 (commit abc123)" [--defects map.csv]

map.csv (optional) has lines "TC-ID,DEF-ID" linking failed test cases to logged defects.
"""
import argparse
import csv
import datetime
import glob
import os
import re
import xml.etree.ElementTree as ET

TC_PATTERN = re.compile(r"TC-[A-Z]+(?:-[A-Z]+)?-\d+")


def tc_sort_key(tc_id):
    prefix, num = tc_id.rsplit("-", 1)
    return prefix, int(num)


def load_results(report_dir):
    results = []
    for path in sorted(glob.glob(os.path.join(report_dir, "TEST-*.xml"))):
        suite = ET.parse(path).getroot()
        for case in suite.iter("testcase"):
            name = case.get("name", "")
            match = TC_PATTERN.search(name)
            if not match:
                continue
            tc_id = match.group(0)
            title = name[match.start():]
            title = title.split(":", 1)[1].strip() if ":" in title else title
            problem = case.find("failure")
            if problem is None:
                problem = case.find("error")
            if problem is not None:
                status = "FAIL"
                actual = (problem.get("message") or problem.get("type") or "").strip()
                actual = actual.replace("\n", " ").replace("|", "\\|")
            elif case.find("skipped") is not None:
                status, actual = "SKIPPED", "Not executed"
            else:
                status, actual = "PASS", "As expected"
            results.append({
                "id": tc_id,
                "module": case.get("classname", ""),
                "title": title.replace("|", "\\|"),
                "status": status,
                "actual": actual,
                "time": float(case.get("time", "0") or 0),
            })
    results.sort(key=lambda r: tc_sort_key(r["id"]))
    return results


def load_defects(path):
    mapping = {}
    if path and os.path.exists(path):
        with open(path, newline="") as f:
            for row in csv.reader(f):
                if len(row) >= 2 and row[0].startswith("TC-"):
                    mapping[row[0].strip()] = row[1].strip()
    return mapping


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("report_dir")
    ap.add_argument("output")
    ap.add_argument("--cycle", required=True)
    ap.add_argument("--build", required=True)
    ap.add_argument("--defects")
    args = ap.parse_args()

    results = load_results(args.report_dir)
    defects = load_defects(args.defects)
    total = len(results)
    passed = sum(r["status"] == "PASS" for r in results)
    failed = sum(r["status"] == "FAIL" for r in results)
    skipped = total - passed - failed

    modules = {}
    for r in results:
        m = modules.setdefault(r["module"], [0, 0, 0])
        m[0] += 1
        m[1] += r["status"] == "PASS"
        m[2] += r["status"] == "FAIL"

    icon = {"PASS": "✅ PASS", "FAIL": "❌ FAIL", "SKIPPED": "⏭ SKIPPED"}
    lines = [
        f"# Test Execution Log — {args.cycle}",
        "",
        "| Field | Value |",
        "|-------|-------|",
        f"| Build under test | {args.build} |",
        f"| Executed on | {datetime.date.today().isoformat()} |",
        "| Executed with | `mvn test` (JUnit 5.10, Maven Surefire 3.2.5, OpenJDK 17) |",
        f"| Total executed | **{total}** |",
        f"| Passed | **{passed}** |",
        f"| Failed | **{failed}** |",
        f"| Skipped | {skipped} |",
        f"| Pass rate | **{passed / total * 100:.1f} %** |" if total else "| Pass rate | n/a |",
        "",
        "## Summary by module",
        "",
        "| Module / technique | Executed | Passed | Failed |",
        "|--------------------|---------:|-------:|-------:|",
    ]
    for name, (t, p, f) in modules.items():
        lines.append(f"| {name} | {t} | {p} | {f} |")
    lines += [
        "",
        "## Detailed results",
        "",
        "| TC ID | Test case | Status | Actual result | Defect |",
        "|-------|-----------|--------|---------------|--------|",
    ]
    for r in results:
        defect = defects.get(r["id"], "") if r["status"] == "FAIL" else ""
        if defect:
            defect = f"[{defect}](../../04_Defect_Reports/{defect}.md)"
        lines.append(f"| {r['id']} | {r['title']} | {icon[r['status']]} | {r['actual']} | {defect} |")
    lines.append("")

    os.makedirs(os.path.dirname(os.path.abspath(args.output)), exist_ok=True)
    with open(args.output, "w") as f:
        f.write("\n".join(lines))
    print(f"{args.cycle}: {total} executed, {passed} passed, {failed} failed -> {args.output}")


if __name__ == "__main__":
    main()
