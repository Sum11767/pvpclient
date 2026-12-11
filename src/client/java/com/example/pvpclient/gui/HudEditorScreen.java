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
        this.addRenderableWidget(Button.builder(Component.literal("Reset Layout & Size"), btn -> {
            ModConfig c = ModConfig.INSTANCE;
            c.hudScale = 0.85f;
            c.fpsX = 5; c.fpsY = 5;
            c.cpsX = 5; c.cpsY = 19;
            c.pingX = 5; c.pingY = 33;
            c.coordsX = 5; c.coordsY = 47;
            c.totemX = 5; c.totemY = 61;
            c.sprintX = 5; c.sprintY = 78;
            c.reachX = 5; c.reachY = 92;
            c.comboX = 5; c.comboY = 106;
            c.consumablesX = 5; c.consumablesY = 120;
            c.potionX = 5; c.potionY = 138;
            c.armorX = 5; c.armorY = 180;
            c.keystrokesX = 5; c.keystrokesY = 242;
            ModConfig.save();
        }).bounds(this.width / 2 - 125, this.height - 26, 120, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Save & Back"), btn -> {
            ModConfig.save();
            if (this.minecraft != null) this.minecraft.setScreen(this.parent);
        }).bounds(this.width / 2 + 5, this.height - 26, 120, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        PvPHudRenderer.render(g, true);
        ModConfig c = ModConfig.INSTANCE;
        g.drawCenteredString(this.font, String.format("Drag boxes to move | Scroll wheel to resize (%.2fx)", c.hudScale), this.width / 2, 8, 0xFF55FFFF);

        float s = Math.max(0.45f, Math.min(1.6f, c.hudScale));
        g.pose().pushMatrix();
        g.pose().scale(s, s);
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
        g.pose().popMatrix();
    }

    private void drawBoxOutline(GuiGraphics g, int x, int y, int w, int h) {
        int col = 0xAA55FFFF;
        g.fill(x - 1, y - 1, x + w + 1, y, col);
        g.fill(x - 1, y + h, x + w + 1, y + h + 1, col);
        g.fill(x - 1, y, x, y + h, col);
        g.fill(x + w, y, x + w + 1, y + h, col);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        ModConfig c = ModConfig.INSTANCE;
        float delta = scrollY > 0 ? 0.05f : -0.05f;
        c.hudScale = Math.max(0.45f, Math.min(1.60f, Math.round((c.hudScale + delta) * 20f) / 20f));
        ModConfig.save();
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            ModConfig c = ModConfig.INSTANCE;
            float s = Math.max(0.45f, Math.min(1.6f, c.hudScale));
            int mx = (int) (event.x() / s);
            int my = (int) (event.y() / s);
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
            ModConfig c = ModConfig.INSTANCE;
            float s = Math.max(0.45f, Math.min(1.6f, c.hudScale));
            int maxW = (int) (this.width / s) - 20;
            int maxH = (int) (this.height / s) - 14;
            int nx = Math.max(0, Math.min(maxW, (int) (event.x() / s) - dragOffsetX));
            int ny = Math.max(0, Math.min(maxH, (int) (event.y() / s) - dragOffsetY));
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
