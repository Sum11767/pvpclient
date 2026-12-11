package com.example.pvpclient.gui;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class PvPExtraOptionsScreen extends Screen {
    private final Screen parent;

    public PvPExtraOptionsScreen(Screen parent) {
        super(Component.literal("PVPCLIENT // EXTRA FEATURES"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ModConfig cfg = ModConfig.INSTANCE;
        int cx = this.width / 2;
        int y = 34;

        addToggle(cx - 165, y, "Toggle Sprint", cfg.toggleSprint, v -> cfg.toggleSprint = v);
        addToggle(cx + 5, y, "Show Hitboxes", cfg.showHitboxes, v -> cfg.showHitboxes = v);
        y += 22;

        addToggle(cx - 165, y, "Force Crit FX", cfg.forceCritParticles, v -> cfg.forceCritParticles = v);
        addToggle(cx + 5, y, "Potion Timers HUD", cfg.potionTimers, v -> cfg.potionTimers = v);
        y += 22;

        addToggle(cx - 165, y, "Low-Armor Alert", cfg.lowArmorAlert, v -> cfg.lowArmorAlert = v);
        addToggle(cx + 5, y, "Low Shield/Totem", cfg.lowShield, v -> cfg.lowShield = v);
        y += 22;

        addToggle(cx - 165, y, "Custom Crosshair", cfg.customCrosshair, v -> cfg.customCrosshair = v);
        addToggle(cx + 5, y, "Freelook (360°)", cfg.freelook, v -> cfg.freelook = v);
        y += 22;

        addToggle(cx - 165, y, "Death Coords", cfg.deathCoords, v -> cfg.deathCoords = v);
        addToggle(cx + 5, y, "Minimap HUD", cfg.minimapEnabled, v -> cfg.minimapEnabled = v);
        y += 22;

        addToggle(cx - 165, y, "FPS Boost+ (1% Low)", cfg.fastChunkAnimations, v -> cfg.fastChunkAnimations = v);
        addToggle(cx + 5, y, "Sharp Mipmap FX", cfg.sharpMipmapQuality, v -> cfg.sharpMipmapQuality = v);

        this.addRenderableWidget(Button.builder(Component.literal("Done"), btn -> {
            ModConfig.save();
            if (this.minecraft != null) this.minecraft.setScreen(this.parent);
        }).bounds(cx - 100, this.height - 28, 200, 20).build());
    }

    private void addToggle(int x, int y, String label, boolean initial, java.util.function.Consumer<Boolean> setter) {
        final boolean[] state = { initial };
        this.addRenderableWidget(Button.builder(
            Component.literal(label + ": " + (state[0] ? "ON" : "OFF")),
            btn -> {
                state[0] = !state[0];
                setter.accept(state[0]);
                ModConfig.save();
                btn.setMessage(Component.literal(label + ": " + (state[0] ? "ON" : "OFF")));
            }
        ).bounds(x, y, 160, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 14, 0x00FFFF);
    }
}
