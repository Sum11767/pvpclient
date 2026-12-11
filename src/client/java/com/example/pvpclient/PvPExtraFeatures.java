package com.example.pvpclient;

import com.example.pvpclient.config.ModConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.CameraType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ParticleStatus;

public class PvPExtraFeatures {
    private static boolean wasDead = false;
    private static boolean lastHitboxState = false;
    private static CameraType savedCameraType = CameraType.FIRST_PERSON;

    public static boolean freelookActive = false;
    public static boolean applyingFreelook = false;
    public static float freelookYaw = 0.0f;
    public static float freelookPitch = 0.0f;

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) {
                wasDead = false;
                freelookActive = false;
                return;
            }
            if (ModConfig.INSTANCE.sharpMipmapQuality && mc.options.mipmapLevels().get() < 4) {
                mc.options.mipmapLevels().set(4);
            }
            if (ModConfig.INSTANCE.fastChunkAnimations && mc.options.prioritizeChunkUpdates().get() != net.minecraft.client.PrioritizeChunkUpdates.PLAYER_AFFECTED) {
                mc.options.prioritizeChunkUpdates().set(net.minecraft.client.PrioritizeChunkUpdates.PLAYER_AFFECTED);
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

            // Freelook (hold key for 360 camera)
            boolean wantFreelook = ModConfig.INSTANCE.freelook && PvPClient.freelookKey != null && PvPClient.freelookKey.isDown();
            if (wantFreelook && !freelookActive) {
                freelookActive = true;
                freelookYaw = mc.player.getYRot();
                freelookPitch = mc.player.getXRot();
                savedCameraType = mc.options.getCameraType();
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            } else if (!wantFreelook && freelookActive) {
                freelookActive = false;
                mc.options.setCameraType(savedCameraType);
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
