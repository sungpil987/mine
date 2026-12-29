"""Disposable Forge server smoke, including an actual custom dimension chunk load via local RCON."""
import os, pathlib, signal, subprocess, time, socket, struct, secrets
run=pathlib.Path("run")
run.mkdir(exist_ok=True)
(run/"eula.txt").write_text("eula=true\n",encoding="utf-8")
password=secrets.token_hex(24)
(run/"server.properties").write_text(
    "level-name=mine_rpg_smoke_world\nlevel-type=minecraft:flat\n"
    'generator-settings={"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},{"block":"minecraft:grass_block","height":1}],"biome":"minecraft:plains"}\n'
    "online-mode=false\nserver-ip=127.0.0.1\nview-distance=3\nsimulation-distance=3\nspawn-protection=0\nserver-port=25569\nenable-rcon=true\nrcon.port=25579\nrcon.password="+password+"\n",encoding="utf-8")
log=pathlib.Path("server-smoke.log")
def receive(sock,n):
    data=b""
    while len(data)<n:
        part=sock.recv(n-len(data))
        if not part: raise RuntimeError("RCON disconnected")
        data+=part
    return data
def packet(sock,ident,kind,body):
    payload=struct.pack("<ii",ident,kind)+body.encode()+b"\0\0"
    sock.sendall(struct.pack("<i",len(payload))+payload)
    size=struct.unpack("<i",receive(sock,4))[0]
    if not 10<=size<=65536: raise RuntimeError("RCON invalid packet size")
    reply=receive(sock,size)
    reply_id,reply_type=struct.unpack("<ii",reply[:8])
    if reply_id!=ident: raise RuntimeError("RCON request rejected")
    return reply[8:-2].decode(errors="replace")
def command(sock,body): return packet(sock,2,2,body)
def verify_dimension(dimension):
    with socket.create_connection(("127.0.0.1",25579),timeout=15) as sock:
        packet(sock,1,3,password)
        answer=command(sock,f"execute in mine_rpg:{dimension} run forceload add 0 0")
        print(dimension+" force-load:",answer,flush=True)
        if "Marked chunk" not in answer and "already marked" not in answer: return False
        end=time.monotonic()+120
        while time.monotonic()<end:
            answer=command(sock,f"execute in mine_rpg:{dimension} if loaded 0 64 0 run time query gametime")
            if "The time is" in answer:
                print(dimension+" loaded chunk verified:",answer,flush=True)
                return True
            time.sleep(2)
        return False
ready=False
with log.open("wb") as out:
    p=subprocess.Popen(["./gradlew","--no-daemon","runServer"],stdout=out,stderr=subprocess.STDOUT,start_new_session=True)
    try:
        end=time.monotonic()+420
        while time.monotonic()<end and p.poll() is None:
            contents=log.read_text(encoding="utf-8",errors="replace")
            if 'Done (' in contents and 'For help, type "help"' in contents:
                ready=all(verify_dimension(d) for d in ('spirit_forest','forgotten_kingdom','crystal_abyss','immortal_firelands'))
                break
            time.sleep(2)
    finally:
        if p.poll() is None:
            os.killpg(p.pid,signal.SIGTERM)
            try: p.wait(timeout=15)
            except subprocess.TimeoutExpired:
                os.killpg(p.pid,signal.SIGKILL)
                p.wait()
contents=log.read_text(encoding="utf-8",errors="replace")
print(contents[-16000:])
if any(marker in contents for marker in ("Parsing error loading recipe mine_rpg:","Failed to parse mine_rpg:","Feature placement failed")):
    raise SystemExit("Mine RPG data or worldgen error")
if not ready: raise SystemExit("Forge server or actual custom dimension chunk load failed")
print("Forge development server and four custom dimension chunk loads verified")
