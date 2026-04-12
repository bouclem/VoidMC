package com.voidmc.loader;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Holds parsed data from a mod's voidmc.mod.json.
 */
public class ModMetadata {

    private final String name;
    private final String version;
    private final String main;
    private final String api;
    private final List<String> transformers;
    private final Map<String, String> dependencies;

    public ModMetadata(String name, String version, String main, String api,
                       List<String> transformers, Map<String, String> dependencies) {
        this.name = name;
        this.version = version;
        this.main = main;
        this.api = api;
        this.transformers = transformers != null ? transformers : Collections.emptyList();
        this.dependencies = dependencies != null ? dependencies : Collections.emptyMap();
    }

    public String getName() { return name; }
    public String getVersion() { return version; }
    public String getMain() { return main; }
    public String getApi() { return api; }
    public List<String> getTransformers() { return transformers; }
    public Map<String, String> getDependencies() { return dependencies; }

    @Override
    public String toString() {
        return name + " v" + version + " (api: " + api
                + ", transformers: " + transformers.size()
                + ", deps: " + dependencies.size() + ")";
    }
}
