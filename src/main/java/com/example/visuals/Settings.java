package com.example.visuals;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Settings {
    public static boolean hud = true;
    public static boolean keystrokes = true;
    public static boolean armorHud = true;
    public static boolean hitMarker = true;
    public static boolean rainbowBorder = false;
    public static boolean jumpRings = true;
    public static ParticleEffects.Mode particleMode = ParticleEffects.Mode.BOTH;

    private Settings() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("visuals.properties");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(f)) {
            p.load(r);
        } catch (IOException e) {
            return;
        }
        hud = bool(p, "hud", hud);
        keystrokes = bool(p, "keystrokes", keystrokes);
        armorHud = bool(p, "armorHud", armorHud);
        hitMarker = bool(p, "hitMarker", hitMarker);
        rainbowBorder = bool(p, "rainbowBorder", rainbowBorder);
        jumpRings = bool(p, "jumpRings", jumpRings);
        try {
            particleMode = ParticleEffects.Mode.valueOf(p.getProperty("particleMode", particleMode.name()));
        } catch (IllegalArgumentException ignored) {
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("hud", String.valueOf(hud));
        p.setProperty("keystrokes", String.valueOf(keystrokes));
        p.setProperty("armorHud", String.valueOf(armorHud));
        p.setProperty("hitMarker", String.valueOf(hitMarker));
        p.setProperty("rainbowBorder", String.valueOf(rainbowBorder));
        p.setProperty("jumpRings", String.valueOf(jumpRings));
        p.setProperty("particleMode", particleMode.name());
        try (Writer w = Files.newBufferedWriter(file())) {
            p.store(w, "Visuals mod settings");
        } catch (IOException ignored) {
        }
    }

    private static boolean bool(Properties p, String key, boolean def) {
        String v = p.getProperty(key);
        return v == null ? def : Boolean.parseBoolean(v);
    }
}
