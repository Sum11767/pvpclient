package com.example.pvpclient.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ModConfig {
    public boolean minimapEnabled = true;
    public boolean fastChunkAnimations = true;
    public boolean sharpMipmapQuality = true;
    public boolean potionTimers = true;
    public boolean lowArmorAlert = true;
    public boolean lowShield = true;
    public boolean customCrosshair = false;
    public boolean freelook = true;
    public boolean deathCoords = true;
    public boolean showHitboxes = false;
    public boolean forceCritParticles = true;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "pvpclient.json");

    public static ModConfig INSTANCE = new ModConfig();

    // Combat & Movement Toggles
    public boolean toggleSprint = true;
    public boolean toggleSneak = false;
    public boolean targetCrosshair = false;
    public boolean noHurtCam = false;
    public boolean zoomEnabled = true;
    public boolean showTotemAnimation = true;

    // Visual & QoL Toggles
    public boolean fullbright = true;
    public boolean removeFog = true;
    public boolean noRain = true;
    public boolean shulkerPreview = true;
    public int clientTimeMode = 0;

    // Performance Boost Toggles (Options -> Video Settings)
    public boolean fastMath = true;
    public boolean entityCulling = true;
    public boolean minimalParticles = false;
    public boolean unfocusedFpsCap = true;
    public boolean ambientParticleFilter = true;
    public boolean cullBlockEntities = false;

    // HUD Toggles & Global HUD Scale
    public boolean hudEnabled = true;
    public float hudScale = 0.85f;
    public boolean showFps = true;
    public boolean showCps = true;
    public boolean showArmor = true;
    public boolean showTotemCount = true;
    public boolean showPotionEffects = true;
    public boolean showKeystrokes = false;
    public boolean showPing = true;
    public boolean showCoords = true;
    public boolean showSprintHud = true;
    public boolean showReach = false;
    public boolean showCombo = false;
    public boolean showConsumables = false;

    // Sliders
    public float fireHeight = 0.35f;
    public float shieldScale = 0.65f;
    public float crosshairScale = 1.0f;

    // Compact Default HUD Positions (fit cleanly on any screen)
    public int fpsX = 5, fpsY = 5;
    public int cpsX = 5, cpsY = 19;
    public int pingX = 5, pingY = 33;
    public int coordsX = 5, coordsY = 47;
    public int totemX = 5, totemY = 61;
    public int sprintX = 5, sprintY = 78;
    public int reachX = 5, reachY = 92;
    public int comboX = 5, comboY = 106;
    public int consumablesX = 5, consumablesY = 120;
    public int potionX = 5, potionY = 138;
    public int armorX = 5, armorY = 180;
    public int keystrokesX = 5, keystrokesY = 242;

    public static void load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                if (loaded != null) {
                    INSTANCE = loaded;
                    if (INSTANCE.hudScale < 0.4f || INSTANCE.hudScale > 2.0f) {
                        INSTANCE.hudScale = 0.85f;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        save();
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(INSTANCE, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
