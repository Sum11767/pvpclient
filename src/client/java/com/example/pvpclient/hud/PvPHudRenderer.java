package com.example.pvpclient.hud;

import com.example.pvpclient.PvPClient;
import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.Direction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class PvPHudRenderer {
    private static final ItemStack TOTEM_ICON = new ItemStack(Items.TOTEM_OF_UNDYING);
    private static final ItemStack PEARL_ICON = new ItemStack(Items.ENDER_PEARL);
    private static final ItemStack GAPPLE_ICON = new ItemStack(Items.GOLDEN_APPLE);
    private static final ItemStack XP_ICON = new ItemStack(Items.EXPERIENCE_BOTTLE);
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private static String cachedFps = "FPS: 0";
    private static int cachedFpsW = 46;
    private static String cachedCps = "CPS: 0 | 0";
    private static int cachedCpsW = 58;
    private static String cachedPing = "Ping: 0 ms";
    private static int cachedPingW = 62;
    private static String cachedCoords = "XYZ: 0, 0, 0 [S]";
    private static int cachedCoordsW = 104;
    private static String cachedTotems = "0";
    private static int cachedTotemColor = 0xFFFF5555;
    private static String cachedSprint = "[Sprinting (Toggled)]";
    private static int cachedSprintW = 112;
    private static String cachedReach = "Reach: 0.00 b";
    private static int cachedReachW = 76;
    private static String cachedCombo = "Combo: 0";
    private static int cachedComboW = 56;
    private static String cachedPearls = "0";
    private static String cachedGapples = "0";
    private static String cachedXp = "0";

    private static final List<String> cachedPotions = new ArrayList<>();
    private static int cachedPotionW = 80;

    private static final ItemStack[] cachedArmorStacks = { ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY };
    private static final String[] cachedArmorLabels = new String[4];
    private static final int[] cachedArmorColors = new int[4];

    public static void tickCache(Minecraft mc) {
        ModConfig cfg = ModConfig.INSTANCE;
        if (!cfg.hudEnabled || mc.player == null) return;

        Font font = mc.font;
        Player player = mc.player;

        if (cfg.showFps) {
            cachedFps = "FPS: " + mc.getFps();
            cachedFpsW = font.width(cachedFps) + 8;
        }
        if (cfg.showCps) {
            cachedCps = "CPS: " + PvPClient.getLeftCps() + " | " + PvPClient.getRightCps();
            cachedCpsW = font.width(cachedCps) + 8;
        }
        if (cfg.showPing) {
            int ms = 0;
            if (mc.getConnection() != null) {
                PlayerInfo info = mc.getConnection().getPlayerInfo(player.getUUID());
                if (info != null) ms = info.getLatency();
            }
            cachedPing = "Ping: " + ms + " ms";
            cachedPingW = font.width(cachedPing) + 8;
        }
        if (cfg.showCoords) {
            Direction dir = player.getDirection();
            String facing = switch (dir) {
                case NORTH -> "N";
                case SOUTH -> "S";
                case EAST -> "E";
                case WEST -> "W";
                default -> "-";
            };
            cachedCoords = String.format("XYZ: %d, %d, %d [%s]",
                    player.getBlockX(), player.getBlockY(), player.getBlockZ(), facing);
            cachedCoordsW = font.width(cachedCoords) + 8;
        }
        if (cfg.showSprintHud && (cfg.toggleSprint || cfg.toggleSneak)) {
            if (cfg.toggleSneak && PvPClient.sneakToggled) {
                cachedSprint = "[Sneaking (Toggled)]";
            } else if (cfg.toggleSprint) {
                cachedSprint = PvPClient.sprintToggled ? "[Sprinting (Toggled)]" : "[Sprint: Vanilla]";
            } else {
                cachedSprint = "[Sneak: Vanilla]";
            }
            cachedSprintW = font.width(cachedSprint) + 8;
        }
        if (cfg.showReach) {
            double r = (System.currentTimeMillis() - PvPClient.lastHitTimeMs < 3500L) ? PvPClient.lastReachBlocks : 0.0;
            cachedReach = String.format("Reach: %.2f b", r);
            cachedReachW = font.width(cachedReach) + 8;
        }
        if (cfg.showCombo) {
            int c = (System.currentTimeMillis() - PvPClient.lastHitTimeMs < 3500L) ? PvPClient.comboCount : 0;
            cachedCombo = "Combo: " + c;
            cachedComboW = font.width(cachedCombo) + 8;
        }
        if (cfg.showTotemCount || cfg.showConsumables) {
            int totems = 0, pearls = 0, gapples = 0, xp = 0;
            int size = player.getInventory().getContainerSize();
            for (int i = 0; i < size; i++) {
                ItemStack stack = player.getInventory().getItem(i);
                if (stack.isEmpty()) continue;
                if (stack.is(Items.TOTEM_OF_UNDYING)) totems += stack.getCount();
                else if (stack.is(Items.ENDER_PEARL)) pearls += stack.getCount();
                else if (stack.is(Items.GOLDEN_APPLE) || stack.is(Items.ENCHANTED_GOLDEN_APPLE)) gapples += stack.getCount();
                else if (stack.is(Items.EXPERIENCE_BOTTLE)) xp += stack.getCount();
            }
            cachedTotems = String.valueOf(totems);
            cachedTotemColor = totems > 0 ? 0xFF55FF55 : 0xFFFF5555;
            cachedPearls = String.valueOf(pearls);
            cachedGapples = String.valueOf(gapples);
            cachedXp = String.valueOf(xp);
        }
        if (cfg.showPotionEffects) {
            cachedPotions.clear();
            int maxW = 60;
            for (MobEffectInstance eff : player.getActiveEffects()) {
                int sec = eff.getDuration() / 20;
                String name = eff.getEffect().value().getDisplayName().getString();
                String line = String.format("%s %d:%02d", name, sec / 60, sec % 60);
                cachedPotions.add(line);
                maxW = Math.max(maxW, font.width(line) + 8);
            }
            cachedPotionW = maxW;
        }
        if (cfg.showArmor) {
            for (int i = 0; i < 4; i++) {
                ItemStack stack = player.getItemBySlot(ARMOR_SLOTS[i]);
                if (!stack.isEmpty() && stack.isDamageableItem()) {
                    cachedArmorStacks[i] = stack;
                    int max = stack.getMaxDamage();
                    int rem = max - stack.getDamageValue();
                    int pct = (int) ((rem / (float) max) * 100);
                    cachedArmorLabels[i] = rem + " (" + pct + "%)";
                    cachedArmorColors[i] = pct > 50 ? 0xFF55FF55 : (pct > 20 ? 0xFFFFFF55 : 0xFFFF5555);
                } else {
                    cachedArmorStacks[i] = ItemStack.EMPTY;
                    cachedArmorLabels[i] = null;
                }
            }
        }
    }

    public static void render(GuiGraphics g, boolean editorPreview) {
        com.example.pvpclient.PvPExtraHud.render(g);
        ModConfig cfg = ModConfig.INSTANCE;
        if (!cfg.hudEnabled && !editorPreview) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || (mc.options.hideGui && !editorPreview)) return;

        float scale = Math.max(0.45f, Math.min(1.6f, cfg.hudScale));
        int maxW = (int) (g.guiWidth() / scale);
        int maxH = (int) (g.guiHeight() / scale);

        g.pose().pushMatrix();
        g.pose().scale(scale, scale);

        Font font = mc.font;
        int bg = 0x75000000;

        if (cfg.showFps) drawTag(g, font, cachedFps, clampX(cfg.fpsX, cachedFpsW, maxW), clampY(cfg.fpsY, 14, maxH), cachedFpsW, 0xFF55FFFF, bg);
        if (cfg.showCps) drawTag(g, font, cachedCps, clampX(cfg.cpsX, cachedCpsW, maxW), clampY(cfg.cpsY, 14, maxH), cachedCpsW, 0xFFFFFFFF, bg);
        if (cfg.showPing) drawTag(g, font, cachedPing, clampX(cfg.pingX, cachedPingW, maxW), clampY(cfg.pingY, 14, maxH), cachedPingW, 0xFF55FF55, bg);
        if (cfg.showCoords) drawTag(g, font, cachedCoords, clampX(cfg.coordsX, cachedCoordsW, maxW), clampY(cfg.coordsY, 14, maxH), cachedCoordsW, 0xFFFFFF55, bg);
        if (cfg.showTotemCount) {
            int tx = clampX(cfg.totemX, 44, maxW);
            int ty = clampY(cfg.totemY, 18, maxH);
            g.fill(tx, ty, tx + 44, ty + 18, bg);
            g.renderItem(TOTEM_ICON, tx + 2, ty + 1);
            g.drawString(font, cachedTotems, tx + 22, ty + 5, cachedTotemColor, true);
        }
        if (cfg.showSprintHud && (cfg.toggleSprint || cfg.toggleSneak)) {
            drawTag(g, font, cachedSprint, clampX(cfg.sprintX, cachedSprintW, maxW), clampY(cfg.sprintY, 14, maxH), cachedSprintW, 0xFF55FFFF, bg);
        }
        if (cfg.showReach) drawTag(g, font, cachedReach, clampX(cfg.reachX, cachedReachW, maxW), clampY(cfg.reachY, 14, maxH), cachedReachW, 0xFFFFAA55, bg);
        if (cfg.showCombo) drawTag(g, font, cachedCombo, clampX(cfg.comboX, cachedComboW, maxW), clampY(cfg.comboY, 14, maxH), cachedComboW, 0xFFFF5555, bg);
        if (cfg.showConsumables) {
            int cx = clampX(cfg.consumablesX, 114, maxW);
            int cy = clampY(cfg.consumablesY, 18, maxH);
            g.fill(cx, cy, cx + 114, cy + 18, bg);
            g.renderItem(PEARL_ICON, cx + 2, cy + 1);
            g.drawString(font, cachedPearls, cx + 20, cy + 5, 0xFF55FFFF, true);
            g.renderItem(GAPPLE_ICON, cx + 38, cy + 1);
            g.drawString(font, cachedGapples, cx + 56, cy + 5, 0xFFFFFF55, true);
            g.renderItem(XP_ICON, cx + 74, cy + 1);
            g.drawString(font, cachedXp, cx + 92, cy + 5, 0xFF55FF55, true);
        }
        if (cfg.showPotionEffects) {
            int px = clampX(cfg.potionX, cachedPotionW, maxW);
            int py = clampY(cfg.potionY, 42, maxH);
            if (!cachedPotions.isEmpty()) {
                for (String line : cachedPotions) {
                    g.fill(px, py, px + cachedPotionW, py + 13, bg);
                    g.drawString(font, line, px + 4, py + 2, 0xFFFFAAFF, true);
                    py += 14;
                }
            } else if (editorPreview) {
                drawTag(g, font, "Speed II 1:30", px, py, 82, 0xFFFFAAFF, bg);
            }
        }
        if (cfg.showArmor) {
            int ax = clampX(cfg.armorX, 76, maxW);
            int ay = clampY(cfg.armorY, 68, maxH);
            boolean anyArmor = false;
            for (int i = 0; i < 4; i++) {
                if (cachedArmorLabels[i] != null) {
                    anyArmor = true;
                    g.renderItem(cachedArmorStacks[i], ax, ay);
                    g.drawString(font, cachedArmorLabels[i], ax + 19, ay + 4, cachedArmorColors[i], true);
                    ay += 17;
                }
            }
            if (!anyArmor && editorPreview) {
                drawTag(g, font, "Armor HUD", ax, ay, 72, 0xFF55FF55, bg);
            }
        }
        if (cfg.showKeystrokes) {
            int kx = clampX(cfg.keystrokesX, 64, maxW);
            int ky = clampY(cfg.keystrokesY, 76, maxH);
            renderKeystrokes(g, mc, font, kx, ky);
        }

        g.pose().popMatrix();
    }

    private static int clampX(int x, int w, int maxW) {
        return Math.max(0, Math.min(Math.max(0, maxW - w), x));
    }

    private static int clampY(int y, int h, int maxH) {
        return Math.max(0, Math.min(Math.max(0, maxH - h), y));
    }

    private static void drawTag(GuiGraphics g, Font font, String text, int x, int y, int w, int color, int bg) {
        g.fill(x, y, x + w, y + 14, bg);
        g.drawString(font, text, x + 4, y + 3, color, true);
    }

    private static void renderKeystrokes(GuiGraphics g, Minecraft mc, Font font, int x, int y) {
        int s = 20;
        int gap = 2;
        drawKey(g, font, "W", x + s + gap, y, s, s, mc.options.keyUp.isDown());
        drawKey(g, font, "A", x, y + s + gap, s, s, mc.options.keyLeft.isDown());
        drawKey(g, font, "S", x + s + gap, y + s + gap, s, s, mc.options.keyDown.isDown());
        drawKey(g, font, "D", x + (s + gap) * 2, y + s + gap, s, s, mc.options.keyRight.isDown());

        int row2Y = y + (s + gap) * 2;
        int halfW = (s * 3 + gap) / 2;
        drawKey(g, font, "LMB", x, row2Y, halfW, 16, mc.options.keyAttack.isDown());
        drawKey(g, font, "RMB", x + halfW + gap, row2Y, halfW, 16, mc.options.keyUse.isDown());

        int row3Y = row2Y + 18;
        drawKey(g, font, "SPACE", x, row3Y, s * 3 + gap * 2, 14, mc.options.keyJump.isDown());
    }

    private static void drawKey(GuiGraphics g, Font font, String label, int x, int y, int w, int h, boolean pressed) {
        int bg = pressed ? 0xB0FFFFFF : 0x75000000;
        int fg = pressed ? 0xFF111111 : 0xFFFFFFFF;
        g.fill(x, y, x + w, y + h, bg);
        int tx = x + (w - font.width(label)) / 2;
        int ty = y + (h - 8) / 2;
        g.drawString(font, label, tx, ty, fg, !pressed);
    }
}
