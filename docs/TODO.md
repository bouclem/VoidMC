# VoidMC — TODO

## Loader
- [x] Mod dependency resolution — v0.0.4
- [x] Mod metadata (voidmc.mod.json) — v0.0.2
- [x] Version compatibility checks — v0.0.2
- [x] Bytecode transformation support via Instrumentation API — v0.0.3
- [x] Proper logging framework (VoidLogger) — v0.0.2
- [x] Mod lifecycle (onLoad/onEnable/onDisable) — v0.1.0
- [x] Inter-mod access (ModLoader.getMod) — v0.1.0
- [x] Mod config system (ModConfig) — v0.1.0
- [x] Gradle run tasks (runClient, runServer) — v0.0.5
- [x] Alone mode (--alone=N, --RPL) — v0.0.5
- [ ] Adapter discovery: detect MC version at startup, ServiceLoader-load the matching VersionAdapter

## API
- [x] Event system (EventBus, @EventHandler, priorities, cancellable) — v0.1.0
- [x] Core events (PlayerJoin, PlayerQuit, Chat, ServerTick) — v0.1.0
- [x] VoidPlayer interface (version-agnostic) — v0.1.0
- [x] Command system (CommandRegistry) — v0.1.0
- [x] Scheduler (tick-based tasks) — v0.1.0
- [x] VersionAdapter interface (common bridge contract) — v0.2.0
- [x] All 9 adapter modules scaffolded — v0.2.0
- [x] Pilot adapter fully implemented — v0.2.0
    - [x] 1.21.11 (reference implementation; join/quit/tick wired)
    - [ ] 1.21.11 — chat hook (ChatEvent firing path on signed-message system)
    - [ ] 1.21.11 — command routing (player & console)
- [ ] Port pilot to other versions
    - [ ] 26.1.2 (deobfuscated; expected near-trivial)
    - [ ] 1.21.1
    - [ ] 1.20.1
    - [ ] 1.19.4
    - [ ] 1.19.2
    - [ ] 1.16.5
    - [ ] 1.12.2 (no official mappings — shape-based reflection)
    - [ ] b1.7.3 (no official mappings — shape-based reflection)
- [ ] UI Libs implementation
- [ ] Nostalgia Libs implementation
- [ ] Vulkan Libs (waiting on Mojang)

## Website
- [ ] Set up project website
- [ ] API download page
- [ ] Mod development docs and tutorials
