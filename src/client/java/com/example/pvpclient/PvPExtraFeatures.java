package com.example.pvpclient;

import com.example.pvpclient.config.ModConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ParticleStatus;

public class PvPExtraFeatures {
    private static boolean wasDead = false;
    private static boolean lastHitboxState = false;

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) {
                wasDead = false;
                return;
            }
            if (ModConfig.INSTANCE.toggleSprint && mc.options.keyUp.isDown() && !mc.player.isShiftKeyDown()) {
                mc.player.setSprinting(true);
            }
            if (ModConfig.INSTANCE.forceCritParticles && mc.options.particles().get() != ParticleStatus.ALL) {
                mc.options.particles().set(ParticleStatus.ALL);
            }
            if (ModConfig.INSTANCE.showHitboxes != lastHitboxState) {
                lastHitboxState = ModConfig.INSTANCE.showHitboxes;
                trySetHitboxes(mc.getEntityRenderDispatcher(), lastHitboxState);
            }
            boolean dead = mc.player.isDeadOrDying();
            if (ModConfig.INSTANCE.deathCoords && dead && !wasDead) {
                mc.player.displayClientMessage(
                    Component.literal("§c[PvPClient] Death Coords: §f" + mc.player.blockPosition().toShortString()),
                    false
                );
            }
            wasDead = dead;
        });
    }

    private static void trySetHitboxes(Object dispatcher, boolean enabled) {
        if (dispatcher == null) return;
        for (String name : new String[]{"setRenderHitBoxes", "setRenderHitboxes"}) {
            try {
                dispatcher.getClass().getMethod(name, boolean.class).invoke(dispatcher, enabled);
                return;
            } catch (Exception ignored) {}
        }
        try {
            var f = dispatcher.getClass().getDeclaredField("renderHitBoxes");
            f.setAccessible(true);
            f.setBoolean(dispatcher, enabled);
        } catch (Exception ignored) {}
    }
}
