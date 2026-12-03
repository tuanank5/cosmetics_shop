"""Reconcile original 37 gaps against archived Surefire invocation identities."""
import collections
import json
import pathlib
import re

qa=pathlib.Path(__file__).resolve().parent
root=qa.parents[2]
original=root/'docs/qa/BEAUTYSHOP-MASTER-UPGRADE/skip-coverage.json'
old=json.loads(original.read_text(encoding='utf-8'))
phases=[json.loads(p.read_text(encoding='utf-8')) for p in sorted(qa.glob('*-results.json'))]
passing=collections.defaultdict(list)
for phase in phases:
    if phase['build']!='PASS':
        continue
    for suite in phase['suites']:
        methods=collections.defaultdict(list)
        for case in suite['cases']:
            method=re.sub(r'\[\d+\]$','',case['name'])
            methods[method].append(case)
        for method,cases in methods.items():
            if all(c['status']=='PASS' for c in cases):
                passing[suite['name'],method].append({'phase':phase['phase'],'invocations':[c['name'] for c in cases],
                    'xml':f"surefire/{phase['phase']}/TEST-{suite['name']}.xml"})

excluded={'dumpVaPhucHoiSqlBsonIndexVaAnhSangDichRieng','backupCanAllowlistVaCsrf','restoreDeletedAndExpired','taoMauSaoLuu'}
expected={'nangCapVaGiuNguoiDungTuLichSuChinhThuc(int)':17,'baoToanIdLichSuVaChiChuyenDanhTinhCoBangChung(int)':2}
records=[]
for suite in old['final-default']['suites']:
    for case in suite['cases']:
        if case['passed_in']:
            continue
        method=case['case']
        evidence=[r for r in passing[suite['suite'],method] if len(r['invocations'])==expected.get(method,1)]
        legacy=method=='documentRoundTripAcrossPackageVersions'
        status='NOT RUN' if method in excluded else 'BLOCKED' if legacy else 'PASS' if evidence else 'NOT RUN'
        domain=('Migration/auth P0' if any(t in suite['suite'] for t in ('Migration','Collation','MaNghiep','OAuthSchema'))
            else 'AI/RAG P1' if any(t in suite['suite'] for t in ('OpenAi','TuVan'))
            else 'Mongo/review P1' if any(t in suite['suite'] for t in ('Mongo','Bson')) else 'Commerce/UI P0')
        reason=('EXCLUDED_BACKUP_RESTORE; tests retained unchanged' if method in excluded else
            'Only current new-roundtrip binary verified with synthetic legacy BSON. Historical entity-package binary required for old-write and old-read; no source copies permitted.' if legacy else
            'All expected invocations passed' if evidence else 'No complete passing invocation evidence')
        records.append({'suite':suite['suite'],'case':method,'domain':domain,'priority':'P1' if 'P1' in domain else 'P0',
            'status':status,'reason':reason,'expected_invocations':expected.get(method,1),'evidence':evidence})
counts=dict(collections.Counter(r['status'] for r in records))
assert len(records)==37
report={'original_skipped':276,'prior_task_pass_manifest':239,'newly_closed_methods':counts.get('PASS',0),
    'covered_with_prior_manifest':239+counts.get('PASS',0),'excluded_backup_restore':4,'statuses':counts,'cases':records,
    'scope_note':'PASS counts methods/placeholders from the original default run; invocation lists are explicit. Prior 239 retained as prior-task manifests, not relabeled as new executions.'}
(qa/'skip-coverage.json').write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding='utf-8')
old['FINAL-ACCEPTANCE-01']=report
original.write_text(json.dumps(old,ensure_ascii=False,indent=2),encoding='utf-8')
table=['| # | Class / method | Nhóm | Kết quả | Bằng chứng / dependency |','|---:|---|---|---|---|']
for i,r in enumerate(records,1):
    runs=', '.join(x['phase']+' ('+str(len(x['invocations']))+' invocation)' for x in r['evidence'])
    table.append(f"| {i} | `{r['suite'].split('.')[-1]}#{r['case']}` | {r['domain']} | {r['status']} | {runs or r['reason']} |")
(qa/'37-cases.md').write_text('\n'.join(table)+'\n',encoding='utf-8')
manifest=json.loads((qa/'migration-manifest.json').read_text(encoding='utf-8'))
by_version={m['version']:m for m in manifest}
db=json.loads((qa/'database-readonly.json').read_text(encoding='utf-8'))
compat=[]
for schema in db['schemas']:
    mismatches=[]
    for row in schema.get('history',[]):
        m=by_version.get(row[0],{})
        description=m.get('script','').partition('__')[2].removesuffix('.sql').replace('_',' ')
        if str(m.get('checksum'))!=row[3] or m.get('script')!=row[2] or description!=row[1] or row[4]!='1':
            mismatches.append({'version':row[0],'description':row[1],'script':row[2],'checksum':row[3],'success':row[4]})
    compat.append({'schema':schema['schema'],'history_compatible':not mismatches,'mismatches':mismatches,
        'latest':schema.get('history',[])[-1:], 'runtime_or_data_validation':'NOT RUN; SELECT-only comparison, no app or migration on these schemas'})
(qa/'database-compatibility.json').write_text(json.dumps(compat,ensure_ascii=False,indent=2),encoding='utf-8')
matrix=json.loads((root/'docs/qa/BEAUTYSHOP-MASTER-UPGRADE/business-matrix.json').read_text(encoding='utf-8'))
checks=[]
for row in matrix:
    paths=set(row['existing_tests']+row['files_to_review_or_edit']+row['flow']['controllers']+row['flow']['ui'])
    checks.append({'id':row['id'],'business':row['business'],'priority':row['priority'],'missing_paths':[p for p in sorted(paths) if not (root/p).is_file()]})
(qa/'business-matrix-crosscheck.json').write_text(json.dumps(checks,ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps({k:v for k,v in report.items() if k not in ('cases','scope_note')}))
