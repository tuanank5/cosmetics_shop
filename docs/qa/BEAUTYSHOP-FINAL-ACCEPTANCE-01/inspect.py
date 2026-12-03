"""Read-only Git/DB/security inventory. Never emit credential values."""
import json
import os
import pathlib
import re
import subprocess

root = pathlib.Path(subprocess.check_output(['git', 'rev-parse', '--show-toplevel'], text=True).strip())
qa = root / 'docs/qa/BEAUTYSHOP-FINAL-ACCEPTANCE-01'
def git(*args):
    return subprocess.check_output(['git', *args], cwd=root, text=True, encoding='utf-8', errors='replace').strip()
def save(name, value):
    (qa / name).write_text(json.dumps(value, ensure_ascii=False, indent=2), encoding='utf-8')
save('git-current.json' if (qa/'git-input.json').exists() else 'git-input.json', { 'head': git('rev-parse', 'HEAD'), 'main': git('rev-parse', 'origin/main'), 'branch': git('branch', '--show-current'),
    'commits': git('log', '--format=%H %s', 'origin/main..HEAD').splitlines(), 'status': git('status', '--short').splitlines(),
    'migration_diff': git('diff', '--name-status', 'origin/main...HEAD', '--', 'src/main/resources/db').splitlines(),
    'v34_history': git('log', '--all', '--full-history', '--format=%H %s', '--', 'src/main/resources/db/migration/V34*').splitlines(),
    'v34_objects': [x for x in git('rev-list', '--all', '--objects').splitlines() if re.search(r'/V34[^/]*\.sql$', x)]})

url = os.environ.get('DB_URL', '')
match = re.fullmatch(r'jdbc:mariadb://(127\.0\.0\.1|localhost):(\d+)/[a-zA-Z0-9_]+', url)
inventory = {'mode': 'SELECT ONLY; no app context, migration, grants or writes', 'schemas': [], 'errors': []}
if match:
    env = os.environ.copy()
    env['MYSQL_PWD'] = os.environ.get('DB_PASSWORD', '')
    def sql(query):
        result = subprocess.run(['C:/Program Files/MariaDB 12.2/bin/mariadb.exe', '--no-defaults', '--skip-ssl', '--protocol=tcp',
            '--host=127.0.0.1', '--port='+match[2], '--user='+os.environ.get('DB_USER', 'beautyshop'), '-N', '-B', '-e', query], env=env, capture_output=True, text=True, encoding='utf-8', errors='replace')
        if result.returncode:
            raise RuntimeError('SELECT failed; SQL error number '+str(re.findall(r'ERROR (\d+)', result.stderr)))
        return [line.split('\t') for line in result.stdout.splitlines()]
    tables = sql("SELECT TABLE_SCHEMA,TABLE_NAME FROM information_schema.TABLES WHERE TABLE_NAME IN ('flyway_schema_history','kien_thuc_san_pham','dong_bo_tri_thuc','chi_muc_tu_van','chi_muc_tu_van_json') ORDER BY TABLE_SCHEMA,TABLE_NAME")
    names = sorted({r[0] for r in tables if re.match(r'^(beautyshop|cosmetics_shop|qa_|fi03_|time02_|core01_)', r[0])})
    for schema in names:
        if not re.fullmatch('[A-Za-z0-9_]+', schema):
            continue
        item = {'schema': schema, 'server': '127.0.0.1:'+match[2]}
        try:
            if [schema, 'flyway_schema_history'] in tables:
                item['history'] = sql(f'SELECT version,description,script,checksum,success FROM `{schema}`.flyway_schema_history ORDER BY installed_rank')
            if [schema, 'kien_thuc_san_pham'] in tables:
                item['knowledge_counts'] = sql(f'SELECT trang_thai,COUNT(*) FROM `{schema}`.kien_thuc_san_pham GROUP BY trang_thai')
            if [schema, 'dong_bo_tri_thuc'] in tables:
                item['job_counts'] = sql(f'SELECT trang_thai,COUNT(*) FROM `{schema}`.dong_bo_tri_thuc GROUP BY trang_thai')
            if [schema, 'chi_muc_tu_van'] in tables:
                item['vectors'] = sql(f'SELECT COUNT(*) FROM `{schema}`.chi_muc_tu_van')
            if [schema, 'chi_muc_tu_van_json'] in tables:
                item['json_vectors'] = sql(f'SELECT COUNT(*) FROM `{schema}`.chi_muc_tu_van_json')
        except Exception as exc:
            item['error'] = str(exc)
        inventory['schemas'].append(item)
else:
    inventory['errors'].append('Local DB_URL is unavailable or not an eligible loopback URL')
save('database-readonly.json', inventory)

patterns = {
    'mariadb_native_auth_hash': re.compile(rb'\*[A-Fa-f0-9]{40}\b'),
    'bcrypt_hash': re.compile(rb'\$2[aby]\$[0-9]{2}\$[./A-Za-z0-9]{53}'),
    'provider_key': re.compile(rb'(?:sk-(?:proj-)?[A-Za-z0-9_-]{32,}|gh[pousr]_[A-Za-z0-9]{30,})'),
    'private_key': re.compile(rb'-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----'),
}
secret = os.environ.get('DB_PASSWORD', '').encode()
findings = []
def scan(data, location, scope):
    for kind, pattern in patterns.items():
        count = len(pattern.findall(data))
        if count:
            findings.append({'scope': scope, 'location': location, 'kind': kind, 'count': count})
    if len(secret) >= 8 and secret in data:
        findings.append({'scope': scope, 'location': location, 'kind': 'current_database_password_exact_match', 'count': data.count(secret)})
files = git('ls-files').splitlines()
for file in files:
    path = root / file
    if path.is_file() and path.stat().st_size < 15_000_000:
        scan(path.read_bytes(), file, 'tracked_working_tree')
blobs = {}
for line in git('rev-list', '--objects', 'origin/main..HEAD').splitlines():
    oid, _, name = line.partition(' ')
    if name:
        blobs[oid] = name
for oid, name in blobs.items():
    if git('cat-file', '-t', oid) == 'blob':
        scan(subprocess.check_output(['git', 'cat-file', 'blob', oid]), name+'@'+oid[:12], 'new_commit_blob')
for parent in (qa, root / 'docs/qa/BEAUTYSHOP-MASTER-UPGRADE'):
    for path in parent.rglob('*'):
        if path.is_file() and 'runtime' not in path.relative_to(parent).parts and path.stat().st_size < 15_000_000:
            data = path.read_bytes()
            if data.startswith((b'\xff\xfe', b'\xfe\xff')):
                data = data.decode('utf-16', errors='replace').encode()
            scan(data, path.relative_to(root).as_posix(), 'qa_artifact_local')
save('security-scan.json', {'values_redacted': True, 'tracked_files_scanned': len(files), 'new_commit_objects_scanned': len(blobs), 'findings': findings,
    'limitations': 'Pattern and exact environment-secret scan; no access to retained historical tool transcript, no credentials queried from mysql.user.'})
print(json.dumps({'schemas_read': len(inventory['schemas']), 'security_findings': len(findings)}))
