# VoidMC — Changelog

## v0.0.2 — 2026-03-22

- **voidmc.mod.json metadata**: Mods now declare name, version, main class, and API version in a JSON file. Replaces ServiceLoader.
- **Version compatibility check**: Loader compares mod's `api` field against `LOADER_VERSION` and skips incompatible mods.
- **VoidLogger**: New logger with timestamps and levels (INFO/WARN/ERROR). Replaces all raw `System.out` in the loader.
- **ModMetadata class**: Holds parsed mod metadata from JSON.

## v0.0.1 — 2026-03-22

Initial release of VoidMC-Loader and VoidMC-Mod-Test.

- **VoidMC-Loader**: Java agent with `premain` entry point, prints "VoidMC loaded 🔥" on startup
- **ModLoader**: Scans `mods/` directory for JAR files, loads mods via `ServiceLoader`
- **VoidMod interface**: Base interface for all mods (`onEnable()`, `getName()`)
- **VoidMC-Mod-Test**: Simple test mod that prints "Hello from VoidMC mod!" when enabled
