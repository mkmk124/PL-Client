"""Compile the original Windows Forms launcher with the installed .NET Framework toolchain."""
import hashlib
import os
from pathlib import Path
import subprocess

def main():
    if os.name != "nt":
        raise SystemExit("The launcher build requires Windows and .NET Framework 4.x.")
    launcher = Path(__file__).resolve().parent
    framework = Path(os.environ["WINDIR"]) / "Microsoft.NET"
    compiler = next((p for p in (framework / "Framework64/v4.0.30319/csc.exe",
                                 framework / "Framework/v4.0.30319/csc.exe") if p.is_file()), None)
    if compiler is None:
        raise SystemExit("Install the .NET Framework 4.x compiler.")
    target = launcher.parent / "build/PL Client.exe"
    target.parent.mkdir(exist_ok=True)
    references = ["System", "System.Core", "System.Drawing", "System.Windows.Forms",
                  "System.Net.Http", "System.Web.Extensions", "System.Security"]
    subprocess.run([str(compiler), "/nologo", "/target:winexe", "/optimize+", "/out:" + str(target),
                    *["/r:" + lib + ".dll" for lib in references],
                    str(launcher / "Launcher.cs"), str(launcher / "Authentication.cs")], check=True)
    print(f"Built {target}")
    print("SHA-256", hashlib.sha256(target.read_bytes()).hexdigest())

if __name__ == "__main__":
    main()
