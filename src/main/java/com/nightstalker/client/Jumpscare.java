package com.nightstalker.client;

import com.nightstalker.StalkerEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.sound.SoundEvents;

public class Jumpscare implements ClientModInitializer {
    // # кожа, o тень, пробел - чёрные глаза и рот
    private static final String[] FACE = {
            "##########",
            "##########",
            "#oo####oo#",
            "#   ##   #",
            "#   ##   #",
            "#   ##   #",
            "####oo####",
            "##o    o##",
            "##      ##",
            "##      ##",
            "##o    o##",
            "###oooo###"
    };
    private int ticks, cooldown;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudRenderCallback.EVENT.register((context, counter) -> render(context));
    }

    private void tick(MinecraftClient client) {
        if (client.world == null || client.player == null) {
            ticks = 0;
            cooldown = 0;
            return;
        }
        if (client.isPaused()) return;
        if (ticks > 0) ticks--;
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (client.player.isCreative() || client.player.isSpectator()) return;

        boolean close = !client.world.getEntitiesByClass(StalkerEntity.class,
                client.player.getBoundingBox().expand(3.5),
                e -> e.getState() == StalkerEntity.CHASE && client.player.canSee(e)).isEmpty();
        if (close) {
            ticks = 25;       // чуть больше секунды на экране
            cooldown = 1200;  // не чаще раза в минуту
            client.player.playSound(SoundEvents.ENTITY_ENDERMAN_SCREAM, 1.0f, 0.5f);
            client.player.playSound(SoundEvents.ENTITY_GHAST_SCREAM, 1.0f, 0.6f);
        }
    }

    private void render(DrawContext context) {
        if (ticks <= 0) return;
        int w = context.getScaledWindowWidth();
        int h = context.getScaledWindowHeight();
        context.fill(0, 0, w, h, 0xFF000000);

        int size = Math.max(1, h / 10);
        int shake = (int) (Math.random() * size) - size / 2;
        int left = (w - size * 10) / 2 + shake;
        int top = (h - size * 12) / 2 + shake;

        for (int row = 0; row < FACE.length; row++) {
            for (int col = 0; col < 10; col++) {
                char c = FACE[row].charAt(col);
                if (c == ' ') continue;
                int color = c == 'o' ? 0xFF2A1D20 : ((row + col) % 3 == 0 ? 0xFF5A474A : 0xFF4E3E40);
                context.fill(left + col * size, top + row * size,
                        left + (col + 1) * size, top + (row + 1) * size, color);
            }
        }
    }
}
