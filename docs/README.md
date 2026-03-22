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
- **1.21.11** — Latest supported version (distinct from 1.21.1)

## Built-in Libraries

VoidMC ships with custom libraries integrated directly into the API:

- **Vulkan Libs** — Enables mod compatibility with Vulkan rendering. On hold until Mojang releases the first Vulkan-based version of Minecraft (expected 2026). Reference: [Mojang Vulkan announcement](https://www.minecraft.net/en-us/article/another-step-towards-vibrant-visuals-for-java-edition)
- **UI Libs** — Provides in-game UI components: windows, buttons, menus, and more.
- **Nostalgia Libs** — A specialized library targeting Minecraft versions older than 1.16.5.

Additional libraries may be introduced as the project evolves.

## Website

A project website (`VoidMC-website/`) is planned for after the core API reaches a usable state. The site will offer:

- API downloads
- Mod development documentation and tutorials

## Further Reading

- [TODO](TODO.md) — Current tasks and roadmap
- [CHANGELOG](CHANGELOG.md) — Version history

