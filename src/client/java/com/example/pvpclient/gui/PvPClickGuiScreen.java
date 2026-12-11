package com.example.pvpclient.gui;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class PvPClickGuiScreen extends Screen {
    public PvPClickGuiScreen() {
        super(Component.literal("PvP Client Settings"));
    }

    @Override
    protected void init() {
        ModConfig cfg = ModConfig.INSTANCE;
        int col1 = this.width / 2 - 155;
        int col2 = this.width / 2 + 5;
        int y = 18;

        addToggle(col1, y, "Fullbright", () -> cfg.fullbright, v -> cfg.fullbright = v);
        addToggle(col2, y, "Remove Fog", () -> cfg.removeFog, v -> cfg.removeFog = v);
        y += 22;
        addToggle(col1, y, "No Rain", () -> cfg.noRain, v -> cfg.noRain = v);
        addToggle(col2, y, "Toggle Sprint", () -> cfg.toggleSprint, v -> cfg.toggleSprint = v);
        y += 22;
        addToggle(col1, y, "Show FPS", () -> cfg.showFps, v -> cfg.showFps = v);
        addToggle(col2, y, "Show CPS", () -> cfg.showCps, v -> cfg.showCps = v);
        y += 22;
        addToggle(col1, y, "Show Ping", () -> cfg.showPing, v -> cfg.showPing = v);
        addToggle(col2, y, "Show Coords", () -> cfg.showCoords, v -> cfg.showCoords = v);
        y += 22;
        addToggle(col1, y, "Keystrokes", () -> cfg.showKeystrokes, v -> cfg.showKeystrokes = v);
        addToggle(col2, y, "Show Armor", () -> cfg.showArmor, v -> cfg.showArmor = v);
        y += 22;
        addToggle(col1, y, "Totem Count", () -> cfg.showTotemCount, v -> cfg.showTotemCount = v);
        addToggle(col2, y, "Potion HUD", () -> cfg.showPotionEffects, v -> cfg.showPotionEffects = v);
        y += 22;
        addToggle(col1, y, "Totem Pop Anim", () -> cfg.showTotemAnimation, v -> cfg.showTotemAnimation = v);
        addToggle(col2, y, "Sprint HUD", () -> cfg.showSprintHud, v -> cfg.showSprintHud = v);
        y += 26;

        int sliderX = this.width / 2 - 100;
        addSlider(sliderX, y, "Fire Height", 0.0f, 1.0f, cfg.fireHeight, v -> cfg.fireHeight = v);
        y += 22;
        addSlider(sliderX, y, "Shield Scale", 0.3f, 1.2f, cfg.shieldScale, v -> cfg.shieldScale = v);
        y += 22;
        addSlider(sliderX, y, "Crosshair Scale", 0.3f, 2.5f, cfg.crosshairScale, v -> cfg.crosshairScale = v);
        y += 26;

        this.addRenderableWidget(Button.builder(Component.literal("Edit HUD Positions"), btn -> {
            if (this.minecraft != null) this.minecraft.setScreen(new HudEditorScreen(this));
        }).bounds(this.width / 2 - 155, y, 150, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Done"), btn -> this.onClose())
                .bounds(this.width / 2 + 5, y, 150, 20)
                .build());
    }

    private void addToggle(int x, int y, String label, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        this.addRenderableWidget(Button.builder(toggleText(label, getter.get()), btn -> {
            boolean next = !getter.get();
            setter.accept(next);
            ModConfig.save();
            btn.setMessage(toggleText(label, next));
        }).bounds(x, y, 150, 20).build());
    }

    private Component toggleText(String label, boolean on) {
        return Component.literal(label + ": " + (on ? "ON" : "OFF"));
    }

    private void addSlider(int x, int y, String label, float min, float max, float current, Consumer<Float> setter) {
        double norm = (current - min) / (max - min);
        this.addRenderableWidget(new AbstractSliderButton(x, y, 200, 20, Component.empty(), norm) {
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
