package com.example.pvpclient.gui;

import com.example.pvpclient.config.ModConfig;
import com.example.pvpclient.hud.PvPHudRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditorScreen extends Screen {
    private final Screen parent;
    private String dragging = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("Drag HUD Elements"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.addRenderableWidget(Button.builder(Component.literal("Reset Positions"), btn -> {
            ModConfig c = ModConfig.INSTANCE;
            c.fpsX = 6; c.fpsY = 6;
            c.cpsX = 6; c.cpsY = 23;
            c.pingX = 6; c.pingY = 40;
            c.coordsX = 6; c.coordsY = 57;
            c.totemX = 6; c.totemY = 74;
            c.sprintX = 6; c.sprintY = 95;
            c.reachX = 6; c.reachY = 112;
            c.comboX = 6; c.comboY = 129;
            c.consumablesX = 6; c.consumablesY = 146;
            c.potionX = 6; c.potionY = 166;
            c.armorX = 6; c.armorY = 215;
            c.keystrokesX = 6; c.keystrokesY = 290;
            ModConfig.save();
        }).bounds(this.width / 2 - 115, this.height - 28, 110, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Save & Back"), btn -> {
            ModConfig.save();
            if (this.minecraft != null) this.minecraft.setScreen(this.parent);
        }).bounds(this.width / 2 + 5, this.height - 28, 110, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        PvPHudRenderer.render(g, true);
        g.drawCenteredString(this.font, "Click and drag any enabled HUD box to move it", this.width / 2, 10, 0xFF55FFFF);

        ModConfig c = ModConfig.INSTANCE;
        if (c.showFps) drawBoxOutline(g, c.fpsX, c.fpsY, 56, 14);
        if (c.showCps) drawBoxOutline(g, c.cpsX, c.cpsY, 66, 14);
        if (c.showPing) drawBoxOutline(g, c.pingX, c.pingY, 66, 14);
        if (c.showCoords) drawBoxOutline(g, c.coordsX, c.coordsY, 110, 14);
        if (c.showTotemCount) drawBoxOutline(g, c.totemX, c.totemY, 44, 18);
        if (c.showSprintHud && (c.toggleSprint || c.toggleSneak)) drawBoxOutline(g, c.sprintX, c.sprintY, 112, 14);
        if (c.showReach) drawBoxOutline(g, c.reachX, c.reachY, 76, 14);
        if (c.showCombo) drawBoxOutline(g, c.comboX, c.comboY, 56, 14);
        if (c.showConsumables) drawBoxOutline(g, c.consumablesX, c.consumablesY, 114, 18);
        if (c.showPotionEffects) drawBoxOutline(g, c.potionX, c.potionY, 82, 42);
        if (c.showArmor) drawBoxOutline(g, c.armorX, c.armorY, 76, 68);
        if (c.showKeystrokes) drawBoxOutline(g, c.keystrokesX, c.keystrokesY, 64, 76);
    }

    private void drawBoxOutline(GuiGraphics g, int x, int y, int w, int h) {
        int col = 0xAA55FFFF;
        g.fill(x - 1, y - 1, x + w + 1, y, col);
        g.fill(x - 1, y + h, x + w + 1, y + h + 1, col);
        g.fill(x - 1, y, x, y + h, col);
        g.fill(x + w, y, x + w + 1, y + h, col);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            int mx = (int) event.x();
            int my = (int) event.y();
            ModConfig c = ModConfig.INSTANCE;
            if (c.showKeystrokes && hit(mx, my, c.keystrokesX, c.keystrokesY, 64, 76)) return startDrag("keystrokes", mx, my, c.keystrokesX, c.keystrokesY);
            if (c.showArmor && hit(mx, my, c.armorX, c.armorY, 76, 68)) return startDrag("armor", mx, my, c.armorX, c.armorY);
            if (c.showPotionEffects && hit(mx, my, c.potionX, c.potionY, 82, 42)) return startDrag("potion", mx, my, c.potionX, c.potionY);
            if (c.showConsumables && hit(mx, my, c.consumablesX, c.consumablesY, 114, 18)) return startDrag("consumables", mx, my, c.consumablesX, c.consumablesY);
            if (c.showCombo && hit(mx, my, c.comboX, c.comboY, 56, 14)) return startDrag("combo", mx, my, c.comboX, c.comboY);
            if (c.showReach && hit(mx, my, c.reachX, c.reachY, 76, 14)) return startDrag("reach", mx, my, c.reachX, c.reachY);
            if (c.showSprintHud && (c.toggleSprint || c.toggleSneak) && hit(mx, my, c.sprintX, c.sprintY, 112, 14)) return startDrag("sprint", mx, my, c.sprintX, c.sprintY);
            if (c.showTotemCount && hit(mx, my, c.totemX, c.totemY, 44, 18)) return startDrag("totem", mx, my, c.totemX, c.totemY);
            if (c.showCoords && hit(mx, my, c.coordsX, c.coordsY, 110, 14)) return startDrag("coords", mx, my, c.coordsX, c.coordsY);
            if (c.showPing && hit(mx, my, c.pingX, c.pingY, 66, 14)) return startDrag("ping", mx, my, c.pingX, c.pingY);
            if (c.showCps && hit(mx, my, c.cpsX, c.cpsY, 66, 14)) return startDrag("cps", mx, my, c.cpsX, c.cpsY);
            if (c.showFps && hit(mx, my, c.fpsX, c.fpsY, 56, 14)) return startDrag("fps", mx, my, c.fpsX, c.fpsY);
        }
        return super.mouseClicked(event, doubleClick);
    }

    private boolean hit(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private boolean startDrag(String id, int mx, int my, int x, int y) {
        this.dragging = id;
        this.dragOffsetX = mx - x;
        this.dragOffsetY = my - y;
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (this.dragging != null && event.button() == 0) {
            int nx = Math.max(0, Math.min(this.width - 20, (int) event.x() - dragOffsetX));
            int ny = Math.max(0, Math.min(this.height - 14, (int) event.y() - dragOffsetY));
            ModConfig c = ModConfig.INSTANCE;
            switch (this.dragging) {
                case "fps" -> { c.fpsX = nx; c.fpsY = ny; }
                case "cps" -> { c.cpsX = nx; c.cpsY = ny; }
                case "ping" -> { c.pingX = nx; c.pingY = ny; }
                case "coords" -> { c.coordsX = nx; c.coordsY = ny; }
                case "totem" -> { c.totemX = nx; c.totemY = ny; }
                case "sprint" -> { c.sprintX = nx; c.sprintY = ny; }
                case "reach" -> { c.reachX = nx; c.reachY = ny; }
                case "combo" -> { c.comboX = nx; c.comboY = ny; }
                case "consumables" -> { c.consumablesX = nx; c.consumablesY = ny; }
                case "potion" -> { c.potionX = nx; c.potionY = ny; }
                case "armor" -> { c.armorX = nx; c.armorY = ny; }
                case "keystrokes" -> { c.keystrokesX = nx; c.keystrokesY = ny; }
            }
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.dragging != null) {
            this.dragging = null;
            ModConfig.save();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void removed() {
        ModConfig.save();
        super.removed();
    }
}
