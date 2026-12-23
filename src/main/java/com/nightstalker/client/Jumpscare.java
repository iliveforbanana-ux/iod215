package com.nightstalker.client;

import com.nightstalker.StalkerEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Во время крика плавно разворачивает камеру на монстра. Потом отпускает. */
public class Jumpscare implements ClientModInitializer {
    private long lastFrame;
    private boolean active;

    @Override
    public void onInitializeClient() {
        WorldRenderEvents.END.register(context -> turnCamera());
        HudRenderCallback.EVENT.register((context, counter) -> {
            if (!active) return;
            int alpha = 30 + (int) (25 * Math.sin(System.currentTimeMillis() / 40.0));
            context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(),
                    (alpha << 24) | 0x300000);
        });
    }

    private void turnCamera() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        long now = System.nanoTime();
        float seconds = Math.min((now - lastFrame) / 1.0e9f, 0.05f);
        lastFrame = now;
        active = false;
        if (client.world == null || player == null || client.isPaused()
                || player.isCreative() || player.isSpectator()) return;

        for (StalkerEntity stalker : client.world.getEntitiesByClass(StalkerEntity.class,
                        player.getBoundingBox().expand(20),
                e -> e.isAlive() && e.getState() == StalkerEntity.SCREAM && player.canSee(e))) {
            active = true;
            Vec3d to = stalker.getPos().add(0, stalker.getHeight() * 0.8, 0).subtract(player.getEyePos());
            float yaw = (float) (MathHelper.atan2(to.z, to.x) * 180 / Math.PI) - 90;
            float pitch = (float) -(MathHelper.atan2(to.y, to.horizontalLength()) * 180 / Math.PI);
            float step = 1 - (float) Math.exp(-14 * seconds); // быстрый, но плавный рывок
            float newYaw = MathHelper.lerpAngleDegrees(step, player.getYaw(), yaw);
            float newPitch = MathHelper.lerp(step, player.getPitch(), pitch);
            player.setYaw(newYaw);
            player.setPitch(newPitch);
            player.prevYaw = newYaw;
            player.prevPitch = newPitch;
            break;
        }
    }
}
