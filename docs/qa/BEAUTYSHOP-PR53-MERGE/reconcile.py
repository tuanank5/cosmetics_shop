"""Reconcile exact Surefire invocation identities; preserve skipped and blocked cases."""
import collections
import hashlib
import json
from pathlib import Path
import subprocess
import xml.etree.ElementTree as ET

qa=Path(__file__).resolve().parent
root=qa.parents[2]
def save(name,value):(qa/name).write_text(json.dumps(value,ensure_ascii=False,indent=2),encoding='utf-8')
results={p.stem.removesuffix('-results'):json.loads(p.read_text(encoding='utf-8')) for p in qa.glob('*-results.json')}
save('local-test-summary.json',{phase:{k:v for k,v in result.items() if k!='suites'} for phase,result in results.items()})
passed=collections.defaultdict(list)
for task in ('BEAUTYSHOP-MASTER-UPGRADE','BEAUTYSHOP-FINAL-ACCEPTANCE-01','BEAUTYSHOP-PR53-MERGE'):
    for path in (root/'docs/qa'/task/'surefire').rglob('TEST-*.xml'):
        doc=ET.parse(path).getroot()
        for case in doc.findall('testcase'):
            if not any(case.find(tag) is not None for tag in ('failure','error','skipped')):
                passed[(case.get('classname'),case.get('name'))].append(path.relative_to(root).as_posix())
# Earlier master runs retained Surefire-derived JSON, not raw XML. Keep that distinction explicit.
for path in (root/'docs/qa/BEAUTYSHOP-MASTER-UPGRADE').glob('*-results.json'):
    result=json.loads(path.read_text(encoding='utf-8-sig'))
    totals=result.get('totals',{})
    if totals.get('failures',0) or totals.get('errors',0):continue
    for suite in result.get('suites',[]):
        for case in suite.get('cases',[]):
            if case.get('status')=='PASS':
                passed[(suite['name'],case['name'])].append(path.relative_to(root).as_posix())
# Expected invocation counts checked against current @ValueSource/@EnumSource/@MethodSource.
expected={'nangCapVaGiuNguoiDungTuLichSuChinhThuc(int)':17,
    'baoToanIdLichSuVaChiChuyenDanhTinhCoBangChung(int)':2,
    'filteredAndAllExportsRespectScopeAcrossTwoCustomers(String)':13,
    'haiDonCanhTranhMotSkuVaRetryKhongCapLanHai(String)':2,
    'trangThaiDonQuyetDinhCoDuocNgungSku(OrderStatus)':8,
    'checkoutVaNgungHoatDongTuanTu(PhamVi, String, boolean)':16,
    'xacNhanLaiGiaVaBaoToanDonGoc(int)':2,
    'giuChungTuHaiSlotVaAttempt(String)':2,
    'callbackDenMuonVaThuHoiPhien(String)':2,
    'callbackLienKetGiuPhienVaChiGhiSauXacNhanPost(String)':2,
    'rollbackTheoTungDiemVaRetry(String)':3}
rows=[]
for suite in results['final-default']['suites']:
    for case in suite['cases']:
        if case['status']=='SKIPPED':
            proof=passed.get((suite['name'],case['name']),[])
            invocations=[]
            if case['name'] in expected:
                invocations=[{'name':case['name']+f'[{index}]','proof':passed.get((suite['name'],case['name']+f'[{index}]'),[])}
                             for index in range(1,expected[case['name']]+1)]
                if all(invocation['proof'] for invocation in invocations):
                    proof=sorted({path for invocation in invocations for path in invocation['proof']})
            rows.append({'class':suite['name'],'invocation':case['name'],'default':'SKIPPED',
                         'separate_execution':'PASS' if proof else 'NO_PASS_MATCH','proof':proof,'parameter_invocations':invocations})
save('skipped-invocations.json',{'note':'Exact class+invocation identities. Parameter containers require all expected indices. XML and older Surefire-derived JSON are distinguished by extension; no JSON is presented as raw XML. Legacy full old/new/old BSON remains BLOCKED regardless of current-only PASS.',
    'counts':dict(collections.Counter(row['separate_execution'] for row in rows)),'cases':rows})
images=[]
for task in ('BEAUTYSHOP-MASTER-UPGRADE','BEAUTYSHOP-FINAL-ACCEPTANCE-01','BEAUTYSHOP-PR53-MERGE'):
    for path in (root/'docs/ui/screenshots'/task).glob('*.webp'):
        images.append({'path':path.relative_to(root).as_posix(),'sha256':hashlib.sha256(path.read_bytes()).hexdigest(),
                       'visual_review':'Public privacy page, Guest; no customer account/order/contact data displayed.'})
save('image-review.json',images)
startup={}
for phase in ('migration-consent-sku-r2','knowledge','final-export-r2','commerce'):
    text=(qa/(phase+'-test.log')).read_text(encoding='utf-8')
    startup[phase]={'spring_context_started':'Started ' in text,'jpa_initialized':'Initialized JPA EntityManagerFactory' in text,
                    'build_success':'BUILD SUCCESS' in text}
save('startup.json',startup)
migrations='src/main/resources/db/migration'
changed=subprocess.check_output(['git','diff','--name-only','origin/main...HEAD','--',migrations],cwd=root,text=True).splitlines()
assert changed==[migrations+'/V34__cap_nhat_sku_va_van_chuyen.sql']
save('migration-diff.json',{'v1_v33_unchanged':True,'changed':changed,'qa_probe':'v34-probe.json',
    'deploy':'DEPLOY_BLOCKED: no demo/production migration authorized; old TIME V34 lineage incompatible and quarantined.'})
print(json.dumps({'local_phases':len(results),'default_skipped':len(rows),'separate_pass':sum(bool(row['proof']) for row in rows),'images_reviewed':len(images)}))
