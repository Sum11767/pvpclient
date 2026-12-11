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
    public static void render(GuiGraphics graphics) {
        ModConfig cfg = ModConfig.INSTANCE;
        if (!cfg.hudEnabled) return;

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui) return;

        Font font = mc.font;
        int x = 6;
        int y = 6;
        int bgColor = 0x70000000;
        int textColor = 0xFFFFFFFF;
        int accentColor = 0xFF55FFFF;

        // 1. FPS
        if (cfg.showFps) {
            String fpsText = "FPS: " + mc.getFps();
            int w = font.width(fpsText) + 8;
            graphics.fill(x, y, x + w, y + 14, bgColor);
            graphics.drawString(font, fpsText, x + 4, y + 3, accentColor, true);
            y += 17;
        }

        // 2. CPS
        if (cfg.showCps) {
            String cpsText = "CPS: " + PvPClient.getLeftCps() + " | " + PvPClient.getRightCps();
            int w = font.width(cpsText) + 8;
            graphics.fill(x, y, x + w, y + 14, bgColor);
            graphics.drawString(font, cpsText, x + 4, y + 3, textColor, true);
            y += 17;
        }

        // 3. Totem Counter
        if (cfg.showTotemCount) {
            int totems = countTotems(player);
            graphics.fill(x, y, x + 44, y + 18, bgColor);
            graphics.renderItem(new ItemStack(Items.TOTEM_OF_UNDYING), x + 2, y + 1);
            graphics.drawString(font, String.valueOf(totems), x + 22, y + 5, totems > 0 ? 0xFF55FF55 : 0xFFFF5555, true);
            y += 21;
        }

        // 4. Armor Durability HUD
        if (cfg.showArmor) {
            int screenW = mc.getWindow().getGuiScaledWidth();
            int screenH = mc.getWindow().getGuiScaledHeight();
            int armorX = screenW / 2 + 95;
            int armorY = screenH - 72;

            EquipmentSlot[] slots = {
                    EquipmentSlot.HEAD,
                    EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS,
                    EquipmentSlot.FEET
            };

            for (EquipmentSlot slot : slots) {
                ItemStack stack = player.getItemBySlot(slot);
                if (!stack.isEmpty() && stack.isDamageableItem()) {
                    int max = stack.getMaxDamage();
                    int remaining = max - stack.getDamageValue();
                    int pct = (int) ((remaining / (float) max) * 100);
                    int color = pct > 50 ? 0xFF55FF55 : (pct > 20 ? 0xFFFFFF55 : 0xFFFF5555);

                    graphics.renderItem(stack, armorX, armorY);
                    graphics.drawString(font, remaining + " (" + pct + "%)", armorX + 19, armorY + 4, color, true);
                    armorY += 17;
                }
            }
        }
    }

    private static int countTotems(Player player) {
        int count = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(Items.TOTEM_OF_UNDYING)) {
                count += stack.getCount();
            }
        }
        return count;
    }
}