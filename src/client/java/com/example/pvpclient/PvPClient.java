package com.example.pvpclient;

import com.example.pvpclient.config.ModConfig;
import com.example.pvpclient.gui.PvPClickGuiScreen;
import com.example.pvpclient.hud.PvPHudRenderer;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

public class PvPClient implements ClientModInitializer {
    public static KeyMapping openGuiKey;
    public static KeyMapping zoomKey;
    public static KeyMapping freelookKey;

    public static boolean sprintToggled = true;
    public static boolean sneakToggled = false;
    private static boolean sprintKeyWasDown = false;
    private static boolean sneakKeyWasDown = false;

    public static double lastReachBlocks = 0.0;
    public static long lastHitTimeMs = 0L;
    public static int comboCount = 0;
    private static int lastHurtTime = 0;

    private static final int RING_SIZE = 64;
    private static final long[] leftClicks = new long[RING_SIZE];
    private static final long[] rightClicks = new long[RING_SIZE];
    private static int leftHead = 0;
    private static int rightHead = 0;

    @Override
    public void onInitializeClient() {
        ModConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("pvpclient", "main"));
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.pvpclient.opengui",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category
        ));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.pvpclient.zoom",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                category
        ));
        freelookKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.pvpclient.freelook",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_ALT,
                category
        ));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() && entity instanceof LivingEntity) {
                double dist = hitResult != null
                        ? hitResult.getLocation().distanceTo(player.getEyePosition())
                        : player.getEyePosition().distanceTo(entity.getBoundingBox().getCenter());
                lastReachBlocks = Math.min(6.0, dist);
                long now = System.currentTimeMillis();
                if (now - lastHitTimeMs > 3000L) {
                    comboCount = 1;
                } else {
                    comboCount++;
                }
                lastHitTimeMs = now;
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new PvPClickGuiScreen());
                }
            }

            ModConfig cfg = ModConfig.INSTANCE;
            if (client.player != null) {
                // Reset combo if player takes damage
                if (client.player.hurtTime > 0 && lastHurtTime == 0) {
                    comboCount = 0;
                }
                lastHurtTime = client.player.hurtTime;

                // Toggle Sprint
                if (cfg.toggleSprint) {
                    boolean sprintDown = client.options.keySprint.isDown();
                    if (sprintDown && !sprintKeyWasDown && client.screen == null) {
                        sprintToggled = !sprintToggled;
                    }
                    sprintKeyWasDown = sprintDown;

                    if (sprintToggled && client.options.keyUp.isDown() && !client.player.isShiftKeyDown() && !client.player.isUsingItem()) {
                        client.player.setSprinting(true);
                    }
                }

                // Toggle Sneak
                if (cfg.toggleSneak) {
                    boolean sneakDown = client.options.keyShift.isDown();
                    if (sneakDown && !sneakKeyWasDown && client.screen == null) {
                        sneakToggled = !sneakToggled;
                    }
                    sneakKeyWasDown = sneakDown;
                    if (sneakToggled && client.screen == null) {
                        client.options.keyShift.setDown(true);
                    }
                } else if (sneakToggled) {
                    sneakToggled = false;
                }

                // Client Time Changer
                if (cfg.clientTimeMode > 0 && client.level != null) {
                    long targetTime = switch (cfg.clientTimeMode) {
                        case 1 -> 1000L;  // Day
                        case 2 -> 12500L; // Sunset
                        case 3 -> 18000L; // Midnight
                        default -> client.level.getDayTime();
                    };
                    client.level.getLevelData().setDayTime(targetTime);
                }
            }

            PvPHudRenderer.tickCache(client);
        });

        HudRenderCallback.EVENT.register((guiGraphics, tickCounter) -> {
            PvPHudRenderer.render(guiGraphics, false);
        });
    }

    public static boolean isZooming() {
        return ModConfig.INSTANCE.zoomEnabled && zoomKey != null && zoomKey.isDown();
    }

    public static void recordLeftClick() {
        leftClicks[leftHead] = System.currentTimeMillis();
        leftHead = (leftHead + 1) & (RING_SIZE - 1);
    }

    public static void recordRightClick() {
        rightClicks[rightHead] = System.currentTimeMillis();
        rightHead = (rightHead + 1) & (RING_SIZE - 1);
    }

    public static int getLeftCps() {
        long cutoff = System.currentTimeMillis() - 1000L;
        int count = 0;
        for (int i = 0; i < RING_SIZE; i++) {
            if (leftClicks[i] > cutoff) count++;
        }
        return count;
    }

    public static int getRightCps() {
        long cutoff = System.currentTimeMillis() - 1000L;
        int count = 0;
        for (int i = 0; i < RING_SIZE; i++) {
            if (rightClicks[i] > cutoff) count++;
        }
        return count;
    }
}
