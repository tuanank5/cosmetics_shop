"""Check the documentation closeout index without emitting sensitive values."""
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import xml.etree.ElementTree as ET

qa=Path(__file__).resolve().parent
root=qa.parents[2]
paths=subprocess.check_output(['git','diff','--cached','--name-only','-z'],cwd=root).decode('utf-8').split('\0')
allowed=('docs/qa/BEAUTYSHOP-PR53-MERGE/','docs/ui/screenshots/BEAUTYSHOP-PR53-MERGE/','docs/reviews/BEAUTYSHOP-PR53-MERGE-REPORT.md')
patterns={
    'native_auth_verifier':rb'\*[A-Fa-f0-9]{40}\b',
    'bcrypt':rb'\$2[aby]\$[0-9]{2}\$[./A-Za-z0-9]{53}',
    'private_key':rb'-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----',
    'provider_token':rb'(?:sk-(?:proj-)?[A-Za-z0-9_-]{32,}|gh[pousr]_[A-Za-z0-9]{30,})',
}
secret=os.environ.get('DB_PASSWORD','').encode()
files=[];findings=[]
for path in filter(None,paths):
    assert path.startswith(allowed), 'Unexpected staged scope'
    assert '/runtime/' not in path and not path.endswith(('.log','.class','.jar','.dump','.zip'))
    data=subprocess.check_output(['git','show',':'+path],cwd=root)
    for kind,pattern in patterns.items():
        count=len(re.findall(pattern,data))
        if count:findings.append({'path':path,'kind':kind,'count':count})
    if len(secret)>=8 and secret in data:findings.append({'path':path,'kind':'exact_env_db_password','count':1})
    if path.endswith('.json'):json.loads(data)
    if path.endswith('.xml'):
        doc=ET.fromstring(data)
        assert doc.find('properties') is None and doc.find('system-out') is None and doc.find('system-err') is None
        assert int(doc.get('tests'))==len(doc.findall('testcase'))
    files.append({'path':path,'size':len(data),'sha256':hashlib.sha256(data).hexdigest()})
record={'files':files,'findings':findings,'credential_values_emitted':False,'runtime_or_build_staged':False,
        'largest':sorted(files,key=lambda row:row['size'],reverse=True)[:5]}
(qa/'closeout-scan.json').write_text(json.dumps(record,indent=2),encoding='utf-8')
assert not findings, 'Potential credential detected; inspect privately before committing'
print(json.dumps({'files':len(files),'bytes':sum(row['size'] for row in files),'findings':len(findings)}))
