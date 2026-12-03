"""Safe fast-forward after GitHub confirms MERGED; never stash/reset/clean/delete."""
import hashlib
import json
from pathlib import Path
import subprocess

qa=Path(__file__).resolve().parent
root=qa.parents[2]
def command(*args):return subprocess.check_output(args,cwd=root,stderr=subprocess.PIPE).decode('utf-8',errors='replace').strip()
def save(name,value):(qa/name).write_text(json.dumps(value,ensure_ascii=False,indent=2),encoding='utf-8')
pr=json.loads(command('gh','pr','view','53','--json','state,headRefOid,mergeCommit,mergedAt,url'))
assert pr['state']=='MERGED' and pr['headRefOid']=='edb85d0910274e37261df1ad076ed417c2012209'
merge=pr['mergeCommit']['oid']
assert merge=='54666cad25e9fe4aa6f0e2969c3fd706a0380176'
save('merge-result.json',pr)
assert not command('git','status','--porcelain','--untracked-files=no')
before={'branch':command('git','branch','--show-current'),'head':command('git','rev-parse','HEAD'),
        'local_main':command('git','rev-parse','main'),'status':command('git','status','--short').splitlines()}
save('before-sync.json',before)
command('git','fetch','origin')
assert command('git','rev-parse','origin/main')==merge, 'Remote main changed; reassess before sync'
subprocess.run(['git','merge-base','--is-ancestor','main','origin/main'],cwd=root,check=True)
command('git','switch','main')
command('git','pull','--ff-only','origin','main')
assert command('git','rev-parse','HEAD')==command('git','rev-parse','main')==command('git','rev-parse','origin/main')==merge
preserved=[]
for row in json.loads((qa/'untracked-before.json').read_text(encoding='utf-8')):
    if row['path'].startswith(('docs/qa/BEAUTYSHOP-PR53-MERGE/','docs/ui/screenshots/BEAUTYSHOP-PR53-MERGE/')):continue
    path=root/row['path']
    assert path.exists(), row['path']
    if row['sha256']:assert hashlib.sha256(path.read_bytes()).hexdigest()==row['sha256'], row['path']
    preserved.append(row)
save('preserved-untracked.json',{'count':len(preserved),'all_match':True,'files':preserved})
save('sync-result.json',{'merge':merge,'github_main':merge,'local_main':merge,'head':merge,
                       'branch':'main','fast_forward':True,'untracked_preserved':True,'backup_move_required':False})
print(json.dumps({'state':'MERGED','merge':merge,'local_main':merge,'untracked_files_preserved':len(preserved)}))
