package me.ichun.mods.mobdismemberment.fabric;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.ichun.mods.mobdismemberment.common.MobDismemberment;
import me.ichun.mods.mobdismemberment.common.core.Config;
import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Client-side configuration persisted as JSON under the game config directory.
 * Defaults and validation mirror the Forge/NeoForge client config definitions.
 */
public final class FabricConfig implements Config.ConfigBackend {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve(MobDismemberment.MOD_ID + "-client.json");

    private static final FabricConfig INSTANCE = new FabricConfig();

    private volatile int gibTime = 1000;
    private volatile int gibGroundTime = 100;
    private volatile boolean blood = true;
    private volatile int bloodCount = 100;
    private volatile boolean greenBlood = false;
    private volatile boolean gibPushing = true;
    private volatile String mobBlacklist = "";

    private FabricConfig() {
    }

    public static void load() {
        Config.setBackend(INSTANCE);
        if (!Files.isRegularFile(CONFIG_PATH)) {
            save();
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            if (root.has("gibTime")) {
                INSTANCE.gibTime = clampInt(root.get("gibTime").getAsInt(), 0, Integer.MAX_VALUE, 1000);
            }
            if (root.has("gibGroundTime")) {
                INSTANCE.gibGroundTime = clampInt(root.get("gibGroundTime").getAsInt(), 0, Integer.MAX_VALUE, 100);
            }
            if (root.has("blood")) {
                INSTANCE.blood = root.get("blood").getAsBoolean();
            }
            if (root.has("bloodCount")) {
                INSTANCE.bloodCount = clampInt(root.get("bloodCount").getAsInt(), 1, 1000, 100);
            }
            if (root.has("greenBlood")) {
                INSTANCE.greenBlood = root.get("greenBlood").getAsBoolean();
            }
            if (root.has("gibPushing")) {
                INSTANCE.gibPushing = root.get("gibPushing").getAsBoolean();
            }
            if (root.has("mobBlacklist")) {
                INSTANCE.mobBlacklist = root.get("mobBlacklist").isJsonNull() ? "" : root.get("mobBlacklist").getAsString();
            } else {
                INSTANCE.mobBlacklist = "";
            }
        } catch (Exception ignored) {
            INSTANCE.gibTime = 1000;
            INSTANCE.gibGroundTime = 100;
            INSTANCE.blood = true;
            INSTANCE.bloodCount = 100;
            INSTANCE.greenBlood = false;
            INSTANCE.gibPushing = true;
            INSTANCE.mobBlacklist = "";
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("_comment", "Client-side configuration for Mob Dismemberment");
        root.addProperty("gibTime", INSTANCE.gibTime);
        root.addProperty("gibGroundTime", INSTANCE.gibGroundTime);
        root.addProperty("blood", INSTANCE.blood);
        root.addProperty("bloodCount", INSTANCE.bloodCount);
        root.addProperty("greenBlood", INSTANCE.greenBlood);
        root.addProperty("gibPushing", INSTANCE.gibPushing);
        root.addProperty("mobBlacklist", INSTANCE.mobBlacklist == null ? "" : INSTANCE.mobBlacklist);
        root.addProperty("_mobBlacklistComment", "Comma-separated entity IDs that should never be dismembered. Example: minecraft:zombie,mutantmonsters:mutant_zombie. Leave empty for none.");

        try {
            Files.createDirectories(CONFIG_PATH.getParent());
        } catch (IOException ignored) {
        }
        try (BufferedWriter writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
            GSON.toJson(root, writer);
        } catch (IOException ignored) {
        }
    }

    private static int clampInt(int value, int min, int max, int fallback) {
        if (value < min || value > max) {
            return fallback;
        }
        return value;
    }

    @Override
    public int getGibTime() {
        return gibTime;
    }

    @Override
    public int getGibGroundTime() {
        return gibGroundTime;
    }

    @Override
    public boolean getBlood() {
        return blood;
    }

    @Override
    public int getBloodCount() {
        return bloodCount;
    }

    @Override
    public boolean getGreenBlood() {
        return greenBlood;
    }

    @Override
    public boolean getGibPushing() {
        return gibPushing;
    }

    @Override
    public String getMobBlacklistRaw() {
        return mobBlacklist == null ? "" : mobBlacklist;
    }
}
