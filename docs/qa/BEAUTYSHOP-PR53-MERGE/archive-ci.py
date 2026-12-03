"""Copy only sanitized current-head business manifests/XML, never runner logs."""
import json
from pathlib import Path
import shutil
import xml.etree.ElementTree as ET

qa=Path(__file__).resolve().parent
status=json.loads((qa/'ci-status.json').read_text())
runs=status['runs']
assert len(runs)==5 and all(r['headSha']==status['head'] and r['conclusion']=='success' for r in runs)
manifest=[]
for directory in sorted((qa/'runtime/ci-download').glob('business-qa-*')):
    scope=directory.name.removeprefix('business-qa-')
    out=qa/'ci'/scope
    out.mkdir(parents=True,exist_ok=True)
    inputs=[path for path in directory.rglob('ci-results.json') if 'BEAUTYSHOP-FINAL-ACCEPTANCE-01' in path.parts]
    assert len(inputs)==1
    result=json.loads(inputs[0].read_text())
    assert result['build']=='PASS' and not result['totals'].get('FAIL',0) and not result['totals'].get('ERROR',0)
    shutil.copyfile(inputs[0],out/'ci-results.json')
    xmls=list(directory.rglob('TEST-*.xml'))
    assert xmls
    for path in xmls:
        doc=ET.parse(path).getroot()
        assert doc.find('properties') is None and doc.find('system-out') is None and doc.find('system-err') is None
        assert not doc.findall('.//testcase/system-out') and not doc.findall('.//testcase/system-err')
        shutil.copyfile(path,out/path.name)
    manifest.append({'scope':scope,'head':status['head'],'totals':result['totals'],'xml_files':len(xmls)})
assert len(manifest)==5
(qa/'ci-integration-summary.json').write_text(json.dumps(manifest,indent=2),encoding='utf-8')
print(json.dumps(manifest))
