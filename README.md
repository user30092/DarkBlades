# DarkBlades

Dark fantasy sandbox/RPG total conversion for **Minecraft Java 1.12.2**.

## Target toolchain

- Minecraft: 1.12.2
- Forge: 14.23.5.2861
- Java: 8
- ForgeGradle: 2.3
- Mod ID: `dark`
- Main package: `com.darkworld`

## Build

Install a full JDK 8 and a compatible Gradle 4.x installation, then run:

```bash
gradle setupDecompWorkspace
gradle build
```

The distributable JAR is written to `build/libs/`.

For a development client:

```bash
gradle runClient
```

For a development server:

```bash
gradle runServer
```

ForgeGradle 2.3 is an old toolchain. Use Java 8; newer Java versions are not a supported build environment for this project.

## Current implementation

The initial foundation includes the Forge entry point, sided proxies, configuration bootstrap, player-data capability, NBT persistence, and server-to-client state synchronization. Gameplay systems are added incrementally according to [the phase plan](docs/phase/README.md).

## Project rules

- Server-authoritative gameplay and packet validation.
- Client-only rendering/UI code stays out of dedicated-server class loading.
- Persistent data is versioned and migrated explicitly.
- Original DarkBlades assets only; do not assume Minecraft-derived assets are available for redistribution.
