# Earthhack Fabric

A Fabric port of **3arthh4ck 1.8.5** for **Minecraft 1.21.11 / Java 21**.

The original module code, settings, GUI and behavior are preserved. Only the
Forge/MCP parts were adapted to Yarn/Fabric APIs. Forge-only bootstrap and
coremod sources are kept untouched under `src/forgeonly/java` for reference.

## Requirements

- Minecraft **1.21.11**
- Fabric Loader **0.20.1+**
- Fabric API **0.141.6+1.21.11**
- Java **21+** at runtime

## Install

1. Install Fabric Loader for Minecraft 1.21.11 and place Fabric API in `mods/`.
2. Copy the remapped jar from `build/libs/` into `mods/`.
3. Launch the game with the Fabric profile.

## Build

Building uses Gradle with a JDK installation; the compiled target is Java 21.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-25.0.4.101-hotspot'
.\gradlew.bat build
```

The output jar is written to `build/libs/`. `remapJar` is the authoritative
artifact.

## Usage

- Default command prefix: `+` (change it with `+prefix`).
- Open the GUI with the `ClickGui` bind; if it has no bind, **Right Shift** is
  used as a fallback.
- Configs and generated files are stored in the `earthhack/` folder in the
  game directory.

A list of modules and features is in [SHOWCASE.md](SHOWCASE.md).

## Discord

https://discord.gg/vjd6tgqfED

## Credits

Original client by **3arthqu4ke**. Ported to Fabric 1.21.11 by
naturelife7371-netizen.
