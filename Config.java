package dev.highlighter;

import com.google.gson.Gson;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Mth;

public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("highlighter.json");
    public static Config INSTANCE = load();

    public boolean enabled = false;
    public boolean aurora = true;          // drifts around the chosen hue
    public String cape = "none", text = "Jet Client";
    public boolean showText = false, live = false;
    public float textX = 0.02f, textY = 0.05f, glass = 0.7f;
    public int theme = 0;
    public boolean fps = true, armor = false, food = false, keys = false, freelook = true, hideBoard = false;
    public float boardScale = 0.5f, boardY = 0.5f;
    public String skinName = "", channel = "", spotify = "";
    public static final int[] THEMES = {0x5CD6FF, 0xA77BFF, 0xFF6FA5, 0x4DF0B4};
    public int accent() { return 0xFF000000 | THEMES[Math.floorMod(theme, THEMES.length)]; }

    public float hue = 0.52f, saturation = 0.75f, brightness = 1.0f;

    /** Current highlight colour as 0xRRGGBB. */
    public int color() {
        float h = hue;
        if (aurora) h += 0.14f * (float) Math.sin(System.currentTimeMillis() / 900.0) + 0.08f;
        return Mth.hsvToRgb(Mth.positiveModulo(h, 1f), saturation, brightness);
    }

    private static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            return c != null ? c : new Config();
        } catch (Exception e) {
            return new Config();
        }
    }

    public void save() {
        try { Files.writeString(FILE, new Gson().toJson(this)); }
        catch (Exception e) { e.printStackTrace(); }
    }
}
