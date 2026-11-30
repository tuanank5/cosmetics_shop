"""Only generated QA stores. Called by the MariaDB/MongoDB restore rehearsal."""
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import uuid

project=Path(__file__).resolve().parents[3]
sys.path.insert(0,str(project/"scripts/backup"))
from archive import attestation, create, digest, sql_inventory
from verify_restore import unpack

work=Path(sys.argv[1]).resolve()
mongo_uri,mongo_db,restore_uri,restore_db=sys.argv[2:]
assert work.parent==project/"target" and work.name.startswith("backup-fixture-")
assert os.environ["DB_URL"].startswith("jdbc:mariadb://127.0.0.1:") and os.environ["DB_URL"].endswith("/account_app")
assert mongo_db.startswith("ah_") and restore_db.startswith("ah_") and mongo_uri!=restore_uri
port=os.environ["DB_URL"].split(":")[-1].split("/")[0]
run=lambda args,**kw:subprocess.run(args,check=True,timeout=100,stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL,**kw)
sql=work/"client.cnf"
mongo=work/"mongo.yml"
key=work/"key.pem"
cert=work/"cert.pem"
roots=work/"qa-products"
roots.mkdir()
for name in ("main","front","side","detail"):
    shutil.copyfile(next((work/"payload/uploads").glob("*.png")),roots/(name+".png"))
try:
    sql.write_text("[client]\nhost=127.0.0.1\nprotocol=tcp\nskip-ssl\nport="+port+"\nuser=root\npassword="+os.environ["DB_PASSWORD"]+"\n")
    mongo.write_text("uri: "+json.dumps(mongo_uri))
    run(["openssl","req","-new","-x509","-newkey","rsa:2048","-nodes","-subj","/CN=QA","-days","1","-keyout",key,"-out",cert])
    mariabin=Path("C:/Program Files/MariaDB 12.2/bin")
    config=dict(mariadb=str(mariabin/"mariadb.exe"),dump=str(mariabin/"mariadb-dump.exe"),
        sql_options=str(sql),schema="account_app",mongo_options=str(mongo),mongo_db=mongo_db,
        mongodump=shutil.which("mongodump"),openssl=shutil.which("openssl"),certificate=str(cert),
        products=str(roots),uploads=str(work/"payload/uploads"),quota_bytes=512*1024**2,reserve_bytes=1024**2)
    with cert.open("rb") as f: config["certificate_sha256"]=digest(f)["sha256"]
    job=str(uuid.uuid4())
    result=create(config,work,job)
    assert result["status"]=="PARTIAL"
    try: create(dict(config,quota_bytes=1),work,str(uuid.uuid4()))
    except OSError: pass
    else: raise AssertionError("quota")
    from unittest.mock import patch
    real_open=Path.open
    def deny_write(path,mode,*args,**kwargs):
        if mode=="xb": raise PermissionError("fixture read-only destination")
        return real_open(path,mode,*args,**kwargs)
    for mode in ("no_space","no_write"):
        mocked=patch("archive.shutil.disk_usage",return_value=shutil._ntuple_diskusage(1024,1024,0)) if mode=="no_space" else patch("pathlib.Path.open",deny_write)
        with mocked:
            try: create(config,work,str(uuid.uuid4()))
            except OSError: pass
            else: raise AssertionError(mode)
    pack=work/(job+".cms")
    with pack.open("rb") as f: assert digest(f)["sha256"]==result["sha256"]
    plain=work/"qa.zip"
    run(["openssl","cms","-decrypt","-binary","-inform","DER","-in",pack,"-recip",cert,"-inkey",key,"-out",plain])
    import zipfile
    for name in ("../escape","missing","wrong-hash"):
        invalid=work/(name.replace("../","")+".zip")
        with zipfile.ZipFile(invalid,"w") as out:
            good=__import__("hashlib").sha256(b"x").hexdigest()
            test_entries={"database.sql":{"bytes":1,"sha256":"0"*64 if name=="wrong-hash" else good},"mongo.archive":{"bytes":1,"sha256":good}}
            out.writestr("database.sql",b"x")
            if name!="missing": out.writestr("mongo.archive",b"x")
            if name=="../escape":
                test_entries[name]=test_entries["database.sql"]
                out.writestr(name,b"x")
            out.writestr("manifest.json",json.dumps({"entries":test_entries}))
        try: unpack(invalid,work/(invalid.stem+"-staging"))
        except ValueError: pass
        else: raise AssertionError("invalid archive accepted")
    dest=work/"verified-archive"
    manifest=unpack(plain,dest)
    schema="encrypted_qa_"+uuid.uuid4().hex
    client=[str(mariabin/"mariadb.exe"),"--defaults-file="+str(sql)]
    run(client+["-e","CREATE DATABASE "+schema+" CHARACTER SET utf8mb4"])
    with (dest/"database.sql").open("rb") as f: run(client+[schema],stdin=f)
    restored=sql_inventory(dict(config,schema=schema))
    for group,rows in manifest["sql_inventory"].items():
        assert rows==restored[group], (group, set(rows).symmetric_difference(restored[group]))
    run(["mongorestore","--uri",restore_uri.replace("/"+restore_db+"?","/?"),"--nsFrom",mongo_db+".*","--nsTo","encrypted_qa.*",
         "--stopOnError","--archive="+str(dest/"mongo.archive")])
    query="""SELECT CONCAT(d.trang_thai,'/',l.trang_thai,'/',h.trang_thai,'/',g.trang_thai,'/',v.so_luong_trong_kho)
        FROM don_hang d JOIN chi_tiet_don_hang c USING(ma_don_hang) JOIN bien_the_san_pham v USING(ma_bien_the)
        JOIN nguoi_dung n ON n.ma_nguoi_dung=d.ma_nguoi_dung JOIN lan_thanh_toan l USING(ma_don_hang)
        JOIN so_hoan_tien h USING(ma_lan_thanh_toan) JOIN tam_giu_phieu_giam_gia g ON g.ma_don_hang=d.ma_don_hang
        WHERE c.sku_khi_dat='BACKUP-QA'"""
    value=subprocess.check_output(client+[schema,"-N","-B","-e",query]).decode().strip()
    assert value=="DELIVERED/PAID/PENDING/CONSUMED/10"
    assert attestation(config,work,job,result["sha256"])=="PARTIAL"
    config.update(receipt_signer=str(cert),receipt_signer_sha256=config["certificate_sha256"])
    proof=work/"qa-proof.json"
    for restored,state in ((False,"READY"),(True,"VERIFIED")):
        proof.write_text(json.dumps(dict(job=job,sha256=result["sha256"],reconciled=True,restored=restored,evidence_sha256=result["sha256"])))
        run(["openssl","cms","-sign","-binary","-nodetach","-outform","DER","-signer",cert,"-inkey",key,
             "-in",proof,"-out",work/(job+".receipt")])
        assert attestation(config,work,job,result["sha256"])==state
    for name in ("main","front","side","detail"):
        assert (dest/"products"/(name+".png")).read_bytes()==(roots/(name+".png")).read_bytes()
    print("Encrypted archive and isolated restore PASS")
finally:
    for file in (sql,mongo,key): file.unlink(missing_ok=True)
