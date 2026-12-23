package com.nightstalker;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class RandomSpawner implements ModInitializer {
    @Override
    public void onInitialize() {
        ServerTickEvents.END_WORLD_TICK.register(RandomSpawner::tick);
    }

    private static void tick(ServerWorld world) {
        // Раз в 30 секунд ночью, с шансом 1 из 3
        if (world.getRegistryKey() != World.OVERWORLD || world.getTime() % 600 != 0) return;
        if (!world.isNight() || world.getDifficulty() == Difficulty.PEACEFUL) return;
        if (!world.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING)) return;
        if (world.random.nextInt(3) != 0) return;
        if (!world.getEntitiesByType(NightStalkerMod.STALKER, e -> true).isEmpty()) return;

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isCreative() || player.isSpectator()) continue;
            if (trySpawnBehind(world, player)) return;
        }
    }

    private static boolean trySpawnBehind(ServerWorld world, ServerPlayerEntity player) {
        for (int i = 0; i < 30; i++) {
            double angle = Math.toRadians(player.getYaw() + 180 + world.random.nextInt(141) - 70);
            double dist = 18 + world.random.nextInt(15);
            int x = (int) Math.floor(player.getX() - Math.sin(angle) * dist);
            int z = (int) Math.floor(player.getZ() + Math.cos(angle) * dist);

            for (int y = player.getBlockY() + 8; y >= player.getBlockY() - 8; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                if (!world.isChunkLoaded(pos)) break;
                if (!world.getBlockState(pos.down()).isOpaqueFullCube(world, pos.down())) continue;
                if (world.getLightLevel(LightType.BLOCK, pos) > 0) continue;
                if (!world.isSpaceEmpty(NightStalkerMod.STALKER.getDimensions()
                        .getBoxAt(x + 0.5, y, z + 0.5))) continue;
                return NightStalkerMod.STALKER.spawn(world, pos, SpawnReason.EVENT) != null;
            }
        }
        return false;
    }
}
