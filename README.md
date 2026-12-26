# DarkBlades

**Current development version: 0.1.2** — see [CHANGELOG.md](CHANGELOG.md).

Standalone dark-fantasy block-world RPG built on **Minecraft Java 1.12.2** as a technical runtime. DarkBlades owns its world, content, progression, factions, creatures, and game identity; the standard Minecraft player inventory GUI, hotbar, and core voxel mechanics are intentionally retained. See [Game Identity](docs/architecture/GAME-IDENTITY.md) and the [Vanilla Dependency Audit](docs/architecture/VANILLA-DEPENDENCY-AUDIT.md).

## Target toolchain

- Minecraft: 1.12.2
- Forge: 1.12.2 (14.23.5.x compatibility target; 14.23.5.2859 is the primary development baseline)
- Java: 8
- ForgeGradle: 3.x (UserDev 3 compatible)
- Gradle: 5.6.4
- Mod ID: `dark`
- Main package: `com.darkworld`

## Runtime requirements

- Minecraft 1.12.2 and a compatible Forge 1.12.2 build from the 14.23.5 line. Confirmed build/test baseline: 14.23.5.2859. CI probes 14.23.5.2768 and 14.23.5.2847, but both currently fail during Forge UserDev dependency resolution because those older releases publish the legacy UserDev 2 artifact while the current ForgeGradle 3 build requests UserDev 3. They are not yet confirmed compatible.
- DarkBlades uses its own DarkMixin LaunchWrapper transformer for the six Tall World integration groups. Sponge Mixin, MixinBootstrap, Mixingradle and ModLauncher are not runtime or build dependencies.
- DarkBlades does not declare or require CubicChunks. The project uses its native Tall World engine.
- **Important:** the native engine is experimental and is not yet a complete playable 384-block replacement. Its logical 24-section storage currently runs alongside vanilla Chunk storage. Dimension-gated World/Chunk block access, build-height checks, height maps, light queries, random ticking, entity section allocation and bounded TileEntity synchronization have source implementations; full physics/collision behavior, complete TileEntity ticking/persistence, stock renderer integration and runtime save/reload behavior remain unverified. Treat tall realms as development-only until Phase 10 acceptance gates pass.
- Do not install or configure CubicChunks for DarkBlades. Existing CubicChunks worlds are not automatically migrated; back up saves before testing and do not assume their chunk data is compatible with the native format.

## Build

Install a full JDK 8 and Gradle 5.6.4, then run:

```bash
gradle clean build
```

The distributable JAR is written to `build/libs/`.

For development, generate/run the client or server configurations with:

```bash
gradle genIntellijRuns
gradle runClient
gradle runServer
```

DarkMixin is included in the mod JAR. No Mixin JAR or external bootstrap is required in `run/mods`.

Forge 1.12.2's current Maven artifacts use the UserDev 3 format. ForgeGradle 2.3 expects the older `-userdev.jar` artifact and cannot consume those artifacts; this project therefore uses ForgeGradle 3.x and the matching Gradle 5.6.4 toolchain.

## Current implementation

- Forge entry point, sided proxies, configuration bootstrap and versioned player-data Capability.
- Server-to-client player-state synchronization, stamina/mana, XP, levels and skill points.
- Seven regional biomes selected through the **DarkBlades** world type.
- Five custom terrain materials with original 16x16 pixel textures.
- Biome-specific trees, rock formations, ice spires and grass cover.
- Deterministic surface transition bands between neighboring biomes.
- Ruins, crypts, abandoned hamlets, shrines, watchtowers, bridges and rare fortresses.
- Separate loot tables for each major landmark category.

The world-generation implementation and remaining work are tracked in [WORLD-GENERATION.md](docs/WORLD-GENERATION.md) and [Phase 02](docs/phase/PHASE-02-WORLD.md). Combat and creature design contracts are documented in [COMBAT-DIFFICULTY.md](docs/COMBAT-DIFFICULTY.md).

## Project rules

- Server-authoritative gameplay and packet validation.
- Client-only rendering/UI code stays out of dedicated-server class loading.
- Persistent data is versioned and migrated explicitly.
- Original DarkBlades assets only; do not assume Minecraft-derived assets are available for redistribution.
- CI/runtime validation is performed after a coherent phase implementation package is complete.
