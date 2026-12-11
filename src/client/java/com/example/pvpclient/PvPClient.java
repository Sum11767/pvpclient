package com.example.pvpclient;

import com.example.pvpclient.config.ModConfig;
import com.example.pvpclient.gui.PvPClickGuiScreen;
import com.example.pvpclient.hud.PvPHudRenderer;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class PvPClient implements ClientModInitializer {
    public static KeyMapping openGuiKey;
    public static boolean sprintToggled = true;
    private static boolean sprintKeyWasDown = false;

    private static final int RING_SIZE = 64;
    private static final long[] leftClicks = new long[RING_SIZE];
    private static final long[] rightClicks = new long[RING_SIZE];
    private static int leftHead = 0;
    private static int rightHead = 0;

    @Override
    public void onInitializeClient() {
        ModConfig.load();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.pvpclient.opengui",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("pvpclient", "main"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new PvPClickGuiScreen());
                }
            }

            if (client.player != null && ModConfig.INSTANCE.toggleSprint) {
                boolean sprintDown = client.options.keySprint.isDown();
                if (sprintDown && !sprintKeyWasDown && client.screen == null) {
                    sprintToggled = !sprintToggled;
                }
                sprintKeyWasDown = sprintDown;

                if (sprintToggled && client.options.keyUp.isDown() && !client.player.isShiftKeyDown() && !client.player.isUsingItem()) {
                    client.player.setSprinting(true);
                }
            }

            PvPHudRenderer.tickCache(client);
        });

        HudRenderCallback.EVENT.register((guiGraphics, tickCounter) -> {
            PvPHudRenderer.render(guiGraphics, false);
        });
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
