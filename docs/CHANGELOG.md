# VoidMC — Changelog

## v0.0.5 — 2026-04-12

- **Gradle run tasks**: New `runClient`, `runServer`, and `setupWorkspace` tasks for launching Minecraft with the VoidMC agent directly from Gradle.
- **`--alone=N` mode**: `gradlew runServer --alone=2` launches a server + N client windows with unique offline usernames (VoidPlayer1, VoidPlayer2, etc.) that auto-connect to localhost. Each client gets its own game directory. Great for testing multiplayer and morph mods solo.
- **`--RPL` flag**: Removes the 6-client safety limit on alone mode. Use `--alone=10 --RPL` to go beyond 6 (not recommended — heavy on CPU/memory).
- **`gradle.properties`**: Configurable paths for Minecraft JARs, memory allocation, and alone-mode boot delay.
- **Auto EULA**: Dev server auto-accepts EULA on first run.
- **Shutdown hook**: Ctrl+C in alone mode cleanly kills all server and client processes.

## v0.0.4 — 2026-04-12

- **Mod dependency resolution**: Mods can now declare dependencies on other mods via `"dependencies"` in `voidmc.mod.json`. The loader validates that required mods are present with matching versions.
- **DependencyResolver**: New class that builds a dependency graph, detects missing dependencies, version mismatches, and circular dependency chains. Returns a topologically sorted load order (Kahn's algorithm).
- **Load order**: Mods are now loaded in dependency-first order — a mod's dependencies are always enabled before it is.
- **Duplicate mod detection**: Loader warns and skips duplicate mod names.
- **ModLoader refactored**: Now operates in 3 phases — scan all JARs, resolve dependencies, then load in order.

## v0.0.3 — 2026-04-12

- **Bytecode transformation via Instrumentation API**: Mods can now register `VoidTransformer` implementations to modify class bytecode at load time.
- **VoidTransformer interface**: New API interface in `com.voidmc.api` — receives class name + bytes, returns modified bytes or null to skip.
- **TransformationService**: Bridge between Java's `ClassFileTransformer` and mod-provided `VoidTransformer` instances. Supports chaining multiple transformers.
- **voidmc.mod.json `transformers` field**: Mods can declare an optional `"transformers"` array of fully qualified class names.
- **Can-Retransform-Classes**: Manifest now enables retransformation support for future use.
- **ModMetadata updated**: Now parses and exposes the transformers list.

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
