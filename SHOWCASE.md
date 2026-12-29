# Showcase (Phobos 1.21.11 / Grim Branch)

Overview of the modules and systems included in this Fabric 1.21.11 port, plus the Grim-rotation fixes applied in this branch.

## Grim Rotation / C2S (This Branch)

- **GCD Fix (Mouse Sensitivity Grid)**
  - Central helper: `RotationUtil.getGCD()` and `RotationUtil.fixRotation(...)`
  - Applies to rotation deltas so packets match valid mouse movement steps.
- **Central Motion Rotation Patch (C2S)**
  - `MixinEntityPlayerSP` normalizes modified `MotionUpdateEvent` yaw/pitch before movement packet send.
  - This makes module rotations consistent for Grim without rewriting every module.
- **Smoother Integration**
  - `RotationSmoother` returns GCD-fixed rotations.
- **AutoCrystal Rotation Path**
  - AutoCrystal place/break/bypass rotations are GCD-fixed.

### Modules Covered by Central Rotation Fix

All modules that rotate via `MotionUpdateEvent` are covered, including:

- AutoCrystal
- KillAura / Aura-style combat modules
- Surround / AutoTrap / SelfTrap / AntiTrap / AntiSurround
- Scaffold / Block placement helpers
- SpeedMine / Nuker
- BowKill / BowSpam / Snowballer / PistonAura
- Aimbot and other rotation-based modules

## Combat

- **AutoCrystal** (place/break rotations, timing, switching support)
- **KillAura**
- **Offhand**
- **Surround / SelfTrap / AutoTrap / AntiTrap / AntiSurround**
- **HoleFiller**
- **Criticals**
- **BowKill / BowSpam**
- **PistonAura**
- **WebAura**
- **BedBomb / AnvilAura / Snowballer / LegSwitch / Auto32k**

## Movement

- **Speed / Strafe**
- **Step / ReverseStep**
- **NoSlowDown**
- **Velocity**
- **ElytraFlight / Flight / PacketFly / BoatFly**
- **Jesus / LongJump / HighJump / SafeWalk / NoFall / Phase / TickShift**

## Player

- **SpeedMine / AutoMine**
- **Scaffold / FastPlace**
- **Freecam / Blink / FakePlayer / Spectate**
- **XCarry / Sorter / InventorySync / Cleaner / AutoEat / FastEat**

## Render

- **ESP / Nametags / Tracers**
- **HoleESP / VoidESP / Search**
- **Chams / CrystalChams / PopChams / HandChams**
- **Fullbright / NoRender / ViewModel / Trajectories / LogoutSpots**

## Client / Misc

- **ClickGui / HUD / Colors / Font / Notifications**
- **Config / Presets / Settings**
- **PingBypass / PbGui / PbSync / PbTeleport**
- **Chat / Spammer / AntiSpam / AutoReconnect / AutoRespawn / RPC / Logger**

## Commands

40+ commands including:

`+help`, `+module`, `+toggle`, `+bind`, `+config`, `+preset`, `+friend`, `+enemy`,
`+prefix`, `+macro`, `+history`, `+say`, `+peek`, `+packet`, `+hclip`, `+vclip`,
`+connect`, `+disconnect`, `+folder`, `+reloadresource`.

## Build Output

- Gradle task: `.\gradlew.bat build`
- Main jar: `build/libs/earthhack-fabric-1.0.0.jar`
