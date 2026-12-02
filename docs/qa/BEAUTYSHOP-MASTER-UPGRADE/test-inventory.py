"""Summarize actual Surefire results; retain skip reasons and source gates."""
import json
import pathlib
import re
import sys
import xml.etree.ElementTree as ET

root = pathlib.Path(__file__).resolve().parents[3]
phase = sys.argv[1]
suites = []
log = root / 'docs/qa/BEAUTYSHOP-MASTER-UPGRADE' / (phase + '-test.log')
executed = set(re.findall(r'\[INFO\] Running ([\w.]+)', log.read_text(encoding='utf-8-sig') if log.exists() else ''))
for path in sorted((root / 'target/surefire-reports').glob('TEST-*.xml')):
    doc = ET.parse(path).getroot()
    name = doc.attrib['name']
    if executed and name not in executed:
        continue
    source = root / 'src/test/java' / (name.replace('.', '/') + '.java')
    gates = re.findall(r'@(?:EnabledIfEnvironmentVariable|EnabledIfSystemProperty|Disabled)[^\n]*',
                       source.read_text(encoding='utf-8') if source.exists() else '')
    suites.append(dict(name=name, tests=int(doc.attrib['tests']), failures=int(doc.attrib['failures']),
                       errors=int(doc.attrib['errors']), skipped=int(doc.attrib['skipped']), gates=gates,
                       cases=[dict(name=t.attrib['name'], status='SKIPPED' if t.find('skipped') is not None
                                   else 'FAIL' if t.find('failure') is not None else 'ERROR'
                                   if t.find('error') is not None else 'PASS',
                                   reason=t.find('skipped').attrib.get('message', '')
                                   if t.find('skipped') is not None else '') for t in doc.findall('testcase')]))
total = {key: sum(s[key] for s in suites) for key in ['tests', 'failures', 'errors', 'skipped']}
total['passed'] = total['tests'] - total['failures'] - total['errors'] - total['skipped']
out = root / 'docs/qa/BEAUTYSHOP-MASTER-UPGRADE' / (phase + '-results.json')
out.write_text(json.dumps(dict(phase=phase, totals=total, suites=suites), ensure_ascii=False, indent=2), encoding='utf-8')
print(json.dumps(total))
