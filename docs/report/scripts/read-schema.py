"""Capture only structure metadata from the already configured local demo database."""
import csv
import json
import os
from pathlib import Path
import subprocess
from urllib.parse import urlparse

root = Path(__file__).resolve().parents[3]
url = urlparse(os.environ["DB_URL"].removeprefix("jdbc:"))
schema = url.path.removeprefix("/")
if url.hostname not in {"localhost", "127.0.0.1"} or schema != "beautyshop_demo":
    raise SystemExit("Only the local beautyshop_demo schema is accepted.")
client = Path(os.environ["ProgramFiles"]) / "MariaDB 12.2/bin/mariadb.exe"
env = dict(os.environ, MYSQL_PWD=os.environ["DB_PASSWORD"])
queries = {
    "server": "SELECT VERSION() AS version, DATABASE() AS db",
    "migrations": "SELECT version, description, success FROM flyway_schema_history WHERE version IS NOT NULL ORDER BY installed_rank",
    "columns": """SELECT table_name, column_name, column_type, is_nullable, column_default, extra
        FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name<>'flyway_schema_history'
        ORDER BY table_name,ordinal_position""",
    "indexes": """SELECT table_name,index_name,non_unique,seq_in_index,column_name
        FROM information_schema.statistics WHERE table_schema=DATABASE() AND table_name<>'flyway_schema_history'
        ORDER BY table_name,index_name,seq_in_index""",
    "foreign_keys": """SELECT table_name,constraint_name,column_name,referenced_table_name,referenced_column_name
        FROM information_schema.key_column_usage WHERE table_schema=DATABASE() AND referenced_table_name IS NOT NULL
        ORDER BY table_name,constraint_name,ordinal_position""",
    "checks": """SELECT table_name,constraint_name,check_clause FROM information_schema.check_constraints
        WHERE constraint_schema=DATABASE() ORDER BY table_name,constraint_name""",
}
results = {}
for key, query in queries.items():
    proc = subprocess.run(
        [str(client), "--no-defaults", "--skip-ssl", "--batch", "--protocol=TCP",
         f"--host={url.hostname}", f"--port={url.port or 3306}", f"--user={env['DB_USER']}", f"--database={schema}"],
        input=query + ";\n", text=True, encoding="utf-8", env=env, capture_output=True, check=True,
    )
    results[key] = list(csv.DictReader(proc.stdout.splitlines(), delimiter="\t"))
output = root / "docs/qa/REPORT-01/schema-metadata.json"
output.write_text(json.dumps(results, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print("Schema tables:", len({item["table_name"] for item in results["columns"]}))
