package com.voidmc.api.config;

import com.voidmc.util.VoidLogger;

import java.io.*;
import java.util.Properties;

/**
 * Simple properties-based configuration for mods.
 * Each mod gets a config file at {@code mods/config/<modname>.properties}.
 *
 * <pre>
 * ModConfig config = new ModConfig("MyMod");
 * config.setDefault("greeting", "Hello!");
 * config.load();
 * String greeting = config.getString("greeting");
 * </pre>
 */
public class ModConfig {

    private static final String CONFIG_DIR = "mods/config";

    private final VoidLogger logger = new VoidLogger("VoidMC/Config");
    private final String modName;
    private final File configFile;
    private final Properties defaults = new Properties();
    private final Properties properties = new Properties();

    public ModConfig(String modName) {
        this.modName = modName;
        this.configFile = new File(CONFIG_DIR, modName + ".properties");
    }

    /** Sets a default value (used if the key is missing from the file). */
    public void setDefault(String key, String value) {
        defaults.setProperty(key, value);
    }

    /**
     * Loads the config from disk. Creates the file with defaults if it doesn't exist.
     */
    public void load() {
        File dir = new File(CONFIG_DIR);
        if (!dir.exists()) dir.mkdirs();

        if (!configFile.exists()) {
            save(); // write defaults
            properties.putAll(defaults);
            return;
        }

        try (FileInputStream fis = new FileInputStream(configFile)) {
            properties.load(fis);
            // Fill in any missing defaults
            for (String key : defaults.stringPropertyNames()) {
                if (!properties.containsKey(key)) {
                    properties.setProperty(key, defaults.getProperty(key));
                }
            }
        } catch (IOException e) {
            logger.error("Failed to load config for " + modName, e);
            properties.putAll(defaults);
        }
    }

    /** Saves the current config to disk. */
    public void save() {
        File dir = new File(CONFIG_DIR);
        if (!dir.exists()) dir.mkdirs();

        Properties toSave = new Properties();
        toSave.putAll(defaults);
        toSave.putAll(properties);

        try (FileOutputStream fos = new FileOutputStream(configFile)) {
            toSave.store(fos, modName + " configuration");
        } catch (IOException e) {
            logger.error("Failed to save config for " + modName, e);
        }
    }

    public String getString(String key) {
        return properties.getProperty(key, defaults.getProperty(key));
    }

    public int getInt(String key, int fallback) {
        String val = getString(key);
        if (val == null) return fallback;
        try { return Integer.parseInt(val.trim()); }
        catch (NumberFormatException e) { return fallback; }
    }

    public boolean getBoolean(String key, boolean fallback) {
        String val = getString(key);
        if (val == null) return fallback;
        return Boolean.parseBoolean(val.trim());
    }

    public double getDouble(String key, double fallback) {
        String val = getString(key);
        if (val == null) return fallback;
        try { return Double.parseDouble(val.trim()); }
        catch (NumberFormatException e) { return fallback; }
    }

    public void set(String key, String value) {
        properties.setProperty(key, value);
    }
}
