package com.example.pvpclient.hud;

import com.example.pvpclient.PvPClient;
import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class PvPHudRenderer {
    private static final ItemStack TOTEM_ICON = new ItemStack(Items.TOTEM_OF_UNDYING);
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };

    private static String cachedFpsText = "FPS: 0";
    private static int cachedFpsWidth = 40;
    private static String cachedCpsText = "CPS: 0 | 0";
    private static int cachedCpsWidth = 54;
    private static String cachedTotemText = "0";
    private static int cachedTotemColor = 0xFFFF5555;

    private static final ItemStack[] cachedArmorStacks = { ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY };
    private static final String[] cachedArmorLabels = new String[4];
    private static final int[] cachedArmorColors = new int[4];

    public static void tickCache(Minecraft mc) {
        ModConfig cfg = ModConfig.INSTANCE;
        if (!cfg.hudEnabled || mc.player == null) return;

        Font font = mc.font;
        Player player = mc.player;

        if (cfg.showFps) {
            cachedFpsText = "FPS: " + mc.getFps();
            cachedFpsWidth = font.width(cachedFpsText) + 8;
        }

        if (cfg.showCps) {
            cachedCpsText = "CPS: " + PvPClient.getLeftCps() + " | " + PvPClient.getRightCps();
            cachedCpsWidth = font.width(cachedCpsText) + 8;
        }

        if (cfg.showTotemCount) {
            int totems = countTotems(player);
            cachedTotemText = String.valueOf(totems);
            cachedTotemColor = totems > 0 ? 0xFF55FF55 : 0xFFFF5555;
        }

        if (cfg.showArmor) {
            for (int i = 0; i < ARMOR_SLOTS.length; i++) {
                ItemStack stack = player.getItemBySlot(ARMOR_SLOTS[i]);
                if (!stack.isEmpty() && stack.isDamageableItem()) {
                    cachedArmorStacks[i] = stack;
                    int max = stack.getMaxDamage();
                    int remaining = max - stack.getDamageValue();
                    int pct = (int) ((remaining / (float) max) * 100);
                    cachedArmorLabels[i] = remaining + " (" + pct + "%)";
                    cachedArmorColors[i] = pct > 50 ? 0xFF55FF55 : (pct > 20 ? 0xFFFFFF55 : 0xFFFF5555);
                } else {
                    cachedArmorStacks[i] = ItemStack.EMPTY;
                    cachedArmorLabels[i] = null;
                }
            }
        }
    }

    public static void render(GuiGraphics graphics) {
        ModConfig cfg = ModConfig.INSTANCE;
        if (!cfg.hudEnabled) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        Font font = mc.font;
        int x = 6;
        int y = 6;
        int bgColor = 0x70000000;

        if (cfg.showFps) {
            graphics.fill(x, y, x + cachedFpsWidth, y + 14, bgColor);
            graphics.drawString(font, cachedFpsText, x + 4, y + 3, 0xFF55FFFF, true);
            y += 17;
        }

        if (cfg.showCps) {
            graphics.fill(x, y, x + cachedCpsWidth, y + 14, bgColor);
            graphics.drawString(font, cachedCpsText, x + 4, y + 3, 0xFFFFFFFF, true);
            y += 17;
        }

        if (cfg.showTotemCount) {
            graphics.fill(x, y, x + 44, y + 18, bgColor);
            graphics.renderItem(TOTEM_ICON, x + 2, y + 1);
            graphics.drawString(font, cachedTotemText, x + 22, y + 5, cachedTotemColor, true);
            y += 21;
        }

        if (cfg.showArmor) {
            int armorY = mc.getWindow().getGuiScaledHeight() - 72;
            for (int i = 0; i < 4; i++) {
                String label = cachedArmorLabels[i];
                if (label != null) {
                    graphics.renderItem(cachedArmorStacks[i], 6, armorY);
                    graphics.drawString(font, label, 25, armorY + 4, cachedArmorColors[i], true);
                    armorY += 17;
                }
            }
        }
    }

    private static int countTotems(Player player) {
        int count = 0;
        int size = player.getInventory().getContainerSize();
        for (int i = 0; i < size; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.is(Items.TOTEM_OF_UNDYING)) {
                count += stack.getCount();
            }
        }
        return count;
    }
}
