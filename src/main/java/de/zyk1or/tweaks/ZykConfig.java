package de.zyk1or.tweaks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ZykConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zyk1or-tweaks.json");
    private static final int[] PALETTE = {
            0xFF9855F7, 0xFF35C9C9, 0xFF4D8DFF, 0xFFFF8A3D,
            0xFF55C878, 0xFFFF5C87, 0xFFE0C34D, 0xFFFFFFFF,
            0xFFFF4B4B, 0xFF4BE0A1, 0xFF6C7CFF, 0xFFFF69C9
    };

    public static boolean enabled = true;
    public static boolean autoObsidian = true;
    public static boolean autoCrystal = true;
    public static boolean secondCrystal = true;
    public static int hotkey = 67; // C
    public static int menuKey = 344; // Right Shift
    public static int firstCrystalDelay = 1;
    public static int secondCrystalDelay = 2;
    public static int serverRetryTicks = 12;
    public static float speed = 1.0f;
    public static int accent = 0xFF9855F7;
    public static int background = 0xF0101018;
    public static int border = 0xFF5C477C;
    public static int text = 0xFFFFFFFF;
    public static int highlight = 0xFFB58BFF;

    private ZykConfig() {}

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            Data d = GSON.fromJson(Files.readString(FILE), Data.class);
            if (d == null) return;
            enabled = d.enabled;
            autoObsidian = d.autoObsidian;
            autoCrystal = d.autoCrystal;
            secondCrystal = d.secondCrystal;
            hotkey = clamp(d.hotkey, 32, 348);
            menuKey = clamp(d.menuKey, 32, 348);
            firstCrystalDelay = clamp(d.firstCrystalDelay, 1, 5);
            secondCrystalDelay = clamp(d.secondCrystalDelay, 1, 12);
            serverRetryTicks = clamp(d.serverRetryTicks, 3, 30);
            speed = Math.max(0.5f, Math.min(2.0f, d.speed));
            accent = d.accent;
            background = d.background;
            border = d.border;
            text = d.text;
            highlight = d.highlight;
        } catch (Exception e) {
            System.err.println("[Zyk1or Tweaks] Config konnte nicht geladen werden: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Data d = new Data();
            d.enabled = enabled;
            d.autoObsidian = autoObsidian;
            d.autoCrystal = autoCrystal;
            d.secondCrystal = secondCrystal;
            d.hotkey = hotkey;
            d.menuKey = menuKey;
            d.firstCrystalDelay = firstCrystalDelay;
            d.secondCrystalDelay = secondCrystalDelay;
            d.serverRetryTicks = serverRetryTicks;
            d.speed = speed;
            d.accent = accent;
            d.background = background;
            d.border = border;
            d.text = text;
            d.highlight = highlight;
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(d));
        } catch (Exception e) {
            System.err.println("[Zyk1or Tweaks] Config konnte nicht gespeichert werden: " + e.getMessage());
        }
    }

    /** Converts the speed multiplier into the configured server-tick spacing. */
    public static int delayTicks() {
        return Math.max(1, Math.round(secondCrystalDelay / speed));
    }

    public static int nextColor(int current) {
        for (int i = 0; i < PALETTE.length; i++) {
            if (PALETTE[i] == current) return PALETTE[(i + 1) % PALETTE.length];
        }
        return PALETTE[0];
    }

    public static void resetColors() {
        accent = 0xFF9855F7;
        background = 0xF0101018;
        border = 0xFF5C477C;
        text = 0xFFFFFFFF;
        highlight = 0xFFB58BFF;
    }

    public static void resetAll() {
        enabled = true;
        autoObsidian = true;
        autoCrystal = true;
        secondCrystal = true;
        hotkey = 67;
        menuKey = 344;
        firstCrystalDelay = 1;
        secondCrystalDelay = 2;
        serverRetryTicks = 12;
        speed = 1.0f;
        resetColors();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static class Data {
        boolean enabled = true;
        boolean autoObsidian = true;
        boolean autoCrystal = true;
        boolean secondCrystal = true;
        int hotkey = 67;
        int menuKey = 344;
        int firstCrystalDelay = 1;
        int secondCrystalDelay = 2;
        int serverRetryTicks = 12;
        float speed = 1.0f;
        int accent = 0xFF9855F7;
        int background = 0xF0101018;
        int border = 0xFF5C477C;
        int text = 0xFFFFFFFF;
        int highlight = 0xFFB58BFF;
    }
}
