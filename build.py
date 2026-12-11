"""Build the client mod against one locally installed, already launched Prism instance."""
import argparse
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import zipfile

ROOT = Path(__file__).resolve().parent

def prism_classpath(prism, game):
    client = game / ".fabric/remappedJars/minecraft-1.21.1-0.20.1/client-intermediary.jar"
    if not client.is_file():
        raise SystemExit("Launch this Minecraft 1.21.1 / Fabric Loader 0.20.1 instance once before compiling.")
    jars = [client]
    for uid, version in (("net.minecraft", "1.21.1"), ("net.fabricmc.fabric-loader", "0.20.1"), ("org.lwjgl3", "3.3.3")):
        manifest = prism / "meta" / uid / (version + ".json")
        for library in json.loads(manifest.read_text(encoding="utf-8"))["libraries"]:
            coordinate = library["name"].split(":")
            if len(coordinate) != 3:
                continue
            group, artifact, release = coordinate
            path = prism / "libraries" / group.replace(".", "/") / artifact / release / (artifact + "-" + release + ".jar")
            if path.is_file():
                jars.append(path)
    for pattern in ("sodium-fabric-0.8.15+mc1.21.1.jar", "DistantHorizons-3.4.1-1.21.1-fabric-neoforge.jar", "modmenu-11.0.5.jar"):
        path = game / "mods" / pattern
        if not path.is_file():
            raise SystemExit("Missing mod compiler dependency: " + str(path))
        jars.append(path)
    processed = game / ".fabric/processedMods"
    jars.extend(sorted(processed.glob("fabric-*.jar")))
    jars.extend(sorted(processed.glob("mixinextras-*.jar")))
    return os.pathsep.join(map(str, jars))

def quote_arg(value):
    return '"' + str(value).replace("\\", "\\\\").replace('"', '\\"') + '"'

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--prism-root", type=Path)
    parser.add_argument("--game-dir", type=Path)
    parser.add_argument("--java-home", type=Path)
    parser.add_argument("--classpath-file", type=Path, help="Alternative: text file containing an intermediary development classpath")
    args = parser.parse_args()
    if args.classpath_file:
        classpath = args.classpath_file.read_text(encoding="utf-8-sig").strip()
    elif args.prism_root and args.game_dir:
        classpath = prism_classpath(args.prism_root.resolve(), args.game_dir.resolve())
    else:
        parser.error("Provide --prism-root and --game-dir, or --classpath-file.")
    java_home = args.java_home or os.environ.get("JAVA_HOME")
    javac = str(Path(java_home) / "bin" / ("javac.exe" if os.name == "nt" else "javac")) if java_home else "javac"
    resources = ROOT / "mod/resources"
    metadata = json.loads((resources / "fabric.mod.json").read_text(encoding="utf-8"))
    dist = ROOT / "build"
    dist.mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory(dir=dist) as temp:
        staging = Path(temp)
        classes = staging / "classes"
        classes.mkdir()
        sources = sorted((ROOT / "mod/src").rglob("*.java"))
        arguments = ["--release", "21", "-encoding", "UTF-8", "-proc:none", "-cp", classpath, "-d", classes, *sources]
        argfile = staging / "javac.args"
        argfile.write_text("\n".join(map(quote_arg, arguments)), encoding="utf-8")
        subprocess.run([javac, "@" + str(argfile)], check=True)
        archive = staging / ("pi-terrainrestore-" + metadata["version"] + ".jar")
        with zipfile.ZipFile(archive, "w", zipfile.ZIP_DEFLATED) as jar:
            for folder in (resources, classes):
                for file in sorted(folder.rglob("*")):
                    if file.is_file():
                        jar.write(file, file.relative_to(folder).as_posix())
            jar.write(ROOT / "LICENSE", "META-INF/LICENSE")
        with zipfile.ZipFile(archive) as jar:
            if jar.testzip() is not None:
                raise RuntimeError("JAR integrity check failed")
        target = dist / archive.name
        os.replace(archive, target)
        print(f"Built {target} from {len(sources)} Java sources.")

if __name__ == "__main__":
    main()
