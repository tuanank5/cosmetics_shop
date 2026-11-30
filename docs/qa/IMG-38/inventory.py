from pathlib import Path
import json,hashlib,struct
p=Path('assets-raw/products/manifest.json')
entries=json.loads(p.read_text('utf-8-sig'))
seen=set()
rows=[]
for e in entries:
    views={}
    for view in ('front','side','detail'):
        path=p.parent/e['sku']/(view+'.png')
        b=path.read_bytes()
        w,h=struct.unpack('>II',b[16:24])
        assert b[:8]==b'\x89PNG\r\n\x1a\n' and w==h
        digest=hashlib.sha256(b).hexdigest()
        assert digest not in seen
        seen.add(digest)
        views[view]={'image':path.as_posix(),'sha256':digest,'width':w,'height':h}
    e['views']=views
    rows.append({'sku':e['sku'],'views':views})
p.write_text(json.dumps(entries,ensure_ascii=False,indent=4,separators=(',', ':  '))+'\n','utf-8-sig')
Path('docs/qa/IMG-38/inventory.json').write_text(json.dumps(rows,indent=2)+'\n','utf8')
