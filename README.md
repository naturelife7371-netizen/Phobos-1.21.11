# Earthhack Fabric

[![Discord](https://img.shields.io/badge/Discord-Join-5865F2?logo=discord)](https://discord.gg/vjd6tgqfED)

Fabric 1.21.11 utility client port of the original 1.12.2 project.

## Discord

Join the Discord server for announcements, support, bug reports and suggestions:

**https://discord.gg/vjd6tgqfED**

## Requirements

- Minecraft `1.21.11`
- Fabric Loader `>=0.20.1`
- Fabric API `0.141.6+1.21.11`
- Java `21` or newer

## Install

1. Install Fabric Loader for Minecraft 1.21.11.
2. Put Fabric API into `mods/`.
3. Copy the built `earthhack-fabric-1.0.0.jar` into `mods/`.
4. Launch the client. Configuration is written under `config/`.

## GUI and binds

- The legacy ClickGUI opens with **Right Shift** when the `ClickGui` module has no bind configured.
- If `ClickGui` has a bind, that bind is used instead; Right Shift is only a fallback and will not double-toggle.
- Module binds are handled from the same input loop; configure them in the GUI.

## Build from source

Gradle must be run with JDK 25 because Fabric Loom 1.19.4 requires it. The compiled target remains Java 21.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-25.0.4.101-hotspot'
.\gradlew.bat build --no-daemon --console=plain
```

The jar is produced under `build/libs/`.

## Status

The faithful 1.12.2 → 1.21.11 port is in progress. See `PORT_*.md` reports and `EVENT_BRIDGE_PLAN.md` for implementation notes. Bypass or extra features are deferred until the faithful port builds and runs.
