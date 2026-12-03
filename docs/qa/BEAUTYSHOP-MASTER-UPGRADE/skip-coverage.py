"""Reconcile default skips with passing opt-in runs by exact Surefire class and case."""
import collections
import json
import re
from pathlib import Path

qa = Path(__file__).resolve().parent
passing = collections.defaultdict(set)
for path in sorted(qa.glob("*-results.json")):
    doc = json.loads(path.read_text(encoding="utf-8"))
    if doc["phase"] in {"baseline", "final-default"} or doc.get("build") != "PASS":
        continue
    for suite in doc["suites"]:
        invocations = collections.defaultdict(list)
        for case in suite["cases"]:
            if case["status"] == "PASS":
                passing[suite["name"], case["name"]].add(doc["phase"])
            invocation = re.fullmatch(r"(.+\))\[\d+\]", case["name"])
            if invocation:
                invocations[invocation[1]].append(case["status"])
        # A disabled parameterized method is reported once, without invocation indices.
        for method, statuses in invocations.items():
            if all(status == "PASS" for status in statuses):
                passing[suite["name"], method].add(doc["phase"])

report = {}
for phase in ("baseline", "final-default"):
    doc = json.loads((qa / (phase + "-results.json")).read_text(encoding="utf-8"))
    groups = []
    for suite in doc["suites"]:
        skipped = [case for case in suite["cases"] if case["status"] == "SKIPPED"]
        if not skipped:
            continue
        cases = [
            {"case": case["name"], "reason": case["reason"],
             "passed_in": sorted(passing[suite["name"], case["name"]])}
            for case in skipped
        ]
        groups.append({"suite": suite["name"], "gates": suite["gates"], "cases": cases})
    total = sum(len(group["cases"]) for group in groups)
    assert total == doc["totals"]["skipped"]
    covered = sum(bool(case["passed_in"]) for group in groups for case in group["cases"])
    report[phase] = {"skipped": total, "passed_in_separate_run": covered,
                     "without_separate_pass": total-covered, "suites": groups}
    print(phase, total, covered, total-covered)
(qa / "skip-coverage.json").write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
