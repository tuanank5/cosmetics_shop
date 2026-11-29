"""Run the storage contract with synthetic markers in a new local standalone."""
import json
import os
from pathlib import Path
import shutil
import socket
import subprocess
import time
import uuid

QA = Path(__file__).resolve().parent
ROOT = QA.parents[2]
PORT = int(os.environ.get("AI_HISTORY_FIXTURE_PORT", "28145"))
RUN = ROOT / "target" / ("history-prep-" + uuid.uuid4().hex)
DBPATH = RUN / "db"
HIDDEN = getattr(subprocess, "CREATE_NO_WINDOW", 0)


def shell(phase, env):
    proc = subprocess.run(
        [shutil.which("mongosh.exe"), "--nodb", "--norc", "--quiet", "--file", str(QA / "contract.js")],
        cwd=ROOT, env=dict(env, AHP_PHASE=phase), capture_output=True, timeout=40,
        encoding="utf-8", errors="replace", creationflags=HIDDEN)
    (RUN / (phase + ".txt")).write_text(proc.stdout + proc.stderr, encoding="utf-8")
    rows = [json.loads(line[4:]) for line in proc.stdout.splitlines() if line.startswith("AHP ")]
    if proc.returncode or len(rows) != 1:
        raise RuntimeError(f"{phase} failed. Inspect {RUN.name}/{phase}.txt locally.")
    return rows[0]


def start(env):
    # Reserve an unused loopback port before launching. The shell also checks the actual dbpath.
    with socket.socket() as probe:
        probe.bind(("127.0.0.1", PORT))
    proc = subprocess.Popen(
        [shutil.which("mongod.exe"), "--dbpath", str(DBPATH), "--bind_ip", "127.0.0.1",
         "--port", str(PORT), "--wiredTigerCacheSizeGB", "0.25", "--logappend",
         "--logpath", str(RUN / "mongod.log")],
        cwd=RUN, env=env, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, creationflags=HIDDEN)
    try:
        for _ in range(100):
            if proc.poll() is not None:
                raise RuntimeError("Standalone exited during startup")
            try:
                with socket.create_connection(("127.0.0.1", PORT), .15):
                    return proc
            except OSError:
                time.sleep(.15)
        raise RuntimeError("Standalone did not start")
    except BaseException:
        if proc.poll() is None:
            proc.terminate()
        proc.wait(timeout=10)
        raise


def stop(proc):
    if proc.poll() is None:
        proc.terminate()
    proc.wait(timeout=15)


def main():
    if not 1024 <= PORT <= 49151 or not all(shutil.which(c) for c in ["mongod.exe", "mongosh.exe"]):
        raise RuntimeError("Requires mongod.exe, mongosh.exe and a valid fixture port")
    DBPATH.mkdir(parents=True)
    env = dict(os.environ, AHP_PORT=str(PORT), AHP_PATH=str(DBPATH), AHP_DB="ahp_" + uuid.uuid4().hex,
               MONGOSH_DISABLE_TELEMETRY="1", APPDATA=str(RUN), LOCALAPPDATA=str(RUN),
               TEMP=str(RUN), TMP=str(RUN), USERPROFILE=str(RUN), HOME=str(RUN))
    results = []
    proc = start(env)
    try:
        results.append(shell("seed", env))
    finally:
        stop(proc)
    results.append(shell("offline", env))
    proc = start(env)
    try:
        results.append(shell("recover", env))
    finally:
        stop(proc)
    print(json.dumps({"source": subprocess.check_output(["git", "rev-parse", "HEAD"], cwd=ROOT, text=True).strip(),
                      "run": RUN.name, "fixtureOnly": True, "phases": results}, indent=2))


if __name__ == "__main__":
    main()
