package com.example.pvpclient;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public class PvPExtraHud {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public static void render(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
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

        // 4. Minimap HUD (top-right radar/terrain box)
        if (cfg.minimapEnabled) {
            int size = 64;
            int mx = w - size - 8;
            int my = 8;
            int px = mc.player.getBlockX();
            int pz = mc.player.getBlockZ();
            int py = mc.player.getBlockY();

            graphics.fill(mx - 2, my - 2, mx + size + 2, my + size + 2, 0xCC101418);
            graphics.fill(mx - 1, my - 1, mx + size + 1, my + size + 1, 0xFF00FFFF);

            int half = size / 2;
            for (int dx = -half; dx < half; dx++) {
                for (int dz = -half; dz < half; dz++) {
                    int wx = px + dx;
                    int wz = pz + dz;
                    int topY = mc.level.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz) - 1;
                    BlockPos pos = new BlockPos(wx, Math.max(mc.level.getMinY(), topY), wz);
                    BlockState state = mc.level.getBlockState(pos);
                    int mapColor = state.getMapColor(mc.level, pos).col;
                    if (mapColor == 0) {
                        mapColor = 0x263238;
                    }
                    int shade = topY > py ? 235 : (topY < py ? 185 : 215);
                    int r = (((mapColor >> 16) & 0xFF) * shade) / 255;
                    int g = (((mapColor >> 8) & 0xFF) * shade) / 255;
                    int b = ((mapColor & 0xFF) * shade) / 255;
                    int argb = 0xFF000000 | (r << 16) | (g << 8) | b;
                    graphics.fill(mx + half + dx, my + half + dz, mx + half + dx + 1, my + half + dz + 1, argb);
                }
            }

            int centerX = mx + half;
            int centerY = my + half;
            graphics.fill(centerX - 1, centerY - 1, centerX + 2, centerY + 2, 0xFFFF3333);
            double yawRad = Math.toRadians(mc.player.getYRot());
            int tipX = centerX - (int) Math.round(Math.sin(yawRad) * 5.0);
            int tipY = centerY + (int) Math.round(Math.cos(yawRad) * 5.0);
            graphics.fill(tipX - 1, tipY - 1, tipX + 1, tipY + 1, 0xFFFFFFFF);
            graphics.drawCenteredString(mc.font, px + ", " + pz, mx + half, my + size + 4, 0xE0F7FA);
        }
    }
}
