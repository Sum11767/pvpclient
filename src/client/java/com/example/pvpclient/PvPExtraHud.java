package com.example.pvpclient;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class PvPExtraHud {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public static void render(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        ModConfig cfg = ModConfig.INSTANCE;
        int w = graphics.guiWidth();
        int h = graphics.guiHeight();

        // 1. Potion Timers HUD (left side)
        if (cfg.potionTimers) {
            int y = h / 2 - 40;
            for (MobEffectInstance eff : mc.player.getActiveEffects()) {
                String name = eff.getEffect().value().getDisplayName().getString();
                int secs = eff.getDuration() / 20;
                String time = eff.isInfiniteDuration() ? "∞" : String.format("%d:%02d", secs / 60, secs % 60);
                String text = name + " §b" + time;
                graphics.fill(4, y - 2, 10 + mc.font.width(text), y + 10, 0x80000000);
                graphics.drawString(mc.font, text, 7, y, 0xFFFFFF, true);
                y += 14;
            }
        }

        // 2. Low-Armor Durability Alert (<= 15%)
        if (cfg.lowArmorAlert) {
            StringBuilder low = new StringBuilder();
            for (EquipmentSlot slot : ARMOR_SLOTS) {
                ItemStack stack = mc.player.getItemBySlot(slot);
                if (!stack.isEmpty() && stack.isDamageableItem()) {
                    int max = stack.getMaxDamage();
                    int rem = max - stack.getDamageValue();
                    if (max > 0 && ((double) rem / max) <= 0.15) {
                        if (low.length() > 0) low.append(", ");
                        low.append(slot.getName().toUpperCase()).append(" ").append((rem * 100) / max).append("%");
                    }
                }
            }
            if (low.length() > 0 && (System.currentTimeMillis() / 350) % 2 == 0) {
                String alert = "⚠ LOW ARMOR: " + low;
                graphics.drawCenteredString(mc.font, alert, w / 2, h - 68, 0xFF3333);
            }
        }

        // 3. Custom Crosshair
        if (cfg.customCrosshair) {
            int cx = w / 2;
            int cy = h / 2;
            int color = 0xFF00FFFF;
            graphics.fill(cx - 5, cy - 1, cx - 1, cy + 1, color);
            graphics.fill(cx + 2, cy - 1, cx + 6, cy + 1, color);
            graphics.fill(cx - 1, cy - 5, cx + 1, cy - 1, color);
            graphics.fill(cx - 1, cy + 2, cx + 1, cy + 6, color);
            graphics.fill(cx, cy, cx + 1, cy + 1, 0xFFFFFFFF);
        }
    }
}
