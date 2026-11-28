package me.earth.earthhack.impl.util.minecraft;

import com.mojang.authlib.GameProfile;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.entity.IEntityLivingBase;
import me.earth.earthhack.impl.util.math.position.PositionUtil;
import me.earth.earthhack.impl.util.minecraft.blocks.BlockUtil;
import net.minecraft.block.Block;
import net.minecraft.block.AirBlock;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.Blocks;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiFunction;

// TODO: THIS IS CHINESE
public class PlayerUtil implements Globals {
    public static final Map<Integer, OtherClientPlayerEntity> FAKE_PLAYERS =
            new HashMap<>();

    public static OtherClientPlayerEntity createFakePlayerAndAddToWorld(GameProfile profile) {
        return createFakePlayerAndAddToWorld(profile, OtherClientPlayerEntity::new);
    }

    public static OtherClientPlayerEntity createFakePlayerAndAddToWorld(
            GameProfile profile,
            BiFunction<ClientWorld, GameProfile, OtherClientPlayerEntity> create) {
        OtherClientPlayerEntity fakePlayer = createFakePlayer(profile, create);
        int randomID = -1000;
        while (FAKE_PLAYERS.containsKey(randomID)
                || mc.world.getEntityById(randomID) != null) {
            randomID = ThreadLocalRandom.current().nextInt(-100000, -100);
        }

        fakePlayer.setId(randomID);
        FAKE_PLAYERS.put(randomID, fakePlayer);
        mc.world.addEntity(fakePlayer);
        return fakePlayer;
    }

    public static OtherClientPlayerEntity createFakePlayer(
            GameProfile profile,
            BiFunction<ClientWorld, GameProfile, OtherClientPlayerEntity> create)
    {
        OtherClientPlayerEntity fakePlayer = create.apply(mc.world, profile);

        // MainHand preference was removed from PlayerEntity in Yarn.
        fakePlayer.getInventory().clone(mc.player.getInventory());
        fakePlayer.currentScreenHandler = mc.player.currentScreenHandler;
        fakePlayer.setPosition(mc.player.getX(),
                               mc.player.getBoundingBox().minY,
                               mc.player.getZ());
        fakePlayer.setYaw(mc.player.getYaw());
        fakePlayer.setPitch(mc.player.getPitch());
        fakePlayer.setHeadYaw(mc.player.getHeadYaw());
        fakePlayer.setOnGround(mc.player.isOnGround());
        fakePlayer.setSneaking(mc.player.isSneaking());
        fakePlayer.setHealth(mc.player.getHealth());
        fakePlayer.setAbsorptionAmount(mc.player.getAbsorptionAmount());

        for (StatusEffectInstance effect : mc.player.getStatusEffects())
        {
            fakePlayer.addStatusEffect(effect);
        }

        return fakePlayer;
    }

    public static PlayerEntity copyPlayer(PlayerEntity playerIn) {
        return copyPlayer(playerIn, true);
    }

    public static PlayerEntity copyPlayer(PlayerEntity playerIn, boolean animations) {
        int count = playerIn.getItemUseTimeLeft();
        PlayerEntity copy = new PlayerEntity(mc.world,
                new GameProfile(UUID.randomUUID(), playerIn.getName().getString())) {
            @Override public boolean isSpectator() {
                return false;
            }

            @Override public boolean isCreative() {
                return false;
            }

            @Override public GameMode getGameMode() {
                return GameMode.SURVIVAL;
            }
        };
        ((IEntityLivingBase) copy).setActiveItemStackUseCount(count);
        if (animations) {
            copy.setSneaking(playerIn.isSneaking());
            copy.handSwingProgress = playerIn.handSwingProgress;
            copy.lastHandSwingProgress = playerIn.lastHandSwingProgress;
            copy.age = playerIn.age;
            copy.forwardSpeed = playerIn.forwardSpeed;
            copy.sidewaysSpeed = playerIn.sidewaysSpeed;
            copy.getInventory().clone(playerIn.getInventory());
        }
        copy.setBodyYaw(playerIn.bodyYaw);
        copy.setHeadYaw(playerIn.headYaw);
        copy.age = playerIn.age;
        copy.setId(playerIn.getId());
        copy.setPosition(playerIn.getX(), playerIn.getY(), playerIn.getZ());
        copy.setYaw(playerIn.getYaw());
        copy.setPitch(playerIn.getPitch());
        return copy;
    }

    /**
     * Removes the given fakeplayer.
     *
     * @param fakePlayer the fakeplayer to remove.
     */
    public static void removeFakePlayer(OtherClientPlayerEntity fakePlayer) {
        mc.execute(() -> {
            FAKE_PLAYERS.remove(fakePlayer.getId());
            if (mc.world != null) {
                mc.world.removeEntity(fakePlayer.getId(),
                                      Entity.RemovalReason.DISCARDED);
            }
        });
    }

    public static boolean isFakePlayer(Entity entity) {
        return entity != null && FAKE_PLAYERS.containsKey(entity.getId());
    }

    public static boolean isOtherFakePlayer(Entity entity) {
        return entity != null && entity.getId() < 0;
    }

    public static boolean isCreative(PlayerEntity player) {
        return player != null && player.isCreative();
    }

    public static BlockPos getBestPlace(BlockPos pos, PlayerEntity player) {
        final Direction facing = getSide(player, pos);
        if (facing == Direction.UP) {
            final Block block = mc.world.getBlockState(pos).getBlock();
            final Block block2 = mc.world.getBlockState(pos.offset(Direction.UP)).getBlock();
            if (block2 instanceof AirBlock && (block == Blocks.OBSIDIAN || block == Blocks.BEDROCK)) {
                return pos;
            }
        } else {
            BlockPos blockPos = pos.offset(facing);
            final Block block = mc.world.getBlockState(blockPos).getBlock();
            final BlockPos blockPos2 = blockPos.down();
            final Block block2 = mc.world.getBlockState(blockPos2).getBlock();
            if (block instanceof AirBlock && (block2 == Blocks.OBSIDIAN || block2 == Blocks.BEDROCK)) {
                return blockPos2;
            }
        }
        return null;
    }

    public static Direction getSide(PlayerEntity player, BlockPos blockPos) {
        BlockPos playerPos = PositionUtil.getPosition(player);
        for (Direction facing : Direction.Type.HORIZONTAL) {
            if (playerPos.offset(facing).equals(blockPos)) {
                return facing;
            }
        }
        if (playerPos.offset(Direction.UP).offset(Direction.UP).equals(blockPos)) {
            return Direction.UP;
        }
        return Direction.DOWN;
    }


    public static boolean isInHole(PlayerEntity player) {
        BlockPos position = PositionUtil.getPosition(player);
        int count = 0;
        for (Direction face : Direction.values()) {
            if (face == Direction.UP || face == Direction.DOWN) continue;
            if (!BlockUtil.isReplaceable(position.offset(face))) count++;
        }
        return count >= 3;
    }

    public static Direction getOppositePlayerFaceBetter(PlayerEntity player, BlockPos pos) {
        for (Direction face : Direction.Type.HORIZONTAL) {
            BlockPos off = pos.offset(face);
            BlockPos off1 = pos.offset(face).offset(face);
            BlockPos playerOff = PositionUtil.getPosition(player);
            if (new Vec3d(off).equals(new Vec3d(playerOff))
                    || new Vec3d(off1).equals(new Vec3d(off1))) return face.getOpposite();
        }
        return null;
    }

}
