# INTEGRATION_PLAN.md - archive to target module integration

Workspace root: `C:\Users\husey\OneDrive\Desktop\Yeni klasör`
ARCHIVE (read-only source of truth): `C:\Users\husey\OneDrive\Desktop\Yeni klasör\3arthh4ck-1.8.5\src\main\java\me\earth\earthhack`
TARGET (editable): `C:\Users\husey\OneDrive\Desktop\Yeni klasör\src\main\java\me\earth\earthhack`
Authoritative registration order: `C:\Users\husey\OneDrive\Desktop\Yeni klasör\3arthh4ck-1.8.5\src\main\java\me\earth\earthhack\impl\managers\client\ModuleManager.java`, `init()` lines 187-362.

Facts verified 2026-11-27 (read-only research; no Java file edited, no Gradle run):

- TARGET `modules\**` has exactly **115** flat shells, all `final class X extends Module` with empty descriptions. `Bootstrap.java` has **115** `MODULES.add(...)` calls and imports `me.earth.earthhack.modules.*`.
- TARGET `impl\modules\**` has **1020** Java files, ARCHIVE `impl\modules\**` has **1021**; relative path sets are identical (no missing/extra file). **680** target module files are still byte-identical to the archive, **340** have been modified by porting agents.
- "Replace shell by real class" therefore means: keep the agent-ported file under `impl\modules\...`, delete the flat shell, point Bootstrap at the impl FQCN. Never copy archive files over already-ported target files.
- ARCHIVE `ModuleManager` registers **166** modules. **113** have flat shells; **53** registered classes have no shell but exist in the target `impl\modules` tree. The shells `ConfigHelperModule` and `WindowModule` correspond to archive classes that `ModuleManager` never registers.

---

## 1. Complete shell to real archive class map (all 115)

Notation: `P` = `me.earth.earthhack.impl.modules.`; e.g. `P.client.accountspoof.AccountSpoof` is the FQCN `me.earth.earthhack.impl.modules.client.accountspoof.AccountSpoof`.
Shell paths are relative to `C:\Users\husey\OneDrive\Desktop\Yeni klasör\src\main\java\me\earth\earthhack\modules\`; the same relative path exists under TARGET and ARCHIVE `impl\modules\...`.

| Flat shell (TARGET `modules/`) | Real archive class (keep) | Archive category block |
|---|---|---|
| AccountSpoof.java | P.client.accountspoof.AccountSpoof | Client |
| AntiCheat.java | P.client.anticheat.AntiCheat | Client |
| ClickGui.java | P.client.clickgui.ClickGui | Client |
| Colors.java | P.client.colors.Colors | Client |
| Commands.java | P.client.commands.Commands | Client |
| ConfigHelperModule.java | P.client.configs.ConfigHelperModule | Helper, NOT registered |
| FontMod.java | P.client.customfont.FontMod | Client |
| Debug.java | P.client.debug.Debug | Client |
| HUD.java | P.client.hud.HUD | Client |
| Management.java | P.client.management.Management | Client |
| NoSpoof.java | P.client.nospoof.NoSpoof | Client |
| Notifications.java | P.client.notifications.Notifications | Client |
| PbTeleport.java | P.client.pbteleport.PbTeleport | Client |
| PingBypassModule.java | P.client.pingbypass.PingBypassModule | Client (registered LAST) |
| Compatibility.java | P.client.rotationbypass.Compatibility | Client |
| Safety.java | P.client.safety.Safety | Client |
| ServerModule.java | P.client.server.ServerModule | Client |
| SettingsModule.java | P.client.settings.SettingsModule | Client |
| WindowModule.java | P.client.window.WindowModule | Present in archive, NOT registered |
| AutoArmor.java | P.combat.autoarmor.AutoArmor | Combat |
| AutoCrystal.java | P.combat.autocrystal.AutoCrystal | Combat |
| Auto32k.java | P.combat.autothirtytwok.Auto32k | Combat |
| BedBomb.java | P.combat.bedbomb.BedBomb | Combat |
| CrystalBomber.java | P.combat.bomber.CrystalBomber | Combat |
| BowSpam.java | P.combat.bowspam.BowSpam | Combat |
| Criticals.java | P.combat.criticals.Criticals | Combat |
| Offhand.java | P.combat.offhand.Offhand | Combat |
| Snowballer.java | P.combat.snowballer.Snowballer | Combat |
| Announcer.java | P.misc.announcer.Announcer | Misc |
| AntiAim.java | P.misc.antiaim.AntiAim | Misc |
| AntiPackets.java | P.misc.antipackets.AntiPackets | Misc |
| AntiPotion.java | P.misc.antipotion.AntiPotion | Misc |
| AntiVanish.java | P.misc.antivanish.AntiVanish | Misc |
| AutoEat.java | P.misc.autoeat.AutoEat | Misc |
| AutoFish.java | P.misc.autofish.AutoFish | Misc |
| AutoLog.java | P.misc.autolog.AutoLog | Misc |
| AutoReconnect.java | P.misc.autoreconnect.AutoReconnect | Misc |
| AutoRespawn.java | P.misc.autorespawn.AutoRespawn | Misc |
| BuildHeight.java | P.misc.buildheight.BuildHeight | Misc |
| Chat.java | P.misc.chat.Chat | Misc |
| ExtraTab.java | P.misc.extratab.ExtraTab | Misc |
| MCF.java | P.misc.mcf.MCF | Misc |
| MobOwner.java | P.misc.mobowner.MobOwner | Misc |
| NoAFK.java | P.misc.noafk.NoAFK | Misc |
| NoHandShake.java | P.misc.nohandshake.NoHandShake | Misc |
| NoInterp.java | P.misc.nointerp.NoInterp | Misc |
| NoSoundLag.java | P.misc.nosoundlag.NoSoundLag | Misc |
| Nuker.java | P.misc.nuker.Nuker | Misc |
| Packets.java | P.misc.packets.Packets | Misc |
| PingSpoof.java | P.misc.pingspoof.PingSpoof | Misc |
| Portals.java | P.misc.portals.Portals | Misc |
| RPC.java | P.misc.rpc.RPC | Misc |
| SettingSpoof.java | P.misc.settingspoof.SettingSpoof | Misc |
| SkinBlink.java | P.misc.skinblink.SkinBlink | Misc |
| Spammer.java | P.misc.spammer.Spammer | Misc |
| ToolTips.java | P.misc.tooltips.ToolTips | Misc |
| TpsSync.java | P.misc.tpssync.TpsSync | Misc |
| TrueDurability.java | P.misc.truedurability.TrueDurability | Misc |
| Anchor.java | P.movement.anchor.Anchor | Movement |
| NoMove.java | P.movement.antimove.NoMove | Movement |
| AutoSprint.java | P.movement.autosprint.AutoSprint | Movement |
| Avoid.java | P.movement.avoid.Avoid | Movement |
| BoatFly.java | P.movement.boatfly.BoatFly | Movement |
| ElytraFlight.java | P.movement.elytraflight.ElytraFlight | Movement |
| EntityControl.java | P.movement.entitycontrol.EntityControl | Movement |
| EntitySpeed.java | P.movement.entityspeed.EntitySpeed | Movement |
| FastSwim.java | P.movement.fastswim.FastSwim | Movement |
| Flight.java | P.movement.flight.Flight | Movement |
| IceSpeed.java | P.movement.icespeed.IceSpeed | Movement |
| Jesus.java | P.movement.jesus.Jesus | Movement |
| NoFall.java | P.movement.nofall.NoFall | Movement |
| NoSlowDown.java | P.movement.noslowdown.NoSlowDown | Movement |
| PacketFly.java | P.movement.packetfly.PacketFly | Movement |
| ReverseStep.java | P.movement.reversestep.ReverseStep | Movement |
| SafeWalk.java | P.movement.safewalk.SafeWalk | Movement |
| Speed.java | P.movement.speed.Speed | Movement |
| Stairs.java | P.movement.stairs.Stairs | Movement |
| TickShift.java | P.movement.tickshift.TickShift | Movement |
| Velocity.java | P.movement.velocity.Velocity | Movement |
| AutoTool.java | P.player.autotool.AutoTool | Player |
| ExpTweaks.java | P.player.exptweaks.ExpTweaks | Player |
| FastEat.java | P.player.fasteat.FastEat | Player |
| LiquidInteract.java | P.player.liquids.LiquidInteract | Player |
| MiddleClickPearl.java | P.player.mcp.MiddleClickPearl | Player |
| MultiTask.java | P.player.multitask.MultiTask | Player |
| NCPTweaks.java | P.player.ncptweaks.NCPTweaks | Player |
| NoGlitchBlocks.java | P.player.noglitchblocks.NoGlitchBlocks | Player |
| NoHunger.java | P.player.nohunger.NoHunger | Player |
| InventorySync.java | P.player.noinventorydesync.InventorySync | Player |
| NoRotate.java | P.player.norotate.NoRotate | Player |
| RayTrace.java | P.player.raytrace.RayTrace | Player |
| Reach.java | P.player.reach.Reach | Player |
| Speedmine.java | P.player.speedmine.Speedmine | Player |
| XCarry.java | P.player.xcarry.XCarry | Player |
| Ambience.java | P.render.ambience.Ambience | Render |
| Chams.java | P.render.chams.Chams | Render |
| Crosshair.java | P.render.crosshair.Crosshair | Render |
| CrystalChams.java | P.render.crystalchams.CrystalChams | Render |
| CrystalScale.java | P.render.crystalscale.CrystalScale | Render |
| ESP.java | P.render.esp.ESP | Render |
| Fullbright.java | P.render.fullbright.Fullbright | Render |
| HandChams.java | P.render.handchams.HandChams | Render |
| HoleESP.java | P.render.holeesp.HoleESP | Render |
| ItemChams.java | P.render.itemchams.ItemChams | Render |
| Nametags.java | P.render.nametags.Nametags | Render |
| NewChunks.java | P.render.newchunks.NewChunks | Render |
| NoRender.java | P.render.norender.NoRender | Render |
| Penis.java | P.render.penis.Penis | Render |
| RainbowEnchant.java | P.render.rainbowenchant.RainbowEnchant | Render |
| Skeleton.java | P.render.skeleton.Skeleton | Render |
| Trails.java | P.render.trails.Trails | Render |
| Trajectories.java | P.render.trajectories.Trajectories | Render |
| CameraClip.java | P.render.viewclip.CameraClip | Render (package name differs) |
| ViewModel.java | P.render.viewmodel.ViewModel | Render |
| Weather.java | P.render.weather.Weather | Render |

Special mappings (shell name != directory or registration semantics):

- `ConfigHelperModule` -> helper class only. The Client GUI module registered by the archive is `P.client.configs.ConfigModule`, which `extends ClickGui` with `super("Config-Gui")` and has **no** shell.
- `WindowModule` -> archive `P.client.window.WindowModule` exists but `ModuleManager` never registers it; do not register it just because a shell exists.
- `CameraClip` -> `P.render.viewclip.CameraClip` (directory `viewclip`).
- `CrystalBomber` -> `P.combat.bomber.CrystalBomber`; `NoMove` -> `P.movement.antimove.NoMove`; `InventorySync` -> `P.player.noinventorydesync.InventorySync`; `MiddleClickPearl` -> `P.player.mcp.MiddleClickPearl`; `Compatibility` -> `P.client.rotationbypass.Compatibility`.

Registered classes with NO flat shell (present in target `impl\modules\**`, add to Bootstrap per section 3):

- Client: `AutoConfig`, `ConfigModule`, `PbGui`, `TabModule`, `Media`.
- Combat: `AntiSurround`, `AntiTrap`, `AnvilAura`, `AutoTrap`, `BowKiller`, `HoleFiller`, `KillAura`, `LegSwitch`, `PistonAura`, `Surround`, `SelfTrap`, `WebAura`.
- Misc: `Logger`, `NoInteract`, `Tracker`, `AutoCraft` (Forge-only guard), `AutoRegear`, `PacketDelay`.
- Movement: `BlockLag`, `HighJump`, `LongJump`, `Phase`, `Step`.
- Player: `AutoMine`, `Blink`, `BlockTweaks`, `Cleaner`, `FakePlayer`, `FastPlace`, `Freecam`, `Arrows`, `Replenish`, `Scaffold`, `Sorter`, `Spectate`, `Suicide`, `Timer`.
- Render: `BlockHighlight`, `BreadCrumbs`, `LagOMeter`, `LogoutSpots`, `VoidESP`, `Search`, `Sounds`, `Tracers`, `XRay`, `WayPoints`, `PopChams`.

---

## 2. Duplicate / simple-name collisions and safe resolution policy

Verified collisions in the current TARGET tree:

1. **115 shell/real pairs with identical simple names**, e.g. `modules\AccountSpoof.java` vs `impl\modules\client\accountspoof\AccountSpoof.java`, `modules\AutoCrystal.java` vs `impl\modules\combat\autocrystal\AutoCrystal.java`, `modules\PingBypassModule.java` vs `impl\modules\client\pingbypass\PingBypassModule.java`. These are different packages, so no duplicate FQN - but `import me.earth.earthhack.modules.*;` in `Bootstrap.java` (line 4 today) plus any same-named impl import produces `javac: reference to X is ambiguous`.
2. **Helper-class simple-name storms inside `impl\modules`** (verified counts): `ListenerTick` x43, `ListenerMotion` x40, `ListenerRender` x29, `ListenerMove` x17, `ListenerWorldClient` x14, `ListenerPosLook` x13, `ListenerSpawnObject` x10, `ListenerGameLoop` x10, `ListenerUpdate` x10, plus `Phase` x2 (`movement.packetfly.util.Phase` vs `movement.phase.Phase`) and `Timer` x2 (`player.timer.Timer` vs `util.math.Timer`). Legal if each file imports explicitly; a wildcard import in a host class breaks it.
3. **Two different `Category` types**: `me.earth.earthhack.api.module.Category` (enum `CLIENT, COMBAT, MOVEMENT, PLAYER, RENDER, MISC`, used by the restored GUI) and `me.earth.earthhack.api.module.util.Category` (archive pseudo-enum `Combat, Misc, Render, Movement, Player, Client`, used by 195 real module files). `Module` bridges them: `Module(String, util.Category)` is the real constructor, `Module(String, String, enum Category)` is the shell bridge, `getCategory()` returns the util type, `category()` returns the GUI enum. No file currently imports both.
4. `PingBypassModule` has near neighbours in `pingbypass\modules` (`PbModule`, `PbModuleManager`, `PbData`, `PbAC`, `SyncModule`); `pingbypass\input\Keyboard` sits beside `api\util\bind\Keyboard`. Keep them distinct.

Resolution policy:

- **Keep original class names everywhere.** Do not rename to `AutoCrystalReal`, `PingBypassModuleImpl`, etc. `Module.equals()` compares name (from constructor string) **and** class, and configs/keybinds are keyed by name; renaming breaks saved data.
- **Delete the flat shell** in `src\main\java\me\earth\earthhack\modules\` once its impl class compiles; the package should end up empty. The shell is disposable; the `impl\modules\...` FQCN is canonical.
- **Never use `import me.earth.earthhack.modules.*;`** in `Bootstrap.java`. Keep only `Module`, `ArrayList`, `List` imports; register with fully-qualified `new` expressions.
- **One class per FQN.** If two agents produce the same FQN, keep the one matching archive behavior and delete the other.
- **Qualify helper collisions at the use site** with explicit per-package imports (e.g. `me.earth.earthhack.impl.modules.combat.autocrystal.ListenerTick`); never wildcard-import `impl.modules.*`.
- **Keep both Category types**; convert only in `Module.category()`. Real modules keep `super("Name", Category.Xxx)` with `api.module.util.Category`; GUI keeps `api.module.Category`.
- **Never register both a shell and its real impl** - that yields duplicate module names, GUI rows and keybind toggles.
- During transition, if a shell must remain temporarily, reference it by FQCN too (`new me.earth.earthhack.modules.AutoCrystal()`); do not mix wildcard imports with same-named impl classes.
---

## 3. Exact final Bootstrap registration strategy

File: `C:\Users\husey\OneDrive\Desktop\Yeni klasör\src\main\java\me\earth\earthhack\fabric\Bootstrap.java`

- Replace `register()` with the list below (archive `ModuleManager.init()` order, original category blocks). Keep the `if (!MODULES.isEmpty()) return;` guard and `modules()` getter.
- **Fully-qualified `new` expressions only** - no module imports, no wildcards. This is the only robust way to coexist with flat shells during transition and `ListenerTick`-style duplicates afterwards.
- `ClickGuiScreen.refresh()` iterates `Bootstrap.modules()`, filters by `module.category()` (GUI enum), then sorts by `Module::name`; registration order does not reorder GUI rows but makes the registered set deterministic. `LegacyCategoryFrame` shows enum order `CLIENT, COMBAT, MOVEMENT, PLAYER, RENDER, MISC`.
- `ConfigHelperModule` and `WindowModule` are **not** registered. `ConfigModule` **is** registered (no shell).
- `PingBypassModule` stays last (archive line 362). Keep `PingBypassModule`, `ServerModule`, `PbGui`, `Media`, `TabModule` inert (no live proxy/socket behavior) unless explicitly ported - see `API_MIGRATION.md` section 4.
- `AutoCraft` was archive-registered only under `if (Environment.hasForge())`. Fabric has no Forge: included commented at its original position. Uncomment only for a Forge-free port; otherwise ship **165** modules.

```java
package me.earth.earthhack.fabric;

import me.earth.earthhack.api.module.Module;

import java.util.ArrayList;
import java.util.List;

/** Registers the modules from the archived 1.12.2 ModuleManager.init(). */
public final class Bootstrap {
    private static final List<Module> MODULES = new ArrayList<>();

    public static void register() {
        if (!MODULES.isEmpty()) {
            return;
        }

        // --- CLIENT (archive ModuleManager lines 187-207) ---
        MODULES.add(new me.earth.earthhack.impl.modules.client.accountspoof.AccountSpoof());
        MODULES.add(new me.earth.earthhack.impl.modules.client.anticheat.AntiCheat());
        MODULES.add(new me.earth.earthhack.impl.modules.client.autoconfig.AutoConfig());
        MODULES.add(new me.earth.earthhack.impl.modules.client.clickgui.ClickGui());
        MODULES.add(new me.earth.earthhack.impl.modules.client.colors.Colors());
        MODULES.add(new me.earth.earthhack.impl.modules.client.commands.Commands());
        MODULES.add(new me.earth.earthhack.impl.modules.client.configs.ConfigModule());
        MODULES.add(new me.earth.earthhack.impl.modules.client.debug.Debug());
        MODULES.add(new me.earth.earthhack.impl.modules.client.customfont.FontMod());
        MODULES.add(new me.earth.earthhack.impl.modules.client.hud.HUD());
        MODULES.add(new me.earth.earthhack.impl.modules.client.management.Management());
        MODULES.add(new me.earth.earthhack.impl.modules.client.nospoof.NoSpoof());
        MODULES.add(new me.earth.earthhack.impl.modules.client.notifications.Notifications());
        MODULES.add(new me.earth.earthhack.impl.modules.client.rotationbypass.Compatibility());
        MODULES.add(new me.earth.earthhack.impl.modules.client.safety.Safety());
        MODULES.add(new me.earth.earthhack.impl.modules.client.server.ServerModule());
        MODULES.add(new me.earth.earthhack.impl.modules.client.pbgui.PbGui());
        MODULES.add(new me.earth.earthhack.impl.modules.client.pbteleport.PbTeleport());
        MODULES.add(new me.earth.earthhack.impl.modules.client.settings.SettingsModule());
        MODULES.add(new me.earth.earthhack.impl.modules.client.tab.TabModule());
        MODULES.add(new me.earth.earthhack.impl.modules.client.media.Media());

        // --- COMBAT (archive lines 209-229) ---
        MODULES.add(new me.earth.earthhack.impl.modules.combat.antisurround.AntiSurround());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.antitrap.AntiTrap());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.autothirtytwok.Auto32k());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.anvilaura.AnvilAura());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.autoarmor.AutoArmor());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.autocrystal.AutoCrystal());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.autotrap.AutoTrap());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.bedbomb.BedBomb());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.bowspam.BowSpam());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.bowkill.BowKiller());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.criticals.Criticals());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.bomber.CrystalBomber());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.holefiller.HoleFiller());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.killaura.KillAura());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.legswitch.LegSwitch());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.offhand.Offhand());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.pistonaura.PistonAura());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.surround.Surround());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.snowballer.Snowballer());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.selftrap.SelfTrap());
        MODULES.add(new me.earth.earthhack.impl.modules.combat.webaura.WebAura());

        // --- MISC (archive lines 231-270) ---
        MODULES.add(new me.earth.earthhack.impl.modules.misc.announcer.Announcer());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.antiaim.AntiAim());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.antipackets.AntiPackets());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.antipotion.AntiPotion());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.antivanish.AntiVanish());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.autoeat.AutoEat());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.autofish.AutoFish());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.autolog.AutoLog());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.autoreconnect.AutoReconnect());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.autorespawn.AutoRespawn());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.buildheight.BuildHeight());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.chat.Chat());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.extratab.ExtraTab());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.logger.Logger());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.mcf.MCF());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.mobowner.MobOwner());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.noafk.NoAFK());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.nohandshake.NoHandShake());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.nointeract.NoInteract());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.nointerp.NoInterp());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.nosoundlag.NoSoundLag());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.nuker.Nuker());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.packets.Packets());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.pingspoof.PingSpoof());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.portals.Portals());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.settingspoof.SettingSpoof());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.skinblink.SkinBlink());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.spammer.Spammer());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.tooltips.ToolTips());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.tpssync.TpsSync());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.tracker.Tracker());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.truedurability.TrueDurability());
        // Original: if (Environment.hasForge()) { forceRegister(new AutoCraft()); }
        // MODULES.add(new me.earth.earthhack.impl.modules.misc.autocraft.AutoCraft());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.autoregear.AutoRegear());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.packetdelay.PacketDelay());
        MODULES.add(new me.earth.earthhack.impl.modules.misc.rpc.RPC());

        // --- MOVEMENT (archive lines 272-297) ---
        MODULES.add(new me.earth.earthhack.impl.modules.movement.anchor.Anchor());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.autosprint.AutoSprint());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.avoid.Avoid());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.blocklag.BlockLag());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.boatfly.BoatFly());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.elytraflight.ElytraFlight());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.entitycontrol.EntityControl());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.entityspeed.EntitySpeed());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.fastswim.FastSwim());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.flight.Flight());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.highjump.HighJump());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.reversestep.ReverseStep());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.icespeed.IceSpeed());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.jesus.Jesus());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.longjump.LongJump());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.nofall.NoFall());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.antimove.NoMove());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.noslowdown.NoSlowDown());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.packetfly.PacketFly());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.phase.Phase());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.safewalk.SafeWalk());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.speed.Speed());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.stairs.Stairs());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.step.Step());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.tickshift.TickShift());
        MODULES.add(new me.earth.earthhack.impl.modules.movement.velocity.Velocity());

        // --- PLAYER (archive lines 299-327) ---
        MODULES.add(new me.earth.earthhack.impl.modules.player.automine.AutoMine());
        MODULES.add(new me.earth.earthhack.impl.modules.player.autotool.AutoTool());
        MODULES.add(new me.earth.earthhack.impl.modules.player.blink.Blink());
        MODULES.add(new me.earth.earthhack.impl.modules.player.blocktweaks.BlockTweaks());
        MODULES.add(new me.earth.earthhack.impl.modules.player.cleaner.Cleaner());
        MODULES.add(new me.earth.earthhack.impl.modules.player.exptweaks.ExpTweaks());
        MODULES.add(new me.earth.earthhack.impl.modules.player.fakeplayer.FakePlayer());
        MODULES.add(new me.earth.earthhack.impl.modules.player.fastplace.FastPlace());
        MODULES.add(new me.earth.earthhack.impl.modules.player.fasteat.FastEat());
        MODULES.add(new me.earth.earthhack.impl.modules.player.freecam.Freecam());
        MODULES.add(new me.earth.earthhack.impl.modules.player.liquids.LiquidInteract());
        MODULES.add(new me.earth.earthhack.impl.modules.player.mcp.MiddleClickPearl());
        MODULES.add(new me.earth.earthhack.impl.modules.player.multitask.MultiTask());
        MODULES.add(new me.earth.earthhack.impl.modules.player.ncptweaks.NCPTweaks());
        MODULES.add(new me.earth.earthhack.impl.modules.player.noglitchblocks.NoGlitchBlocks());
        MODULES.add(new me.earth.earthhack.impl.modules.player.nohunger.NoHunger());
        MODULES.add(new me.earth.earthhack.impl.modules.player.noinventorydesync.InventorySync());
        MODULES.add(new me.earth.earthhack.impl.modules.player.norotate.NoRotate());
        MODULES.add(new me.earth.earthhack.impl.modules.player.arrows.Arrows());
        MODULES.add(new me.earth.earthhack.impl.modules.player.raytrace.RayTrace());
        MODULES.add(new me.earth.earthhack.impl.modules.player.reach.Reach());
        MODULES.add(new me.earth.earthhack.impl.modules.player.replenish.Replenish());
        MODULES.add(new me.earth.earthhack.impl.modules.player.scaffold.Scaffold());
        MODULES.add(new me.earth.earthhack.impl.modules.player.sorter.Sorter());
        MODULES.add(new me.earth.earthhack.impl.modules.player.spectate.Spectate());
        MODULES.add(new me.earth.earthhack.impl.modules.player.speedmine.Speedmine());
        MODULES.add(new me.earth.earthhack.impl.modules.player.suicide.Suicide());
        MODULES.add(new me.earth.earthhack.impl.modules.player.timer.Timer());
        MODULES.add(new me.earth.earthhack.impl.modules.player.xcarry.XCarry());

        // --- RENDER (archive lines 329-360) ---
        MODULES.add(new me.earth.earthhack.impl.modules.render.blockhighlight.BlockHighlight());
        MODULES.add(new me.earth.earthhack.impl.modules.render.breadcrumbs.BreadCrumbs());
        MODULES.add(new me.earth.earthhack.impl.modules.render.chams.Chams());
        MODULES.add(new me.earth.earthhack.impl.modules.render.esp.ESP());
        MODULES.add(new me.earth.earthhack.impl.modules.render.fullbright.Fullbright());
        MODULES.add(new me.earth.earthhack.impl.modules.render.holeesp.HoleESP());
        MODULES.add(new me.earth.earthhack.impl.modules.render.lagometer.LagOMeter());
        MODULES.add(new me.earth.earthhack.impl.modules.render.logoutspots.LogoutSpots());
        MODULES.add(new me.earth.earthhack.impl.modules.render.voidesp.VoidESP());
        MODULES.add(new me.earth.earthhack.impl.modules.render.nametags.Nametags());
        MODULES.add(new me.earth.earthhack.impl.modules.render.newchunks.NewChunks());
        MODULES.add(new me.earth.earthhack.impl.modules.render.norender.NoRender());
        MODULES.add(new me.earth.earthhack.impl.modules.render.search.Search());
        MODULES.add(new me.earth.earthhack.impl.modules.render.skeleton.Skeleton());
        MODULES.add(new me.earth.earthhack.impl.modules.render.sounds.Sounds());
        MODULES.add(new me.earth.earthhack.impl.modules.render.tracers.Tracers());
        MODULES.add(new me.earth.earthhack.impl.modules.render.viewclip.CameraClip());
        MODULES.add(new me.earth.earthhack.impl.modules.render.viewmodel.ViewModel());
        MODULES.add(new me.earth.earthhack.impl.modules.render.xray.XRay());
        MODULES.add(new me.earth.earthhack.impl.modules.render.crystalscale.CrystalScale());
        MODULES.add(new me.earth.earthhack.impl.modules.render.trails.Trails());
        MODULES.add(new me.earth.earthhack.impl.modules.render.trajectories.Trajectories());
        MODULES.add(new me.earth.earthhack.impl.modules.render.penis.Penis());
        MODULES.add(new me.earth.earthhack.impl.modules.render.waypoints.WayPoints());
        MODULES.add(new me.earth.earthhack.impl.modules.render.weather.Weather());
        MODULES.add(new me.earth.earthhack.impl.modules.render.handchams.HandChams());
        MODULES.add(new me.earth.earthhack.impl.modules.render.crystalchams.CrystalChams());
        MODULES.add(new me.earth.earthhack.impl.modules.render.rainbowenchant.RainbowEnchant());
        MODULES.add(new me.earth.earthhack.impl.modules.render.crosshair.Crosshair());
        MODULES.add(new me.earth.earthhack.impl.modules.render.popchams.PopChams());
        MODULES.add(new me.earth.earthhack.impl.modules.render.itemchams.ItemChams());
        MODULES.add(new me.earth.earthhack.impl.modules.render.ambience.Ambience());

        // --- CLIENT again, registered last by the archive (line 362) ---
        MODULES.add(new me.earth.earthhack.impl.modules.client.pingbypass.PingBypassModule());
    }

    public static List<Module> modules() {
        return MODULES;
    }
}
```

Post-write checks for this step:

- `MODULES.add(` count is **165** (166 with AutoCraft uncommented); today it is 115 and uses the shell package.
- No `me.earth.earthhack.modules` reference remains anywhere in `src\main\java` (grep for that literal).
- No duplicate `module.name()` values at runtime. `EarthHackClient` iterates all modules for keybinds; `ClickGuiScreen` builds GUI rows from the same list.

---

## 4. Checklist: keep ARCHIVE and ZIP byte-identical

Baseline captured before integration (PowerShell, read-only):

| Artifact | Value |
|---|---|
| `C:\Users\husey\OneDrive\Desktop\Yeni klasör\3arthh4ck-1.8.5.zip` | size **3,926,215** bytes; SHA256 **4052BB0CD7F177D8A68BE4076A03C61724F4950B53B10B4145E52D64CF621F39**; **2627** entries |
| Archive folder `3arthh4ck-1.8.5` | **2129** files (**2059** `.java`); tree digest (sorted relative path + per-file SHA256, UTF-8) **18969C9A2AA89F1692954B2C6AC5071EC2F040CB43AC7809714BBC4E0351A5FF** |
| Archive `impl\modules` | **1021** `.java` files |

Read-only verification commands:

```powershell
$root = 'C:\Users\husey\OneDrive\Desktop\Yeni klasör'
(Get-FileHash "$root\3arthh4ck-1.8.5.zip" -Algorithm SHA256).Hash
(Get-Item "$root\3arthh4ck-1.8.5.zip").Length
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::OpenRead("$root\3arthh4ck-1.8.5.zip")
$zip.Entries.Count
$zip.Dispose()

$src = "$root\3arthh4ck-1.8.5"
$files = Get-ChildItem $src -Recurse -File | Sort-Object FullName
$files.Count
($files | Where-Object Extension -eq '.java').Count
$sb = New-Object System.Text.StringBuilder
foreach ($f in $files) {
  [void]$sb.AppendLine($f.FullName.Substring($src.Length + 1) + '|' + (Get-FileHash $f.FullName -Algorithm SHA256).Hash)
}
$sha = [System.Security.Cryptography.SHA256]::Create()
[BitConverter]::ToString($sha.ComputeHash([System.Text.Encoding]::UTF8.GetBytes($sb.ToString()))).Replace('-','')
(Get-ChildItem "$src\src\main\java\me\earth\earthhack\impl\modules" -Recurse -File -Filter *.java).Count
```

Checklist (each must remain true):

- [ ] ZIP SHA256/size/entry count unchanged. Never re-zip, fix a typo in the zip, or "regenerate" it from the folder.
- [ ] Archive tree digest and file counts unchanged. No agent writes into `3arthh4ck-1.8.5\src\...`.
- [ ] Gradle runs only from workspace root `C:\Users\husey\OneDrive\Desktop\Yeni klasör`, never with `-p 3arthh4ck-1.8.5`; outputs are root `build\` and `.gradle\` only.
- [ ] Copy direction is one-way ARCHIVE -> TARGET. If an agent edited inside the archive, restore from the zip before final verification and re-run the digest.
- [ ] No formatter/IDE save actions or CRLF/LF normalization applied to the archive folder (line-ending changes alter SHA256).
- [ ] When a target impl file is finished, hash it and its archive counterpart; a difference is expected only in the target, the archive hash stays at baseline.
- [ ] `INTEGRATION_PLAN.md` and other docs stay at workspace root, never inside the archive directory or zip.

---

## 5. Order in which to fix Gradle build errors once all agents finish

Work in waves, recompiling after each (`./gradlew compileJava`, then `./gradlew build`); do not fix errors file-by-file as they scroll past. Later errors often disappear when an earlier wave is fixed.

**Wave 0 - source-set hygiene (first, before reading javac output).**
Delete all 115 flat shells listed in section 1, verify every target `impl\modules\...` file exists, install section 3's `Bootstrap.java`, remove `import me.earth.earthhack.modules.*;`. This removes duplicate-class / ambiguous-reference noise from `modules\X` vs `impl\modules\...\X`.

**Wave 1 - missing packages / unresolved symbols (bulk `cannot find symbol`).**
The target has no `impl\gui`, `forge`, `installer`, `tweaker`, `vanilla` packages (only api, client, fabric, impl, modules, pingbypass), yet 41 target files reference `impl.gui.*`, 259 `impl.managers.Managers`, 698 `impl.event.events.*`, 178 `impl.core.ducks.*`. Fix in dependency order:

1. `api\module\util\Category`, `Hidden`, `ModuleData`, `api\register\*`, `api\config\*`, `api\event\events\*` bridges (mostly present; verify signatures).
2. `impl\event\events\*` and `impl\event\listeners\*` (or local event replacements).
3. `impl\core\ducks` / mixin interfaces, then `impl\managers\Managers` and sub-managers.
4. `impl\gui\*` replacements using `client\gui\*` / `DrawContext` (41 files).
5. Forge/vanilla/installer/tweaker-only code: do not port executable server/proxy behavior; stub or drop references. `Environment.hasForge()` is false on Fabric - keep AutoCraft commented.

**Wave 2 - core API signature mismatches (symbol exists, wrong type/method).**

- `Category`: two types; real modules use `api.module.util.Category`, GUI uses `api.module.Category`. Restore the correct import; never rename/merge.
- `Module` constructor: real modules call `super(String, util.Category)`; the `(String, String, enum Category)` bridge was shell-only and can remain unused.
- `Module.getCategory()` returns util.Category; `Module.category()` returns GUI enum; `ClickGuiScreen` uses `category()`.
- GUI input signatures: `keyPressed(KeyInput)`, `mouseClicked(Click, boolean)`, `mouseReleased(Click)`, `mouseScrolled(double,double,double,double)`, `Screen.applyBlur(DrawContext)` no-op (see `API_MIGRATION.md` sections 2.5 and 5).
- `GameProfile.name()/id()` (authlib 7), not `getName()/getId()`.

**Wave 3 - legacy Minecraft/Forge API in ported files (largest wave).**
680 of 1020 target module files are still byte-identical to 1.12.2. Verified counts: `GlStateManager` 43 files, `ResourceLocation` 26, `AxisAlignedBB` 23, `EntityLivingBase` 19, `IBlockState` 19, `EnumFacing` 18, `Tessellator` 8, `net.minecraftforge` 6. Fix shared utilities before consumers, priority from `API_MIGRATION.md` section 4 (archive import counts):

1. `impl\util\math\rotation\RotationUtil.java` (83 users) - yaw/pitch + look packets.
2. `impl\util\minecraft\InventoryUtil.java` (81) - `PlayerInventory`, `ClickSlotC2SPacket`, `UpdateSelectedSlotC2SPacket`.
3. `impl\util\math\position\PositionUtil.java` (52) - `getX/getY/getZ`, not `posX/Y/Z`.
4. `impl\util\minecraft\entity\EntityUtil.java` (57) - `isRemoved()`/health, `getVelocity()`.
5. `impl\util\minecraft\blocks\BlockUtil.java` (38), `movement\MovementUtil.java` (34), `minecraft\DamageUtil.java` (32), `network\PacketUtil.java` (30).
6. Raytrace family (`math\RayTraceUtil`, `raytrace\Ray*`) -> `RaycastContext`, `Box.raycast`, `BlockHitResult`/`EntityHitResult`.
7. Render family (`render\RenderUtil`, `Render2DUtil`, `Interpolation`, `WorldRenderUtil`) -> `DrawContext`, `WorldRenderEvents`, `VertexConsumer`, `MatrixStack` (emit `normal(...)` per vertex, one `lineWidth(...)` per batch).
8. Remaining helpers (`Locks`, `ChatUtil`, `TextColor`, `SimpleData`, `BlockStateHelper`, `SpecialBlocks`, `HoleUtil`, `MineUtil`, `Swing`, `ArmUtil`, `PlayerUtil`, `KeyBoardUtil`).

**Wave 4 - event wiring / listener compilation.**
Replace Forge-style registration with `new EventListener<ArchiveEvent>(...)` added to `Module.listeners`; `Module.enable/disable` already subscribe/unsubscribe (no double subscribe). Engine sources need Fabric hooks: `ClientTickEvents`, `WorldRenderEvents`, `HudRenderCallback`, `AttackBlockCallback`/`UseBlockCallback`, `ClientPlayConnectionEvents`, plus mixins for inbound packets and `tickMovement()`.

**Wave 5 - resources and mixin config (runtime/apply failures, not javac).**
`src\main\resources\earthhack.mixins.json` still lists **149** 1.12.2-style mixins; **9** `vanilla.mixins.*` entries have no Java file in the target. Trim/rewrite it to the mixins actually ported for 1.21.11 (Yarn targets); verify `fabric.mod.json` entrypoint `me.earth.earthhack.fabric.EarthHackClient`; check shader/texture assets referenced by render modules.

**Wave 6 - functional verification (no compile errors left).**

- GUI opens with RIGHT_SHIFT; 6 categories show exactly the original modules (165, or 166 with AutoCraft), names sorted alphabetically as in `ClickGuiScreen.refresh()`.
- Toggling a module subscribes listeners once; disabling unsubscribes.
- No duplicate module names/bindings from leftover shells.
- PingBypass/Server/PbGui/Media/Tab stay inert unless explicitly ported.
- Re-run section 4; archive and zip digests must still match the baseline.
