package com.autotelly;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Tiny JSON config (config/autotelly.json). The activation key itself is stored by Minecraft's options. */
public final class AutoTellyConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("autotelly.json");
    private static AutoTellyConfig instance = new AutoTellyConfig();

    public boolean hudEnabled = true;
    public int hudX = 6;
    public int hudY = 6;

    public static AutoTellyConfig get() { return instance; }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                AutoTellyConfig loaded = GSON.fromJson(Files.readString(FILE), AutoTellyConfig.class);
                if (loaded != null) instance = loaded;
            } else {
                save();
            }
        } catch (Exception e) {
            System.err.println("[AutoTelly] Could not read config, using defaults: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException e) {
            System.err.println("[AutoTelly] Could not save config: " + e);
        }
    }
}
