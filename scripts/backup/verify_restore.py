"""Offline: inspect and unpack a decrypted archive into a new QA staging directory."""
import argparse
import json
import re
import zipfile
from pathlib import Path, PurePosixPath
from archive import PROJECT, digest

def unpack(archive, target):
    target.mkdir(parents=False,exist_ok=False)
    with zipfile.ZipFile(archive) as z:
        manifest=json.loads(z.read("manifest.json"))
        entries=manifest["entries"]
        if sorted(z.namelist())!=sorted([*entries,"manifest.json"]):
            raise ValueError("manifest inventory mismatch")
        if not {"database.sql","mongo.archive"}<=entries.keys(): raise ValueError("missing database")
        for name,expected in entries.items():
            parts=PurePosixPath(name).parts
            if not parts or any(p in {".",".."} or p.endswith(("."," ")) or ":" in p or "\\" in p or Path(p).is_reserved() for p in parts):
                raise ValueError("unsafe archive name")
            dest=target.joinpath(*parts)
            if not dest.resolve().is_relative_to(target.resolve()): raise ValueError("outside staging")
            dest.parent.mkdir(parents=True,exist_ok=True)
            with z.open(name) as source,dest.open("xb") as out:
                if digest(source,out)!=expected: raise ValueError("component checksum mismatch")
        (target/"manifest.json").write_text(json.dumps(manifest,ensure_ascii=False),encoding="utf-8")
    return manifest

if __name__=="__main__":
    cli=argparse.ArgumentParser()
    cli.add_argument("archive",type=Path)
    cli.add_argument("new_staging",type=Path)
    args=cli.parse_args()
    if args.new_staging.resolve().is_relative_to(PROJECT): cli.error("Use protected staging outside the project")
    unpack(args.archive,args.new_staging)
