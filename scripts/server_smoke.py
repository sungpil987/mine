"""CI-only disposable Forge development-server startup test."""
import os, pathlib, signal, subprocess, time
run = pathlib.Path("run")
run.mkdir(exist_ok=True)
(run / "eula.txt").write_text("eula=true\n", encoding="utf-8")
(run / "server.properties").write_text("level-name=mine_rpg_smoke_world\nlevel-type=minecraft:flat\nonline-mode=false\nview-distance=3\nsimulation-distance=3\nspawn-protection=0\nserver-port=25569\n",encoding="utf-8")
log = pathlib.Path("server-smoke.log")
with log.open("wb") as out:
    p = subprocess.Popen(["./gradlew","--no-daemon","runServer"],stdin=subprocess.PIPE,stdout=out,stderr=subprocess.STDOUT,start_new_session=True)
    ready=False
    try:
        end=time.monotonic()+420
        while time.monotonic()<end and p.poll() is None:
            contents=log.read_text(encoding="utf-8",errors="replace")
            if 'Done (' in contents and 'For help, type "help"' in contents:
                p.stdin.write(b"execute in mine_rpg:spirit_forest run forceload add 0 0\n")
                p.stdin.flush()
                dimension_end=time.monotonic()+90
                while time.monotonic()<dimension_end and p.poll() is None:
                    updated=log.read_text(encoding="utf-8",errors="replace")
                    if "Marked chunk [0, 0]" in updated and "spirit_forest" in updated:
                        ready=True
                        break
                    time.sleep(2)
                break
            time.sleep(2)
    finally:
        if p.poll() is None:
            os.killpg(p.pid,signal.SIGTERM)
            try: p.wait(timeout=15)
            except subprocess.TimeoutExpired:
                os.killpg(p.pid,signal.SIGKILL)
                p.wait()
print(log.read_text(encoding="utf-8",errors="replace")[-16000:])
if not ready: raise SystemExit("Forge server did not reach ready state or custom dimension command failed")
print("Forge development server reached ready state and accepted Spirit Forest forceload")
