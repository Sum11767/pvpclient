package com.example.pvpclient.gui;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class PvPClickGuiScreen extends Screen {
    private int activeTab = 0;

    public PvPClickGuiScreen() {
        super(Component.literal("PvP Client Settings"));
    }

    @Override
    protected void init() {
        this.addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
            net.minecraft.network.chat.Component.literal("⚙ Extra Features"),
            btn -> { if (this.minecraft != null) this.minecraft.setScreen(new com.example.pvpclient.gui.PvPExtraOptionsScreen(this)); }
        ).bounds(this.width - 120, 8, 112, 20).build());
        ModConfig cfg = ModConfig.INSTANCE;
        int centerX = this.width / 2;
        int rowStep = this.height < 260 ? 19 : 21;

        this.addRenderableWidget(Button.builder(Component.literal(activeTab == 0 ? "[Combat]" : "Combat"), btn -> {
            activeTab = 0;
            this.rebuildWidgets();
        }).bounds(centerX - 155, 12, 100, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal(activeTab == 1 ? "[Visuals]" : "Visuals"), btn -> {
            activeTab = 1;
            this.rebuildWidgets();
        }).bounds(centerX - 50, 12, 100, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal(activeTab == 2 ? "[HUD]" : "HUD"), btn -> {
            activeTab = 2;
            this.rebuildWidgets();
        }).bounds(centerX + 55, 12, 100, 18).build());

        int col1 = centerX - 155;
        int col2 = centerX + 5;
        int y = 36;

        if (activeTab == 0) {
            addToggle(col1, y, "Toggle Sprint", () -> cfg.toggleSprint, v -> cfg.toggleSprint = v);
            addToggle(col2, y, "Toggle Sneak", () -> cfg.toggleSneak, v -> cfg.toggleSneak = v);
            y += rowStep;
            addToggle(col1, y, "Red Hitbox Crosshair", () -> cfg.targetCrosshair, v -> cfg.targetCrosshair = v);
            addToggle(col2, y, "No Hurt Cam", () -> cfg.noHurtCam, v -> cfg.noHurtCam = v);
            y += rowStep;
            addToggle(col1, y, "C-Key Zoom", () -> cfg.zoomEnabled, v -> cfg.zoomEnabled = v);
            addToggle(col2, y, "Totem Pop Anim", () -> cfg.showTotemAnimation, v -> cfg.showTotemAnimation = v);
            y += rowStep + 4;

            int sliderX = centerX - 100;
            addSlider(sliderX, y, "Crosshair Scale", 0.3f, 2.5f, cfg.crosshairScale, v -> cfg.crosshairScale = v);
            y += rowStep;
            addSlider(sliderX, y, "Shield Scale", 0.3f, 1.2f, cfg.shieldScale, v -> cfg.shieldScale = v);
        } else if (activeTab == 1) {
            addToggle(col1, y, "Fullbright", () -> cfg.fullbright, v -> cfg.fullbright = v);
            addToggle(col2, y, "Remove Fog", () -> cfg.removeFog, v -> cfg.removeFog = v);
            y += rowStep;
            addToggle(col1, y, "No Rain", () -> cfg.noRain, v -> cfg.noRain = v);
            addToggle(col2, y, "Shulker Preview", () -> cfg.shulkerPreview, v -> cfg.shulkerPreview = v);
            y += rowStep;
            this.addRenderableWidget(Button.builder(timeModeText(cfg.clientTimeMode), btn -> {
                cfg.clientTimeMode = (cfg.clientTimeMode + 1) % 4;
                ModConfig.save();
                btn.setMessage(timeModeText(cfg.clientTimeMode));
            }).bounds(col1, y, 310, 18).build());
            y += rowStep + 4;

            int sliderX = centerX - 100;
            addSlider(sliderX, y, "Fire Height", 0.0f, 1.0f, cfg.fireHeight, v -> cfg.fireHeight = v);
        } else {
            addToggle(col1, y, "HUD Master", () -> cfg.hudEnabled, v -> cfg.hudEnabled = v);
            addToggle(col2, y, "Show FPS", () -> cfg.showFps, v -> cfg.showFps = v);
            y += rowStep;
            addToggle(col1, y, "Show CPS", () -> cfg.showCps, v -> cfg.showCps = v);
            addToggle(col2, y, "Show Ping", () -> cfg.showPing, v -> cfg.showPing = v);
            y += rowStep;
            addToggle(col1, y, "Show Coords", () -> cfg.showCoords, v -> cfg.showCoords = v);
            addToggle(col2, y, "Keystrokes", () -> cfg.showKeystrokes, v -> cfg.showKeystrokes = v);
            y += rowStep;
            addToggle(col1, y, "Show Armor", () -> cfg.showArmor, v -> cfg.showArmor = v);
            addToggle(col2, y, "Totem Count", () -> cfg.showTotemCount, v -> cfg.showTotemCount = v);
            y += rowStep;
            addToggle(col1, y, "Potion HUD", () -> cfg.showPotionEffects, v -> cfg.showPotionEffects = v);
            addToggle(col2, y, "Sprint HUD", () -> cfg.showSprintHud, v -> cfg.showSprintHud = v);
            y += rowStep;
            addToggle(col1, y, "Reach Display", () -> cfg.showReach, v -> cfg.showReach = v);
            addToggle(col2, y, "Combo Counter", () -> cfg.showCombo, v -> cfg.showCombo = v);
            y += rowStep;
            addToggle(col1, y, "Pearl/Gapple/XP", () -> cfg.showConsumables, v -> cfg.showConsumables = v);
            addSlider(col2, y, "HUD Size", 0.45f, 1.60f, cfg.hudScale, v -> cfg.hudScale = v);
        }

        int footerY = this.height - 24;
        this.addRenderableWidget(Button.builder(Component.literal("Edit HUD Positions"), btn -> {
            if (this.minecraft != null) this.minecraft.setScreen(new HudEditorScreen(this));
        }).bounds(centerX - 155, footerY, 150, 18).build());

        this.addRenderableWidget(Button.builder(Component.literal("Done"), btn -> this.onClose())
                .bounds(centerX + 5, footerY, 150, 18)
                .build());
    }

    private Component timeModeText(int mode) {
        String label = switch (mode) {
            case 1 -> "Day";
            case 2 -> "Sunset";
            case 3 -> "Midnight";
            default -> "OFF (Server)";
        };
        return Component.literal("Client Time: " + label);
    }

    private void addToggle(int x, int y, String label, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        this.addRenderableWidget(Button.builder(toggleText(label, getter.get()), btn -> {
            boolean next = !getter.get();
            setter.accept(next);
            ModConfig.save();
            btn.setMessage(toggleText(label, next));
        }).bounds(x, y, 150, 18).build());
    }

    private Component toggleText(String label, boolean on) {
        return Component.literal(label + ": " + (on ? "ON" : "OFF"));
    }

    private void addSlider(int x, int y, String label, float min, float max, float current, Consumer<Float> setter) {
        double norm = Math.max(0.0, Math.min(1.0, (current - min) / (max - min)));
        this.addRenderableWidget(new AbstractSliderButton(x, y, 150, 18, Component.empty(), norm) {
            { updateMessage(); }

            @Override
            protected void updateMessage() {
                float val = min + (float) this.value * (max - min);
                setMessage(Component.literal(String.format("%s: %.2f", label, val)));
            }

            @Override
            protected void applyValue() {
                float val = min + (float) this.value * (max - min);
                setter.accept(val);
                ModConfig.save();
            }
        });
    }

    @Override
    public void removed() {
        ModConfig.save();
        super.removed();
    }
}
