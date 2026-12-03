"""Read-only last gate. The merge command separately pins the reviewed head SHA."""
import json
from pathlib import Path
import subprocess

qa=Path(__file__).resolve().parent
repo='tuanank5/cosmetics_shop'
expected='edb85d0910274e37261df1ad076ed417c2012209'
base='d972defa8ef86702cb054bab4e6ad13423daf1d0'
def command(*args):return subprocess.check_output(args,stderr=subprocess.PIPE).decode('utf-8').strip()
def api(path):return json.loads(command('gh','api',path))
assert command('git','rev-parse','HEAD')==expected
assert command('git','rev-parse','origin/main')==base
assert command('git','rev-parse','origin/audit/beautyshop-master-upgrade')==expected
assert not command('git','status','--porcelain','--untracked-files=no')
pr=json.loads(command('gh','pr','view','53','--json','number,state,isDraft,mergeable,mergeStateStatus,headRefOid,baseRefName,statusCheckRollup,reviewDecision'))
assert pr['state']=='OPEN' and pr['baseRefName']=='main' and pr['headRefOid']==expected
assert pr['mergeable']=='MERGEABLE' and pr['mergeStateStatus'] in ('CLEAN','HAS_HOOKS')
assert len(pr['statusCheckRollup'])==9
assert all(check['status']=='COMPLETED' and check['conclusion']=='SUCCESS' for check in pr['statusCheckRollup'])
reviews=api(f'repos/{repo}/pulls/53/reviews?per_page=100')
assert reviews==[], 'Review state changed; reassess approvals and requested changes'
policy=api(f'repos/{repo}/branches/main')
assert policy['commit']['sha']==base and policy['protected'] is False
assert api(f'repos/{repo}/rulesets')==[], 'Rules changed; reassess without bypass'
query='query{repository(owner:"tuanank5",name:"cosmetics_shop"){pullRequest(number:53){reviewThreads(first:100){nodes{id isResolved}pageInfo{hasNextPage}}}}}'
threads=json.loads(command('gh','api','graphql','-f','query='+query))['data']['repository']['pullRequest']['reviewThreads']
assert not threads['pageInfo']['hasNextPage'] and all(thread['isResolved'] for thread in threads['nodes'])
for phase in ('final-default','final-export-r2','migration-consent-sku-r2','commerce','knowledge'):
    result=json.loads((qa/(phase+'-results.json')).read_text())
    assert result['build']=='PASS' and not result['totals'].get('FAIL') and not result['totals'].get('ERROR')
package_log=(qa/'final-default-package.log').read_bytes()
package_log=package_log.decode('utf-16' if package_log.startswith((b'\xff\xfe',b'\xfe\xff')) else 'utf-8-sig')
assert 'BUILD SUCCESS' in package_log
assert json.loads((qa/'v34-probe.json').read_text())['status']=='PASS'
assert not json.loads((qa/'secret-scan.json').read_text())['findings']
record={'head':expected,'base':base,'pr':pr,'reviews':reviews,'protected':False,'rulesets':[],
        'unresolved_threads':0,'bypass':False,'merge_gate':'PASS','deploy':'DEPLOY_BLOCKED'}
(qa/'premerge-gate.json').write_text(json.dumps(record,indent=2),encoding='utf-8')
print(json.dumps({'merge_gate':'PASS','head':expected,'checks':9,'required_approvals':0,'bypass':False}))
