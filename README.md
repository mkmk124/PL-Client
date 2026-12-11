# PL-Client
Free, open-source Minecraft client by Frankly Frank.

PL Client 0.83.1 targets Minecraft Java 1.21.1 on Fabric. The mod adds an animated title screen, world transitions, terrain caching, optional Discord profile integration and a scripted in-game phone. The Windows Forms launcher has a separate build.

## Build the mod

Install a Java 21 JDK, Python 3.9 or later and Prism Launcher. Create a Minecraft 1.21.1 instance with Fabric Loader 0.20.1. Install Fabric API 0.116.19+1.21.1, Sodium 0.8.15, Distant Horizons 3.4.1 and Mod Menu 11.0.5 for that game version. Launch the instance once so Fabric produces the intermediary Minecraft JAR and processed mod libraries.

From the repository root, run the following command using your Prism data directory and that instance's game directory. Set `JAVA_HOME` to your JDK or pass `--java-home`.

```text
python build.py --prism-root "<Prism data directory>" --game-dir "<instance game directory>"
```

The output is `build/pi-terrainrestore-0.83.1.jar`. Install one copy of this JAR in the instance's `mods` directory. The source uses Fabric intermediary class names. For an existing intermediary development environment, `--classpath-file` accepts a file containing an OS-separated compilation classpath. Kirri's UI and Essential integrations are optional.

## Build the Windows launcher

On Windows with Python and the .NET Framework 4.x compiler installed, run the launcher build command.

```text
python launcher/build_launcher.py
```

This produces an unsigned `build/PL Client.exe`. Running the launcher also requires a separately provisioned game installation, local installation manifest and the launcher's own approved Microsoft application ID. Minecraft entitlement verification is part of the launch flow. The source archive contains neither a ready-to-play installation nor Microsoft credentials.

## Media and integrations

The source distribution uses the PL mark for the developer portrait and a Minecraft note-block sound for phone notifications. The local development edition has optional third-party recordings, artwork and cameos. Their files and the proprietary Discord Social SDK runtime are outside this distribution. The FNAF office slider appears only in builds containing the office artwork. Native Discord presence requires the matching official SDK runtime. Minecraft, its libraries and third-party mods are obtained through their respective distributors.

## Code signing policy

Frankly Frank (`mkmk124`) maintains the launcher and reviews Windows releases. The signing scope is the PL Client launcher built from this repository. Developer previews are explicitly marked unsigned. A signed release must identify its source commit and be approved by the maintainer. A signing provider has yet to approve the project.

The launcher contacts Microsoft, Xbox, and Minecraft services when you start Microsoft sign-in or verify ownership. It keeps the resulting account tokens in memory during the session. The Minecraft mod has a separate, optional Discord integration.

On Windows, inspect the downloaded launcher with `Get-AuthenticodeSignature -LiteralPath 'PL Client.exe'`. A signed release must report `Valid` and name the expected publisher. The release page lists a SHA-256 hash so you can also check your download.

## License

The project's original source code is available under the [MIT license](LICENSE). The bundled Lato font is distributed under its [SIL Open Font License](mod/resources/assets/pi_terrainrestore/font/phone_lato_OFL.txt). Minecraft and Discord are trademarks of their respective owners. PL Client is an independent project.
