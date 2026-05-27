# VoidMC — Changelog

## v0.2.0 — 2026-05-27

### API
- **VersionAdapter interface**: New contract in `com.voidmc.api` — `getMinecraftVersion()`, `init(Instrumentation)`, `shutdown()`. Adapters are discovered via `ServiceLoader`, declared in `META-INF/services/com.voidmc.api.VersionAdapter`. Adapters talk to the JVM Instrumentation API directly so the API tier stays above the loader in the dependency graph.
- **9 per-version adapter modules scaffolded**: `b1.7.3`, `1.12.2`, `1.16.5`, `1.19.2`, `1.19.4`, `1.20.1`, `1.21.1`, `1.21.11`, `26.1.2`. Each module ships a build script, a stub `VersionAdapterImpl`, and a `META-INF/services` descriptor. Skeletons log a "not yet implemented" warning at init — they compile and load but do nothing else.
- **Pilot adapter — 1.21.11 (reference implementation)**:
    - `VoidPlayerImpl` — reflective `VoidPlayer` wrapping NMS `ServerPlayer`. `MethodHandle`s cached on first use; failures logged and swallowed (never thrown back into MC).
    - `PlayerCommandSender` / `ConsoleCommandSender` — `CommandSender` adapters.
    - `EventHooks` — static methods invoked from injected bytecode (`onPlayerJoin`, `onPlayerQuit`, `onChat`, `onServerTick`, `onPlayerCommand`, `onConsoleCommand`).
    - `V_1_21_11_Transformer` — ASM `VoidTransformer`. Currently injects join/quit hooks into `PlayerList#placeNewPlayer` / `#remove` and a tick hook into `MinecraftServer#tickServer`. Chat and command routing are wired on the hook side but not yet patched in (deferred — 1.21.x signed-message system needs its own pass).
    - `VersionAdapterImpl` — entry point. Wraps the transformer in a JVM `ClassFileTransformer` and registers it on `Instrumentation`.

### Build
- **Multi-project layout extended**: 9 adapter modules added to `settings.gradle`. Root `build.gradle` configures every adapter subproject to depend on `:VoidMC-API:common` and to use ASM 9.7 (`asm`, `asm-tree`, `asm-commons`) as `compileOnly` — pinned, no open ranges. Verified: `gradle build` succeeds across all 12 subprojects.
- **Internal license note**: Adapters never put the Minecraft jar on the compile classpath. Internal symbol resolution uses the Instrumentation API and reflection, not copied source from MCP / Yarn / other modding projects.

## v0.1.0 — 2026-04-12

### Project Structure
- **API moved to VoidMC-API/common/**: All API code now lives in its own module under `VoidMC-API/common/`. The loader only contains loader code. Mods compile against the common API.
- **Multi-project Gradle build**: Root `settings.gradle` ties together `VoidMC-API:common`, `VoidMC-Loader`, and `VoidMC-Mod-Test` as proper subprojects with shared config.
- **VoidLogger moved to `com.voidmc.util`**: Shared utility, used by both API and loader.

### Loader
- **Mod lifecycle**: Three phases — `onLoad()` (early init, all mods) → `onEnable()` (all mods) → `onDisable()` (shutdown, reverse order). `onLoad()` and `onDisable()` have default no-op implementations so existing mods don't break.
- **Inter-mod access**: `ModLoader.getMod("ModName")` returns a loaded mod instance. `ModLoader.getLoadedMods()` returns all loaded mods.
- **Shutdown hook**: JVM shutdown hook calls `onDisable()` on all mods in reverse load order, then cleans up EventBus, CommandRegistry, and Scheduler.

### API (new)
- **Event system**: `EventBus` singleton with `@EventHandler` annotation, `EventPriority` (LOWEST→MONITOR), `Cancellable` interface. Register listener objects, fire events.
- **Core events**: `PlayerJoinEvent`, `PlayerQuitEvent`, `ChatEvent` (cancellable), `ServerTickEvent`.
- **VoidPlayer interface**: Version-agnostic player — `getName()`, `getUUID()`, `sendMessage()`, `isOp()`, `kick()`, `getHandle()`. Same API on b1.7.3 and 1.21.11.
- **Command system**: `CommandRegistry` singleton, `Command` functional interface, `CommandSender` interface. Mods register commands, version adapters dispatch them.
- **Scheduler**: Tick-based `Scheduler` singleton — `runLater(ticks, action)`, `runRepeating(delay, interval, action)`. Version adapters call `tick()` each server tick.
- **ModConfig**: Properties-based config per mod at `mods/config/<modname>.properties`. Supports defaults, typed getters (String, int, boolean, double), auto-creates file.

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
