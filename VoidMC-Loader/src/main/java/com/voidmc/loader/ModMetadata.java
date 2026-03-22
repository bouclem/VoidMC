package com.voidmc.loader;

/**
 * Holds parsed data from a mod's voidmc.mod.json.
 */
public class ModMetadata {

    private final String name;
    private final String version;
    private final String main;
    private final String api;

    public ModMetadata(String name, String version, String main, String api) {
        this.name = name;
        this.version = version;
        this.main = main;
        this.api = api;
    }

    public String getName() { return name; }
    public String getVersion() { return version; }
    public String getMain() { return main; }
    public String getApi() { return api; }

    @Override
    public String toString() {
        return name + " v" + version + " (api: " + api + ")";
    }
}
