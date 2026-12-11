package com.example.pvpclient.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "pvpclient.json");

    public static ModConfig INSTANCE = new ModConfig();

    public boolean toggleSprint = true;
    public boolean toggleSneak = false;
    public boolean targetCrosshair = false;
    public boolean noHurtCam = false;
    public boolean zoomEnabled = true;
    public boolean showTotemAnimation = true;

    public boolean fullbright = true;
    public boolean removeFog = true;
    public boolean noRain = true;
    public boolean shulkerPreview = true;
    public int clientTimeMode = 0;

    public boolean fastMath = true;
    public boolean entityCulling = true;
    public boolean minimalParticles = false;
    public boolean cullBlockEntities = false;

    public boolean hudEnabled = true;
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

    public float fireHeight = 0.35f;
    public float shieldScale = 0.65f;
    public float crosshairScale = 1.0f;

    public int fpsX = 6, fpsY = 6;
    public int cpsX = 6, cpsY = 23;
    public int pingX = 6, pingY = 40;
    public int coordsX = 6, coordsY = 57;
    public int totemX = 6, totemY = 74;
    public int sprintX = 6, sprintY = 95;
    public int reachX = 6, reachY = 112;
    public int comboX = 6, comboY = 129;
    public int consumablesX = 6, consumablesY = 146;
    public int potionX = 6, potionY = 166;
    public int armorX = 6, armorY = 215;
    public int keystrokesX = 6, keystrokesY = 290;

    public static void load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                if (loaded != null) {
                    INSTANCE = loaded;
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
