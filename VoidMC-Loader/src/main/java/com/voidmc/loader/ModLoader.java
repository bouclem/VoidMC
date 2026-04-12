package com.voidmc.loader;

import com.voidmc.api.VoidMod;
import com.voidmc.api.VoidTransformer;
import com.voidmc.api.event.EventBus;
import com.voidmc.api.command.CommandRegistry;
import com.voidmc.api.scheduler.Scheduler;
import com.voidmc.util.VoidLogger;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * Scans the mods/ directory for JAR files, reads voidmc.mod.json
 * metadata, resolves dependencies, registers transformers,
 * and loads mods in dependency order with full lifecycle.
 *
 * Lifecycle: onLoad() all → onEnable() all → (running) → onDisable() all
 */
public class ModLoader {

    public static final String LOADER_VERSION = "0.1.0";
    private static final String MODS_DIR = "mods";
    private static final String METADATA_FILE = "voidmc.mod.json";

    private static ModLoader instance;

    private final VoidLogger logger = new VoidLogger("VoidMC");
    private final TransformationService transformationService;

    /** Loaded mod instances, keyed by mod name. */
    private final Map<String, VoidMod> loadedMods = new LinkedHashMap<>();
    /** Load order for proper shutdown (reverse order). */
    private final List<String> loadOrder = new ArrayList<>();

    public ModLoader(TransformationService transformationService) {
        this.transformationService = transformationService;
        instance = this;
    }

    /** Returns the ModLoader instance, or null if not yet initialized. */
    public static ModLoader getInstance() {
        return instance;
    }

    /**
     * Returns a loaded mod by name, or null if not found.
     * Useful for inter-mod communication and optional dependency checks.
     */
    public static VoidMod getMod(String name) {
        return instance != null ? instance.loadedMods.get(name) : null;
    }

    /** Returns an unmodifiable view of all loaded mods. */
    public static Map<String, VoidMod> getLoadedMods() {
        return instance != null ? Collections.unmodifiableMap(instance.loadedMods) : Collections.emptyMap();
    }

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

        // Phase 1: Scan all JARs and collect metadata
        Map<String, ModMetadata> discoveredMods = new LinkedHashMap<>();
        Map<String, File> modJars = new LinkedHashMap<>();

        for (File jar : jars) {
            ModMetadata metadata = scanMod(jar);
            if (metadata == null) continue;

            if (!LOADER_VERSION.equals(metadata.getApi())) {
                logger.warn("Mod " + metadata.getName() + " requires API " + metadata.getApi()
                        + " but loader is " + LOADER_VERSION + " — skipping (incompatible).");
                continue;
            }

            if (discoveredMods.containsKey(metadata.getName())) {
                logger.warn("Duplicate mod " + metadata.getName() + " in " + jar.getName() + " — skipping.");
                continue;
            }

            discoveredMods.put(metadata.getName(), metadata);
            modJars.put(metadata.getName(), jar);
        }

        if (discoveredMods.isEmpty()) {
            logger.info("No compatible mods found.");
            return;
        }

        // Phase 2: Resolve dependencies
        DependencyResolver resolver = new DependencyResolver();
        DependencyResolver.Result result = resolver.resolve(discoveredMods);

        if (result.hasErrors()) {
            for (String error : result.getErrors()) {
                logger.error(error);
            }
        }

        List<String> order = result.getLoadOrder();

        // Phase 3: Instantiate mods + register transformers + call onLoad()
        for (String modName : order) {
            VoidMod mod = instantiateMod(modJars.get(modName), discoveredMods.get(modName));
            if (mod != null) {
                loadedMods.put(modName, mod);
                loadOrder.add(modName);
                try {
                    mod.onLoad();
                } catch (Exception e) {
                    logger.error("Error in onLoad() for " + modName, e);
                }
            }
        }

        // Phase 4: Call onEnable() on all mods
        for (String modName : loadOrder) {
            try {
                logger.info("Enabling mod: " + modName);
                loadedMods.get(modName).onEnable();
            } catch (Exception e) {
                logger.error("Error in onEnable() for " + modName, e);
            }
        }

        int count = transformationService.getTransformerCount();
        if (count > 0) {
            logger.info("Registered " + count + " bytecode transformer(s).");
        }

        logger.info("Loaded " + loadedMods.size() + " mod(s).");
    }

    /**
     * Shuts down all mods in reverse load order, then cleans up systems.
     */
    public void shutdown() {
        logger.info("Shutting down VoidMC...");

        // Disable mods in reverse order
        List<String> reversed = new ArrayList<>(loadOrder);
        Collections.reverse(reversed);

        for (String modName : reversed) {
            try {
                logger.info("Disabling mod: " + modName);
                loadedMods.get(modName).onDisable();
            } catch (Exception e) {
                logger.error("Error in onDisable() for " + modName, e);
            }
        }

        // Clean up systems
        EventBus.get().unregisterAll();
        CommandRegistry.get().unregisterAll();
        Scheduler.get().cancelAll();

        loadedMods.clear();
        loadOrder.clear();
        logger.info("VoidMC shut down.");
    }

    private ModMetadata scanMod(File jarFile) {
        try (JarFile jar = new JarFile(jarFile)) {
            JarEntry entry = jar.getJarEntry(METADATA_FILE);

            if (entry == null) {
                logger.warn("Skipping " + jarFile.getName() + " — no " + METADATA_FILE + " found.");
                return null;
            }

            ModMetadata metadata = parseMetadata(jar, entry);

            if (metadata == null) {
                logger.error("Failed to parse metadata in " + jarFile.getName());
                return null;
            }

            logger.info("Found mod: " + metadata);
            return metadata;

        } catch (Exception e) {
            logger.error("Error scanning " + jarFile.getName(), e);
            return null;
        }
    }

    /**
     * Instantiates a mod: creates classloader, registers transformers, creates main class instance.
     */
    private VoidMod instantiateMod(File jarFile, ModMetadata metadata) {
        try {
            URLClassLoader classLoader = new URLClassLoader(
                    new URL[]{jarFile.toURI().toURL()},
                    getClass().getClassLoader()
            );

            loadTransformers(metadata, classLoader);

            Class<?> modClass = classLoader.loadClass(metadata.getMain());

            if (!VoidMod.class.isAssignableFrom(modClass)) {
                logger.error("Main class " + metadata.getMain() + " does not implement VoidMod.");
                return null;
            }

            return (VoidMod) modClass.getDeclaredConstructor().newInstance();

        } catch (Exception e) {
            logger.error("Error instantiating " + metadata.getName(), e);
            return null;
        }
    }

    private void loadTransformers(ModMetadata metadata, ClassLoader classLoader) {
        for (String transformerClass : metadata.getTransformers()) {
            try {
                Class<?> cls = classLoader.loadClass(transformerClass);

                if (!VoidTransformer.class.isAssignableFrom(cls)) {
                    logger.error("Transformer " + transformerClass + " does not implement VoidTransformer — skipping.");
                    continue;
                }

                VoidTransformer transformer = (VoidTransformer) cls.getDeclaredConstructor().newInstance();
                transformationService.addTransformer(transformer);
                logger.info("Registered transformer: " + transformerClass);

            } catch (Exception e) {
                logger.error("Failed to load transformer " + transformerClass, e);
            }
        }
    }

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
            List<String> transformers = extractJsonArray(json, "transformers");
            Map<String, String> dependencies = extractJsonObject(json, "dependencies");

            if (name == null || version == null || main == null || api == null) {
                return null;
            }

            return new ModMetadata(name, version, main, api, transformers, dependencies);

        } catch (Exception e) {
            logger.error("Error reading " + METADATA_FILE, e);
            return null;
        }
    }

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

    private List<String> extractJsonArray(String json, String key) {
        List<String> result = new ArrayList<>();
        String search = "\"" + key + "\"";
        int keyIndex = json.indexOf(search);
        if (keyIndex == -1) return result;

        int bracketStart = json.indexOf('[', keyIndex + search.length());
        if (bracketStart == -1) return result;

        int bracketEnd = json.indexOf(']', bracketStart);
        if (bracketEnd == -1) return result;

        String content = json.substring(bracketStart + 1, bracketEnd);
        int i = 0;
        while (i < content.length()) {
            int sq = content.indexOf('"', i);
            if (sq == -1) break;
            int eq = content.indexOf('"', sq + 1);
            if (eq == -1) break;
            result.add(content.substring(sq + 1, eq));
            i = eq + 1;
        }
        return result;
    }

    private Map<String, String> extractJsonObject(String json, String key) {
        Map<String, String> result = new LinkedHashMap<>();
        String search = "\"" + key + "\"";
        int keyIndex = json.indexOf(search);
        if (keyIndex == -1) return result;

        int braceStart = json.indexOf('{', keyIndex + search.length());
        if (braceStart == -1) return result;

        int depth = 1;
        int braceEnd = -1;
        for (int i = braceStart + 1; i < json.length(); i++) {
            if (json.charAt(i) == '{') depth++;
            else if (json.charAt(i) == '}') {
                depth--;
                if (depth == 0) { braceEnd = i; break; }
            }
        }
        if (braceEnd == -1) return result;

        String content = json.substring(braceStart + 1, braceEnd);
        int i = 0;
        while (i < content.length()) {
            int kStart = content.indexOf('"', i);
            if (kStart == -1) break;
            int kEnd = content.indexOf('"', kStart + 1);
            if (kEnd == -1) break;
            int colon = content.indexOf(':', kEnd + 1);
            if (colon == -1) break;
            int vStart = content.indexOf('"', colon + 1);
            if (vStart == -1) break;
            int vEnd = content.indexOf('"', vStart + 1);
            if (vEnd == -1) break;
            result.put(content.substring(kStart + 1, kEnd), content.substring(vStart + 1, vEnd));
            i = vEnd + 1;
        }
        return result;
    }
}
