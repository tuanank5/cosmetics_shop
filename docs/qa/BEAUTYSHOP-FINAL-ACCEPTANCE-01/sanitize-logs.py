"""Scrub local diagnostics without re-importing stale Surefire reports."""
import os
import pathlib
import re
qa=pathlib.Path(__file__).resolve().parent
secret=os.environ.get('DB_PASSWORD','')
files=0
for path in qa.glob('*.log'):
    data=path.read_bytes()
    content=data.decode('utf-16' if data.startswith((b'\xff\xfe',b'\xfe\xff')) else 'utf-8-sig',errors='replace')
    clean=[line for line in content.splitlines() if not re.search(r'(?i)password|mat_khau_bam|authorization|_csrf|set-cookie|cookie:|identified by|authentication_string',line) and not (len(secret)>=8 and secret in line)]
    path.write_text('\n'.join(clean)+'\n',encoding='utf-8');files+=1
print('Scrubbed local diagnostic files:',files)
