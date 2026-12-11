package com.example.pvpclient;

import com.example.pvpclient.config.ModConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

public class PvPExtraHud {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private static class PoiMarker {
        final String label;
        final int wx;
        final int wz;
        final int color;

        PoiMarker(String label, int wx, int wz, int color) {
            this.label = label;
            this.wx = wx;
            this.wz = wz;
            this.color = color;
        }
    }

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

        // 4. Classic Minimap HUD (loaded terrain, chunk grid, compass & structures/POIs)
        if (cfg.minimapEnabled) {
            int mapSize = 76;
            int worldSpan = 96; // covers +-48 blocks around player
            int halfSpan = worldSpan / 2;
            int mx = w - mapSize - 10;
            int my = 12;
            int px = mc.player.getBlockX();
            int pz = mc.player.getBlockZ();
            int py = mc.player.getBlockY();

            // Outer bezel & dark radar backing
            graphics.fill(mx - 2, my - 2, mx + mapSize + 2, my + mapSize + 2, 0xE611161D);
            graphics.fill(mx - 1, my - 1, mx + mapSize + 1, my + mapSize + 1, 0xFF3A4B5C);

            List<PoiMarker> pois = new ArrayList<>();
            boolean foundPortal = false;
            boolean foundStronghold = false;
            boolean foundVillage = false;

            for (int pyIdx = 0; pyIdx < mapSize; pyIdx++) {
                int dz = -halfSpan + (pyIdx * worldSpan) / mapSize;
                int wz = pz + dz;
                for (int pxIdx = 0; pxIdx < mapSize; pxIdx++) {
                    int dx = -halfSpan + (pxIdx * worldSpan) / mapSize;
                    int wx = px + dx;

                    int chunkX = Math.floorDiv(wx, 16);
                    int chunkZ = Math.floorDiv(wz, 16);
                    LevelChunk chunk = mc.level.getChunkSource().getChunk(chunkX, chunkZ, false);

                    int drawX = mx + pxIdx;
                    int drawY = my + pyIdx;

                    if (chunk == null) {
                        graphics.fill(drawX, drawY, drawX + 1, drawY + 1, 0xFF182028);
                        continue;
                    }

                    int topY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, wx & 15, wz & 15) - 1;
                    BlockPos pos = new BlockPos(wx, Math.max(mc.level.getMinY(), topY), wz);
                    BlockState state = chunk.getBlockState(pos);
                    int mapColor = state.getMapColor(mc.level, pos).col;
                    if (mapColor == 0) {
                        mapColor = 0x2B3946;
                    }

                    // Subtle height & chunk border shading like standard minimap mods
                    int heightDelta = Math.max(-12, Math.min(12, topY - py));
                    int shade = 212 + heightDelta * 3;
                    boolean onChunkBorder = ((wx & 15) == 0) || ((wz & 15) == 0);
                    if (onChunkBorder) {
                        shade -= 24;
                    }

                    int r = Math.max(0, Math.min(255, (((mapColor >> 16) & 0xFF) * shade) / 255));
                    int g = Math.max(0, Math.min(255, (((mapColor >> 8) & 0xFF) * shade) / 255));
                    int b = Math.max(0, Math.min(255, ((mapColor & 0xFF) * shade) / 255));
                    graphics.fill(drawX, drawY, drawX + 1, drawY + 1, 0xFF000000 | (r << 16) | (g << 8) | b);

                    // Sample structure / landmark blocks in loaded chunks
                    if (!foundPortal && (state.is(Blocks.OBSIDIAN) || state.is(Blocks.NETHER_PORTAL))) {
                        foundPortal = true;
                        pois.add(new PoiMarker("Portal", wx, wz, 0xFFC040FF));
                    } else if (!foundStronghold && (state.is(Blocks.END_PORTAL_FRAME) || state.is(Blocks.END_PORTAL))) {
                        foundStronghold = true;
                        pois.add(new PoiMarker("Stronghold", wx, wz, 0xFF40FFB0));
                    } else if (!foundVillage && (state.is(Blocks.BELL) || state.is(Blocks.DIRT_PATH) || state.is(Blocks.BREWING_STAND))) {
                        foundVillage = true;
                        pois.add(new PoiMarker("Village", wx, wz, 0xFFFFD54F));
                    }
                }
            }

            // Plot structure / landmark markers inside map bounds
            String nearestLabel = null;
            int nearestDist = Integer.MAX_VALUE;
            for (PoiMarker poi : pois) {
                int relX = ((poi.wx - px + halfSpan) * mapSize) / worldSpan;
                int relY = ((poi.wz - pz + halfSpan) * mapSize) / worldSpan;
                if (relX >= 2 && relX < mapSize - 2 && relY >= 2 && relY < mapSize - 2) {
                    int sx = mx + relX;
                    int sy = my + relY;
                    graphics.fill(sx - 2, sy - 2, sx + 2, sy + 2, 0xFF000000);
                    graphics.fill(sx - 1, sy - 1, sx + 1, sy + 1, poi.color);
                }
                int dist = (int) Math.hypot(poi.wx - px, poi.wz - pz);
                if (dist < nearestDist) {
                    nearestDist = dist;
                    nearestLabel = poi.label + " (" + dist + "m)";
                }
            }

            // Compass labels around minimap frame
            graphics.drawCenteredString(mc.font, "N", mx + mapSize / 2, my - 10, 0xFF70E8FF);
            graphics.drawCenteredString(mc.font, "S", mx + mapSize / 2, my + mapSize + 3, 0xFFA0B4C8);
            graphics.drawString(mc.font, "W", mx - 9, my + mapSize / 2 - 4, 0xFFA0B4C8);
            graphics.drawString(mc.font, "E", mx + mapSize + 4, my + mapSize / 2 - 4, 0xFFA0B4C8);

            // Player center marker + facing indicator
            int cx = mx + mapSize / 2;
            int cy = my + mapSize / 2;
            double yawRad = Math.toRadians(mc.player.getYRot());
            int tipX = cx - (int) Math.round(Math.sin(yawRad) * 5.0);
            int tipY = cy + (int) Math.round(Math.cos(yawRad) * 5.0);
            graphics.fill(tipX - 1, tipY - 1, tipX + 1, tipY + 1, 0xFFFFFFFF);
            graphics.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFF000000);
            graphics.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFF4444);

            // Coords & nearest detected feature below compass
            int infoY = my + mapSize + 13;
            graphics.drawCenteredString(mc.font, px + ", " + py + ", " + pz, mx + mapSize / 2, infoY, 0xFFE6F7FF);
            if (nearestLabel != null) {
                graphics.drawCenteredString(mc.font, nearestLabel, mx + mapSize / 2, infoY + 10, 0xFFFFE082);
            }
        }
    }
}
