"""Export only Surefire identities and outcomes, without properties, payloads or credentials."""
import json
from pathlib import Path
import re
import sys
from xml.etree import ElementTree

phase, log_path, out_path = sys.argv[1:]
out = Path(out_path)
log = Path(log_path)
data = log.read_bytes()
encoding = "utf-16" if data.startswith((b"\xff\xfe", b"\xfe\xff")) else "utf-8-sig"
lines = data.decode(encoding, errors="replace").splitlines()
if not any(line.strip() == "[INFO] BUILD SUCCESS" for line in lines):
    raise SystemExit("Incomplete gate")
names = set()
summary = []
for line in lines:
    match = re.search(r"Tests run: .* -- in ([\w.]+)$", line)
    if match:
        names.add(match[1])
    if match or re.match(r"^\[INFO\] (Tests run: |BUILD SUCCESS|Finished at: |Total time: )", line):
        summary.append(line)
if not names:
    raise SystemExit("Missing suite summaries")
cases = {}
markers = set()
for name in sorted(names):
    root = ElementTree.parse(Path("target/surefire-reports") / ("TEST-" + name + ".xml")).getroot()
    for test in root.findall("testcase"):
        outcome = next((status for node, status in (("failure","FAIL"),("error","FAIL"),("skipped","SKIP"))
                        if test.find(node) is not None), "PASS")
        identifier = test.get("classname") + "#" + test.get("name")
        if identifier in cases:
            raise SystemExit("Duplicate testcase identifier")
        cases[identifier] = outcome
        for line in (test.findtext("system-out") or "").splitlines():
            if re.fullmatch(r"\[(AI-HISTORY WebKit|AI-OPS WebKit)\] PASS (online|offline|disabled|ready|enabled)",line) or line.startswith("[AI-HISTORY Schema] PASS "):
                markers.add(line)
    if int(root.get("tests")) != len(root.findall("testcase")):
        raise SystemExit("Suite count mismatch")
total = sum(v == "PASS" for v in cases.values())
skips = sum(v == "SKIP" for v in cases.values())
if not any(f"Tests run: {len(cases)}, Failures: 0, Errors: 0, Skipped: {skips}" in l for l in summary):
    raise SystemExit("Aggregate count mismatch")
out.mkdir(parents=True,exist_ok=True)
(out/(phase+".log")).write_bytes(("\n".join(summary)+"\n").encode())
(out/(phase+"-cases.json")).write_bytes((json.dumps(cases,indent=2)+"\n").encode())
if phase=="integration":
    (out/"browser-schema.log").write_bytes(("\n".join(sorted(markers))+"\n").encode())
print(phase, total,"PASS",skips,"SKIP")
