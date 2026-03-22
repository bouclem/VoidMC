package com.voidmc.loader;

import com.voidmc.api.VoidMod;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * Scans the mods/ directory for JAR files, reads voidmc.mod.json
 * metadata, checks version compatibility, and loads mods.
 */
public class ModLoader {

    public static final String LOADER_VERSION = "0.0.2";
    private static final String MODS_DIR = "mods";
    private static final String METADATA_FILE = "voidmc.mod.json";

    private final VoidLogger logger = new VoidLogger("VoidMC");

    public void loadMods() {
        File modsFolder = new File(MODS_DIR);

        if (!modsFolder.exists()) {
            modsFolder.mkdirs();
            logger.info("Created mods/ folder.");
            return;
        }

        File[] jars = modsFolder.listFiles((dir, name) -> name.endsWith(".jar"));

        if (jars == null || jars.length == 0) {
            logger.info("No mods found.");
            return;
        }

        for (File jar : jars) {
            loadMod(jar);
        }
    }

    private void loadMod(File jarFile) {
        try (JarFile jar = new JarFile(jarFile)) {
            JarEntry entry = jar.getJarEntry(METADATA_FILE);

            if (entry == null) {
                logger.warn("Skipping " + jarFile.getName() + " — no " + METADATA_FILE + " found.");
                return;
            }

            // Parse metadata
            ModMetadata metadata = parseMetadata(jar, entry);

            if (metadata == null) {
                logger.error("Failed to parse metadata in " + jarFile.getName());
                return;
            }

            logger.info("Found mod: " + metadata);

            // Version compatibility check
            if (!LOADER_VERSION.equals(metadata.getApi())) {
                logger.warn("Mod " + metadata.getName() + " requires API " + metadata.getApi()
                        + " but loader is " + LOADER_VERSION + " — skipping (incompatible).");
                return;
            }

            // Load the main class
            URLClassLoader classLoader = new URLClassLoader(
                    new URL[]{jarFile.toURI().toURL()},
                    getClass().getClassLoader()
            );

            Class<?> modClass = classLoader.loadClass(metadata.getMain());

            if (!VoidMod.class.isAssignableFrom(modClass)) {
                logger.error("Main class " + metadata.getMain() + " does not implement VoidMod.");
                return;
            }

            VoidMod mod = (VoidMod) modClass.getDeclaredConstructor().newInstance();
            logger.info("Enabling mod: " + metadata.getName());
            mod.onEnable();

        } catch (Exception e) {
            logger.error("Error loading " + jarFile.getName(), e);
        }
    }

    /**
     * Minimal JSON parser for voidmc.mod.json.
     * Avoids external dependencies — handles flat key-value pairs only.
     */
    private ModMetadata parseMetadata(JarFile jar, JarEntry entry) {
        try (InputStream is = jar.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line.trim());
            }

            String json = sb.toString();
            String name = extractJsonValue(json, "name");
            String version = extractJsonValue(json, "version");
            String main = extractJsonValue(json, "main");
            String api = extractJsonValue(json, "api");

            if (name == null || version == null || main == null || api == null) {
                return null;
            }

            return new ModMetadata(name, version, main, api);

        } catch (Exception e) {
            logger.error("Error reading " + METADATA_FILE, e);
            return null;
        }
    }

    /**
     * Extracts a string value from a flat JSON object by key.
     * e.g. extractJsonValue({"name": "TestMod"}, "name") -> "TestMod"
     */
    private String extractJsonValue(String json, String key) {
        String search = "\"" + key + "\"";
        int keyIndex = json.indexOf(search);
        if (keyIndex == -1) return null;

        int colonIndex = json.indexOf(':', keyIndex + search.length());
        if (colonIndex == -1) return null;

        int startQuote = json.indexOf('"', colonIndex + 1);
        if (startQuote == -1) return null;

        int endQuote = json.indexOf('"', startQuote + 1);
        if (endQuote == -1) return null;

        return json.substring(startQuote + 1, endQuote);
    }
}
