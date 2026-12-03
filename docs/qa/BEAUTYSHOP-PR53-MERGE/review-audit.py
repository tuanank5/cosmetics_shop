"""Paginated PR inventory and full-blob inspection; never prints credential values."""
import collections
import hashlib
import io
import json
import os
from pathlib import Path
import re
import subprocess
import xml.etree.ElementTree as ET
import zipfile

root=Path(subprocess.check_output(['git','rev-parse','--show-toplevel'],text=True).strip())
qa=Path(__file__).resolve().parent
def command(*args):return subprocess.check_output(args,cwd=root,stderr=subprocess.PIPE)
def git(*args):return command('git',*args).decode('utf-8',errors='replace').strip()
def api(path):return json.loads(command('gh','api',path))
def save(name,value):(qa/name).write_text(json.dumps(value,ensure_ascii=False,indent=2),encoding='utf-8')
head=git('rev-parse','HEAD')
base=git('rev-parse','origin/main')
snapshot={'head':head,'base':base,'branch':git('branch','--show-current'),'status':git('status','--short').splitlines(),
    'commits':git('log','--format=%H %s','origin/main..HEAD').splitlines()}
save('git-before.json',snapshot)
paths=command('git','ls-files','--others','--exclude-standard','-z').decode('utf-8').split('\0')
untracked=[]
for name in filter(None,paths):
    p=root/name
    untracked.append({'path':name,'kind':'directory' if p.is_dir() else 'file','sha256':hashlib.sha256(p.read_bytes()).hexdigest() if p.is_file() else None})
save('untracked-before.json',untracked)
pr=api('repos/tuanank5/cosmetics_shop/pulls/53')
save('pr-before.json',{k:pr[k] for k in ('number','state','draft','changed_files','commits','mergeable','mergeable_state') }|{'head':pr['head']['sha'],'base':pr['base']['sha']})
pages=[];files=[]
for number in range(1,100):
    page=api(f'repos/tuanank5/cosmetics_shop/pulls/53/files?per_page=100&page={number}')
    pages.append({'page':number,'count':len(page)})
    files+=page
    if len(page)<100:break
assert len(files)==pr['changed_files'] and len({f['filename'] for f in files})==len(files)
local=set(command('git','diff','--name-only','-z',f'{base}...{head}').decode('utf-8').split('\0'))-{''}
assert local=={f['filename'] for f in files},'Local/API changed paths differ'
save('api-pagination.json',{'head':head,'base':base,'count':len(files),'pages':pages,'local_paths_equal':True})
save('reviews.json',[{'id':r['id'],'state':r['state'],'commit_id':r.get('commit_id')} for r in api('repos/tuanank5/cosmetics_shop/pulls/53/reviews?per_page=100')])
threads=[];cursor=None
query='query($cursor:String){repository(owner:"tuanank5",name:"cosmetics_shop"){pullRequest(number:53){reviewThreads(first:100,after:$cursor){nodes{id isResolved isOutdated}pageInfo{hasNextPage endCursor}}}}}'
while True:
    args=['gh','api','graphql','-f','query='+query]
    if cursor:args+=['-f','cursor='+cursor]
    payload=json.loads(command(*args))['data']['repository']['pullRequest']['reviewThreads']
    threads+=payload['nodes']
    if not payload['pageInfo']['hasNextPage']:break
    cursor=payload['pageInfo']['endCursor']
save('review-threads.json',{'threads':threads,'unresolved':[t for t in threads if not t['isResolved']]})
branch=api('repos/tuanank5/cosmetics_shop/branches/main')
save('branch-policy.json',{'protected':branch['protected'],'sha':branch['commit']['sha'],'rulesets':api('repos/tuanank5/cosmetics_shop/rulesets'),'bypass_requested':False})

def blobs(refs):
    raw=subprocess.run(['git','cat-file','--batch'],input=('\n'.join(refs)+'\n').encode(),cwd=root,capture_output=True,check=True).stdout
    offset=0;out={}
    for ref in refs:
        end=raw.index(b'\n',offset);header=raw[offset:end].decode().split();offset=end+1
        if header[-1]=='missing':out[ref]=('missing',b'');continue
        length=int(header[2]);out[ref]=(header[1],raw[offset:offset+length]);offset+=length+1
    assert offset==len(raw)
    return out
refs=[head+':'+f['filename'] for f in files if f['status']!='removed']
contents=blobs(refs)
patterns={
    'native_auth_hash':rb'\*[A-Fa-f0-9]{40}\b',
    'bcrypt':rb'\$2[aby]\$[0-9]{2}\$[./A-Za-z0-9]{53}',
    'private_key':rb'-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----',
    'provider_token':rb'(?:sk-(?:proj-)?[A-Za-z0-9_-]{32,}|gh[pousr]_[A-Za-z0-9]{30,})',
}
secret=os.environ.get('DB_PASSWORD','').encode()
findings=[]
def scan(data,path,scope):
    for kind,pattern in patterns.items():
        count=len(re.findall(pattern,data))
        if count:findings.append({'path':path,'scope':scope,'kind':kind,'count':count})
    if len(secret)>=8 and secret in data:findings.append({'path':path,'scope':scope,'kind':'exact_env_db_password','count':data.count(secret)})
def category(path):
    if path.startswith('src/test/'):return 'Test'
    if path.startswith('src/main/java/'):return 'Java'
    if path.startswith('src/main/resources/templates/'):return 'Thymeleaf/HTML'
    if path.startswith('src/main/resources/db/'):return 'Flyway'
    if path.startswith('.github/'):return 'GitHub Actions'
    if path=='pom.xml' or path.endswith(('.properties','.yml','.yaml')):return 'Maven/config'
    if path.startswith(('docs/qa/','docs/ui/screenshots/')):return 'QA evidence'
    if path.endswith(('.js','.mjs','.cjs','.css')):return 'JavaScript/CSS'
    return 'Documentation'
inventory=[]
for f in files:
    path=f['filename'];kind,data=contents.get(head+':'+path,('removed',b''));suffix=Path(path).suffix.lower()
    binary=b'\0' in data[:8192] or suffix in ('.webp','.png','.jpg','.xlsx','.jar','.zip','.class')
    utf16=suffix=='.txt' and data.startswith((b'\xff\xfe',b'\xfe\xff'))
    if utf16:binary=False
    row={k:f[k] for k in ('filename','status','additions','deletions','changes')}
    row.update(category=category(path),size=len(data),sha256=hashlib.sha256(data).hexdigest(),binary=binary,review='full_blob_read_and_scanned')
    scan(data,path,'final_tree')
    if re.search(r'(^|/)(?:\.env(?:\..*)?|node_modules|runtime|target)(/|$)|\.(?:dump|bak|sql[.]gz|class|jar)$',path):
        findings.append({'path':path,'scope':'path','kind':'unexpected_runtime_or_secret_file','count':1})
    if not binary:
        text=data.decode('utf-16' if utf16 else 'utf-8-sig')
        if utf16:scan(text.encode(),path,'decoded_utf16');row['encoding']='UTF-16 text'
        if suffix=='.json':json.loads(text);row['parse']='JSON PASS'
        if suffix=='.xml':
            xml=ET.fromstring(text);row['parse']='XML PASS'
            if xml.tag=='testsuite':
                cases=xml.findall('testcase');assert int(xml.get('tests'))==len(cases)
                if xml.find('properties') is not None:findings.append({'path':path,'scope':'qa_xml','kind':'unsanitized_properties','count':1})
                row['tests']=len(cases)
    elif suffix=='.xlsx':
        with zipfile.ZipFile(io.BytesIO(data)) as book:
            assert book.testzip() is None
            sheets=[book.read(n) for n in book.namelist() if n.startswith('xl/worksheets/') and n.endswith('.xml')]
            for name in book.namelist():
                if name.endswith('.xml'):scan(book.read(name),path+'!'+name,'xlsx_xml')
            assert all(b'<f>' not in s and b'<f ' not in s for s in sheets)
            row['parse']='XLSX ZIP/XML valid; no formulas'
    inventory.append(row)
objects={}
for line in git('rev-list','--objects',f'{base}..{head}').splitlines():
    oid,_,path=line.partition(' ')
    if path:objects[oid]=path
history=blobs(list(objects))
for oid,(kind,data) in history.items():
    if kind=='blob':scan(data,objects[oid]+'@'+oid[:12],'commit_history')
save('file-inventory.json',inventory)
save('secret-scan.json',{'values_redacted':True,'files':len(inventory),'historical_blobs':sum(t=='blob' for t,d in history.values()),'findings':findings})
save('diff-summary.json',{'head':head,'base':base,'files':len(files),'categories':dict(collections.Counter(x['category'] for x in inventory)),
    'binary':[x for x in inventory if x['binary']],'largest':sorted(inventory,key=lambda x:x['size'],reverse=True)[:15],
    'total_bytes':sum(x['size'] for x in inventory),'removed':[x['filename'] for x in inventory if x['status']=='removed'],
    'backup_runtime_source_changes':[x['filename'] for x in inventory if x['filename'].startswith('src/main/') and re.search(r'(?i)backup|restore|sao.?luu',x['filename'])]})
print(json.dumps({'files':len(files),'pages':pages,'categories':dict(collections.Counter(x['category'] for x in inventory)),'findings':len(findings),'bytes':sum(x['size'] for x in inventory)}))
