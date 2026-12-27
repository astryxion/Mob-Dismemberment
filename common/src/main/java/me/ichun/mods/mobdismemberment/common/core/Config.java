package me.ichun.mods.mobdismemberment.common.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Shared client config accessors. Loaders install a backend that reads JSON (Fabric)
 * or NeoForge's client config spec.
 */
public final class Config {
    private static ConfigBackend backend = new Defaults();

    private Config() {
    }

    public static void setBackend(ConfigBackend configBackend) {
        backend = configBackend == null ? new Defaults() : configBackend;
    }

    public static int getGibTime() {
        return backend.getGibTime();
    }

    public static int getGibGroundTime() {
        return backend.getGibGroundTime();
    }

    public static boolean getBlood() {
        return backend.getBlood();
    }

    public static int getBloodCount() {
        return backend.getBloodCount();
    }

    public static boolean getGreenBlood() {
        return backend.getGreenBlood();
    }

    public static boolean getGibPushing() {
        return backend.getGibPushing();
    }

    public static String getMobBlacklistRaw() {
        return backend.getMobBlacklistRaw();
    }

    /**
     * Parsed blacklist IDs from {@link #getMobBlacklistRaw()} (lowercase, trimmed, empty entries dropped).
     * Surrounding quotes on entries are stripped so edits like {@code "minecraft:zombie"} still match.
     */
    public static List<String> getMobBlacklist() {
        String raw = getMobBlacklistRaw();
        List<String> result = new ArrayList<>();
        if (raw == null || raw.isBlank() || "none".equalsIgnoreCase(raw.trim()) || "[]".equals(raw.trim())) {
            return result;
        }
        for (String part : raw.split(",")) {
            String id = part.trim().toLowerCase(Locale.ROOT);
            if (id.length() >= 2
                    && ((id.startsWith("\"") && id.endsWith("\"")) || (id.startsWith("'") && id.endsWith("'")))) {
                id = id.substring(1, id.length() - 1).trim();
            }
            if (!id.isEmpty()) {
                result.add(id);
            }
        }
        return result;
    }

    public interface ConfigBackend {
        int getGibTime();

        int getGibGroundTime();

        boolean getBlood();

        int getBloodCount();

        boolean getGreenBlood();

        boolean getGibPushing();

        String getMobBlacklistRaw();
    }

    private static final class Defaults implements ConfigBackend {
        @Override
        public int getGibTime() {
            return 1000;
        }

        @Override
        public int getGibGroundTime() {
            return 100;
        }

        @Override
        public boolean getBlood() {
            return true;
        }

        @Override
        public int getBloodCount() {
            return 100;
        }

        @Override
        public boolean getGreenBlood() {
            return false;
        }

        @Override
        public boolean getGibPushing() {
            return true;
        }

        @Override
        public String getMobBlacklistRaw() {
            return "";
        }
    }
}
