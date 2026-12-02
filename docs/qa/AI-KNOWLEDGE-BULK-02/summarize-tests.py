"""Extract counts and skipped test IDs only. Never export Surefire properties or HTTP payloads."""
import json
import pathlib
import xml.etree.ElementTree as ET

root = pathlib.Path(__file__).resolve().parents[3]
out = pathlib.Path(__file__).resolve().parent
reports = root / 'target/qa-ai-knowledge-bulk-02/surefire-reports'
summary = {'tests': 0, 'passed': 0, 'failures': 0, 'errors': 0, 'skipped': 0, 'classes': []}
skipped = []
for path in sorted(reports.glob('TEST-*.xml')):
    suite = ET.parse(path).getroot()
    row = {'class': suite.get('name')}
    for key in ('tests', 'failures', 'errors', 'skipped'):
        row[key] = int(suite.get(key, '0'))
        summary[key] += row[key]
    row['passed'] = row['tests'] - row['failures'] - row['errors'] - row['skipped']
    summary['classes'].append(row)
    for case in suite.findall('testcase'):
        skip = case.find('skipped')
        if skip is not None:
            skipped.append({'class': case.get('classname', suite.get('name')),
                            'test': case.get('name'), 'reason': skip.get('message', 'JUnit skipped')})
summary['passed'] = summary['tests'] - summary['failures'] - summary['errors'] - summary['skipped']
if len(skipped) != summary['skipped']:
    raise SystemExit('Skipped inventory does not reconcile with test counts')
for name, value in [('full-suite-summary.json', summary), ('skipped-tests.json', skipped)]:
    target = out / name
    with target.open('x', encoding='utf-8') as stream:
        json.dump(value, stream, ensure_ascii=False, indent=2)
        stream.write('\n')
lines = ['# Integration và test có điều kiện chưa chạy ở suite đầy đủ', '',
         f"Tổng {summary['skipped']} ca bị bỏ qua. Danh sách từng phương thức và lý do ở `skipped-tests.json`.", '']
for row in summary['classes']:
    if row['skipped']:
        reasons = sorted({s['reason'] for s in skipped if s['class'] == row['class']})
        lines.append(f"- `{row['class']}`: {row['skipped']} ca. {'; '.join(reasons)}.")
with (out / 'skipped-inventory.md').open('x', encoding='utf-8') as stream:
    stream.write('\n'.join(lines) + '\n')
print(json.dumps({key: value for key, value in summary.items() if key != 'classes'}))
