package dev.nova;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nova.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(FILE)) {
            p.load(in);
            try {
                Theme.accentIndex = Math.floorMod(Integer.parseInt(p.getProperty("accent", "0")), Theme.ACCENTS.length);
            } catch (NumberFormatException ignored) { }
            for (Module m : Module.values())
                {
                    m.enabled = Boolean.parseBoolean(p.getProperty(m.name(), String.valueOf(m.enabled)));
                    if (m.options.length > 0)
                        m.option = Math.floorMod(number(p, m.name() + ".option", 0), m.options.length);
                }
            Theme.sizeIndex = Math.floorMod(number(p, "size", 1), Theme.SIZES.length);
        } catch (IOException e) {
            System.err.println("[Nova] Could not load config: " + e);
        }
    }

    private static int number(Properties p, String key, int fallback) {
        try {
            return Integer.parseInt(p.getProperty(key, String.valueOf(fallback)));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : Module.values()) {
            p.setProperty(m.name(), String.valueOf(m.enabled));
            p.setProperty(m.name() + ".option", String.valueOf(m.option));
        }
        p.setProperty("size", String.valueOf(Theme.sizeIndex));
        p.setProperty("accent", String.valueOf(Theme.accentIndex));
        try (Writer out = Files.newBufferedWriter(FILE)) {
            p.store(out, "Nova Client");
        } catch (IOException e) {
            System.err.println("[Nova] Could not save config: " + e);
        }
    }
}
