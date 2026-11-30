"""Dump to an encrypted stream. Only the server operator supplies the configuration."""
import argparse
import threading
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import uuid
from urllib.parse import urlsplit
import zipfile
from datetime import datetime, timezone
from pathlib import Path

PROJECT = Path(__file__).resolve().parents[2]
BLOCK = 1024 * 1024

def digest(source, target=None):
    sha = hashlib.sha256()
    length = 0
    while chunk := source.read(BLOCK):
        sha.update(chunk)
        length += len(chunk)
        if target is not None:
            target.write(chunk)
    return {"bytes": length, "sha256": sha.hexdigest()}

def files(roots):
    found = {}
    for prefix, directory in roots.items():
        root = Path(directory).resolve(strict=True)
        for path in root.rglob("*"):
            if path.is_symlink() or path.is_junction() or not path.resolve().is_relative_to(root):
                raise ValueError("linked file")
            if path.is_file():
                stat = path.stat()
                found[prefix + "/" + path.relative_to(root).as_posix()] = (path, stat.st_size, stat.st_mtime_ns)
    return found

def metadata(config):
    sql = [config["mariadb"], "--defaults-file="+config["sql_options"],*config.get("sql_endpoint",[]), "--batch", "--skip-column-names",
           "--database="+config["schema"], "-e",
           "SELECT DATABASE(),(SELECT version FROM flyway_schema_history WHERE success ORDER BY installed_rank DESC LIMIT 1)"]
    db, version = subprocess.check_output(sql, stderr=subprocess.DEVNULL, timeout=20).decode().strip().split("\t")
    if db != config["schema"] or not version.isdecimal():
        raise ValueError("source mismatch")
    return version

def sql_inventory(config):
    base = [config["mariadb"], "--defaults-file="+config["sql_options"],*config.get("sql_endpoint",[]), "--batch", "--skip-column-names",
            "--database="+config["schema"], "-e"]
    def query(sql):
        return subprocess.check_output(base+[sql], stderr=subprocess.DEVNULL, timeout=90).decode("utf-8").splitlines()
    tables = query("SELECT table_name FROM information_schema.tables WHERE table_schema=DATABASE() AND table_type='BASE TABLE' ORDER BY table_name")
    if not tables or any(not re.fullmatch(r"[A-Za-z0-9_]+",t) for t in tables): raise ValueError("schema inventory")
    counts = query(" UNION ALL ".join("SELECT '"+t+"',COUNT(*) FROM `"+t+"`" for t in tables))
    indices = query("SELECT table_name,index_name,non_unique,seq_in_index,column_name FROM information_schema.statistics WHERE table_schema=DATABASE() ORDER BY table_name,index_name,seq_in_index")
    triggers = query("SELECT trigger_name,event_object_table,action_timing,event_manipulation,SHA2(REPLACE(action_statement,CHAR(13),''),256) FROM information_schema.triggers WHERE trigger_schema=DATABASE() ORDER BY trigger_name")
    sequences = query("SELECT table_name FROM information_schema.tables WHERE table_schema=DATABASE() AND table_type='SEQUENCE' ORDER BY table_name")
    if any(not re.fullmatch(r"[A-Za-z0-9_]+",t) for t in sequences): raise ValueError("sequence inventory")
    positions = query(" UNION ALL ".join("SELECT '"+t+"',next_not_cached_value FROM `"+t+"`" for t in sequences)) if sequences else []
    return dict(counts=counts,indices=indices,triggers=triggers,sequences=positions)

def dump(zipout, name, args):
    with subprocess.Popen(args, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL) as child:
        try:
            with zipout.open(name, "w", force_zip64=True) as entry:
                result = digest(child.stdout, entry)
        finally:
            child.stdout.close()
            if child.poll() is None and sys.exc_info()[0]:
                child.kill()
        if child.wait() or not result["bytes"]:
            raise ValueError("incomplete source")
        return result

class StreamingZipSink:
    # Some Windows pipe handles claim to seek. ZIP must emit data descriptors.
    def __init__(self, pipe):
        self.write = pipe.write
        self.flush = pipe.flush

def create(config, folder, job):
    destination = folder / (job+".cms")
    with Path(config["certificate"]).open("rb") as cert:
        fingerprint = digest(cert)["sha256"]
    if destination.exists() or fingerprint != config["certificate_sha256"]:
        raise ValueError("archive configuration")
    minimum = int(config["reserve_bytes"])
    quota = int(config["quota_bytes"])
    used = sum(p.stat().st_size for p in folder.iterdir() if p.is_file())
    if shutil.disk_usage(folder).free <= minimum or used >= quota:
        raise OSError("storage limit")
    version = metadata(config)
    sql_state = sql_inventory(config)
    stamp = datetime.now(timezone.utc).isoformat()
    roots = {key:config[key] for key in ("uploads","products")}
    inventory = files(roots)
    partial = folder / (job+".partial")
    with partial.open("xb") as output:
        try:
            args = [config["openssl"],"cms","-encrypt","-binary","-stream","-outform","DER",
                    "-aes-256-gcm",config["certificate"]]
            with subprocess.Popen(args, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL) as encrypt:
                failures = []
                def save_encrypted():
                    total = used
                    try:
                        while chunk := encrypt.stdout.read(BLOCK):
                            total += len(chunk)
                            if total > quota or shutil.disk_usage(folder).free-len(chunk)<minimum:
                                raise OSError("storage limit")
                            output.write(chunk)
                    except OSError as exc:
                        failures.append(exc)
                        encrypt.kill()
                writer=threading.Thread(target=save_encrypted)
                writer.start()
                try:
                    with zipfile.ZipFile(StreamingZipSink(encrypt.stdin),"w",zipfile.ZIP_DEFLATED,allowZip64=True) as archive:
                        entries = {}
                        entries["database.sql"] = dump(archive,"database.sql",[config["dump"],
                            "--defaults-file="+config["sql_options"],*config.get("sql_endpoint",[]),"--single-transaction","--quick",
                            "--routines","--events","--triggers","--hex-blob",config["schema"]])
                        entries["mongo.archive"] = dump(archive,"mongo.archive",[config["mongodump"],
                            "--config="+config["mongo_options"],"--db="+config["mongo_db"],"--archive"])
                        if config.get("ledger_db"):
                            entries["mongo-ledger.archive"] = dump(archive,"mongo-ledger.archive",[config["mongodump"],
                                "--config="+config["ledger_options"],"--db="+config["ledger_db"],"--archive"])
                        for name,(path,size,_) in inventory.items():
                            with path.open("rb") as source, archive.open(name,"w",force_zip64=True) as entry:
                                entries[name] = digest(source,entry)
                            if size != entries[name]["bytes"]:
                                raise ValueError("storage or input changed")
                        if files(roots)!=inventory or metadata(config)!=version:
                            raise ValueError("source changed")
                        manifest = dict(schema=config["schema"],mongo=config["mongo_db"],flyway=version,
                                        utc=stamp,entries=entries,ledger=config.get("ledger_db"),sql_inventory=sql_state,consistency="PER_SOURCE")
                        archive.writestr("manifest.json",json.dumps(manifest,ensure_ascii=False).encode())
                    encrypt.stdin.close()
                    if encrypt.wait(): raise ValueError("encryption")
                finally:
                    if encrypt.poll() is None: encrypt.kill()
                    writer.join()
                    if failures: raise failures[0]
            output.flush()
            os.fsync(output.fileno())
            if output.tell()+used>quota or shutil.disk_usage(folder).free<minimum: raise OSError("storage limit")
        except BaseException:
            output.close()
            partial.unlink(missing_ok=True)
            raise
    partial.rename(destination)
    with destination.open("rb") as source: result=digest(source)
    result.update(flyway=version,sources="MariaDB, MongoDB, uploads, products",status="PARTIAL")
    return result

def attestation(config,folder,job,sha):
    receipt=folder/(job+".receipt")
    if not receipt.exists(): return "PARTIAL"
    signer=Path(config["receipt_signer"])
    with signer.open("rb") as cert:
        if digest(cert)["sha256"]!=config["receipt_signer_sha256"]: raise ValueError("signer")
    if receipt.stat().st_size>32768: raise ValueError("receipt length")
    raw=subprocess.check_output([config["openssl"],"cms","-verify","-inform","DER","-binary","-nointern","-noverify",
        "-certfile",str(signer),"-in",str(receipt)],stderr=subprocess.DEVNULL,timeout=15)
    data=json.loads(raw)
    if data["job"]!=job or data["sha256"]!=sha or data["reconciled"] is not True:
        raise ValueError("receipt mismatch")
    if data.get("restored") is True and re.fullmatch("[0-9a-f]{64}",data["evidence_sha256"]):
        return "VERIFIED"
    return "READY"

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("action",choices=["create","verify"])
    parser.add_argument("job",type=uuid.UUID)
    args=parser.parse_args()
    config_file=Path(os.environ["BEAUTYSHOP_BACKUP_CONFIG"]).resolve(strict=True)
    if config_file.is_relative_to(PROJECT): raise ValueError("configuration location")
    config=json.loads(config_file.read_text(encoding="utf-8-sig"))
    folder=Path(config["output"]).resolve(strict=True)
    if folder.is_relative_to(PROJECT) or not folder.is_dir(): raise ValueError("storage location")
    roots=[Path(config[name]).resolve(strict=True) for name in ("uploads","products")]
    protected=[folder,config_file]+[Path(config[k]).resolve(strict=True) for k in ("sql_options","mongo_options")]
    if any(path.is_relative_to(root) for root in roots for path in protected):
        raise ValueError("archive or configuration within published sources")
    job=str(args.job)
    if args.action=="create":
        if config["schema"]!=os.environ["BACKUP_EXPECT_SCHEMA"] or config["mongo_db"]!=os.environ["BACKUP_EXPECT_MONGO"]:
            raise ValueError("unexpected source")
        if Path(config["products"]).resolve()!=Path(os.environ["BACKUP_EXPECT_PRODUCTS"]).resolve():
            raise ValueError("product directory mismatch")
        if Path(config["uploads"]).resolve() not in Path(os.environ["BACKUP_EXPECT_SKU"]).resolve().parents:
            raise ValueError("upload directory mismatch")
        if Path(config["uploads"]).resolve()!=Path(os.environ["BACKUP_EXPECT_SKU"]).resolve().parent:
            raise ValueError("upload root mismatch")
        uri=urlsplit(json.loads(Path(config["mongo_options"]).read_text(encoding="utf-8-sig"))["uri"])
        hosts=uri.netloc.rsplit("@",1)[-1]
        if hosts!=os.environ["BACKUP_EXPECT_MONGO_HOSTS"] or uri.path.strip("/")!=config["mongo_db"]:
            raise ValueError("mongo endpoint mismatch")
        if os.environ.get("BACKUP_EXPECT_LEDGER"):
            ledger=urlsplit(json.loads(Path(config["ledger_options"]).read_text(encoding="utf-8-sig"))["uri"])
            if config["ledger_db"]!=os.environ["BACKUP_EXPECT_LEDGER"] or ledger.path.strip("/")!=config["ledger_db"] or ledger.netloc.rsplit("@",1)[-1]!=hosts:
                raise ValueError("ledger endpoint mismatch")
        config["sql_endpoint"]=["--protocol=tcp","--host="+os.environ["BACKUP_EXPECT_SQL_HOST"],"--port="+os.environ["BACKUP_EXPECT_SQL_PORT"]]
        result=create(config,folder,job)
    else:
        with (folder/(job+".cms")).open("rb") as stream: result=digest(stream)
        result["status"]=attestation(config,folder,job,result["sha256"])
    print(json.dumps(result))
if __name__=="__main__":
    try: main()
    except Exception:
        sys.exit("Backup operation failed")
