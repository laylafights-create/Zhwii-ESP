package myesp;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("myesp.properties");

    boolean enabled = true;
    boolean throughWalls = true;
    boolean tracers = false;
    int radius = 6;          // chunks, 1..32
    int vertical = 0;        // blocks above/below the player, 0 = unlimited
    int scanHalfSeconds = 4; // 1..20
    int lineWidth = 2;       // 1..8
    int fillPercent = 0;     // 0..80
    int maxBlocks = 1000;    // 100..5000
    boolean playerEsp = true; // only drawn while you are a spectator
    boolean fullbright = false;
    int gamma = 10;          // 1..15, shown as 100%..1500%
    final Map<Target, Boolean> on = new EnumMap<>(Target.class);
    final Map<Target, Integer> color = new EnumMap<>(Target.class);

    Config() {
        for (Target t : Target.values()) {
            on.put(t, t.defaultOn);
            color.put(t, t.defaultColor);
        }
    }

    static Config load() {
        Config c = new Config();
        if (!Files.exists(FILE)) return c;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[myesp] Cannot read config: " + e.getMessage());
            return c;
        }
        c.enabled = bool(p, "enabled", c.enabled);
        c.throughWalls = bool(p, "throughWalls", c.throughWalls);
        c.tracers = bool(p, "tracers", c.tracers);
        c.radius = num(p, "radius", c.radius, 1, 32);
        c.vertical = num(p, "vertical", c.vertical, 0, 256);
        c.scanHalfSeconds = num(p, "scanHalfSeconds", c.scanHalfSeconds, 1, 20);
        c.lineWidth = num(p, "lineWidth", c.lineWidth, 1, 8);
        c.fillPercent = num(p, "fillPercent", c.fillPercent, 0, 80);
        c.maxBlocks = num(p, "maxBlocks", c.maxBlocks, 100, 5000);
        c.playerEsp = bool(p, "playerEsp", c.playerEsp);
        c.fullbright = bool(p, "fullbright", c.fullbright);
        c.gamma = num(p, "gamma", c.gamma, 1, 15);
        for (Target t : Target.values()) {
            c.on.put(t, bool(p, t.name() + ".on", t.defaultOn));
            c.color.put(t, num(p, t.name() + ".color", t.defaultColor, 0, 0xFFFFFF));
        }
        return c;
    }

    void save() {
        Properties p = new Properties();
        p.setProperty("enabled", String.valueOf(enabled));
        p.setProperty("throughWalls", String.valueOf(throughWalls));
        p.setProperty("tracers", String.valueOf(tracers));
        p.setProperty("radius", String.valueOf(radius));
        p.setProperty("vertical", String.valueOf(vertical));
        p.setProperty("scanHalfSeconds", String.valueOf(scanHalfSeconds));
        p.setProperty("lineWidth", String.valueOf(lineWidth));
        p.setProperty("fillPercent", String.valueOf(fillPercent));
        p.setProperty("maxBlocks", String.valueOf(maxBlocks));
        p.setProperty("playerEsp", String.valueOf(playerEsp));
        p.setProperty("fullbright", String.valueOf(fullbright));
        p.setProperty("gamma", String.valueOf(gamma));
        for (Target t : Target.values()) {
            p.setProperty(t.name() + ".on", String.valueOf(on.get(t)));
            p.setProperty(t.name() + ".color", String.valueOf(color.get(t)));
        }
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Zhwii Esp");
        } catch (IOException e) {
            System.err.println("[myesp] Cannot save config: " + e.getMessage());
        }
    }

    private static boolean bool(Properties p, String key, boolean fallback) {
        return Boolean.parseBoolean(p.getProperty(key, String.valueOf(fallback)));
    }

    private static int num(Properties p, String key, int fallback, int min, int max) {
        try {
            return Math.clamp(Integer.parseInt(p.getProperty(key, String.valueOf(fallback)).trim()), min, max);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
