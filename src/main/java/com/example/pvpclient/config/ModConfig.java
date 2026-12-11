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

    // Toggles
    public boolean fullbright = true;
    public boolean hudEnabled = true;
    public boolean showFps = true;
    public boolean showCps = true;
    public boolean showArmor = true;
    public boolean showTotemCount = true;
    public boolean showPotionEffects = true;
    public boolean showTotemAnimation = true;

    // Sliders
    public float fireHeight = 0.35f;     // 0.0f (hidden) to 1.0f (vanilla)
    public float shieldScale = 0.65f;    // 0.3f (small) to 1.2f (large)
    public float crosshairScale = 1.0f;  // 0.3f (tiny) to 2.5f (large)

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