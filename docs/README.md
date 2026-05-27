# VoidMC — Project Documentation

## Overview

VoidMC is a standalone Minecraft modding API. It is **not** a library or plugin for existing platforms like Fabric, Forge, or NeoForge — it is an entirely new modding platform built from the ground up.

The API source lives in the `VoidMC-API/` folder, with separate subdirectories for each supported Minecraft version. The mod loader lives in `VoidMC-Loader/` and handles injecting mods into Minecraft, similar to how Fabric Loader or Forge's loader works.

## Supported Versions

- **b1.7.3** — Minecraft Beta 1.7.3
- **1.12.2**
- **1.16.5**
- **1.19.2**
- **1.19.4**
- **1.20.1**
- **1.21.1**
- **1.21.11** — Latest version with the Normal Versionning (distinct from 1.21.1)
- **26.1.2** — Latest Supported Version (Different Versionning since 26.1)

## Built-in Libraries

VoidMC ships with custom libraries integrated directly into the API:

- **Vulkan Libs** — Enables mod compatibility with Vulkan rendering. On hold until Mojang releases the first Vulkan-based version of Minecraft (expected 2026). Reference: [Mojang Vulkan announcement](https://www.minecraft.net/en-us/article/another-step-towards-vibrant-visuals-for-java-edition)
- **UI Libs** — Provides in-game UI components: windows, buttons, menus, and more.
- **Nostalgia Libs** — A specialized library targeting Minecraft versions older than 1.16.5.

Additional libraries may be introduced as the project evolves.

## VoidMC-Loader (v0.1.0)

The loader is a Java agent that injects into Minecraft at launch via `-javaagent`. It:

1. Prints `VoidMC loaded 🔥` on startup (with timestamp via VoidLogger)
2. Registers the bytecode transformation pipeline with the Instrumentation API
3. Scans the `mods/` directory for mod JARs
4. Reads `voidmc.mod.json` from each JAR for metadata
5. Checks API version compatibility before loading
6. Resolves mod dependencies and determines load order (dependency-first)
7. Instantiates and registers any declared `VoidTransformer` implementations
8. Loads each mod's main class and calls `onEnable()` in dependency order

### Bytecode Transformers

Mods can transform class bytecode at load time by implementing `VoidTransformer`:

```java
import com.voidmc.api.VoidTransformer;

public class MyTransformer implements VoidTransformer {
    @Override
    public byte[] transform(String className, byte[] classBytes) {
        if (!"net/minecraft/server/MinecraftServer".equals(className)) {
            return null; // skip — don't modify this class
        }
        // modify classBytes here (e.g. with ASM)
        return classBytes;
    }
}
```

Declare it in `voidmc.mod.json`:
```json
{
    "name": "MyMod",
    "version": "1.0.0",
    "main": "com.example.MyMod",
    "api": "0.1.0",
    "transformers": ["com.example.MyTransformer"]
}
```

### Usage

```bash
# 1. Build the loader
cd VoidMC-Loader
gradle build

# 2. Build the test mod
cd ../VoidMC-Mod-Test
gradle build

# 3. Place the test mod JAR in a mods/ folder next to Minecraft
cp build/libs/VoidMC-Mod-Test-0.0.1.jar ../mods/

# 4. Launch Minecraft with the agent
java -javaagent:VoidMC-Loader-0.1.0.jar -jar minecraft.jar
```

### Gradle Run Tasks

```bash
# Set up run directories
gradlew setupWorkspace

# Launch client with VoidMC
gradlew runClient

# Launch server with VoidMC
gradlew runServer

# Solo multiplayer — server + 2 clients
gradlew runServer --alone=2

# Solo multiplayer — server + 4 clients
gradlew runServer --alone=4

# Beyond the 6-client safety limit (not recommended)
gradlew runServer --alone=10 --RPL
```

Configure paths and memory in `gradle.properties`:
```properties
minecraft.client.jar=run/client/minecraft.jar
minecraft.server.jar=run/server/minecraft_server.jar
client.memory=2G
server.memory=2G
alone.client.memory=1G
alone.boot.delay=15
```

### Creating a Mod

1. Implement `com.voidmc.api.VoidMod`
2. Add a `voidmc.mod.json` in your JAR root:
   ```json
   {
       "name": "MyMod",
       "version": "1.0.0",
       "main": "com.example.MyMod",
       "api": "0.1.0"
   }
   ```
3. Optionally declare dependencies and/or transformers:
   ```json
   {
       "name": "MyAddon",
       "version": "1.0.0",
       "main": "com.example.MyAddon",
       "api": "0.1.0",
       "dependencies": {
           "CoreLib": "2.0.0"
       },
       "transformers": ["com.example.MyTransformer"]
   }
   ```
4. Build as a JAR and drop into the `mods/` folder

## VoidMC API (v0.2.0)

The unified API lives in `VoidMC-API/common/`. Mods compile against this — it's the same API regardless of Minecraft version. Version-specific adapters (in `VoidMC-API/<version>/`) handle the translation to Mojang internals.

### Version Adapters

Each supported Minecraft version ships a small adapter module under `VoidMC-API/<version>/`. Adapters share one shape:

| Component | Job |
|---|---|
| `VersionAdapterImpl` | Entry point. Implements `com.voidmc.api.VersionAdapter`. Discovered through `ServiceLoader` (descriptor at `META-INF/services/com.voidmc.api.VersionAdapter`). |
| `VoidPlayerImpl` | Reflective `VoidPlayer` wrapper around the version's NMS player class. |
| `PlayerCommandSender` / `ConsoleCommandSender` | `CommandSender` adapters for in-game players and the server console. |
| `EventHooks` | Static methods called from injected bytecode — these are what fire `EventBus` events, drive `Scheduler.tick()`, and route commands through `CommandRegistry`. |
| `V_<v>_Transformer` | ASM `VoidTransformer` that injects calls to `EventHooks` into Minecraft classes (e.g. `PlayerList`, `MinecraftServer`). |

Status (v0.2.0):

| Version | Module | Status |
|---|---|---|
| b1.7.3 | scaffolded | not yet implemented |
| 1.12.2 | scaffolded | not yet implemented |
| 1.16.5 | scaffolded | not yet implemented |
| 1.19.2 | scaffolded | not yet implemented |
| 1.19.4 | scaffolded | not yet implemented |
| 1.20.1 | scaffolded | not yet implemented |
| 1.21.1 | scaffolded | not yet implemented |
| **1.21.11** | **pilot** | join/quit/tick wired; chat & command hooks wired but not yet patched |
| 26.1.2 | scaffolded | not yet implemented (will be near-trivial — ships deobfuscated) |

Adapter modules never have the Minecraft jar on their compile classpath. They reach Minecraft through the JVM Instrumentation API and reflection at runtime — this keeps every adapter license-clean and version-isolated.

### Event System

```java
public class MyListener {
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        event.getPlayer().sendMessage("Welcome!");
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(ChatEvent event) {
        if (event.getMessage().contains("bad")) {
            event.setCancelled(true);
        }
    }
}

// In your mod's onLoad():
EventBus.get().register(new MyListener());
```

### Commands

```java
CommandRegistry.get().register("hello", (sender, args) -> {
    sender.sendMessage("Hello from VoidMC!");
    return true;
});
```

### Scheduler

```java
// Run once after 1 second (20 ticks)
Scheduler.get().runLater(20, () -> { ... });

// Run every 5 seconds, starting after 2 seconds
ScheduledTask task = Scheduler.get().runRepeating(40, 100, () -> { ... });
task.cancel();
```

### Config

```java
ModConfig config = new ModConfig("MyMod");
config.setDefault("greeting", "Hello!");
config.load();
String greeting = config.getString("greeting");
```

## Website

A project website (`VoidMC-website/`) is planned for after the core API reaches a usable state. The site will offer:

- API downloads
- Mod development documentation and tutorials

## Further Reading

- [TODO](TODO.md) — Current tasks and roadmap
- [CHANGELOG](CHANGELOG.md) — Version history
