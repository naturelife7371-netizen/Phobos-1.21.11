# Phobos / Earthhack Fabric (1.21.11) - Grim Branch

Fabric port of **3arthh4ck/Phobos** for **Minecraft 1.21.11** (Java 21, Yarn).
This branch focuses on making combat/rotation modules work reliably on **Grim** with a GCD-fixed C2S rotation flow.

## What's New (Grim Branch)

- **GCD Rotation Fix** (`RotationUtil.getGCD()` / `fixRotation()`)
  - Rotations are aligned to the mouse-sensitivity GCD grid (`sensitivity * 0.6 + 0.2 -> ^3 * 8.0 * 0.15`).
  - Prevents invalid rotation deltas that Grim flags.
- **Central C2S Rotation Application** (`MixinEntityPlayerSP`)
  - Modified `MotionUpdateEvent` rotations are GCD-corrected right before movement packets are sent.
  - Covers all modules that rotate through `MotionUpdateEvent` (AutoCrystal, KillAura, Surround, Scaffold, SpeedMine, BowKill, PistonAura, AntiTrap, Nuker, LegSwitch, Snowballer, AutoTrap, etc.).
- **RotationSmoother GCD Output**
  - Smoothed rotations are snapped to GCD (used by AutoCrystal/KillAura and other smooth-rotation paths).
- **AutoCrystal Rotation Path**
  - Place/break/bypass rotations are sent through the fixed GCD rotation path.

## Requirements

- Minecraft **1.21.11**
- Fabric Loader **0.20.1+**
- Fabric API **0.141.6+1.21.11**
- Java **21+** (JDK 21+ for building)

## Build

```powershell
cd Phobos-1.21.11
.\gradlew.bat build
```

Output jar:
- `build/libs/earthhack-fabric-1.0.0.jar`

(If Windows Defender locks remapped sources jar during build, `remapSourcesJar` is already disabled in this project; `remapJar` artifact is the one to use.)

## Install

1. Install Fabric Loader for Minecraft 1.21.11.
2. Put Fabric API in your `mods` folder.
3. Put the built jar (`earthhack-fabric-1.0.0.jar`) in your `mods` folder.
4. Launch with the Fabric profile.

## Usage

- Default command prefix: `+` (change with `+prefix`).
- Open GUI with the `ClickGui` bind (fallback: **Right Shift**).
- Configs are stored in the `phobos/` folder in your game directory.

## Modules (Overview)

- **Combat:** AutoCrystal, KillAura, Surround, AutoTrap, SelfTrap, Offhand, Criticals, BowKill/BowSpam, PistonAura, WebAura, HoleFiller, BedBomb, AnvilAura, etc.
- **Movement:** Speed, Step, ReverseStep, NoSlowDown, Velocity, ElytraFlight, Flight, PacketFly, LongJump, etc.
- **Player:** SpeedMine, Scaffold, FastPlace, Freecam, FakePlayer, Replenish, XCarry, etc.
- **Render/Client/Misc:** ESP, Nametags, HUD, ClickGui, PingBypass modules, and more.

See [SHOWCASE.md](SHOWCASE.md) for the full list.

## Notes

- This is a port/compatibility project. Behavior depends on server, config, ping, and module settings.
- Grim branch changes are focused on rotation packet correctness (GCD + C2S motion packet flow).
**WIP**
## Credits

- Original 3arthh4ck/Phobos base by **3arthqu4ke** and contributors.
- 1.21.11 Fabric port / Grim rotation fixes: **naturelife7371-netizen** (this repo).
