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
        MODULES.add(new me.earth.earthhack.impl.modules.misc.poplyana.Poplyana());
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
        MODULES.add(new me.earth.earthhack.impl.modules.movement.fakefly.FakeFly());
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
