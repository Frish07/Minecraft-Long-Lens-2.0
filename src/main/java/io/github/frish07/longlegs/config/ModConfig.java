package io.github.frish07.longlegs.config;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

public final class ModConfig {
    public static boolean enabled, fog, anomalies, signs, torches, fakeCrash;
    public static int minIntervalSeconds, maxIntervalSeconds, encounterSeconds;
    public static double spawnChance, chaseSpeed;

    private ModConfig() { }

    public static void load(File file) {
        Configuration cfg = new Configuration(file);
        cfg.load();
        enabled = cfg.getBoolean("enabled", "encounters", true, "Enable automatic encounters in the Overworld, starting on day 2.");
        minIntervalSeconds = cfg.getInt("minIntervalSeconds", "encounters", 300, 60, 3600, "Minimum time between appearance attempts per player.");
        maxIntervalSeconds = cfg.getInt("maxIntervalSeconds", "encounters", 540, minIntervalSeconds, 7200, "Maximum time between appearance attempts per player.");
        spawnChance = cfg.getFloat("spawnChance", "encounters", 0.8F, 0, 1, "Chance that a scheduled appearance attempt succeeds.");
        encounterSeconds = cfg.getInt("encounterSeconds", "encounters", 110, 30, 600, "Maximum lifetime of a single encounter.");
        chaseSpeed = cfg.getFloat("chaseSpeed", "encounters", 1.18F, 0.5F, 2.0F, "Navigation speed multiplier while chasing. Sprint to escape.");
        fog = cfg.getBoolean("enabled", "fog", true, "Reduce visibility while the watcher is nearby (client side).");
        anomalies = cfg.getBoolean("environmentAnomalies", "effects", true, "Remove small patches of leaves and freeze exposed water near the watcher. Respects mobGriefing.");
        signs = cfg.getBoolean("mysteriousSigns", "effects", true, "Place occasional signs reading long or 000145236. Respects mobGriefing.");
        torches = cfg.getBoolean("vanishingTorches", "effects", true, "Occasionally extinguish nearby torches. Respects mobGriefing.");
        fakeCrash = cfg.getBoolean("fakeCrash", "effects", true, "Save progress and disconnect a caught player with kill000145236. Does not crash Java or kill the player.");
        if (cfg.hasChanged()) cfg.save();
    }
}
