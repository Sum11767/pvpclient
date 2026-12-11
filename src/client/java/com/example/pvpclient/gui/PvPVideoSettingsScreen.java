package com.example.pvpclient.gui;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class PvPVideoSettingsScreen extends Screen {
    private final Screen parent;
    private final Options options;
    private int page = 0;

    public PvPVideoSettingsScreen(Screen parent, Options options) {
        super(Component.literal("PvP Client Video Settings"));
        this.parent = parent;
        this.options = options;
    }

    @Override
    protected void init() {
        ModConfig cfg = ModConfig.INSTANCE;
        int cx = this.width / 2;

        // Distinct Cyan/Obsidian Top Navigation Pills (unlike Sodium's green sidebar)
        this.addRenderableWidget(Button.builder(
                Component.literal(page == 0 ? "◆ Engine & FPS Boosts" : "Engine & FPS Boosts"),
                btn -> { page = 0; this.rebuildWidgets(); }
        ).bounds(cx - 165, 34, 160, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal(page == 1 ? "◆ Display & Quality" : "Display & Quality"),
                btn -> { page = 1; this.rebuildWidgets(); }
        ).bounds(cx + 5, 34, 160, 20).build());

        int leftX = cx - 165;
        int rightX = cx + 5;
        int y = 66;

        if (page == 0) {
            addCustomToggle(leftX, y, "Fast Trig Math", () -> cfg.fastMath, v -> cfg.fastMath = v);
            addCustomToggle(rightX, y, "Entity Culling", () -> cfg.entityCulling, v -> cfg.entityCulling = v);
            y += 24;
            addCustomToggle(leftX, y, "Minimal Particles", () -> cfg.minimalParticles, v -> cfg.minimalParticles = v);
            addCustomToggle(rightX, y, "Cull Distant Blocks", () -> cfg.cullBlockEntities, v -> cfg.cullBlockEntities = v);
            y += 28;

            this.addRenderableWidget(options.renderDistance().createButton(options, leftX, y, 160));
            this.addRenderableWidget(options.simulationDistance().createButton(options, rightX, y, 160));
            y += 24;
            this.addRenderableWidget(options.framerateLimit().createButton(options, leftX, y, 160));
            this.addRenderableWidget(options.enableVsync().createButton(options, rightX, y, 160));
        } else {
            this.addRenderableWidget(options.fullscreen().createButton(options, leftX, y, 160));
            this.addRenderableWidget(options.entityShadows().createButton(options, rightX, y, 160));
            y += 24;
            this.addRenderableWidget(options.bobView().createButton(options, leftX, y, 160));
            this.addRenderableWidget(options.particles().createButton(options, rightX, y, 160));
            y += 24;
            this.addRenderableWidget(options.gamma().createButton(options, leftX, y, 160));
            this.addRenderableWidget(options.mipmapLevels().createButton(options, rightX, y, 160));
            y += 24;
            this.addRenderableWidget(options.guiScale().createButton(options, leftX, y, 330));
        }

        this.addRenderableWidget(Button.builder(Component.literal("Unfocused FPS: " + (cfg.unfocusedFpsCap ? "15 FPS" : "OFF")), btn -> {
            cfg.unfocusedFpsCap = !cfg.unfocusedFpsCap;
            ModConfig.save();
            btn.setMessage(Component.literal("Unfocused FPS: " + (cfg.unfocusedFpsCap ? "15 FPS" : "OFF")));
        }).bounds(cx - 165, this.height - 76, 162, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Ambient FX Filter: " + (cfg.ambientParticleFilter ? "ON" : "OFF")), btn -> {
            cfg.ambientParticleFilter = !cfg.ambientParticleFilter;
            ModConfig.save();
            btn.setMessage(Component.literal("Ambient FX Filter: " + (cfg.ambientParticleFilter ? "ON" : "OFF")));
        }).bounds(cx + 3, this.height - 76, 162, 20).build());

        int footerY = this.height - 28;
        this.addRenderableWidget(Button.builder(Component.literal("Vanilla Video Menu..."), btn -> {
            if (this.minecraft != null) {
                this.minecraft.setScreen(new VideoSettingsScreen(this, this.minecraft, this.options));
            }
        }).bounds(cx - 165, footerY, 160, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Apply & Done"), btn -> this.onClose())
                .bounds(cx + 5, footerY, 160, 20)
                .build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int cx = this.width / 2;
        g.fill(0, 0, this.width, this.height, 0xB8090D14);
        int panelX1 = cx - 178;
        int panelX2 = cx + 178;
        int panelY1 = 10;
        int panelY2 = this.height - 36;
        g.fill(panelX1 - 1, panelY1 - 1, panelX2 + 1, panelY2 + 1, 0xFF28B8D8);
        g.fill(panelX1, panelY1, panelX2, panelY2, 0xE6101622);

        g.drawCenteredString(this.font, "PVPCLIENT // VIDEO & ENGINE SETTINGS", cx, 18, 0xFF4CE8FF);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void addCustomToggle(int x, int y, String label, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        this.addRenderableWidget(Button.builder(
                Component.literal(label + ": " + (getter.get() ? "ON" : "OFF")),
                btn -> {
                    boolean next = !getter.get();
                    setter.accept(next);
                    ModConfig.save();
                    btn.setMessage(Component.literal(label + ": " + (next ? "ON" : "OFF")));
                }
        ).bounds(x, y, 160, 20).build());
    }

    @Override
    public void onClose() {
        ModConfig.save();
        this.options.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
