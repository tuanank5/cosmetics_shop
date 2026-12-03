import csv
import io
import json
from pathlib import Path
from urllib.parse import urlparse

root=Path(__file__).resolve().parents[3]
paths=['docs/qa/DATA-AI-02/data-ai-01-review.csv','docs/qa/DATA-AI-02/product-knowledge-template.csv','docs/data/product-research.csv']
result=[]
for name in paths:
    data=(root/name).read_bytes()
    text=data.decode('utf-8-sig',errors='strict')
    reader=csv.DictReader(io.StringIO(text,newline=''),strict=True)
    rows=list(reader)
    key='sku' if 'sku' in reader.fieldnames else 'variant_sku'
    result.append(dict(path=name,utf8=True,bom=data.startswith(b'\xef\xbb\xbf'),rows=len(rows),
        headers=reader.fieldnames,duplicate_skus=len(rows)-len({r[key] for r in rows}),
        invalid_https_rows=[i+2 for i,r in enumerate(rows) if urlparse(r.get('source_url','')).scheme!='https'],
        malformed_rows=[i+2 for i,r in enumerate(rows) if None in r or any(v is None for v in r.values())],
        approval='NOT_APPROVED; verified column is never mapped to approval',
        source_content='NOT_REVERIFIED_LIVE; import creates DRAFT only'))
(Path(__file__).resolve().parent/'csv-inspection.json').write_text(json.dumps(result,ensure_ascii=False,indent=2),encoding='utf-8')
print(json.dumps([{k:v for k,v in r.items() if k not in ['headers']} for r in result],ensure_ascii=False))
