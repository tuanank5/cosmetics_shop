"""Archive credential-free Surefire XML from this invocation, never stale reports."""
import collections
import datetime
import json
import pathlib
import re
import sys
import xml.etree.ElementTree as ET

qa = pathlib.Path(__file__).resolve().parent
root = qa.parents[2]
phase = sys.argv[1]
started = datetime.datetime.fromisoformat((qa / (phase + '-started.txt')).read_text(encoding='utf-8-sig').strip()).timestamp()
log_path = qa / (phase + '-test.log')
raw = log_path.read_bytes()
log = raw.decode('utf-16' if raw.startswith((b'\xff\xfe', b'\xfe\xff')) else 'utf-8-sig', errors='replace')
executed = set(re.findall(r'\[INFO\] Running ([\w.]+)', log))
suites = []
out = qa / 'surefire' / phase
out.mkdir(parents=True, exist_ok=True)
for path in sorted((root / 'target/surefire-reports').glob('TEST-*.xml')):
    if path.stat().st_mtime < started:
        continue
    doc = ET.parse(path).getroot()
    if doc.get('name') not in executed:
        continue
    clean = ET.Element('testsuite', {k: doc.get(k, '0') for k in ('name', 'tests', 'failures', 'errors', 'skipped', 'time')})
    cases = []
    for case in doc.findall('testcase'):
        status = next((kind for tag, kind in [('error', 'ERROR'), ('failure', 'FAIL'), ('skipped', 'SKIPPED')] if case.find(tag) is not None), 'PASS')
        cases.append({'name': case.get('name'), 'status': status})
        child = ET.SubElement(clean, 'testcase', {k: case.get(k, '') for k in ('name', 'classname', 'time')})
        for tag in ('error', 'failure', 'skipped'):
            if case.find(tag) is not None:
                ET.SubElement(child, tag, {'message': 'See local diagnostic log; content omitted to prevent credentials in artifacts.'})
    ET.ElementTree(clean).write(out / path.name, encoding='utf-8', xml_declaration=True)
    suites.append({'name': doc.get('name'), 'cases': cases})
counts = collections.Counter(c['status'] for s in suites for c in s['cases'])
result = {'phase': phase, 'build': 'PASS' if 'BUILD SUCCESS' in log else 'FAIL' if 'BUILD FAILURE' in log else 'NOT RUN', 'totals': dict(counts), 'suites': suites, 'incomplete_suites': sorted(executed - {s['name'] for s in suites})}
(qa / (phase + '-results.json')).write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding='utf-8')
# Do not publish application diagnostics or Maven/Surefire properties: they may contain credentials.
safe = [line for line in log.splitlines() if re.match(r'^\[(INFO|WARNING|ERROR)\] (Tests run:|BUILD |Total time:)', line)]
(qa / (phase + '-summary.txt')).write_text('\n'.join(safe), encoding='utf-8')
diagnostics=[line for line in log.splitlines() if not re.search(r'(?i)password|mat_khau_bam|authorization|_csrf|set-cookie|cookie:|identified by|authentication_string',line)]
log_path.write_text('\n'.join(diagnostics)+'\n',encoding='utf-8')
print(json.dumps({k: v for k, v in result.items() if k != 'suites'}))
