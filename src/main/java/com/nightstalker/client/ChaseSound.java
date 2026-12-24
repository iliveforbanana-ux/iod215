package com.nightstalker.client;

import com.nightstalker.NightStalkerMod;
import com.nightstalker.StalkerEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Нагнетающий звук погони: чем ближе монстр, тем громче и быстрее. */
public class ChaseSound implements ClientModInitializer {
    private static final SoundEvent CHASE = SoundEvent.of(Identifier.of(NightStalkerMod.ID, "chase"));
    private Loop loop;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.player == null) {
                loop = null;
                return;
            }
            if (distance(client) < 40 && (loop == null || !client.getSoundManager().isPlaying(loop))) {
                loop = new Loop();
                client.getSoundManager().play(loop);
            }
        });
    }

    /** Расстояние до ближайшего гонящегося монстра. */
    private static double distance(MinecraftClient client) {
        double best = 1000;
        if (client.player.isCreative() || client.player.isSpectator()) return best;
        for (StalkerEntity e : client.world.getEntitiesByClass(StalkerEntity.class,
                client.player.getBoundingBox().expand(40),
                s -> s.isAlive() && s.getState() >= StalkerEntity.CHASE && s.getState() != StalkerEntity.LISTEN)) {
            best = Math.min(best, client.player.distanceTo(e));
        }
        return best;
    }

    private static class Loop extends MovingSoundInstance {
        Loop() {
            super(CHASE, SoundCategory.HOSTILE, SoundInstance.createRandom());
            this.repeat = true;
            this.repeatDelay = 0;
            this.relative = true;
            this.attenuationType = SoundInstance.AttenuationType.NONE;
            this.volume = 0.05f;
        }

        @Override
        public void tick() {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || client.player == null) {
                setDone();
                return;
            }
            double d = distance(client);
            float near = d < 40 ? (float) MathHelper.clamp((40 - d) / 35, 0, 1) : 0;
            float goal = d < 40 ? 0.25f + 0.75f * near : 0;
            volume += (goal - volume) * 0.05f; // плавное нарастание и затухание
            pitch = 0.95f + 0.25f * near;
            if (d >= 40 && volume < 0.02f) setDone();
        }

        @Override
        public boolean shouldAlwaysPlay() { return true; }
    }
}
