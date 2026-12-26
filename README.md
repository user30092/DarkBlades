# DarkBlades

**Current development version: 0.1.2** — see [CHANGELOG.md](CHANGELOG.md).

Dark fantasy sandbox/RPG total conversion for **Minecraft Java 1.12.2**.

## Target toolchain

- Minecraft: 1.12.2
- Forge: 1.12.2 (14.23.5.x compatibility target; 14.23.5.2859 is the development baseline)
- Java: 8
- ForgeGradle: 3.x (UserDev 3 compatible)
- Gradle: 5.6.4
- Mod ID: `dark`
- Main package: `com.darkworld`

## Runtime requirements

- Minecraft 1.12.2 and a compatible Forge 1.12.2 build from the 14.23.5 line. The exact runtime compatibility range is being validated; 14.23.5.2859 is the current build baseline, not an intentional runtime lock.
- DarkBlades is migrating its Tall World patches from Sponge Mixin to the internal DarkMixin LaunchWrapper transformer. During migration, the existing Sponge Mixin bootstrap remains in the JAR; it will be removed only after all six handlers have equivalent tested replacements. No separate Mixin mod is required by the current package.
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

The embedded Mixin runtime is included automatically in the built mod JAR; no extra JAR is needed in `run/mods`.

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
