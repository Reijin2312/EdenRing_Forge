"""Connect a modded client to a dedicated local NeoForge test server."""
from pathlib import Path
import hashlib
import shutil
import socket
import subprocess
import time

ROOT = Path(__file__).resolve().parent
NETWORK = ROOT / "build/network"
SERVER = NETWORK / "server"
CLIENT = NETWORK / "client"
REQUIRED = ['Jade-mc26.1-NeoForge-26.1.12.jar', 'jei-26.1.2-neoforge-29.54.0.123.jar', 'mezz_config-26.1.2-neoforge-0.7.6-standalone.jar']
NEOFORGE = '26.1.2.109'


def launch(task, port):
    args = [str(ROOT / "gradlew.bat"), task, "--offline", "-x", "createMinecraftArtifacts",
            "-x", "jar", "-PedenJarTest", "-PedenTest", f"-PedenNetwork={port}",
            f"-Pneoforge_version={NEOFORGE}", "--max-workers=2"]
    with (NETWORK / f"{task}.log").open("wb") as stream:
        return subprocess.Popen(args, cwd=ROOT, stdout=stream, stderr=subprocess.STDOUT,
                                creationflags=subprocess.CREATE_NO_WINDOW)


def log(task):
    return (NETWORK / f"{task}.log").read_text(errors="replace")


def main():
    eula = SERVER / "eula.txt"
    if not eula.exists() or "eula=true" not in eula.read_text().splitlines():
        raise SystemExit(f"Review the Minecraft EULA and record acceptance in {eula} first")
    jar = ROOT / "build/libs/eden-ring-26.1.0.jar"
    digest = hashlib.sha256(jar.read_bytes()).digest()
    mods = CLIENT / "mods"
    mods.mkdir(parents=True, exist_ok=True)
    unexpected = {p.name for p in mods.glob("*.jar")} - set(REQUIRED)
    if unexpected:
        raise SystemExit(f"Unexpected client mods in {mods}: {unexpected}")
    for name in REQUIRED:
        shutil.copy2(ROOT / "build/eden-compat" / name, mods)
    for name in ("arrived", "stop"):
        (NETWORK / name).unlink(missing_ok=True)
    with socket.socket() as sock:
        sock.bind(("127.0.0.1", 0))
        port = sock.getsockname()[1]
    (SERVER / "server.properties").write_text(
        f"server-ip=127.0.0.1\nserver-port={port}\nonline-mode=false\nwhite-list=false\n"
        f"pause-when-empty-seconds=-1\nenforce-secure-profile=false\nlevel-seed=1\n"
        f"level-name=eden-{time.time_ns()}\nview-distance=4\nsimulation-distance=4\nmax-tick-time=120000\n")
    (CLIENT / "options.txt").write_text(
        "onboardAccessibility:false\nrenderDistance:5\nsimulationDistance:5\nmaxFps:45\n")
    server = launch("runServer", port)
    try:
        for _ in range(240):
            if server.poll() is not None:
                raise RuntimeError("Server launch failed")
            if "Done (" in log("runServer"):
                break
            time.sleep(1)
        else:
            raise TimeoutError("Server startup")
        client = launch("runClient", port)
        if client.wait(300) or "Eden multiplayer client passed" not in log("runClient"):
            raise RuntimeError("Client failed to complete the round trip")
        if "Eden dedicated round trip passed" not in log("runServer") or jar.name not in log("runServer"):
            raise RuntimeError("Missing server confirmation")
    finally:
        (NETWORK / "stop").touch()
        if server.wait(90):
            raise RuntimeError("Server shutdown failed")
    if digest != hashlib.sha256(jar.read_bytes()).digest():
        raise RuntimeError("JAR changed during test")
    for marker in ["Registering Jade integration for EdenRing", "Starting JEI took"]:
        if marker not in log("runClient"):
            raise RuntimeError(f"Missing integration marker {marker}")
    if "Failed to load vanilla recipes" in log("runClient"):
        print("WARNING: JEI could not load vanilla recipes")
    print("Network round trip passed", digest.hex())


if __name__ == "__main__":
    main()
