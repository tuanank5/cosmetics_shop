"""Seal or verify the two history BSON exports inside an operator-fenced mongodump."""
import argparse
from datetime import datetime, timezone
import hashlib
import json
from pathlib import Path
import re


def digest(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def inventory(root, database):
    if not re.fullmatch(r"[A-Za-z0-9_-]+", database):
        raise ValueError("Invalid database name")
    files = {}
    indexes = {}
    for col in ("cuoc_tu_van", "luot_tu_van"):
        meta = root / database / (col + ".metadata.json")
        indexes[col] = json.loads(meta.read_text(encoding="utf-8"))["indexes"]
        for path in (meta, root / database / (col + ".bson")):
            files[path.relative_to(root).as_posix()] = digest(path)
    return files, indexes


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("action", choices=("seal", "verify"))
    parser.add_argument("dump", type=Path)
    parser.add_argument("database")
    parser.add_argument("--snapshot-utc")
    args = parser.parse_args()
    files, indexes = inventory(args.dump, args.database)
    path = args.dump / "history-manifest.json"
    if args.action == "seal":
        moment = datetime.fromisoformat(args.snapshot_utc.replace("Z", "+00:00"))
        if moment.tzinfo is None or moment > datetime.now(timezone.utc):
            raise ValueError("Invalid snapshot UTC time")
        data = {"schema": 1, "database": args.database, "snapshotUtc": args.snapshot_utc,
                "files": files, "indexes": indexes}
        with path.open("x", encoding="utf-8", newline="\n") as stream:
            json.dump(data, stream, indent=2)
            stream.write("\n")
    else:
        record = json.loads(path.read_text(encoding="utf-8"))
        if (record["schema"], record["database"], record["files"], record["indexes"]) != (1, args.database, files, indexes):
            raise ValueError("Backup does not match its sealed history manifest")
    print("AI-HISTORY manifest " + args.action + " OK")


if __name__ == "__main__":
    main()
