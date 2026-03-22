# VoidMC

A brand-new Minecraft modding API — not a library for Fabric, Forge, or NeoForge.  
VoidMC is its own standalone modding platform, built from scratch.

---

## What is VoidMC?

VoidMC is an independent Minecraft modding API, similar in purpose to Fabric, Forge, or NeoForge, but **not built on top of any of them**. It is a completely new modding platform with its own toolchain, libraries, and mod loader.

## Supported Minecraft Versions

| Version | Notes |
|---------|-------|
| b1.7.3 | Beta 1.7.3 |
| 1.12.2 | |
| 1.16.5 | |
| 1.19.2 | |
| 1.19.4 | |
| 1.20.1 | |
| 1.21.1 | |
| 1.21.11 | Latest (not the same as 1.21.1) |

## Built-in Libraries

VoidMC includes custom-built libraries as part of the API itself:

| Library | Description | Status |
|---------|-------------|--------|
| Vulkan Libs | Mod compatibility with Vulkan rendering | Planned — waiting for [Mojang's Vulkan release](https://www.minecraft.net/en-us/article/another-step-towards-vibrant-visuals-for-java-edition) |
| UI Libs | Windows, buttons, menus, and other in-game UI components | Planned |
| Nostalgia Libs | Specialized library for versions before 1.16.5 | Planned |

More libraries may be added in the future.

## Project Structure

```
VoidMC-API/       — The core API, organized by Minecraft version
VoidMC-Loader/    — The mod loader, handles injecting mods into Minecraft
VoidMC-website/   — Project website (coming after the API)
docs/             — Documentation
```

## Website

A dedicated website is planned for after the API is ready. It will provide:
- Downloads for the VoidMC API
- Documentation and guides for mod development

## License

TBD

